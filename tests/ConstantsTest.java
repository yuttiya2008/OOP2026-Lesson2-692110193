// Task 3 - Constants instead of magic numbers. Do not edit.
// The constants are found with reflection, so this test compiles with the
// starter code and can tell you what is missing.
public class ConstantsTest {
    static final Class<?> P = Product.class;

    // Magic numbers that must not be in Product.java (outside the constant lines).
    static final String[] MAGIC = {"1.07", "0.07", "500", "< 5"};
    static final String[] MAGIC_REGEX = {
        "(?<![\\d.])1\\.07(?![\\d])",
        "(?<![\\d.])0\\.07(?![\\d])",
        "(?<![\\d.])500(?![\\d.])",
        "<\\s*5(?![\\d.])"
    };

    static void constant(String name, Class<?> type, Object value) {
        Check.test(name + " is static final " + type.getSimpleName() + " = " + value, () -> {
            java.lang.reflect.Field f = Check.field(P, name);
            if (f == null) return "constant " + name + " not found";
            if (f.getType() != type) return "it should be " + type.getSimpleName() + ", not " + f.getType().getSimpleName();
            if (!Check.isStatic(f)) return "it is not static";
            if (!Check.isFinal(f)) return "it is not final - add final";
            String d = Check.same(value, f.get(null));
            return d == null ? null : "value " + d;
        });
    }

    public static void main(String[] args) {
        System.out.println("=== Task 3: Constants ===");

        if (Check.field(P, "VAT") == null && Check.field(P, "LOW_STOCK") == null
                && Check.field(P, "MAX_STOCK") == null) {
            Check.notStarted("No constant VAT, LOW_STOCK or MAX_STOCK in src/Product.java yet.");
        }

        constant("VAT", double.class, 0.07);
        constant("LOW_STOCK", int.class, 5);
        constant("MAX_STOCK", int.class, 500);

        Check.test("priceWithVat(), isLowStock() and restock() still work the same", () -> {
            Product p = new Product("K1", "Item", 100.0, 4, "Test");
            String d = Check.same(107.0, p.priceWithVat());
            if (d != null) return "price 100.0: priceWithVat() " + d;
            d = Check.same(true, p.isLowStock());
            if (d != null) return "stock 4: isLowStock() " + d;
            p.stock = 5;
            d = Check.same(false, p.isLowStock());
            if (d != null) return "stock 5: isLowStock() " + d;
            p.restock(5);
            d = Check.same(10, p.stock);
            if (d != null) return "stock 5, restock(5): stock " + d;
            p.restock(0);
            d = Check.same(10, p.stock);
            if (d != null) return "stock 10, restock(0): stock " + d;
            p.stock = 490;
            p.restock(20);
            d = Check.same(500, p.stock);
            return d == null ? null : "stock 490, restock(20): stock " + d;
        });

        Check.test("no magic numbers left", () -> {
            String[] lines = Check.sourceOf("src/Product.java").split("\n", -1);
            for (int i = 0; i < lines.length; i++) {
                String line = lines[i];
                if (Check.count(line, "\\bstatic\\s+final\\b|\\bfinal\\s+static\\b") > 0) {
                    continue;   // a constant line is allowed to have the number
                }
                for (int k = 0; k < MAGIC.length; k++) {
                    if (Check.count(line, MAGIC_REGEX[k]) > 0) {
                        return "found " + MAGIC[k] + " on line " + (i + 1) + " - use the constant";
                    }
                }
            }
            return null;
        });

        Check.finish();
    }
}
