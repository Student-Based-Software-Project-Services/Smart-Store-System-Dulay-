package repository;

import database.DBConnection;
import java.sql.Connection;

public class RepoManager {

    private static RepoManager instance;
    private UserRepository userRepository;
    private ProductRepository productRepository;
    private TransactionRepository transactionRepository;

    public RepoManager() {
        Connection conn = DBConnection.getConnection();
        userRepository = new UserRepository(conn);
        productRepository = new ProductRepository(conn);
        transactionRepository = new TransactionRepository(conn);
    }

    public static RepoManager getInstance() {
        if (instance == null) {
            instance = new RepoManager();
        }
        return instance;
    }

    public UserRepository getUserRepository() { return userRepository; }
    public ProductRepository getProductRepository() { return productRepository; }
    public TransactionRepository getTransactionRepository() { return transactionRepository; }
}