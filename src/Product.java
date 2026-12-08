public class Product {
    String code;
    String name;
    double price;
    int stock;
    String category;
    // TODO Task 1: a shared counter and an id for each product
    // TODO Task 3: constants

    Product(String code, String name, double price, int stock, String category) {
        this.code = code;
        this.name = name;
        this.price = price;
        this.stock = stock;
        this.category = category;
        // TODO Task 1: count this product and give it an id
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
        return price * 1.07;                            // TODO Task 3
    }

    boolean isLowStock() {
        return stock < 5;                               // TODO Task 3
    }

    void restock(int amount) {
        if (amount <= 0) return;
        stock = stock + amount;
        if (stock > 500) stock = 500;                   // TODO Task 3
    }

    // TODO Task 2: static methods
}
