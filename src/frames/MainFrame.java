package frames;

import model.User;
import javax.swing.*;
import java.awt.*;

public class MainFrame extends javax.swing.JFrame {

    private User currentUser;
    private JPanel panelSidebar;
    private JPanel panelContent;
    private JLabel lblUserName;
    private JLabel lblUserRole;
    private JButton btnOverview;
    private JButton btnTransaction;
    private JButton btnInventory;
    private JButton btnUsers;
    private JButton btnReports;
    private JButton btnLogout;
    private JButton activeButton;

    public MainFrame(User user) {
        this.currentUser = user;
        initComponents();
        setLocationRelativeTo(null);
        showPanel("overview");
    }

    private void initComponents() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setTitle("Smart Store System");
        setSize(1100, 680);
        setLayout(new BorderLayout());

        panelSidebar = new JPanel();
        panelSidebar.setBackground(new Color(30, 41, 59));
        panelSidebar.setPreferredSize(new Dimension(210, getHeight()));
        panelSidebar.setLayout(new BoxLayout(panelSidebar, BoxLayout.Y_AXIS));

        JPanel panelBrand = new JPanel();
        panelBrand.setBackground(new Color(15, 23, 42));
        panelBrand.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        panelBrand.setPreferredSize(new Dimension(210, 80));
        panelBrand.setLayout(new BoxLayout(panelBrand, BoxLayout.Y_AXIS));
        panelBrand.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JLabel lblBrand = new JLabel("SmartStore");
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblBrand.setForeground(Color.WHITE);

        JLabel lblBrandSub = new JLabel("Management System");
        lblBrandSub.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lblBrandSub.setForeground(new Color(148, 163, 184));

        panelBrand.add(lblBrand);
        panelBrand.add(lblBrandSub);

        JPanel panelUser = new JPanel();
        panelUser.setBackground(new Color(30, 41, 59));
        panelUser.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        panelUser.setLayout(new BoxLayout(panelUser, BoxLayout.Y_AXIS));
        panelUser.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        lblUserName = new JLabel(currentUser.getFullName());
        lblUserName.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblUserName.setForeground(Color.WHITE);

        lblUserRole = new JLabel(currentUser.getRole().substring(0, 1).toUpperCase() + currentUser.getRole().substring(1));
        lblUserRole.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblUserRole.setForeground(new Color(148, 163, 184));

        panelUser.add(lblUserName);
        panelUser.add(lblUserRole);

        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(51, 65, 85));
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));

        btnOverview = createNavButton("  Overview", "overview");
        btnTransaction = createNavButton("  Transaction", "transaction");
        btnInventory = createNavButton("  Inventory", "inventory");
        btnReports = createNavButton("  Reports", "reports");

        panelSidebar.add(panelBrand);
        panelSidebar.add(panelUser);
        panelSidebar.add(sep);
        panelSidebar.add(Box.createRigidArea(new Dimension(0, 8)));
        panelSidebar.add(btnOverview);
        panelSidebar.add(btnTransaction);
        panelSidebar.add(btnInventory);
        panelSidebar.add(btnReports);

        if (currentUser.getRole().equals("admin")) {
            btnUsers = createNavButton("  Manage Users", "users");
            panelSidebar.add(btnUsers);
        }

        panelSidebar.add(Box.createVerticalGlue());

        btnLogout = new JButton("  Logout");
        btnLogout.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btnLogout.setBackground(new Color(30, 41, 59));
        btnLogout.setForeground(new Color(248, 113, 113));
        btnLogout.setBorderPainted(false);
        btnLogout.setFocusPainted(false);
        btnLogout.setHorizontalAlignment(SwingConstants.LEFT);
        btnLogout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btnLogout.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnLogout.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
                new LoginFrame().setVisible(true);
            }
        });

        panelSidebar.add(btnLogout);
        panelSidebar.add(Box.createRigidArea(new Dimension(0, 12)));

        panelContent = new JPanel(new BorderLayout());
        panelContent.setBackground(new Color(241, 245, 249));

        add(panelSidebar, BorderLayout.WEST);
        add(panelContent, BorderLayout.CENTER);
    }

    private JButton createNavButton(String text, String panel) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setBackground(new Color(30, 41, 59));
        btn.setForeground(new Color(203, 213, 225));
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> showPanel(panel));
        return btn;
    }

    private void setActiveButton(JButton btn) {
        JButton[] navBtns = {btnOverview, btnTransaction, btnInventory, btnReports, btnUsers};
        for (JButton b : navBtns) {
            if (b != null) {
                b.setBackground(new Color(30, 41, 59));
                b.setForeground(new Color(203, 213, 225));
            }
        }
        btn.setBackground(new Color(51, 65, 85));
        btn.setForeground(Color.WHITE);
        activeButton = btn;
    }

    public void showPanel(String panel) {
        panelContent.removeAll();
        JPanel content;
        switch (panel) {
            case "overview":
                content = new OverviewPanel(currentUser);
                setActiveButton(btnOverview);
                break;
            case "transaction":
                content = new TransactionPanel(currentUser);
                setActiveButton(btnTransaction);
                break;
            case "inventory":
                content = new InventoryPanel(currentUser);
                setActiveButton(btnInventory);
                break;
            case "reports":
                content = new ReportsPanel(currentUser);
                setActiveButton(btnReports);
                break;
            case "users":
                content = new UsersPanel(currentUser);
                if (btnUsers != null) setActiveButton(btnUsers);
                break;
            default:
                content = new OverviewPanel(currentUser);
                setActiveButton(btnOverview);
        }
        panelContent.add(content, BorderLayout.CENTER);
        panelContent.revalidate();
        panelContent.repaint();
    }
}