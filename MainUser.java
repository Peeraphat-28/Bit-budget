import java.util.ArrayList;

public class MainUser {
    private Budget userBudget;
    private ArrayList<Transaction> transactionLog;

    public MainUser() {
        userBudget = new Budget();
        transactionLog = new ArrayList<>();
    }

    public void printCategoryTransactions(String name) {
        userBudget.printCategoryTransactions(name);
    }

    public void printCashFlow() {
        double inc = Income.getTotalIncome();
        double exp = Expense.getTotalExpense();
        double balance = inc - exp;

        // Calculate ratio and determine status
        double ratio = (inc > 0) ? (exp / inc) * 100 : 0;
        String status;
        if (ratio < 50) status = "HEALTHY";
        else if (ratio < 90) status = "FAIR";
        else status = "CRITICAL";

        System.out.println("---------------------------------------");
        System.out.println("          CASHFLOW SUMMARY             ");
        System.out.println("---------------------------------------");

        System.out.printf("Total Income:     ฿%,.2f\n", inc);
        System.out.printf("Total Expense:    ฿%,.2f (%.1f%%)\n", exp, ratio);
        System.out.printf("Net Balance:      ฿%,.2f\n", balance);

        System.out.println("---------------------------------------");
        System.out.printf("FINANCIAL STATUS: %s\n", status);

        if (balance < 0) {
            System.out.println("!!! ALERT: NEGATIVE CASHFLOW !!!");
        }
        System.out.println("---------------------------------------\n");
    }


    public void printAllTransactions() {
        if (transactionLog.isEmpty()) System.out.println("No transactions yet");
        else {
            System.out.println("-------- All Transactions --------");
            for (Transaction trans : transactionLog) {
                trans.print();
            }
        }
    }

    public void printCategory(String name) {
        userBudget.printCategory(name);
    }

    public void addExpense(Expense exp) {
        transactionLog.add(exp);
        userBudget.makeExpense(exp.getCategoryName(), exp);
    }

    public void addIncome(Income inc) {
        transactionLog.add(inc);
        userBudget.updateLimit(inc.getCategoryName(), inc);
    }

    public void changeCategoryName(String oldName, String newName) {
        userBudget.changeCategoryName(oldName, newName);
        // Keep existing transactions consistent with the renamed category
        for (Transaction t : transactionLog) {
            if (t != null && t.categoryName != null && t.categoryName.equalsIgnoreCase(oldName)) {
                t.categoryName = newName.trim().toUpperCase();
            }
        }
    }

    public void displayBudCategories() {
        userBudget.displayCategories();
    }

    public void displayBudCategoriesInfo() {
        userBudget.displayCategoriesInfo();
    }

    public void displayMonthlySummary() {
        userBudget.displayMonthlySummary();
    }

    public ArrayList<Transaction> getTransactionLog() {
        return this.transactionLog;
    }

    public boolean hasCategory(String name) {
        return userBudget.hasCategory(name);
    }

    public Budget getBudget() {
        return userBudget;
    }
}
