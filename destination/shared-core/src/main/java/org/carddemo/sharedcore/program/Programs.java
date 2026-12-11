package org.carddemo.sharedcore.program;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.ServiceLoader;

/**
 * How a test, or the batch and online applications, find the implementation of a legacy program by its name. A
 * program is registered by one resource of its module, named as the program:
 * {@code META-INF/carddemo/programs/<PROGRAM>}, whose one line is the name of the class that implements
 * {@link BatchProgram} or {@link OnlineProgram}. One file per program, so that two programs of a module translated
 * at the same time never edit the same file (decision M72). Programs registered earlier for {@link ServiceLoader}
 * ({@code META-INF/services}) are found too. A name with no implementation is not an error here; the caller decides.
 * A parity test fails with {@link #notTranslated}: never a skip.
 */
public final class Programs {

    /** Where a module registers a program: this folder, a file named as the program. */
    public static final String REGISTRY = "META-INF/carddemo/programs/";

    private Programs() {
    }

    public static Optional<BatchProgram> batch(String name) {
        return find(BatchProgram.class, name);
    }

    public static Optional<OnlineProgram> online(String name) {
        return find(OnlineProgram.class, name);
    }

    /** The failure message of a test whose program has no implementation. */
    public static String notTranslated(String name) {
        return name.toUpperCase(Locale.ROOT) + " is not translated yet";
    }

    private static String nameOf(Object p) {
        return p instanceof BatchProgram b ? b.name() : ((OnlineProgram) p).name();
    }

    private static <P> Optional<P> find(Class<P> type, String name) {
        String wanted = name.toUpperCase(Locale.ROOT);
        List<P> found = new ArrayList<>();
        for (P p : ServiceLoader.load(type)) {
            if (wanted.equals(nameOf(p))) {
                found.add(p);
            }
        }
        ClassLoader loader = Thread.currentThread().getContextClassLoader() != null
                ? Thread.currentThread().getContextClassLoader() : Programs.class.getClassLoader();
        try {
            for (URL u : Collections.list(loader.getResources(REGISTRY + wanted))) {
                String className;
                try (InputStream in = u.openStream()) {
                    className = new String(in.readAllBytes(), StandardCharsets.UTF_8).strip();
                }
                Object p = Class.forName(className, true, loader).getDeclaredConstructor().newInstance();
                if (!(p instanceof BatchProgram) && !(p instanceof OnlineProgram)) {
                    throw new IllegalStateException(u + " names " + className + ", which is neither a BatchProgram nor an OnlineProgram");
                }
                if (!wanted.equals(nameOf(p))) {
                    throw new IllegalStateException(u + " registers " + className + ", whose name() is " + nameOf(p) + ", not " + wanted);
                }
                if (type.isInstance(p) && found.stream().noneMatch(f -> f.getClass() == p.getClass())) {
                    found.add(type.cast(p));
                }
            }
        } catch (IOException | ReflectiveOperationException e) {
            throw new IllegalStateException("the registration of " + wanted + " cannot be read: " + e, e);
        }
        if (found.size() > 1) {
            throw new IllegalStateException("two implementations of " + wanted + ": " + found.get(0).getClass().getName()
                    + " and " + found.get(1).getClass().getName());
        }
        return found.stream().findFirst();
    }
}
