package frames;

import model.User;
import repository.RepoManager;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class UsersPanel extends JPanel {

    private User currentUser;
    private DefaultTableModel tableModel;
    private JTable table;

    public UsersPanel(User user) {
        this.currentUser = user;
        initComponents();
    }

    private void initComponents() {
        setBackground(new Color(241, 245, 249));
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel lblHeader = new JLabel("Manage Users");
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblHeader.setForeground(new Color(30, 41, 59));
        lblHeader.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        topPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));

        JButton btnAdd = buildButton("Add User", new Color(30, 41, 59));
        btnAdd.addActionListener(e -> showUserDialog(null));
        topPanel.add(btnAdd, BorderLayout.EAST);

        String[] cols = {"ID", "Username", "Full Name", "Role", "Status"};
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

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        actionPanel.setOpaque(false);

        JButton btnEdit = buildButton("Edit", new Color(59, 130, 246));
        JButton btnDelete = buildButton("Deactivate", new Color(239, 68, 68));

        btnEdit.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Select a user.", "Warning", JOptionPane.WARNING_MESSAGE); return; }
            int id = (int) tableModel.getValueAt(row, 0);
            List<User> users = RepoManager.getInstance().getUserRepository().getAllUsers();
            users.stream().filter(u -> u.getId() == id).findFirst().ifPresent(u -> showUserDialog(u));
        });

        btnDelete.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Select a user.", "Warning", JOptionPane.WARNING_MESSAGE); return; }
            int id = (int) tableModel.getValueAt(row, 0);
            if (id == currentUser.getId()) { JOptionPane.showMessageDialog(this, "Cannot deactivate your own account.", "Warning", JOptionPane.WARNING_MESSAGE); return; }
            int confirm = JOptionPane.showConfirmDialog(this, "Deactivate this user?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                RepoManager.getInstance().getUserRepository().deleteUser(id);
                loadData();
            }
        });

        actionPanel.add(btnEdit);
        actionPanel.add(btnDelete);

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
        btn.setPreferredSize(new Dimension(120, 34));
        return btn;
    }

    private void loadData() {
        tableModel.setRowCount(0);
        List<User> users = RepoManager.getInstance().getUserRepository().getAllUsers();
        for (User u : users) {
            tableModel.addRow(new Object[]{u.getId(), u.getUsername(), u.getFullName(),
                u.getRole().substring(0, 1).toUpperCase() + u.getRole().substring(1),
                u.isActive() ? "Active" : "Inactive"});
        }
    }

    private void showUserDialog(User existing) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), existing == null ? "Add User" : "Edit User", true);
        dialog.setSize(400, 360);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridLayout(6, 2, 10, 10));
        form.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

        JTextField txtUsername = new JTextField(existing != null ? existing.getUsername() : "");
        JPasswordField txtPassword = new JPasswordField();
        JTextField txtFullName = new JTextField(existing != null ? existing.getFullName() : "");
        String[] roles = {"admin", "cashier"};
        JComboBox<String> cmbRole = new JComboBox<>(roles);
        if (existing != null) cmbRole.setSelectedItem(existing.getRole());
        JCheckBox chkActive = new JCheckBox("Active", existing == null || existing.isActive());

        form.add(new JLabel("Username:")); form.add(txtUsername);
        form.add(new JLabel("Password" + (existing != null ? " (leave blank):" : ":"))); form.add(txtPassword);
        form.add(new JLabel("Full Name:")); form.add(txtFullName);
        form.add(new JLabel("Role:")); form.add(cmbRole);
        form.add(new JLabel("Status:")); form.add(chkActive);

        JButton btnSave = buildButton("Save", new Color(30, 41, 59));
        JButton btnCancel = buildButton("Cancel", new Color(100, 116, 139));

        btnSave.addActionListener(e -> {
            String uname = txtUsername.getText().trim();
            String pwd = new String(txtPassword.getPassword()).trim();
            String fname = txtFullName.getText().trim();
            String role = (String) cmbRole.getSelectedItem();

            if (uname.isEmpty() || fname.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Username and Full Name are required.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (existing == null && pwd.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Password is required.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int excludeId = existing != null ? existing.getId() : 0;
            if (RepoManager.getInstance().getUserRepository().usernameExists(uname, excludeId)) {
                JOptionPane.showMessageDialog(dialog, "Username already exists.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }

            boolean success;
            if (existing == null) {
                User u = new User(0, uname, pwd, fname, role, true);
                success = RepoManager.getInstance().getUserRepository().addUser(u);
            } else {
                existing.setUsername(uname);
                existing.setFullName(fname);
                existing.setRole(role);
                existing.setActive(chkActive.isSelected());
                if (!pwd.isEmpty()) {
                    existing.setPassword(pwd);
                    success = RepoManager.getInstance().getUserRepository().updateUserWithPassword(existing);
                } else {
                    success = RepoManager.getInstance().getUserRepository().updateUser(existing);
                }
            }

            if (success) { loadData(); dialog.dispose(); }
            else JOptionPane.showMessageDialog(dialog, "Operation failed.", "Error", JOptionPane.ERROR_MESSAGE);
        });
        btnCancel.addActionListener(e -> dialog.dispose());

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        btnRow.add(btnCancel); btnRow.add(btnSave);

        dialog.add(form, BorderLayout.CENTER);
        dialog.add(btnRow, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
}