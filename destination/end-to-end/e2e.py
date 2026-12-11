#!/usr/bin/env python3
"""The whole application from a clean checkout (issue #64, unit end-to-end, decision I10). Run by run.sh.

Host: Docker, Git and Python 3 (standard library only). Everything else runs in the containers of
destination/compose.yaml, in a Compose project of this working copy, removed at the end (docker compose down -v).

What it does, in order (each phase prints what it compared):
  0. builds every image of the product from this checkout and brings it up (docker compose up -d --wait);
  1. uploads the sample datasets of the legacy to the datasets volume, as the legacy's installation does
     (legacy/README.md:126-130), and defines the generation data groups (job DEFGDGB, legacy/README.md:156);
  2. CA7 page 2 (--schedule=ca7-2): refresh of the reference files and the four read jobs;
  3. INTCALC on the samples (--job=INTCALC): the starting state of recording intcalc-step15;
  4. the daily posting (--schedule=posting, legacy/scripts/run_posting.sh);
  5. online: sign-on through /api/ as USER0001 of USRSEC.PS, main menu option 9, the custom report of CORPT00C,
     PF3 back to the menu; the internal reader runs the job CORPT00C wrote (TRNRPT00);
  6. the interest calculation (--schedule=interest, legacy/scripts/run_interest_calc.sh);
  7. lists the outputs of the cycle that have no recording.
Every output that has a recording in references/cases/ is compared with it as the parity harness compares
(destination/parity-tests/.../ReferenceHarness.java): exit status, job log line by line, datasets byte for byte
(tables through the loader's unload, in key order) except the volatile ranges the recording declares. Each job's
condition code is checked: 0 unless a step of it has a recording that ends otherwise (POSTTRAN ends with 4).
Exit status 0 only if every check holds.
"""
import hashlib
import io
import json
import os
import re
import subprocess
import sys
import tarfile
import time
import urllib.error
import urllib.request
from pathlib import Path

HERE = Path(__file__).resolve().parent
DEST = HERE.parent
ROOT = DEST.parent
CASES = ROOT / "references" / "cases"
SCENARIOS = ROOT / "tests" / "scenarios"
LEGACY = ROOT / "legacy"
PROJECT = os.environ.get("E2E_PROJECT") or "e2e" + hashlib.sha1(str(ROOT).encode()).hexdigest()[:10]
API = "http://127.0.0.1:8080/api"          # the ui service publishes 8080 and proxies /api/ (compose.yaml)
HLQ = "AWS.M2.CARDDEMO."
VOLUME = "/data/datasets"                    # the datasets volume, as the batch and loader services mount it
UNLOADS = ".e2e"                             # where the loader unloads tables on the volume, removed with it

failures = []
compared_files = set()                       # datasets of the volume that were compared with a recording
compared_logs = set()                        # (job, run id, step) whose job log was compared


def say(line=""):
    print(line, flush=True)


def fail(what):
    failures.append(what)
    say("  FAIL " + what)


def ok(what):
    say("  ok   " + what)


# ------------------------------------------------------------------------------------------------- docker compose

def env():
    e = dict(os.environ)
    e["COMPOSE_PROJECT_NAME"] = PROJECT
    e["LEGACY_HOST_DIR"] = str(LEGACY)
    return e


def compose(*args, check=True, timeout=1800, quiet=False):
    """docker compose in destination/, in this project. Returns (exit, stdout bytes, stderr text)."""
    p = subprocess.run(["docker", "compose", *args], cwd=DEST, env=env(), stdin=subprocess.DEVNULL,
                       capture_output=True, timeout=timeout)
    err = p.stderr.decode("utf-8", "replace")
    if check and p.returncode != 0:
        if not quiet:
            say(p.stdout.decode("utf-8", "replace")[-3000:])
            say(err[-3000:])
        raise RuntimeError("docker compose " + " ".join(args[:6]) + " ... ended with " + str(p.returncode))
    return p.returncode, p.stdout, err


def batch(clock, *args):
    """The batch application (profile batch) with its clock fixed at `clock` (clock.xml, decision E2E2). --no-deps:
    a dependency started again would run the loader again, which reloads any table found empty (decision E2E4)."""
    return compose("run", "--rm", "--no-deps", "-T", "-e", "E2E_CLOCK=" + clock, "-v", f"{HERE}:/e2e:ro",
                   "batch", "--spring.main.sources=file:/e2e/clock.xml", *args, check=False)


def shell(script):
    """A shell in the batch image, on the datasets volume (no Java started)."""
    return compose("run", "--rm", "--no-deps", "-T", "--entrypoint", "sh", "batch", "-c", script)[1]


def snapshot():
    """Every file of the datasets volume, by path relative to it: one tar through standard output."""
    _, out, _ = compose("run", "--rm", "--no-deps", "-T", "--entrypoint", "tar", "batch", "-C", VOLUME, "-cf", "-", ".")
    files = {}
    with tarfile.open(fileobj=io.BytesIO(out)) as t:
        for m in t.getmembers():
            if m.isfile():
                files[m.name[2:] if m.name.startswith("./") else m.name] = t.extractfile(m).read()
    return files


TABLES = {t["entity"]: f'{t["schema"]}.{t["table"]}' for t in json.loads((ROOT / "data" / "tables.json").read_text())["tables"]}


def unload(tables, tag):
    """Each table written as records in key order by the loader (LoaderApplication `unload`), read back."""
    shell(f"mkdir -p {VOLUME}/{UNLOADS}")
    for t in sorted(tables):
        compose("run", "--rm", "--no-deps", "-T", "loader", "unload", t, f"{VOLUME}/{UNLOADS}/{tag}.{t}")
    files = snapshot()
    return {t: files[f"{UNLOADS}/{tag}.{t}"] for t in tables}


# ------------------------------------------------------------------------------------------------ the recordings

class Case:
    def __init__(self, name):
        self.name = name
        self.dir = CASES / name
        self.spec = json.loads((self.dir / "case.json").read_text())
        self.result = json.loads((self.dir / "result.json").read_text())

    def input(self, dd):
        i = self.spec.get("inputs", {}).get(dd)
        if i is None:
            return None
        if "legacy" in i:
            return (LEGACY / i["legacy"]).read_bytes()
        if "file" in i:
            return (self.dir / i["file"]).read_bytes()
        return (CASES / i["case"] / "outputs" / i["output"]).read_bytes()

    def expected(self, dd):
        """What the dataset must hold after the run: the recording if the program writes it (or it has no input),
        otherwise its input, as ReferenceHarness.compare."""
        r = self.result["outputs"][dd]
        i = self.input(dd)
        return (self.dir / "outputs" / dd).read_bytes() if r.get("written_by_the_program") or i is None else i

    def volatile(self, dd):
        return [(v["offset"], v["length"]) for v in self.result.get("volatile", {}).get(dd, [])]

    def log(self):
        s = (self.dir / "sysout.txt").read_bytes().decode("latin-1")
        lines = s.split("\n") if s else []
        if lines and lines[-1] == "":
            lines.pop()
        return lines


def masked(data, n, ranges):
    b = bytearray(data)
    for off, ln in ranges:
        for r in range(0, len(b), n):
            for i in range(off, min(off + ln, n)):
                if r + i < len(b):
                    b[r + i] = 0
    return bytes(b)


def compare_bytes(what, expected, actual, n, ranges=()):
    e, a = masked(expected, n, ranges), masked(actual, n, ranges)
    if e == a:
        ok(f"{what}: {len(a)} bytes, {len(a) // n} records equal" + (f" (volatile {list(ranges)} left out)" if ranges else ""))
        return
    for i in range(min(len(e), len(a))):
        if e[i] != a[i]:
            fail(f"{what}: record {i // n + 1}, offset {i % n}: recorded {e[i:i + 12].hex()}, got {a[i:i + 12].hex()}")
            return
    fail(f"{what}: recorded {len(e)} bytes, got {len(a)}; the first {min(len(e), len(a))} agree")


# The translation table of the reference runs (VariableRecords.Native): cp037 to ISO-8859-1 one to one, except
# that X'FF' stays U+00FF and the byte cp037 maps to U+00FF takes U+009F.
E2N = [bytes([i]).decode("cp037") for i in range(256)]
_ff = E2N.index("ÿ")
E2N[_ff], E2N[0xFF] = E2N[0xFF], "ÿ"


def variable_records(data, prefix_counts_itself, text):
    out, i = [], 0
    while i < len(data):
        n = (data[i] << 8 | data[i + 1]) - (4 if prefix_counts_itself else 0)
        out.append(text(data[i + 4:i + 4 + n]))
        i += 4 + n
    return out


def compare_variable(what, recorded, actual):
    """A variable-length file kept as the reference runtime wrote it (as_is, decisions R6, M27, P5): records as text."""
    e = variable_records(recorded, False, lambda b: b.decode("latin-1"))
    try:
        a = variable_records(actual, True, lambda b: "".join(E2N[x] for x in b))
    except IndexError:
        fail(f"{what}: not a file of variable-length records with RDW")
        return
    if e == a:
        ok(f"{what}: {len(a)} variable-length records equal")
    else:
        k = next((k for k in range(min(len(e), len(a))) if e[k] != a[k]), min(len(e), len(a)))
        fail(f"{what}: record {k + 1} differs (recorded {len(e)} records, got {len(a)})")


def compare_log(what, want, got, line_ranges=None):
    """Job log line by line. line_ranges: (length, [(offset, length)]): in lines of that length, the ranges left
    out (a record DISPLAYed whole, holding a volatile field: decision E2E6)."""
    def norm(lines):
        if not line_ranges:
            return lines
        n, rs = line_ranges
        return [("".join("\0" if any(o <= i < o + l for o, l in rs) else c for i, c in enumerate(x)) if len(x) == n else x)
                for x in lines]
    w, g = norm(want), norm(got)
    if w == g:
        ok(f"{what}: {len(g)} lines equal" + (" (volatile bytes of displayed records left out)" if line_ranges else ""))
        return
    k = next((k for k in range(min(len(w), len(g))) if w[k] != g[k]), min(len(w), len(g)))
    fail(f"{what}: line {k + 1}: recorded {w[k] if k < len(w) else '(no line)'!r}, got {g[k] if k < len(g) else '(no line)'!r}"
         f" ({len(w)} lines recorded, {len(g)} got)")


# ------------------------------------------------------------------------------------------------------- the jobs

def runs_since(before, after):
    """The job runs whose spool folder appeared between two snapshots: {(job, run id): {file: bytes}}."""
    runs = {}
    for path, data in after.items():
        parts = path.split("/")
        if len(parts) == 4 and parts[0] == ".spool" and path not in before:
            runs.setdefault((parts[1], parts[2]), {})[parts[3]] = data
    return dict(sorted(runs.items(), key=lambda kv: int(kv[0][1]) if kv[0][1].isdigit() else 0))


def joblog(files):
    """JOBLOG.txt (JobRun.finish): one line per step `job step program CC nnnn`, then `job ENDED ...`."""
    steps, ended = {}, None
    for line in files.get("JOBLOG.txt", b"").decode().splitlines():
        w = line.split()
        if len(w) >= 3 and w[1] == "ENDED":
            ended = " ".join(w[2:])
        elif len(w) >= 4:
            steps[w[1]] = " ".join(w[3:5]) if w[3] == "CC" else " ".join(w[3:])
    return steps, ended


def step_log(files, step):
    for name, data in files.items():
        if name.endswith(f"-{step}.SYSOUT.txt") and name[:2].isdigit():
            s = data.decode("utf-8")
            lines = s.split("\n")
            if lines and lines[-1] == "":
                lines.pop()
            return lines
    return None


def check_runs(runs, recorded):
    """Every job run: its condition code is 0, unless a step with a recording ends with the recording's exit status;
    an abend or a JCL error is a failure to run. recorded: {(job, step): Case}."""
    for (job, run), files in runs.items():
        steps, ended = joblog(files)
        if ended is None:
            fail(f"{job} run {run}: no JOBLOG.txt, the job did not end")
            continue
        expected_cc = 0
        for step, code in steps.items():
            c = recorded.get((job, step))
            want = c.result["exit"] if c else 0
            expected_cc = max(expected_cc, want)
            if code != f"CC {want:04d}":
                fail(f"{job} run {run} step {step}: {code}, expected CC {want:04d}"
                     + (f" (recording {c.name})" if c else " (no recording: a step must end with 0)"))
        if ended != f"CC {expected_cc:04d}":
            fail(f"{job} run {run}: ENDED {ended}, expected CC {expected_cc:04d}")
        elif expected_cc:
            ok(f"{job} run {run}: ENDED {ended}, an expected non-zero end (the recorded exit status of the step)")
        else:
            ok(f"{job} run {run}: ENDED {ended}")


REPORT_LINE = re.compile(r"^[a-z0-9-]+/\S+ \([A-Z0-9]+\) ")     # `<chain>/<node> (<member>) ...`


def check_schedule(what, code, out):
    """The report of --schedule (JobCommand, ScheduleRun.report): every node ended OK, or was refused because the
    same node had ended OK earlier in this order (a CA7 section reached twice, decision BS2); exit 0 (BS7)."""
    lines = [l for l in out.decode("utf-8", "replace").splitlines() if REPORT_LINE.match(l)]
    ended = set()
    for l in lines:
        node = l.split()[0]
        if " ENDED OK " in l:
            ended.add(node)
        elif "REFUSED: this job instance has ended OK already" in l and node in ended:
            pass
        else:
            fail(f"{what}: {l}")
    if not lines:
        fail(f"{what}: no job in the report")
    if code != 0:
        fail(f"{what}: the command ended with {code}")
    else:
        ok(f"{what}: {len(lines)} launches, exit 0")
    for l in lines:
        say("       " + l)


def generation(files, base):
    """The latest generation (0) of a group: <base>/G<nnnn>V00 on the volume (dataset/Catalog.java)."""
    gens = sorted(p for p in files if p.startswith(base + "/G") and p.endswith("V00"))
    return gens[-1] if gens else None


def check_case(case, job, run_files, step, datasets, tables, files, log_ranges=None):
    """One recording against what the step of the job left. datasets: {dd: ("table", entity) | ("file", path)}."""
    say(f"  -- recording {case.name} against {job} step {step}")
    if step_log(run_files, step) is None:
        fail(f"{case.name}: no job log of step {step}")
    else:
        compare_log(f"{case.name} job log", case.log(), step_log(run_files, step), log_ranges)
    for dd, r in case.result["outputs"].items():
        kind, name = datasets[dd]
        n = r["bytes"] // r["records"] if r.get("records") else max(1, r["bytes"])
        if kind == "table":
            actual = tables[TABLES[name]]
            where = TABLES[name]
        else:
            if name is None or name not in files:
                fail(f"{case.name} {dd}: dataset {name} not on the volume")
                continue
            actual, where = files[name], name
            compared_files.add(name)
        what = f"{case.name} {dd} ({where})"
        if dd in case.spec.get("as_is", {}):
            compare_variable(what, case.expected(dd), actual)
        else:
            compare_bytes(what, case.expected(dd), actual, n, case.volatile(dd) + inherited_volatile(case, dd))


def inherited_volatile(case, dd):
    """tranrept-chain was built from the TRANFILE of posttran-step15 (its make_inputs.py, case.json `prepare`): the
    volatile hundredths that recording declares for TRAN-PROC-TS stay volatile in what is built from it (E2E6)."""
    if case.name == "CBTRN03C/tranrept-chain" and dd == "TRANFILE":
        return Case("CBTRN02C/posttran-step15").volatile("TRANFILE")
    return []


def run_of(runs, job, nth=-1):
    found = [(k, v) for k, v in runs.items() if k[0] == job]
    return found[nth] if found else (None, None)


# ----------------------------------------------------------------------------------------------------- the online

def api(method, path, body=None):
    req = urllib.request.Request(API + path, method=method, data=None if body is None else json.dumps(body).encode(),
                                 headers={"Content-Type": "application/json"})
    with urllib.request.urlopen(req, timeout=60) as r:
        t = r.read()
        return json.loads(t) if t else None


def scenario(program, sid):
    d = json.loads((SCENARIOS / program / "scenarios.json").read_text())
    return next(s for s in d["scenarios"] if s["id"] == sid)


# Fields of the screens that show the region's clock, which this run does not fix (the scenarios give theirs).
CLOCK_FIELDS = {"CURDATE", "CURTIME"}


def shown(v, n):
    """What a field shows on an erased screen (ScenarioHarness.shown, without a map INITIAL: none on this path)."""
    v = "" if v is None or all(c == "\0" for c in v) else v.replace("\0", " ")
    return v.ljust(n)


def check_screen(step, reply, program, sid):
    """The reply of one key against a scenario of the program on the path: the transfer, the map, its fields as
    shown and the cursor. Clock fields are left out (CLOCK_FIELDS)."""
    s = scenario(program, sid)
    then = s["then"]
    progs = [p["program"] for p in reply["programs"]]
    bad = []
    if not all(p["installed"] for p in reply["programs"]):
        bad.append("a program of the task is not installed: " + str(progs))
    if reply["end"]["kind"] != "RETURN":
        bad.append("the task ended with " + json.dumps(reply["end"]))
    t = then.get("transfer") or {}
    if t.get("kind") == "XCTL" and (program not in progs or progs[progs.index(program) + 1:progs.index(program) + 2] != [t["program"]]):
        bad.append(f"expected XCTL from {program} to {t['program']}, programs {progs}")
    if t.get("kind") == "RETURN" and t.get("transid") and reply["end"].get("nextTransactionId") != t["transid"]:
        bad.append(f"expected RETURN TRANSID {t['transid']}, got {reply['end']}")
    sc = then.get("screen")
    if sc:
        maps = [x for x in reply["sends"] if x.get("type") == "map"]
        if not maps or maps[-1]["map"] != sc["map"]:
            bad.append(f"expected map {sc['map']}, sent {[m.get('map') for m in maps]}")
        else:
            got = maps[-1]
            for k, v in sc.get("fields", {}).items():
                if k not in CLOCK_FIELDS and shown(got["fields"].get(k), len(v)) != shown(v, len(v)):
                    bad.append(f"field {k}: scenario {v!r}, shown {shown(got['fields'].get(k), len(v))!r}")
            if sc.get("cursor") and got.get("cursor") != sc["cursor"]:
                bad.append(f"cursor: scenario {sc['cursor']}, got {got.get('cursor')}")
    if bad:
        fail(f"{step} (scenario {program}/{sid}): " + "; ".join(bad))
    else:
        ok(f"{step}: programs {progs}, as scenario {program}/{sid} (clock fields left out)")


def online_path():
    terminal = api("POST", "/terminals")["terminalId"]
    key = lambda body: api("POST", f"/terminals/{terminal}/keys", body)
    r = key({"aid": "ENTER", "transactionId": "CC00"})
    check_screen("CC00 typed on a clear screen", r, "COSGN00C", "first-entry")
    # USER0001 / PASSWORDU, type U: AWS.M2.CARDDEMO.USRSEC.PS record 6 (CSUSR01Y)
    r = key({"aid": "ENTER", "map": "COSGN0A", "fields": {"USERID": "USER0001", "PASSWD": "PASSWORDU"}})
    check_screen("sign-on as USER0001", r, "COSGN00C", "ordinary-user-login")
    check_screen("sign-on as USER0001, the menu", r, "COMEN01C", "first-entry-displays-menu")
    r = key({"aid": "ENTER", "map": "COMEN1A", "fields": {"OPTION": "09"}})
    check_screen("menu option 09", r, "COMEN01C", "option-nine-transfers-transaction-reports")
    check_screen("menu option 09, the report screen", r, "CORPT00C", "first-entry-from-menu")
    # the dates of the recording tranrept-chain (its DATEPARM, the dates of TRANREPT.jcl:44-45)
    r = key({"aid": "ENTER", "map": "CORPT0A", "fields": {"CUSTOM": "X", "SDTMM": "01", "SDTDD": "01", "SDTYYYY": "2022",
                                                          "EDTMM": "07", "EDTDD": "06", "EDTYYYY": "2022", "CONFIRM": "Y"}})
    check_screen("custom report 2022-01-01 to 2022-07-06 confirmed", r, "CORPT00C", "custom-normalized-reversed-range")
    r = key({"aid": "PF3", "map": "CORPT0A", "fields": {}})
    check_screen("PF3 from the report screen", r, "CORPT00C", "pf3-back-despite-receive-mapfail")
    check_screen("PF3 from the report screen, the menu", r, "COMEN01C", "first-entry-displays-menu")
    api("DELETE", f"/terminals/{terminal}")


# ------------------------------------------------------------------------------------------------------ the cycle

def phase(n, title):
    say()
    say(f"### {n} {title}  ({time.strftime('%H:%M:%S')})")


def main():
    start = time.time()
    say(f"end-to-end: working copy {ROOT}, Compose project {PROJECT}")
    compose("--profile", "*", "down", "-v", "--remove-orphans", check=False)

    phase("0/7", "build every image of this checkout, then docker compose up -d --wait")
    say("  building (several minutes on a clean Docker; the batch image has a profile, so `up` alone would not build it)")
    code, out, err = compose("--profile", "batch", "build", check=False)
    if code != 0:
        log = (out.decode("utf-8", "replace") + err)
        say("\n".join(l for l in log.splitlines() if "[ERROR]" in l or "ERROR:" in l or "<<< FAILURE" in l)[-4000:])
        fail("docker compose build: the images of the product cannot be built from this checkout")
        return
    ok("images built")
    compose("up", "-d", "--wait")
    ok("docker compose up -d --wait: every service healthy")

    phase("1/7", "upload the sample datasets (legacy/README.md:126-130) and define the GDG bases (DEFGDGB)")
    compose("run", "--rm", "--no-deps", "-T", "-v", f"{LEGACY / 'app' / 'data' / 'EBCDIC'}:/samples:ro",
            "--entrypoint", "sh", "batch", "-c", f"cp /samples/{HLQ}* {VOLUME}/")
    uploaded = snapshot()
    ok(f"{len(uploaded)} sample datasets on the volume")
    before = uploaded
    code, out, _ = batch("2022-06-09T22:00:00Z", "--job=DEFGDGB")
    after = snapshot()
    if code != 0:
        fail(f"DEFGDGB: the command ended with {code}")
    check_runs(runs_since(before, after), {})

    phase("2/7", "CA7 page 2 for ODATE 2022-06-09: refresh, then READACCT, READCARD, READCUST, READXREF (about 2.5 min: 4 WAITSTEPs of 36 s)")
    before = after
    code, out, _ = batch("2022-06-09T23:00:00Z", "--schedule=ca7-2", "--odate=20220609")
    after = snapshot()
    check_schedule("--schedule=ca7-2", code, out)
    runs = runs_since(before, after)
    reads = {("READACCT", "STEP05"): Case("CBACT01C/readacct-step05"), ("READCARD", "STEP05"): Case("CBACT02C/readcard-step05"),
             ("READCUST", "STEP05"): Case("CBCUS01C/readcust-step05"), ("READXREF", "STEP05"): Case("CBACT03C/readxref-step05"),
             ("WAITSTEP", "WAIT"): Case("COBSWAIT/waitstep-wait")}
    check_runs(runs, reads)
    tables = unload({"accounts.acctdata", "cards.carddata", "accounts.custdata", "cards.cardxref"}, "reads")
    _, files = run_of(runs, "READACCT")
    if files is not None:            # READACCT.jcl:32-50
        check_case(reads[("READACCT", "STEP05")], "READACCT", files, "STEP05",
                   {"ACCTFILE": ("table", HLQ + "ACCTDATA.VSAM.KSDS"), "OUTFILE": ("file", HLQ + "ACCTDATA.PSCOMP"),
                    "ARRYFILE": ("file", HLQ + "ACCTDATA.ARRYPS"), "VBRCFILE": ("file", HLQ + "ACCTDATA.VBPS")}, tables, after)
    for job, case, dd, entity in [("READCARD", "CBACT02C/readcard-step05", "CARDFILE", "CARDDATA"),     # READCARD.jcl:22-28
                                  ("READCUST", "CBCUS01C/readcust-step05", "CUSTFILE", "CUSTDATA"),     # READCUST.jcl:21-27
                                  ("READXREF", "CBACT03C/readxref-step05", "XREFFILE", "CARDXREF")]:    # READXREF.jcl:22-28
        _, files = run_of(runs, job)
        if files is None:
            fail(f"{job} did not run")
            continue
        check_case(Case(case), job, files, "STEP05", {dd: ("table", HLQ + entity + ".VSAM.KSDS")}, tables, after)
    # COBSWAIT: the exit status is checked above; its recorded job log is the line of the reference's stub of
    # MVSWAIT (references/stubs/MVSWAIT.cbl), not of the program, so it is not compared (decision E2E7).
    say("  WAITSTEP job log not compared: the recorded line is written by the reference's stub of MVSWAIT")
    for (job, run), files in runs.items():
        for step in joblog(files)[0]:
            if (job, step) in reads and job != "WAITSTEP":
                compared_logs.add((job, run, step))

    phase("3/7", "INTCALC on the samples (--job=INTCALC, clock 2022-07-18 23:00): recording intcalc-step15")
    before = after
    code, out, _ = batch("2022-07-18T23:00:00Z", "--job=INTCALC")
    after = snapshot()
    if code != 0:
        fail(f"--job=INTCALC ended with {code}")
    runs = runs_since(before, after)
    intcalc_step15 = Case("CBACT04C/intcalc-step15")
    check_runs(runs, {("INTCALC", "STEP15"): intcalc_step15})
    intcalc_dds = lambda files: {                                                                        # INTCALC.jcl:22-41
        "TCATBALF": ("table", HLQ + "TCATBALF.VSAM.KSDS"), "XREFFILE": ("table", HLQ + "CARDXREF.VSAM.KSDS"),
        "ACCTFILE": ("table", HLQ + "ACCTDATA.VSAM.KSDS"), "DISCGRP": ("table", HLQ + "DISCGRP.VSAM.KSDS"),
        "TRANSACT": ("file", generation(files, HLQ + "SYSTRAN"))}
    tables = unload({"transactions.tcatbalf", "cards.cardxref", "accounts.acctdata", "transactions.discgrp"}, "intcalc1")
    (job_run, files) = run_of(runs, "INTCALC")
    if files is None:
        fail("INTCALC did not run")
    else:
        check_case(intcalc_step15, "INTCALC", files, "STEP15", intcalc_dds(after), tables, after)
        compared_logs.add((*job_run, "STEP15"))

    phase("4/7", "the daily posting for ODATE 2022-06-10 (--schedule=posting, clock 2022-06-10 23:00): recording posttran-step15")
    before = after
    code, out, _ = batch("2022-06-10T23:00:00Z", "--schedule=posting", "--odate=20220610")
    after = snapshot()
    check_schedule("--schedule=posting", code, out)
    runs = runs_since(before, after)
    posttran = Case("CBTRN02C/posttran-step15")
    check_runs(runs, {("POSTTRAN", "STEP15"): posttran})
    tables = unload({"transactions.transact", "cards.cardxref", "accounts.acctdata", "transactions.tcatbalf"}, "posting")
    (job_run, files) = run_of(runs, "POSTTRAN")
    if files is None:
        fail("POSTTRAN did not run")
    else:                                                                                                  # POSTTRAN.jcl:23-42
        check_case(posttran, "POSTTRAN", files, "STEP15",
                   {"TRANFILE": ("table", HLQ + "TRANSACT.VSAM.KSDS"), "DALYTRAN": ("file", HLQ + "DALYTRAN.PS"),
                    "XREFFILE": ("table", HLQ + "CARDXREF.VSAM.KSDS"), "DALYREJS": ("file", generation(after, HLQ + "DALYREJS")),
                    "ACCTFILE": ("table", HLQ + "ACCTDATA.VSAM.KSDS"), "TCATBALF": ("table", HLQ + "TCATBALF.VSAM.KSDS")},
                   tables, after)
        compared_logs.add((*job_run, "STEP15"))

    phase("5/7", "online: sign-on, menu, the custom report of CORPT00C, run by the internal reader: recording tranrept-chain")
    online_path()
    before = after
    reader = PROJECT + "-internal-reader"
    compose("run", "-d", "--no-deps", "--name", reader, "batch", "--internal-reader")
    say("  internal reader started (docker compose run batch --internal-reader, decision IR6); waiting for job TRNRPT00")
    deadline, done = time.time() + 300, False
    while time.time() < deadline and not done:
        time.sleep(3)
        done = b"JOBLOG.txt" in shell(f"ls {VOLUME}/.spool/TRNRPT00/*/ 2>/dev/null || true")
    subprocess.run(["docker", "rm", "-f", reader], capture_output=True)
    after = snapshot()
    runs = runs_since(before, after)
    if not done:
        fail("the job CORPT00C submitted did not end within 5 minutes")
    tranrept = Case("CBTRN03C/tranrept-chain")
    check_runs(runs, {("TRNRPT00", "STEP10.STEP10R"): tranrept})
    tables = unload({"cards.cardxref", "transactions.trantype", "transactions.trancatg"}, "report")
    (job_run, files) = run_of(runs, "TRNRPT00")
    if files is not None:
        dateparm = next((n for n in files if n.endswith(".DATEPARM.instream")), None)
        datasets = {"TRANFILE": ("file", generation(after, HLQ + "TRANSACT.DALY")),                      # TRANREPT.prc:57-78
                    "CARDXREF": ("table", HLQ + "CARDXREF.VSAM.KSDS"), "TRANTYPE": ("table", HLQ + "TRANTYPE.VSAM.KSDS"),
                    "TRANCATG": ("table", HLQ + "TRANCATG.VSAM.KSDS"),
                    "DATEPARM": ("file", f".spool/TRNRPT00/{job_run[1]}/{dateparm}" if dateparm else None),
                    "TRANREPT": ("file", generation(after, HLQ + "TRANREPT"))}
        # CBTRN03C DISPLAYs each TRAN-RECORD it reads (CBTRN03C.cbl:180): those lines hold the volatile hundredths
        check_case(tranrept, "TRNRPT00", files, "STEP10.STEP10R", datasets, tables, after,
                   (350, posttran.volatile("TRANFILE")))
        compared_logs.add((*job_run, "STEP10.STEP10R"))

    phase("6/7", "the interest calculation for ODATE 2022-07-18 (--schedule=interest, clock 2022-07-18 23:00): recording intcalc-after-posttran")
    before = after
    code, out, _ = batch("2022-07-18T23:00:00Z", "--schedule=interest", "--odate=20220718")
    after = snapshot()
    check_schedule("--schedule=interest", code, out)
    runs = runs_since(before, after)
    intcalc2 = Case("CBACT04C/intcalc-after-posttran")
    check_runs(runs, {("INTCALC", "STEP15"): intcalc2})
    tables = unload({"transactions.tcatbalf", "cards.cardxref", "accounts.acctdata", "transactions.discgrp"}, "interest")
    (job_run, files) = run_of(runs, "INTCALC")
    if files is None:
        fail("INTCALC did not run")
    else:
        # the SYSTRAN generation INTCALC wrote in this chain: the one after phase 3's
        gens = sorted(p for p in after if p.startswith(HLQ + "SYSTRAN/G") and p not in before)
        dds = intcalc_dds(after)
        dds["TRANSACT"] = ("file", gens[-1] if gens else None)
        check_case(intcalc2, "INTCALC", files, "STEP15", dds, tables, after)
        compared_logs.add((*job_run, "STEP15"))

    phase("7/7", "outputs of the cycle with no recording")
    for path in sorted(after):
        if path.startswith((".spool/", UNLOADS + "/")) or uploaded.get(path) == after[path] or path in compared_files:
            continue
        say(f"  no recording: dataset {path} ({len(after[path])} bytes)")
    logs = {}
    for (job, run), files in runs_since(uploaded, after).items():
        for step in joblog(files)[0]:
            if (job, run, step) not in compared_logs:
                logs[f"{job} {step}"] = logs.get(f"{job} {step}", 0) + 1
    say("  no recording: job logs of " + ", ".join(f"{k} (x{n})" if n > 1 else k for k, n in logs.items()))
    say("  tables: compared above only where a recording names them; TRANSACT after COMBTRAN and TRANIDX of phase 6 has none")
    say(f"\nend-to-end: {time.time() - start:.0f} s")


if __name__ == "__main__":
    try:
        main()
    except Exception as e:                               # a failure to run is a failure, never a pass
        fail(f"the run stopped: {e}")
    finally:
        say("\n### stopping everything (docker compose down -v)")
        subprocess.run(["docker", "rm", "-f", PROJECT + "-internal-reader"], capture_output=True)
        compose("--profile", "*", "down", "-v", "--remove-orphans", check=False)
    say()
    if failures:
        say(f"end-to-end: FAILED ({len(failures)} failure(s))")
        for f in failures:
            say("  - " + f)
        sys.exit(1)
    say("end-to-end: OK")
