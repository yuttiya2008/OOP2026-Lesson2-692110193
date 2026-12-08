// Task 4 - a utility class: only static methods, and nobody can create an object.
public class PriceUtil {
    // TODO Task 4:
    //  1. private PriceUtil() { }                      nobody can write new PriceUtil()
    //  2. static double withVat(double price)          price * (1 + Product.VAT)
    //  3. static double applyDiscount(double price, int percent)
    //                                                  price * (100 - percent) / 100
    //                                                  percent < 0 or > 100 -> return price
    //  4. static String toBaht(double amount)          String.format("%.2f THB", amount)
}
