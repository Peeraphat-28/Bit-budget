import java.util.ArrayList;

public class BudgetCategory {
    private String name;
    private double creditLimit;
    private double creditRemaining;
    private double creditUsed;
    private final ArrayList<Expense> expenseLogs;
    private final ArrayList<Income> incomeLogs;

    public BudgetCategory(String name, double creditLimit) {
        this.name = name;
        this.creditLimit = creditLimit;
        this.creditRemaining = creditLimit;
        this.creditUsed = 0;
        this.expenseLogs = new ArrayList<>();
        this.incomeLogs = new ArrayList<>();
        Income.addTotalIncome(creditLimit);
    }
    public void updateLimit(Income inc) {
        creditLimit += inc.getAmount();
        creditRemaining = creditLimit - creditUsed;
        incomeLogs.add(inc);
    }

    public void subtractCredit(Expense exp) {
        creditUsed += exp.getAmount();
        creditRemaining = creditLimit - creditUsed;
        expenseLogs.add(exp);
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return this.name;
    }

    public void displayInfo() {
        String header = name + " Budget";
        double usagePercent = (creditLimit > 0) ? (creditUsed / creditLimit) * 100 : 0;

        System.out.println("\n---------------------------------------");
        System.out.printf(" %-40s \n", "ACCOUNT SUMMARY: " + header.toUpperCase());
        System.out.println("---------------------------------------");

        System.out.printf(" %-17s | ฿%,10.2f \n", "Credit Limit", creditLimit);
        System.out.printf(" %-17s | ฿%,10.2f (%.1f%%)\n", "Credit Used", creditUsed, usagePercent);

        System.out.println("------------------------------------------");

        System.out.printf(" %-17s | ฿%,10.2f \n", "Credit Remaining", creditRemaining);
        System.out.println("---------------------------------------\n");

        if (usagePercent >= 90.0) {
            System.out.println("!!! WARNING: HIGH CREDIT USAGE !!!\n");
        }
    }

    public void printExpenseLogs() {
        System.out.printf("---- %s's Expenses ----\n", name);
        for(Expense exp: expenseLogs) {
            exp.print();
        }
    }

    public void printIncomeLogs() {
        System.out.printf("---- %s's Incomes ----\n", name);
        for(Income inc: incomeLogs) {
            inc.print();
        }
    }

    public double getCreditLimit() {
        return creditLimit;
    }

    public ArrayList<Expense> getExpenseLogs() {
        return expenseLogs;
    }

}
