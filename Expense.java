import java.time.LocalDate;
import java.util.Locale;

public class Expense extends Transaction {
    private static double totalExpense = 0;

    public Expense(double amount, String description, String category, LocalDate date) {
        super(amount, description, category, date);
        totalExpense += amount;
    }

    public static double getTotalExpense() {
        return totalExpense;
    }

    public static void resetTotals() {
        totalExpense = 0;
    }

    @Override
    public String toCsv() {
        return String.format(Locale.US, "EXPENSE,%s,%.2f,%s,%s", date, amount, csvEscape(description), csvEscape(categoryName));
    }

    @Override
    public void print() {
        System.out.printf("%s | %-15s | %-12s | - ฿%,10.2f\n",
                date,
                description,
                categoryName,
                amount);
    }

}
