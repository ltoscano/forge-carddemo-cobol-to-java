package org.carddemo.batch;

import jakarta.jms.ConnectionFactory;
import java.net.URI;
import java.nio.file.Path;
import java.time.Clock;
import java.util.Optional;
import javax.sql.DataSource;
import org.carddemo.batch.dataset.Catalog;
import org.carddemo.batch.intrdr.InternalReader;
import org.carddemo.batch.intrdr.JobsQueue;
import org.carddemo.batch.runner.Intrdr;
import org.carddemo.batch.runner.JobRunner;
import org.carddemo.batch.runner.LanguageEnvironment;
import org.carddemo.batch.utility.FtpEndpoint;
import org.carddemo.sharedcore.file.table.TableMap;
import org.carddemo.sharedcore.program.Platform;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * The runner of the jobs and what it needs: the catalog of datasets (sequential files under
 * {@code carddemo.batch.datasets}, the volume {@code datasets} of the batch service; clusters as the tables of the
 * database), the spool folder of the job logs, the clock (the system clock unless the context gives a
 * {@link Clock}), the platform services, the FTP endpoint the FTP steps send to ({@code carddemo.batch.ftp.*},
 * decision S15; none when its host is empty), and the online region the SDSF steps send their operator commands to
 * ({@code carddemo.batch.online.url}, decision S5; none when empty); the internal reader, which runs the jobs a step
 * writes to {@code SYSOUT=(class,INTRDR)} and those read from the queue JOBS of the broker ({@code spring.artemis.*}).
 */
@Configuration
public class BatchConfiguration {

    @Bean
    Catalog catalog(@Value("${carddemo.batch.datasets}") Path datasets, DataSource dataSource) {
        return new Catalog(datasets, TableMap.fromResource(), new JdbcTemplate(dataSource));
    }

    @Bean
    JobRunner jobRunner(Catalog catalog, DataSource dataSource, ObjectProvider<Clock> clock,
            @Value("${carddemo.batch.spool}") Path spool,
            @Value("${carddemo.batch.ftp.host:}") String ftpHost, @Value("${carddemo.batch.ftp.port:21}") int ftpPort,
            @Value("${carddemo.batch.ftp.user:}") String ftpUser, @Value("${carddemo.batch.ftp.password:}") String ftpPassword,
            @Value("${carddemo.batch.online.url:}") String onlineUrl, ObjectProvider<InternalReader> internalReader) {
        Platform platform = new LanguageEnvironment();
        Optional<FtpEndpoint> ftp = ftpHost.isBlank() ? Optional.empty()
                : Optional.of(new FtpEndpoint(ftpHost, ftpPort, ftpUser, ftpPassword));
        Optional<URI> region = onlineUrl.isBlank() ? Optional.empty() : Optional.of(URI.create(onlineUrl));
        Intrdr intrdr = (source, cards) -> internalReader.getObject().submit(source, cards);
        return new JobRunner(catalog, dataSource, clock.getIfAvailable(Clock::systemDefaultZone), platform, spool, ftp, region,
                Optional.of(intrdr));
    }

    /** The internal reader: the jobs it reads run as Spring Batch jobs, one at a time. */
    @Bean(destroyMethod = "close")
    InternalReader internalReader(BatchJobs jobs, @Value("${carddemo.batch.spool}") Path spool) {
        return new InternalReader(definition -> jobs.result(jobs.launch(definition).getId()), spool);
    }

    /** The reader of the queue JOBS on the broker; started only by {@code --internal-reader} ({@link JobCommand}). */
    @Bean(destroyMethod = "close")
    JobsQueue jobsQueue(ConnectionFactory connectionFactory, InternalReader internalReader) {
        return new JobsQueue(connectionFactory, internalReader);
    }
}
