import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            BudgetGUI app = new BudgetGUI();
            app.setVisible(true);
        });
    }
}