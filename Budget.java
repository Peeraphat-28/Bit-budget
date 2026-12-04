import java.util.HashMap;
import java.util.Map;
import java.util.TreeSet;
import java.time.Month;
import java.util.TreeMap;

public class Budget {
    private final Map<String, BudgetCategory> categories = new HashMap<>();

    public Budget() {
        addCategory("SAVINGS", 0);
    }

    private static String norm(String catName) {
        return catName == null ? "" : catName.trim().toUpperCase();
    }

    public void addCategory(String name, double creditLimit) {
        String key = norm(name);
        categories.put(key, new BudgetCategory(key, creditLimit));
    }

    public void changeCategoryName(String oldName, String newName) {
        String oldKey = norm(oldName);
        String newKey = norm(newName);

        BudgetCategory cat = categories.remove(oldKey);
        if (cat == null) return;

        cat.setName(newKey);
        categories.put(newKey, cat);
    }

    // Used when new expense added
    public void makeExpense(String catName, Expense exp) {
        BudgetCategory cat = categories.get(norm(catName));
        if (cat == null) return;
        cat.subtractCredit(exp);
    }

    // Used when new income added
    public void updateLimit(String catName, Income inc) {
        BudgetCategory cat = categories.get(norm(catName));
        if (cat == null) return;
        cat.updateLimit(inc);
    }

    public void displayCategoriesInfo() {
        for (String key : new TreeSet<>(categories.keySet())) {
            categories.get(key).displayInfo();
        }
    }

    public void displayCategories() {
        for (String key : new TreeSet<>(categories.keySet())) {
            System.out.printf("● %s%n", categories.get(key).getName());
        }
    }

    public boolean hasCategory(String catName) {
        return categories.containsKey(norm(catName));
    }

    public void printCategory(String catName) {
        BudgetCategory cat = categories.get(norm(catName));
        if (cat != null) cat.displayInfo();
    }

    public void printCategoryTransactions(String catName) {
        BudgetCategory cat = categories.get(norm(catName));
        if (cat != null) {cat.printExpenseLogs(); cat.printIncomeLogs();}
    }

    public void displayMonthlySummary() {
        TreeMap<Integer, TreeMap<Month, Map<String, Double>>> summaryMap = new TreeMap<>();

        for (BudgetCategory cat : categories.values()) {
            for (Expense exp : cat.getExpenseLogs()) {
                int year = exp.getDate().getYear();
                Month month = exp.getDate().getMonth();
                String catName = cat.getName();
                double amount = exp.getAmount();

                summaryMap.putIfAbsent(year, new TreeMap<>());
                summaryMap.get(year).putIfAbsent(month, new HashMap<>());

                Map<String, Double> monthMap = summaryMap.get(year).get(month);
                monthMap.put(catName, monthMap.getOrDefault(catName, 0.0) + amount);
            }
        }

        System.out.println("\n======= MONTHLY EXPENSE SUMMARY =======");
        if (summaryMap.isEmpty()) {
            System.out.println("No expense data found.");
        } else {
            for (int year : summaryMap.descendingKeySet()) {
                System.out.println("\nYEAR: " + year);
                for (Month month : summaryMap.get(year).keySet()) {
                    System.out.printf("  %s\n", month);
                    double monthlyTotal = 0;

                    // Total expense for each budget catefory
                    for (Map.Entry<String, Double> entry : summaryMap.get(year).get(month).entrySet()) {
                        System.out.printf("    - %-15s: ฿%,10.2f\n", entry.getKey(), entry.getValue());
                        monthlyTotal += entry.getValue();
                    }

                    // Total expense for each month (all categories)
                    System.out.println("    -----------------------------------");
                    System.out.printf("    TOTAL FOR %-7s: ฿%,10.2f%n", month, monthlyTotal);
                    System.out.println("    -----------------------------------");
                }
            }
        }
        System.out.println("=======================================\n");
    }

    // Persistence support: allow DataManager to iterate categories
    public Map<String, BudgetCategory> getCategoriesMap() {
        return categories;
    }
}
