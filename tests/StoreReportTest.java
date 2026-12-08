// Task 5 - Fix StoreReport without abusing static. Do not edit.
// Everything is found with reflection, so this test works with any correct fix.
public class StoreReportTest {
    static final Class<?> R = StoreReport.class;

    static int reports() throws Exception {
        return (Integer) Check.callStatic(R, "getReportsPrinted", new Class<?>[] {});
    }

    // Calls the header method for one report, however it was fixed:
    // instance printHeader(), or printHeader(StoreReport r), or printHeader(String name).
    static void header(StoreReport r) throws Exception {
        for (java.lang.reflect.Method m : R.getDeclaredMethods()) {
            if (!m.getName().equals("printHeader")) {
                continue;
            }
            m.setAccessible(true);
            Object target = Check.isStatic(m) ? null : r;
            Class<?>[] p = m.getParameterTypes();
            if (p.length == 0 && target != null) {
                m.invoke(target);
                return;
            }
            if (p.length == 1 && p[0] == R) {
                m.invoke(target, r);
                return;
            }
            if (p.length == 1 && p[0] == String.class) {
                m.invoke(target, Check.value(r, "storeName"));
                return;
            }
        }
        if (Check.hasMethodNamed(R, "printHeader")) {
            throw new RuntimeException("printHeader() is static with no store - it cannot know which name to print");
        }
        throw new RuntimeException("method printHeader not found");
    }

    static String oneReport(StoreReport r, String name, int expectedCount) throws Exception {
        String out = Check.captureOut(() -> header(r));
        String d = Check.sameLines(new String[] {"=== " + name + " ==="}, out);
        if (d != null) return "report \"" + name + "\": " + d;
        d = Check.same(expectedCount, reports());
        return d == null ? null : "after report \"" + name + "\", getReportsPrinted() " + d;
    }

    public static void main(String[] args) {
        System.out.println("=== Task 5: StoreReport ===");

        Check.check("compiles", true, null);

        Check.test("java StoreReport prints the right 2 lines", () -> {
            java.lang.reflect.Method main = Check.method(R, "main", String[].class);
            if (main == null || !Check.isStatic(main)) return "public static void main(String[] args) not found";
            String out = Check.captureOut(() -> main.invoke(null, (Object) new String[0]));
            return Check.sameLines(new String[] {"=== Campus Store ===", "Reports printed: 1"}, out);
        });

        Check.test("storeName is not static; reportsPrinted and getReportsPrinted() are static", () -> {
            java.lang.reflect.Field name = Check.field(R, "storeName");
            if (name == null) return "field storeName not found";
            if (Check.isStatic(name)) return "storeName is static - two stores would share one name";
            java.lang.reflect.Field count = Check.field(R, "reportsPrinted");
            if (count == null) return "field reportsPrinted not found";
            if (!Check.isStatic(count)) return "reportsPrinted must stay static";
            java.lang.reflect.Method get = Check.method(R, "getReportsPrinted");
            if (get == null) return "method getReportsPrinted() not found";
            if (!Check.isStatic(get)) return "getReportsPrinted() must stay static";
            return null;
        });

        Check.test("two reports print their own names, and the counter goes up by 1 each", () -> {
            StoreReport north = Check.create(StoreReport.class, new Class<?>[] {String.class}, "North Shop");
            StoreReport south = Check.create(StoreReport.class, new Class<?>[] {String.class}, "South Shop");
            int before = reports();
            String d = oneReport(north, "North Shop", before + 1);
            if (d == null) d = oneReport(south, "South Shop", before + 2);
            return d;
        });

        Check.finish();
    }
}
