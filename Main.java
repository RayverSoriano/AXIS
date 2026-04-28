import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                
                // Test database connection first
                if (DatabaseConnection.testConnection()) {
                    System.out.println("Database connected successfully!");
                } else {
                    System.out.println("Database connection failed!");
                }
                
                LoginGUI loginGUI = new LoginGUI();
                loginGUI.setVisible(true);
                System.out.println("LoginGUI created successfully!");
                
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, "Error: " + e.getMessage(), "Startup Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
