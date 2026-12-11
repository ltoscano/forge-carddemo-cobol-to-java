package org.carddemo.architecture;

import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.core.domain.Dependency;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import javax.xml.parsers.DocumentBuilderFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.asm.ClassReader;
import org.springframework.asm.ClassVisitor;
import org.springframework.asm.FieldVisitor;
import org.springframework.asm.Label;
import org.springframework.asm.MethodVisitor;
import org.springframework.asm.Opcodes;
import org.springframework.asm.SpringAsmInfo;
import org.springframework.asm.Type;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

/**
 * Conformance rules checked on the compiled classes of every module (conformance/rules.yaml). Each failure starts
 * with {@code RULE <id>:} so that conformance/check.sh can name the rule.
 *
 * <p>The modules are read from the parent POM, their kind from the project: a module with a CONTEXT.md is a
 * context, the shared and application modules are named in conformance/modules/stack.json. The classes are read
 * from each module's target/classes, so a module missing from this module's dependencies is still checked.
 */
class ArchitectureTest {

    static final Path ROOT = Path.of("..").toAbsolutePath().normalize();

    record Module(String name, String kind, String pkg, Path classes, Set<String> pomDependencies) {
    }

    static Map<String, Module> modules;
    static JavaClasses classes;
    static String basePackage;

    @BeforeAll
    static void load() throws Exception {
        String stack = Files.readString(ROOT.resolve("conformance/modules/stack.json"));
        basePackage = jsonString(stack, "base_package");
        String shared = jsonString(stack, "shared_module");
        Set<String> apps = jsonList(stack, "application_modules");
        modules = new LinkedHashMap<>();
        for (String name : pomList(ROOT.resolve("pom.xml"), "module")) {
            if (name.equals("architecture-tests")) {
                continue;
            }
            Path dir = ROOT.resolve(name);
            String kind = name.equals(shared) ? "shared" : apps.contains(name) ? "application"
                    : Files.exists(dir.resolve("CONTEXT.md")) ? "context" : "extra";
            Set<String> deps = new TreeSet<>(pomList(dir.resolve("pom.xml"), "artifactId"));
            deps.remove(name);
            modules.put(name, new Module(name, kind, basePackage + "." + name.replace("-", ""), dir.resolve("target/classes"), deps));
        }
        List<Path> dirs = modules.values().stream().map(Module::classes).filter(Files::isDirectory).toList();
        classes = new ClassFileImporter().importPaths(dirs);
    }

    @Test
    void every_module_is_compiled_and_checked() {
        List<String> missing = modules.values().stream().filter(m -> !Files.isDirectory(m.classes())).map(Module::name).toList();
        assertThat(missing).as("RULE module-boundaries: modules without compiled classes, so not checked: run after the build").isEmpty();
        assertThat(classes).as("RULE module-boundaries: no class imported at all").isNotEmpty();
    }

    @Test
    void module_boundaries_in_bytecode() {
        List<String> violations = new ArrayList<>();
        for (JavaClass c : classes) {
            Module from = moduleOf(c.getName());
            for (Dependency d : c.getDirectDependenciesFromSelf()) {
                Module to = moduleOf(d.getTargetClass().getName());
                if (from == null || to == null || from == to) {
                    continue;
                }
                if (from.kind().equals("shared")) {
                    violations.add(d.getDescription() + " (the shared module uses no module of ours)");
                } else if (to.kind().equals("application") || to.kind().equals("extra")) {
                    violations.add(d.getDescription() + " (nothing uses an " + to.kind() + " module)");
                } else if (!from.pomDependencies().contains(to.name())) {
                    violations.add(d.getDescription() + " (" + from.name() + " does not declare " + to.name() + " in its POM)");
                }
            }
        }
        assertThat(violations).as("RULE module-boundaries: dependencies between modules that are not allowed").isEmpty();
    }

    @Test
    void a_context_uses_another_context_only_through_its_api_package() {
        List<String> violations = new ArrayList<>();
        for (JavaClass c : classes) {
            Module from = moduleOf(c.getName());
            if (from == null || !from.kind().equals("context")) {
                continue;
            }
            for (Dependency d : c.getDirectDependenciesFromSelf()) {
                String target = d.getTargetClass().getName();
                Module to = moduleOf(target);
                if (to != null && to != from && to.kind().equals("context") && !target.startsWith(to.pkg() + ".api.")) {
                    violations.add(d.getDescription());
                }
            }
        }
        assertThat(violations).as("RULE context-api-only: a context reaches into another context outside its api package").isEmpty();
    }

    @Test
    void spring_jdbc_is_the_only_data_access() {
        List<String> banned = List.of("jakarta.persistence.", "javax.persistence.", "org.hibernate.", "org.mybatis.",
                "org.jooq.", "org.springframework.orm.", "org.springframework.data.jpa.", "org.jdbi.", "io.ebean.", "com.querydsl.");
        List<String> violations = dependenciesOn(banned);
        assertThat(violations).as("RULE spring-jdbc: data access other than Spring JDBC and java.sql").isEmpty();
    }

    @Test
    void no_embedded_broker() {
        // The client jars hold a few interfaces in core.server; the broker itself is in impl and embedded.
        List<String> violations = dependenciesOn(List.of("org.apache.activemq.artemis.core.server.impl.",
                "org.apache.activemq.artemis.core.server.embedded.", "org.apache.activemq.artemis.core.server.ActiveMQServer",
                "org.apache.activemq.artemis.junit."));
        assertThat(violations).as("RULE embedded-broker-substitute: code that starts a broker in process").isEmpty();
    }

    @Test
    void character_comparison_only_in_the_core_comparators() {
        String allowed = basePackage + ".sharedcore.compare.";
        List<String> violations = new ArrayList<>();
        for (JavaClass c : classes) {
            if (c.getName().startsWith(allowed)) {
                continue;
            }
            c.getMethodCallsFromSelf().stream()
                    .filter(call -> call.getTargetOwner().isEquivalentTo(String.class)
                            && (call.getName().equals("compareTo") || call.getName().equals("compareToIgnoreCase")))
                    .forEach(call -> violations.add(call.getDescription()));
            c.getFieldAccessesFromSelf().stream()
                    .filter(a -> a.getTargetOwner().isEquivalentTo(String.class) && a.getName().equals("CASE_INSENSITIVE_ORDER"))
                    .forEach(a -> violations.add(a.getDescription()));
            c.getDirectDependenciesFromSelf().stream()
                    .filter(d -> d.getTargetClass().getName().equals("java.text.Collator"))
                    .forEach(d -> violations.add(d.getDescription()));
        }
        assertThat(violations).as("RULE collation-in-core: strings compared outside " + allowed
                + " (character keys compare in the order decided for parity, decision S3)").isEmpty();
    }

    @Test
    void no_floating_point_in_production_code() throws IOException {
        Set<String> allow = new TreeSet<>();
        try (var in = ArchitectureTest.class.getResourceAsStream("/float-allow.txt")) {
            new String(in.readAllBytes()).lines().map(String::strip).filter(l -> !l.isEmpty() && !l.startsWith("#")).forEach(allow::add);
        }
        List<String> violations = new ArrayList<>();
        for (Path file : classFiles()) {
            ClassReader reader = new ClassReader(Files.readAllBytes(file));
            String name = reader.getClassName().replace('/', '.');
            if (!allow.contains(name)) {
                reader.accept(new FloatFinder(name, violations), 0);
            }
        }
        assertThat(violations).as("RULE floating-point-amounts: float or double in production code").isEmpty();
    }

    @Test
    void every_class_is_compiled_for_java_25() throws IOException {
        List<String> violations = new ArrayList<>();
        for (Path file : classFiles()) {
            byte[] b = Files.readAllBytes(file);
            int major = ((b[6] & 0xff) << 8) | (b[7] & 0xff);
            if (major != 69) {
                violations.add(ROOT.relativize(file) + " has class file version " + major + " (Java 25 is 69)");
            }
        }
        assertThat(violations).as("RULE java-lts: classes not compiled for Java 25").isEmpty();
    }

    // ---------------------------------------------------------------------------------------------------------

    static List<String> dependenciesOn(List<String> prefixes) {
        List<String> out = new ArrayList<>();
        for (JavaClass c : classes) {
            for (Dependency d : c.getDirectDependenciesFromSelf()) {
                String t = d.getTargetClass().getName();
                if (prefixes.stream().anyMatch(t::startsWith)) {
                    out.add(d.getDescription());
                }
            }
        }
        return out;
    }

    static Module moduleOf(String className) {
        Module best = null;
        for (Module m : modules.values()) {
            if (className.startsWith(m.pkg() + ".") && (best == null || m.pkg().length() > best.pkg().length())) {
                best = m;
            }
        }
        return best;
    }

    static List<Path> classFiles() throws IOException {
        List<Path> out = new ArrayList<>();
        for (Module m : modules.values()) {
            if (Files.isDirectory(m.classes())) {
                try (Stream<Path> s = Files.walk(m.classes())) {
                    s.filter(p -> p.toString().endsWith(".class")).forEach(out::add);
                }
            }
        }
        return out;
    }

    static List<String> pomList(Path pom, String tag) {
        try {
            var doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(pom.toFile());
            List<String> out = new ArrayList<>();
            String parentTag = tag.equals("module") ? "modules" : "dependency";
            NodeList nodes = doc.getElementsByTagName(tag);
            for (int i = 0; i < nodes.getLength(); i++) {
                Element e = (Element) nodes.item(i);
                if (e.getParentNode().getNodeName().equals(parentTag)) {
                    out.add(e.getTextContent().strip());
                }
            }
            return out;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (Exception e) {
            throw new IllegalStateException("cannot read " + pom, e);
        }
    }

    static String jsonString(String json, String key) {
        Matcher m = Pattern.compile("\"" + key + "\"\\s*:\\s*\"([^\"]*)\"").matcher(json);
        if (!m.find()) {
            throw new IllegalStateException(key + " not found in stack.json");
        }
        return m.group(1);
    }

    static Set<String> jsonList(String json, String key) {
        Matcher m = Pattern.compile("\"" + key + "\"\\s*:\\s*\\[([^\\]]*)]").matcher(json);
        Set<String> out = new TreeSet<>();
        if (m.find()) {
            Matcher v = Pattern.compile("\"([^\"]+)\"").matcher(m.group(1));
            while (v.find()) {
                out.add(v.group(1));
            }
        }
        return out;
    }

    /** Reports every use of float or double: declared types, local variables, constants, opcodes, calls. */
    static final class FloatFinder extends ClassVisitor {

        private static final Set<Integer> OPCODES = Set.of(
                Opcodes.FCONST_0, Opcodes.FCONST_1, Opcodes.FCONST_2, Opcodes.DCONST_0, Opcodes.DCONST_1,
                Opcodes.FLOAD, Opcodes.DLOAD, Opcodes.FSTORE, Opcodes.DSTORE, Opcodes.FALOAD, Opcodes.DALOAD,
                Opcodes.FASTORE, Opcodes.DASTORE, Opcodes.FADD, Opcodes.DADD, Opcodes.FSUB, Opcodes.DSUB,
                Opcodes.FMUL, Opcodes.DMUL, Opcodes.FDIV, Opcodes.DDIV, Opcodes.FREM, Opcodes.DREM,
                Opcodes.FNEG, Opcodes.DNEG, Opcodes.I2F, Opcodes.I2D, Opcodes.L2F, Opcodes.L2D, Opcodes.F2I,
                Opcodes.F2L, Opcodes.F2D, Opcodes.D2I, Opcodes.D2L, Opcodes.D2F, Opcodes.FCMPL, Opcodes.FCMPG,
                Opcodes.DCMPL, Opcodes.DCMPG, Opcodes.FRETURN, Opcodes.DRETURN);

        private final String owner;
        private final List<String> out;

        FloatFinder(String owner, List<String> out) {
            super(SpringAsmInfo.ASM_VERSION);
            this.owner = owner;
            this.out = out;
        }

        static boolean floating(Type t) {
            Type e = t.getSort() == Type.ARRAY ? t.getElementType() : t;
            return e.getSort() == Type.FLOAT || e.getSort() == Type.DOUBLE
                    || (e.getSort() == Type.OBJECT && (e.getInternalName().equals("java/lang/Float") || e.getInternalName().equals("java/lang/Double")));
        }

        static boolean floatingMethod(String descriptor) {
            Type m = Type.getMethodType(descriptor);
            if (floating(m.getReturnType())) {
                return true;
            }
            for (Type a : m.getArgumentTypes()) {
                if (floating(a)) {
                    return true;
                }
            }
            return false;
        }

        @Override
        public FieldVisitor visitField(int access, String name, String descriptor, String signature, Object value) {
            if (floating(Type.getType(descriptor))) {
                out.add(owner + "." + name + ": field of type " + Type.getType(descriptor).getClassName());
            }
            return null;
        }

        @Override
        public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
            String where = owner + "." + name;
            if (floatingMethod(descriptor)) {
                out.add(where + ": parameter or result of type float/double " + descriptor);
            }
            return new MethodVisitor(SpringAsmInfo.ASM_VERSION) {
                @Override
                public void visitInsn(int opcode) {
                    check(opcode);
                }

                @Override
                public void visitVarInsn(int opcode, int var) {
                    check(opcode);
                }

                private void check(int opcode) {
                    if (OPCODES.contains(opcode)) {
                        out.add(where + ": floating-point opcode " + opcode);
                    }
                }

                @Override
                public void visitLdcInsn(Object value) {
                    if (value instanceof Float || value instanceof Double) {
                        out.add(where + ": floating-point constant " + value);
                    }
                }

                @Override
                public void visitMethodInsn(int opcode, String o, String n, String d, boolean itf) {
                    if (floatingMethod(d)) {
                        out.add(where + ": calls " + o.replace('/', '.') + "." + n + d);
                    }
                }

                @Override
                public void visitFieldInsn(int opcode, String o, String n, String d) {
                    if (floating(Type.getType(d))) {
                        out.add(where + ": uses field " + o.replace('/', '.') + "." + n);
                    }
                }

                @Override
                public void visitLocalVariable(String n, String d, String s, Label start, Label end, int index) {
                    if (floating(Type.getType(d))) {
                        out.add(where + ": local variable " + n + " of type " + Type.getType(d).getClassName());
                    }
                }
            };
        }
    }
}
