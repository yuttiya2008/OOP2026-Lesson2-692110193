// Task 2 - Static methods. Do not edit.
// The methods are found with reflection, so this test compiles with the
// starter code and can tell you what is missing.
public class StaticMethodTest {
    static final Class<?> P = Product.class;

    static String which(Object r, Product a, Product b) {
        if (r == a) return "a";
        if (r == b) return "b";
        if (r == null) return "null";
        return "another object";
    }

    public static void main(String[] args) {
        System.out.println("=== Task 2: Static methods ===");

        java.lang.reflect.Method total = Check.method(P, "getTotalProducts");
        java.lang.reflect.Method cheaper = Check.method(P, "cheaper", P, P);

        if (total == null && !Check.hasMethodNamed(P, "cheaper")) {
            Check.notStarted("No method getTotalProducts() or cheaper(a, b) in src/Product.java yet.");
        }

        Check.test("getTotalProducts() is static and returns totalProducts", () -> {
            if (total == null) return "method getTotalProducts() not found";
            if (!Check.isStatic(total)) return "it is an instance method - add static";
            if (total.getReturnType() != int.class) return "it should return int";
            new Product("T1", "Item", 1.0);
            Object got = total.invoke(null);
            Object field = Check.staticValue(P, "totalProducts");
            String d = Check.same(field, got);
            if (d != null) return "totalProducts is " + field + ", but getTotalProducts() returned " + got;
            new Product("T2", "Item", 1.0);
            d = Check.same((Integer) got + 1, total.invoke(null));
            return d == null ? null : "after one more product: " + d;
        });

        Check.test("cheaper(a, b) is static", () -> {
            if (cheaper == null) {
                return Check.hasMethodNamed(P, "cheaper")
                        ? "cheaper must take two Products: cheaper(Product a, Product b)"
                        : "method cheaper(Product, Product) not found";
            }
            if (!Check.isStatic(cheaper)) return "it is an instance method";
            if (cheaper.getReturnType() != P) return "it should return a Product";
            return null;
        });

        Check.test("cheaper(a, b) returns the cheaper product (a if equal)", () -> {
            if (cheaper == null) return "method cheaper(Product, Product) not found";
            Object target = Check.isStatic(cheaper) ? null : new Product("X0", "Other", 1.0);

            Product a = new Product("C1", "Cheap", 10.0);
            Product b = new Product("C2", "Dear", 20.0);
            Object r = cheaper.invoke(target, a, b);
            if (r != a) return "a 10.0, b 20.0: expected a, got " + which(r, a, b);

            a = new Product("C3", "Dear", 30.0);
            b = new Product("C4", "Cheap", 20.0);
            r = cheaper.invoke(target, a, b);
            if (r != b) return "a 30.0, b 20.0: expected b, got " + which(r, a, b);

            a = new Product("C5", "Same", 15.0);
            b = new Product("C6", "Same", 15.0);
            r = cheaper.invoke(target, a, b);
            if (r != a) return "a 15.0, b 15.0: expected a, got " + which(r, a, b);
            return null;
        });

        Check.finish();
    }
}
