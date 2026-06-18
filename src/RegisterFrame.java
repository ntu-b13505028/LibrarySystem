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

public class RegisterFrame extends JFrame {
    private JTextField studentNoField;
    private JTextField nameField;
    private JPasswordField passwordField;
    private JComboBox<String> roleLevelComboBox;
    private UserDAO userDAO;

    public RegisterFrame() {
        userDAO = new UserDAO();

        setTitle("Library System - Student Registration");
        setSize(420, 320);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel studentNoLabel = new JLabel("Student No:");
        gbc.gridx = 0;
        gbc.gridy = 0;
        add(studentNoLabel, gbc);

        studentNoField = new JTextField(18);
        gbc.gridx = 1;
        gbc.gridy = 0;
        add(studentNoField, gbc);

        JLabel nameLabel = new JLabel("Name:");
        gbc.gridx = 0;
        gbc.gridy = 1;
        add(nameLabel, gbc);

        nameField = new JTextField(18);
        gbc.gridx = 1;
        gbc.gridy = 1;
        add(nameField, gbc);

        JLabel passwordLabel = new JLabel("Password:");
        gbc.gridx = 0;
        gbc.gridy = 2;
        add(passwordLabel, gbc);

        passwordField = new JPasswordField(18);
        gbc.gridx = 1;
        gbc.gridy = 2;
        add(passwordField, gbc);

        JLabel roleLevelLabel = new JLabel("Role Level:");
        gbc.gridx = 0;
        gbc.gridy = 3;
        add(roleLevelLabel, gbc);

        String[] roleLevels = {"NORMAL", "VIP"};
        roleLevelComboBox = new JComboBox<String>(roleLevels);
        gbc.gridx = 1;
        gbc.gridy = 3;
        add(roleLevelComboBox, gbc);

        JButton registerButton = new JButton("Register");
        gbc.gridx = 1;
        gbc.gridy = 4;
        add(registerButton, gbc);

        JButton backButton = new JButton("Back");
        gbc.gridx = 1;
        gbc.gridy = 5;
        add(backButton, gbc);

        registerButton.addActionListener(e -> register());
        backButton.addActionListener(e -> backToLogin());
    }

    private void register() {
        String studentNo = studentNoField.getText().trim();
        String name = nameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        String roleLevel = (String) roleLevelComboBox.getSelectedItem();

        if (studentNo.equals("") || name.equals("") || password.equals("")) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields");
            return;
        }

        int result = userDAO.register(studentNo, name, password, roleLevel);

        if (result == 0) {
            JOptionPane.showMessageDialog(this, "Registration successful");
            backToLogin();
        } else if (result == 1) {
            JOptionPane.showMessageDialog(this, "Student number already exists");
        } else {
            JOptionPane.showMessageDialog(this, "Registration failed");
        }
    }

    private void backToLogin() {
        dispose();

        LoginFrame loginFrame = new LoginFrame();
        loginFrame.setVisible(true);
    }
}
