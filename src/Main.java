// Task 6
public class Main {
    public static void main(String[] args) {
        Product notebook = new Product("P001", "Notebook", 59.5, 20, "Stationery");
        Product pen = new Product("P002", "Pen", 15.0);
        Product bag = new Product("P003", "Bag", 250.0, 3, "Bags");

        System.out.println("Products created: " + Product.getTotalProducts());
        System.out.println(bag.code + " id: " + bag.id);
        System.out.println("Pen with VAT: " + PriceUtil.toBaht(PriceUtil.withVat(pen.price)));
        System.out.println("Bag low stock: " + bag.isLowStock());
        System.out.println("Bag 20% off: " + PriceUtil.toBaht(PriceUtil.applyDiscount(bag.price, 20)));
        System.out.println("Cheaper: " + Product.cheaper(notebook, pen).name);
    }
}
