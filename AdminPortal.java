package hungerhive;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.io.*;
import java.util.*;
import javax.imageio.ImageIO;

public class AdminPortal {
    private JFrame frame;
    private JTable orderTable;
    private DefaultTableModel tableModel;
    private int sn = 1;

    // Data Structures
    private Map<Integer, String> orderMap = new HashMap<>(); // ID -> Name mapping
    private LinkedList<String> orderList = new LinkedList<>(); // Order Names
    private Queue<String> pendingOrders = new LinkedList<>(); // Pending orders for processing
    private Stack<String> recentViewedOrders = new Stack<>(); // Stack for recently viewed orders

    public AdminPortal() {
        frame = new JFrame("Admin Portal - HungerHive");
        frame.setSize(800, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());
        frame.setLocationRelativeTo(null); // Center the frame on the screen

        // Load the background image
        Image backgroundImage = loadImage(
                "C:\\Users\\Mindigital\\Downloads\\wetransfer_hungerhive_2025-01-10_2150\\hungerhive\\background.jpg");

        // Background Panel
        JPanel backgroundPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (backgroundImage != null) {
                    g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
                }
            }
        };
        backgroundPanel.setLayout(new BorderLayout());

        // Header Panel
        JPanel headerPanel = new JPanel();
        headerPanel.setOpaque(false); // Make header transparent
        JLabel headerLabel = new JLabel("Admin Portal - HungerHive");
        headerLabel.setForeground(Color.WHITE);
        headerLabel.setFont(new Font("Roboto", Font.BOLD, 28));
        headerPanel.add(headerLabel);
        backgroundPanel.add(headerPanel, BorderLayout.NORTH);

        // Table Panel - Only ID and Name
        tableModel = new DefaultTableModel(new String[] { "ID", "Name" }, 0);
        orderTable = new JTable(tableModel) {
            @Override
            public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
                Component c = super.prepareRenderer(renderer, row, column);
                return c;
            }
        };

        orderTable.setFont(new Font("Roboto", Font.PLAIN, 18));
        orderTable.setRowHeight(30);
        orderTable.getTableHeader().setFont(new Font("Roboto", Font.BOLD, 24));
        orderTable.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        orderTable.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        orderTable.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);

        JScrollPane tableScrollPane = new JScrollPane(orderTable);
        tableScrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        backgroundPanel.add(tableScrollPane, BorderLayout.CENTER);

        // Footer Panel with Buttons
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        footerPanel.setOpaque(false); // Make footer transparent

        JButton refreshButton = createStyledButton("Refresh Orders");
        JButton viewButton = createStyledButton("View Order");
        JButton deleteOrderButton = createStyledButton("Delete Order");
        JButton historyButton = createStyledButton("View History");

        footerPanel.add(refreshButton);
        footerPanel.add(viewButton);
        footerPanel.add(deleteOrderButton);
        footerPanel.add(historyButton);
        backgroundPanel.add(footerPanel, BorderLayout.SOUTH);

        // Action Listeners
        refreshButton.addActionListener(e -> loadOrders());
        viewButton.addActionListener(e -> viewOrder());
        deleteOrderButton.addActionListener(e -> deleteOrder());
        historyButton.addActionListener(e -> viewRecentHistory());

        frame.add(backgroundPanel);
        frame.setVisible(true);
    }

    private void viewOrder() {
        String idInput = JOptionPane.showInputDialog(frame, "Enter ID:");
        if (idInput == null || idInput.trim().isEmpty()) {
            return;
        }

        try {
            int id = Integer.parseInt(idInput);
            if (!orderMap.containsKey(id)) {
                JOptionPane.showMessageDialog(frame, "Invalid ID. Please try again.", "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            String name = orderMap.get(id);
            String orderDetails = getOrderDetailsForName(name);
            if (orderDetails != null) {
                recentViewedOrders.push(name); // Add to stack for history tracking
                pendingOrders.remove(name); // Remove from pending queue if viewed
                new OrderFrame(orderDetails).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(frame, "Order details not found for " + name, "Error",
                        JOptionPane.ERROR_MESSAGE);
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(frame, "Please enter a valid ID.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void viewRecentHistory() {
        if (recentViewedOrders.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "No recent orders viewed.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        StringBuilder history = new StringBuilder("Recent Viewed Orders:\n");
        for (String order : recentViewedOrders) {
            history.append(order).append("\n");
        }

        JOptionPane.showMessageDialog(frame, history.toString(), "Order History", JOptionPane.INFORMATION_MESSAGE);
    }

    private void deleteOrder() {
        String idInput = JOptionPane.showInputDialog(frame, "Enter ID of order to delete:");
        if (idInput == null || idInput.trim().isEmpty()) {
            return;
        }

        try {
            int id = Integer.parseInt(idInput);
            if (!orderMap.containsKey(id)) {
                JOptionPane.showMessageDialog(frame, "Invalid ID. Please try again.", "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            String name = orderMap.remove(id);
            orderList.remove(name);
            pendingOrders.remove(name);

            // Update the file to make the deletion permanent
            File file = new File("orders_log.txt");
            File tempFile = new File("temp_orders_log.txt");

            try (BufferedReader br = new BufferedReader(new FileReader(file));
                    BufferedWriter bw = new BufferedWriter(new FileWriter(tempFile))) {

                String line;
                while ((line = br.readLine()) != null) {
                    if (line.startsWith("Name:") && line.contains(name)) {
                        // Skip the lines related to the deleted order
                        while ((line = br.readLine()) != null && !line.startsWith("Total Bill:")) {
                        }
                        continue;
                    }
                    bw.write(line);
                    bw.newLine();
                }
            }

            // Replace the old file with the updated file
            if (file.delete() && tempFile.renameTo(file)) {
                JOptionPane.showMessageDialog(frame, "Order deleted successfully!", "Success",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(frame, "Error updating the file.", "Error", JOptionPane.ERROR_MESSAGE);
            }

            // Refresh the table to reflect deletion
            tableModel.setRowCount(0);
            sn = 1;
            for (Map.Entry<Integer, String> entry : orderMap.entrySet()) {
                tableModel.addRow(new Object[] { sn++, entry.getValue() });
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(frame, "Please enter a valid ID.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(frame, "Error updating the file: " + e.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private String getOrderDetailsForName(String name) {
        File file = new File("orders_log.txt");
        StringBuilder orderDetails = new StringBuilder();
        boolean foundOrder = false;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;

            while ((line = br.readLine()) != null) {
                if (line.startsWith("Name:") && line.contains(name)) {
                    foundOrder = true;
                    orderDetails.append(line).append("\n");
                } else if (foundOrder) {
                    orderDetails.append(line).append("\n");
                    if (line.startsWith("Total Bill:")) {
                        break;
                    }
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(frame, "Error loading order details: " + e.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }

        return orderDetails.length() > 0 ? orderDetails.toString() : null;
    }

    private void loadOrders() {
        tableModel.setRowCount(0); // Clear the table
        orderMap.clear();
        orderList.clear();
        pendingOrders.clear();

        File file = new File("orders_log.txt");

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.startsWith("Name:")) {
                    String name = line.substring("Name:".length()).trim();
                    orderMap.put(sn, name);
                    orderList.add(name);
                    pendingOrders.add(name);
                    tableModel.addRow(new Object[] { sn, name });
                    sn++;
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(frame, "Error loading orders: " + e.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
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
        SwingUtilities.invokeLater(AdminPortal::new);
    }
}
