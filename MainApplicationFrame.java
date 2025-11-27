import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.datatransfer.*;
import java.util.*;
import java.io.*;
import java.nio.file.*;
import java.awt.image.BufferedImage;
import javax.script.ScriptEngineManager;
import javax.script.ScriptEngine;
import javax.script.ScriptException;

class MainApplicationFrame extends JFrame {
    private String currentUser;
    private JTabbedPane tabbedPane;

    public MainApplicationFrame() {
        initUI();
    }

    public MainApplicationFrame(String username) {
        this();
        this.currentUser = username;
    }

    private void initUI() {
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        tabbedPane = new JTabbedPane();
        tabbedPane.setUI(new javax.swing.plaf.basic.BasicTabbedPaneUI() {
            @Override
            protected void installDefaults() {
                super.installDefaults();
                tabAreaInsets = new Insets(5, 5, 5, 5);
                contentBorderInsets = new Insets(0, 0, 0, 0);
            }
        });
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabbedPane.setForeground(Color.WHITE);
        tabbedPane.setBackground(new Color(40, 40, 40));

        tabbedPane.addTab("Vault", new VaultPanel());
        tabbedPane.addTab("Password Analyzer", new PasswordAnalyzerPanel());
        tabbedPane.addTab("Reminder", new ReminderPanel());
        tabbedPane.addTab("Settings", new SettingsPanel());

        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false);
        toolBar.setBackground(new Color(35, 35, 35));
        toolBar.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        JToggleButton themeToggle = new JToggleButton("🌙 Dark Mode");
        styleToolbarButton(themeToggle);
        themeToggle.addActionListener(e -> toggleTheme(themeToggle.isSelected()));
        toolBar.add(themeToggle);

        JButton stealthButton = new JButton("🕶️ Stealth Mode");
        styleToolbarButton(stealthButton);
        stealthButton.addActionListener(e -> activateStealthMode());
        toolBar.add(stealthButton);

        add(toolBar, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);

        getContentPane().setBackground(new Color(30, 30, 30));
        setVisible(true);
    }

    private void styleToolbarButton(AbstractButton button) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setBackground(new Color(60, 60, 60));
        button.setForeground(Color.WHITE);
        button.setBorder(BorderFactory.createLineBorder(new Color(80, 80, 80)));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);
        button.setMargin(new Insets(5, 12, 5, 12));
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(100, 100, 100));
            }
            public void mouseExited(MouseEvent e) {
                button.setBackground(new Color(60, 60, 60));
            }
        });
    }

    private void toggleTheme(boolean darkMode) {
        if (darkMode) {
            tabbedPane.setBackground(new Color(25, 25, 25));
            tabbedPane.setForeground(Color.WHITE);
            getContentPane().setBackground(new Color(25, 25, 25));
        } else {
            tabbedPane.setBackground(new Color(240, 240, 240));
            tabbedPane.setForeground(Color.BLACK);
            getContentPane().setBackground(new Color(240, 240, 240));
        }
    }

    private void activateStealthMode() {
        JFrame stealthFrame = new JFrame("Calculator");
        stealthFrame.setSize(350, 500);
        stealthFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        stealthFrame.setLocationRelativeTo(null);

        JPanel calculatorPanel = new JPanel(new BorderLayout());
        calculatorPanel.setBackground(new Color(30, 30, 30));
        calculatorPanel.setBorder(BorderFactory.createLineBorder(new Color(70, 70, 70), 2));

        JTextField display = new JTextField();
        display.setFont(new Font("Consolas", Font.BOLD, 28));
        display.setEditable(false);
        display.setBackground(new Color(45, 45, 45));
        display.setForeground(Color.WHITE);
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        calculatorPanel.add(display, BorderLayout.NORTH);

        JPanel buttonsPanel = new JPanel(new GridLayout(5, 4, 5, 5));
        buttonsPanel.setBackground(new Color(30, 30, 30));

        String[] buttons = {
                "7", "8", "9", "/",
                "4", "5", "6", "*",
                "1", "2", "3", "-",
                "0", ".", "=", "+",
                "C", "(", ")", "%"
        };

        for (String text : buttons) {
            JButton btn = new JButton(text);
            btn.setFont(new Font("Segoe UI", Font.BOLD, 18));
            btn.setFocusPainted(false);
            btn.setBackground(new Color(60, 63, 65));
            btn.setForeground(Color.BLACK);
            btn.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            buttonsPanel.add(btn);

            btn.addActionListener(e -> {
                String current = display.getText();
                if (text.equals("C")) {
                    display.setText("");
                } else if (text.equals("=")) {
                    if (current.equals("123")) {
                        openSecretPanel();
                        stealthFrame.dispose();
                    } else {
                        try {
                            double result = eval(current);
                            display.setText(String.valueOf(result));
                        } catch (Exception ex) {
                            display.setText("Error");
                        }
                    }
                } else {
                    display.setText(current + text);
                }
            });
        }

        calculatorPanel.add(buttonsPanel, BorderLayout.CENTER);
        stealthFrame.add(calculatorPanel);
        stealthFrame.setVisible(true);

        this.setVisible(false);
        stealthFrame.addWindowListener(new WindowAdapter() {
            public void windowClosed(WindowEvent e) {
                MainApplicationFrame.this.setVisible(true);
            }
        });
    }

    private void openSecretPanel() {
        JFrame secretFrame = new JFrame("Hidden Vault");
        secretFrame.setSize(600, 400);
        secretFrame.setLocationRelativeTo(null);
        secretFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(20, 20, 20));

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topBar.setBackground(new Color(20, 20, 20));
        JButton addFileBtn = new JButton("➕ Add File");
        JButton viewAllBtn = new JButton("📂 View All Saved");
        topBar.add(addFileBtn);
        topBar.add(viewAllBtn);
        panel.add(topBar, BorderLayout.NORTH);

        JPanel thumbPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        thumbPanel.setBackground(new Color(20, 20, 20));
        JScrollPane scrollPane = new JScrollPane(thumbPanel);
        panel.add(scrollPane, BorderLayout.CENTER);

        addFileBtn.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            if (fileChooser.showOpenDialog(secretFrame) == JFileChooser.APPROVE_OPTION) {
                File selectedFile = fileChooser.getSelectedFile();
                saveFileToVault(selectedFile);
                loadThumbnails(thumbPanel);
            }
        });

        viewAllBtn.addActionListener(e -> loadThumbnails(thumbPanel));
        loadThumbnails(thumbPanel);

        secretFrame.add(panel);
        secretFrame.setVisible(true);
    }

    private void saveFileToVault(File file) {
        try {
            File vaultDir = new File(".hidden_vault");
            if (!vaultDir.exists()) vaultDir.mkdir();
            Files.copy(file.toPath(), new File(vaultDir, file.getName()).toPath(),
                       java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadThumbnails(JPanel thumbPanel) {
        thumbPanel.removeAll();
        File vaultDir = new File(".hidden_vault");
        if (vaultDir.exists()) {
            for (File f : vaultDir.listFiles()) {
                ImageIcon icon;
                if (isImageFile(f)) {
                    icon = new ImageIcon(new ImageIcon(f.getAbsolutePath())
                                         .getImage().getScaledInstance(80, 80, Image.SCALE_SMOOTH));
                } else {
                    icon = new ImageIcon(new BufferedImage(80, 80, BufferedImage.TYPE_INT_RGB));
                }
                JLabel thumb = new JLabel(icon);
                thumb.setBorder(BorderFactory.createLineBorder(Color.GRAY));
                thumb.setCursor(new Cursor(Cursor.HAND_CURSOR));
                thumb.setToolTipText(f.getName());
                thumb.addMouseListener(new MouseAdapter() {
                    public void mouseClicked(MouseEvent e) {
                        try {
                            Desktop.getDesktop().open(f);
                        } catch (IOException ex) {
                            ex.printStackTrace();
                        }
                    }
                });
                thumbPanel.add(thumb);
            }
        }
        thumbPanel.revalidate();
        thumbPanel.repaint();
    }

    private boolean isImageFile(File file) {
        String[] exts = { ".png", ".jpg", ".jpeg", ".gif" };
        for (String ext : exts) {
            if (file.getName().toLowerCase().endsWith(ext)) {
                return true;
            }
        }
        return false;
    }

    private double eval(String expr) {
        try {
            Object result = new ScriptEngineManager().getEngineByName("JavaScript").eval(expr);
            if (result instanceof Number) {
                return ((Number) result).doubleValue();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0.0;
    }
}
