package org.carddemo.batch.schedule;

import static org.carddemo.batch.schedule.Chain.ConditionChange.add;
import static org.carddemo.batch.schedule.Chain.ConditionChange.delete;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.carddemo.batch.schedule.Chain.ConditionChange;
import org.carddemo.batch.schedule.Chain.ControlmFolder;
import org.carddemo.batch.schedule.Chain.ControlmJob;
import org.carddemo.batch.schedule.Chain.Script;
import org.carddemo.batch.schedule.Chain.TriggerChain;

/**
 * The chains of the legacy's schedulers, read once from their definitions and written here, as {@code Jobs} has the
 * JCL (decision JR1): the five Control-M folders ({@code legacy/app/scheduler/CardDemo.controlm}), the three pages of
 * the CA7 trigger listing ({@code legacy/app/scheduler/CardDemo.ca7}) and the four scripts that submit jobs in a
 * fixed order ({@code legacy/scripts/}). Every node cites its lines.
 *
 * <p>What is kept of Control-M: folders, jobs, in-conditions and out-conditions with their ODATE ({@code ODAT}, the
 * date the folder is ordered for) and the out-conditions of a SMART folder. What is left out: the attributes that
 * say who and how many times ({@code MAXRERUN}, {@code MAXWAIT}, {@code TIMETO}, {@code CRITICAL}) and the days a
 * folder is ordered on, which are the calendar's business (configuration, decision BS4). Odd things kept as written:
 * two folders are named {@code WEEKLY-TransactionTypesDBRefresh} (:26, :57), told apart here by their
 * {@code REAL_FOLDER_ID}; the SMART folder {@code WEEKLY-DisclosureGroupsRefresh} names that folder as its parent
 * (:32); job TRANEXTR, inside the second one, names {@code WEEKLY-DisclosureGroupsRefresh} as its parent (:58);
 * the last two jobs of {@code MONTHLY-InterestCalculation} have the same {@code JOBISN="4"} (:81, :87). Folders are
 * read by their nesting in the file, not by these attributes.
 *
 * <p>How the CA7 listing is read (decision BS2): it is three pages, separated by the runs of empty lines at
 * :150-158 and :456-464, each starting with a {@code 1LJOB,JOB=CLOSEFIL} section (:18, :159, :465), the root of its
 * chain. A line {@code JOB=X SCHID=s} under {@code TRIGGERED JOBS} triggers the next {@code 1LJOB,JOB=X} section of
 * the page, which lists in turn what X triggers; a trigger line with no such section after it triggers a job that
 * triggers nothing (OPENFIL at :569). Each section is one node: the same job under another SCHID is another node
 * (WAITSTEP 030, 031, 032 in page 2), and two trigger lines reaching the same section are one node reached twice
 * (CLOSEFIL 030 at :303 and :335, section :337). CLOSEFIL1 and CLOSEFIL2 run member CLOSEFIL (:225, :252).
 *
 * <p>The scripts submit each job by {@code put jcl/X.jcl} to the JES of the host and never look at its end: each
 * job is a node at its place, TRANBKP twice in {@code run_full_batch.sh} (:29, :55).
 */
public final class Schedules {

    private static final String CONTROLM = "legacy/app/scheduler/CardDemo.controlm";
    private static final String CA7 = "legacy/app/scheduler/CardDemo.ca7";

    private Schedules() {
    }

    /** Every chain, Control-M folders first, then the CA7 pages, then the scripts. */
    public static List<Chain> all() {
        List<Chain> all = new ArrayList<>(controlm());
        all.addAll(ca7());
        all.addAll(scripts());
        return List.copyOf(all);
    }

    public static Optional<Chain> named(String id) {
        return all().stream().filter(c -> c.id().equals(id)).findFirst();
    }

    // ------------------------------------------------------------------------------------------------ Control-M

    public static List<ControlmFolder> controlm() {
        return List.of(daily(), weeklyTransactionTypes(), weeklyDisclosureGroups(), weeklyTransactionTypesSmart(), monthly());
    }

    private static ControlmJob job(String chain, String job, int from, int to, List<String> in, ConditionChange... out) {
        return new ControlmJob(new Node(chain + "/" + job, chain, job, job, CONTROLM + ":" + from + "-" + to), in, List.of(out));
    }

    /** {@code DAILY-TransactionBackup}, REAL_FOLDER_ID 1 (:3-25). */
    static ControlmFolder daily() {
        String f = "controlm-1";
        String p = "DAILY-TransactionBackup-";
        return new ControlmFolder(f, "DAILY-TransactionBackup", false, List.of(
                job(f, "CLOSEFIL", 4, 7, List.of(), add(p + "CLOSEFIL")),
                job(f, "TRANBKP", 8, 13, List.of(p + "CLOSEFIL"), delete(p + "CLOSEFIL"), add(p + "TRANBKP")),
                job(f, "WAITSTEP", 14, 19, List.of(p + "TRANBKP"), delete(p + "TRANBKP"), add(p + "WAITSTEP")),
                job(f, "OPENFIL", 20, 24, List.of(p + "WAITSTEP"), delete(p + "WAITSTEP"))),
                List.of(), CONTROLM + ":3-25");
    }

    /** {@code WEEKLY-TransactionTypesDBRefresh}, REAL_FOLDER_ID 2, a plain folder (:26-31). */
    static ControlmFolder weeklyTransactionTypes() {
        String f = "controlm-2";
        return new ControlmFolder(f, "WEEKLY-TransactionTypesDBRefresh", false, List.of(
                job(f, "MNTTRDB2", 27, 30, List.of(), add("WEEKLY-TransactionTypesDBRefresh-MNTTRDB2"))),
                List.of(), CONTROLM + ":26-31");
    }

    /**
     * {@code WEEKLY-DisclosureGroupsRefresh}, REAL_FOLDER_ID 3, a SMART folder (:32-56): its first job waits for the
     * condition MNTTRDB2 makes in folder 2 (:34), and the folder deletes that condition when it ends (:55).
     */
    static ControlmFolder weeklyDisclosureGroups() {
        String f = "controlm-3";
        String p = "WEEKLY-DisclosureGroupsRefresh-";
        return new ControlmFolder(f, "WEEKLY-DisclosureGroupsRefresh", true, List.of(
                job(f, "CLOSEFIL", 33, 37, List.of("WEEKLY-TransactionTypesDBRefresh-MNTTRDB2"), add(p + "CLOSEFIL")),
                job(f, "DISCGRP", 38, 43, List.of(p + "CLOSEFIL"), delete(p + "CLOSEFIL"), add(p + "DISCGRP")),
                job(f, "WAITSTEP", 44, 49, List.of(p + "DISCGRP"), delete(p + "DISCGRP"), add(p + "WAITSTEP")),
                job(f, "OPENFIL", 50, 54, List.of(p + "WAITSTEP"), delete(p + "WAITSTEP"))),
                List.of(delete("WEEKLY-TransactionTypesDBRefresh-MNTTRDB2")), CONTROLM + ":32-56");
    }

    /**
     * The second {@code WEEKLY-TransactionTypesDBRefresh}, REAL_FOLDER_ID 4, a SMART folder (:57-63): TRANEXTR waits
     * for the same condition (:59) and the folder deletes it too when it ends (:62).
     */
    static ControlmFolder weeklyTransactionTypesSmart() {
        String f = "controlm-4";
        return new ControlmFolder(f, "WEEKLY-TransactionTypesDBRefresh", true, List.of(
                job(f, "TRANEXTR", 58, 61, List.of("WEEKLY-TransactionTypesDBRefresh-MNTTRDB2"))),
                List.of(delete("WEEKLY-TransactionTypesDBRefresh-MNTTRDB2")), CONTROLM + ":57-63");
    }

    /** {@code MONTHLY-InterestCalculation}, REAL_FOLDER_ID 5 (:64-92). */
    static ControlmFolder monthly() {
        String f = "controlm-5";
        String p = "MONTHLY-InterestCalculation-";
        return new ControlmFolder(f, "MONTHLY-InterestCalculation", false, List.of(
                job(f, "CLOSEFIL", 65, 68, List.of(), add(p + "CLOSEFIL")),
                job(f, "INTCALC", 69, 74, List.of(p + "CLOSEFIL"), delete(p + "CLOSEFIL"), add(p + "INTCALC")),
                job(f, "COMBTRAN", 75, 80, List.of(p + "INTCALC"), delete(p + "INTCALC"), add(p + "COMBTRAN")),
                job(f, "WAITSTEP", 81, 86, List.of(p + "COMBTRAN"), delete(p + "COMBTRAN"), add(p + "WAITSTEP")),
                job(f, "OPENFIL", 87, 91, List.of(p + "WAITSTEP"), delete(p + "WAITSTEP"))),
                List.of(), CONTROLM + ":64-92");
    }

    // ------------------------------------------------------------------------------------------------------ CA7

    public static List<TriggerChain> ca7() {
        return List.of(ca7Page1(), ca7Page2(), ca7Page3());
    }

    /** The nodes of one CA7 page and what each triggers. */
    private static final class Page {

        final String chain;
        final Map<String, List<Node>> triggers = new LinkedHashMap<>();

        Page(String chain) {
            this.chain = chain;
        }

        /** The root: the first {@code 1LJOB} section of the page, a job no line of the page triggers. */
        Node root(String job, int section) {
            return new Node(chain + "/" + job + "@" + section, chain, job, job, CA7 + ":" + section);
        }

        /** The node of section {@code section} (or of trigger line {@code section} when it has none). */
        Node node(String job, String schid, String member, int section, String lines) {
            return new Node(chain + "/" + job + "." + schid + "@" + section, chain, job, member, CA7 + ":" + lines);
        }

        Node node(String job, String schid, int section, String lines) {
            return node(job, schid, job, section, lines);
        }

        void triggers(Node from, Node... to) {
            triggers.put(from.id(), List.of(to));
        }
    }

    /** Page 1 (:18-149): CLOSEFIL, CBPAUP0J, POSTTRAN, WAITSTEP, OPENFIL, all SCHID 030. */
    static TriggerChain ca7Page1() {
        Page p = new Page("ca7-1");
        Node closefil = p.root("CLOSEFIL", 18);
        Node cbpaup0j = p.node("CBPAUP0J", "030", 45, "43, 45-70");
        Node posttran = p.node("POSTTRAN", "030", 72, "70, 72-97");
        Node waitstep = p.node("WAITSTEP", "030", 99, "97, 99-124");
        Node openfil = p.node("OPENFIL", "030", 126, "124, 126-148");     // "N -- COMP TRIGGERS OTHER JOBS" (:138)
        p.triggers(closefil, cbpaup0j);                                    // :42-43
        p.triggers(cbpaup0j, posttran);                                    // :69-70
        p.triggers(posttran, waitstep);                                    // :96-97
        p.triggers(waitstep, openfil);                                     // :123-124
        return new TriggerChain(p.chain, "CA7 page 1", closefil, p.triggers, CA7 + ":18-149");
    }

    /**
     * Page 2 (:159-455): TRANTYPE, then two branches started together, CLOSEFIL1 (031) to TRANCATG and CLOSEFIL2
     * (032) to TCATBALF, each ending with a WAITSTEP that triggers CLOSEFIL 030 (:303, :335), which triggers the
     * four read jobs, a WAITSTEP and OPENFIL.
     */
    static TriggerChain ca7Page2() {
        Page p = new Page("ca7-2");
        Node closefil = p.root("CLOSEFIL", 159);
        Node trantype = p.node("TRANTYPE", "030", 164, "162, 164-189");
        Node wait030 = p.node("WAITSTEP", "030", 191, "189, 191-217");
        Node closefil1 = p.node("CLOSEFIL1", "031", "CLOSEFIL", 219, "216, 219-244");
        Node closefil2 = p.node("CLOSEFIL2", "032", "CLOSEFIL", 246, "217, 246-271");
        Node trancatg = p.node("TRANCATG", "031", 273, "244, 273-298");
        Node wait031 = p.node("WAITSTEP", "031", 300, "298, 300-303");
        Node tcatbalf = p.node("TCATBALF", "032", 305, "271, 305-330");
        Node wait032 = p.node("WAITSTEP", "032", 332, "330, 332-335");
        Node closefil030 = p.node("CLOSEFIL", "030", 337, "303, 335, 337-340");
        Node readacct = p.node("READACCT", "030", 342, "340, 342-367");
        Node readcard = p.node("READCARD", "030", 369, "367, 369-394");
        Node readcust = p.node("READCUST", "030", 396, "394, 396-421");
        Node readxref = p.node("READXREF", "030", 423, "421, 423-448");
        Node waitReads = p.node("WAITSTEP", "030", 450, "448, 450-453");
        Node openfil = p.node("OPENFIL", "030", 455, "453, 455");
        p.triggers(closefil, trantype);                                    // :161-162
        p.triggers(trantype, wait030);                                     // :188-189
        p.triggers(wait030, closefil1, closefil2);                         // :215-217
        p.triggers(closefil1, trancatg);                                   // :243-244
        p.triggers(closefil2, tcatbalf);                                   // :270-271
        p.triggers(trancatg, wait031);                                     // :297-298
        p.triggers(wait031, closefil030);                                  // :302-303
        p.triggers(tcatbalf, wait032);                                     // :329-330
        p.triggers(wait032, closefil030);                                  // :334-335
        p.triggers(closefil030, readacct);                                 // :339-340
        p.triggers(readacct, readcard);                                    // :366-367
        p.triggers(readcard, readcust);                                    // :393-394
        p.triggers(readcust, readxref);                                    // :420-421
        p.triggers(readxref, waitReads);                                   // :447-448
        p.triggers(waitReads, openfil);                                    // :452-453
        return new TriggerChain(p.chain, "CA7 page 2", closefil, p.triggers, CA7 + ":159-455");
    }

    /**
     * Page 3 (:465-570): CREASTMT, TXT2PDF1 (:495), WAITSTEP and OPENFIL under 030; that OPENFIL triggers CLOSEFIL
     * 031 (:531-532) although the job's information says it triggers nothing (:138); then PRTCATBL, WAITSTEP and
     * OPENFIL under 031.
     */
    static TriggerChain ca7Page3() {
        Page p = new Page("ca7-3");
        Node closefil = p.root("CLOSEFIL", 465);
        Node creastmt = p.node("CREASTMT", "030", 470, "468, 470-495");
        Node txt2pdf1 = p.node("TXT2PDF1", "030", 497, "495, 497-522");
        Node wait030 = p.node("WAITSTEP", "030", 524, "522, 524-527");
        Node open030 = p.node("OPENFIL", "030", 529, "527, 529-532");
        Node close031 = p.node("CLOSEFIL", "031", 534, "532, 534-537");
        Node prtcatbl = p.node("PRTCATBL", "031", 539, "537, 539-564");
        Node wait031 = p.node("WAITSTEP", "031", 566, "564, 566-569");
        Node open031 = p.node("OPENFIL", "031", 569, "569");
        p.triggers(closefil, creastmt);                                    // :467-468
        p.triggers(creastmt, txt2pdf1);                                    // :494-495
        p.triggers(txt2pdf1, wait030);                                     // :521-522
        p.triggers(wait030, open030);                                      // :526-527
        p.triggers(open030, close031);                                     // :531-532
        p.triggers(close031, prtcatbl);                                    // :536-537
        p.triggers(prtcatbl, wait031);                                     // :563-564
        p.triggers(wait031, open031);                                      // :568-569
        return new TriggerChain(p.chain, "CA7 page 3", closefil, p.triggers, CA7 + ":465-570");
    }

    // -------------------------------------------------------------------------------------------------- scripts

    public static List<Script> scripts() {
        return List.of(
                script("full-batch", "run_full_batch.sh", 13, "CLOSEFIL", 17, "ACCTFILE", 20, "CARDFILE", 23, "XREFFILE",
                        26, "CUSTFILE", 29, "TRANBKP", 32, "DISCGRP", 35, "TCATBALF", 38, "TRANTYPE", 41, "DUSRSECJ",
                        47, "POSTTRAN", 51, "INTCALC", 55, "TRANBKP", 58, "COMBTRAN", 62, "TRANIDX", 66, "OPENFIL"),
                script("posting", "run_posting.sh", 13, "CLOSEFIL", 17, "ACCTFILE", 20, "TCATBALF", 23, "TRANBKP",
                        26, "POSTTRAN", 30, "TRANIDX", 34, "OPENFIL"),
                script("interest", "run_interest_calc.sh", 15, "CLOSEFIL", 19, "INTCALC", 23, "TRANBKP", 26, "COMBTRAN",
                        30, "TRANIDX", 34, "OPENFIL"),
                script("refresh", "remote_refresh.sh", 13, "CLOSEFIL", 17, "ACCTFILE", 20, "CARDFILE", 23, "XREFFILE",
                        26, "CUSTFILE", 29, "TRANFILE", 32, "DISCGRP", 35, "TCATBALF", 38, "TRANCATG", 41, "TRANTYPE",
                        44, "DUSRSECJ", 50, "OPENFIL"));
    }

    /** A script: pairs of the line of its {@code put jcl/X.jcl} and the job X. */
    private static Script script(String id, String file, Object... linesAndJobs) {
        String source = "legacy/scripts/" + file;
        List<Node> nodes = new ArrayList<>();
        for (int i = 0; i < linesAndJobs.length; i += 2) {
            int line = (Integer) linesAndJobs[i];
            String job = (String) linesAndJobs[i + 1];
            nodes.add(new Node(id + "/" + job + "@" + line, id, job, job, source + ":" + line));
        }
        return new Script(id, file, nodes, source);
    }
}
