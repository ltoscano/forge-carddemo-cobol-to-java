package org.carddemo.batch.utility;

/**
 * The FTP server the FTP steps send to, from the configuration ({@code carddemo.batch.ftp.*}): it takes the place of
 * the server, user and password the job writes in its input, which are those of the legacy site
 * ({@code legacy/app/jcl/FTPJCL.JCL:33-35}; decision S15).
 */
public record FtpEndpoint(String host, int port, String user, String password) {

    @Override
    public String toString() {
        return host + ":" + port + " as " + user;
    }
}
