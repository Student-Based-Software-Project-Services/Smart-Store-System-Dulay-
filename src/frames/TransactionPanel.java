package frames;

import model.Product;
import model.Transaction;
import model.TransactionItem;
import model.User;
import repository.RepoManager;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class TransactionPanel extends JPanel {

    private User currentUser;
    private DefaultTableModel cartModel;
    private List<TransactionItem> cartItems = new ArrayList<>();
    private JTextField txtSearch;
    private JLabel lblTotal;
    private JTable cartTable;

    public TransactionPanel(User user) {
        this.currentUser = user;
        initComponents();
    }

    private void initComponents() {
        setBackground(new Color(241, 245, 249));
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel lblHeader = new JLabel("Transaction / POS");
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblHeader.setForeground(new Color(30, 41, 59));
        lblHeader.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        JPanel leftPanel = buildProductSearchPanel();
        JPanel rightPanel = buildCartPanel();

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        split.setDividerLocation(420);
        split.setDividerSize(8);
        split.setBorder(null);
        split.setOpaque(false);

        add(lblHeader, BorderLayout.NORTH);
        add(split, BorderLayout.CENTER);
    }

    private JPanel buildProductSearchPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240), 1, true),
            BorderFactory.createEmptyBorder(16, 16, 16, 16)
        ));

        JLabel lbl = new JLabel("Search Product");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lbl.setForeground(new Color(30, 41, 59));

        txtSearch = new JTextField();
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtSearch.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(203, 213, 225), 1, true),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        txtSearch.setPreferredSize(new Dimension(0, 36));

        String[] cols = {"Code", "Name", "Price", "Stock"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable productTable = new JTable(model);
        productTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        productTable.setRowHeight(30);
        productTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        productTable.getTableHeader().setBackground(new Color(241, 245, 249));
        productTable.setShowGrid(false);
        productTable.setSelectionBackground(new Color(219, 234, 254));

        loadProducts(model, "");

        txtSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { loadProducts(model, txtSearch.getText()); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { loadProducts(model, txtSearch.getText()); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) {}
        });

        JButton btnAdd = new JButton("Add to Cart");
        btnAdd.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnAdd.setBackground(new Color(30, 41, 59));
        btnAdd.setForeground(Color.WHITE);
        btnAdd.setFocusPainted(false);
        btnAdd.setBorderPainted(false);
        btnAdd.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnAdd.setPreferredSize(new Dimension(0, 38));
        btnAdd.addActionListener(e -> {
            int row = productTable.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Please select a product.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String code = (String) model.getValueAt(row, 0);
            Product product = RepoManager.getInstance().getProductRepository().getProductByCode(code);
            if (product == null || product.getStock() <= 0) {
                JOptionPane.showMessageDialog(this, "Product out of stock.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String input = JOptionPane.showInputDialog(this, "Enter quantity:", "1");
            if (input == null) return;
            try {
                int qty = Integer.parseInt(input.trim());
                if (qty <= 0) throw new NumberFormatException();
                if (qty > product.getStock()) {
                    JOptionPane.showMessageDialog(this, "Not enough stock. Available: " + product.getStock(), "Warning", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                addToCart(product, qty);
                loadProducts(model, txtSearch.getText());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid quantity.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel topPanel = new JPanel(new BorderLayout(0, 8));
        topPanel.setOpaque(false);
        topPanel.add(lbl, BorderLayout.NORTH);
        topPanel.add(txtSearch, BorderLayout.CENTER);
        topPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(productTable), BorderLayout.CENTER);
        panel.add(btnAdd, BorderLayout.SOUTH);

        return panel;
    }

    private void loadProducts(DefaultTableModel model, String filter) {
        model.setRowCount(0);
        List<Product> products = RepoManager.getInstance().getProductRepository().getAllProducts();
        for (Product p : products) {
            if (p.getName().toLowerCase().contains(filter.toLowerCase()) ||
                p.getProductCode().toLowerCase().contains(filter.toLowerCase())) {
                model.addRow(new Object[]{p.getProductCode(), p.getName(), String.format("₱%.2f", p.getPrice()), p.getStock()});
            }
        }
    }

    private JPanel buildCartPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240), 1, true),
            BorderFactory.createEmptyBorder(16, 16, 16, 16)
        ));

        JLabel lbl = new JLabel("Cart");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lbl.setForeground(new Color(30, 41, 59));
        lbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        String[] cols = {"Product", "Qty", "Unit Price", "Subtotal"};
        cartModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        cartTable = new JTable(cartModel);
        cartTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cartTable.setRowHeight(30);
        cartTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        cartTable.getTableHeader().setBackground(new Color(241, 245, 249));
        cartTable.setShowGrid(false);
        cartTable.setSelectionBackground(new Color(219, 234, 254));

        lblTotal = new JLabel("Total: ₱ 0.00");
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTotal.setForeground(new Color(30, 41, 59));
        lblTotal.setHorizontalAlignment(SwingConstants.RIGHT);

        JButton btnRemove = new JButton("Remove Item");
        btnRemove.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnRemove.setBackground(new Color(239, 68, 68));
        btnRemove.setForeground(Color.WHITE);
        btnRemove.setFocusPainted(false);
        btnRemove.setBorderPainted(false);
        btnRemove.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnRemove.addActionListener(e -> {
            int row = cartTable.getSelectedRow();
            if (row >= 0) {
                TransactionItem item = cartItems.get(row);
                Product p = RepoManager.getInstance().getProductRepository().getProductById(item.getProductId());
                if (p != null) {
                    p.setStock(p.getStock() + item.getQuantity());
                    RepoManager.getInstance().getProductRepository().updateStock(p.getId(), p.getStock());
                }
                cartItems.remove(row);
                cartModel.removeRow(row);
                updateTotal();
            }
        });

        JButton btnCheckout = new JButton("Checkout");
        btnCheckout.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnCheckout.setBackground(new Color(16, 185, 129));
        btnCheckout.setForeground(Color.WHITE);
        btnCheckout.setFocusPainted(false);
        btnCheckout.setBorderPainted(false);
        btnCheckout.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnCheckout.setPreferredSize(new Dimension(0, 42));
        btnCheckout.addActionListener(e -> doCheckout());

        JButton btnClear = new JButton("Clear Cart");
        btnClear.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnClear.setBackground(new Color(100, 116, 139));
        btnClear.setForeground(Color.WHITE);
        btnClear.setFocusPainted(false);
        btnClear.setBorderPainted(false);
        btnClear.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnClear.addActionListener(e -> {
            for (TransactionItem item : cartItems) {
                Product p = RepoManager.getInstance().getProductRepository().getProductById(item.getProductId());
                if (p != null) {
                    p.setStock(p.getStock() + item.getQuantity());
                    RepoManager.getInstance().getProductRepository().updateStock(p.getId(), p.getStock());
                }
            }
            cartItems.clear();
            cartModel.setRowCount(0);
            updateTotal();
        });

        JPanel btnRow = new JPanel(new GridLayout(1, 2, 10, 0));
        btnRow.setOpaque(false);
        btnRow.add(btnRemove);
        btnRow.add(btnClear);

        JPanel bottomPanel = new JPanel(new BorderLayout(0, 10));
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        bottomPanel.add(lblTotal, BorderLayout.NORTH);
        bottomPanel.add(btnRow, BorderLayout.CENTER);
        bottomPanel.add(btnCheckout, BorderLayout.SOUTH);

        panel.add(lbl, BorderLayout.NORTH);
        panel.add(new JScrollPane(cartTable), BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void addToCart(Product product, int qty) {
        for (TransactionItem item : cartItems) {
            if (item.getProductId() == product.getId()) {
                int newQty = item.getQuantity() + qty;
                if (newQty > product.getStock() + item.getQuantity()) {
                    JOptionPane.showMessageDialog(this, "Not enough stock.", "Warning", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                item.setQuantity(newQty);
                refreshCart();
                updateTotal();
                return;
            }
        }
        cartItems.add(new TransactionItem(product.getId(), product.getName(), qty, product.getPrice()));
        product.setStock(product.getStock() - qty);
        RepoManager.getInstance().getProductRepository().updateStock(product.getId(), product.getStock());
        refreshCart();
        updateTotal();
    }

    private void refreshCart() {
        cartModel.setRowCount(0);
        for (TransactionItem item : cartItems) {
            cartModel.addRow(new Object[]{
                item.getProductName(),
                item.getQuantity(),
                String.format("₱%.2f", item.getUnitPrice()),
                String.format("₱%.2f", item.getSubtotal())
            });
        }
    }

    private void updateTotal() {
        double total = cartItems.stream().mapToDouble(TransactionItem::getSubtotal).sum();
        lblTotal.setText(String.format("Total: ₱ %,.2f", total));
    }

    private void doCheckout() {
        if (cartItems.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Cart is empty.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        double total = cartItems.stream().mapToDouble(TransactionItem::getSubtotal).sum();
        String input = JOptionPane.showInputDialog(this, String.format("Total: ₱%.2f\nEnter amount tendered:", total));
        if (input == null) return;
        try {
            double tendered = Double.parseDouble(input.trim());
            if (tendered < total) {
                JOptionPane.showMessageDialog(this, "Insufficient amount.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            double change = tendered - total;

            Transaction transaction = new Transaction();
            transaction.setTransactionCode(RepoManager.getInstance().getTransactionRepository().generateTransactionCode());
            transaction.setCashierId(currentUser.getId());
            transaction.setTotalAmount(total);
            transaction.setAmountTendered(tendered);
            transaction.setChangeAmount(change);
            transaction.setItems(new ArrayList<>(cartItems));

            boolean saved = RepoManager.getInstance().getTransactionRepository().saveTransaction(transaction);
            if (saved) {
                JOptionPane.showMessageDialog(this,
                    String.format("Transaction successful!\nCode: %s\nTotal: ₱%.2f\nTendered: ₱%.2f\nChange: ₱%.2f",
                        transaction.getTransactionCode(), total, tendered, change),
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                cartItems.clear();
                cartModel.setRowCount(0);
                updateTotal();
                loadProducts(new DefaultTableModel(), "");
            } else {
                JOptionPane.showMessageDialog(this, "Transaction failed. Please try again.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid amount.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}