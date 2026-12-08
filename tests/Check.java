// Helper for all tests and scripts. Do not edit.
public class Check {
    // One check. Return null when it passes, or a short reason when it fails.
    interface Body {
        String run() throws Exception;
    }

    // Code that prints something (used by captureOut).
    interface Code {
        void run() throws Exception;
    }

    static int checks = 0;
    static int passed = 0;

    static void check(String name, boolean ok, String detail) {
        checks++;
        if (ok) {
            passed++;
            System.out.println("[x] " + name);
        } else {
            System.out.println("[ ] " + name + (detail == null ? "" : " - " + detail));
        }
    }

    // Runs one check. An exception is a failed check, not a crash.
    static void test(String name, Body body) {
        String detail;
        try {
            detail = body.run();
        } catch (Throwable e) {
            detail = reason(e);
        }
        check(name, detail == null, detail);
    }

    static String reason(Throwable e) {
        while ((e instanceof java.lang.reflect.InvocationTargetException
                || e.getClass() == RuntimeException.class && e.getCause() != null)
                && e.getCause() != null) {
            e = e.getCause();
        }
        if (e.getClass() == RuntimeException.class) {
            return e.getMessage();
        }
        return "threw " + e.getClass().getSimpleName() + (e.getMessage() == null ? "" : ": " + e.getMessage());
    }

    static boolean near(double a, double b) {
        return Math.abs(a - b) < 0.001;
    }

    // Returns null when equal, or "expected X, got Y".
    static String same(Object expected, Object got) {
        boolean ok;
        if (expected instanceof Double && got instanceof Double) {
            ok = near((Double) expected, (Double) got);
        } else {
            ok = expected == null ? got == null : expected.equals(got);
        }
        return ok ? null : "expected " + show(expected) + ", got " + show(got);
    }

    static String show(Object o) {
        return o instanceof String ? "\"" + o + "\"" : String.valueOf(o);
    }

    // ---------- field and method lookup (reflection) ----------

    // The field, or null when it does not exist.
    static java.lang.reflect.Field field(Class<?> c, String name) {
        try {
            java.lang.reflect.Field f = c.getDeclaredField(name);
            f.setAccessible(true);
            return f;
        } catch (NoSuchFieldException e) {
            return null;
        }
    }

    // The method with these parameter types, or null when it does not exist.
    static java.lang.reflect.Method method(Class<?> c, String name, Class<?>... types) {
        try {
            java.lang.reflect.Method m = c.getDeclaredMethod(name, types);
            m.setAccessible(true);
            return m;
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

    // true when the class has any method with this name.
    static boolean hasMethodNamed(Class<?> c, String name) {
        for (java.lang.reflect.Method m : c.getDeclaredMethods()) {
            if (m.getName().equals(name)) {
                return true;
            }
        }
        return false;
    }

    static boolean isStatic(java.lang.reflect.Member m) {
        return java.lang.reflect.Modifier.isStatic(m.getModifiers());
    }

    static boolean isFinal(java.lang.reflect.Member m) {
        return java.lang.reflect.Modifier.isFinal(m.getModifiers());
    }

    static boolean isPrivate(java.lang.reflect.Member m) {
        return java.lang.reflect.Modifier.isPrivate(m.getModifiers());
    }

    // "withVat(double)"
    static String signature(String name, Class<?>... types) {
        String list = "";
        for (int i = 0; i < types.length; i++) {
            list += (i > 0 ? ", " : "") + types[i].getSimpleName();
        }
        return name + "(" + list + ")";
    }

    // Reads a static field. Fails with a clear reason when it is missing or not static.
    static Object staticValue(Class<?> c, String name) throws Exception {
        java.lang.reflect.Field f = field(c, name);
        if (f == null) {
            throw new RuntimeException("field " + name + " not found");
        }
        if (!isStatic(f)) {
            throw new RuntimeException(name + " is not static - every object has its own copy");
        }
        return f.get(null);
    }

    // Reads an instance field of one object.
    static Object value(Object obj, String name) throws Exception {
        java.lang.reflect.Field f = field(obj.getClass(), name);
        if (f == null) {
            throw new RuntimeException("field " + name + " not found");
        }
        return f.get(obj);
    }

    // Calls a static method. Fails with a clear reason when it is missing or not static.
    static Object callStatic(Class<?> c, String name, Class<?>[] types, Object... args) throws Exception {
        java.lang.reflect.Method m = method(c, name, types);
        if (m == null) {
            throw new RuntimeException("method " + signature(name, types) + " not found");
        }
        if (!isStatic(m)) {
            throw new RuntimeException(signature(name, types) + " is not static");
        }
        return m.invoke(null, args);
    }

    // Calls a constructor by its parameter types (so a test compiles even when it is missing).
    static <T> T create(Class<T> c, Class<?>[] types, Object... args) throws Exception {
        java.lang.reflect.Constructor<T> k;
        try {
            k = c.getDeclaredConstructor(types);
        } catch (NoSuchMethodException e) {
            throw new RuntimeException("constructor " + signature(c.getSimpleName(), types) + " not found");
        }
        k.setAccessible(true);
        return k.newInstance(args);
    }

    // ---------- output ----------

    // Runs code and returns what it printed. System.out is always restored.
    static String captureOut(Code code) throws Exception {
        java.io.PrintStream original = System.out;
        java.io.ByteArrayOutputStream buffer = new java.io.ByteArrayOutputStream();
        System.setOut(new java.io.PrintStream(buffer, true));
        try {
            code.run();
        } finally {
            System.out.flush();
            System.setOut(original);
        }
        return buffer.toString().replace("\r\n", "\n");
    }

    // Trimmed lines, without empty lines at the end.
    static String[] lines(String text) {
        String[] raw = text.replace("\r\n", "\n").split("\n", -1);
        int n = raw.length;
        while (n > 0 && raw[n - 1].trim().isEmpty()) {
            n--;
        }
        String[] result = new String[n];
        for (int i = 0; i < n; i++) {
            result[i] = raw[i].trim();
        }
        return result;
    }

    // Returns null when the output has exactly these lines.
    static String sameLines(String[] expected, String output) {
        String[] got = lines(output);
        for (int i = 0; i < expected.length; i++) {
            if (i >= got.length) {
                return "line " + (i + 1) + ": expected \"" + expected[i] + "\", got nothing";
            }
            if (!expected[i].equals(got[i])) {
                return "line " + (i + 1) + ": expected \"" + expected[i] + "\", got \"" + got[i] + "\"";
            }
        }
        if (got.length > expected.length) {
            return "extra line " + (expected.length + 1) + ": \"" + got[expected.length] + "\"";
        }
        return null;
    }

    // ---------- source code ----------

    // Source code of a file without comments. Line breaks are kept, so line numbers stay the same.
    static String sourceOf(String path) {
        String text;
        try {
            text = new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(path)), "UTF-8");
        } catch (java.io.IOException e) {
            return "";
        }
        text = text.replace("\r\n", "\n");
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(?s)/\\*.*?\\*/").matcher(text);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            m.appendReplacement(sb, m.group().replaceAll("[^\n]", " "));
        }
        m.appendTail(sb);
        return sb.toString().replaceAll("//[^\n]*", " ");
    }

    static int count(String text, String regex) {
        java.util.regex.Matcher m = java.util.regex.Pattern.compile(regex).matcher(text);
        int n = 0;
        while (m.find()) {
            n++;
        }
        return n;
    }

    // ---------- status ----------

    // The task has nothing yet. Prints the reason and NOT STARTED.
    static void notStarted(String why) {
        System.out.println(why);
        System.out.println();
        System.out.println("NOT STARTED");
        System.exit(1);
    }

    // Prints the task status as the last line. Exit code 0 only for DONE.
    static void finish() {
        System.out.println();
        if (checks > 0 && passed == checks) {
            System.out.println("DONE");
            System.exit(0);
        }
        System.out.println("INCOMPLETE (" + passed + "/" + checks + " checks)");
        System.exit(1);
    }

    // Used by check-main.sh:
    //   java Check --compare <outputFile> <line...>   compare program output line by line
    public static void main(String[] args) throws Exception {
        if (args.length >= 2 && args[0].equals("--compare")) {
            String output = new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(args[1])), "UTF-8");
            String[] got = lines(output);
            int n = args.length - 2;
            for (int i = 0; i < n; i++) {
                String want = args[i + 2];
                String have = i < got.length ? got[i] : null;
                check("line " + (i + 1) + ": " + want, want.equals(have),
                        "expected \"" + want + "\", got " + (have == null ? "nothing" : "\"" + have + "\""));
            }
            check("no extra lines", got.length <= n,
                    got.length > n ? "got extra line \"" + got[n] + "\"" : null);
            finish();
        }
        System.out.println("Usage: java Check --compare <file> <line...>");
        System.exit(2);
    }
}
