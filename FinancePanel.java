import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class FinancePanel extends JPanel {
    
    public FinancePanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 245));
        setBorder(new EmptyBorder(30, 30, 30, 30));
        initComponents();
    }
    
    private void initComponents() {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(new Color(245, 245, 245));
        
        JLabel welcomeLabel = new JLabel("Finance Module");
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        welcomeLabel.setForeground(new Color(44, 62, 80));
        welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(welcomeLabel);
        
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        
        JLabel descLabel = new JLabel("Select an option from the Finance dropdown menu");
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        descLabel.setForeground(new Color(100, 100, 100));
        descLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(descLabel);
        
        mainPanel.add(Box.createRigidArea(new Dimension(0, 40)));
        
        JPanel cardsPanel = new JPanel(new GridLayout(1, 3, 25, 0));
        cardsPanel.setBackground(new Color(245, 245, 245));
        cardsPanel.setMaximumSize(new Dimension(900, 200));
        cardsPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        cardsPanel.add(createModuleCard("Transaction", "💰", "Manage all financial transactions", new Color(46, 204, 113)));
        cardsPanel.add(createModuleCard("Budget", "📝", "Set and track budget limits", new Color(52, 152, 219)));
        cardsPanel.add(createModuleCard("Reports", "📊", "Generate financial reports", new Color(155, 89, 182)));
        
        mainPanel.add(cardsPanel);
        
        add(mainPanel, BorderLayout.CENTER);
    }
    
    private JPanel createModuleCard(String title, String icon, String description, Color color) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220)),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 48));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(iconLabel);
        
        card.add(Box.createRigidArea(new Dimension(0, 15)));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(color);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(titleLabel);
        
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        
        JLabel descLabel = new JLabel(description);
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        descLabel.setForeground(new Color(100, 100, 100));
        descLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(descLabel);
        
        return card;
    }
}
