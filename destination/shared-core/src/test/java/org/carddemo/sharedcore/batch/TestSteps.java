package org.carddemo.sharedcore.batch;

import java.io.BufferedReader;
import java.io.StringReader;
import java.lang.reflect.Proxy;
import java.time.Clock;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javax.sql.DataSource;
import org.carddemo.sharedcore.program.Abend;
import org.carddemo.sharedcore.program.Dataset;
import org.carddemo.sharedcore.program.JobStep;
import org.carddemo.sharedcore.program.Platform;
import org.carddemo.sharedcore.program.Responses;

/**
 * A job step for the unit tests of this package: the job log and the calls of the platform kept in {@link #log},
 * the statements announced to the test hook kept in {@link #announced}, the answers forced by {@link #force}. No
 * database: the files of these tests are in memory or on a temporary directory.
 */
public final class TestSteps {

    /** Every line DISPLAYed, and "abend code timing" for a call of CEE3ABD. */
    public final List<String> log = new ArrayList<>();
    /** Every statement announced, as "VERB DD". */
    public final List<String> announced = new ArrayList<>();
    private final Map<String, String> forced = new LinkedHashMap<>();
    private final Map<String, Dataset> datasets = new LinkedHashMap<>();

    /** The next statement {@code verb} on {@code dd} answers {@code status} (once). */
    public TestSteps force(String verb, String dd, String status) {
        forced.put(verb + " " + dd, status);
        return this;
    }

    public TestSteps dataset(Dataset d) {
        datasets.put(d.ddName(), d);
        return this;
    }

    public JobStep step() {
        DataSource noDatabase = (DataSource) Proxy.newProxyInstance(TestSteps.class.getClassLoader(), new Class<?>[] {DataSource.class},
                (proxy, method, args) -> {
                    throw new AssertionError("the database is used: " + method.getName());
                });
        Platform platform = new Platform() {
            @Override
            public Abend abend(int code, int timing) {
                log.add("abend " + code + " " + timing);
                throw new Abend(Integer.toString(code), timing);
            }

            @Override
            public void waitCentiseconds(long centiseconds) {
                throw new AssertionError("no wait in these tests");
            }
        };
        Responses responses = (command, resource) -> {
            announced.add(command + " " + resource);
            String s = forced.remove(command + " " + resource);
            return s == null ? Optional.empty() : Optional.of(new Responses.Forced(s, Map.of()));
        };
        return new JobStep("TESTPROG", Optional.empty(), Clock.systemUTC(), new BufferedReader(new StringReader("")), datasets,
                log::add, platform, noDatabase, responses);
    }
}
