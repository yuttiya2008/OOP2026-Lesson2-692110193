// Task 5 - Fixed: printHeader() and printFooter() use the object, so they are instance methods.
public class StoreReport {
    String storeName;                    // must stay an instance field
    static int reportsPrinted = 0;       // must stay static

    StoreReport(String storeName) {
        this.storeName = storeName;
    }

    void printHeader() {                 // uses storeName -> depends on which store -> instance
        System.out.println("=== " + storeName + " ===");
        reportsPrinted++;
    }

    void printFooter() {
        System.out.println("Reports printed: " + reportsPrinted);
    }

    static int getReportsPrinted() {     // must stay static
        return reportsPrinted;           // no "this" in static code
    }

    public static void main(String[] args) {
        StoreReport r = new StoreReport("Campus Store");
        r.printHeader();                 // call instance methods through the object
        r.printFooter();
    }
}
