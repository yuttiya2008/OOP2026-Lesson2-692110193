// Task 1 - Count every Product. Do not edit.
// The new fields are read with reflection, so this test compiles with the
// starter code and can tell you what is missing.
public class CounterTest {
    static Product make(String code) {
        return new Product(code, "Item", 10.0, 1, "Test");
    }

    static int counter() throws Exception {
        return (Integer) Check.staticValue(Product.class, "totalProducts");
    }

    static int id(Product p) throws Exception {
        return (Integer) Check.value(p, "id");
    }

    public static void main(String[] args) {
        System.out.println("=== Task 1: Counter ===");

        if (Check.field(Product.class, "totalProducts") == null && Check.field(Product.class, "id") == null) {
            Check.notStarted("No field totalProducts or id in src/Product.java yet.");
        }

        Check.test("totalProducts is a static int", () -> {
            java.lang.reflect.Field f = Check.field(Product.class, "totalProducts");
            if (f == null) return "field totalProducts not found";
            if (f.getType() != int.class) return "it should be int, not " + f.getType().getSimpleName();
            if (!Check.isStatic(f)) return "it is not static - every product gets its own copy";
            return null;
        });

        Check.test("id is an int and NOT static", () -> {
            java.lang.reflect.Field f = Check.field(Product.class, "id");
            if (f == null) return "field id not found";
            if (f.getType() != int.class) return "it should be int, not " + f.getType().getSimpleName();
            if (Check.isStatic(f)) return "it is static - all products would share one id";
            return null;
        });

        Check.test("making 3 products adds 3 to totalProducts", () -> {
            int before = counter();
            make("A1");
            make("A2");
            make("A3");
            String d = Check.same(3, counter() - before);
            return d == null ? null : "added: " + d;
        });

        Check.test("each product gets its own id: 1, 2, 3 ...", () -> {
            Product a = make("B1");
            Product b = make("B2");
            Product c = make("B3");
            int ia = id(a);
            int ib = id(b);
            int ic = id(c);
            if (ia <= 0) return "first id is " + ia + " - did you set this.id in the full constructor?";
            if (ib != ia + 1 || ic != ib + 1) {
                return "ids are " + ia + ", " + ib + ", " + ic + " - expected numbers one after another";
            }
            java.lang.reflect.Field f = Check.field(Product.class, "totalProducts");
            if (f != null && Check.isStatic(f) && ic != counter()) {
                return "last id is " + ic + " but totalProducts is " + counter()
                        + " - do totalProducts++ first, then this.id = totalProducts";
            }
            return null;
        });

        Check.test("the short constructor adds exactly 1", () -> {
            int before = counter();
            Product p = new Product("S1", "Short", 1.0);
            int after = counter();
            String d = Check.same(1, after - before);
            if (d != null) return "added: " + d;
            d = Check.same(after, id(p));
            return d == null ? null : "id " + d;
        });

        Check.finish();
    }
}
