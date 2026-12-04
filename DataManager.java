import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;

public class DataManager {
    private static final String FILE_NAME = "budget_data.csv";

    private static String norm(String s) {
        return s == null ? "" : s.trim().toUpperCase();
    }

    private static List<String> parseCsvLine(String line) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);

            if (inQuotes) {
                if (ch == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        cur.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    cur.append(ch);
                }
            } else {
                if (ch == ',') {
                    out.add(cur.toString());
                    cur.setLength(0);
                } else if (ch == '"') {
                    inQuotes = true;
                } else {
                    cur.append(ch);
                }
            }
        }
        out.add(cur.toString());
        return out;
    }

    // SAVE: Write all transactions to the CSV
    public static void saveAll(MainUser user) {
        Path path = Paths.get(FILE_NAME);
        Path tmp = Paths.get(FILE_NAME + ".tmp");

        Map<String, Double> incomeSumByCat = new HashMap<>();
        for (Transaction t : user.getTransactionLog()) {
            if (t instanceof Income) {
                incomeSumByCat.merge(norm(t.getCategoryName()), t.getAmount(), Double::sum);
            }
        }

        try (BufferedWriter w = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
            for (String key : new TreeSet<>(user.getBudget().getCategoriesMap().keySet())) {
                BudgetCategory cat = user.getBudget().getCategoriesMap().get(key);
                if (cat == null) continue;

                String name = norm(cat.getName());
                double currentLimit = cat.getCreditLimit();
                double baseLimit = currentLimit - incomeSumByCat.getOrDefault(name, 0.0);

                w.write(String.format(Locale.US, "CAT,%s,%.2f", Transaction.csvEscape(name), baseLimit));
                w.newLine();
            }

            for (Transaction t : user.getTransactionLog()) {
                w.write(t.toCsv());
                w.newLine();
            }

        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
            return;
        }

        try {
            Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            try {
                Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException ex) {
                System.out.println("Error finalizing save: " + ex.getMessage());
            }
        }
    }

    // LOAD: Read CSV and put in the user's data
    public static void loadData(MainUser user) {
        Path path = Paths.get(FILE_NAME);
        if (!Files.exists(path)) return;

        Income.resetTotals();
        Expense.resetTotals();

        List<List<String>> catLines = new ArrayList<>();
        List<List<String>> txLines = new ArrayList<>();

        try (BufferedReader r = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            while ((line = r.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                List<String> parts = parseCsvLine(line);
                if (parts.isEmpty()) continue;

                String recordType = norm(parts.get(0));
                if (recordType.equals("CAT")) {
                    if (parts.size() >= 3) catLines.add(parts);
                } else if (recordType.equals("INCOME") || recordType.equals("EXPENSE")) {
                    if (parts.size() >= 5) txLines.add(parts);
                }
            }

            for (List<String> parts : catLines) {
                String category = norm(parts.get(1));
                double baseLimit = Double.parseDouble(parts.get(2).trim());
                user.getBudget().addCategory(category, baseLimit);
            }

            for (List<String> parts : txLines) {
                String type = norm(parts.get(0));
                LocalDate date = LocalDate.parse(parts.get(1).trim());
                double amount = Double.parseDouble(parts.get(2).trim());
                String desc = parts.get(3);
                String category = norm(parts.get(4));

                if (!user.hasCategory(category)) {
                    user.getBudget().addCategory(category, 0);
                }

                if (type.equals("INCOME")) {
                    user.addIncome(new Income(amount, desc, category, date));
                } else {
                    user.addExpense(new Expense(amount, desc, category, date));
                }
            }

        } catch (Exception e) {
            System.out.println("Error loading data: " + e.getMessage());
        }
    }

    public static boolean isFirstRun() {
        Path path = Paths.get(FILE_NAME);
        try {
            return !Files.exists(path) || Files.size(path) == 0;
        } catch (IOException e) {
            return true;
        }
    }
}
