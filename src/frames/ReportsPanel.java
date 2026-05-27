package frames;

import model.Transaction;
import model.TransactionItem;
import model.User;
import repository.RepoManager;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.List;

public class ReportsPanel extends JPanel {

    private User currentUser;
    private DefaultTableModel tableModel;
    private JTable table;

    public ReportsPanel(User user) {
        this.currentUser = user;
        initComponents();
    }

    private void initComponents() {
        setBackground(new Color(241, 245, 249));
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel lblHeader = new JLabel("Transaction Reports");
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblHeader.setForeground(new Color(30, 41, 59));
        lblHeader.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        String[] cols = {"ID", "Transaction Code", "Cashier", "Total", "Tendered", "Change", "Date"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(32);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(241, 245, 249));
        table.setShowGrid(false);
        table.setSelectionBackground(new Color(219, 234, 254));
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(0).setWidth(0);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240), 1, true));

        JButton btnViewItems = new JButton("View Items");
        btnViewItems.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnViewItems.setBackground(new Color(30, 41, 59));
        btnViewItems.setForeground(Color.WHITE);
        btnViewItems.setFocusPainted(false);
        btnViewItems.setBorderPainted(false);
        btnViewItems.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnViewItems.setPreferredSize(new Dimension(120, 34));
        btnViewItems.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Select a transaction.", "Warning", JOptionPane.WARNING_MESSAGE); return; }
            int id = (int) tableModel.getValueAt(row, 0);
            showTransactionItems(id, (String) tableModel.getValueAt(row, 1));
        });

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        actionPanel.setOpaque(false);
        actionPanel.add(btnViewItems);

        add(lblHeader, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(actionPanel, BorderLayout.SOUTH);

        loadData();
    }

    private void loadData() {
        tableModel.setRowCount(0);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        List<Transaction> transactions = RepoManager.getInstance().getTransactionRepository().getAllTransactions();
        for (Transaction t : transactions) {
            tableModel.addRow(new Object[]{
                t.getId(), t.getTransactionCode(), t.getCashierName(),
                String.format("₱%.2f", t.getTotalAmount()),
                String.format("₱%.2f", t.getAmountTendered()),
                String.format("₱%.2f", t.getChangeAmount()),
                sdf.format(t.getTransactionDate())
            });
        }
    }

    private void showTransactionItems(int transactionId, String txCode) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Items - " + txCode, true);
        dialog.setSize(500, 340);
        dialog.setLocationRelativeTo(this);

        String[] cols = {"Product", "Quantity", "Unit Price", "Subtotal"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        List<TransactionItem> items = RepoManager.getInstance().getTransactionRepository().getItemsByTransactionId(transactionId);
        for (TransactionItem item : items) {
            model.addRow(new Object[]{
                item.getProductName(), item.getQuantity(),
                String.format("₱%.2f", item.getUnitPrice()),
                String.format("₱%.2f", item.getSubtotal())
            });
        }

        JTable itemTable = new JTable(model);
        itemTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        itemTable.setRowHeight(30);
        itemTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        itemTable.setShowGrid(false);

        dialog.add(new JScrollPane(itemTable), BorderLayout.CENTER);

        JButton btnClose = new JButton("Close");
        btnClose.addActionListener(e -> dialog.dispose());
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        btnPanel.add(btnClose);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
}