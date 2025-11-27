import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;
import java.awt.datatransfer.*;

public class SettingsPanel extends JPanel {
    private Properties settings = new Properties();
    private File configFile = new File("vault_settings.properties");

    public SettingsPanel() {
        loadSettings();
        setLayout(new GridLayout(0, 1, 10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setBackground(new Color(13, 17, 38)); 

        JCheckBox clipboardClear = new JCheckBox("Auto-clear clipboard after 10 seconds");
        clipboardClear.setForeground(Color.WHITE);
        clipboardClear.setBackground(new Color(13, 17, 38));
        clipboardClear.setSelected(Boolean.parseBoolean(settings.getProperty("clipboard.clear", "true")));
        clipboardClear.addActionListener(e -> {
            settings.setProperty("clipboard.clear", String.valueOf(clipboardClear.isSelected()));
            saveSettings();
        });

        JPanel langPanel = themedPanel();
        langPanel.add(createLabel("Language:"));
        String[] languages = { "English", "Hindi" };
        JComboBox<String> langCombo = themedComboBox(languages);
        langCombo.setSelectedItem(settings.getProperty("language", "English"));
        langCombo.addActionListener(e -> {
            settings.setProperty("language", (String) langCombo.getSelectedItem());
            saveSettings();
        });
        langPanel.add(langCombo);

        JPanel themePanel = themedPanel();
        themePanel.add(createLabel("Theme:"));
        String[] themes = { "Default", "Nimbus" };
        JComboBox<String> themeBox = themedComboBox(themes);
        themeBox.setSelectedItem(settings.getProperty("theme", "Default"));
        themeBox.addActionListener(e -> {
            settings.setProperty("theme", (String) themeBox.getSelectedItem());
            applyTheme((String) themeBox.getSelectedItem());
            saveSettings();
        });
        themePanel.add(themeBox);

        JPanel fontPanel = themedPanel();
        fontPanel.add(createLabel("Font Size:"));
        String[] sizes = { "Small", "Medium", "Large" };
        JComboBox<String> fontSizeBox = themedComboBox(sizes);
        fontSizeBox.setSelectedItem(settings.getProperty("fontSize", "Medium"));
        fontSizeBox.addActionListener(e -> {
            settings.setProperty("fontSize", (String) fontSizeBox.getSelectedItem());
            applyFontSize((String) fontSizeBox.getSelectedItem());
            saveSettings();
        });
        fontPanel.add(fontSizeBox);

        JPanel autoLockPanel = themedPanel();
        autoLockPanel.add(createLabel("Auto Lock Timer:"));
        int lockTime = Integer.parseInt(settings.getProperty("autoLockMinutes", "5"));
        JSpinner lockSpinner = new JSpinner(new SpinnerNumberModel(lockTime, 1, 60, 1));
        lockSpinner.addChangeListener(e -> {
            settings.setProperty("autoLockMinutes", lockSpinner.getValue().toString());
            saveSettings();
        });
        autoLockPanel.add(lockSpinner);

        JButton stealthConfig = themedButton("Configure Stealth Mode");
        stealthConfig.addActionListener(e -> {
            JTextArea stealthOptions = new JTextArea(
                "Set Fake App Title\nAssign Hotkey to Hide App\nEmergency Data Wipe\n\n(This is currently simulated)"
            );
            stealthOptions.setEditable(false);
            stealthOptions.setBackground(new Color(13, 17, 38));
            stealthOptions.setForeground(Color.WHITE);
            stealthOptions.setFont(new Font("SansSerif", Font.PLAIN, 14));
            JOptionPane.showMessageDialog(this, stealthOptions, "Stealth Mode Settings", JOptionPane.INFORMATION_MESSAGE);
        });

        JButton exportBtn = themedButton("⬇ Export Settings");
        exportBtn.addActionListener(e -> {
            try (FileOutputStream out = new FileOutputStream("exported_settings.properties")) {
                settings.store(out, "Vault Export");
                JOptionPane.showMessageDialog(this, "Settings exported successfully.");
            } catch (IOException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Export failed.");
            }
        });

        JButton importBtn = themedButton("⬆ Import Settings");
        importBtn.addActionListener(e -> {
            try (FileInputStream in = new FileInputStream("exported_settings.properties")) {
                settings.load(in);
                saveSettings();
                // Apply imported settings immediately
                applyTheme(settings.getProperty("theme", "Default"));
                applyFontSize(settings.getProperty("fontSize", "Medium"));
                JOptionPane.showMessageDialog(this, "Settings imported and applied.");
            } catch (IOException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Import failed.");
            }
        });

        JButton resetBtn = themedButton("Reset Vault");
        resetBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                this,
                "⚠ Are you sure you want to reset the entire vault?\nThis will delete all saved data.",
                "Reset Vault",
                JOptionPane.YES_NO_OPTION
            );
            if (confirm == JOptionPane.YES_OPTION) {
                settings.clear();
                configFile.delete();
                // Optional: Delete vault data file
                new File("vault_data.db").delete();
                JOptionPane.showMessageDialog(this, "Vault reset completed.");
            }
        });

        JButton helpBtn = themedButton("Help / About");
        helpBtn.addActionListener(e -> {
            JOptionPane.showMessageDialog(this,
                """
                Encrypted Personal Vault v1.0
                Developed by You
                Features:
                Password Encryption
                Stealth Mode
                Clipboard Auto-clear
                Reminder System
                Themed UI and more...
                """,
                "About This App", JOptionPane.INFORMATION_MESSAGE);
        });

        add(clipboardClear);
        add(langPanel);
        add(themePanel);
        add(fontPanel);
        add(autoLockPanel);
        add(stealthConfig);
        add(exportBtn);
        add(importBtn);
        add(resetBtn);
        add(helpBtn);

        // Clipboard clear simulation
        Toolkit.getDefaultToolkit().getSystemClipboard().addFlavorListener(e -> {
            if (clipboardClear.isSelected()) {
                new java.util.Timer().schedule(new java.util.TimerTask() {
                    @Override
                    public void run() {
                        StringSelection empty = new StringSelection("");
                        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(empty, null);
                    }
                }, 10000); // 10 seconds
            }
        });
    }

    private JPanel themedPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBackground(new Color(13, 17, 38));
        return panel;
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);
        return label;
    }

    private JComboBox<String> themedComboBox(String[] items) {
        JComboBox<String> box = new JComboBox<>(items);
        box.setBackground(Color.DARK_GRAY);
        box.setForeground(Color.BLACK);
        return box;
    }

    private JButton themedButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(new Color(30, 30, 60));
        button.setForeground(Color.BLACK);
        return button;
    }

    private void applyFontSize(String size) {
        int fontSize = switch (size) {
            case "Small" -> 12;
            case "Large" -> 20;
            default -> 16;
        };
        setFontRecursive(this, new Font("SansSerif", Font.PLAIN, fontSize));
    }

    private void setFontRecursive(Component comp, Font font) {
        comp.setFont(font);
        if (comp instanceof Container container) {
            for (Component child : container.getComponents()) {
                setFontRecursive(child, font);
            }
        }
    }

    private void applyTheme(String theme) {
        try {
            if (theme.equals("Nimbus")) {
                UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
            } else {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            }
            SwingUtilities.updateComponentTreeUI(SwingUtilities.getWindowAncestor(this));
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void loadSettings() {
        if (configFile.exists()) {
            try (FileInputStream in = new FileInputStream(configFile)) {
                settings.load(in);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void saveSettings() {
        try (FileOutputStream out = new FileOutputStream(configFile)) {
            settings.store(out, "Encrypted Vault Settings");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
