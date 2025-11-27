import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

public class EncryptedPersonalVault {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        SwingUtilities.invokeLater(() -> new ModernLoginScreen());
    }
}

class ModernLoginScreen extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;

	// user has logged in

    private boolean isUserLoggedInOnce = false;
    public ModernLoginScreen() {
        setTitle("Secure Vault Login");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setUndecorated(true);
        setShape(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 20, 20));

        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int width = getWidth();
                int height = getHeight();
                Point center = new Point(width / 2, height / 2);
                float radius = Math.max(width, height) * 0.75f;
                RadialGradientPaint radialPaint = new RadialGradientPaint(
                        center, radius,
                        new float[]{0f, 1f},
                        new Color[]{new Color(80, 0, 120), new Color(10, 10, 20)}
                );
                g2d.setPaint(radialPaint);
                g2d.fillRoundRect(0, 0, width, height, 20, 20);
            }
        };
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Left Panel (branding + welcome + testimonial)
        JPanel leftPanel = new JPanel();
        leftPanel.setOpaque(false);
        leftPanel.setLayout(new BorderLayout());
        leftPanel.setPreferredSize(new Dimension(350, 0));

        JPanel brandingPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        brandingPanel.setOpaque(false);

        try {
            ImageIcon rawIcon = new ImageIcon("personalvalut.png");
            Image scaledImg = rawIcon.getImage().getScaledInstance(40, 40, Image.SCALE_SMOOTH);
            JLabel logoImage = new JLabel(new ImageIcon(scaledImg));
            brandingPanel.add(logoImage);
            brandingPanel.add(Box.createRigidArea(new Dimension(10, 0)));
        } catch (Exception e) {
            System.out.println("Error loading image: " + e.getMessage());
        }

        JLabel appName = new JLabel("PersonalSecureVault");
        appName.setFont(new Font("Arial", Font.BOLD, 24));
        appName.setForeground(Color.WHITE);
        brandingPanel.add(appName);

        JPanel welcomePanel = new JPanel();
        welcomePanel.setOpaque(false);
        welcomePanel.setLayout(new BoxLayout(welcomePanel, BoxLayout.Y_AXIS));
        welcomePanel.setBorder(BorderFactory.createEmptyBorder(50, 20, 0, 20));

        JLabel welcomeLabel = new JLabel("Welcome back");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 32));
        welcomeLabel.setForeground(Color.WHITE);

        try {
            ImageIcon rawIcon = new ImageIcon("personalvalut.png");
            Image scaledImg = rawIcon.getImage().getScaledInstance(120, 120, Image.SCALE_SMOOTH);
            JLabel welcomeImage = new JLabel(new ImageIcon(scaledImg));
            welcomeImage.setAlignmentX(Component.LEFT_ALIGNMENT);
            welcomePanel.add(welcomeLabel);
            welcomePanel.add(Box.createRigidArea(new Dimension(0, 10)));
            welcomePanel.add(welcomeImage);
            welcomePanel.add(Box.createRigidArea(new Dimension(0, 10)));
        } catch (Exception e) {
            System.out.println("Error loading welcome image: " + e.getMessage());
            welcomePanel.add(welcomeLabel);
            welcomePanel.add(Box.createRigidArea(new Dimension(0, 10)));
        }

        JLabel sloganLabel = new JLabel("Secure your digital life with military-grade encryption");
        sloganLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        sloganLabel.setForeground(new Color(200, 200, 200));
        welcomePanel.add(sloganLabel);

        JPanel testimonialPanel = new JPanel();
        testimonialPanel.setOpaque(false);
        testimonialPanel.setLayout(new BoxLayout(testimonialPanel, BoxLayout.Y_AXIS));
        testimonialPanel.setBorder(BorderFactory.createEmptyBorder(50, 20, 0, 20));

        JLabel quoteLabel = new JLabel("<html><i>\"This vault has transformed how I manage my sensitive data. Finally, peace of mind!\"</i></html>");
        quoteLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        quoteLabel.setForeground(new Color(220, 220, 220));

        JLabel authorLabel = new JLabel("GYAN GIRI, DEVELOPER");
        authorLabel.setFont(new Font("Arial", Font.BOLD, 12));
        authorLabel.setForeground(new Color(180, 180, 220));

        testimonialPanel.add(quoteLabel);
        testimonialPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        testimonialPanel.add(authorLabel);

        leftPanel.add(brandingPanel, BorderLayout.NORTH);
        leftPanel.add(welcomePanel, BorderLayout.CENTER);
        leftPanel.add(testimonialPanel, BorderLayout.SOUTH);

        // Right Panel (login form)
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setOpaque(false);
        rightPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        JLabel loginTitle = new JLabel("Login to Personal Vault");
        loginTitle.setFont(new Font("Arial", Font.BOLD, 24));
        loginTitle.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        formPanel.add(loginTitle, gbc);

        gbc.gridy++;
        formPanel.add(Box.createRigidArea(new Dimension(0, 20)), gbc);

        JLabel userLabel = new JLabel("USERNAME");
        userLabel.setFont(new Font("Arial", Font.BOLD, 12));
        userLabel.setForeground(new Color(200, 200, 220));
        gbc.gridwidth = 1;
        gbc.gridy++;
        formPanel.add(userLabel, gbc);

        usernameField = new JTextField(20);
        styleTextField(usernameField);
        gbc.gridx = 1;
        formPanel.add(usernameField, gbc);

        JLabel passLabel = new JLabel("PASSWORD");
        passLabel.setFont(new Font("Arial", Font.BOLD, 12));
        passLabel.setForeground(new Color(200, 200, 220));
        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(passLabel, gbc);

        passwordField = new JPasswordField(20);
        stylePasswordField(passwordField);
        gbc.gridx = 1;
        formPanel.add(passwordField, gbc);

        JPanel optionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        optionsPanel.setOpaque(false);

        JCheckBox rememberCheck = new JCheckBox("Remember me");
        rememberCheck.setOpaque(false);
        rememberCheck.setForeground(Color.WHITE);

        JButton forgotButton = new JButton("Forgot Password?");
        forgotButton.setBorderPainted(false);
        forgotButton.setContentAreaFilled(false);
        forgotButton.setForeground(new Color(100, 180, 255));
        forgotButton.setFocusPainted(false);
        forgotButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        optionsPanel.add(rememberCheck);
        optionsPanel.add(forgotButton);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        formPanel.add(optionsPanel, gbc);

        JButton loginButton = new JButton("UNLOCK VAULT");
        styleButton(loginButton);
        gbc.gridy++;
        gbc.insets = new Insets(20, 10, 10, 10);
        formPanel.add(loginButton, gbc);

        JPanel signupPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        signupPanel.setOpaque(false);

        JLabel signupLabel = new JLabel("Don't have an account?");
        signupLabel.setForeground(Color.BLACK);

        JButton signupButton = new JButton("Sign Up");
        signupButton.setBorderPainted(false);
        signupButton.setContentAreaFilled(false);
        signupButton.setForeground(new Color(100, 180, 255));
        signupButton.setFocusPainted(false);
        signupButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        signupPanel.add(signupLabel);
        signupPanel.add(signupButton);

        gbc.gridy++;
        formPanel.add(signupPanel, gbc);

        rightPanel.add(formPanel, BorderLayout.CENTER);

        JButton closeButton = new JButton("✕");
        closeButton.setFont(new Font("Arial", Font.PLAIN, 18));
        closeButton.setBorderPainted(false);
        closeButton.setContentAreaFilled(false);
        closeButton.setForeground(Color.WHITE);
        closeButton.setFocusPainted(false);
        closeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeButton.addActionListener(e -> System.exit(0));

        JPanel topRightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topRightPanel.setOpaque(false);
        topRightPanel.add(closeButton);

        rightPanel.add(topRightPanel, BorderLayout.NORTH);

        mainPanel.add(leftPanel, BorderLayout.WEST);
        mainPanel.add(new JSeparator(JSeparator.VERTICAL), BorderLayout.CENTER);
        mainPanel.add(rightPanel, BorderLayout.CENTER);

        
        loginButton.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword()).trim();

            if (authenticate(username, password)) {
                if (!isUserLoggedInOnce) {
                    isUserLoggedInOnce = true;
                    JOptionPane.showMessageDialog(this, "Login successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    new MainApplicationFrame(username); // open your next frame here
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "You are already logged in!", "Info", JOptionPane.INFORMATION_MESSAGE);
                }
            } else {
                if (isUserLoggedInOnce) {
                    JOptionPane.showMessageDialog(this, "Incorrect password. Already logged in once.", "Warning", JOptionPane.WARNING_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid credentials", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        add(mainPanel);
        setVisible(true);
    }

    private void styleButton(JButton button) {
        button.setFont(new Font("Arial", Font.BOLD, 16));
        button.setBackground(new Color(90, 20, 150));
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(120, 40, 180));
                button.setBorder(BorderFactory.createLineBorder(new Color(200, 100, 255), 2));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(new Color(90, 20, 150));
                button.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
            }
        });
    }

    private void styleTextField(JTextField field) {
        Border glowBorder = BorderFactory.createLineBorder(new Color(130, 100, 180));
        Border padding = BorderFactory.createEmptyBorder(8, 10, 8, 10);
        field.setBorder(BorderFactory.createCompoundBorder(glowBorder, padding));
        field.setBackground(new Color(30, 30, 50));
        field.setForeground(new Color(220, 220, 255));
        field.setCaretColor(Color.WHITE);
    }

    private void stylePasswordField(JPasswordField field) {
        Border glowBorder = BorderFactory.createLineBorder(new Color(130, 100, 180));
        Border padding = BorderFactory.createEmptyBorder(8, 10, 8, 10);
        field.setBorder(BorderFactory.createCompoundBorder(glowBorder, padding));
        field.setBackground(new Color(30, 30, 50));
        field.setForeground(new Color(220, 220, 255));
        field.setCaretColor(Color.WHITE);
    }

    private boolean authenticate(String user, String pass) {
        return !pass.isEmpty(); // Simple logic — customize as needed
    }
}
