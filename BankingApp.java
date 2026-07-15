package bank;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Main entry point - Rajarata Digital Banking Application with Swing GUI
// Run this file to launch the app
public class BankingApp {
    // Prevents duplicate popups if several related exceptions fire back-to-back
    static volatile boolean errorDialogVisible = false;

    // Colour palette
    static final Color BG       = new Color(15,  23,  42);
    static final Color PANEL    = new Color(30,  41,  59);
    static final Color ACCENT   = new Color(56, 189, 248);
    static final Color ACCENT2  = new Color(99, 236, 175);
    static final Color TEXT     = new Color(226, 232, 240);
    static final Color SUBTEXT  = new Color(148, 163, 184);
    static final Color DANGER   = new Color(248, 113, 113);
    static final Color WARNING  = new Color(251, 191,  36);

    // Fonts
    static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD,  22);
    static final Font FONT_LABEL = new Font("SansSerif", Font.BOLD,  13);
    static final Font FONT_BODY  = new Font("SansSerif", Font.PLAIN, 13);
    static final Font FONT_SMALL = new Font("SansSerif", Font.PLAIN, 11);
    static final Font FONT_MONO  = new Font("Monospaced", Font.PLAIN, 12);

    // Shared state — loaded once at startup, used across all screens
    static UserManager manager      = new UserManager();
    static LoanManager loanManager  = new LoanManager();
    static User        currentUser  = null;
    // Staff and Admin objects used for login and operations
    static Staff       staffObj     = new Staff();
    static Admin       adminObj     = new Admin();

    // Per-session notifications for current user
    static List<Notification> notifications = new ArrayList<>();

    // Currency rates (BONUS) — rates are per 1 LKR
    static final String[] CURRENCIES     = {"LKR", "USD", "EUR", "GBP", "INR"};
    static final double[] RATES_FROM_LKR = {1.0, 0.0031, 0.0028, 0.0024, 0.26};

    // Main
    public static void main(String[] args) {
        installGlobalErrorHandlers();
        SwingUtilities.invokeLater(() -> {
            // Load all data before showing the login screen
            manager.readData();
            loanManager = LoanManager.readData();
            AuditLog.loadFromFile();
            showLoginFrame();
        });
    }

    //  LOGIN / REGISTER FRAME
    static void showLoginFrame() {
        JFrame frame = makeFrame("Rajarata Digital Bank", 440, 580);

        JPanel root = darkPanel();
        root.setLayout(new BorderLayout());
        root.setBorder(BorderFactory.createEmptyBorder(24, 40, 24, 40));

        // Header
        JPanel header = darkPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel logo  = new JLabel("\uD83C\uDFE6", SwingConstants.CENTER);
        logo.setFont(new Font("SansSerif", Font.PLAIN, 48));
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel title = makeLabel("Rajarata Digital Bank", FONT_TITLE, ACCENT);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel sub   = makeLabel("Secure · Simple · Smart", FONT_SMALL, SUBTEXT);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);
        header.add(logo);
        header.add(Box.createVerticalStrut(8));
        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(sub);

        // Form card — role selector is INSIDE the card
        JPanel card = roundedCard();
        card.setLayout(new GridBagLayout());
        GridBagConstraints g = gbc();

        // Role selector row
        String[] roles = {"Customer", "Staff", "Admin"};
        JComboBox<String> roleBox = styledCombo(roles);

        // Dynamic hint label — shows credentials when Staff or Admin is selected
        JLabel hintLabel = makeLabel("", FONT_SMALL, WARNING);

        // Field labels — change based on role
        JLabel accLabel = makeLabel("Account Number", FONT_LABEL, TEXT);
        JTextField accField = styledField();
        JLabel pinLabel = makeLabel("PIN", FONT_LABEL, TEXT);
        JPasswordField pinField = styledPass();

        g.gridy = 0; card.add(makeLabel("Login As", FONT_LABEL, TEXT), g);
        g.gridy = 1; card.add(roleBox, g);
        g.gridy = 2; card.add(Box.createVerticalStrut(6), g);
        g.gridy = 3; card.add(hintLabel, g);
        g.gridy = 4; card.add(Box.createVerticalStrut(4), g);
        g.gridy = 5; card.add(accLabel, g);
        g.gridy = 6; card.add(accField, g);
        g.gridy = 7; card.add(Box.createVerticalStrut(6), g);
        g.gridy = 8; card.add(pinLabel, g);
        g.gridy = 9; card.add(pinField, g);
        g.gridy = 10; card.add(Box.createVerticalStrut(16), g);

        JButton loginBtn = primaryButton("Login");
        g.gridy = 11; card.add(loginBtn, g);

        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(51, 65, 85));
        sep.setBackground(new Color(51, 65, 85));
        g.gridy = 12; g.insets = new Insets(14, 0, 14, 0);
        card.add(sep, g);
        g.insets = new Insets(0, 0, 0, 0);

        JButton regBtn = ghostButton("New Customer? Register Here");
        g.gridy = 13; card.add(regBtn, g);

        // Update field labels and show default credentials when role changes
        roleBox.addActionListener(e -> {
            String role = (String) roleBox.getSelectedItem();
            if (role.equals("Staff")) {
                accLabel.setText("Staff ID");
                pinLabel.setText("Staff Password");
                hintLabel.setText("Default  →  ID: STAFF001  |  Password: staff123");
            } else if (role.equals("Admin")) {
                accLabel.setText("Admin ID");
                pinLabel.setText("Admin Password");
                hintLabel.setText("Default  →  ID: ADMIN001  |  Password: admin123");
            } else {
                accLabel.setText("Account Number");
                pinLabel.setText("PIN");
                hintLabel.setText("");
            }
            card.revalidate();
            card.repaint();
        });

        // Login action
        loginBtn.addActionListener(e -> {
            String acc = accField.getText().trim();
            String pin = new String(pinField.getPassword()).trim();
            if (acc.isEmpty() || pin.isEmpty()) { showError(frame, "Please fill all fields."); return; }

            String role = (String) roleBox.getSelectedItem();

            // Staff and Admin login use hardcoded credentials from their classes
            if (role.equals("Staff")) {
                if (Staff.login(acc, pin)) {
                    FraudDetection.resetFailedLogin(acc);
                    safeSwitchFrame(frame, BankingApp::showStaffDashboard);
                } else {
                    FraudDetection.recordFailedLogin(acc);
                    AuditLog.log("FailedLogin", "Staff login failed for ID: " + acc, acc);
                    showError(frame, "Invalid Staff ID or Password.");
                }
                return;
            }

            if (role.equals("Admin")) {
                if (Admin.login(acc, pin)) {
                    FraudDetection.resetFailedLogin(acc);
                    safeSwitchFrame(frame, BankingApp::showAdminDashboard);
                } else {
                    FraudDetection.recordFailedLogin(acc);
                    AuditLog.log("FailedLogin", "Admin login failed for ID: " + acc, acc);
                    showError(frame, "Invalid Admin ID or Password.");
                }
                return;
            }

            // Customer login
            boolean found = false;
            for (User u : manager.users) {
                for (CreatAccount a : u.getaccounts()) {
                    if (a.getAccNumber().equals(acc) && a.getPin().equals(pin)) {
                        currentUser = u;
                        // Load notifications for this session (low balance, overdue loans)
                        notifications.clear();
                        for (CreatAccount ca : u.getaccounts()) {
                            Notification.checkLowBalance(ca, notifications);
                        }
                        for (Loan loan : loanManager.getLoansForAccount(acc)) {
                            Notification.checkLoanDue(loan, notifications);
                        }
                        FraudDetection.resetFailedLogin(acc);
                        found = true;
                        safeSwitchFrame(frame, BankingApp::showDashboard);
                        return;
                    }
                }
            }
            if (!found) {
                boolean flagged = FraudDetection.recordFailedLogin(acc);
                AuditLog.log("FailedLogin", "Customer login failed for acc: " + acc, acc);
                if (flagged) {
                    showError(frame, "Incorrect Account Number or PIN.\n⚠ Multiple failed attempts detected.");
                } else {
                    showError(frame, "Incorrect Account Number or PIN.");
                }
            }
        });

        regBtn.addActionListener(e -> safeSwitchFrame(frame, BankingApp::showRegisterFrame));
        pinField.addActionListener(e -> loginBtn.doClick());

        root.add(header, BorderLayout.NORTH);
        root.add(Box.createVerticalStrut(16), BorderLayout.CENTER);
        root.add(card, BorderLayout.SOUTH);
        frame.add(root);
        frame.setVisible(true);
    }

    //  REGISTER FRAME
    static void showRegisterFrame() {
        JFrame frame = makeFrame("Register New Customer", 440, 520);
        JPanel root = darkPanel();
        root.setLayout(new BorderLayout());
        root.setBorder(BorderFactory.createEmptyBorder(24, 40, 24, 40));

        JPanel card = roundedCard();
        card.setLayout(new GridBagLayout());
        GridBagConstraints g = gbc();

        JTextField nameField    = styledField();
        JTextField accField     = styledField();
        JPasswordField pinField = styledPass();
        JTextField balField     = styledField();
        String[] types = {"Savings Account", "Checking Account", "Student Account", "Fixed Deposit Account"};
        JComboBox<String> typeBox = styledCombo(types);

        g.gridy = 0; card.add(makeLabel("Create Account", FONT_TITLE, ACCENT), g);
        g.gridy = 1; card.add(Box.createVerticalStrut(12), g);
        addFormRow(card, g, 2,  "Full Name",             nameField);
        addFormRow(card, g, 4,  "Account Number",        accField);
        addFormRow(card, g, 6,  "PIN",                   pinField);
        addFormRow(card, g, 8,  "Opening Balance (Rs.)", balField);
        addFormRow(card, g, 10, "Account Type",          typeBox);

        g.gridy = 12; g.insets = new Insets(16, 0, 0, 0);
        JButton regBtn = primaryButton("Create Account");
        card.add(regBtn, g);

        g.gridy = 13; g.insets = new Insets(8, 0, 0, 0);
        JButton backBtn = ghostButton("Back to Login");
        card.add(backBtn, g);

        regBtn.addActionListener(e -> {
            String name   = nameField.getText().trim();
            String accNum = accField.getText().trim();
            String pin    = new String(pinField.getPassword()).trim();
            String balStr = balField.getText().trim();
            if (name.isEmpty() || accNum.isEmpty() || pin.isEmpty() || balStr.isEmpty()) {
                showError(frame, "Please fill all fields."); return;
            }
            double bal;
            try { bal = Double.parseDouble(balStr); } catch (Exception ex) {
                showError(frame, "Invalid balance amount."); return;
            }
            for (User u : manager.users) {
                for (CreatAccount a : u.getaccounts()) {
                    if (a.getAccNumber().equals(accNum)) {
                        showError(frame, "Account number already exists."); return;
                    }
                }
            }
            int typeIdx = typeBox.getSelectedIndex() + 1;
            CreatAccount account = buildAccount(typeIdx, name, accNum, pin, bal);
            if (account == null) { showError(frame, "Error creating account."); return; }

            User existing = null;
            for (User u : manager.users) {
                if (u.getusername() != null && u.getusername().equalsIgnoreCase(name)) {
                    existing = u; break;
                }
            }
            if (existing != null) {
                existing.addAccount(account);
            } else {
                User newUser = new User();
                newUser.setuser(name);
                newUser.addAccount(account);
                manager.users.add(newUser);
            }
            manager.saveData();
            showInfo(frame, "Account created!\nAccount Number: " + accNum);
            safeSwitchFrame(frame, BankingApp::showLoginFrame);
        });

        backBtn.addActionListener(e -> safeSwitchFrame(frame, BankingApp::showLoginFrame));

        JScrollPane scroll = new JScrollPane(card);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        root.add(scroll, BorderLayout.CENTER);
        frame.add(root);
        frame.setVisible(true);
    }

    //  CUSTOMER DASHBOARD
    static void showDashboard() {
        JFrame frame = makeFrame("Dashboard — " + currentUser.getusername(), 820, 600);
        JPanel root  = darkPanel();
        root.setLayout(new BorderLayout(0, 0));

        // Sidebar
        JPanel sidebar = new JPanel();
        sidebar.setBackground(PANEL);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(190, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(24, 16, 24, 16));

        JLabel userLbl = makeLabel("  " + currentUser.getusername(), FONT_LABEL, ACCENT);
        userLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(userLbl);
        sidebar.add(Box.createVerticalStrut(4));
        JLabel roleLbl = makeLabel("  Customer", FONT_SMALL, SUBTEXT);
        roleLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(roleLbl);
        sidebar.add(Box.createVerticalStrut(20));

        // Notification badge
        JLabel notifLbl = makeLabel("  \uD83D\uDD14 Alerts: " + notifications.size(), FONT_SMALL,
                notifications.isEmpty() ? SUBTEXT : WARNING);
        notifLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(notifLbl);
        sidebar.add(Box.createVerticalStrut(8));

        JSeparator div = new JSeparator();
        div.setForeground(new Color(51, 65, 85));
        div.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sidebar.add(div);
        sidebar.add(Box.createVerticalStrut(16));

        String[] navItems = {"  Overview", "  Deposit", "  Withdraw",
                             "  Transfer", "  Bill Payment", "  Loans",
                             "  Transactions", "  Statement", "  Alerts",
                             "  New Account", "  Logout"};
        String[] keys = {"overview","deposit","withdraw","transfer","bills","loans",
                         "transactions","statement","alerts","newaccount","logout"};

        JPanel content = darkPanel();
        content.setLayout(new CardLayout());
        CardLayout cl = (CardLayout) content.getLayout();

        // panelMap holds a reference to each panel so we can remove and rebuild on navigation
        Map<String, JPanel> panelMap = new HashMap<>();

        panelMap.put("overview",     buildOverviewPanel());
        panelMap.put("deposit",      buildOperationPanel("Deposit",  "deposit",  frame));
        panelMap.put("withdraw",     buildOperationPanel("Withdraw", "withdraw", frame));
        panelMap.put("transfer",     buildTransferPanel(frame));
        panelMap.put("bills",        buildBillPaymentPanel(frame));
        panelMap.put("loans",        buildLoanPanel(frame));
        panelMap.put("transactions", buildTxPanel());
        panelMap.put("statement",    buildStatementPanel());
        panelMap.put("alerts",       buildAlertsPanel());
        panelMap.put("newaccount",   buildNewAccountPanel(frame));

        for (Map.Entry<String, JPanel> entry : panelMap.entrySet()) {
            content.add(entry.getValue(), entry.getKey());
        }

        for (int i = 0; i < navItems.length; i++) {
            final String key = keys[i];
            JButton btn = navButton(navItems[i]);
            btn.addActionListener(e -> {
                if (key.equals("logout")) {
                    currentUser = null;
                    notifications.clear();
                    safeSwitchFrame(frame, BankingApp::showLoginFrame);
                } else {
                    // Remove old panel by reference, build fresh, re-add
                    JPanel old = panelMap.get(key);
                    if (old != null) content.remove(old);
                    JPanel fresh = buildFreshPanel(key, frame);
                    panelMap.put(key, fresh);
                    content.add(fresh, key);
                    cl.show(content, key);
                    content.revalidate();
                    content.repaint();
                }
            });
            sidebar.add(btn);
            sidebar.add(Box.createVerticalStrut(2));
        }

        root.add(sidebar, BorderLayout.WEST);
        root.add(content, BorderLayout.CENTER);
        frame.add(root);
        frame.setVisible(true);
    }

    // Rebuilds a panel by key - called every time a nav button is clicked
    // so balances and loan lists always show the latest data
    static JPanel buildFreshPanel(String key, JFrame frame) {
        switch (key) {
            case "overview":     return buildOverviewPanel();
            case "deposit":      return buildOperationPanel("Deposit",  "deposit",  frame);
            case "withdraw":     return buildOperationPanel("Withdraw", "withdraw", frame);
            case "transfer":     return buildTransferPanel(frame);
            case "bills":        return buildBillPaymentPanel(frame);
            case "loans":        return buildLoanPanel(frame);
            case "transactions": return buildTxPanel();
            case "statement":    return buildStatementPanel();
            case "alerts":       return buildAlertsPanel();
            case "newaccount":   return buildNewAccountPanel(frame);
            default:             return darkPanel();
        }
    }

    // Overview panel
    static JPanel buildOverviewPanel() {
        JPanel p = darkPanel();
        p.setLayout(new BorderLayout());
        p.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        p.add(makeLabel("Account Overview", FONT_TITLE, TEXT), BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(0, 2, 12, 12));
        cards.setOpaque(false);
        cards.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));

        for (CreatAccount acc : currentUser.getaccounts()) {
            JPanel card = roundedCard();
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.add(makeLabel(acc.getClass().getSimpleName(), FONT_LABEL, ACCENT));
            card.add(Box.createVerticalStrut(6));
            card.add(makeLabel("Acc No: " + acc.getAccNumber(), FONT_SMALL, SUBTEXT));
            card.add(Box.createVerticalStrut(8));
            card.add(makeLabel("Rs. " + String.format("%.2f", acc.getbalance()), FONT_TITLE, ACCENT2));
            // Show active loan count so customer can see at a glance
            List<Loan> myLoans = loanManager.getLoansForAccount(acc.getAccNumber());
            long activeLoans = myLoans.stream().filter(l -> l.getStatus().equals("Active") || l.getStatus().equals("Approved")).count();
            if (activeLoans > 0) {
                card.add(Box.createVerticalStrut(4));
                card.add(makeLabel("Active Loans: " + activeLoans, FONT_SMALL, WARNING));
            }
            cards.add(card);
        }

        if (currentUser.getaccounts().isEmpty()) {
            cards.add(makeLabel("No accounts found. Open one from the sidebar.", FONT_BODY, SUBTEXT));
        }

        JScrollPane scroll = new JScrollPane(cards);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    // Deposit / Withdraw panel
    static JPanel buildOperationPanel(String label, String op, JFrame parent) {
        JPanel p = darkPanel();
        p.setLayout(new GridBagLayout());

        JPanel card = roundedCard();
        card.setLayout(new GridBagLayout());
        GridBagConstraints g = gbc();

        List<CreatAccount> accs = currentUser.getaccounts();
        String[] accNums = accs.stream()
            .map(a -> a.getAccNumber() + "  (" + a.getClass().getSimpleName() + ")")
            .toArray(String[]::new);
        JComboBox<String> accBox = styledCombo(accNums.length > 0 ? accNums : new String[]{"No accounts"});
        JTextField amtField = styledField();

        g.gridy = 0; card.add(makeLabel(label + " Money", FONT_TITLE, ACCENT), g);
        g.gridy = 1; card.add(Box.createVerticalStrut(12), g);
        addFormRow(card, g, 2, "Account",    accBox);
        addFormRow(card, g, 4, "Amount (Rs.)", amtField);

        JLabel balLabel = makeLabel("", FONT_BODY, ACCENT2);
        g.gridy = 6; g.insets = new Insets(8, 0, 0, 0);
        card.add(balLabel, g);
        g.insets = new Insets(0, 0, 0, 0);

        if (!accs.isEmpty()) {
            balLabel.setText("Current Balance: Rs." + String.format("%.2f", accs.get(0).getbalance()));
            accBox.addActionListener(e -> {
                int idx = accBox.getSelectedIndex();
                if (idx >= 0 && idx < accs.size())
                    balLabel.setText("Current Balance: Rs." + String.format("%.2f", accs.get(idx).getbalance()));
            });
        }

        g.gridy = 7; g.insets = new Insets(16, 0, 0, 0);
        JButton btn = primaryButton(label);
        card.add(btn, g);

        btn.addActionListener(e -> {
            if (accs.isEmpty()) { showError(parent, "No accounts available."); return; }
            double amt;
            try { amt = Double.parseDouble(amtField.getText().trim()); }
            catch (Exception ex) { showError(parent, "Enter a valid amount."); return; }
            if (amt <= 0) { showError(parent, "Amount must be greater than zero."); return; }

            CreatAccount acc = accs.get(accBox.getSelectedIndex());

            // Run fraud check before processing - flags to audit log if suspicious
            if (op.equals("withdraw")) {
                FraudDetection.analyseTransaction(acc, amt, "Withdraw", notifications);
                if (amt > acc.getbalance()) {
                    // Log overdraft attempt so admin can see it in the audit report
                    AuditLog.log("Overdraft", "Attempted overdraft of Rs." + amt +
                        " on account " + acc.getAccNumber(), acc.getAccNumber());
                    Notification.transactionFailed(acc.getAccNumber(),
                        "Insufficient balance for Rs." + String.format("%.2f", amt), notifications);
                    showError(parent, "Insufficient balance.\nAttempt logged."); return;
                }
                acc.withdraw(amt);
                acc.addToTransaction(new TransactionHistory(
                    (int)(Math.random()*100000), "Withdraw", amt, java.time.LocalDateTime.now()));
            } else {
                acc.deposite(amt);
                acc.addToTransaction(new TransactionHistory(
                    (int)(Math.random()*100000), "Deposit", amt, java.time.LocalDateTime.now()));
            }

            // Low balance notification after operation
            Notification.checkLowBalance(acc, notifications);
            manager.saveData();
            amtField.setText("");
            balLabel.setText("Current Balance: Rs." + String.format("%.2f", acc.getbalance()));
            showInfo(parent, label + " successful!\nNew Balance: Rs." + String.format("%.2f", acc.getbalance()));
        });

        p.add(card);
        return p;
    }

    // Transfer panel
    static JPanel buildTransferPanel(JFrame parent) {
        JPanel p = darkPanel();
        p.setLayout(new GridBagLayout());

        JPanel card = roundedCard();
        card.setLayout(new GridBagLayout());
        GridBagConstraints g = gbc();

        List<CreatAccount> accs = currentUser.getaccounts();
        String[] accNums = accs.stream()
            .map(a -> a.getAccNumber() + "  (" + a.getClass().getSimpleName() + ")")
            .toArray(String[]::new);

        JComboBox<String> fromBox    = styledCombo(accNums.length > 0 ? accNums : new String[]{"No accounts"});
        JTextField destAccField      = styledField();
        JTextField destNameField     = styledField();
        JTextField amtField          = styledField();

        // BONUS: currency selection
        JComboBox<String> currBox    = styledCombo(CURRENCIES);

        g.gridy = 0; card.add(makeLabel("Transfer Money", FONT_TITLE, ACCENT), g);
        g.gridy = 1; card.add(Box.createVerticalStrut(12), g);
        addFormRow(card, g, 2, "From Account",             fromBox);
        addFormRow(card, g, 4, "Destination Account No.",  destAccField);
        addFormRow(card, g, 6, "Destination Holder Name",  destNameField);
        addFormRow(card, g, 8, "Amount",                    amtField);
        addFormRow(card, g, 10, "Currency (BONUS)",         currBox);

        g.gridy = 12; g.insets = new Insets(16, 0, 0, 0);
        JButton btn = primaryButton("Transfer");
        card.add(btn, g);

        btn.addActionListener(e -> {
            if (accs.isEmpty()) { showError(parent, "No accounts available."); return; }
            double amt;
            try { amt = Double.parseDouble(amtField.getText().trim()); }
            catch (Exception ex) { showError(parent, "Enter a valid amount."); return; }

            // BONUS: convert the entered amount to LKR before deducting
            int currIdx = currBox.getSelectedIndex();
            double amtInLKR = (currIdx == 0) ? amt : (amt / RATES_FROM_LKR[currIdx]);

            CreatAccount from = accs.get(fromBox.getSelectedIndex());
            if (amtInLKR <= 0 || amtInLKR > from.getbalance()) {
                AuditLog.log("Overdraft", "Failed transfer of Rs." + String.format("%.2f", amtInLKR) +
                    " from acc " + from.getAccNumber(), from.getAccNumber());
                Notification.transactionFailed(from.getAccNumber(),
                    "Transfer of Rs." + String.format("%.2f", amtInLKR) + " failed - insufficient balance", notifications);
                showError(parent, "Invalid amount or insufficient balance."); return;
            }

            // Fraud check
            FraudDetection.analyseTransaction(from, amtInLKR, "Transfer Out", notifications);

            String destAcc  = destAccField.getText().trim();
            String destName = destNameField.getText().trim();
            boolean found   = false;

            for (User u : manager.users) {
                for (CreatAccount a : u.getaccounts()) {
                    if (a.getAccNumber().equals(destAcc) &&
                        u.getusername() != null && u.getusername().equalsIgnoreCase(destName)) {
                        from.setnewbalanceaftertrans(amtInLKR);
                        a.deposite(amtInLKR);
                        from.addToTransaction(new TransactionHistory(
                            (int)(Math.random()*100000), "Transfer Out", amtInLKR, java.time.LocalDateTime.now()));
                        a.addToTransaction(new TransactionHistory(
                            (int)(Math.random()*100000), "Transfer In",  amtInLKR, java.time.LocalDateTime.now()));
                        // Transfer success notification
                        Notification.transferSuccess(from.getAccNumber(), amtInLKR, destAcc, notifications);
                        Notification.checkLowBalance(from, notifications);
                        found = true; break;
                    }
                }
                if (found) break;
            }

            if (!found) {
                AuditLog.log("FailedTransfer", "Destination acc " + destAcc + " not found.", from.getAccNumber());
                showError(parent, "Destination account not found."); return;
            }
            manager.saveData();
            String currencyNote = currIdx == 0 ? "" :
                "\n(" + String.format("%.2f", amt) + " " + CURRENCIES[currIdx] +
                " = Rs." + String.format("%.2f", amtInLKR) + " LKR)";
            showInfo(parent, "Transfer of Rs." + String.format("%.2f", amtInLKR) + " successful!" + currencyNote);
            amtField.setText(""); destAccField.setText(""); destNameField.setText("");
        });

        p.add(card);
        return p;
    }

    // Bill Payment panel
    static JPanel buildBillPaymentPanel(JFrame parent) {
        JPanel p = darkPanel();
        p.setLayout(new GridBagLayout());

        JPanel card = roundedCard();
        card.setLayout(new GridBagLayout());
        GridBagConstraints g = gbc();

        List<CreatAccount> accs = currentUser.getaccounts();
        String[] accNums = accs.stream()
            .map(a -> a.getAccNumber() + "  (" + a.getClass().getSimpleName() + ")")
            .toArray(String[]::new);
        JComboBox<String> accBox  = styledCombo(accNums.length > 0 ? accNums : new String[]{"No accounts"});
        String[] billTypes = {"Electricity", "Water", "Internet"};
        JComboBox<String> billBox = styledCombo(billTypes);
        JTextField billNoField    = styledField();
        JTextField amtField       = styledField();

        g.gridy = 0; card.add(makeLabel("Utility Bill Payment", FONT_TITLE, ACCENT), g);
        g.gridy = 1; card.add(Box.createVerticalStrut(12), g);
        addFormRow(card, g, 2,  "Pay From Account", accBox);
        addFormRow(card, g, 4,  "Bill Type",         billBox);
        addFormRow(card, g, 6,  "Bill Number",        billNoField);
        addFormRow(card, g, 8,  "Amount (Rs.)",       amtField);

        g.gridy = 10; g.insets = new Insets(16, 0, 0, 0);
        JButton btn = primaryButton("Pay Bill");
        card.add(btn, g);

        btn.addActionListener(e -> {
            if (accs.isEmpty()) { showError(parent, "No accounts available."); return; }
            String billNo = billNoField.getText().trim();
            if (billNo.isEmpty()) { showError(parent, "Enter bill number."); return; }
            double amt;
            try { amt = Double.parseDouble(amtField.getText().trim()); }
            catch (Exception ex) { showError(parent, "Enter valid amount."); return; }

            CreatAccount acc = accs.get(accBox.getSelectedIndex());
            String billType = (String) billBox.getSelectedItem();

            BillPayment bill = new BillPayment(
                (int)(Math.random()*100000), billType, billNo, amt, acc.getAccNumber());

            if (bill.processPayment(acc)) {
                notifications.add(new Notification(acc.getAccNumber(), "Bill",
                    "✅ " + billType + " bill No." + billNo + " of Rs." +
                    String.format("%.2f", amt) + " paid successfully."));
                Notification.checkLowBalance(acc, notifications);
                manager.saveData();
                amtField.setText(""); billNoField.setText("");
                showInfo(parent, billType + " bill paid successfully!\nBill No: " + billNo +
                    "\nAmount: Rs." + String.format("%.2f", amt));
            } else {
                Notification.transactionFailed(acc.getAccNumber(),
                    "Bill payment failed - insufficient balance", notifications);
                AuditLog.log("FailedTransaction", "Bill payment failed for acc " + acc.getAccNumber(), acc.getAccNumber());
                showError(parent, "Insufficient balance to pay this bill.");
            }
        });

        p.add(card);
        return p;
    }

    // Loan panel
    static JPanel buildLoanPanel(JFrame parent) {
        JPanel p = darkPanel();
        p.setLayout(new BorderLayout(0, 0));
        p.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        p.add(makeLabel("Loan Management", FONT_TITLE, TEXT), BorderLayout.NORTH);

        //  LEFT — Apply for a new loan
        JPanel applyCard = roundedCard();
        applyCard.setLayout(new GridBagLayout());
        GridBagConstraints g = gbc();

        List<CreatAccount> accs = currentUser.getaccounts();
        String[] accNums = accs.stream()
            .map(a -> a.getAccNumber() + "  (" + a.getClass().getSimpleName() + ")")
            .toArray(String[]::new);
        JComboBox<String> accBox    = styledCombo(accNums.length > 0 ? accNums : new String[]{"No accounts"});
        JTextField        amtField  = styledField();
        JTextField        durField  = styledField();
        JLabel            schedLbl  = makeLabel("", FONT_SMALL, ACCENT2);

        g.gridy = 0; applyCard.add(makeLabel("Apply for a Loan", FONT_LABEL, ACCENT), g);
        g.gridy = 1; applyCard.add(Box.createVerticalStrut(8), g);
        addFormRow(applyCard, g, 2, "Account",             accBox);
        addFormRow(applyCard, g, 4, "Loan Amount (Rs.)",   amtField);
        addFormRow(applyCard, g, 6, "Duration (Months)",   durField);

        g.gridy = 8;  g.insets = new Insets(4,0,0,0); applyCard.add(schedLbl, g);
        g.gridy = 9;  g.insets = new Insets(8,0,0,0);
        JButton calcBtn  = ghostButton("Calculate Repayment Schedule");
        applyCard.add(calcBtn, g);
        g.gridy = 10; g.insets = new Insets(8,0,0,0);
        JButton applyBtn = primaryButton("Apply for Loan");
        applyCard.add(applyBtn, g);

        calcBtn.addActionListener(e -> {
            double loanAmt; int months;
            try {
                loanAmt = Double.parseDouble(amtField.getText().trim());
                months  = Integer.parseInt(durField.getText().trim());
            } catch (Exception ex) { showError(parent, "Enter valid amount and duration."); return; }
            double rate          = calculateLoanInterestRate(months);
            double totalInterest = (loanAmt * rate * months) / (100.0 * 12);
            double monthly       = (loanAmt + totalInterest) / months;
            schedLbl.setText("Rate: " + rate + "%  |  Monthly: Rs." +
                String.format("%.2f", monthly) + "  |  Total: Rs." +
                String.format("%.2f", loanAmt + totalInterest));
        });

        // Loan list text area and pay dropdown — shared references so apply
        //    can refresh the list and pay dropdown immediately
        JTextArea loanArea = new JTextArea();
        loanArea.setFont(FONT_MONO);
        loanArea.setBackground(PANEL);
        loanArea.setForeground(TEXT);
        loanArea.setEditable(false);
        loanArea.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // Dropdown of active/approved loans for this customer (Loan ID — amount)
        JComboBox<String> loanDropdown = styledCombo(new String[]{"-- Select Loan --"});

        // Refreshes loan list and pay dropdown together - called after apply and after payment
        Runnable refreshLoans = () -> {
            StringBuilder sb = new StringBuilder();
            sb.append("My Loans\n");
            sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
            loanDropdown.removeAllItems();
            loanDropdown.addItem("-- Select Loan to Pay --");
            boolean hasLoans = false;
            for (CreatAccount acc : currentUser.getaccounts()) {
                for (Loan loan : loanManager.getLoansForAccount(acc.getAccNumber())) {
                    hasLoans = true;
                    sb.append(loan.toString()).append("\n");
                    if (loan.getNextDueDate() != null)
                        sb.append("  Next Due : ").append(loan.getNextDueDate())
                          .append(loan.isOverdue() ? "  *** OVERDUE ***" : "").append("\n");
                    sb.append("\n");
                    // Only add active/approved loans to the pay dropdown
                    if (loan.getStatus().equals("Active") || loan.getStatus().equals("Approved")) {
                        loanDropdown.addItem("Loan ID " + loan.getLoanId() +
                            "  |  Rs." + String.format("%.2f", loan.getRemainingBalance()) +
                            " remaining  |  Instalment Rs." +
                            String.format("%.2f", loan.getMonthlyInstalment()));
                    }
                }
            }
            if (!hasLoans) sb.append("No loans found.\n");
            loanArea.setText(sb.toString());
            loanArea.setCaretPosition(0);
        };

        // Build initial content
        refreshLoans.run();

        applyBtn.addActionListener(e -> {
            if (accs.isEmpty()) { showError(parent, "No accounts available."); return; }
            double loanAmt; int months;
            try {
                loanAmt = Double.parseDouble(amtField.getText().trim());
                months  = Integer.parseInt(durField.getText().trim());
            } catch (Exception ex) { showError(parent, "Enter valid amount and duration."); return; }
            if (loanAmt <= 0 || months <= 0) { showError(parent, "Invalid values."); return; }
            CreatAccount acc = accs.get(accBox.getSelectedIndex());
            double rate = calculateLoanInterestRate(months);
            Loan loan = new Loan(0, currentUser.getusername(), acc.getAccNumber(), loanAmt, rate, months);
            loanManager.addLoan(loan);
            loanManager.saveData();
            notifications.add(new Notification(acc.getAccNumber(), "Loan",
                "\uD83D\uDD14 Loan application submitted. Loan ID: " + loan.getLoanId() +
                ". Awaiting staff approval."));
            amtField.setText(""); durField.setText(""); schedLbl.setText("");
            refreshLoans.run();   // refresh list + dropdown immediately
            showInfo(parent, "Loan application submitted!\nLoan ID: " + loan.getLoanId() +
                "\nAmount: Rs." + String.format("%.2f", loanAmt) +
                "\nRate: " + rate + "%  |  Duration: " + months + " months" +
                "\nAwaiting staff approval.");
        });

        //  RIGHT — My loans list + Pay instalment
        JScrollPane loanScroll = new JScrollPane(loanArea);
        loanScroll.setBorder(BorderFactory.createLineBorder(new Color(51,65,85)));

        // Pay instalment card — dropdown + button, no manual ID entry
        JPanel payCard = roundedCard();
        payCard.setLayout(new GridBagLayout());
        GridBagConstraints gp = gbc();

        gp.gridy = 0; payCard.add(makeLabel("Pay Loan Instalment", FONT_LABEL, ACCENT), gp);
        gp.gridy = 1; payCard.add(Box.createVerticalStrut(6), gp);
        gp.gridy = 2; gp.insets = new Insets(0,0,2,0);
        payCard.add(makeLabel("Select Loan", FONT_LABEL, TEXT), gp);
        gp.gridy = 3; gp.insets = new Insets(0,0,8,0);
        payCard.add(loanDropdown, gp);
        gp.gridy = 4; gp.insets = new Insets(4,0,0,0);
        JButton payBtn = primaryButton("Pay Instalment");
        payCard.add(payBtn, gp);
        gp.gridy = 5; gp.insets = new Insets(6,0,0,0);
        JButton refreshBtn = ghostButton("Refresh Loan List");
        payCard.add(refreshBtn, gp);

        refreshBtn.addActionListener(e -> refreshLoans.run());

        payBtn.addActionListener(e -> {
            int selectedIdx = loanDropdown.getSelectedIndex();
            if (selectedIdx <= 0) {
                showError(parent, "Please select a loan from the dropdown."); return;
            }
            // Parse loan ID from the dropdown text  "Loan ID 3  |  Rs. ..."
            String selectedText = (String) loanDropdown.getSelectedItem();
            int loanId;
            try {
                // text format: "Loan ID 3  |  ..."
                String idPart = selectedText.split("\\|")[0].trim();   // "Loan ID 3"
                loanId = Integer.parseInt(idPart.replace("Loan ID", "").trim());
            } catch (Exception ex) {
                showError(parent, "Could not read Loan ID from selection. Please refresh and try again."); return;
            }
            Loan loan = loanManager.findLoanById(loanId);
            if (loan == null) { showError(parent, "Loan not found. Please refresh."); return; }
            if (!loan.getStatus().equals("Active") && !loan.getStatus().equals("Approved")) {
                showError(parent, "Loan is not active.\nStatus: " + loan.getStatus()); return;
            }
            // Find the account
            CreatAccount payAcc = null;
            for (CreatAccount ac : currentUser.getaccounts()) {
                if (ac.getAccNumber().equals(loan.getAccountNumber())) { payAcc = ac; break; }
            }
            if (payAcc == null) { showError(parent, "Account not found for this loan."); return; }
            double instalment = loan.getMonthlyInstalment();
            if (payAcc.getbalance() < instalment) {
                showError(parent, "Insufficient balance.\nInstalment due: Rs." +
                    String.format("%.2f", instalment) +
                    "\nCurrent balance: Rs." + String.format("%.2f", payAcc.getbalance())); return;
            }
            payAcc.withdraw(instalment);
            payAcc.addToTransaction(new TransactionHistory(
                (int)(Math.random()*100000), "Loan Instalment", instalment, java.time.LocalDateTime.now()));
            // Apply late penalty if overdue before paying
            if (loan.isOverdue()) loan.applyLatePenalty();
            loan.payInstalment();
            loanManager.saveData();
            manager.saveData();
            notifications.add(new Notification(payAcc.getAccNumber(), "Loan",
                "\u2705 Loan instalment of Rs." + String.format("%.2f", instalment) +
                " paid for Loan ID " + loanId +
                ". Remaining balance: Rs." + String.format("%.2f", loan.getRemainingBalance())));
            refreshLoans.run();   // refresh list + dropdown after payment
            showInfo(parent, "Instalment paid successfully!\nLoan ID : " + loanId +
                "\nAmount paid  : Rs." + String.format("%.2f", instalment) +
                "\nRemaining    : Rs." + String.format("%.2f", loan.getRemainingBalance()) +
                (loan.getStatus().equals("Closed") ? "\n\nLoan fully repaid! \uD83C\uDF89" : ""));
        });

        JPanel right = darkPanel();
        right.setLayout(new BorderLayout(0, 10));
        right.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 0));
        right.add(loanScroll, BorderLayout.CENTER);
        right.add(payCard,    BorderLayout.SOUTH);

        JPanel center = darkPanel();
        center.setLayout(new GridLayout(1, 2, 12, 0));
        center.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));
        center.add(applyCard);
        center.add(right);

        p.add(center, BorderLayout.CENTER);
        return p;
    }

    // BONUS: Interest simulation engine - rate adapts to loan duration
    // 8.5% up to 1 year, 10% up to 2 years, 12.5% up to 4 years, 15% above
    static double calculateLoanInterestRate(int months) {
        if (months <= 12)  return 8.5;
        if (months <= 24)  return 10.0;
        if (months <= 48)  return 12.5;
        return 15.0;
    }

    // Transaction history panel
    static JPanel buildTxPanel() {
        JPanel p = darkPanel();
        p.setLayout(new BorderLayout());
        p.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        p.add(makeLabel("Transaction History", FONT_TITLE, TEXT), BorderLayout.NORTH);

        JTextArea area = new JTextArea();
        area.setFont(FONT_MONO);
        area.setBackground(PANEL);
        area.setForeground(TEXT);
        area.setEditable(false);
        area.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        StringBuilder sb = new StringBuilder();
        for (CreatAccount acc : currentUser.getaccounts()) {
            sb.append("━━━  ").append(acc.getClass().getSimpleName())
              .append("  [").append(acc.getAccNumber()).append("]  ━━━\n");
            sb.append("  Balance : Rs.").append(String.format("%.2f", acc.getbalance())).append("\n");

            // Print each transaction record
            List<TransactionHistory> txList = acc.getTransactions();
            if (txList == null || txList.isEmpty()) {
                sb.append("  No transactions yet.\n");
            } else {
                sb.append("  ─────────────────────────────────────────────────\n");
                sb.append(String.format("  %-6s  %-20s  %-12s  %s\n",
                    "ID", "Type", "Amount(Rs.)", "Date & Time"));
                sb.append("  ─────────────────────────────────────────────────\n");
                for (TransactionHistory t : txList) {
                    sb.append(String.format("  %-6d  %-20s  %-12.2f  %s\n",
                        t.getTransId(),
                        t.getType(),
                        t.getamount(),
                        t.gettime().toString().replace("T", "  ")));
                }
            }
            sb.append("\n");
        }
        if (sb.length() == 0) sb.append("No accounts found.");
        area.setText(sb.toString());

        JScrollPane scroll = new JScrollPane(area);
        scroll.setOpaque(false);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(51, 65, 85)));
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    // Monthly statement panel
    static JPanel buildStatementPanel() {
        JPanel p = darkPanel();
        p.setLayout(new BorderLayout());
        p.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        p.add(makeLabel("Monthly Statement", FONT_TITLE, TEXT), BorderLayout.NORTH);

        JPanel inner = darkPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));

        int currentMonth = LocalDate.now().getMonthValue();
        int currentYear  = LocalDate.now().getYear();

        for (CreatAccount acc : currentUser.getaccounts()) {
            JPanel card = roundedCard();
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.add(makeLabel(acc.getClass().getSimpleName() + "  [" + acc.getAccNumber() + "]", FONT_LABEL, ACCENT));
            card.add(Box.createVerticalStrut(6));
            card.add(makeLabel("Holder  : " + currentUser.getusername(), FONT_BODY, TEXT));
            card.add(makeLabel("Balance : Rs. " + String.format("%.2f", acc.getbalance()), FONT_BODY, ACCENT2));
            card.add(Box.createVerticalStrut(4));
            String note = "";
            if      (acc instanceof savingAccount)   note = "Interest Rate : 3% per month";
            else if (acc instanceof studentAccount)  note = "Interest Rate : 8% per month";
            else if (acc instanceof FixedDeposite)   note = "Interest Rate : Tiered (7% – 20%)";
            else if (acc instanceof checkingAccount) note = "Overdraft     : Up to Rs.10,000";
            if (!note.isEmpty()) card.add(makeLabel(note, FONT_SMALL, SUBTEXT));

            // Active loans summary
            List<Loan> myLoans = loanManager.getLoansForAccount(acc.getAccNumber());
            for (Loan ln : myLoans) {
                if (ln.getStatus().equals("Active") || ln.getStatus().equals("Approved")) {
                    card.add(makeLabel("Loan ID " + ln.getLoanId() + " — Remaining: Rs." +
                        String.format("%.2f", ln.getRemainingBalance()) +
                        "  Monthly: Rs." + String.format("%.2f", ln.getMonthlyInstalment()),
                        FONT_SMALL, WARNING));
                }
            }

            inner.add(card);
            inner.add(Box.createVerticalStrut(10));
        }

        JScrollPane scroll = new JScrollPane(inner);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    // Alerts / Notifications panel
    static JPanel buildAlertsPanel() {
        JPanel p = darkPanel();
        p.setLayout(new BorderLayout());
        p.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        p.add(makeLabel("Notifications & Alerts", FONT_TITLE, TEXT), BorderLayout.NORTH);

        JPanel inner = darkPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));

        if (notifications.isEmpty()) {
            inner.add(makeLabel("No alerts at this time.", FONT_BODY, SUBTEXT));
        } else {
            for (Notification n : notifications) {
                JPanel row = roundedCard();
                row.setLayout(new BoxLayout(row, BoxLayout.Y_AXIS));
                Color c = n.getType().equals("LowBalance") || n.getType().equals("Fraud") ? DANGER
                        : n.getType().equals("Loan") ? WARNING : ACCENT2;
                row.add(makeLabel("[" + n.getType() + "]", FONT_LABEL, c));
                row.add(makeLabel(n.getMessage(), FONT_SMALL, TEXT));
                row.add(makeLabel(n.getSentAt().toString(), FONT_SMALL, SUBTEXT));
                inner.add(row);
                inner.add(Box.createVerticalStrut(8));
            }
        }

        JScrollPane scroll = new JScrollPane(inner);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        p.add(scroll, BorderLayout.CENTER);

        JButton clearBtn = ghostButton("Clear All Alerts");
        clearBtn.addActionListener(e -> { notifications.clear(); });
        p.add(clearBtn, BorderLayout.SOUTH);
        return p;
    }

    // New account panel
    static JPanel buildNewAccountPanel(JFrame parent) {
        JPanel p = darkPanel();
        p.setLayout(new GridBagLayout());

        JPanel card = roundedCard();
        card.setLayout(new GridBagLayout());
        GridBagConstraints g = gbc();

        JTextField accField     = styledField();
        JPasswordField pinField = styledPass();
        JTextField balField     = styledField();
        String[] types = {"Savings Account", "Checking Account", "Student Account", "Fixed Deposit Account"};
        JComboBox<String> typeBox = styledCombo(types);

        g.gridy = 0; card.add(makeLabel("Open New Account", FONT_TITLE, ACCENT), g);
        g.gridy = 1; card.add(Box.createVerticalStrut(12), g);
        addFormRow(card, g, 2, "Account Number",        accField);
        addFormRow(card, g, 4, "PIN",                   pinField);
        addFormRow(card, g, 6, "Opening Balance (Rs.)", balField);
        addFormRow(card, g, 8, "Account Type",          typeBox);

        g.gridy = 10; g.insets = new Insets(16, 0, 0, 0);
        JButton btn = primaryButton("Open Account");
        card.add(btn, g);

        btn.addActionListener(e -> {
            String accNum = accField.getText().trim();
            String pin    = new String(pinField.getPassword()).trim();
            String balStr = balField.getText().trim();
            if (accNum.isEmpty() || pin.isEmpty() || balStr.isEmpty()) {
                showError(parent, "Please fill all fields."); return;
            }
            double bal;
            try { bal = Double.parseDouble(balStr); } catch (Exception ex) {
                showError(parent, "Invalid balance."); return;
            }
            for (User u : manager.users) {
                for (CreatAccount a : u.getaccounts()) {
                    if (a.getAccNumber().equals(accNum)) {
                        showError(parent, "Account number already exists."); return;
                    }
                }
            }
            CreatAccount account = buildAccount(typeBox.getSelectedIndex() + 1,
                currentUser.getusername(), accNum, pin, bal);
            if (account == null) { showError(parent, "Error creating account."); return; }
            currentUser.addAccount(account);
            manager.saveData();
            showInfo(parent, "New account opened!\nAccount Number: " + accNum);
            accField.setText(""); balField.setText(""); pinField.setText("");
        });

        p.add(card);
        return p;
    }

    //  STAFF DASHBOARD
    static void showStaffDashboard() {
        JFrame frame = makeFrame("Staff Portal — Rajarata Digital Bank", 820, 600);
        JPanel root  = darkPanel();
        root.setLayout(new BorderLayout(0, 0));

        // Sidebar
        JPanel sidebar = new JPanel();
        sidebar.setBackground(PANEL);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(190, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(24, 16, 24, 16));
        sidebar.add(makeLabel("  " + staffObj.getStaffId(), FONT_LABEL, ACCENT));
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(makeLabel("  " + staffObj.getStaffName(), FONT_SMALL, SUBTEXT));
        sidebar.add(Box.createVerticalStrut(20));
        JSeparator div = new JSeparator();
        div.setForeground(new Color(51, 65, 85));
        div.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sidebar.add(div);
        sidebar.add(Box.createVerticalStrut(16));

        String[] navItems = {"  Pending Loans", "  All Accounts", "  Freeze Account", "  Logout"};
        String[] keys     = {"pendingloans",    "allaccounts",    "freeze",           "logout"};

        JPanel content = darkPanel();
        content.setLayout(new CardLayout());
        CardLayout cl  = (CardLayout) content.getLayout();

        // Same panel-map pattern as customer dashboard for fresh rebuilds on nav click
        Map<String, JPanel> staffPanelMap = new HashMap<>();
        staffPanelMap.put("pendingloans", buildPendingLoansPanel(frame));
        staffPanelMap.put("allaccounts",  buildAllAccountsPanel());
        staffPanelMap.put("freeze",       buildFreezePanel(frame));
        for (Map.Entry<String, JPanel> entry : staffPanelMap.entrySet()) {
            content.add(entry.getValue(), entry.getKey());
        }

        for (int i = 0; i < navItems.length; i++) {
            final String key = keys[i];
            JButton btn = navButton(navItems[i]);
            btn.addActionListener(e -> {
                if (key.equals("logout")) { safeSwitchFrame(frame, BankingApp::showLoginFrame); }
                else {
                    JPanel oldPanel = staffPanelMap.get(key);
                    if (oldPanel != null) content.remove(oldPanel);
                    JPanel fresh;
                    switch (key) {
                        case "pendingloans": fresh = buildPendingLoansPanel(frame); break;
                        case "allaccounts":  fresh = buildAllAccountsPanel();       break;
                        default:             fresh = buildFreezePanel(frame);       break;
                    }
                    staffPanelMap.put(key, fresh);
                    content.add(fresh, key);
                    cl.show(content, key);
                    content.revalidate(); content.repaint();
                }
            });
            sidebar.add(btn);
            sidebar.add(Box.createVerticalStrut(2));
        }

        root.add(sidebar, BorderLayout.WEST);
        root.add(content, BorderLayout.CENTER);
        frame.add(root);
        frame.setVisible(true);
    }

    static JPanel buildPendingLoansPanel(JFrame parent) {
        JPanel p = darkPanel();
        p.setLayout(new BorderLayout());
        p.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        p.add(makeLabel("Pending Loan Approvals", FONT_TITLE, TEXT), BorderLayout.NORTH);

        JTextArea area = new JTextArea();
        area.setFont(FONT_MONO);
        area.setBackground(PANEL);
        area.setForeground(TEXT);
        area.setEditable(false);
        area.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        StringBuilder sb = new StringBuilder();
        List<Loan> pending = loanManager.getPendingLoans();
        if (pending.isEmpty()) {
            sb.append("No pending loan applications.");
        } else {
            for (Loan l : pending) sb.append(l.toString()).append("\n\n");
        }
        area.setText(sb.toString());

        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(51, 65, 85)));

        // Approve / Reject row
        JPanel actionRow = darkPanel();
        actionRow.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JTextField loanIdField = styledField();
        loanIdField.setPreferredSize(new Dimension(80, 28));
        JButton approveBtn = primaryButton("Approve Loan ID:");
        approveBtn.setPreferredSize(new Dimension(180, 32));
        JButton rejectBtn  = ghostButton("Reject");
        rejectBtn.setPreferredSize(new Dimension(80, 32));
        actionRow.add(approveBtn);
        actionRow.add(loanIdField);
        actionRow.add(rejectBtn);

        approveBtn.addActionListener(e -> {
            int id;
            try { id = Integer.parseInt(loanIdField.getText().trim()); }
            catch (Exception ex) { showError(parent, "Enter valid Loan ID."); return; }
            Loan loan = loanManager.findLoanById(id);
            if (loan == null || !loan.getStatus().equals("Pending")) {
                showError(parent, "Loan not found or not pending."); return;
            }
            // Staff.approveLoan also credits the loan amount to the customer account
            staffObj.approveLoan(loan, manager);
            loanManager.saveData();
            manager.saveData();
            // Notify customer - notifications is static so customer sees it on next login or panel refresh
            notifications.add(new Notification(loan.getAccountNumber(), "Loan",
                "\u2705 Loan Approved! Loan ID: " + loan.getLoanId() +
                "  |  Rs." + String.format("%.2f", loan.getLoanAmount()) +
                " has been credited to your account " + loan.getAccountNumber() +
                ".  Monthly instalment: Rs." + String.format("%.2f", loan.getMonthlyInstalment()) +
                "  |  Next due: " + loan.getNextDueDate()));
            // Update display
            StringBuilder sb2 = new StringBuilder();
            List<Loan> pending2 = loanManager.getPendingLoans();
            if (pending2.isEmpty()) sb2.append("No pending loan applications.");
            else for (Loan l : pending2) sb2.append(l.toString()).append("\n\n");
            area.setText(sb2.toString());
            showInfo(parent, "Loan ID " + id + " approved!\nRs." +
                String.format("%.2f", loan.getLoanAmount()) + " credited to account " +
                loan.getAccountNumber());
            loanIdField.setText("");
        });

        rejectBtn.addActionListener(e -> {
            int id;
            try { id = Integer.parseInt(loanIdField.getText().trim()); }
            catch (Exception ex) { showError(parent, "Enter valid Loan ID."); return; }
            Loan loan = loanManager.findLoanById(id);
            if (loan == null || !loan.getStatus().equals("Pending")) {
                showError(parent, "Loan not found or not pending."); return;
            }
            // Use Staff object to reject loan
            staffObj.rejectLoan(loan);
            loanManager.saveData();
            // Notify customer
            notifications.add(new Notification(loan.getAccountNumber(), "Loan",
                "\u274C Loan Rejected. Loan ID: " + loan.getLoanId() +
                " for Rs." + String.format("%.2f", loan.getLoanAmount()) +
                " was rejected by staff. Please contact the bank for details."));
            StringBuilder sb2 = new StringBuilder();
            List<Loan> pending2 = loanManager.getPendingLoans();
            if (pending2.isEmpty()) sb2.append("No pending loan applications.");
            else for (Loan l : pending2) sb2.append(l.toString()).append("\n\n");
            area.setText(sb2.toString());
            showInfo(parent, "Loan ID " + id + " rejected.");
            loanIdField.setText("");
        });

        p.add(scroll, BorderLayout.CENTER);
        p.add(actionRow, BorderLayout.SOUTH);
        return p;
    }

    static JPanel buildAllAccountsPanel() {
        JPanel p = darkPanel();
        p.setLayout(new BorderLayout());
        p.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        p.add(makeLabel("All Customer Accounts", FONT_TITLE, TEXT), BorderLayout.NORTH);

        JTextArea area = new JTextArea();
        area.setFont(FONT_MONO);
        area.setBackground(PANEL);
        area.setForeground(TEXT);
        area.setEditable(false);
        area.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        StringBuilder sb = new StringBuilder();
        for (User u : manager.users) {
            sb.append("Customer: ").append(u.getusername()).append("\n");
            for (CreatAccount a : u.getaccounts()) {
                sb.append("  [").append(a.getClass().getSimpleName()).append("]")
                  .append("  Acc: ").append(a.getAccNumber())
                  .append("  Balance: Rs.").append(String.format("%.2f", a.getbalance()))
                  .append("\n");
            }
            sb.append("\n");
        }
        if (sb.length() == 0) sb.append("No customers registered.");
        area.setText(sb.toString());

        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(51, 65, 85)));
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    static JPanel buildFreezePanel(JFrame parent) {
        JPanel p = darkPanel();
        p.setLayout(new GridBagLayout());

        JPanel card = roundedCard();
        card.setLayout(new GridBagLayout());
        GridBagConstraints g = gbc();

        JTextField accField  = styledField();
        JTextField nameField = styledField();

        g.gridy = 0; card.add(makeLabel("Freeze / Unfreeze Account", FONT_TITLE, ACCENT), g);
        g.gridy = 1; card.add(Box.createVerticalStrut(12), g);
        addFormRow(card, g, 2, "Account Number", accField);
        addFormRow(card, g, 4, "Account Holder Name", nameField);

        g.gridy = 6; g.insets = new Insets(16, 0, 0, 0);
        JButton freezeBtn   = primaryButton("Freeze Account");
        card.add(freezeBtn, g);
        g.gridy = 7; g.insets = new Insets(8, 0, 0, 0);
        JButton unfreezeBtn = ghostButton("Unfreeze Account");
        card.add(unfreezeBtn, g);

        freezeBtn.addActionListener(e -> {
            String acc  = accField.getText().trim();
            String name = nameField.getText().trim();
            // Freeze result is logged to AuditLog inside Staff.freezeAccount
            boolean found = staffObj.freezeAccount(acc, name, manager);
            if (found) {
                manager.saveData();
                showInfo(parent, "Account " + acc + " has been frozen.");
            } else {
                showError(parent, "Account not found.");
            }
        });

        unfreezeBtn.addActionListener(e -> {
            String acc  = accField.getText().trim();
            String name = nameField.getText().trim();
            // Use Staff object to unfreeze account
            boolean found = staffObj.unfreezeAccount(acc, name, manager);
            if (found) {
                manager.saveData();
                showInfo(parent, "Account " + acc + " has been unfrozen.");
            } else {
                showError(parent, "Account not found.");
            }
        });

        p.add(card);
        return p;
    }

    //  ADMIN DASHBOARD
    static void showAdminDashboard() {
        JFrame frame = makeFrame("Admin Portal — Rajarata Digital Bank", 820, 600);
        JPanel root  = darkPanel();
        root.setLayout(new BorderLayout(0, 0));

        JPanel sidebar = new JPanel();
        sidebar.setBackground(PANEL);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(190, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(24, 16, 24, 16));
        sidebar.add(makeLabel("  " + adminObj.getAdminId(), FONT_LABEL, DANGER));
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(makeLabel("  " + adminObj.getAdminName(), FONT_SMALL, SUBTEXT));
        sidebar.add(Box.createVerticalStrut(20));
        JSeparator div = new JSeparator();
        div.setForeground(new Color(51, 65, 85));
        div.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sidebar.add(div);
        sidebar.add(Box.createVerticalStrut(16));

        String[] navItems = {"  Customer Report", "  Loan Report", "  Audit Log", "  Fraud Alerts", "  Logout"};
        String[] keys     = {"customers",         "loans",         "audit",       "fraud",           "logout"};

        JPanel content = darkPanel();
        content.setLayout(new CardLayout());
        CardLayout cl  = (CardLayout) content.getLayout();

        Map<String, JPanel> adminPanelMap = new HashMap<>();
        adminPanelMap.put("customers", buildCustomerReportPanel());
        adminPanelMap.put("loans",     buildLoanReportPanel());
        adminPanelMap.put("audit",     buildAuditLogPanel());
        adminPanelMap.put("fraud",     buildFraudReportPanel());
        for (Map.Entry<String, JPanel> entry : adminPanelMap.entrySet()) {
            content.add(entry.getValue(), entry.getKey());
        }

        for (int i = 0; i < navItems.length; i++) {
            final String key = keys[i];
            JButton btn = navButton(navItems[i]);
            btn.addActionListener(e -> {
                if (key.equals("logout")) { safeSwitchFrame(frame, BankingApp::showLoginFrame); }
                else {
                    JPanel oldPanel = adminPanelMap.get(key);
                    if (oldPanel != null) content.remove(oldPanel);
                    JPanel fresh;
                    switch (key) {
                        case "customers": fresh = buildCustomerReportPanel(); break;
                        case "loans":     fresh = buildLoanReportPanel();     break;
                        case "audit":     fresh = buildAuditLogPanel();       break;
                        default:          fresh = buildFraudReportPanel();    break;
                    }
                    adminPanelMap.put(key, fresh);
                    content.add(fresh, key);
                    cl.show(content, key);
                    content.revalidate(); content.repaint();
                }
            });
            sidebar.add(btn);
            sidebar.add(Box.createVerticalStrut(2));
        }

        root.add(sidebar, BorderLayout.WEST);
        root.add(content, BorderLayout.CENTER);
        frame.add(root);
        frame.setVisible(true);
    }

    static JPanel buildCustomerReportPanel() {
        JPanel p = darkPanel();
        p.setLayout(new BorderLayout());
        p.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        p.add(makeLabel("Customer Activity Report", FONT_TITLE, TEXT), BorderLayout.NORTH);

        JTextArea area = new JTextArea();
        area.setFont(FONT_MONO);
        area.setBackground(PANEL);
        area.setForeground(TEXT);
        area.setEditable(false);
        area.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // Admin.generateCustomerReport totals all accounts and funds across all customers
        area.setText(adminObj.generateCustomerReport(manager));

        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(51, 65, 85)));
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    static JPanel buildLoanReportPanel() {
        JPanel p = darkPanel();
        p.setLayout(new BorderLayout());
        p.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        p.add(makeLabel("Loan Performance Report", FONT_TITLE, TEXT), BorderLayout.NORTH);

        JTextArea area = new JTextArea();
        area.setFont(FONT_MONO);
        area.setBackground(PANEL);
        area.setForeground(TEXT);
        area.setEditable(false);
        area.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // Use Admin object to generate loan report
        area.setText(adminObj.generateLoanReport(loanManager));

        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(51, 65, 85)));
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    static JPanel buildAuditLogPanel() {
        JPanel p = darkPanel();
        p.setLayout(new BorderLayout());
        p.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        p.add(makeLabel("Audit Log — Compliance Report", FONT_TITLE, TEXT), BorderLayout.NORTH);

        JTextArea area = new JTextArea();
        area.setFont(FONT_MONO);
        area.setBackground(PANEL);
        area.setForeground(TEXT);
        area.setEditable(false);
        area.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // Use Admin object to generate audit report
        area.setText(adminObj.generateAuditReport());

        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(51, 65, 85)));
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    static JPanel buildFraudReportPanel() {
        JPanel p = darkPanel();
        p.setLayout(new BorderLayout());
        p.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        p.add(makeLabel("Fraud Detection Alerts", FONT_TITLE, TEXT), BorderLayout.NORTH);

        JTextArea area = new JTextArea();
        area.setFont(FONT_MONO);
        area.setBackground(PANEL);
        area.setForeground(DANGER);
        area.setEditable(false);
        area.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // Use Admin object to generate fraud report
        area.setText(adminObj.generateFraudReport());

        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(51, 65, 85)));
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    //  ACCOUNT BUILDER
    // Creates account objects without Scanner - used by GUI registration and new account panels
    static CreatAccount buildAccount(int type, String username, String accNum, String pin, double balance) {
        CreatAccount acc = null;
        switch (type) {
            case 1:
                savingAccount sa = new savingAccount();
                sa.startDate = LocalDate.now();
                acc = sa; break;
            case 2:
                checkingAccount ca = new checkingAccount();
                ca.setStatusDirectly("Regular");
                acc = ca; break;
            case 3:
                studentAccount st = new studentAccount();
                st.startDate = LocalDate.now();
                acc = st; break;
            case 4:
                FixedDeposite fd = new FixedDeposite();
                fd.setMonthsReflect(12L);
                fd.setStartMonths();
                acc = fd; break;
            default: return null;
        }
        acc.setUsername(username);
        acc.setAccNumDirectly(accNum);
        acc.setPinDirectly(pin);
        acc.balance = balance;
        return acc;
    }

    //  UI HELPERS
    static void installGlobalErrorHandlers() {
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> reportUnexpectedError(throwable, null));
        Toolkit.getDefaultToolkit().getSystemEventQueue().push(new EventQueue() {
            @Override
            protected void dispatchEvent(AWTEvent event) {
                try {
                    super.dispatchEvent(event);
                } catch (Throwable throwable) {
                    reportUnexpectedError(throwable, null);
                }
            }
        });
    }
    static void safeSwitchFrame(JFrame currentFrame, Runnable nextScreen) {
        try {
            nextScreen.run();
            currentFrame.dispose();
        } catch (Throwable throwable) {
            reportUnexpectedError(throwable, currentFrame);
        }
    }
    static void reportUnexpectedError(Throwable throwable, Component parent) {
        throwable.printStackTrace();
        if (errorDialogVisible) return;
        errorDialogVisible = true;
        Runnable showDialog = () -> {
            try {
                String msg = throwable.getMessage();
                if (msg == null || msg.trim().isEmpty()) msg = throwable.getClass().getSimpleName();
                JOptionPane.showMessageDialog(parent,
                        "Unexpected error: " + msg + "\nThe application will stay open.",
                        "Application Error",
                        JOptionPane.ERROR_MESSAGE);
            } finally {
                errorDialogVisible = false;
            }
        };
        if (SwingUtilities.isEventDispatchThread()) showDialog.run();
        else SwingUtilities.invokeLater(showDialog);
    }
    static JFrame makeFrame(String title, int w, int h) {
        JFrame f = new JFrame(title);
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setSize(w, h);
        f.setLocationRelativeTo(null);
        f.setResizable(false);
        return f;
    }
    static JPanel darkPanel() {
        JPanel p = new JPanel(); p.setBackground(BG); return p;
    }
    // Draws a card with rounded corners by overriding paintComponent
    static JPanel roundedCard() {
        JPanel card = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(PANEL);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        return card;
    }
    static JLabel makeLabel(String text, Font font, Color color) {
        JLabel l = new JLabel(text); l.setFont(font); l.setForeground(color); return l;
    }
    static JTextField styledField() {
        JTextField f = new JTextField(22);
        f.setBackground(new Color(15, 23, 42));
        f.setForeground(TEXT); f.setCaretColor(ACCENT); f.setFont(FONT_BODY);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(51, 65, 85), 1, true),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        return f;
    }
    static JPasswordField styledPass() {
        JPasswordField f = new JPasswordField(22);
        f.setBackground(new Color(15, 23, 42));
        f.setForeground(TEXT); f.setCaretColor(ACCENT); f.setFont(FONT_BODY);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(51, 65, 85), 1, true),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        return f;
    }
    static <T> JComboBox<T> styledCombo(T[] items) {
        JComboBox<T> c = new JComboBox<>(items);
        c.setBackground(PANEL); c.setForeground(TEXT); c.setFont(FONT_BODY);
        c.setPreferredSize(new Dimension(260, 32));
        return c;
    }
    static JButton primaryButton(String text) {
        JButton b = new JButton(text) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? ACCENT.darker()
                           : getModel().isRollover() ? ACCENT.brighter() : ACCENT);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setForeground(BG); b.setFont(FONT_LABEL);
        b.setPreferredSize(new Dimension(260, 38));
        b.setContentAreaFilled(false); b.setBorderPainted(false); b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }
    static JButton ghostButton(String text) {
        JButton b = new JButton(text);
        b.setForeground(SUBTEXT); b.setFont(FONT_SMALL);
        b.setBackground(BG); b.setBorderPainted(false);
        b.setContentAreaFilled(false); b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(260, 28));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setForeground(TEXT); }
            public void mouseExited (MouseEvent e) { b.setForeground(SUBTEXT); }
        });
        return b;
    }
    static JButton navButton(String text) {
        JButton b = new JButton(text);
        b.setForeground(TEXT); b.setFont(FONT_BODY);
        b.setBackground(PANEL);
        b.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setContentAreaFilled(false); b.setBorderPainted(false); b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setForeground(ACCENT); }
            public void mouseExited (MouseEvent e) { b.setForeground(TEXT); }
        });
        return b;
    }
    static GridBagConstraints gbc() {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.gridy = 0;
        g.anchor = GridBagConstraints.WEST;
        g.fill   = GridBagConstraints.HORIZONTAL;
        g.weightx = 1.0;
        g.insets  = new Insets(0, 0, 0, 0);
        return g;
    }
    static void addFormRow(JPanel p, GridBagConstraints g, int row, String label, JComponent field) {
        g.gridy = row;     g.insets = new Insets(0, 0, 2,  0); p.add(makeLabel(label, FONT_LABEL, TEXT), g);
        g.gridy = row + 1; g.insets = new Insets(0, 0, 10, 0); p.add(field, g);
    }
    static void showError(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Error",   JOptionPane.ERROR_MESSAGE);
    }
    static void showInfo(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
    }
}
