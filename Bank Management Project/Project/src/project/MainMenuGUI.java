package project;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class MainMenuGUI extends JFrame {
    private JButton adminLoginBtn, employeeLoginBtn, userLoginBtn, registerBtn, checkStatusBtn, exitBtn;

    public MainMenuGUI() {
        setTitle("Bank Management System");
        // Intercept the window closing event to save data
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                BankManagementSystem.saveData();
                System.exit(0);
            }
        });
        
        setSize(400, 350);
        setLocationRelativeTo(null);
        setResizable(false);
        
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setBackground(new Color(245, 245, 245));
        
        // Title
        JLabel titleLabel = new JLabel("Bank Management System");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(titleLabel);
        panel.add(Box.createVerticalStrut(20));
        
        // Buttons
        adminLoginBtn = createButton("Admin Login");
        employeeLoginBtn = createButton("Employee Login");
        userLoginBtn = createButton("User Login");
        registerBtn = createButton("Self Registration");
        checkStatusBtn = createButton("Check Account Status");
        exitBtn = createButton("Exit");
        
        panel.add(adminLoginBtn);
        panel.add(Box.createVerticalStrut(10));
        panel.add(employeeLoginBtn);
        panel.add(Box.createVerticalStrut(10));
        panel.add(userLoginBtn);
        panel.add(Box.createVerticalStrut(10));
        panel.add(registerBtn);
        panel.add(Box.createVerticalStrut(10));
        panel.add(checkStatusBtn);
        panel.add(Box.createVerticalStrut(10));
        panel.add(exitBtn);
        
        add(panel);
        setVisible(true);
    }
    
    private JButton createButton(String text) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(250, 40));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setFont(new Font("Arial", Font.PLAIN, 14));
        btn.setBackground(new Color(90, 130, 180));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.addActionListener(new ButtonClickListener());
        return btn;
    }
    
    private class ButtonClickListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (e.getSource() == adminLoginBtn) {
                BankManagementSystem.adminLoginGUI();
            } else if (e.getSource() == employeeLoginBtn) {
                BankManagementSystem.employeeLoginGUI();
            } else if (e.getSource() == userLoginBtn) {
                BankManagementSystem.userLoginGUI();
            } else if (e.getSource() == registerBtn) {
                BankManagementSystem.userSelfRegister();
            } else if (e.getSource() == checkStatusBtn) {
                BankManagementSystem.checkAccountStatus();
            } else if (e.getSource() == exitBtn) {
                BankManagementSystem.saveData();
                System.exit(0);
            }
        }
    }
}