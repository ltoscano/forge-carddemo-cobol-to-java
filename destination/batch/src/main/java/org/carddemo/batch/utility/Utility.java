package org.carddemo.batch.utility;

import java.net.URI;
import java.util.Locale;
import java.util.Optional;

/**
 * A system utility a job step executes ({@code EXEC PGM=IDCAMS}, {@code SORT}, {@code IEFBR14}, {@code IEBGENER},
 * {@code SDSF}): only the statements the jobs of the legacy write are understood; any other is refused with return
 * code 12 (IDCAMS, IEBGENER, SDSF) or 16 (SORT), with a line in the job log saying what was not understood. The SUM
 * statement of SORT is written by no job of the legacy (decision JR9). IEBGENER was left by #44 to the first unit
 * that runs a job with it (decision JRR3): this one, for {@code DUSRSECJ.jcl} and {@code DEFGDGD.jcl}. FTP and
 * IKJEFT1B (TSO in batch, with the one command {@code %TXT2PDF}) are the external edges of jobs FTPJCLS and TXT2PDF1
 * (decision S15). SDSF sends the operator commands of the jobs to the online region (decision S5). IKJEFT01 is TSO in
 * batch as IKJEFT1B, for the DSN commands of the DB2 jobs MNTTRDB2 and TRANEXTR (unit batch-jobs-ims-db2).
 */
public interface Utility {

    /** Runs the step; returns its return code. */
    int run(UtilityStep step);

    /** The utility of a program name, if it is one; none of them needs an FTP endpoint but FTP. */
    static Optional<Utility> of(String program) {
        return of(program, Optional.empty());
    }

    /** The utility of a program name, if it is one; FTP sends to {@code ftp}, the endpoint of the configuration. */
    static Optional<Utility> of(String program, Optional<FtpEndpoint> ftp) {
        return of(program, ftp, Optional.empty());
    }

    /** The same; SDSF sends its operator commands to {@code region}, the base URL of the online region. */
    static Optional<Utility> of(String program, Optional<FtpEndpoint> ftp, Optional<URI> region) {
        return switch (program.toUpperCase(Locale.ROOT)) {
            case "IEFBR14" -> Optional.of(step -> 0);
            case "IDCAMS" -> Optional.of(new Idcams());
            case "SORT" -> Optional.of(new Sort());
            case "FTP" -> Optional.of(new Ftp(ftp));
            case "IKJEFT1B", "IKJEFT01" -> Optional.of(new Tso());
            case "IEBGENER" -> Optional.of(new Iebgener());
            case "SDSF" -> Optional.of(new Sdsf(region));
            default -> Optional.empty();
        };
    }
}
