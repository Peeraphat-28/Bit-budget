
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Arc2D;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class BudgetGUI extends JFrame {
    private MainUser user;
    
    private JPanel rootPanel;
    private CardLayout rootCardLayout;
    private JPanel contentPanel;
    private CardLayout contentCardLayout;

    // --- Modern Clean Banking Theme (Blue Tone) ---
    private final Color BG_COLOR = new Color(240, 244, 248);       
    private final Color PANEL_COLOR = new Color(255, 255, 255);    
    private final Color SIDEBAR_COLOR = new Color(11, 36, 71);     
    private final Color TEXT_COLOR = new Color(25, 50, 60);        
    private final Color SUBTEXT_COLOR = new Color(100, 116, 139);  
    private final Color ACCENT_BLUE = new Color(25, 118, 210);     
    
    private final Color EXPENSE_COLOR = new Color(220, 38, 38);    
    private final Color INCOME_COLOR = new Color(22, 163, 74);     

    public BudgetGUI() {
        user = new MainUser();
        boolean isFirstRun = DataManager.isFirstRun();
        if (!isFirstRun) {
            DataManager.loadData(user);
        }

        setTitle("Budget Management - PC Edition (Modern Blue)");
        setSize(1050, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        rootCardLayout = new CardLayout();
        rootPanel = new JPanel(rootCardLayout);

        rootPanel.add(createSetupPanel(isFirstRun), "SETUP");
        rootPanel.add(createAppCorePanel(), "APP_CORE");

        add(rootPanel);
        rootCardLayout.show(rootPanel, "SETUP"); 
    }

    // ==========================================
    // CORE LAYOUT (Sidebar + Center Content)
    // ==========================================
    private JPanel createAppCorePanel() {
        JPanel appCore = new JPanel(new BorderLayout());
        appCore.setBackground(BG_COLOR);

        contentCardLayout = new CardLayout();
        contentPanel = new JPanel(contentCardLayout);
        contentPanel.setBackground(BG_COLOR);
        
        contentPanel.add(createDashboardPanel(), "DASHBOARD");
        contentPanel.add(createEditBudgetPanel(), "EDIT_BUDGET");
        contentPanel.add(createAllTransactionsPanel(), "ALL_TX");
        contentPanel.add(createLineChartPanel(), "CHART");
        
        appCore.add(contentPanel, BorderLayout.CENTER);

        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(SIDEBAR_COLOR);
        sidebar.setPreferredSize(new Dimension(250, getHeight()));
        sidebar.setBorder(BorderFactory.createEmptyBorder(25, 15, 25, 15));

        JLabel menuLabel = new JLabel("System Menu");
        menuLabel.setForeground(Color.WHITE);
        menuLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        menuLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(menuLabel);
        sidebar.add(Box.createRigidArea(new Dimension(0, 30)));

        // เพิ่มปุ่ม Main Menu ตามที่ขอ
        JButton btnHome = createSidebarButton("Home", PANEL_COLOR, TEXT_COLOR);
        JButton btnExp = createSidebarButton("1. Add Expense", EXPENSE_COLOR, Color.WHITE);
        JButton btnInc = createSidebarButton("2. Add Income", INCOME_COLOR, Color.WHITE);
        JButton btnBud = createSidebarButton("3. Manage Budgets", PANEL_COLOR, TEXT_COLOR);
        JButton btnTx = createSidebarButton("4. View All Transactions", PANEL_COLOR, TEXT_COLOR);
        JButton btnStat = createSidebarButton("5. Monthly Summary", ACCENT_BLUE, Color.WHITE);
        JButton btnExit = createSidebarButton("6. Exit Program", new Color(255, 255, 255, 30), Color.WHITE); 

        btnHome.addActionListener(e -> {
            contentPanel.add(createDashboardPanel(), "DASHBOARD"); 
            contentCardLayout.show(contentPanel, "DASHBOARD");
        });
        btnExp.addActionListener(e -> showTransactionForm(true));  
        btnInc.addActionListener(e -> showTransactionForm(false)); 
        btnBud.addActionListener(e -> {
            contentPanel.add(createEditBudgetPanel(), "EDIT_BUDGET"); 
            contentCardLayout.show(contentPanel, "EDIT_BUDGET");
        });
        btnTx.addActionListener(e -> {
            contentPanel.add(createAllTransactionsPanel(), "ALL_TX"); 
            contentCardLayout.show(contentPanel, "ALL_TX");
        });
        btnStat.addActionListener(e -> {
            contentPanel.add(createLineChartPanel(), "CHART"); 
            contentCardLayout.show(contentPanel, "CHART");
        });
        btnExit.addActionListener(e -> {
            DataManager.saveAll(user);
            System.exit(0);
        });

        sidebar.add(btnHome); sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(btnExp); sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(btnInc); sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(btnBud); sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(btnTx); sidebar.add(Box.createRigidArea(new Dimension(0, 30)));
        sidebar.add(btnStat); sidebar.add(Box.createVerticalGlue());
        sidebar.add(btnExit);

        appCore.add(sidebar, BorderLayout.EAST);
        return appCore;
    }

    private JButton createSidebarButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(220, 45));
        btn.setPreferredSize(new Dimension(220, 45));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        if(bg.equals(PANEL_COLOR)) {
            btn.setBorder(BorderFactory.createLineBorder(new Color(200, 210, 220)));
        } else {
            btn.setBorder(BorderFactory.createEmptyBorder());
        }
        return btn;
    }

    // ==========================================
    // SCREEN 1: SETUP
    // ==========================================
    private JPanel createSetupPanel(boolean isFirstRun) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BG_COLOR);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridx = 0; gbc.gridy = 0; gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel(isFirstRun ? "First Time Setup" : "Welcome Back!", SwingConstants.CENTER);
        title.setForeground(SIDEBAR_COLOR);
        title.setFont(new Font("SansSerif", Font.BOLD, 32));
        panel.add(title, gbc);

        if (isFirstRun) {
            gbc.gridy++;
            JTextField catField = new JTextField(20);
            styleTextField(catField, "Category Name");
            panel.add(catField, gbc);

            gbc.gridy++;
            JTextField limitField = new JTextField(20);
            styleTextField(limitField, "Credit Limit (฿)");
            panel.add(limitField, gbc);

            gbc.gridy++;
            JButton addBtn = new JButton("+ Add Category");
            addBtn.setBackground(PANEL_COLOR);
            addBtn.setForeground(TEXT_COLOR);
            addBtn.setBorder(BorderFactory.createLineBorder(ACCENT_BLUE, 2));
            addBtn.setFocusPainted(false);
            addBtn.setPreferredSize(new Dimension(200, 40));
            addBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
            
            JButton letsGoBtn = new JButton("Let's Go! ➔");
            letsGoBtn.setBackground(ACCENT_BLUE);
            letsGoBtn.setForeground(Color.WHITE);
            letsGoBtn.setBorder(BorderFactory.createEmptyBorder());
            letsGoBtn.setFocusPainted(false);
            letsGoBtn.setPreferredSize(new Dimension(200, 45));
            letsGoBtn.setFont(new Font("SansSerif", Font.BOLD, 15));
            letsGoBtn.setEnabled(false); 

            addBtn.addActionListener(e -> {
                try {
                    String name = catField.getText().trim();
                    double limit = Double.parseDouble(limitField.getText().trim());
                    if (!name.isEmpty() && !user.hasCategory(name)) {
                        user.getBudget().addCategory(name, limit);
                        JOptionPane.showMessageDialog(this, "Added successfully!");
                        catField.setText(""); limitField.setText("");
                        letsGoBtn.setEnabled(true);
                        DataManager.saveAll(user);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Invalid input");
                }
            });

            letsGoBtn.addActionListener(e -> {
                contentPanel.add(createDashboardPanel(), "DASHBOARD"); 
                rootCardLayout.show(rootPanel, "APP_CORE"); 
            });

            panel.add(addBtn, gbc);
            gbc.gridy++;
            panel.add(letsGoBtn, gbc);

        } else {
            gbc.gridy++;
            JButton enterBtn = new JButton("Enter Main Menu ➔");
            enterBtn.setBackground(ACCENT_BLUE);
            enterBtn.setForeground(Color.WHITE);
            enterBtn.setBorder(BorderFactory.createEmptyBorder());
            enterBtn.setFocusPainted(false);
            enterBtn.setPreferredSize(new Dimension(250, 55));
            enterBtn.setFont(new Font("SansSerif", Font.BOLD, 18));
            enterBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

            enterBtn.addActionListener(e -> {
                contentPanel.add(createDashboardPanel(), "DASHBOARD"); 
                rootCardLayout.show(rootPanel, "APP_CORE"); 
            });

            gbc.insets = new Insets(30, 10, 10, 10);
            panel.add(enterBtn, gbc);
        }

        return panel;
    }

    private void styleTextField(JTextField field, String title) {
        field.setBackground(PANEL_COLOR);
        field.setForeground(TEXT_COLOR);
        field.setFont(new Font("SansSerif", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(150, 160, 180)), 
            title, 0, 0, new Font("SansSerif", Font.BOLD, 12), SUBTEXT_COLOR
        ));
    }

    // ==========================================
    // SCREEN: DASHBOARD
    // ==========================================
    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(BG_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel topPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        topPanel.setBackground(BG_COLOR);
        topPanel.add(createStatCard("Total Income", Income.getTotalIncome(), INCOME_COLOR));
        topPanel.add(createStatCard("Total Expense", Expense.getTotalExpense(), EXPENSE_COLOR));
        topPanel.add(createStatCard("Net Balance", Income.getTotalIncome() - Expense.getTotalExpense(), ACCENT_BLUE));
        panel.add(topPanel, BorderLayout.NORTH);

        panel.add(new BudgetPieChart(user), BorderLayout.CENTER);

        return panel;
    }

    // ==========================================
    // SCREEN: TRANSACTION FORM (With Date Picker & Warnings)
    // ==========================================
    private void showTransactionForm(boolean isExpense) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BG_COLOR);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 15, 10, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.gridy = 0;

        JLabel title = new JLabel(isExpense ? "Add New Expense" : "Add New Income", SwingConstants.CENTER);
        title.setForeground(isExpense ? EXPENSE_COLOR : INCOME_COLOR);
        title.setFont(new Font("SansSerif", Font.BOLD, 26));
        panel.add(title, gbc);

        gbc.gridy++; 
        panel.add(new JLabel("Date:") {{ setForeground(SUBTEXT_COLOR); setFont(new Font("SansSerif", Font.BOLD, 12)); }}, gbc);
        
        // --- เปลี่ยนช่องวันที่เป็นปุ่มที่กดแล้วมีปฏิทินเด้งขึ้นมา ---
        gbc.gridy++; 
        JButton dateBtn = new JButton(LocalDate.now().toString());
        dateBtn.setBackground(PANEL_COLOR);
        dateBtn.setForeground(TEXT_COLOR);
        dateBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        dateBtn.setBorder(BorderFactory.createLineBorder(new Color(150, 160, 180)));
        dateBtn.setPreferredSize(new Dimension(200, 40));
        dateBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        dateBtn.addActionListener(e -> {
            LocalDate selectedDate = DatePicker.showDatePicker(this, LocalDate.parse(dateBtn.getText()));
            if(selectedDate != null) {
                dateBtn.setText(selectedDate.toString());
            }
        });
        panel.add(dateBtn, gbc);

        gbc.gridy++; 
        panel.add(new JLabel("Select Category:") {{ setForeground(SUBTEXT_COLOR); setFont(new Font("SansSerif", Font.BOLD, 12)); }}, gbc);
        gbc.gridy++; 
        JComboBox<String> catBox = new JComboBox<>();
        catBox.setBackground(PANEL_COLOR);
        catBox.setForeground(TEXT_COLOR);
        for (String cat : user.getBudget().getCategoriesMap().keySet()) catBox.addItem(cat);
        panel.add(catBox, gbc);

        gbc.gridy++; 
        JTextField amountField = new JTextField(20); 
        styleTextField(amountField, "Amount (฿)");
        panel.add(amountField, gbc);

        gbc.gridy++; 
        JTextField descField = new JTextField(20); 
        styleTextField(descField, "Description");
        panel.add(descField, gbc);

        gbc.gridy++;
        JButton saveBtn = new JButton("Save Transaction");
        saveBtn.setBackground(isExpense ? EXPENSE_COLOR : INCOME_COLOR);
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setFont(new Font("SansSerif", Font.BOLD, 15));
        saveBtn.setBorder(BorderFactory.createEmptyBorder());
        saveBtn.setPreferredSize(new Dimension(200, 45));
        
        saveBtn.addActionListener(e -> {
            try {
                double amount = Double.parseDouble(amountField.getText().trim());
                String desc = descField.getText().trim();
                String catName = (String) catBox.getSelectedItem();
                LocalDate txDate = LocalDate.parse(dateBtn.getText());

                // --- ตรวจสอบเงื่อนไขวงเงิน สำหรับ Expense ---
                if (isExpense) {
                    BudgetCategory cat = user.getBudget().getCategoriesMap().get(catName);
                    if (cat != null) {
                        double limit = cat.getCreditLimit();
                        if (limit > 0) {
                            double used = cat.getExpenseLogs().stream().mapToDouble(Expense::getAmount).sum();
                            double newTotal = used + amount;
                            
                            // ถ้าเกิน 100%
                            if (newTotal > limit) {
                                JOptionPane.showMessageDialog(panel, 
                                    "WARNING: This expense exceeds your budget limit for [" + catName + "]!\nLimit: ฿" + limit + " | New Total: ฿" + newTotal, 
                                    "Budget Exceeded", JOptionPane.WARNING_MESSAGE);
                            } 
                            // ถ้าใช้ไปตั้งแต่ 90% ขึ้นไป
                            else if (newTotal >= limit * 0.9) {
                                JOptionPane.showMessageDialog(panel, 
                                    "NOTICE: You have reached 90% of your budget limit for [" + catName + "].\nLimit: ฿" + limit + " | New Total: ฿" + newTotal, 
                                    "Budget Alert", JOptionPane.INFORMATION_MESSAGE);
                            }
                        }
                    }
                    user.addExpense(new Expense(amount, desc, catName, txDate));
                } else {
                    user.addIncome(new Income(amount, desc, catName, txDate));
                }
                
                DataManager.saveAll(user); 
                JOptionPane.showMessageDialog(panel, "Saved Successfully!");
                
                contentPanel.add(createDashboardPanel(), "DASHBOARD");
                contentCardLayout.show(contentPanel, "DASHBOARD");

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(panel, "Invalid amount. Numbers only.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        gbc.insets = new Insets(25, 15, 10, 15);
        panel.add(saveBtn, gbc);

        contentPanel.add(panel, "TX_FORM");
        contentCardLayout.show(contentPanel, "TX_FORM");
    }

    // ==========================================
    // SCREEN: EDIT BUDGET
    // ==========================================
    private JPanel createEditBudgetPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BG_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Manage Budgets & Categories");
        title.setForeground(SIDEBAR_COLOR);
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        panel.add(title, BorderLayout.NORTH);

        JPanel listPanel = new JPanel(new GridLayout(0, 1, 10, 10));
        listPanel.setBackground(BG_COLOR);
        
        for (BudgetCategory cat : user.getBudget().getCategoriesMap().values()) {
            JPanel catPanel = new JPanel(new BorderLayout());
            catPanel.setBackground(PANEL_COLOR);
            catPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230), 1, true),
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
            ));
            
            JLabel nameLabel = new JLabel(cat.getName() + " (Limit: ฿" + String.format("%,.2f", cat.getCreditLimit()) + ")");
            nameLabel.setForeground(TEXT_COLOR);
            nameLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
            
            // ทำให้ปุ่ม Rename สีเข้มขึ้น
            JButton renameBtn = new JButton("Rename");
            renameBtn.setBackground(SIDEBAR_COLOR);
            renameBtn.setForeground(Color.WHITE);
            renameBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
            renameBtn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
            renameBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            
            renameBtn.addActionListener(e -> {
                String newName = JOptionPane.showInputDialog(panel, "Enter new name for " + cat.getName() + ":", cat.getName());
                if (newName != null && !newName.trim().isEmpty() && !user.hasCategory(newName)) {
                    user.changeCategoryName(cat.getName(), newName);
                    DataManager.saveAll(user);
                    contentPanel.add(createEditBudgetPanel(), "EDIT_BUDGET"); 
                    contentCardLayout.show(contentPanel, "EDIT_BUDGET");
                }
            });
            
            catPanel.add(nameLabel, BorderLayout.CENTER);
            catPanel.add(renameBtn, BorderLayout.EAST);
            listPanel.add(catPanel);
        }

        JScrollPane scroll = new JScrollPane(listPanel);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        panel.add(scroll, BorderLayout.CENTER);

        JButton addCatBtn = new JButton("+ Add new category");
        addCatBtn.setBackground(ACCENT_BLUE);
        addCatBtn.setForeground(Color.WHITE);
        addCatBtn.setFont(new Font("SansSerif", Font.BOLD, 15));
        addCatBtn.setPreferredSize(new Dimension(200, 45));
        
        addCatBtn.addActionListener(e -> {
            String newName = JOptionPane.showInputDialog(panel, "New category name:");
            if (newName != null && !newName.trim().isEmpty() && !user.hasCategory(newName)) {
                String limitStr = JOptionPane.showInputDialog(panel, "Credit limit for " + newName + " (฿):");
                try {
                    double limit = Double.parseDouble(limitStr);
                    user.getBudget().addCategory(newName, limit);
                    DataManager.saveAll(user);
                    contentPanel.add(createEditBudgetPanel(), "EDIT_BUDGET");
                    contentCardLayout.show(contentPanel, "EDIT_BUDGET");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(panel, "Invalid limit amount.");
                }
            }
        });
        panel.add(addCatBtn, BorderLayout.SOUTH);

        return panel;
    }

    // ==========================================
    // SCREEN: ALL TRANSACTIONS (ห้ามแก้, ลงสี)
    // ==========================================
    private JPanel createAllTransactionsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BG_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Transaction History");
        title.setForeground(SIDEBAR_COLOR);
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        panel.add(title, BorderLayout.NORTH);

        String[] cols = {"Date", "Type", "Category", "Description", "Amount (฿)"};
        
        // --- ป้องกันการแก้ไขตาราง ---
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; 
            }
        };
        
        for (Transaction t : user.getTransactionLog()) {
            String type = (t instanceof Expense) ? "Expense" : "Income";
            String prefix = (t instanceof Expense) ? "- " : "+ ";
            model.addRow(new Object[]{t.getDate(), type, t.getCategoryName(), t.description, prefix + String.format("%,.2f", t.getAmount())});
        }

        JTable table = new JTable(model);
        table.setBackground(PANEL_COLOR);
        table.setGridColor(new Color(230, 235, 240));
        table.setRowHeight(35);
        table.setFont(new Font("SansSerif", Font.BOLD, 14));
        table.setShowVerticalLines(false);
        
        // --- ลงสีแยก Income (เขียว) และ Expense (แดง) ---
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, col);
                String type = (String) model.getValueAt(row, 1);
                
                if (!isSelected) {
                    if ("Income".equals(type)) {
                        c.setForeground(INCOME_COLOR);
                    } else if ("Expense".equals(type)) {
                        c.setForeground(EXPENSE_COLOR);
                    } else {
                        c.setForeground(TEXT_COLOR);
                    }
                }
                return c;
            }
        });
        
        JTableHeader header = table.getTableHeader();
        header.setBackground(SIDEBAR_COLOR);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("SansSerif", Font.BOLD, 14));
        header.setPreferredSize(new Dimension(100, 40));

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(PANEL_COLOR);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(200, 210, 220), 1));
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    // ==========================================
    // SCREEN: LINE CHART (SUMMARY)
    // ==========================================
    private JPanel createLineChartPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BG_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Daily Expense Summary");
        title.setForeground(SIDEBAR_COLOR);
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        panel.add(title, BorderLayout.NORTH);

        panel.add(new ExpenseLineChart(user), BorderLayout.CENTER);
        return panel;
    }

    // ==========================================
    // UTILS & CUSTOM COMPONENTS
    // ==========================================
    private JPanel createStatCard(String title, double amount, Color accentColor) {
        JPanel p = new JPanel(new GridLayout(2, 1));
        p.setBackground(PANEL_COLOR);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 225, 230), 2, true),
            BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(4, 0, 0, 0, accentColor),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
            )
        ));
        JLabel lblTitle = new JLabel(title, SwingConstants.CENTER);
        lblTitle.setForeground(SUBTEXT_COLOR);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        
        JLabel lblAmount = new JLabel(String.format("฿%,.2f", amount), SwingConstants.CENTER);
        lblAmount.setForeground(TEXT_COLOR);
        lblAmount.setFont(new Font("SansSerif", Font.BOLD, 24));
        
        p.add(lblTitle); p.add(lblAmount);
        return p;
    }

// ==========================================
    // PIE CHART WITH CENTERED LABELS & COLORED TABLE
    // ==========================================
    class BudgetPieChart extends JPanel {
        private MainUser user;
        private Color[][] palette = {
            {new Color(167, 243, 208), new Color(5, 150, 105)},    // Emerald Green
            {new Color(191, 219, 254), new Color(37, 99, 235)},    // Royal Blue
            {new Color(254, 202, 202), new Color(220, 38, 38)},    // Red
            {new Color(253, 230, 138), new Color(217, 119, 6)},    // Amber/Orange
            {new Color(233, 213, 255), new Color(124, 58, 237)}    // Violet
        };

        public BudgetPieChart(MainUser user) {
            this.user = user;
            setBackground(BG_COLOR);
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    showPieChartDetails();
                }
            });
        }

        private void showPieChartDetails() {
            String[] cols = {"Category", "Limit (฿)", "Used (฿)", "Remain (฿)", "Used %", "Remain %"};
            DefaultTableModel model = new DefaultTableModel(cols, 0);
            
            for (BudgetCategory cat : user.getBudget().getCategoriesMap().values()) {
                double limit = cat.getCreditLimit();
                if (limit == 0) continue;
                double used = cat.getExpenseLogs().stream().mapToDouble(Expense::getAmount).sum();
                double remain = limit - used;
                double usedPct = (used / limit) * 100;
                double remainPct = (remain / limit) * 100;

                model.addRow(new Object[]{
                    cat.getName(),
                    String.format("%,.2f", limit),
                    String.format("%,.2f", used),
                    String.format("%,.2f", remain),
                    String.format("%.1f%%", usedPct),
                    String.format("%.1f%%", remainPct)
                });
            }

            JTable table = new JTable(model);
            table.setEnabled(false);
            table.setRowHeight(35); // ปรับความสูงช่องให้ดูสวยขึ้น
            table.setBackground(PANEL_COLOR);
            table.setForeground(TEXT_COLOR);
            table.getTableHeader().setBackground(SIDEBAR_COLOR);
            table.getTableHeader().setForeground(Color.WHITE);
            table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));

            // --- สร้างสีไฮไลท์ให้คอลัมน์ Category (คอลัมน์แรกสุด) ---
            table.getColumnModel().getColumn(0).setCellRenderer(new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                    Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, col);
                    String catName = (String) value;
                    int idx = 0;
                    // หาสีให้ตรงกับหมวดหมู่
                    for (BudgetCategory cat : user.getBudget().getCategoriesMap().values()) {
                        if (cat.getName().equals(catName)) {
                            c.setBackground(palette[idx % palette.length][1]); // ใช้สีเข้มของหมวดหมู่
                            c.setForeground(Color.WHITE); // ตัวหนังสือสีขาว
                            break;
                        }
                        idx++;
                    }
                    setHorizontalAlignment(SwingConstants.CENTER);
                    return c;
                }
            });

            JScrollPane scroll = new JScrollPane(table);
            scroll.getViewport().setBackground(PANEL_COLOR);
            
            JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Budget Details", true);
            dialog.setSize(750, 300);
            dialog.setLocationRelativeTo(this);
            dialog.add(scroll);
            dialog.setVisible(true);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Map<String, BudgetCategory> cats = user.getBudget().getCategoriesMap();
            double totalLimit = cats.values().stream().mapToDouble(BudgetCategory::getCreditLimit).sum();

            if (totalLimit <= 0) {
                g2d.setColor(SUBTEXT_COLOR);
                g2d.setFont(new Font("SansSerif", Font.BOLD, 16));
                g2d.drawString("No budgets set. Click 'Manage Budgets' to add limits.", getWidth()/2 - 180, getHeight()/2);
                return;
            }

            int size = Math.min(getWidth(), getHeight()) - 60;
            int x = (getWidth() - size) / 2;
            int y = (getHeight() - size) / 2;

            double currentAngle = 90; 
            int colorIdx = 0;

            for (BudgetCategory cat : cats.values()) {
                double limit = cat.getCreditLimit();
                if (limit == 0) continue;

                double used = cat.getExpenseLogs().stream().mapToDouble(Expense::getAmount).sum();
                double sweepLimit = -(limit / totalLimit) * 360.0;
                double sweepUsed = -(used / totalLimit) * 360.0;

                // วาดสีอ่อน (Limit)
                g2d.setColor(palette[colorIdx % palette.length][0]);
                g2d.fill(new Arc2D.Double(x, y, size, size, currentAngle, sweepLimit, Arc2D.PIE));

                // วาดสีเข้ม (Used)
                g2d.setColor(palette[colorIdx % palette.length][1]);
                g2d.fill(new Arc2D.Double(x, y, size, size, currentAngle, sweepUsed, Arc2D.PIE));

                // เพิ่มขอบเข้มๆ แบ่งเส้นแต่ละหมวดหมู่
                g2d.setStroke(new BasicStroke(2f));
                g2d.setColor(SIDEBAR_COLOR); 
                g2d.draw(new Arc2D.Double(x, y, size, size, currentAngle, sweepLimit, Arc2D.PIE));

                // --- คำนวณจุดกึ่งกลางของเนื้อวงแหวนโดนัท ---
                double midAngle = currentAngle + (sweepLimit / 2.0);
                double rad = Math.toRadians(midAngle);
                
                // รัศมีกึ่งกลาง = 0.375 เท่าของความกว้าง (คือค่ากลางระหว่างวงใน 0.25 และวงนอก 0.5)
                double labelRadius = size * 0.375; 
                
                g2d.setFont(new Font("SansSerif", Font.BOLD, 14));
                FontMetrics fm = g2d.getFontMetrics();
                
                int labelX = x + size/2 + (int)(Math.cos(rad) * labelRadius) - fm.stringWidth(cat.getName())/2;
                int labelY = y + size/2 - (int)(Math.sin(rad) * labelRadius) + fm.getAscent()/2 - 2; 

                g2d.setColor(TEXT_COLOR); 
                g2d.drawString(cat.getName(), labelX, labelY);

                currentAngle += sweepLimit;
                colorIdx++;
            }
            
            // เจาะรูตรงกลาง
            g2d.setColor(BG_COLOR);
            int innerSize = size / 2;
            g2d.fillOval(x + size/4, y + size/4, innerSize, innerSize);
            
            // ขอบของรูตรงกลาง
            g2d.setStroke(new BasicStroke(2f));
            g2d.setColor(SIDEBAR_COLOR);
            g2d.drawOval(x + size/4, y + size/4, innerSize, innerSize);
            
            g2d.setColor(TEXT_COLOR);
            g2d.setFont(new Font("SansSerif", Font.BOLD, 14));
            String centerText = "Click for Details";
            g2d.drawString(centerText, (getWidth() - g2d.getFontMetrics().stringWidth(centerText))/2, getHeight()/2);
        }
    }

    class ExpenseLineChart extends JPanel {
        private MainUser user;
        private Color[][] palette = {
            {new Color(167, 243, 208), new Color(5, 150, 105)},    
            {new Color(191, 219, 254), new Color(37, 99, 235)},    
            {new Color(254, 202, 202), new Color(220, 38, 38)},    
            {new Color(253, 230, 138), new Color(217, 119, 6)},    
            {new Color(233, 213, 255), new Color(124, 58, 237)}    
        };

        public ExpenseLineChart(MainUser user) {
            this.user = user;
            setBackground(PANEL_COLOR);
            setBorder(BorderFactory.createLineBorder(new Color(220, 225, 230), 2));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            TreeSet<LocalDate> allDates = new TreeSet<>();
            Map<String, Map<LocalDate, Double>> catData = new LinkedHashMap<>();
            
            for (String catName : user.getBudget().getCategoriesMap().keySet()) {
                catData.put(catName, new HashMap<>());
            }

            for (Transaction t : user.getTransactionLog()) {
                if (t instanceof Expense) {
                    allDates.add(t.getDate());
                    Map<LocalDate, Double> dateMap = catData.get(t.getCategoryName());
                    if (dateMap != null) {
                        dateMap.put(t.getDate(), dateMap.getOrDefault(t.getDate(), 0.0) + t.getAmount());
                    }
                }
            }

            if (allDates.isEmpty()) {
                g2d.setColor(SUBTEXT_COLOR);
                g2d.setFont(new Font("SansSerif", Font.BOLD, 16));
                g2d.drawString("No expense data available to display.", 50, getHeight() / 2);
                return;
            }

            int paddingX = 60;
            int paddingY = 60;
            int width = getWidth() - (2 * paddingX);
            int height = getHeight() - (2 * paddingY);

            g2d.setColor(new Color(200, 210, 220));
            g2d.drawLine(paddingX, getHeight() - paddingY, paddingX, paddingY); 
            g2d.drawLine(paddingX, getHeight() - paddingY, getWidth() - paddingX, getHeight() - paddingY); 

            double maxAmount = 1.0;
            for (Map<LocalDate, Double> dates : catData.values()) {
                for (Double amt : dates.values()) {
                    if (amt > maxAmount) maxAmount = amt;
                }
            }
            maxAmount = maxAmount * 1.2; 

            int numPoints = allDates.size();
            int xStep = numPoints > 1 ? width / (numPoints - 1) : width;

            int dIdx = 0;
            g2d.setColor(TEXT_COLOR);
            g2d.setFont(new Font("SansSerif", Font.PLAIN, 12));
            for (LocalDate date : allDates) {
                int x = paddingX + (dIdx * xStep);
                g2d.drawString(date.toString().substring(5), x - 15, getHeight() - paddingY + 25);
                dIdx++;
            }

            int colorIdx = 0;
            int legendX = paddingX + 20; 
            int legendY = 20;

            for (BudgetCategory cat : user.getBudget().getCategoriesMap().values()) {
                Color darkColor = palette[colorIdx % palette.length][1];
                Map<LocalDate, Double> dailyAmt = catData.get(cat.getName());

                g2d.setColor(darkColor);
                g2d.setStroke(new BasicStroke(3f));

                int prevX = -1, prevY = -1;
                int i = 0;

                for (LocalDate date : allDates) {
                    double amount = dailyAmt.getOrDefault(date, 0.0);
                    int x = paddingX + (i * xStep);
                    int y = getHeight() - paddingY - (int) ((amount / maxAmount) * height);

                    g2d.fillOval(x - 5, y - 5, 10, 10);

                    if (prevX != -1) {
                        g2d.drawLine(prevX, prevY, x, y);
                    }

                    if (amount > 0) {
                        g2d.setFont(new Font("SansSerif", Font.BOLD, 12));
                        g2d.drawString(String.format("%.0f", amount), x - 10, y - 12);
                    }

                    prevX = x; 
                    prevY = y;
                    i++;
                }

                g2d.setColor(darkColor);
                g2d.fillRect(legendX, legendY, 15, 15);
                g2d.setColor(TEXT_COLOR);
                g2d.setFont(new Font("SansSerif", Font.BOLD, 13));
                g2d.drawString(cat.getName(), legendX + 25, legendY + 13);
                
                legendX += g2d.getFontMetrics().stringWidth(cat.getName()) + 45;
                if (legendX > getWidth() - 100) { 
                    legendX = paddingX + 20;
                    legendY += 25;
                }

                colorIdx++;
            }
        }
    }
}

// ==========================================
// CUSTOM COMPONENT: DATE PICKER DIALOG (ปฏิทิน)
// ==========================================
class DatePicker extends JDialog {
    private LocalDate selectedDate;
    private YearMonth currentYearMonth;
    private JLabel monthLabel;
    private JPanel daysPanel;

    public DatePicker(Frame parent, LocalDate initialDate) {
        super(parent, "Select Date", true);
        this.selectedDate = initialDate;
        this.currentYearMonth = YearMonth.from(initialDate);
        
        setLayout(new BorderLayout());
        setSize(350, 250);
        setLocationRelativeTo(parent);
        
        // ส่วนบน (เปลี่ยนเดือน)
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(11, 36, 71)); // SIDEBAR_COLOR
        
        JButton prevBtn = new JButton("<");
        JButton nextBtn = new JButton(">");
        prevBtn.setForeground(Color.WHITE); prevBtn.setBackground(new Color(11, 36, 71));
        nextBtn.setForeground(Color.WHITE); nextBtn.setBackground(new Color(11, 36, 71));
        
        monthLabel = new JLabel("", SwingConstants.CENTER);
        monthLabel.setForeground(Color.WHITE);
        monthLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        
        prevBtn.addActionListener(e -> { currentYearMonth = currentYearMonth.minusMonths(1); updateCalendar(); });
        nextBtn.addActionListener(e -> { currentYearMonth = currentYearMonth.plusMonths(1); updateCalendar(); });
        
        topPanel.add(prevBtn, BorderLayout.WEST);
        topPanel.add(monthLabel, BorderLayout.CENTER);
        topPanel.add(nextBtn, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);
        
        // ส่วนวัน
        daysPanel = new JPanel(new GridLayout(0, 7));
        daysPanel.setBackground(Color.WHITE);
        add(daysPanel, BorderLayout.CENTER);
        
        updateCalendar();
    }
    
    private void updateCalendar() {
        daysPanel.removeAll();
        monthLabel.setText(currentYearMonth.getMonth() + " " + currentYearMonth.getYear());
        
        String[] daysOfWeek = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
        for (String day : daysOfWeek) {
            JLabel lbl = new JLabel(day, SwingConstants.CENTER);
            lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
            daysPanel.add(lbl);
        }
        
        LocalDate firstOfMonth = currentYearMonth.atDay(1);
        int dayOfWeekValue = firstOfMonth.getDayOfWeek().getValue() % 7; // Sunday=0
        
        // ช่องว่างก่อนเริ่มวันที่ 1
        for (int i = 0; i < dayOfWeekValue; i++) {
            daysPanel.add(new JLabel(""));
        }
        
        // ปุ่มวันที่
        for (int i = 1; i <= currentYearMonth.lengthOfMonth(); i++) {
            int day = i;
            JButton dayBtn = new JButton(String.valueOf(day));
            dayBtn.setBackground(Color.WHITE);
            dayBtn.setBorder(BorderFactory.createLineBorder(new Color(230, 235, 240)));
            dayBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            
            // Highlight วันที่เลือก
            if (currentYearMonth.getYear() == selectedDate.getYear() && 
                currentYearMonth.getMonthValue() == selectedDate.getMonthValue() && 
                day == selectedDate.getDayOfMonth()) {
                dayBtn.setBackground(new Color(25, 118, 210)); // ACCENT_BLUE
                dayBtn.setForeground(Color.WHITE);
            }
            
            dayBtn.addActionListener(e -> {
                selectedDate = currentYearMonth.atDay(day);
                dispose(); // ปิดหน้าต่าง
            });
            daysPanel.add(dayBtn);
        }
        daysPanel.revalidate();
        daysPanel.repaint();
    }
    
    // Method สำหรับเรียกใช้งานแบบง่ายๆ
    public static LocalDate showDatePicker(Component parent, LocalDate initial) {
        Frame frame = (Frame) SwingUtilities.getWindowAncestor(parent);
        DatePicker dialog = new DatePicker(frame, initial);
        dialog.setVisible(true);
        return dialog.selectedDate; // คืนค่าวันที่เลือก
    }
}