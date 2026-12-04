import java.time.LocalDate;

public abstract class Transaction {
    protected double amount;
    protected String description;
    protected String categoryName;
    protected LocalDate date;

    public Transaction(double amount, String description, String category, LocalDate date) {
        this.amount = amount;
        this.description = description;
        this.date = date;
        this.categoryName = category;
    }

    // --- CSV helpers (kept minimal, but robust enough for commas/quotes) ---
    protected static String csvEscape(String s) {
        if (s == null) return "";
        // keep one-line CSV
        String v = s.replace("\r", " ").replace("\n", " ");
        boolean mustQuote = v.contains(",") || v.contains("\"");
        v = v.replace("\"","\"\"");
        return mustQuote ? ("\"" + v + "\"") : v;
    }

    public String getCategoryName(){
        return this.categoryName;
    }

    public double getAmount() {
        return this.amount;
    }

    public LocalDate getDate() {
        return this.date;
    }

    public abstract void print();

    public abstract String toCsv();
}

