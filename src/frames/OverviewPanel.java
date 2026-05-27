package frames;

import model.User;
import repository.RepoManager;
import javax.swing.*;
import java.awt.*;

public class OverviewPanel extends JPanel {

    private final User currentUser;

    public OverviewPanel(User user) {
        this.currentUser = user;
        initComponents();
    }

    private void initComponents() {
        setBackground(new Color(241, 245, 249));
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel lblHeader = new JLabel("Overview");
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblHeader.setForeground(new Color(30, 41, 59));
        lblHeader.setBorder(BorderFactory.createEmptyBorder(0, 0, 24, 0));

        double totalSales = RepoManager.getInstance().getTransactionRepository().getTotalSales();
        int totalTransactions = RepoManager.getInstance().getTransactionRepository().getTotalTransactions();
        int totalProducts = RepoManager.getInstance().getProductRepository().getTotalProducts();
        int totalStock = RepoManager.getInstance().getProductRepository().getTotalStock();

        JPanel cardsPanel = new JPanel(new GridLayout(1, 4, 20, 0));
        cardsPanel.setOpaque(false);

        cardsPanel.add(createCard("Total Sales", String.format("₱ %,.2f", totalSales), new Color(16, 185, 129)));
        cardsPanel.add(createCard("Transactions", String.valueOf(totalTransactions), new Color(59, 130, 246)));
        cardsPanel.add(createCard("Total Products", String.valueOf(totalProducts), new Color(139, 92, 246)));
        cardsPanel.add(createCard("Total Stock", String.valueOf(totalStock), new Color(245, 158, 11)));

        JPanel lowStockPanel = buildLowStockPanel();

        JPanel centerPanel = new JPanel();
        centerPanel.setOpaque(false);
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.add(cardsPanel);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 28)));
        centerPanel.add(lowStockPanel);

        add(lblHeader, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
    }

    private JPanel createCard(String title, String value, Color accent) {
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240), 1, true),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JPanel accentBar = new JPanel();
        accentBar.setBackground(accent);
        accentBar.setPreferredSize(new Dimension(Integer.MAX_VALUE, 4));
        accentBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 4));

        JLabel lblValue = new JLabel(value);
        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblValue.setForeground(new Color(30, 41, 59));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblTitle.setForeground(new Color(100, 116, 139));

        card.add(accentBar);
        card.add(Box.createRigidArea(new Dimension(0, 14)));
        card.add(lblValue);
        card.add(Box.createRigidArea(new Dimension(0, 4)));
        card.add(lblTitle);

        return card;
    }

    private JPanel buildLowStockPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240), 1, true),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JLabel lblTitle = new JLabel("Low Stock Alerts");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(new Color(30, 41, 59));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));

        String[] cols = {"Product Code", "Product Name", "Category", "Current Stock", "Threshold"};
        java.util.List<model.Product> products = RepoManager.getInstance().getProductRepository().getAllProducts();
        java.util.List<Object[]> lowStock = new java.util.ArrayList<>();
        for (model.Product p : products) {
            if (p.getStock() <= p.getLowStockThreshold()) {
                lowStock.add(new Object[]{p.getProductCode(), p.getName(), p.getCategory(), p.getStock(), p.getLowStockThreshold()});
            }
        }

        Object[][] data = lowStock.toArray(new Object[0][]);
        javax.swing.table.DefaultTableModel model = new javax.swing.table.DefaultTableModel(data, cols) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(32);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(241, 245, 249));
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(new Color(219, 234, 254));

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());

        if (lowStock.isEmpty()) {
            JLabel lbl = new JLabel("No low stock alerts. All products are well stocked.", SwingConstants.CENTER);
            lbl.setFont(new Font("Segoe UI", Font.ITALIC, 13));
            lbl.setForeground(new Color(100, 116, 139));
            panel.add(lblTitle, BorderLayout.NORTH);
            panel.add(lbl, BorderLayout.CENTER);
        } else {
            panel.add(lblTitle, BorderLayout.NORTH);
            panel.add(scroll, BorderLayout.CENTER);
        }

        return panel;
    }
}