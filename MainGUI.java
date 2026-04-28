import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class MainGUI extends JFrame {
    private JPanel mainContentPanel;
    private CardLayout cardLayout;
    private JPanel menuPanel;
    private JButton activeButton = null;
    
    public MainGUI() {
        setTitle("AXIS - ERP System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1300, 750);
        setLocationRelativeTo(null);
        
        initComponents();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        createMenuPanel();
        
        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);
        mainContentPanel.setBackground(Color.WHITE);
        
        // Add all pages
        mainContentPanel.add(new DashboardPanel(), "Dashboard");
        mainContentPanel.add(new TransactionPanel(), "Transaction");
        mainContentPanel.add(new BudgetPanel(), "Budget");
        mainContentPanel.add(new ReportsPanel(), "Reports");
        
        add(menuPanel, BorderLayout.WEST);
        add(mainContentPanel, BorderLayout.CENTER);
        
        // Set active button to Dashboard
        if (menuPanel != null && menuPanel.getComponentCount() > 1) {
            JPanel menuItemsPanel = (JPanel) menuPanel.getComponent(1);
            if (menuItemsPanel.getComponentCount() > 0) {
                setActiveButton((JButton) menuItemsPanel.getComponent(0));
            }
        }
    }
    
    private void createMenuPanel() {
        menuPanel = new JPanel();
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setBackground(new Color(44, 62, 80));
        menuPanel.setPreferredSize(new Dimension(220, 0));
        menuPanel.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        
        // AXIS Logo
        JLabel logoLabel = new JLabel("AXIS");
        logoLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        logoLabel.setForeground(Color.WHITE);
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 30, 0));
        menuPanel.add(logoLabel);
        
        // Menu items panel
        JPanel menuItemsPanel = new JPanel();
        menuItemsPanel.setLayout(new BoxLayout(menuItemsPanel, BoxLayout.Y_AXIS));
        menuItemsPanel.setOpaque(false);
        menuItemsPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        String[] menuItems = {"Dashboard", "Transaction", "Budget", "Reports"};
        String[] menuIcons = {"📊", "💰", "📝", "📈"};
        
        for (int i = 0; i < menuItems.length; i++) {
            JButton menuButton = createMenuButton(menuItems[i], menuIcons[i]);
            menuItemsPanel.add(menuButton);
            menuItemsPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        }
        
        menuPanel.add(menuItemsPanel);
        menuPanel.add(Box.createVerticalGlue());
        
        // Logout button at bottom
        JButton logoutBtn = createMenuButton("Logout", "🚪");
        logoutBtn.addActionListener(e -> logout());
        logoutBtn.setBackground(new Color(192, 57, 43));
        menuPanel.add(logoutBtn);
    }
    
    private JButton createMenuButton(String text, String icon) {
        JButton btn = new JButton(icon + "  " + text);
        btn.setMaximumSize(new Dimension(200, 45));
        btn.setMinimumSize(new Dimension(200, 45));
        btn.setPreferredSize(new Dimension(200, 45));
        btn.setBackground(new Color(52, 73, 94));
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Add hover effect
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent evt) {
                if (btn != activeButton && !btn.getText().contains("Logout")) {
                    btn.setBackground(new Color(64, 84, 104));
                }
            }
            @Override
            public void mouseExited(MouseEvent evt) {
                if (btn != activeButton && !btn.getText().contains("Logout")) {
                    btn.setBackground(new Color(52, 73, 94));
                }
            }
        });
        
        if (!text.equals("Logout")) {
            btn.addActionListener(e -> {
                setActiveButton(btn);
                cardLayout.show(mainContentPanel, text);
            });
        }
        
        return btn;
    }
    
    private void setActiveButton(JButton button) {
        if (activeButton != null) {
            activeButton.setBackground(new Color(52, 73, 94));
        }
        activeButton = button;
        activeButton.setBackground(new Color(41, 128, 185));
    }
    
    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to logout?",
            "Confirm Logout",
            JOptionPane.YES_NO_OPTION);
            
        if (confirm == JOptionPane.YES_OPTION) {
            this.dispose();
            SwingUtilities.invokeLater(() -> {
                LoginGUI loginGUI = new LoginGUI();
                loginGUI.setVisible(true);
            });
        }
    }
}
