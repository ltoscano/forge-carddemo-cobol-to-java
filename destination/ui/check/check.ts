/*
 * The check of the terminal (issue ui-terminal, decision I6), run by destination/ui/check.sh in the Node image of the
 * ui build. It judges the terminal's own code (src/app/terminal/model.ts), with oracles none of it wrote:
 *
 *   copy  public/screens.json, which the terminal ships, is byte for byte data/screens.json.
 *   (a)   every map painted with no data, in the convention of the drawings (an input field as underscores, an
 *         output field as dots, after its initial text), is data/screens/<MAP>.txt, 24 lines of 80 characters.
 *   (b)   for every scenario of the named programs that states a screen, the terminal starts on the map the key was
 *         pressed on with the fields the scenario says it held, takes the key, applies the sends the translated
 *         program answered (replies.json, written by ReplyDump through the scenario harness) in order, and must then
 *         show what the scenario states in then.screen: map and map set, every field stated, the cursor, the options
 *         ERASE, ALARM, FREEKB, the number of sends, and the colour of a field.
 *   (c)   the rules of a send and of a key on constructed replies, which the replies of (b) cannot show yet: order,
 *         LOW-VALUES kept, ERASE, DATAONLY, MAPONLY, SEND TEXT, the fields a key sends, protected, numeric, dark.
 *   proofs  (a) and (b) shown able to fail: a map with one field moved is not its drawing; a reply with one field
 *         changed is not the stated screen. (c) states its expected values, from the rule cited for each.
 *
 * Usage: node check.ts <repo root> <replies.json> <PROGRAM>...      Exit 0 only if every comparison holds.
 */
import { readFileSync, readdirSync } from 'node:fs';
import { join } from 'node:path';
import { COLS, NUL, ROWS, Screen, dataAddress, mapsFrom } from '../src/app/terminal/model.ts';
import type { Aid, MapDef, MapSend, Send } from '../src/app/terminal/model.ts';

const [root, repliesFile, ...programs] = process.argv.slice(2);
const ui = join(root, 'destination', 'ui');
let failures = 0;
const fail = (what: string) => {
  failures++;
  console.log('  FAIL ' + what);
};

// ---- copy -----------------------------------------------------------------------------------------------------------
console.log('copy: public/screens.json against data/screens.json');
const shipped = readFileSync(join(ui, 'public', 'screens.json'));
const method = readFileSync(join(root, 'data', 'screens.json'));
if (!shipped.equals(method)) {
  fail('public/screens.json differs from data/screens.json: copy it again, never edit it');
} else {
  console.log(`  same ${shipped.length} bytes`);
}
const maps = mapsFrom(JSON.parse(shipped.toString('utf8')));

// ---- (a) the maps against the drawings ------------------------------------------------------------------------------
function drawn(m: Map<string, MapDef>, name: string): string[] {
  const s = new Screen(m);
  s.paint(name, { input: '_', output: '.' });
  // the drawings write '?' for a character that cannot be printed (screens.py)
  return s.lines(true).map((l) => [...l].map((c) => (c >= ' ' && c !== '\u007f' ? c : '?')).join(''));
}

function drawing(name: string): string[] {
  const text = readFileSync(join(root, 'data', 'screens', name + '.txt'), 'utf8').split('\n');
  // line 1: title; line 2: border; then 24 lines "|<80 characters>|"
  return text.slice(2, 2 + ROWS).map((l) => l.slice(1, 1 + COLS));
}

function firstDifference(a: string[], b: string[]): string | null {
  for (let r = 0; r < ROWS; r++) {
    if (a[r] !== b[r]) {
      return `line ${r + 1}:\n         terminal |${a[r]}|\n         drawing  |${b[r]}|`;
    }
  }
  return null;
}

const drawingFiles = readdirSync(join(root, 'data', 'screens')).filter((f) => f.endsWith('.txt')).map((f) => f.slice(0, -4)).sort();
console.log(`(a) ${maps.size} maps of the inventory against ${drawingFiles.length} drawings`);
const names = [...maps.keys()].sort();
if (JSON.stringify(names) !== JSON.stringify(drawingFiles)) {
  fail(`maps ${names.join(',')} and drawings ${drawingFiles.join(',')} are not the same set`);
}
let mapsSame = 0;
for (const name of names) {
  const d = firstDifference(drawn(maps, name), drawing(name));
  if (d) {
    fail(`${name}: ${d}`);
  } else {
    mapsSame++;
  }
}
console.log(`  ${mapsSame} of ${names.length} maps drawn as their drawing`);

// proof: one field of one map one column to the right is no longer its drawing
{
  const name = names[0];
  const moved = new Map(maps);
  const def = maps.get(name)!;
  const i = def.fields.findIndex((f) => f.name);
  moved.set(name, { ...def, fields: def.fields.map((f, k) => (k === i ? { ...f, col: f.col + 1 } : f)) });
  const d = firstDifference(drawn(moved, name), drawing(name));
  console.log(`  proof: ${name} with field ${def.fields[i].name} moved one column ${d ? 'differs from its drawing, as it must' : 'STILL MATCHES'}`);
  if (!d) {
    fail('proof (a): a moved field is not seen');
  }
}

// ---- (b) the replies of the scenarios against the stated screens ----------------------------------------------------
interface Row { program: string; id: string; status: string; reasons?: string[]; sends?: Send[]; abend?: string }
const rows: Row[] = JSON.parse(readFileSync(repliesFile, 'utf8'));
// eslint-disable-next-line @typescript-eslint/no-explicit-any
type Json = any;
const scenarios = new Map<string, Json>();
for (const p of programs) {
  const file = JSON.parse(readFileSync(join(root, 'tests', 'scenarios', p, 'scenarios.json'), 'utf8'));
  for (const s of file.scenarios) {
    scenarios.set(p + '/' + s.id, s);
  }
}

/** The differences between what the terminal shows after the reply and what the scenario states; [] if none. */
function judge(s: Json, sends: Send[]): string[] {
  const d: string[] = [];
  const screen = new Screen(maps);
  const when = s.when ?? {};
  const before: Record<string, string> = {};
  if (when.aid !== 'CLEAR' && when.map) {
    screen.paint(when.map);
    const held = { ...(s.given?.screen?.fields ?? {}), ...(when.fields ?? {}) };
    for (const [k, v] of Object.entries(held)) {
      if (screen.fieldAddress(k) < 0) {
        d.push(`start: field ${k} is not on map ${when.map}`);
        continue;
      }
      screen.setField(k, v as string);
    }
    for (const f of maps.get(when.map)!.fields) {
      if (f.name) {
        before[f.name] = screen.fieldShown(f.name)!;
      }
    }
  }
  screen.read((when.aid ?? 'ENTER') as Aid);
  try {
    screen.applyAll(sends);
  } catch (e) {
    return [...d, 'the terminal refused the reply: ' + (e as Error).message];
  }
  const t = s.then.screen;
  if (screen.map !== t.map) {
    return [...d, `map ${t.map} expected, the terminal shows ${screen.map ?? '(no map)'}`];
  }
  const def = maps.get(t.map)!;
  if (t.mapset && def.mapset !== t.mapset) {
    d.push(`map set ${t.mapset} expected, map ${t.map} is in ${def.mapset}`);
  }
  const lastMap = [...sends].reverse().find((x) => x.type === 'map') as MapSend | undefined;
  const erased = !!lastMap && (lastMap.options.includes('ERASE') || lastMap.options.includes('MAPONLY'));
  for (const [name, want] of Object.entries(t.fields ?? {}) as [string, string][]) {
    const f = def.fields.find((x) => x.name === name);
    if (!f) {
      d.push(`field ${name} stated, not a field of ${t.map}`);
      continue;
    }
    let expected: string;
    if ([...want].some((c) => c !== NUL)) {
      expected = want.replaceAll(NUL, ' ');
    } else if (erased) {
      expected = f.initial ?? '';     // LOW-VALUES on an erased screen: the map's initial text, else nothing
    } else {
      expected = before[name] ?? ''; // LOW-VALUES: the screen keeps what it showed (PC2)
    }
    expected = expected.padEnd(f.length, ' ').slice(0, f.length);
    const shown = screen.fieldShown(name);
    if (shown !== expected) {
      d.push(`field ${name}: expected "${expected}", the terminal shows "${shown}"`);
    }
  }
  if (t.cursor) {
    const f = def.fields.find((x) => x.name === t.cursor);
    if (!f || screen.cursor !== dataAddress(f)) {
      const at = `row ${Math.floor(screen.cursor / COLS) + 1} col ${(screen.cursor % COLS) + 1}`;
      d.push(`cursor: expected on ${t.cursor}, the terminal has it at ${at}`);
    }
  }
  if (typeof t.erase === 'boolean' && t.erase !== screen.lastOptions.includes('ERASE')) {
    d.push(`erase: expected ${t.erase}, last send ${JSON.stringify(screen.lastOptions)}`);
  }
  if (typeof t.alarm === 'boolean' && t.alarm !== screen.alarm) {
    d.push(`alarm: expected ${t.alarm}, the terminal ${screen.alarm ? 'sounded it' : 'did not'}`);
  }
  if (typeof t.freekb === 'boolean' && t.freekb !== !screen.keyboardLocked) {
    d.push(`keyboard: expected ${t.freekb ? 'free' : 'locked'}, the terminal has it ${screen.keyboardLocked ? 'locked' : 'free'}`);
  }
  if (typeof t.send_count === 'number' && t.send_count !== screen.sendCount) {
    d.push(`sends: ${t.send_count} expected, the terminal applied ${screen.sendCount}`);
  }
  for (const [name, attrs] of Object.entries(t.attributes ?? {}) as [string, Json][]) {
    const a = screen.fieldAddress(name);
    for (const [k, v] of Object.entries(attrs)) {
      if (k !== 'color') {
        notCompared.push(`${s.id}: ${name}.${k}`);
        continue;
      }
      const shownColor = a < 0 ? null : screen.attributes[a]!.field.color;
      if (shownColor !== v) {
        d.push(`colour of ${name}: expected ${v}, the terminal shows ${shownColor}`);
      }
    }
  }
  return d;
}

const notCompared: string[] = [];
const tally = new Map<string, { run: number; same: number; notTranslated: number; cannot: number }>();
let proven: { s: Json; sends: Send[] } | null = null;
console.log(`(b) replies of ${programs.join(', ')} against the screens their scenarios state`);
for (const p of programs) {
  tally.set(p, { run: 0, same: 0, notTranslated: 0, cannot: 0 });
}
for (const r of rows) {
  const t = tally.get(r.program)!;
  const s = scenarios.get(r.program + '/' + r.id);
  if (!s || !s.then?.screen) {
    fail(`${r.program}/${r.id}: no such scenario with a screen`);
    continue;
  }
  if (r.status === 'not-translated') {
    t.notTranslated++;
    continue;
  }
  if (r.status === 'cannot-set-up') {
    t.cannot++;
    continue;
  }
  t.run++;
  const d = judge(s, r.sends ?? []);
  if (d.length) {
    fail(`${r.program}/${r.id}:\n         ` + d.join('\n         '));
  } else {
    t.same++;
    if (!proven && (r.sends ?? []).some((x) => x.type === 'map')) {
      proven = { s, sends: r.sends! };
    }
  }
}
const stated = new Set(rows.map((r) => r.program + '/' + r.id));
for (const [k, s] of scenarios) {
  if (s.then?.screen && !stated.has(k)) {
    fail(`${k}: states a screen, has no reply in ${repliesFile}`);
  }
}
let compared = 0;
for (const [p, t] of tally) {
  compared += t.run;
  console.log(`  ${p}: ${t.run} compared, ${t.same} as stated; not compared: ${t.notTranslated} (program not translated), ${t.cannot} (the harness cannot set it up)`);
}
if (notCompared.length) {
  console.log(`  not compared (attributes other than colour): ${notCompared.join(', ')}`);
}
if (compared === 0) {
  fail('(b) compared nothing');
}

// proof: the reply with one stated field changed in its last map send is not the stated screen
if (proven) {
  const { s, sends } = proven;
  const copy: Send[] = JSON.parse(JSON.stringify(sends));
  const last = [...copy].reverse().find((x) => x.type === 'map') as MapSend;
  const name = Object.keys(s.then.screen.fields).find((k) => [...(last.fields[k] ?? NUL)].some((c) => c !== NUL));
  if (name) {
    const v = last.fields[name];
    last.fields[name] = (v[0] === 'X' ? 'Y' : 'X') + v.slice(1);
    const d = judge(s, copy);
    console.log(`  proof: ${s.id} with ${name} changed in the reply ${d.length ? 'differs from the stated screen, as it must' : 'STILL MATCHES'}`);
    if (!d.length) {
      fail('proof (b): a changed field is not seen');
    }
  } else {
    fail('proof (b): no stated field to change');
  }
} else {
  fail('proof (b): no scenario compared as stated to change');
}

// ---- (c) the rules of a send and of a key, on constructed replies ---------------------------------------------------
// The replies of the programs translated so far are all one SEND with ERASE: they cannot show the order of sends, a
// field kept at LOW-VALUES, DATAONLY or MAPONLY. These cases can; each expected value comes from the rule cited.
console.log('(c) the rules of a send and of a key, on constructed replies');
const N8 = NUL.repeat(8);
const sign = (fields: Record<string, string>, options: string[]): Send => ({ type: 'map', mapset: 'COSGN00', map: 'COSGN0A', fields, options });
function typedOn(map: string, typed: Record<string, string>): Screen {
  const s = new Screen(maps);
  s.paint(map);
  for (const [k, v] of Object.entries(typed)) {
    s.setField(k, v);
  }
  return s;
}
const cases: [string, string, () => unknown, unknown][] = [
  ['ERASE clears what the screen showed', 'PC2; Reply.java (options)',
    () => { const s = typedOn('COSGN0A', { USERID: 'ABC' }); s.apply(sign({}, ['ERASE'])); return s.fieldShown('USERID'); }, '        '],
  ['a field at LOW-VALUES keeps what the screen shows', 'PC2; Reply.java: "BMS does not send it, the screen keeps what it shows"',
    () => { const s = typedOn('COSGN0A', { USERID: 'ABC' }); s.apply(sign({ USERID: N8, ERRMSG: 'Wrong' }, [])); return [s.fieldShown('USERID'), s.fieldShown('ERRMSG')!.trim()]; },
    ['ABC     ', 'Wrong']],
  ['the sends of a reply apply in order', 'PC2; Reply.java: "everything sent to the terminal, in order"',
    () => { const s = new Screen(maps); s.applyAll([sign({ USERID: 'U1', ERRMSG: 'FIRST' }, ['ERASE']), sign({ ERRMSG: 'SECOND' }, ['DATAONLY'])]); return [s.fieldShown('USERID'), s.fieldShown('ERRMSG')!.trim(), s.sendCount]; },
    ['U1      ', 'SECOND', 2]],
  ['MAPONLY clears and writes the map without the data', 'PC2 ("ERASE or MAPONLY clears"); MAPONLY sends the map only',
    () => { const s = typedOn('COSGN0A', { USERID: 'ABC' }); s.apply(sign({ USERID: 'ZZZ' }, ['MAPONLY'])); return [s.fieldShown('USERID'), s.fieldShown('CURDATE')]; },
    ['        ', 'mm/dd/yy']],
  ['SEND TEXT clears the screen and shows the text', 'PC2 (a text send clears; ScenarioHarness.terminal)',
    () => { const s = typedOn('COSGN0A', { USERID: 'ABC' }); s.apply({ type: 'text', text: 'Thank you', options: ['ERASE'] }); return [s.map, s.lines()[0].trimEnd(), s.formatted()]; },
    [null, 'Thank you', false]],
  ['ENTER sends the tagged fields, typed or FSET in the map, without NUL', 'PC2 (input fields and FSET fields); COSGN00.bms:175-180, PASSWD FSET with INITIAL \'________\'',
    () => { const s = new Screen(maps); s.apply(sign({ TRNNAME: 'CC00', USERID: N8, PASSWD: N8 }, ['ERASE'])); s.cursor = s.nextField(0); s.type('A'); s.type('B'); const r = s.read('ENTER'); return [r.map, r.fields.USERID, r.fields.TRNNAME, r.fields.PASSWD]; },
    ['COSGN0A', 'AB', 'CC00', '________']],
  ['a field the program wrote, neither typed nor FSET, is not sent; typed over, it is', 'COTRTUP.bms:84-87, TRTYPCD (IC,UNPROT) without FSET; SymbolicMap.receive (not sent: LOW-VALUES)',
    () => { const s = new Screen(maps); s.apply({ type: 'map', mapset: 'COTRTUP', map: 'CTRTUPA', fields: { TRTYPCD: '01' }, options: ['ERASE', 'FREEKB'] }); const before = s.read('ENTER'); s.keyboardLocked = false; s.cursor = dataAddress(maps.get('CTRTUPA')!.fields.find((f) => f.name === 'TRTYPCD')!); s.type('2'); const after = s.read('ENTER'); return ['TRTYPCD' in before.fields, after.fields.TRTYPCD]; },
    [false, '21']],
  ['PA1 sends no field; CLEAR sends none and clears the screen', 'api.yaml (map absent on a clear screen); 3270 short read',
    () => { const s = typedOn('COSGN0A', { USERID: 'ABC' }); const pa = s.read('PA1'); const cl = s.read('CLEAR'); return [Object.keys(pa.fields).length, Object.keys(cl.fields).length, cl.map ?? null, s.formatted()]; },
    [0, 0, null, false]],
  ['a protected field refuses a key; a numeric field refuses a letter', 'data/screens.json: TRNNAME ASKIP, OPTION NUM (COMEN01.bms:145)',
    () => { const s = new Screen(maps); s.paint('COMEN1A'); s.cursor = dataAddress(maps.get('COMEN1A')!.fields.find((f) => f.name === 'TRNNAME')!); const prot = s.type('X'); s.cursor = dataAddress(maps.get('COMEN1A')!.fields.find((f) => f.name === 'OPTION')!); return [prot, s.type('A'), s.type('1')]; },
    [false, false, true]],
  ['a dark field does not show what it holds', 'data/screens.json: PASSWD DRK (COSGN00.bms:175)',
    () => { const s = typedOn('COSGN0A', { PASSWD: 'secret' }); const f = maps.get('COSGN0A')!.fields.find((x) => x.name === 'PASSWD')!; return [s.fieldShown('PASSWD'), s.lines()[f.row - 1].slice(f.col, f.col + 8)]; },
    ['secret  ', '        ']],
];
let casesHeld = 0;
for (const [what, rule, run, want] of cases) {
  let got: unknown;
  try {
    got = run();
  } catch (e) {
    got = 'error: ' + (e as Error).message;
  }
  if (JSON.stringify(got) === JSON.stringify(want)) {
    casesHeld++;
  } else {
    fail(`${what} (${rule}): expected ${JSON.stringify(want)}, got ${JSON.stringify(got)}`);
  }
}
console.log(`  ${casesHeld} of ${cases.length} rules hold`);

console.log(failures ? `check: FAILED (${failures})` : 'check: OK');
process.exit(failures ? 1 : 0);
