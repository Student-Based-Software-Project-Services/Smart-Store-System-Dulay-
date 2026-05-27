package frames;

import model.Product;
import model.User;
import repository.RepoManager;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class InventoryPanel extends JPanel {

    private User currentUser;
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField txtSearch;

    public InventoryPanel(User user) {
        this.currentUser = user;
        initComponents();
    }

    private void initComponents() {
        setBackground(new Color(241, 245, 249));
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel lblHeader = new JLabel("Inventory");
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblHeader.setForeground(new Color(30, 41, 59));
        lblHeader.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        JPanel topPanel = new JPanel(new BorderLayout(12, 0));
        topPanel.setOpaque(false);
        topPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));

        txtSearch = new JTextField();
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtSearch.setPreferredSize(new Dimension(260, 36));
        txtSearch.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(203, 213, 225), 1, true),
            BorderFactory.createEmptyBorder(4, 10, 4, 10)
        ));
        txtSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { loadData(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { loadData(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) {}
        });

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPanel.setOpaque(false);

        if (currentUser.getRole().equals("admin")) {
            JButton btnAdd = buildButton("Add Product", new Color(30, 41, 59));
            btnAdd.addActionListener(e -> showProductDialog(null));
            btnPanel.add(btnAdd);
        }

        topPanel.add(txtSearch, BorderLayout.WEST);
        topPanel.add(btnPanel, BorderLayout.EAST);

        String[] cols = {"ID", "Code", "Name", "Category", "Price", "Stock", "Low Stock Threshold", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(32);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(241, 245, 249));
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(new Color(219, 234, 254));
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(0).setWidth(0);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240), 1, true));

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        actionPanel.setOpaque(false);

        if (currentUser.getRole().equals("admin")) {
            JButton btnEdit = buildButton("Edit", new Color(59, 130, 246));
            JButton btnDelete = buildButton("Delete", new Color(239, 68, 68));
            btnEdit.addActionListener(e -> {
                int row = table.getSelectedRow();
                if (row < 0) { JOptionPane.showMessageDialog(this, "Select a product.", "Warning", JOptionPane.WARNING_MESSAGE); return; }
                int id = (int) tableModel.getValueAt(row, 0);
                showProductDialog(RepoManager.getInstance().getProductRepository().getProductById(id));
            });
            btnDelete.addActionListener(e -> {
                int row = table.getSelectedRow();
                if (row < 0) { JOptionPane.showMessageDialog(this, "Select a product.", "Warning", JOptionPane.WARNING_MESSAGE); return; }
                int id = (int) tableModel.getValueAt(row, 0);
                int confirm = JOptionPane.showConfirmDialog(this, "Delete this product?", "Confirm", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    RepoManager.getInstance().getProductRepository().deleteProduct(id);
                    loadData();
                }
            });
            actionPanel.add(btnEdit);
            actionPanel.add(btnDelete);
        }

        JPanel headerWrapper = new JPanel(new BorderLayout());
        headerWrapper.setOpaque(false);
        headerWrapper.add(lblHeader, BorderLayout.NORTH);
        headerWrapper.add(topPanel, BorderLayout.CENTER);

        add(headerWrapper, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(actionPanel, BorderLayout.SOUTH);

        loadData();
    }

    private JButton buildButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(110, 34));
        return btn;
    }

    private void loadData() {
        tableModel.setRowCount(0);
        String filter = txtSearch.getText().toLowerCase();
        List<Product> products = RepoManager.getInstance().getProductRepository().getAllProducts();
        for (Product p : products) {
            if (p.getName().toLowerCase().contains(filter) || p.getProductCode().toLowerCase().contains(filter) || p.getCategory().toLowerCase().contains(filter)) {
                String status = p.getStock() == 0 ? "Out of Stock" : p.getStock() <= p.getLowStockThreshold() ? "Low Stock" : "In Stock";
                tableModel.addRow(new Object[]{p.getId(), p.getProductCode(), p.getName(), p.getCategory(),
                    String.format("₱%.2f", p.getPrice()), p.getStock(), p.getLowStockThreshold(), status});
            }
        }
    }

    private void showProductDialog(Product existing) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), existing == null ? "Add Product" : "Edit Product", true);
        dialog.setSize(420, 380);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridLayout(7, 2, 10, 10));
        form.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

        JTextField txtCode = new JTextField(existing != null ? existing.getProductCode() : "");
        JTextField txtName = new JTextField(existing != null ? existing.getName() : "");
        JTextField txtCategory = new JTextField(existing != null ? existing.getCategory() : "");
        JTextField txtPrice = new JTextField(existing != null ? String.valueOf(existing.getPrice()) : "");
        JTextField txtStock = new JTextField(existing != null ? String.valueOf(existing.getStock()) : "");
        JTextField txtThreshold = new JTextField(existing != null ? String.valueOf(existing.getLowStockThreshold()) : "5");

        form.add(new JLabel("Product Code:")); form.add(txtCode);
        form.add(new JLabel("Name:")); form.add(txtName);
        form.add(new JLabel("Category:")); form.add(txtCategory);
        form.add(new JLabel("Price:")); form.add(txtPrice);
        form.add(new JLabel("Stock:")); form.add(txtStock);
        form.add(new JLabel("Low Stock Alert:")); form.add(txtThreshold);

        JButton btnSave = buildButton("Save", new Color(30, 41, 59));
        JButton btnCancel = buildButton("Cancel", new Color(100, 116, 139));

        btnSave.addActionListener(e -> {
            try {
                String code = txtCode.getText().trim();
                String name = txtName.getText().trim();
                String cat = txtCategory.getText().trim();
                double price = Double.parseDouble(txtPrice.getText().trim());
                int stock = Integer.parseInt(txtStock.getText().trim());
                int threshold = Integer.parseInt(txtThreshold.getText().trim());

                if (code.isEmpty() || name.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Code and Name are required.", "Warning", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                int excludeId = existing != null ? existing.getId() : 0;
                if (RepoManager.getInstance().getProductRepository().productCodeExists(code, excludeId)) {
                    JOptionPane.showMessageDialog(dialog, "Product code already exists.", "Warning", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                Product p = existing != null ? existing : new Product();
                p.setProductCode(code); p.setName(name); p.setCategory(cat);
                p.setPrice(price); p.setStock(stock); p.setLowStockThreshold(threshold);

                boolean success = existing == null
                    ? RepoManager.getInstance().getProductRepository().addProduct(p)
                    : RepoManager.getInstance().getProductRepository().updateProduct(p);

                if (success) { loadData(); dialog.dispose(); }
                else JOptionPane.showMessageDialog(dialog, "Operation failed.", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid number format.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        btnCancel.addActionListener(e -> dialog.dispose());

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        btnRow.add(btnCancel); btnRow.add(btnSave);

        dialog.add(form, BorderLayout.CENTER);
        dialog.add(btnRow, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
}