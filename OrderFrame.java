package hungerhive;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;

public class OrderFrame extends JFrame {
    private final Image backgroundImage;

    public OrderFrame(String orderDetails) {
        setTitle("Order Details - HungerHive");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null); // Center the frame on the screen

        // Load the background image
        backgroundImage = loadImage(
                "C:\\Users\\Mindigital\\Downloads\\wetransfer_hungerhive_2025-01-10_2150\\hungerhive\\background.jpg");

        // Main Panel with the image as background
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (backgroundImage != null) {
                    g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
                }
            }
        };
        mainPanel.setLayout(new BorderLayout());

        // Header Panel
        JPanel headerPanel = new JPanel();
        headerPanel.setOpaque(false); // Make header transparent
        JLabel headerLabel = new JLabel("Order Details", JLabel.CENTER);
        headerLabel.setFont(new Font("Roboto", Font.BOLD, 28));
        headerLabel.setForeground(Color.WHITE);
        headerPanel.add(headerLabel);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Content Area
        JTextArea orderDetailsArea = new JTextArea(orderDetails);
        orderDetailsArea.setFont(new Font("Roboto", Font.PLAIN, 16));
        orderDetailsArea.setEditable(false);
        orderDetailsArea.setBackground(new Color(255, 255, 255, 200)); // Semi-transparent white background
        JScrollPane scrollPane = new JScrollPane(orderDetailsArea);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // Footer Panel with Close Button
        JPanel footerPanel = new JPanel();
        footerPanel.setOpaque(false); // Make footer transparent
        JButton closeButton = createStyledButton("Close");
        closeButton.addActionListener(e -> dispose());
        footerPanel.add(closeButton);
        mainPanel.add(footerPanel, BorderLayout.SOUTH);

        add(mainPanel);
        setVisible(true);
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Roboto", Font.BOLD, 16));
        button.setBackground(Color.WHITE);
        button.setForeground(Color.decode("#FF7043")); // Match the color palette
        button.setBorder(BorderFactory.createLineBorder(Color.decode("#D72638"), 2));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(150, 40));

        // Hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(Color.decode("#FFB74D"));
                button.setForeground(Color.WHITE);
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(Color.WHITE);
                button.setForeground(Color.decode("#FF7043"));
            }
        });
        return button;
    }

    private Image loadImage(String path) {
        try {
            return ImageIO.read(new File(path));
        } catch (IOException e) {
            e.printStackTrace();
            return null; // Return null if image loading fails
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new OrderFrame("Sample Order Details"));
    }
}