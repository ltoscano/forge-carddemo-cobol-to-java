package org.carddemo.batch.jcl;

import java.util.List;
import java.util.Optional;

/**
 * One DD statement of a job step: the DD name and what it points to. A concatenation (a DD followed by unnamed DDs,
 * {@code legacy/app/jcl/COMBTRAN.jcl:23-26}) has several parts, read one after the other; every other DD has one.
 *
 * @param name  the DD name ({@code PRC001.FILEIN} of an overridden procedure DD is written {@code FILEIN} on the
 *              procedure step)
 * @param parts what the DD points to, in order
 */
public record Dd(String name, List<Part> parts) {

    public Dd {
        parts = List.copyOf(parts);
        if (parts.isEmpty()) {
            throw new IllegalArgumentException("DD " + name + " points to nothing");
        }
    }

    /** What a DD (or one part of a concatenation) points to. */
    public sealed interface Part permits DataSet, Sysout, InternalReader, InStream, Dummy {
    }

    /** {@code SYSOUT=*}: the output of the job (the spool). */
    public record Sysout() implements Part {
    }

    /**
     * {@code SYSOUT=(class,INTRDR)}: the internal reader of JES ({@code legacy/app/jcl/INTRDRJ1.JCL:18}). What the step
     * writes there is a job, which the system reads and runs when the step ends ({@code org.carddemo.batch.intrdr}).
     * Its records have the fixed length {@code lrecl} of the DCB of the DD (80, card images).
     */
    public record InternalReader(String sysoutClass, int lrecl) implements Part {
    }

    /** {@code DD DUMMY}: no dataset; read, it is at its end at once ({@code legacy/app/jcl/DUSRSECJ.jcl:52}). */
    public record Dummy() implements Part {
    }

    /** {@code DD *}: in-stream data, one line per card, as written in the job. */
    public record InStream(List<String> cards) implements Part {

        public InStream {
            cards = List.copyOf(cards);
        }
    }

    /**
     * {@code DSN=...,DISP=...}: a catalogued dataset. {@code generation} is the relative generation of a generation
     * data group ({@code DSN=base(+1)} is {@code base} with generation 1); empty for any other dataset.
     * {@code recfm} and {@code lrecl} are the record format and length of the dataset: from the DCB of the DD that
     * creates it, or, for a sequential dataset a utility reads, from the DD that created it in its own job (the
     * source says which); {@code lrecl} 0 where no step needs it (a program knows its records from its FD).
     */
    public record DataSet(String dsn, Optional<Integer> generation, Disp disp, String recfm, int lrecl) implements Part {

        /** The name with its relative generation, as written in the job: {@code AWS.M2.CARDDEMO.DALYREJS(+1)}. */
        public String written() {
            return generation.map(g -> dsn + "(" + (g > 0 ? "+" : "") + g + ")").orElse(dsn);
        }
    }

    /** The status of a dataset at allocation. */
    public enum Status { NEW, OLD, SHR, MOD }

    /** What is done with a dataset at the end of the step. */
    public enum Action { KEEP, CATLG, DELETE, PASS }

    /**
     * {@code DISP=(status,normal,abnormal)}. Omitted subparameters take the defaults of JCL: the normal disposition is
     * DELETE for a NEW dataset and KEEP for one that existed; the abnormal disposition is the normal one.
     */
    public record Disp(Status status, Action normal, Action abnormal) {

        public static Disp of(Status status) {
            Action normal = status == Status.NEW ? Action.DELETE : Action.KEEP;
            return new Disp(status, normal, normal);
        }

        public static Disp of(Status status, Action normal) {
            return new Disp(status, normal, normal);
        }

        /** DISP=SHR. */
        public static final Disp SHR = of(Status.SHR);
        /** DISP=(NEW,CATLG,DELETE). */
        public static final Disp NEW_CATLG_DELETE = new Disp(Status.NEW, Action.CATLG, Action.DELETE);
        /** DISP=(MOD,DELETE,DELETE). */
        public static final Disp MOD_DELETE_DELETE = new Disp(Status.MOD, Action.DELETE, Action.DELETE);
        /** DISP=(MOD,DELETE): the abnormal disposition is the normal one, DELETE. */
        public static final Disp MOD_DELETE = of(Status.MOD, Action.DELETE);
        /** DISP=(NEW,CATLG): the abnormal disposition is the normal one, CATLG ({@code DEFGDGD.jcl:41}). */
        public static final Disp NEW_CATLG = of(Status.NEW, Action.CATLG);
        /** DISP=OLD. */
        public static final Disp OLD = of(Status.OLD);
        /** DISP=(OLD,KEEP,KEEP): a GSAM output of UNLDGSAM ({@code UNLDGSAM.JCL:36-40}). */
        public static final Disp OLD_KEEP_KEEP = new Disp(Status.OLD, Action.KEEP, Action.KEEP);
        /** DISP=(OLD,DELETE,DELETE): the delete step of UNLDPADB, which needs the datasets to exist ({@code UNLDPADB.JCL:33-36}). */
        public static final Disp OLD_DELETE_DELETE = new Disp(Status.OLD, Action.DELETE, Action.DELETE);
    }

    // --- the forms the jobs of the legacy use

    /** {@code DD DISP=SHR,DSN=dsn}. */
    public static Dd shr(String name, String dsn) {
        return new Dd(name, List.of(new DataSet(dsn, Optional.empty(), Disp.SHR, "", 0)));
    }

    /** {@code DD DISP=SHR,DSN=dsn}, a sequential dataset a utility reads, with the attributes it was created with. */
    public static Dd shr(String name, String dsn, String recfm, int lrecl) {
        return new Dd(name, List.of(new DataSet(dsn, Optional.empty(), Disp.SHR, recfm, lrecl)));
    }

    /** {@code DD DISP=SHR,DSN=base(generation)}, with the attributes the generation was created with. */
    public static Dd shrGeneration(String name, String base, int generation, String recfm, int lrecl) {
        return new Dd(name, List.of(generationPart(base, generation, Disp.SHR, recfm, lrecl)));
    }

    /** {@code DD DISP=(NEW,CATLG,DELETE),DCB=(RECFM=recfm,LRECL=lrecl),DSN=dsn}. */
    public static Dd create(String name, String dsn, String recfm, int lrecl) {
        return new Dd(name, List.of(new DataSet(dsn, Optional.empty(), Disp.NEW_CATLG_DELETE, recfm, lrecl)));
    }

    /** {@code DD DISP=(NEW,CATLG,DELETE),DCB=(RECFM=recfm,LRECL=lrecl),DSN=base(generation)}. */
    public static Dd createGeneration(String name, String base, int generation, String recfm, int lrecl) {
        return new Dd(name, List.of(generationPart(base, generation, Disp.NEW_CATLG_DELETE, recfm, lrecl)));
    }

    /** {@code DD DISP=disp,DCB=(RECFM=recfm,LRECL=lrecl),DSN=base(generation)} with another disposition than the usual one. */
    public static Dd createGeneration(String name, String base, int generation, Disp disp, String recfm, int lrecl) {
        return new Dd(name, List.of(generationPart(base, generation, disp, recfm, lrecl)));
    }

    /** {@code DD DISP=disp,DSN=dsn} with any other disposition ({@code (MOD,DELETE,DELETE)} of a delete step). */
    public static Dd dataset(String name, String dsn, Disp disp) {
        return new Dd(name, List.of(new DataSet(dsn, Optional.empty(), disp, "", 0)));
    }

    /** {@code DD DISP=disp,DSN=dsn} of a sequential dataset with the record format and length that describe it. */
    public static Dd dataset(String name, String dsn, Disp disp, String recfm, int lrecl) {
        return new Dd(name, List.of(new DataSet(dsn, Optional.empty(), disp, recfm, lrecl)));
    }

    /** {@code DD DUMMY}. */
    public static Dd dummy(String name) {
        return new Dd(name, List.of(new Dummy()));
    }

    /** {@code DD SYSOUT=*}. */
    public static Dd sysout(String name) {
        return new Dd(name, List.of(new Sysout()));
    }

    /** {@code DD SYSOUT=(sysoutClass,INTRDR),DCB=(LRECL=lrecl,...)}. */
    public static Dd internalReader(String name, String sysoutClass, int lrecl) {
        return new Dd(name, List.of(new InternalReader(sysoutClass, lrecl)));
    }

    /** {@code DD *}, followed by its cards. */
    public static Dd inStream(String name, String... cards) {
        return new Dd(name, List.of(new InStream(List.of(cards))));
    }

    /** A DD followed by unnamed DDs: one DD name over several datasets, read in order. */
    public static Dd concatenation(String name, Dd... dds) {
        return new Dd(name, java.util.Arrays.stream(dds).flatMap(d -> d.parts().stream()).toList());
    }

    public static DataSet generationPart(String base, int generation, Disp disp, String recfm, int lrecl) {
        return new DataSet(base, Optional.of(generation), disp, recfm, lrecl);
    }
}
