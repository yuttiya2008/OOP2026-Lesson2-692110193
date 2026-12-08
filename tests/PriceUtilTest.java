// Task 4 - Utility class PriceUtil. Do not edit.
// The methods are called with reflection, so this test compiles with the
// starter code and can tell you what is missing.
public class PriceUtilTest {
    static final Class<?> U = PriceUtil.class;
    static final Class<?>[] D = {double.class};
    static final Class<?>[] DI = {double.class, int.class};

    static String discount(double price, int percent, double expected) throws Exception {
        Object got = Check.callStatic(U, "applyDiscount", DI, price, percent);
        String d = Check.same(expected, got);
        return d == null ? null : "applyDiscount(" + price + ", " + percent + ") " + d;
    }

    public static void main(String[] args) {
        System.out.println("=== Task 4: PriceUtil ===");

        Check.test("exactly one constructor, and it is private", () -> {
            java.lang.reflect.Constructor<?>[] all = U.getDeclaredConstructors();
            if (all.length != 1) return "found " + all.length + " constructors, need exactly 1";
            if (!Check.isPrivate(all[0])) return "the constructor is not private - write private PriceUtil() { }";
            if (all[0].getParameterCount() != 0) return "the constructor should have no parameters";
            return null;
        });

        Check.test("no instance fields", () -> {
            for (java.lang.reflect.Field f : U.getDeclaredFields()) {
                if (!f.isSynthetic() && !Check.isStatic(f)) {
                    return "found instance field " + f.getName() + " - a utility class keeps no object data";
                }
            }
            return null;
        });

        Check.test("withVat(price) is static and correct", () -> {
            String d = Check.same(107.0, Check.callStatic(U, "withVat", D, 100.0));
            if (d != null) return "withVat(100.0) " + d;
            d = Check.same(16.05, Check.callStatic(U, "withVat", D, 15.0));
            return d == null ? null : "withVat(15.0) " + d;
        });

        Check.test("applyDiscount(price, percent) is static and correct", () -> {
            String d = discount(250.0, 20, 200.0);
            if (d == null) d = discount(100.0, 0, 100.0);
            if (d == null) d = discount(100.0, 100, 0.0);
            if (d == null) d = discount(100.0, -10, 100.0);
            if (d == null) d = discount(100.0, 120, 100.0);
            return d;
        });

        Check.test("toBaht(amount) is static and correct", () -> {
            String d = Check.same("16.05 THB", Check.callStatic(U, "toBaht", D, 16.05));
            if (d != null) return "toBaht(16.05) " + d;
            d = Check.same("200.00 THB", Check.callStatic(U, "toBaht", D, 200.0));
            if (d != null) return "toBaht(200.0) " + d;
            d = Check.same("1234.50 THB", Check.callStatic(U, "toBaht", D, 1234.5));
            return d == null ? null : "toBaht(1234.5) " + d;
        });

        Check.finish();
    }
}
