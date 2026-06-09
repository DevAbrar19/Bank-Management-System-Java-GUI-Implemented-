package project;

import java.util.*;
import java.util.List;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import java.io.*;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.temporal.ChronoUnit;

public class BankManagementSystem {

    static File USER_FILE = new File("users.txt");
    static File EMP_FILE = new File("employees.txt");
    static File TRANS_FILE = new File("transaction_history.txt");
    static File FD_FILE = new File("fds.txt");
    static File LOAN_FILE = new File("loans.txt");

    static List<UserAccount> users = new ArrayList<>();
    static List<Employee> employees = new ArrayList<>();
    static Admin systemAdmin = new Admin("admin", "admin");
    
    // Store a reference to the main window so we can hide and show it
    static MainMenuGUI guiWindow;

    public static void main(String[] args) {
        loadData();
        mainMenu();
    }

    static void mainMenu() {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                if (guiWindow == null) {
                    guiWindow = new MainMenuGUI();
                } else {
                    guiWindow.setVisible(true);
                }
            }
        });
    }

    // --- GUI LOGIN METHODS ---

    static void adminLoginGUI() {
        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));
        panel.add(new JLabel("Admin Username:"));
        panel.add(usernameField);
        panel.add(new JLabel("Password:"));
        panel.add(passwordField);

        int result = JOptionPane.showConfirmDialog(null, panel, "Admin Login", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            String user = usernameField.getText().trim();
            String pass = new String(passwordField.getPassword());
            
            if (user.equals(systemAdmin.getName()) && pass.equals(systemAdmin.getPassword())) {
                JOptionPane.showMessageDialog(null, "Admin login successful.", "Success", JOptionPane.INFORMATION_MESSAGE);
                if (guiWindow != null) {
                    guiWindow.setVisible(false);
                }
                staffDashboardGUI(systemAdmin, true);
            } else {
                JOptionPane.showMessageDialog(null, "Access Denied. Please check your username and password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    static void employeeLoginGUI() {
        JTextField idField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));
        panel.add(new JLabel("Employee ID:"));
        panel.add(idField);
        panel.add(new JLabel("Password:"));
        panel.add(passwordField);

        int result = JOptionPane.showConfirmDialog(null, panel, "Employee Login", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            String id = idField.getText().trim();
            String pass = new String(passwordField.getPassword());
            Employee foundEmployee = null;
            
            for (int i = 0; i < employees.size(); i++) {
                Employee e = employees.get(i);
                if (e.getEmpId().equalsIgnoreCase(id) && e.getPassword().equals(pass)) {
                    foundEmployee = e;
                    break;
                }
            }

            if (foundEmployee != null) {
                JOptionPane.showMessageDialog(null, "Employee login successful.", "Success", JOptionPane.INFORMATION_MESSAGE);
                if (guiWindow != null) {
                    guiWindow.setVisible(false);
                }
                staffDashboardGUI(foundEmployee, false);
            } else {
                JOptionPane.showMessageDialog(null, "Wrong credentials. Please try again.", "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    static void userLoginGUI() {
        JTextField idField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));
        panel.add(new JLabel("User ID:"));
        panel.add(idField);
        panel.add(new JLabel("Password:"));
        panel.add(passwordField);

        int result = JOptionPane.showConfirmDialog(null, panel, "User Login", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            String idText = idField.getText().trim();
            String pass = new String(passwordField.getPassword());
            int id;
            
            try {
                id = Integer.parseInt(idText);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null, "User ID must be a number.", "Login Failed", JOptionPane.ERROR_MESSAGE);
                return;
            }

            UserAccount foundUser = null;
            for (int i = 0; i < users.size(); i++) {
                UserAccount u = users.get(i);
                if (u.getId() == id && u.getPassword().equals(pass)) {
                    foundUser = u;
                    break;
                }
            }

            if (foundUser != null) {
                if (foundUser.getStatus().equals("APPROVED")) {
                    JOptionPane.showMessageDialog(null, "User login successful.", "Success", JOptionPane.INFORMATION_MESSAGE);
                    if (guiWindow != null) {
                        guiWindow.setVisible(false);
                    }
                    userDashboardGUI(foundUser);
                } else {
                    JOptionPane.showMessageDialog(null, "Login Failed: Your account status is " + foundUser.getStatus(), "Login Failed", JOptionPane.WARNING_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(null, "Wrong credentials. Please try again.", "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // --- DASHBOARD GUIS ---

    static void staffDashboardGUI(final Employee staff, final boolean isAdmin) {
        final JFrame frame = new JFrame((isAdmin ? "Admin" : "Employee") + " Dashboard - " + staff.getName());
        frame.setSize(400, 550);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        
        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        ActionListener dashboardListener = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                switch (e.getActionCommand()) {
                    case "1": {
                        staffViewUsersGUI();
                        break;
                    }
                    case "2": {
                        staffCreateUserGUI();
                        break;
                    }
                    case "3": {
                        deleteUserAccountGUI();
                        break;
                    }
                    case "4": {
                        staffTransactGUI();
                        break;
                    }
                    case "5": {
                        viewHistoryGUI();
                        break;
                    }
                    case "6": {
                        changeStaffPasswordGUI(staff);
                        break;
                    }
                    case "7": {
                        searchUserGUI();
                        break;
                    }
                    case "8": {
                        verifyUserAccountGUI();
                        break;
                    }
                    case "9": {
                        staffCreateFDGUI();
                        break;
                    }
                    case "10": {
                        staffCreateLoanGUI();
                        break;
                    }
                    case "11": {
                        approveUserAccountDeletionGUI();
                        break;
                    }
                    case "12": {
                        manageEmployeesGUI();
                        break;
                    }
                    case "0": {
                        frame.dispose();
                        saveData();
                        if (guiWindow != null) {
                            guiWindow.setVisible(true);
                        }
                        break;
                    }
                }
            }
        };

        JButton btn1 = new JButton("View Users");
        btn1.setActionCommand("1");
        btn1.setFocusPainted(false);
        btn1.addActionListener(dashboardListener);
        
        JButton btn2 = new JButton("Create User");
        btn2.setActionCommand("2");
        btn2.setFocusPainted(false);
        btn2.addActionListener(dashboardListener);

        JButton btn3 = new JButton("Delete User Account");
        btn3.setActionCommand("3");
        btn3.setFocusPainted(false);
        btn3.addActionListener(dashboardListener);

        JButton btn4 = new JButton("Transaction for User");
        btn4.setActionCommand("4");
        btn4.setFocusPainted(false);
        btn4.addActionListener(dashboardListener);

        JButton btn5 = new JButton("Transactions History");
        btn5.setActionCommand("5");
        btn5.setFocusPainted(false);
        btn5.addActionListener(dashboardListener);

        JButton btn6 = new JButton("Change My Password");
        btn6.setActionCommand("6");
        btn6.setFocusPainted(false);
        btn6.addActionListener(dashboardListener);

        JButton btn7 = new JButton("Search User");
        btn7.setActionCommand("7");
        btn7.setFocusPainted(false);
        btn7.addActionListener(dashboardListener);

        JButton btn8 = new JButton("Verify Pending Accounts");
        btn8.setActionCommand("8");
        btn8.setFocusPainted(false);
        btn8.addActionListener(dashboardListener);

        JButton btn9 = new JButton("Create FD for User");
        btn9.setActionCommand("9");
        btn9.setFocusPainted(false);
        btn9.addActionListener(dashboardListener);

        JButton btn10 = new JButton("Create Loan for User");
        btn10.setActionCommand("10");
        btn10.setFocusPainted(false);
        btn10.addActionListener(dashboardListener);

        JButton btn11 = new JButton("Approve User Account Deletion");
        btn11.setActionCommand("11");
        btn11.setFocusPainted(false);
        btn11.addActionListener(dashboardListener);

        panel.add(btn1);
        panel.add(btn2);
        panel.add(btn3);
        panel.add(btn4);
        panel.add(btn5);
        panel.add(btn6);
        panel.add(btn7);
        panel.add(btn8);
        panel.add(btn9);
        panel.add(btn10);
        panel.add(btn11);

        if (isAdmin) {
            JButton btn12 = new JButton("Manage Employees");
            btn12.setActionCommand("12");
            btn12.setFocusPainted(false);
            btn12.addActionListener(dashboardListener);
            panel.add(btn12);
        }

        JButton btn0 = new JButton("Logout");
        btn0.setActionCommand("0");
        btn0.setFocusPainted(false);
        btn0.setBackground(new Color(220, 100, 100));
        btn0.setForeground(Color.WHITE);
        btn0.addActionListener(dashboardListener);
        
        panel.add(btn0);

        frame.add(new JScrollPane(panel));
        frame.setVisible(true);
    }

    static void userDashboardGUI(final UserAccount u) {
        final JFrame frame = new JFrame("User Dashboard - " + u.getName());
        frame.setSize(350, 450);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        ActionListener dashboardListener = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                switch(e.getActionCommand()) {
                    case "1": {
                        userDepositGUI(u);
                        break;
                    }
                    case "2": {
                        userWithdrawGUI(u);
                        break;
                    }
                    case "3": {
                        userBalanceGUI(u);
                        break;
                    }
                    case "4": {
                        viewUserHistoryGUI(u);
                        break;
                    }
                    case "5": {
                        fundsTransferGUI(u);
                        break;
                    }
                    case "6": {
                        changeUserPasswordGUI(u);
                        break;
                    }
                    case "7": {
                        checkFDStatusGUI(u);
                        break;
                    }
                    case "8": {
                        checkLoanStatusGUI(u);
                        break;
                    }
                    case "9": {
                        requestAccountDeletionGUI(u, frame);
                        break;
                    }
                    case "0": {
                        frame.dispose();
                        saveData();
                        if (guiWindow != null) {
                            guiWindow.setVisible(true);
                        }
                        break;
                    }
                }
            }
        };

        JButton btn1 = new JButton("Deposit");
        btn1.setActionCommand("1");
        btn1.setFocusPainted(false);
        btn1.addActionListener(dashboardListener);

        JButton btn2 = new JButton("Withdraw");
        btn2.setActionCommand("2");
        btn2.setFocusPainted(false);
        btn2.addActionListener(dashboardListener);

        JButton btn3 = new JButton("Balance");
        btn3.setActionCommand("3");
        btn3.setFocusPainted(false);
        btn3.addActionListener(dashboardListener);

        JButton btn4 = new JButton("View My Transaction History");
        btn4.setActionCommand("4");
        btn4.setFocusPainted(false);
        btn4.addActionListener(dashboardListener);

        JButton btn5 = new JButton("Funds Transfer");
        btn5.setActionCommand("5");
        btn5.setFocusPainted(false);
        btn5.addActionListener(dashboardListener);

        JButton btn6 = new JButton("Change Password");
        btn6.setActionCommand("6");
        btn6.setFocusPainted(false);
        btn6.addActionListener(dashboardListener);

        JButton btn7 = new JButton("Check FD Status");
        btn7.setActionCommand("7");
        btn7.setFocusPainted(false);
        btn7.addActionListener(dashboardListener);

        JButton btn8 = new JButton("Check Loan Status");
        btn8.setActionCommand("8");
        btn8.setFocusPainted(false);
        btn8.addActionListener(dashboardListener);

        JButton btn9 = new JButton("Request Account Deletion");
        btn9.setActionCommand("9");
        btn9.setFocusPainted(false);
        btn9.addActionListener(dashboardListener);

        JButton btn0 = new JButton("Logout");
        btn0.setActionCommand("0");
        btn0.setFocusPainted(false);
        btn0.setBackground(new Color(220, 100, 100));
        btn0.setForeground(Color.WHITE);
        btn0.addActionListener(dashboardListener);

        panel.add(btn1); panel.add(btn2); panel.add(btn3); panel.add(btn4);
        panel.add(btn5); panel.add(btn6); panel.add(btn7); panel.add(btn8);
        panel.add(btn9); panel.add(btn0);

        frame.add(new JScrollPane(panel));
        frame.setVisible(true);
    }

    // --- STAFF ACTIONS (GUI Based) ---

    static void staffViewUsersGUI() {
        int approved = 0, pending = 0, declined = 0, deleted = 0, pendingDeletion = 0;
        for (int i = 0; i < users.size(); i++) {
            String status = users.get(i).getStatus();
            if (status.equals("APPROVED")) {
                approved++;
            } else if (status.equals("PENDING")) {
                pending++;
            } else if (status.equals("DECLINED")) {
                declined++;
            } else if (status.equals("DELETED")) {
                deleted++;
            } else if (status.equals("PENDING_DELETION")) {
                pendingDeletion++;
            }
        }

        StringBuilder sb = new StringBuilder("--- USER STATISTICS ---\n");
        sb.append("Approved Accounts: ").append(approved).append("\n");
        sb.append("Pending Accounts: ").append(pending).append("\n");
        sb.append("Pending Deletion: ").append(pendingDeletion).append("\n");
        sb.append("Declined Accounts: ").append(declined).append("\n");
        sb.append("Deleted Accounts : ").append(deleted).append("\n");
        sb.append("-----------------------\n\n");

        for (int i = 0; i < users.size(); i++) {
            sb.append(users.get(i).showInfo()).append("\n");
        }

        JTextArea ta = new JTextArea(20, 70);
        ta.setText(sb.toString());
        ta.setEditable(false);
        ta.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JOptionPane.showMessageDialog(null, new JScrollPane(ta), "All Users", JOptionPane.INFORMATION_MESSAGE);
    }

    static void staffCreateUserGUI() {
        JTextField nameField = new JTextField();
        JPasswordField passField = new JPasswordField();
        JTextField dobField = new JTextField();
        JTextField nidField = new JTextField();
        
        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));
        panel.add(new JLabel("New User Name:")); panel.add(nameField);
        panel.add(new JLabel("Password:")); panel.add(passField);
        panel.add(new JLabel("DOB (DD-MM-YYYY):")); panel.add(dobField);
        panel.add(new JLabel("NID (3 digits):")); panel.add(nidField);

        int result = JOptionPane.showConfirmDialog(null, panel, "Create New User", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            String pass = new String(passField.getPassword());
            String dob = dobField.getText().trim();
            String nid = nidField.getText().trim();

            if (nid.length() != 3 || !nid.matches("\\d{3}")) {
                JOptionPane.showMessageDialog(null, "Invalid NID. Must be exactly 3 digits.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!isNidAvailable(nid)) {
                JOptionPane.showMessageDialog(null, "Error: This NID is already linked to an active or pending account.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            UserAccount newUser = new UserAccount(name, pass, dob, 0.0, nid);
            newUser.setStatus("APPROVED");
            newUser.assignId(); 
            users.add(newUser);
            saveData();
            JOptionPane.showMessageDialog(null, "User Created and Approved! Their User ID is: " + newUser.getId(), "Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    static void deleteUserAccountGUI() {
        String idStr = JOptionPane.showInputDialog(null, "Enter User ID to delete:", "Delete User", JOptionPane.QUESTION_MESSAGE);
        if (idStr == null || idStr.trim().isEmpty()) {
            return;
        }

        try {
            int idToDelete = Integer.parseInt(idStr);
            if (idToDelete == 0) {
                JOptionPane.showMessageDialog(null, "Invalid ID.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            UserAccount userToRemove = null;
            for (int i = 0; i < users.size(); i++) {
                if (users.get(i).getId() == idToDelete) {
                    userToRemove = users.get(i);
                    break;
                }
            }

            if (userToRemove != null) {
                if (!userToRemove.getStatus().equals("APPROVED")) {
                    JOptionPane.showMessageDialog(null, "Error: Only APPROVED accounts can be directly deleted.", "Error", JOptionPane.ERROR_MESSAGE);
                } else if (!userToRemove.getFds().isEmpty() || !userToRemove.getLoans().isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Error: Cannot delete account. User has active FD or Loan accounts.", "Error", JOptionPane.ERROR_MESSAGE);
                } else if (userToRemove.getBalance() != 0.0) {
                    JOptionPane.showMessageDialog(null, "Error: Cannot delete account. User balance must be exactly $0.00.", "Error", JOptionPane.ERROR_MESSAGE);
                } else {
                    int conf = JOptionPane.showConfirmDialog(null, "Are you sure you want to mark this account as DELETED?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
                    if (conf == JOptionPane.YES_OPTION) {
                        userToRemove.setStatus("DELETED");
                        saveData();
                        JOptionPane.showMessageDialog(null, "User Account successfully marked as DELETED.", "Success", JOptionPane.INFORMATION_MESSAGE);
                    }
                }
            } else {
                JOptionPane.showMessageDialog(null, "User Not Found.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Invalid Input. User ID must be a number.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    static void staffTransactGUI() {
        String idStr = JOptionPane.showInputDialog(null, "Enter User ID to Transact:", "Staff Transaction", JOptionPane.QUESTION_MESSAGE);
        if (idStr == null || idStr.trim().isEmpty()) {
            return;
        }

        try {
            int id = Integer.parseInt(idStr);
            if (id == 0) {
                throw new NumberFormatException();
            }

            UserAccount targetUser = null;
            for (int i = 0; i < users.size(); i++) {
                if (users.get(i).getId() == id) {
                    targetUser = users.get(i);
                    break;
                }
            }

            if (targetUser != null) {
                if (!targetUser.getStatus().equals("APPROVED")) {
                    JOptionPane.showMessageDialog(null, "Error: User account is not APPROVED.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                Object[] options = {"Deposit", "Withdraw", "Cancel"};
                int type = JOptionPane.showOptionDialog(null, "Select Transaction Type for " + targetUser.getName(), 
                        "Transaction Type", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);

                if (type == 0 || type == 1) {
                    String amtStr = JOptionPane.showInputDialog("Enter Amount:");
                    if (amtStr == null || amtStr.trim().isEmpty()) {
                        return;
                    }
                    
                    double amt = Double.parseDouble(amtStr);
                    
                    if(amt < 0) {
                        JOptionPane.showMessageDialog(null, "Amount must be positive.");
                        return;
                    }
                    
                    if (type == 0) { // Deposit
                        targetUser.deposit(amt);
                        logTransaction(targetUser.getName(), targetUser.getId(), amt, 0, "Staff");
                        saveData();
                        JOptionPane.showMessageDialog(null, "Deposited Successfully.");
                    } else if (type == 1) { // Withdraw
                        if (targetUser.withdraw(amt)) {
                            logTransaction(targetUser.getName(), targetUser.getId(), 0, amt, "Staff");
                            saveData();
                            JOptionPane.showMessageDialog(null, "Withdrawal Successful.");
                        } else {
                            JOptionPane.showMessageDialog(null, "Insufficient funds.", "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                }
            } else {
                JOptionPane.showMessageDialog(null, "User not found.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Invalid User ID or Amount.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    static void viewHistoryGUI() {
        StringBuilder sb = new StringBuilder("--- GLOBAL TRANSACTION HISTORY ---\n\n");
        try (Scanner fs = new Scanner(TRANS_FILE)) {
            while (fs.hasNextLine()) {
                sb.append(fs.nextLine()).append("\n");
            }
        } catch (FileNotFoundException e) {
            sb.append("No history found.");
        }
        
        JTextArea ta = new JTextArea(20, 70);
        ta.setText(sb.toString());
        ta.setEditable(false);
        ta.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JOptionPane.showMessageDialog(null, new JScrollPane(ta), "Transaction History", JOptionPane.INFORMATION_MESSAGE);
    }

    static void changeStaffPasswordGUI(Employee staff) {
        JPasswordField passField = new JPasswordField();
        int res = JOptionPane.showConfirmDialog(null, passField, "Enter new password:", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            String newPass = new String(passField.getPassword());
            if (newPass.equals(staff.getPassword())) {
                JOptionPane.showMessageDialog(null, "New password cannot be same as old password.", "Error", JOptionPane.ERROR_MESSAGE);
            } else if (!newPass.trim().isEmpty()) {
                staff.setPassword(newPass);
                saveData();
                JOptionPane.showMessageDialog(null, "Password updated successfully.");
            }
        }
    }

    static void searchUserGUI() {
        String idStr = JOptionPane.showInputDialog("Enter User ID to search:");
        if (idStr == null || idStr.trim().isEmpty()) {
            return;
        }

        try {
            int id = Integer.parseInt(idStr);
            if (id == 0) {
                throw new NumberFormatException();
            }

            UserAccount foundUser = null;
            for (int i = 0; i < users.size(); i++) {
                if (users.get(i).getId() == id) {
                    foundUser = users.get(i);
                    break;
                }
            }

            if (foundUser != null) {
                StringBuilder sb = new StringBuilder("========== USER DETAILS ==========\n");
                sb.append(foundUser.showInfo()).append("\n\n");
                sb.append("========== TRANSACTION HISTORY ==========\n");

                try (Scanner fs = new Scanner(TRANS_FILE)) {
                    boolean hasHistory = false;
                    while (fs.hasNextLine()) {
                        String line = fs.nextLine();
                        if (line.startsWith("ID: ")) {
                            String idPart = line.substring(4, line.indexOf("|")).trim();
                            try {
                                if (Integer.parseInt(idPart) == foundUser.getId()) {
                                    sb.append(line).append("\n");
                                    hasHistory = true;
                                }
                            } catch (NumberFormatException e) {
                                // Ignore
                            }
                        }
                    }
                    if (!hasHistory) {
                        sb.append("No transaction history found.\n");
                    }
                } catch (FileNotFoundException e) {
                    sb.append("No transaction history.\n");
                }

                JTextArea ta = new JTextArea(20, 70);
                ta.setText(sb.toString());
                ta.setEditable(false);
                ta.setFont(new Font("Monospaced", Font.PLAIN, 12));
                JOptionPane.showMessageDialog(null, new JScrollPane(ta), "User Details", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(null, "User not found.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Invalid ID format.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    static void verifyUserAccountGUI() {
        StringBuilder sb = new StringBuilder();
        boolean hasPending = false;

        for (int i = 0; i < users.size(); i++) {
            UserAccount u = users.get(i);
            if (u.getStatus().equals("PENDING")) {
                sb.append(u.showInfo()).append("\n");
                hasPending = true;
            }
        }

        if (!hasPending) {
            JOptionPane.showMessageDialog(null, "No pending accounts to verify.");
            return;
        }

        String targetNid = JOptionPane.showInputDialog(null, "--- PENDING ACCOUNT REQUESTS ---\n\n" + sb.toString() + "\n\nEnter User NID to verify:");
        if (targetNid == null || targetNid.trim().isEmpty()) {
            return;
        }

        UserAccount targetUser = null;
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getNid().equals(targetNid) && users.get(i).getStatus().equals("PENDING")) {
                targetUser = users.get(i);
                break;
            }
        }

        if (targetUser != null) {
            Object[] options = {"Approve", "Decline", "Cancel"};
            int dec = JOptionPane.showOptionDialog(null, "Review account for NID: " + targetNid, "Verify Account", 
                    JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);

            switch(dec) {
                case 0: { // Approve
                    targetUser.setStatus("APPROVED");
                    targetUser.assignId(); 
                    saveData();
                    JOptionPane.showMessageDialog(null, "Account Approved successfully! Assigned User ID: " + targetUser.getId());
                    break;
                }
                case 1: { // Decline
                    targetUser.setStatus("DECLINED");
                    saveData();
                    JOptionPane.showMessageDialog(null, "Account Declined.");
                    break;
                }
            }
        } else {
            JOptionPane.showMessageDialog(null, "Pending user with this NID not found.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    static void staffCreateFDGUI() {
        String uidStr = JOptionPane.showInputDialog("Enter User ID to create FD for:");
        if (uidStr == null || uidStr.trim().isEmpty()) {
            return;
        }

        try {
            int uid = Integer.parseInt(uidStr);
            if (uid == 0) {
                throw new NumberFormatException();
            }

            UserAccount targetUser = null;
            for (int i = 0; i < users.size(); i++) {
                if (users.get(i).getId() == uid) { 
                    targetUser = users.get(i); 
                    break; 
                }
            }

            if (targetUser == null) { 
                JOptionPane.showMessageDialog(null, "User not found."); 
                return; 
            }
            if (!targetUser.getStatus().equals("APPROVED")) { 
                JOptionPane.showMessageDialog(null, "User account is not APPROVED."); 
                return; 
            }

            String pStr = JOptionPane.showInputDialog("Enter p (multiplier for p * 100,000):");
            if (pStr == null || pStr.trim().isEmpty()) {
                return;
            }
            int p = Integer.parseInt(pStr);

            String nStr = JOptionPane.showInputDialog("Enter n (years):");
            if (nStr == null || nStr.trim().isEmpty()) {
                return;
            }
            int n = Integer.parseInt(nStr);

            if (p <= 0 || n <= 0) { 
                JOptionPane.showMessageDialog(null, "p and n must be whole numbers greater than 0."); 
                return; 
            }

            double amountRequired = p * 100000.0;
            if (targetUser.getBalance() < amountRequired) {
                JOptionPane.showMessageDialog(null, "User does not have enough balance. Required: $" + amountRequired);
                return;
            }

            targetUser.withdraw(amountRequired);
            logTransaction(targetUser.getName(), targetUser.getId(), 0, amountRequired, "FD Created");

            int fdId = (int) (System.currentTimeMillis() % 100000);
            targetUser.getFds().add(new FDAccount(fdId, p, n, LocalDateTime.now()));
            saveData();
            
            JOptionPane.showMessageDialog(null, "FD successfully created and $" + amountRequired + " has been deducted from user balance.");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Invalid numerical input.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    static void staffCreateLoanGUI() {
        String uidStr = JOptionPane.showInputDialog("Enter User ID to disburse loan for:");
        if (uidStr == null || uidStr.trim().isEmpty()) {
            return;
        }

        try {
            int uid = Integer.parseInt(uidStr);
            if (uid == 0) {
                throw new NumberFormatException();
            }

            UserAccount targetUser = null;
            for (int i = 0; i < users.size(); i++) {
                if (users.get(i).getId() == uid) { 
                    targetUser = users.get(i); 
                    break; 
                }
            }

            if (targetUser == null) { 
                JOptionPane.showMessageDialog(null, "User not found."); 
                return; 
            }
            if (!targetUser.getStatus().equals("APPROVED")) { 
                JOptionPane.showMessageDialog(null, "User account is not APPROVED."); 
                return; 
            }

            String pStr = JOptionPane.showInputDialog("Enter p (multiplier for p * 100,000):");
            if (pStr == null || pStr.trim().isEmpty()) {
                return;
            }
            int p = Integer.parseInt(pStr);

            String nStr = JOptionPane.showInputDialog("Enter n (years):");
            if (nStr == null || nStr.trim().isEmpty()) {
                return;
            }
            int n = Integer.parseInt(nStr);

            if (p <= 0 || n <= 0) { 
                JOptionPane.showMessageDialog(null, "p and n must be whole numbers greater than 0."); 
                return; 
            }

            double amountGiven = p * 100000.0;
            targetUser.deposit(amountGiven);
            logTransaction(targetUser.getName(), targetUser.getId(), amountGiven, 0, "Loan Disbursed");

            int loanId = (int) (System.currentTimeMillis() % 100000);
            targetUser.getLoans().add(new LoanAccount(loanId, p, n, LocalDateTime.now()));
            saveData();

            JOptionPane.showMessageDialog(null, "Loan successfully created. $" + amountGiven + " has been deposited to user balance.");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Invalid numerical input.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    static void approveUserAccountDeletionGUI() {
        StringBuilder sb = new StringBuilder();
        boolean hasPending = false;

        for (int i = 0; i < users.size(); i++) {
            UserAccount u = users.get(i);
            if (u.getStatus().equals("PENDING_DELETION")) {
                sb.append(u.showInfo()).append("\n");
                hasPending = true;
            }
        }

        if (!hasPending) {
            JOptionPane.showMessageDialog(null, "No pending account deletion requests.");
            return;
        }

        String targetIdStr = JOptionPane.showInputDialog(null, "--- PENDING DELETION REQUESTS ---\n\n" + sb.toString() + "\n\nEnter User ID to verify:");
        if (targetIdStr == null || targetIdStr.trim().isEmpty()) {
            return;
        }

        try {
            int targetId = Integer.parseInt(targetIdStr);
            UserAccount targetUser = null;
            for (int i = 0; i < users.size(); i++) {
                if (users.get(i).getId() == targetId && users.get(i).getStatus().equals("PENDING_DELETION")) {
                    targetUser = users.get(i);
                    break;
                }
            }

            if (targetUser != null) {
                Object[] options = {"Approve Deletion", "Decline Deletion", "Cancel"};
                int dec = JOptionPane.showOptionDialog(null, "Review deletion for ID: " + targetId, "Verify Deletion", 
                        JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);

                switch(dec) {
                    case 0: {
                        targetUser.setStatus("DELETED");
                        saveData();
                        JOptionPane.showMessageDialog(null, "Account Deletion Approved. Account is now DELETED.");
                        break;
                    }
                    case 1: {
                        targetUser.setStatus("APPROVED");
                        saveData();
                        JOptionPane.showMessageDialog(null, "Account Deletion Declined. Account restored to APPROVED status.");
                        break;
                    }
                }
            } else {
                JOptionPane.showMessageDialog(null, "Pending deletion request not found.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Invalid ID format.");
        }
    }

    static void manageEmployeesGUI() {
        Object[] options = {"1. Employee List", "2. Hire Employee", "3. Fire Employee", "4. Change Employee ID", "Cancel"};
        int choice = JOptionPane.showOptionDialog(null, "Manage Employees Panel", "Admin", JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, options[0]);

        switch(choice) {
            case 0: { // Employee List
                StringBuilder sb = new StringBuilder("--- EMPLOYEES ---\n");
                for (int i = 0; i < employees.size(); i++) {
                    sb.append(employees.get(i).showInfo()).append("\n");
                }
                JTextArea ta = new JTextArea(15, 50);
                ta.setText(sb.toString());
                ta.setEditable(false);
                ta.setFont(new Font("Monospaced", Font.PLAIN, 12));
                JOptionPane.showMessageDialog(null, new JScrollPane(ta), "Employee List", JOptionPane.INFORMATION_MESSAGE);
                break;
            }    
            case 1: { // Hire
                JTextField idField = new JTextField();
                JTextField nameField = new JTextField();
                JPasswordField passField = new JPasswordField();
                JTextField salField = new JTextField();
                
                JPanel p = new JPanel(new GridLayout(0, 1, 5, 5));
                p.add(new JLabel("New Employee ID:")); p.add(idField);
                p.add(new JLabel("Name:")); p.add(nameField);
                p.add(new JLabel("Password:")); p.add(passField);
                p.add(new JLabel("Salary:")); p.add(salField);

                if (JOptionPane.showConfirmDialog(null, p, "Hire Employee", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                    String id = idField.getText().trim();
                    boolean duplicateId = false;
                    for (int i = 0; i < employees.size(); i++) {
                        if (employees.get(i).getEmpId().equalsIgnoreCase(id)) { 
                            duplicateId = true; 
                            break; 
                        }
                    }

                    if (duplicateId) {
                        JOptionPane.showMessageDialog(null, "Error: ID already in use!"); 
                        return;
                    }

                    try {
                        double sal = Double.parseDouble(salField.getText().trim());
                        employees.add(new Employee(nameField.getText().trim(), new String(passField.getPassword()), id, sal));
                        saveData();
                        JOptionPane.showMessageDialog(null, "Employee Hired Successfully!");
                    } catch (NumberFormatException e) {
                        JOptionPane.showMessageDialog(null, "Invalid salary input.");
                    }
                }
                break;
            }    
            case 2: { // Fire
                String fireId = JOptionPane.showInputDialog("Enter Employee ID to fire:");
                if (fireId != null && !fireId.trim().isEmpty()) {
                    Employee employeeToFire = null;
                    for (int i = 0; i < employees.size(); i++) {
                        if (employees.get(i).getEmpId().equalsIgnoreCase(fireId)) {
                            employeeToFire = employees.get(i);
                            break;
                        }
                    }
                    if (employeeToFire != null) {
                        employees.remove(employeeToFire);
                        saveData();
                        JOptionPane.showMessageDialog(null, "Employee Fired.");
                    } else {
                        JOptionPane.showMessageDialog(null, "Employee Not Found.");
                    }
                }
                break;
            }    
            case 3: { // Change ID
                String oldId = JOptionPane.showInputDialog("Enter old Employee ID:");
                if (oldId != null && !oldId.trim().isEmpty()) {
                    Employee empToModify = null;
                    for (int i = 0; i < employees.size(); i++) {
                        if (employees.get(i).getEmpId().equalsIgnoreCase(oldId)) {
                            empToModify = employees.get(i);
                            break;
                        }
                    }
                    if (empToModify != null) {
                        String newId = JOptionPane.showInputDialog("Enter new Employee ID:");
                        if (newId != null && !newId.trim().isEmpty()) {
                            boolean duplicateId = false;
                            for (int i = 0; i < employees.size(); i++) {
                                if (employees.get(i).getEmpId().equalsIgnoreCase(newId)) { 
                                    duplicateId = true; 
                                    break; 
                                }
                            }
                            if (duplicateId) {
                                JOptionPane.showMessageDialog(null, "Error: Employee ID already in use by someone else!");
                            } else {
                                empToModify.setEmpId(newId);
                                saveData();
                                JOptionPane.showMessageDialog(null, "Employee ID updated successfully from " + oldId + " to " + newId + ".");
                            }
                        }
                    } else {
                        JOptionPane.showMessageDialog(null, "Employee Not Found.");
                    }
                }
                break;
            }
        }
    }

    // --- USER ACTIONS (GUI Based) ---

    static void userDepositGUI(UserAccount u) {
        String amtStr = JOptionPane.showInputDialog("Enter Deposit Amount:");
        if (amtStr != null && !amtStr.trim().isEmpty()) {
            try {
                double amt = Double.parseDouble(amtStr);
                if (amt > 0) {
                    u.deposit(amt);
                    logTransaction(u.getName(), u.getId(), amt, 0, "Self");
                    saveData();
                    JOptionPane.showMessageDialog(null, "Deposited Successfully.");
                } else {
                    JOptionPane.showMessageDialog(null, "Amount must be positive.");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "Invalid amount.");
            }
        }
    }

    static void userWithdrawGUI(UserAccount u) {
        String amtStr = JOptionPane.showInputDialog("Enter Withdrawal Amount:");
        if (amtStr != null && !amtStr.trim().isEmpty()) {
            try {
                double amt = Double.parseDouble(amtStr);
                if (amt > 0) {
                    if (u.withdraw(amt)) {
                        logTransaction(u.getName(), u.getId(), 0, amt, "Self");
                        saveData();
                        JOptionPane.showMessageDialog(null, "Withdrawal Successful.");
                    } else {
                        JOptionPane.showMessageDialog(null, "Insufficient funds.");
                    }
                } else {
                    JOptionPane.showMessageDialog(null, "Amount must be positive.");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "Invalid amount.");
            }
        }
    }

    static void userBalanceGUI(UserAccount u) {
        JOptionPane.showMessageDialog(null, u.showInfo(), "My Account Info", JOptionPane.INFORMATION_MESSAGE);
    }

    static void viewUserHistoryGUI(UserAccount u) {
        StringBuilder sb = new StringBuilder("--- MY TRANSACTION HISTORY ---\n\n");
        boolean found = false;
        try (Scanner fs = new Scanner(TRANS_FILE)) {
            while (fs.hasNextLine()) {
                String line = fs.nextLine();
                if (line.startsWith("ID: ")) {
                    String idPart = line.substring(4, line.indexOf("|")).trim();
                    try {
                        if (Integer.parseInt(idPart) == u.getId()) {
                            sb.append(line).append("\n");
                            found = true;
                        }
                    } catch (NumberFormatException e) {
                        // Ignore
                    }
                }
            }
        } catch (FileNotFoundException e) {
            // Ignore
        }
        
        if (!found) {
            sb.append("No transaction history found.");
        }
        
        JTextArea ta = new JTextArea(15, 60);
        ta.setText(sb.toString());
        ta.setEditable(false);
        ta.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JOptionPane.showMessageDialog(null, new JScrollPane(ta), "My History", JOptionPane.INFORMATION_MESSAGE);
    }

    static void fundsTransferGUI(UserAccount sender) {
        String idStr = JOptionPane.showInputDialog("Enter Recipient User ID:");
        if (idStr == null || idStr.trim().isEmpty()) {
            return;
        }

        try {
            int recipientId = Integer.parseInt(idStr);
            if (recipientId == sender.getId()) {
                JOptionPane.showMessageDialog(null, "Error: You cannot transfer money to yourself.");
                return;
            }

            UserAccount recipient = null;
            for (int i = 0; i < users.size(); i++) {
                if (users.get(i).getId() == recipientId) { 
                    recipient = users.get(i); 
                    break; 
                }
            }

            if (recipient == null) {
                JOptionPane.showMessageDialog(null, "Recipient not found!");
            } else if (!recipient.getStatus().equals("APPROVED")) {
                JOptionPane.showMessageDialog(null, "Transfer failed: Recipient account is not currently active.");
            } else {
                String amtStr = JOptionPane.showInputDialog("Enter Amount to Transfer to " + recipient.getName() + ":");
                if (amtStr != null && !amtStr.trim().isEmpty()) {
                    double amount = Double.parseDouble(amtStr);
                    if (amount <= 0) {
                        JOptionPane.showMessageDialog(null, "Invalid amount. Must be greater than 0.");
                    } else if (sender.withdraw(amount)) {
                        recipient.deposit(amount);
                        logTransaction(sender.getName(), sender.getId(), 0, amount, "Transferred to ID: " + recipientId);
                        logTransaction(recipient.getName(), recipient.getId(), amount, 0, "Received from ID: " + sender.getId());
                        saveData();
                        JOptionPane.showMessageDialog(null, "Transfer successful! Transferred $" + amount + " to " + recipient.getName());
                    } else {
                        JOptionPane.showMessageDialog(null, "Transfer failed: Insufficient funds.");
                    }
                }
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Invalid ID or Amount.");
        }
    }

    static void changeUserPasswordGUI(UserAccount u) {
        JPasswordField passField = new JPasswordField();
        int res = JOptionPane.showConfirmDialog(null, passField, "Enter new password:", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            String newPass = new String(passField.getPassword());
            if (newPass.equals(u.getPassword())) {
                JOptionPane.showMessageDialog(null, "New password cannot be same as old password.", "Error", JOptionPane.ERROR_MESSAGE);
            } else if (!newPass.trim().isEmpty()) {
                u.setPassword(newPass);
                saveData();
                JOptionPane.showMessageDialog(null, "Password updated successfully.");
            }
        }
    }

    static void checkFDStatusGUI(UserAccount u) {
        if (u.getFds().isEmpty()) {
            JOptionPane.showMessageDialog(null, "You do not have any active FD accounts.");
            return;
        }
        
        StringBuilder sb = new StringBuilder("--- Your FD Accounts ---\n");
        for (int i = 0; i < u.getFds().size(); i++) {
            FDAccount fd = u.getFds().get(i);
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime maturity = fd.getStartDate().plusYears(fd.getN());

            double principal = fd.getP() * 100000.0;
            double interestRate = 0.08; // 8% flat annual interest
            double interest = principal * interestRate * fd.getN();
            double totalExpected = principal + interest;
            boolean isMature = !now.isBefore(maturity);

            sb.append("\n[").append(i + 1).append("] FD ID: ").append(fd.getFdId()).append("\n");
            sb.append("Principal Amount: $").append(principal).append(" | Clause (Years): ").append(fd.getN()).append("\n");

            if (!isMature) {
                Period p = Period.between(now.toLocalDate(), maturity.toLocalDate());
                sb.append(String.format("Time remaining: %d years %d months %d days\n", p.getYears(), p.getMonths(), p.getDays()));
            } else {
                Period p = Period.between(maturity.toLocalDate(), now.toLocalDate());
                sb.append(String.format("Time elapsed since maturity: %d years %d months %d days\n", p.getYears(), p.getMonths(), p.getDays()));
            }
            sb.append("Amount to get at end: $").append(totalExpected).append("\n");
        }

        String choiceStr = JOptionPane.showInputDialog(null, sb.toString() + "\nSelect an FD Index (e.g. 1) to Break, or Cancel to exit:", "FD Status", JOptionPane.PLAIN_MESSAGE);
        if (choiceStr == null || choiceStr.trim().isEmpty()) {
            return;
        }

        try {
            int choice = Integer.parseInt(choiceStr);
            if (choice > 0 && choice <= u.getFds().size()) {
                FDAccount fd = u.getFds().get(choice - 1);
                LocalDateTime now = LocalDateTime.now();
                LocalDateTime maturity = fd.getStartDate().plusYears(fd.getN());
                boolean isMature = !now.isBefore(maturity);
                
                double principal = fd.getP() * 100000.0;
                double interestRate = 0.08; // 8% flat annual interest
                double interest = principal * interestRate * fd.getN();
                double totalExpected = principal + interest;

                String confMsg = isMature ? "Your FD has Matured.\nConfirm to Break FD and receive $" + totalExpected + "?" 
                                          : "Your FD has NOT Matured.\nConfirm to Break FD early? You will only receive principal ($" + principal + ").";
                
                int conf = JOptionPane.showConfirmDialog(null, confMsg, "Confirm Break", JOptionPane.YES_NO_OPTION);
                if (conf == JOptionPane.YES_OPTION) {
                    if (isMature) {
                        u.deposit(totalExpected);
                        u.getFds().remove(fd);
                        logTransaction(u.getName(), u.getId(), totalExpected, 0, "Matured FD Broken");
                        saveData();
                        JOptionPane.showMessageDialog(null, "FD Broken successfully. Original amount and interest added to your account.");
                    } else {
                        u.deposit(principal);
                        u.getFds().remove(fd);
                        logTransaction(u.getName(), u.getId(), principal, 0, "FD Broken Early");
                        saveData();
                        JOptionPane.showMessageDialog(null, "FD Broken successfully. Only principal added to your account, no interest given.");
                    }
                }
            } else {
                JOptionPane.showMessageDialog(null, "Invalid selection.");
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Invalid input.");
        }
    }

    static void checkLoanStatusGUI(UserAccount u) {
        if (u.getLoans().isEmpty()) {
            JOptionPane.showMessageDialog(null, "You do not have any active Loan accounts.");
            return;
        }

        StringBuilder sb = new StringBuilder("--- Your Loan Accounts ---\n");
        for (int i = 0; i < u.getLoans().size(); i++) {
            LoanAccount loan = u.getLoans().get(i);
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime deadline = loan.getStartDate().plusYears(loan.getN());

            double principal = loan.getP() * 100000.0;
            boolean isLate = now.isAfter(deadline);
            double totalToPay;
            double baseInterestRate = 0.12; // 12% standard annual loan rate

            if (!isLate) {
                double interest = principal * baseInterestRate * loan.getN();
                totalToPay = principal + interest;
            } else {
                // Calculate exact fractional years using true days passed for accurate late penalty
                long overdueDays = ChronoUnit.DAYS.between(deadline.toLocalDate(), now.toLocalDate());
                double extraYearsFraction = overdueDays / 365.0;
                double penaltyRate = 0.15; // 15% annual penalty rate for late years
                
                double baseInterest = principal * baseInterestRate * loan.getN();
                double lateInterest = principal * penaltyRate * extraYearsFraction;
                totalToPay = principal + baseInterest + lateInterest;
            }

            sb.append("\n[").append(i + 1).append("] Loan ID: ").append(loan.getLoanId()).append("\n");
            sb.append("Principal Taken: $").append(principal).append(" | Clause (Years): ").append(loan.getN()).append("\n");

            if (!isLate) {
                Period p = Period.between(now.toLocalDate(), deadline.toLocalDate());
                sb.append(String.format("Time remaining: %d years %d months %d days\n", p.getYears(), p.getMonths(), p.getDays()));
            } else {
                Period p = Period.between(deadline.toLocalDate(), now.toLocalDate());
                sb.append(String.format("Time elapsed since deadline: %d years %d months %d days\n", p.getYears(), p.getMonths(), p.getDays()));
            }
            sb.append(String.format("Amount to pay back at end: $%.2f\n", totalToPay));
        }

        String choiceStr = JOptionPane.showInputDialog(null, sb.toString() + "\nSelect a Loan Index (e.g. 1) to Return, or Cancel to exit:", "Loan Status", JOptionPane.PLAIN_MESSAGE);
        if (choiceStr == null || choiceStr.trim().isEmpty()) {
            return;
        }

        try {
            int choice = Integer.parseInt(choiceStr);
            if (choice > 0 && choice <= u.getLoans().size()) {
                LoanAccount loan = u.getLoans().get(choice - 1);
                
                LocalDateTime now = LocalDateTime.now();
                LocalDateTime deadline = loan.getStartDate().plusYears(loan.getN());
                
                double principal = loan.getP() * 100000.0;
                boolean isLate = now.isAfter(deadline);
                double totalToPay;
                double baseInterestRate = 0.12; 

                if (!isLate) {
                    double interest = principal * baseInterestRate * loan.getN();
                    totalToPay = principal + interest;
                } else {
                    // Re-calculate exactly on payout
                    long overdueDays = ChronoUnit.DAYS.between(deadline.toLocalDate(), now.toLocalDate());
                    double extraYearsFraction = overdueDays / 365.0;
                    double penaltyRate = 0.15; 
                    
                    double baseInterest = principal * baseInterestRate * loan.getN();
                    double lateInterest = principal * penaltyRate * extraYearsFraction;
                    totalToPay = principal + baseInterest + lateInterest;
                }

                int conf = JOptionPane.showConfirmDialog(null, String.format("Return $%.2f now?", totalToPay), "Confirm Return", JOptionPane.YES_NO_OPTION);
                if (conf == JOptionPane.YES_OPTION) {
                    if (u.getBalance() >= totalToPay) {
                        u.withdraw(totalToPay);
                        u.getLoans().remove(loan);
                        logTransaction(u.getName(), u.getId(), 0, totalToPay, "Loan Paid Back");
                        saveData();
                        JOptionPane.showMessageDialog(null, "Loan fully returned successfully. Funds deducted from your balance.");
                    } else {
                        JOptionPane.showMessageDialog(null, "Return failed. You do not have sufficient funds in your account.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            } else {
                JOptionPane.showMessageDialog(null, "Invalid selection.");
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Invalid input.");
        }
    }

    static void requestAccountDeletionGUI(final UserAccount u, final JFrame dashFrame) {
        if (!u.getFds().isEmpty() || !u.getLoans().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Cannot delete account. You have active FD or Loan accounts.", "Error", JOptionPane.ERROR_MESSAGE);
        } else if (u.getBalance() != 0.0) {
            JOptionPane.showMessageDialog(null, "Cannot delete account. Your balance must be exactly $0.00.", "Error", JOptionPane.ERROR_MESSAGE);
        } else {
            int conf = JOptionPane.showConfirmDialog(null, "Are you sure you want to delete your account? This action is irreversible.", "Confirm Deletion", JOptionPane.YES_NO_OPTION);
            if (conf == JOptionPane.YES_OPTION) {
                u.setStatus("PENDING_DELETION");
                saveData();
                JOptionPane.showMessageDialog(null, "Account deletion request submitted to staff. You are now logged out.");
                dashFrame.dispose();
                if (guiWindow != null) {
                    guiWindow.setVisible(true);
                }
            }
        }
    }

    // --- MAIN MENU AUX ACTIONS (GUI Based) ---

    static boolean isNidAvailable(String nid) {
        for (int i = 0; i < users.size(); i++) {
            UserAccount u = users.get(i);
            if (u.getNid().equals(nid) && !u.getStatus().equals("DECLINED") && !u.getStatus().equals("DELETED")) {
                return false;
            }
        }
        return true; 
    }

    static void userSelfRegister() {
        JTextField nameField = new JTextField();
        JPasswordField passField = new JPasswordField();
        JTextField dobField = new JTextField();
        JTextField nidField = new JTextField();
        
        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));
        panel.add(new JLabel("Name:")); panel.add(nameField);
        panel.add(new JLabel("Password:")); panel.add(passField);
        panel.add(new JLabel("DOB (DD-MM-YYYY):")); panel.add(dobField);
        panel.add(new JLabel("NID (3 digits):")); panel.add(nidField);

        int result = JOptionPane.showConfirmDialog(null, panel, "Self Registration", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            String pass = new String(passField.getPassword());
            String dob = dobField.getText().trim();
            String nid = nidField.getText().trim();

            if (nid.length() != 3 || !nid.matches("\\d{3}")) {
                JOptionPane.showMessageDialog(null, "Invalid input. NID must be exactly 3 digits.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!isNidAvailable(nid)) {
                JOptionPane.showMessageDialog(null, "Error: This NID is already linked to an active or pending account.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            for (int i = 0; i < users.size(); i++) {
                UserAccount u = users.get(i);
                if (u.getNid().equals(nid) && (u.getStatus().equals("DECLINED") || u.getStatus().equals("DELETED"))) {
                    users.remove(i);
                    break;
                }
            }

            UserAccount newUser = new UserAccount(name, pass, dob, 0.0, nid);
            users.add(newUser);
            saveData();
            JOptionPane.showMessageDialog(null, "Registration request submitted! Your account is pending verification.\nUse the 'Check Account Status' menu with your NID to check for updates.", "Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    static void checkAccountStatus() {
        String searchNid = JOptionPane.showInputDialog("Enter your 3-digit NID:");
        if (searchNid == null || searchNid.trim().isEmpty()) {
            return;
        }

        boolean found = false;
        for (int i = 0; i < users.size(); i++) {
            UserAccount u = users.get(i); 
            if (u.getNid().equals(searchNid)) {
                found = true;
                String msg = "Status: " + u.getStatus() + "\n\n";

                if (u.getStatus().equals("DECLINED")) {
                    msg += "Message: Your application was rejected. You may re-register with corrected info.";
                } else if (u.getStatus().equals("APPROVED")) {
                    msg += "Message: Congratulations! Your account is active.\nYour User ID is: " + u.getId();
                } else if (u.getStatus().equals("PENDING")) {
                    msg += "Message: Your application is still under review. Please check back later.";
                } else if (u.getStatus().equals("PENDING_DELETION")) {
                    msg += "Message: Your account deletion request is pending staff approval.";
                } else if (u.getStatus().equals("DELETED")) {
                    msg += "Message: Your account has been deleted.";
                }

                JOptionPane.showMessageDialog(null, msg, "Account Status", JOptionPane.INFORMATION_MESSAGE);
                break; 
            }
        }

        if (!found) {
            JOptionPane.showMessageDialog(null, "No application found with this NID.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // --- DATA MANAGEMENT METHODS ---

    static void logTransaction(String name, int userId, double dep, double with, String agent) {
        String time = new SimpleDateFormat("dd-mm-yyyy HH:mm").format(new Date());

        try (PrintWriter out = new PrintWriter(new FileWriter(TRANS_FILE, true))) {
            out.printf("ID: %-5d | %-15s | Dep: %-10.2f | With: %-10.2f | %-20s | %s\n", userId, name, dep, with, agent, time);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    static void saveData() {
        try (FileWriter out = new FileWriter(USER_FILE)) {
            for (int i = 0; i < users.size(); i++) {
                UserAccount u = users.get(i);
                out.write("ID - " + u.getId() + "\nName - " + u.getName() + "\nPassword - " + u.getPassword() + "\nDOB - " + u.getDob() + "\nBalance - " + u.getBalance()
                        + "\nNID - " + u.getNid() + "\nStatus - " + u.getStatus() + "\n\n");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        try (FileWriter out = new FileWriter(EMP_FILE)) {
            for (int i = 0; i < employees.size(); i++) {
                Employee e = employees.get(i);
                out.write("ID - " + e.getEmpId() + "\nName - " + e.getName() + "\nPassword - " + e.getPassword() + "\nSalary - " + e.getSalary() + "\n\n");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        try (PrintWriter pw = new PrintWriter(new FileWriter(FD_FILE))) {
            for (int i = 0; i < users.size(); i++) {
                UserAccount u = users.get(i);
                for (int j = 0; j < u.getFds().size(); j++) {
                    FDAccount fd = u.getFds().get(j);
                    pw.println(u.getId() + "," + fd.getFdId() + "," + fd.getP() + "," + fd.getN() + "," + fd.getStartDate().toString());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        try (PrintWriter pw = new PrintWriter(new FileWriter(LOAN_FILE))) {
            for (int i = 0; i < users.size(); i++) {
                UserAccount u = users.get(i);
                for (int j = 0; j < u.getLoans().size(); j++) {
                    LoanAccount loan = u.getLoans().get(j);
                    pw.println(u.getId() + "," + loan.getLoanId() + "," + loan.getP() + "," + loan.getN() + "," + loan.getStartDate().toString());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static void loadData() {
        try {
            if (USER_FILE.exists()) {
                try (Scanner fs = new Scanner(USER_FILE)) {
                    while (fs.hasNextLine()) {
                        int id = Integer.parseInt(fs.nextLine().substring(5));
                        String name = fs.nextLine().substring(7);
                        String pass = fs.nextLine().substring(11);
                        String dob = fs.nextLine().substring(6);
                        double bal = Double.parseDouble(fs.nextLine().substring(10));
                        String nid = fs.nextLine().substring(6); 
                        String status = fs.nextLine().substring(9); 

                        users.add(new UserAccount(id, name, pass, dob, bal, nid, status));

                        if (fs.hasNextLine()) {
                            fs.nextLine();
                        }
                    }
                }
            }
            if (EMP_FILE.exists()) {
                try (Scanner fs = new Scanner(EMP_FILE)) {
                    while (fs.hasNextLine()) {
                        String id = fs.nextLine().substring(5);
                        String name = fs.nextLine().substring(7);
                        String pass = fs.nextLine().substring(11);
                        double sal = Double.parseDouble(fs.nextLine().substring(9));

                        employees.add(new Employee(name, pass, id, sal));

                        if (fs.hasNextLine()) {
                            fs.nextLine();
                        }
                    }
                }
            }

            if (FD_FILE.exists()) {
                try (Scanner fs = new Scanner(FD_FILE)) {
                    while (fs.hasNextLine()) {
                        String line = fs.nextLine();
                        if (line.trim().isEmpty()) {
                            continue;
                        }
                        String[] parts = line.split(",");
                        int uid = Integer.parseInt(parts[0]);
                        int fdId = Integer.parseInt(parts[1]);
                        int p = Integer.parseInt(parts[2]);
                        int n = Integer.parseInt(parts[3]);
                        LocalDateTime dt = LocalDateTime.parse(parts[4]);

                        for (int i = 0; i < users.size(); i++) {
                            if (users.get(i).getId() == uid) {
                                users.get(i).getFds().add(new FDAccount(fdId, p, n, dt));
                                break;
                            }
                        }
                    }
                }
            }

            if (LOAN_FILE.exists()) {
                try (Scanner fs = new Scanner(LOAN_FILE)) {
                    while (fs.hasNextLine()) {
                        String line = fs.nextLine();
                        if (line.trim().isEmpty()) {
                            continue;
                        }
                        String[] parts = line.split(",");
                        int uid = Integer.parseInt(parts[0]);
                        int loanId = Integer.parseInt(parts[1]);
                        int p = Integer.parseInt(parts[2]);
                        int n = Integer.parseInt(parts[3]);
                        LocalDateTime dt = LocalDateTime.parse(parts[4]);

                        for (int i = 0; i < users.size(); i++) {
                            if (users.get(i).getId() == uid) {
                                users.get(i).getLoans().add(new LoanAccount(loanId, p, n, dt));
                                break;
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}