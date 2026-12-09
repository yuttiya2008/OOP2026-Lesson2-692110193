// Task 5 - This file does NOT compile. It has 3 errors from the static rules.
// TODO Task 5: fix it. Follow the rules in the comments.
// Do not add static just to make an error go away.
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
