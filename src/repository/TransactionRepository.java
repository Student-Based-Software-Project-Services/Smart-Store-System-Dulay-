package repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Transaction;
import model.TransactionItem;

public class TransactionRepository {

    private Connection conn;

    public TransactionRepository(Connection conn) {
        this.conn = conn;
    }

    public boolean saveTransaction(Transaction transaction) {
        String txSql = "INSERT INTO transactions (transaction_code, cashier_id, total_amount, amount_tendered, change_amount) VALUES (?, ?, ?, ?, ?)";
        String itemSql = "INSERT INTO transaction_items (transaction_id, product_id, quantity, unit_price, subtotal) VALUES (?, ?, ?, ?, ?)";
        try {
            conn.setAutoCommit(false);
            int txId;
            try (PreparedStatement ps = conn.prepareStatement(txSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, transaction.getTransactionCode());
                ps.setInt(2, transaction.getCashierId());
                ps.setDouble(3, transaction.getTotalAmount());
                ps.setDouble(4, transaction.getAmountTendered());
                ps.setDouble(5, transaction.getChangeAmount());
                ps.executeUpdate();
                ResultSet rs = ps.getGeneratedKeys();
                rs.next();
                txId = rs.getInt(1);
            }
            try (PreparedStatement ps = conn.prepareStatement(itemSql)) {
                for (TransactionItem item : transaction.getItems()) {
                    ps.setInt(1, txId);
                    ps.setInt(2, item.getProductId());
                    ps.setInt(3, item.getQuantity());
                    ps.setDouble(4, item.getUnitPrice());
                    ps.setDouble(5, item.getSubtotal());
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            conn.commit();
            conn.setAutoCommit(true);
            return true;
        } catch (SQLException e) {
            try { conn.rollback(); conn.setAutoCommit(true); } catch (SQLException ex) { ex.printStackTrace(); }
            e.printStackTrace();
        }
        return false;
    }

    public List<Transaction> getAllTransactions() {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT t.*, u.full_name as cashier_name FROM transactions t JOIN users u ON t.cashier_id = u.id ORDER BY t.transaction_date DESC";
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Transaction t = new Transaction();
                t.setId(rs.getInt("id"));
                t.setTransactionCode(rs.getString("transaction_code"));
                t.setCashierId(rs.getInt("cashier_id"));
                t.setCashierName(rs.getString("cashier_name"));
                t.setTotalAmount(rs.getDouble("total_amount"));
                t.setAmountTendered(rs.getDouble("amount_tendered"));
                t.setChangeAmount(rs.getDouble("change_amount"));
                t.setTransactionDate(rs.getTimestamp("transaction_date"));
                list.add(t);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<TransactionItem> getItemsByTransactionId(int transactionId) {
        List<TransactionItem> list = new ArrayList<>();
        String sql = "SELECT ti.*, p.name as product_name FROM transaction_items ti JOIN products p ON ti.product_id = p.id WHERE ti.transaction_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, transactionId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                TransactionItem item = new TransactionItem();
                item.setId(rs.getInt("id"));
                item.setTransactionId(rs.getInt("transaction_id"));
                item.setProductId(rs.getInt("product_id"));
                item.setProductName(rs.getString("product_name"));
                item.setQuantity(rs.getInt("quantity"));
                item.setUnitPrice(rs.getDouble("unit_price"));
                item.setSubtotal(rs.getDouble("subtotal"));
                list.add(item);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public double getTotalSales() {
        String sql = "SELECT SUM(total_amount) FROM transactions";
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int getTotalTransactions() {
        String sql = "SELECT COUNT(*) FROM transactions";
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public String generateTransactionCode() {
        String sql = "SELECT COUNT(*) FROM transactions";
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                int count = rs.getInt(1) + 1;
                return String.format("TXN-%06d", count);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "TXN-000001";
    }
}