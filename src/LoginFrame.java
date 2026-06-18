import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public class LoginFrame extends JFrame {
    private JComboBox<String> loginTypeComboBox;
    private JTextField accountField;
    private JPasswordField passwordField;
    private UserDAO userDAO;
    private AdminDAO adminDAO;

    public LoginFrame() {
        userDAO = new UserDAO();
        adminDAO = new AdminDAO();

        setTitle("Library System - Login");
        setSize(380, 260);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel loginTypeLabel = new JLabel("Login Type:");
        gbc.gridx = 0;
        gbc.gridy = 0;
        add(loginTypeLabel, gbc);

        String[] loginTypes = {"Student", "Admin"};
        loginTypeComboBox = new JComboBox<String>(loginTypes);
        gbc.gridx = 1;
        gbc.gridy = 0;
        add(loginTypeComboBox, gbc);

        JLabel accountLabel = new JLabel("Account:");
        gbc.gridx = 0;
        gbc.gridy = 1;
        add(accountLabel, gbc);

        accountField = new JTextField(18);
        gbc.gridx = 1;
        gbc.gridy = 1;
        add(accountField, gbc);

        JLabel passwordLabel = new JLabel("Password:");
        gbc.gridx = 0;
        gbc.gridy = 2;
        add(passwordLabel, gbc);

        passwordField = new JPasswordField(18);
        gbc.gridx = 1;
        gbc.gridy = 2;
        add(passwordField, gbc);

        JButton loginButton = new JButton("Login");
        gbc.gridx = 1;
        gbc.gridy = 3;
        add(loginButton, gbc);

        JButton registerButton = new JButton("Register");
        gbc.gridx = 1;
        gbc.gridy = 4;
        add(registerButton, gbc);

        loginButton.addActionListener(e -> login());
        registerButton.addActionListener(e -> openRegister());
    }

    private void login() {
        String loginType = (String) loginTypeComboBox.getSelectedItem();
        String account = accountField.getText();
        String password = new String(passwordField.getPassword());

        User user;

        if (loginType.equals("Admin")) {
            user = adminDAO.loginAdmin(account, password);
        } else {
            user = userDAO.login(account, password);
        }

        if (user != null) {
            dispose();

            if (loginType.equals("Admin")) {
                AdminDashboardFrame adminDashboardFrame = new AdminDashboardFrame(user);
                adminDashboardFrame.setVisible(true);
            } else {
                UserDashboardFrame dashboardFrame = new UserDashboardFrame(user);
                dashboardFrame.setVisible(true);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Invalid account or password");
        }
    }

    private void openRegister() {
        String loginType = (String) loginTypeComboBox.getSelectedItem();

        if (loginType.equals("Admin")) {
            JOptionPane.showMessageDialog(this, "Admin accounts cannot be registered here");
            return;
        }

        dispose();

        RegisterFrame registerFrame = new RegisterFrame();
        registerFrame.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LoginFrame frame = new LoginFrame();
            frame.setVisible(true);
        });
    }
}
