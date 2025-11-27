import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.text.JTextComponent;

public class ReminderPanel extends JPanel {
    private JTextField titleField;
    private JTextArea noteArea;
    private JComboBox<String> categoryBox;
    private JComboBox<String> repeatBox;
    private JButton addButton, clearButton, viewButton;
    private DefaultListModel<String> reminderListModel;
    private JList<String> reminderList;
    private JSpinner dateSpinner, timeSpinner;
    private boolean isDarkMode = true;

    private JPanel centerPanel, buttonPanel, headerPanel;
    private JButton themeToggle;

    public ReminderPanel() {
        setLayout(new BorderLayout(10, 10));

        // Header panel with gradient

        headerPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                Color start = new Color(40, 60, 90);
                Color end = new Color(10, 20, 40);
                GradientPaint gp = new GradientPaint(0, 0, start, getWidth(), getHeight(), end);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                super.paintComponent(g);
            }
        };
        headerPanel.setLayout(new BorderLayout());
        headerPanel.setPreferredSize(new Dimension(80, 60));
        headerPanel.setBackground(new Color(30, 40, 60));
        JLabel heading = new JLabel("Add New Reminder", SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 20));
        heading.setForeground(Color.WHITE);
        headerPanel.add(heading, BorderLayout.CENTER);

        add(headerPanel, BorderLayout.NORTH);

        centerPanel = new JPanel(new GridLayout(7, 2, 10, 10));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        centerPanel.setBackground(new Color(10, 20, 40));

        titleField = themedTextField();
        categoryBox = themedComboBox(new String[]{"Assignment", "Exam", "Fee", "Custom"});
        repeatBox = themedComboBox(new String[]{"None", "Daily", "Weekly"});
        dateSpinner = themedSpinner("dd/MM/yyyy");
        timeSpinner = themedSpinner("HH:mm");
        noteArea = themedTextArea();

        centerPanel.add(themedLabel("Title:"));
        centerPanel.add(titleField);
        centerPanel.add(themedLabel("Category:"));
        centerPanel.add(categoryBox);
        centerPanel.add(themedLabel("Repeat:"));
        centerPanel.add(repeatBox);
        centerPanel.add(themedLabel("Date:"));
        centerPanel.add(dateSpinner);
        centerPanel.add(themedLabel("Time:"));
        centerPanel.add(timeSpinner);
        centerPanel.add(themedLabel("Notes:"));
        centerPanel.add(new JScrollPane(noteArea));

        add(centerPanel, BorderLayout.CENTER);

        buttonPanel = new JPanel();
        buttonPanel.setBackground(new Color(10, 20, 40));

        addButton = themedButton("Add Reminder");
        clearButton = themedButton("Clear");
        viewButton = themedButton("View All");

        addButton.addActionListener(e -> addReminder());
        clearButton.addActionListener(e -> clearFields());
        viewButton.addActionListener(e -> showReminders());

        buttonPanel.add(addButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(viewButton);

        add(buttonPanel, BorderLayout.SOUTH);

        reminderListModel = new DefaultListModel<>();
        reminderList = new JList<>(reminderListModel);
        reminderList.setFont(new Font("Monospaced", Font.PLAIN, 14));
    }

    private JLabel themedLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);
        return label;
    }

    private JTextField themedTextField() {
    JTextField field = new JTextField();
    field.setBackground(new Color(30, 40, 60));  
    field.setForeground(Color.WHITE);             
    field.setCaretColor(Color.WHITE);             
    field.setFont(new Font("Segoe UI", Font.PLAIN, 18));
    field.setBorder(BorderFactory.createLineBorder(Color.WHITE));
    return field;
}

    private JTextArea themedTextArea() {
        JTextArea area = new JTextArea(3, 20);
        area.setBackground(new Color(30, 40, 60));
        area.setForeground(Color.BLACK);
        return area;
    }

    private JComboBox<String> themedComboBox(String[] items) {
        JComboBox<String> box = new JComboBox<>(items);
        box.setBackground(new Color(30, 40, 60));
        box.setForeground(Color.WHITE);
        return box;
    }

    private JSpinner themedSpinner(String format) {
        JSpinner spinner = new JSpinner(new SpinnerDateModel());
        spinner.setEditor(new JSpinner.DateEditor(spinner, format));
        spinner.setBackground(new Color(30, 40, 60));
        spinner.setForeground(Color.WHITE);
        return spinner;
    }

    private JButton themedButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(new Color(20, 50, 80));
        button.setForeground(Color.BLACK);
        return button;
    }

    private void addReminder() {
        String title = titleField.getText().trim();
        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Title cannot be empty!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String reminder = String.format(
            title,
            categoryBox.getSelectedItem(),
            new SimpleDateFormat("dd/MM/yyyy").format(dateSpinner.getValue()),
            new SimpleDateFormat("HH:mm").format(timeSpinner.getValue()),
            repeatBox.getSelectedItem(),
            noteArea.getText()
        );

        reminderListModel.addElement(reminder);
        JOptionPane.showMessageDialog(this, "Reminder added successfully!");
        clearFields();
    }

    private void clearFields() {
        titleField.setText("");
        noteArea.setText("");
        categoryBox.setSelectedIndex(0);
        repeatBox.setSelectedIndex(0);
        dateSpinner.setValue(new Date());
        timeSpinner.setValue(new Date());
    }

    private void showReminders() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "All Reminders", true);
        dialog.setSize(500, 400);
        dialog.add(new JScrollPane(reminderList));
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Reminder Panel Preview");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(700, 600);
            frame.setLocationRelativeTo(null);
            frame.add(new ReminderPanel());
            frame.setVisible(true);
        });
    }
}
