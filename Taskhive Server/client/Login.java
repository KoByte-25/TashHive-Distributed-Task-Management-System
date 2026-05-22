package client;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import taskhive.User;
import taskhive.UserService;
import taskhive.UserServiceHelper;

public class Login extends JFrame {

    private JPanel backgroundPanel;
    private JPanel currentCard;

    // Login fields
    private JTextField loginUsername;
    private JPasswordField loginPassword;

    // Register fields
    private JTextField regUsername;
    private JPasswordField regPassword;
    private JPasswordField regConfirmPassword;

    public Login() {
        initUI();
    }

    private void initUI() {

        setTitle("TaskHive");
        setSize(800, 500);
        setMinimumSize(new Dimension(600, 400));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(true);

        // Background panel
        backgroundPanel = new JPanel(new GridBagLayout());
        backgroundPanel.setBackground(new Color(30, 30, 60));
        setContentPane(backgroundPanel);

        // Start with Login panel
        currentCard = createLoginPanel();
        backgroundPanel.add(currentCard);
    }

    private JPanel createLoginPanel() {
        JPanel loginCard = new JPanel(new GridBagLayout());
        loginCard.setPreferredSize(new Dimension(400, 300));
        loginCard.setBackground(Color.WHITE);
        loginCard.setBorder(new EmptyBorder(30, 40, 30, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title
        JLabel title = new JLabel("Login");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        loginCard.add(title, gbc);
        gbc.gridwidth = 1;

        // Username label + field
        JLabel userLabel = new JLabel("Username:");
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        loginCard.add(userLabel, gbc);

        loginUsername = new JTextField();
        gbc.gridx = 1;
        gbc.weightx = 1;
        loginCard.add(loginUsername, gbc);

        // Password label + field
        JLabel passLabel = new JLabel("Password:");
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        loginCard.add(passLabel, gbc);

        loginPassword = new JPasswordField();
        gbc.gridx = 1;
        gbc.weightx = 1;
        loginCard.add(loginPassword, gbc);

        // Login button
        JButton loginButton = new JButton("Login");
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        loginCard.add(loginButton, gbc);
        gbc.gridwidth = 1;

        // Register link
        JLabel registerLabel = new JLabel("<html>Don't have an account? <a href=''>Register now</a></html>");
        registerLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        loginCard.add(registerLabel, gbc);
        gbc.gridwidth = 1;

        // Switch to register panel on click
        registerLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                switchToRegister();
            }
        });

        // TODO: Add login action listener
        loginButton.addActionListener(e -> {
            String username = loginUsername.getText().trim();
            String password = new String(loginPassword.getPassword());

            try {
                User user = TaskClientContext.userService.loginUser(username, password);

                if (user.id == -1) {
                    JOptionPane.showMessageDialog(this, "Username does not exist");
                    return;
                }
                else if (user.id == -2) {
                    JOptionPane.showMessageDialog(this, "Incorrect password");
                    return;
                }
                else{
                TaskClientContext.currentUser = user;
                new Home().setVisible(true);
                this.dispose();
                }

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Server error");
            }
        });

        return loginCard;
    }

    private boolean isValidEmail(String email) {
        String emailRegex= "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";                    

        if (!email.matches(emailRegex)) {
        return false;
        }

        return email.endsWith("@gmail.com")
        || email.endsWith("@outlook.com")
        || email.endsWith("@ucspathein.edu.mm")
        || email.endsWith("@yahoo.com");
    }

    private boolean isValidPassword(String password) {
        if (password == null || password.length() < 8) {
            return false; // at least 8 characters
        }

        // Regex explanation:
        // (?=.*[0-9])        -> at least one digit
        // (?=.*[A-Z])        -> at least one uppercase letter
        // (?=.*[a-z])        -> at least one lowercase letter (optional but recommended)
        // (?=.*[@#$%^&+=!])  -> at least one special character
        String passwordRegex = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?]).{8,}$";

        return password.matches(passwordRegex);
    }


    private JPanel createRegisterPanel() {
        JPanel regCard = new JPanel(new GridBagLayout());
        regCard.setPreferredSize(new Dimension(400, 350));
        regCard.setBackground(Color.WHITE);
        regCard.setBorder(new EmptyBorder(30, 40, 30, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title
        JLabel title = new JLabel("Register");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        regCard.add(title, gbc);
        gbc.gridwidth = 1;

        // Username label + field
        JLabel userLabel = new JLabel("Email:");
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        regCard.add(userLabel, gbc);

        regUsername = new JTextField();
        gbc.gridx = 1;
        gbc.weightx = 1;
        regCard.add(regUsername, gbc);

        // Password label + field
        JLabel passLabel = new JLabel("Password:");
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        regCard.add(passLabel, gbc);

        regPassword = new JPasswordField();
        gbc.gridx = 1;
        gbc.weightx = 1;
        regCard.add(regPassword, gbc);

        // Password label + field
        JLabel conPassLabel = new JLabel("Confirm Password:");
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0;
        regCard.add(conPassLabel, gbc);

        regConfirmPassword = new JPasswordField();
        gbc.gridx = 1;
        gbc.weightx = 1;
        regCard.add(regConfirmPassword, gbc);

        // Register button
        JButton registerButton = new JButton("Register");
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        regCard.add(registerButton, gbc);
        gbc.gridwidth = 1;

        // Login link
        JLabel loginLabel = new JLabel("<html>Already have an account? <a href=''>Login</a></html>");
        loginLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        regCard.add(loginLabel, gbc);
        gbc.gridwidth = 1;

        // Switch to login panel on click
        loginLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                switchToLogin();
            }
        });        

        // TODO: Add register action listener
        registerButton.addActionListener(e -> {
            String username = regUsername.getText().trim();
            String password = new String(regPassword.getPassword());
            String confirmPassword = new String(regConfirmPassword.getPassword());

            
            if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                JOptionPane.showMessageDialog(this, "All fields are required!");
                return;
            }

            if (!isValidEmail(username)) {
                JOptionPane.showMessageDialog(this,
                        "Please enter valid email.");
                return;
            }

            try {
                if (!password.equals(confirmPassword)) {
                    JOptionPane.showMessageDialog(this, "Passwords do not match");
                    return;
                }

                if (!isValidPassword(password)) {
                    JOptionPane.showMessageDialog(this, "Password must be at least 8 characters, " +
                            "include 1 uppercase letter, 1 number, and 1 special character!");
                    return;
                }

                User user = TaskClientContext.userService.registerUser(username, password);

                if (user.id == -1) {
                    JOptionPane.showMessageDialog(this, "Email already exists");
                    return;
                }

                TaskClientContext.currentUser = user;
                new Home().setVisible(true);
                this.dispose();

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Server error");
            }
        });

        return regCard;
    }

    private void switchToRegister() {
        backgroundPanel.remove(currentCard);
        currentCard = createRegisterPanel();
        backgroundPanel.add(currentCard);
        backgroundPanel.revalidate();
        backgroundPanel.repaint();
    }

    private void switchToLogin() {
        backgroundPanel.remove(currentCard);
        currentCard = createLoginPanel();
        backgroundPanel.add(currentCard);
        backgroundPanel.revalidate();
        backgroundPanel.repaint();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new Login().setVisible(true);
        });
    }
}
