package com.ems.app.ui;

import com.ems.app.dao.UserAccountDAO;
import com.ems.app.model.UserAccount;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.Arrays;


public class LoginDialog extends JDialog {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JButton btnCancel;

    private boolean succeeded = false;
    private UserAccount loggedInUser;

    private final UserAccountDAO userAccountDAO;

    public LoginDialog(Frame parent) {
        super(parent, "Login", true); // modal dialog
        this.userAccountDAO = new UserAccountDAO();
        initComponents();
        pack();
        setLocationRelativeTo(parent);
    }

    private void initComponents() {
        JPanel formPanel = new JPanel(new GridLayout(2, 2, 8, 4));
        formPanel.add(new JLabel("Username:"));
        txtUsername = new JTextField(20);
        formPanel.add(txtUsername);

        formPanel.add(new JLabel("Password:"));
        txtPassword = new JPasswordField(20);
        formPanel.add(txtPassword);

        btnLogin = new JButton("Login");
        btnCancel = new JButton("Cancel");

        btnLogin.addActionListener(e -> doLogin());
        btnCancel.addActionListener(e -> {
            succeeded = false;
            loggedInUser = null;
            dispose();
        });

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(btnLogin);
        buttonPanel.add(btnCancel);

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        content.add(formPanel, BorderLayout.CENTER);
        content.add(buttonPanel, BorderLayout.SOUTH);

        setContentPane(content);

        // وقتی Enter بزنی، دکمه Login صدا زده شود
        getRootPane().setDefaultButton(btnLogin);
    }

    private void doLogin() {
        String username = txtUsername.getText().trim();
        char[] passwordChars = txtPassword.getPassword();
        String password = new String(passwordChars);

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Username و Password نباید خالی باشند.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            UserAccount user = userAccountDAO.authenticate(username, password);

            if (user == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Username یا Password اشتباه است، یا حساب غیرفعال است.",
                        "Login Failed",
                        JOptionPane.ERROR_MESSAGE
                );
                txtPassword.setText("");
                succeeded = false;
            } else {
                this.loggedInUser = user;
                this.succeeded = true;
                dispose(); // لاگین موفق → دیالوگ بسته شود
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(
                    this,
                    "Error while authenticating:\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        } finally {
            // پاک کردن پسورد از حافظه
            Arrays.fill(passwordChars, '\0');
        }
    }

    public boolean isSucceeded() {
        return succeeded;
    }

    public UserAccount getLoggedInUser() {
        return loggedInUser;
    }
}
