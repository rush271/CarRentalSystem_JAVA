package gui;

import api.Employee;
import api.EmployeeService;

import javax.swing.*;
import java.awt.*;

public class LoginWindow extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;

    private EmployeeService employeeService = new EmployeeService();

    public LoginWindow() {
        setTitle("ΕΦΑΡΜΟΓΗ ΕΝΟΙΚΙΑΣΗΣ ΑΥΤΟΚΙΝΗΤΩΝ");
        setSize(550, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        buildUI();

        setVisible(true);
    }

    public void buildUI() {

        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(new Color(245, 245, 245));
        add(mainPanel);

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(8, 8, 8, 8);

        JLabel titleLabel = new JLabel("ΕΦΑΡΜΟΓΗ ΕΝΟΙΚΙΑΣΗΣ ΑΥΤΟΚΙΝΗΤΩΝ", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        c.gridy = 0;
        c.insets = new Insets(0, 8, 20, 8);
        mainPanel.add(titleLabel, c);


        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);

        GridBagConstraints fc = new GridBagConstraints();
        fc.insets = new Insets(10, 10, 10, 10);
        fc.fill = GridBagConstraints.HORIZONTAL;

        usernameField = new JTextField(22);
        passwordField = new JPasswordField(22);

        fc.gridx = 0;
        fc.gridy = 0;
        formPanel.add(new JLabel("Username:"), fc);

        fc.gridx = 1;
        formPanel.add(usernameField, fc);

        fc.gridx = 0;
        fc.gridy = 1;
        formPanel.add(new JLabel("Password:"), fc);

        fc.gridx = 1;
        formPanel.add(passwordField, fc);

        JButton loginButton = new JButton("Login");
        loginButton.addActionListener(e -> doLogin());
        passwordField.addActionListener(e -> doLogin());

        fc.gridx = 1;
        fc.gridy = 2;
        fc.anchor = GridBagConstraints.EAST;
        formPanel.add(loginButton, fc);

        c.gridy = 2;
        c.insets = new Insets(0, 8, 0, 8);
        mainPanel.add(formPanel, c);
    }

    private void doLogin() {
        String user = usernameField.getText();
        String pass = new String(passwordField.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Συμπλήρωσε username και password");
            return;
        }

        Employee emp = employeeService.login(user, pass);

        if (emp != null) {
            dispose();
            new MainWindow(emp);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Λάθος στοιχεία εισόδου",
                    "Login failed",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
