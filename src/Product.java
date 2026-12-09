public class Product {
    String code;
    String name;
    double price;
    int stock;
    String category;
    // TODO Task 1: a shared counter and an id for each product
    static int totalProducts = 0;
    int id;
    // TODO Task 3: constants
    static final double VAT = 0.07;
    static final int LOW_STOCK = 5;
    static final int MAX_STOCK = 500;

    Product(String code, String name, double price, int stock, String category) {
        this.code = code;
        this.name = name;
        this.price = price;
        this.stock = stock;
        this.category = category;
        // TODO Task 1: count this product and give it an id
        totalProducts++;
        this.id = totalProducts;
    }

    Product(String code, String name, double price) {
        this(code, name, price, 0, "General");
    }

    void printInfo() {
        System.out.println(code + " " + name + " - " + price + " THB (stock: " + stock + ")");
    }

    double totalValue() {
        return price * stock;
    }

    double priceWithVat() {
        return price * (1 + VAT);                       // TODO Task 3
    }

    boolean isLowStock() {
        return stock < LOW_STOCK;                       // TODO Task 3
    }

    void restock(int amount) {
        if (amount <= 0) return;
        stock = stock + amount;
        if (stock > MAX_STOCK) stock = MAX_STOCK;       // TODO Task 3
    }

    // TODO Task 2: static methods
    static int getTotalProducts() {
        return totalProducts;
    }

    static Product cheaper(Product a, Product b) {
        if (b.price < a.price) {
            return b;
        }
        return a;
    }
}
