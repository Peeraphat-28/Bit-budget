import java.time.LocalDate;
import java.util.Locale;

public class Income extends Transaction {
    private static double totalIncome = 0;

    public Income(double amount, String description, String category, LocalDate date) {
        super(amount, description, category, date);
        totalIncome += amount;
    }

    public static double getTotalIncome() {
        return totalIncome;
    }

    public static void addTotalIncome(double newInc) {
        totalIncome += newInc;
    }

    public static void resetTotals() {
        totalIncome = 0;
    }

    @Override
    public String toCsv() {
        return String.format(Locale.US, "INCOME,%s,%.2f,%s,%s", date, amount, csvEscape(description), csvEscape(categoryName));
    }

    @Override
    public void print() {
        System.out.printf("%s | %-15s | %-12s | + ฿%,10.2f\n",
                date,
                description,
                categoryName,
                amount);
    }
}
