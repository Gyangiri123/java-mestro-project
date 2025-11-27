import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.datatransfer.*;
import java.awt.event.*;
import java.util.*;

class VaultPanel extends JPanel {
    private JTable entryTable;
    private DefaultTableModel tableModel;

    public VaultPanel() {
        setLayout(new BorderLayout());
        setBackground(Color.BLACK); 

        String[] columns = {"Title", "Username", "Password", "Notes"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        entryTable = new JTable(tableModel);
        entryTable.setRowHeight(25);
        entryTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        entryTable.setBackground(new Color(13, 17, 38));
        entryTable.setForeground(new Color(245, 245, 245));
        entryTable.setSelectionBackground(new Color(72, 61, 139));
        entryTable.setSelectionForeground(Color.BLACK);

        JTableHeader header = entryTable.getTableHeader();
        header.setBackground(new Color(24, 28, 58));
        header.setForeground(Color.BLACK);
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JButton addButton = createStyledButton("Add Entry");
        JButton editButton = createStyledButton("Edit");
        JButton deleteButton = createStyledButton("Delete");
        JButton copyButton = createStyledButton("Copy Password");
        JButton exportButton = createStyledButton("Export to PDF");

        addButton.addActionListener(e -> showEntryDialog(null));
        editButton.addActionListener(e -> editSelectedEntry());
        deleteButton.addActionListener(e -> deleteSelectedEntry());
        copyButton.addActionListener(e -> copyPasswordToClipboard());
        exportButton.addActionListener(e -> exportToPDF());

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(new Color(20, 20, 50)); 
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(copyButton);
        buttonPanel.add(exportButton);

        tableModel.addRow(new Object[]{"Facebook", "user123", "*******", "Social media account"});
        tableModel.addRow(new Object[]{"Gmail", "example@gmail.com", "********", "Primary email"});

        JScrollPane scrollPane = new JScrollPane(entryTable);
        scrollPane.getViewport().setBackground(new Color(13, 17, 38));

        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setPreferredSize(new Dimension(150, 45));
        button.setFocusPainted(false);
        button.setBackground(new Color(240, 248, 255));
        button.setForeground(Color.BLACK);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBorder(BorderFactory.createLineBorder(new Color(75, 0, 130), 2));
        return button;
    }

    private void copyPasswordToClipboard() {
        int row = entryTable.getSelectedRow();
        if (row >= 0) {
            String password = (String) tableModel.getValueAt(row, 2);
            Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
            clipboard.setContents(new StringSelection(password), null);

            javax.swing.Timer timer = new javax.swing.Timer(10000, e -> clipboard.setContents(new StringSelection(""), null));
            timer.setRepeats(false);
            timer.start();

            JOptionPane.showMessageDialog(this, "Password copied. Will clear in 10 seconds.");
        }
    }

    private void exportToPDF() {
        JOptionPane.showMessageDialog(this, "PDF export would be implemented here");
    }

    private void showEntryDialog(Object[] data) {
        JDialog dialog = new JDialog();
        dialog.setTitle(data == null ? "Add New Entry" : "Edit Entry");
        dialog.setSize(400, 350);
        dialog.setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setBackground(new Color(13, 17, 38));

        JTextField titleField = new JTextField();
        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JTextArea notesArea = new JTextArea(3, 20);
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);

        if (data != null) {
            titleField.setText((String) data[0]);
            usernameField.setText((String) data[1]);
            passwordField.setText((String) data[2]);
            notesArea.setText((String) data[3]);
        }

        panel.add(createLabel("Title:"));
        panel.add(titleField);
        panel.add(createLabel("Username:"));
        panel.add(usernameField);
        panel.add(createLabel("Password:"));
        panel.add(passwordField);
        panel.add(createLabel("Notes:"));
        panel.add(new JScrollPane(notesArea));

        JButton saveButton = createStyledButton("Save");
        saveButton.addActionListener(e -> {
            String title = titleField.getText();
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());
            String notes = notesArea.getText();

            if (title.isEmpty() || username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please fill all required fields.");
                return;
            }

            if (data != null) {
                int selectedRow = entryTable.getSelectedRow();
                tableModel.setValueAt(title, selectedRow, 0);
                tableModel.setValueAt(username, selectedRow, 1);
                tableModel.setValueAt(password, selectedRow, 2);
                tableModel.setValueAt(notes, selectedRow, 3);
            } else {
                tableModel.addRow(new Object[]{title, username, password, notes});
            }
            dialog.dispose();
        });

        dialog.add(panel, BorderLayout.CENTER);
        dialog.add(saveButton, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void editSelectedEntry() {
        int selectedRow = entryTable.getSelectedRow();
        if (selectedRow >= 0) {
            Object[] rowData = new Object[4];
            for (int i = 0; i < 4; i++) {
                rowData[i] = tableModel.getValueAt(selectedRow, i);
            }
            showEntryDialog(rowData);
        } else {
            JOptionPane.showMessageDialog(this, "Please select a row to edit.");
        }
    }

    private void deleteSelectedEntry() {
        int selectedRow = entryTable.getSelectedRow();
        if (selectedRow >= 0) {
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this entry?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                tableModel.removeRow(selectedRow);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a row to delete.");
        }
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return label;
    }
}
