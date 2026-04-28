import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;

public class LoginGUI extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    
    public LoginGUI() {
        setTitle("AXIS - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setUndecorated(true);
        
        // Get the actual usable screen size (excluding taskbar)
        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        GraphicsDevice gd = ge.getDefaultScreenDevice();
        GraphicsConfiguration gc = gd.getDefaultConfiguration();
        Rectangle bounds = gc.getBounds();
        
        Insets screenInsets = Toolkit.getDefaultToolkit().getScreenInsets(gc);
        
        int usableWidth = bounds.width - (screenInsets.left + screenInsets.right);
        int usableHeight = bounds.height - (screenInsets.top + screenInsets.bottom);
        int usableX = screenInsets.left;
        int usableY = screenInsets.top;
        
        setBounds(usableX, usableY, usableWidth, usableHeight);
        
        JPanel backgroundPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                int w = getWidth();
                int h = getHeight();
                Color color1 = new Color(25, 42, 86);
                Color color2 = new Color(52, 73, 94);
                GradientPaint gp = new GradientPaint(0, 0, color1, 0, h, color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, w, h);
            }
        };
        backgroundPanel.setLayout(new GridBagLayout());
        
        JPanel loginCard = new JPanel();
        loginCard.setLayout(new BoxLayout(loginCard, BoxLayout.Y_AXIS));
        loginCard.setOpaque(false);
        loginCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(255, 255, 255, 80), 2),
            BorderFactory.createEmptyBorder(40, 50, 40, 50)
        ));
        
        JLabel axisLabel = new JLabel("AXIS");
        axisLabel.setFont(new Font("Segoe UI", Font.BOLD, 48));
        axisLabel.setForeground(Color.WHITE);
        axisLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginCard.add(axisLabel);
        
        loginCard.add(Box.createRigidArea(new Dimension(0, 40)));
        
        // Username field
        JPanel usernamePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        usernamePanel.setOpaque(false);
        usernameField = new JTextField(15);
        usernameField.setPreferredSize(new Dimension(250, 40));
        usernameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        usernameField.setOpaque(false);
        usernameField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(255, 255, 255, 100)),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        usernameField.setBackground(new Color(255, 255, 255, 30));
        usernameField.setForeground(Color.WHITE);
        usernameField.setCaretColor(Color.WHITE);
        usernameField.setText("Username");
        usernameField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent evt) {
                if (usernameField.getText().equals("Username")) {
                    usernameField.setText("");
                }
            }
            @Override
            public void focusLost(FocusEvent evt) {
                if (usernameField.getText().isEmpty()) {
                    usernameField.setText("Username");
                }
            }
        });
        usernamePanel.add(usernameField);
        loginCard.add(usernamePanel);
        
        loginCard.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Password field
        JPanel passwordPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        passwordPanel.setOpaque(false);
        passwordField = new JPasswordField(15);
        passwordField.setPreferredSize(new Dimension(250, 40));
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        passwordField.setOpaque(false);
        passwordField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(255, 255, 255, 100)),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        passwordField.setBackground(new Color(255, 255, 255, 30));
        passwordField.setForeground(Color.WHITE);
        passwordField.setCaretColor(Color.WHITE);
        passwordField.setText("Password");
        passwordField.setEchoChar((char) 0);
        passwordField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent evt) {
                if (String.valueOf(passwordField.getPassword()).equals("Password")) {
                    passwordField.setText("");
                    passwordField.setEchoChar('•');
                }
            }
            @Override
            public void focusLost(FocusEvent evt) {
                if (String.valueOf(passwordField.getPassword()).isEmpty()) {
                    passwordField.setText("Password");
                    passwordField.setEchoChar((char) 0);
                }
            }
        });
        passwordPanel.add(passwordField);
        loginCard.add(passwordPanel);
        
        loginCard.add(Box.createRigidArea(new Dimension(0, 30)));
        
        // Login button
        JButton loginButton = new JButton("LOGIN");
        loginButton.setPreferredSize(new Dimension(250, 45));
        loginButton.setMaximumSize(new Dimension(250, 45));
        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        loginButton.setBackground(new Color(52, 152, 219));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        loginButton.setBorder(BorderFactory.createEmptyBorder());
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginButton.setOpaque(true);
        loginButton.setContentAreaFilled(true);
        loginButton.setBorderPainted(false);
        
        Color normalBlue = new Color(52, 152, 219);
        Color pressedBlue = new Color(41, 128, 185);
        Color hoverBlue = new Color(66, 165, 245);
        
        loginButton.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) {
                loginButton.setBackground(hoverBlue);
            }
            public void mouseExited(MouseEvent evt) {
                loginButton.setBackground(normalBlue);
            }
            public void mousePressed(MouseEvent evt) {
                loginButton.setBackground(pressedBlue);
            }
            public void mouseReleased(MouseEvent evt) {
                loginButton.setBackground(hoverBlue);
            }
        });
        
        loginButton.addActionListener(new LoginAction());
        loginCard.add(loginButton);
        
        loginCard.add(Box.createRigidArea(new Dimension(0, 20)));
        
        JLabel companyLabel = new JLabel("ABC Company");
        companyLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        companyLabel.setForeground(new Color(255, 255, 255, 180));
        companyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginCard.add(companyLabel);
        
        backgroundPanel.add(loginCard);
        add(backgroundPanel);
        
        getRootPane().setDefaultButton(loginButton);
    }
    
    private class LoginAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());
            
            if (username.isEmpty() || username.equals("Username") || 
                password.isEmpty() || password.equals("Password")) {
                JOptionPane.showMessageDialog(LoginGUI.this,
                    "Please enter both username and password!",
                    "Login Error",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            String role = authenticate(username, password);
            if (role != null) {
                // Store user session
                UserSession.getInstance().setUser(username, role);
                
                JOptionPane.showMessageDialog(LoginGUI.this,
                    "Login successful! Welcome, " + username + "!\nRole: " + getRoleDisplayName(role),
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
                
                setVisible(false);
                
                SwingUtilities.invokeLater(() -> {
                    try {
                        AdminDashboard dashboard = new AdminDashboard();
                        dashboard.setVisible(true);
                    } catch (Exception ex) {
                        ex.printStackTrace();
                        JOptionPane.showMessageDialog(LoginGUI.this,
                            "Error opening dashboard: " + ex.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    }
                });
                
                Timer timer = new Timer(200, evt -> dispose());
                timer.setRepeats(false);
                timer.start();
                
            } else {
                JOptionPane.showMessageDialog(LoginGUI.this,
                    "Invalid username or password!",
                    "Login Failed",
                    JOptionPane.ERROR_MESSAGE);
                passwordField.setText("");
                passwordField.setText("Password");
                passwordField.setEchoChar((char) 0);
            }
        }
        
        private String getRoleDisplayName(String role) {
            switch (role) {
                case "admin": return "Head Admin";
                case "hrmanager": return "HR Manager";
                case "financemanager": return "Finance Manager";
                case "inventorymanager": return "Inventory Manager";
                case "salesmanager": return "Sales Manager";
                default: return role;
            }
        }
        
        private String authenticate(String username, String password) {
            String query = "SELECT role FROM users WHERE username = ? AND password = ?";
            
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(query)) {
                
                pstmt.setString(1, username);
                pstmt.setString(2, password);
                
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    return rs.getString("role");
                }
                
            } catch (SQLException e) {
                e.printStackTrace();
            }
            return null;
        }
    }
}
