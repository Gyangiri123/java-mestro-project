import javax.swing.*;
import javax.swing.event.*;
import java.awt.*;
import java.awt.datatransfer.*;
import java.awt.event.*;
import java.security.SecureRandom;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Random;

class PasswordAnalyzerPanel extends JPanel {
    private JLabel tipsLabel;
    private JTextField generatedField;

    // New fields
    private int lastStrength = -1;
    private final Deque<Integer> strengthHistory = new ArrayDeque<>(5);

    public PasswordAnalyzerPanel() {
        setLayout(new BorderLayout());

        // === Gradient background ===

        JPanel gradientPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                Color color1 = new Color(10, 10, 25);
                Color color2 = new Color(15, 15, 50);
                GradientPaint gp = new GradientPaint(0, 0, color1, getWidth(), getHeight(), color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        gradientPanel.setLayout(new BorderLayout());
        add(gradientPanel);

        // === Glowing Title Panel ===

        JLabel title = new JLabel(" Password Strength Analyzer", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(Color.WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(30, 10, 10, 10));
        gradientPanel.add(title, BorderLayout.NORTH);

        // === Glassy Card Panel ===

        JPanel cardPanel = new JPanel(new GridBagLayout());
        cardPanel.setBackground(new Color(255, 255, 255, 15)); // Transparent card-like effect
        cardPanel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));
        cardPanel.setOpaque(false);

        // === Celebration Overlay (stacked over card with OverlayLayout) ===

        JPanel overlayContainer = new JPanel();
        overlayContainer.setOpaque(false);
        overlayContainer.setLayout(new OverlayLayout(overlayContainer));
        overlayContainer.add(cardPanel);
        ConfettiOverlay confettiOverlay = new ConfettiOverlay();
        confettiOverlay.setVisible(false);
        overlayContainer.add(confettiOverlay);
        gradientPanel.add(overlayContainer, BorderLayout.CENTER);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // --- Password Input ---

        JLabel passLabel = new JLabel("Enter Password:");
        passLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        passLabel.setForeground(Color.WHITE);
        JPasswordField passField = new JPasswordField(20);
        passField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        passField.setBackground(new Color(30, 30, 50));
        passField.setForeground(Color.WHITE);
        passField.setCaretColor(Color.WHITE);
        passField.setBorder(BorderFactory.createLineBorder(Color.GRAY));

        // NEW: visibility toggle (eye)

        JToggleButton eyeToggle = new JToggleButton("👁");
        styleButton(eyeToggle);
        eyeToggle.setPreferredSize(new Dimension(40, 40));
        eyeToggle.addActionListener(e -> {
            passField.setEchoChar(eyeToggle.isSelected() ? (char) 0 : (Character) UIManager.getDefaults().get("PasswordField.echoChar"));
            eyeToggle.setText(eyeToggle.isSelected() ? "🙈" : "👁");
        });

        gbc.gridx = 0; gbc.gridy = 0;
        cardPanel.add(passLabel, gbc);
        gbc.gridx = 1;
        cardPanel.add(passField, gbc);
        gbc.gridx = 2; // extra tiny control, minimal layout impact
        cardPanel.add(eyeToggle, gbc);

        // --- Strength Display ---

        JLabel strengthLabel = new JLabel("Strength:");
        strengthLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        strengthLabel.setForeground(Color.WHITE);
        JProgressBar strengthBar = new JProgressBar(0, 100);
        strengthBar.setStringPainted(true);
        strengthBar.setPreferredSize(new Dimension(200, 25));
        strengthBar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        strengthBar.setForeground(Color.GREEN);
        strengthBar.setBackground(Color.DARK_GRAY);

        gbc.gridy = 1; gbc.gridx = 0;
        gbc.gridwidth = 1;
        cardPanel.add(strengthLabel, gbc);
        gbc.gridx = 1;
        cardPanel.add(strengthBar, gbc);

        // --- Suggestions for password ---

        tipsLabel = new JLabel(" Suggestions will appear here");
        tipsLabel.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        tipsLabel.setForeground(Color.LIGHT_GRAY);
        gbc.gridy = 2; gbc.gridx = 0; gbc.gridwidth = 3;
        cardPanel.add(tipsLabel, gbc);

        // --- Password Generator ---

        JLabel genLabel = new JLabel(" Generate Strong Password:");
        genLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        genLabel.setForeground(Color.WHITE);

        generatedField = new JTextField(20);
        generatedField.setEditable(false);
        generatedField.setBackground(new Color(30, 30, 50));
        generatedField.setForeground(Color.WHITE);
        generatedField.setBorder(BorderFactory.createLineBorder(Color.GRAY));

        JButton generateBtn = new JButton("Generate");
        JButton copyBtn = new JButton("Copy");
        styleButton(generateBtn);
        styleButton(copyBtn);

        // NEW: Auto-copy checkbox (tiny, same theme)

        JCheckBox autoCopy = new JCheckBox("Auto-copy");
        autoCopy.setOpaque(false);
        autoCopy.setForeground(Color.WHITE);
        autoCopy.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        autoCopy.setToolTipText("Generated password ko automatically clipboard par copy kare");

        gbc.gridy = 3; gbc.gridwidth = 1; gbc.gridx = 0;
        cardPanel.add(genLabel, gbc);
        gbc.gridx = 1;
        cardPanel.add(generatedField, gbc);

        gbc.gridy = 4; gbc.gridx = 0;
        cardPanel.add(generateBtn, gbc);
        gbc.gridx = 1;
        cardPanel.add(copyBtn, gbc);
        gbc.gridx = 2;
        cardPanel.add(autoCopy, gbc);

        // === Logic: Generate & Copy ===

        generateBtn.addActionListener(e -> {
            String password = generateStrongPassword();
            generatedField.setText(password);
            if (autoCopy.isSelected()) {
                StringSelection selection = new StringSelection(password);
                Toolkit.getDefaultToolkit().getSystemClipboard().setContents(selection, selection);
            }
        });

        copyBtn.addActionListener(e -> {
            String text = generatedField.getText();
            StringSelection selection = new StringSelection(text);
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(selection, selection);
            JOptionPane.showMessageDialog(this, "Copied to clipboard!");
        });

        // === Logic: Analyze Strength ===

        passField.getDocument().addDocumentListener(new DocumentListener() {
            public void changedUpdate(DocumentEvent e) { update(); }
            public void removeUpdate(DocumentEvent e) { update(); }
            public void insertUpdate(DocumentEvent e) { update(); }

            private void update() {
                String password = new String(passField.getPassword());
                int strength = calculatePasswordStrength(password);
                strengthBar.setValue(strength);

                // history (keep last 5)

                if (strengthHistory.size() == 5) strengthHistory.removeFirst();
                strengthHistory.addLast(strength);

                if (strength < 30) {
                    strengthBar.setForeground(Color.RED);
                    strengthBar.setString("Weak");
                    tipsLabel.setText("❌ Add more characters, digits & symbols");
                } else if (strength < 70) {
                    strengthBar.setForeground(Color.ORANGE);
                    strengthBar.setString("Medium");
                    tipsLabel.setText("⚠️ Add symbols or uppercase to improve");
                } else if (strength < 100) {
                    strengthBar.setForeground(Color.GREEN.darker());
                    strengthBar.setString("Strong");
                    tipsLabel.setText("✅ Looks good! Very strong password");
                } else {
                    strengthBar.setForeground(new Color(0, 200, 0));
                    strengthBar.setString("Perfect 100%");
                    tipsLabel.setText("🎉 Excellent! Password is extremely strong");
                }

                // Celebration trigger only on transition to 100
                if (strength == 100 && lastStrength != 100) {
                    confettiOverlay.play();
                }
                lastStrength = strength;
            }
        });
    }

    private void styleButton(AbstractButton button) {
        button.setBackground(new Color(70, 130, 180));
        button.setForeground(Color.BLACK);
        button.setPreferredSize(new Dimension(40, 40));
        button.setFocusPainted(false);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBorder(BorderFactory.createLineBorder(Color.CYAN));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private int calculatePasswordStrength(String password) {
        int strength = 0;
        if (password.length() >= 8) strength += 25;
        if (password.matches(".*[A-Z].*")) strength += 15;
        if (password.matches(".*[a-z].*")) strength += 15;
        if (password.matches(".*[0-9].*")) strength += 15;
        if (password.matches(".*[!@#$%^&*()].*")) strength += 20;
        if (password.length() > 12) strength += 10;
        return Math.min(strength, 100);
    }

    private String generateStrongPassword() {
        String upper = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        String lower = "abcdefghijklmnopqrstuvwxyz";
        String digits = "0123456789";
        String symbols = "!@#$%^&*()";
        String all = upper + lower + digits + symbols;

        SecureRandom random = new SecureRandom();
        StringBuilder password = new StringBuilder();

        password.append(upper.charAt(random.nextInt(upper.length())));
        password.append(lower.charAt(random.nextInt(lower.length())));
        password.append(digits.charAt(random.nextInt(digits.length())));
        password.append(symbols.charAt(random.nextInt(symbols.length())));

        for (int i = 4; i < 12; i++) {
            password.append(all.charAt(random.nextInt(all.length())));
        }

        return password.toString();
    }

    // ======= Confetti Overlay Component =======

    private static class ConfettiOverlay extends JComponent {
        private static class Particle {
            float x, y, vy, vx, size, rot, vr;
            Color color;
        }

        private final java.util.List<Particle> particles = new java.util.ArrayList<>();
        private final Random rnd = new Random();
        private boolean playing = false;
        private long startTime = 0L;
        private final int DURATION_MS = 2000;

        void play() {
            if (playing) return;
            playing = true;
            startTime = System.currentTimeMillis();
            particles.clear();
            int count = 80; // number of confetti pieces
            int w = getParent() != null ? getParent().getWidth() : 600;
            for (int i = 0; i < count; i++) {
                Particle p = new Particle();
                p.x = rnd.nextInt(Math.max(w, 1));
                p.y = -rnd.nextInt(150) - 10;
                p.vy = 2f + rnd.nextFloat() * 3f;
                p.vx = -1.5f + rnd.nextFloat() * 3f;
                p.size = 6 + rnd.nextFloat() * 10;
                p.rot = rnd.nextFloat() * 360;
                p.vr = -6 + rnd.nextFloat() * 12;
                p.color = new Color(  // bright confetti but not changing global design
                    100 + rnd.nextInt(156),
                    100 + rnd.nextInt(156),
                    100 + rnd.nextInt(156)
                );
                particles.add(p);
            }
            setVisible(true);

            javax.swing.Timer t = new javax.swing.Timer(16, e -> {
                long now = System.currentTimeMillis();
                float dt = 0.016f;
                for (Particle p : particles) {
                    p.y += p.vy;
                    p.x += p.vx;
                    p.rot += p.vr * dt;
                }
                repaint();
                if (now - startTime > DURATION_MS) {
                    ((javax.swing.Timer) e.getSource()).stop();
                    setVisible(false);
                    playing = false;
                }
            });
            t.start();
        }

        @Override
        public boolean isOpaque() { return false; }

        @Override
        protected void paintComponent(Graphics g) {
            if (!playing) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();

            // subtle top glow
            GradientPaint gp = new GradientPaint(0, 0, new Color(255, 255, 255, 30),
                                                 0, h / 3f, new Color(255, 255, 255, 0));
            g2.setPaint(gp);
            g2.fillRect(0, 0, w, h / 3);

            for (Particle p : particles) {
                g2.setColor(p.color);
                g2.translate(p.x, p.y);
                g2.rotate(Math.toRadians(p.rot));
                g2.fillRoundRect((int) (-p.size / 2), (int) (-p.size / 4),
                                 (int) p.size, (int) (p.size / 2), 3, 3);
                g2.rotate(-Math.toRadians(p.rot));
                g2.translate(-p.x, -p.y);
            }
            g2.dispose();
        }

        @Override
        public Dimension getPreferredSize() {
            return getParent() != null ? getParent().getSize() : super.getPreferredSize();
        }
    }
}
