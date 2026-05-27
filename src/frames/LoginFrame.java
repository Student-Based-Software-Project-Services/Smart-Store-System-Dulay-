package frames;

import model.User;
import repository.RepoManager;
import javax.swing.*;
import java.awt.*;

public class LoginFrame extends javax.swing.JFrame {

    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JLabel lblUsername;
    private javax.swing.JLabel lblPassword;
    private javax.swing.JTextField txtUsername;
    private javax.swing.JPasswordField txtPassword;
    private javax.swing.JButton btnLogin;
    private javax.swing.JPanel panelMain;
    private javax.swing.JPanel panelCard;

    public LoginFrame() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        panelMain = new javax.swing.JPanel();
        panelCard = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        lblSubtitle = new javax.swing.JLabel();
        lblUsername = new javax.swing.JLabel();
        lblPassword = new javax.swing.JLabel();
        txtUsername = new javax.swing.JTextField();
        txtPassword = new javax.swing.JPasswordField();
        btnLogin = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Smart Store System - Login");
        setResizable(false);

        panelMain.setBackground(new Color(30, 41, 59));
        panelMain.setLayout(new GridBagLayout());

        panelCard.setBackground(Color.WHITE);
        panelCard.setBorder(BorderFactory.createEmptyBorder(40, 50, 40, 50));
        panelCard.setPreferredSize(new Dimension(380, 420));
        panelCard.setLayout(new BoxLayout(panelCard, BoxLayout.Y_AXIS));

        lblTitle.setText("Smart Store");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitle.setForeground(new Color(30, 41, 59));
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        lblSubtitle.setText("Point of Sale System");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSubtitle.setForeground(new Color(100, 116, 139));
        lblSubtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        lblUsername.setText("Username");
        lblUsername.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblUsername.setForeground(new Color(51, 65, 85));
        lblUsername.setAlignmentX(Component.CENTER_ALIGNMENT);

        txtUsername.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtUsername.setPreferredSize(new Dimension(280, 38));
        txtUsername.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        txtUsername.setHorizontalAlignment(JLabel.CENTER);
        txtUsername.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(203, 213, 225), 1, true),
            BorderFactory.createEmptyBorder(4, 10, 4, 10)
        ));

        lblPassword.setText("Password");
        lblPassword.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblPassword.setForeground(new Color(51, 65, 85));
        lblPassword.setAlignmentX(Component.CENTER_ALIGNMENT);

        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtPassword.setPreferredSize(new Dimension(280, 38));
        txtPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        txtPassword.setHorizontalAlignment(JLabel.CENTER);
        txtPassword.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(203, 213, 225), 1, true),
            BorderFactory.createEmptyBorder(4, 10, 4, 10)
        ));

        btnLogin.setText("Login");
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnLogin.setBackground(new Color(30, 41, 59));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.setBorderPainted(false);
        btnLogin.setPreferredSize(new Dimension(280, 42));
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnLogin.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnLogin.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnLogin.addActionListener(e -> doLogin());

        txtPassword.addActionListener(e -> doLogin());

        panelCard.add(lblTitle);
        panelCard.add(Box.createRigidArea(new Dimension(0, 4)));
        panelCard.add(lblSubtitle);
        panelCard.add(Box.createRigidArea(new Dimension(0, 36)));
        panelCard.add(lblUsername);
        panelCard.add(Box.createRigidArea(new Dimension(0, 6)));
        panelCard.add(txtUsername);
        panelCard.add(Box.createRigidArea(new Dimension(0, 16)));
        panelCard.add(lblPassword);
        panelCard.add(Box.createRigidArea(new Dimension(0, 6)));
        panelCard.add(txtPassword);
        panelCard.add(Box.createRigidArea(new Dimension(0, 28)));
        panelCard.add(btnLogin);

        panelMain.add(panelCard);

        getContentPane().add(panelMain);
        pack();
        setSize(1100, 680);
    }

    private void doLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter username and password.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        User user = RepoManager.getInstance().getUserRepository().authenticate(username, password);
        if (user != null) {
            this.dispose();
            new MainFrame(user).setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Invalid username or password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
            txtPassword.setText("");
        }
    }
}