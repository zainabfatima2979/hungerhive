package hungerhive;

import java.awt.Color;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.Border;
import javax.imageio.ImageIO;
import javax.swing.JScrollPane;
import java.awt.Image;
import java.io.File;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import javax.swing.JPanel;

public class HungerHive extends JFrame implements ActionListener {

    private JComboBox<String> restaurantComboBox;
    private JComboBox<String> foodCategoryComboBox;
    private JComboBox<String> specificFoodComboBox;
    private DefaultListModel<String> orderQueue;
    private JButton addToCartButton, viewCartButton, orderButton, cancelOrderButton;
    private JTextField nameField, phoneField, addressField;
    private JTextArea additionalCommentsField;
    private JComboBox<String> paymentMethodComboBox;
    private JLabel totalBillLabel;
    private double totalBill = 0;
    private final Image backgroundImage;

    private final Map<String, Map<String, Map<String, Double>>> restaurantFoodOptions = new HashMap<>() {
        {
            put("Zaiqa", new HashMap<>() {
                {
                    put("Biryani", Map.of("Chicken Biryani", 550.0, "Meat Biryani", 650.0, "Vegetable Biryani", 450.0));
                    put("Karahi", Map.of("Chicken Karahi", 750.0, "Meat Karahi", 850.0, "Mutton Karahi", 950.0));
                    put("Roti", Map.of("Naan", 100.0, "Tandoori Roti", 80.0, "Rumali Roti", 120.0));
                }
            });
            put("Grillzilla", new HashMap<>() {
                {
                    put("Burger", Map.of("Zinger", 850.0, "Crispy Chicken", 950.0, "Beef Burger", 1100.0));
                    put("Pizza", Map.of("Small", 850.0, "Medium", 1200.0, "Large", 1500.0));
                    put("Wraps", Map.of("Chicken Wrap", 700.0, "Beef Wrap", 800.0, "Veg Wrap", 600.0));
                }
            });
            put("Bean & Beyond", new HashMap<>() {
                {
                    put("Coffee", Map.of("Espresso", 220.0, "Latte", 250.0, "Cappuccino", 280.0));
                    put("Sandwich", Map.of("Chicken Sandwich", 650.0, "Veg Sandwich", 550.0, "Club Sandwich", 700.0));
                    put("Cupcake",
                            Map.of("Chocolate Cupcake", 350.0, "Vanilla Cupcake", 300.0, "Red Velvet Cupcake", 400.0));
                }
            });
        }
    };

    public HungerHive() {
        setTitle("HungerHive - Food Ordering Application");
        setSize(800, 900);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(Frame.MAXIMIZED_BOTH);
        setLayout(new GridLayout(13, 2, 5, 5));

        // Load the background image
        backgroundImage = loadImage(
                "C:\\Users\\Mindigital\\Downloads\\wetransfer_hungerhive_2025-01-10_2150\\hungerhive\\background2.jpg");

        // Create a custom panel to paint the background image
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (backgroundImage != null) {
                    g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
                }
            }
        };
        mainPanel.setLayout(new GridLayout(13, 2, 5, 5));
        setContentPane(mainPanel); // Set the main panel as the content pane

        Font font = new Font("Roboto", Font.PLAIN, 18);
        Border margin = BorderFactory.createEmptyBorder(10, 30, 10, 30);

        // Restaurant Selection
        JLabel restaurantLabel = new JLabel("Select Restaurant: ");
        restaurantLabel.setFont(font);
        restaurantLabel.setForeground(Color.WHITE);
        restaurantLabel.setBackground(new Color(255, 112, 67, 200));
        restaurantLabel.setOpaque(true);
        restaurantLabel.setBorder(margin);
        add(restaurantLabel);

        restaurantComboBox = new JComboBox<>(restaurantFoodOptions.keySet().toArray(new String[0]));
        restaurantComboBox.setFont(font);
        restaurantComboBox.addActionListener(e -> updateFoodCategories());
        add(restaurantComboBox);

        // Food Category Selection
        JLabel foodCategoryLabel = new JLabel("Select Food Category: ");
        foodCategoryLabel.setFont(font);
        foodCategoryLabel.setForeground(Color.WHITE);
        foodCategoryLabel.setBackground(new Color(255, 112, 67, 200));
        foodCategoryLabel.setOpaque(true);
        foodCategoryLabel.setBorder(margin);
        add(foodCategoryLabel);

        foodCategoryComboBox = new JComboBox<>();
        foodCategoryComboBox.setFont(font);
        foodCategoryComboBox.addActionListener(e -> updateSpecificFoodItems());
        add(foodCategoryComboBox);

        // Specific Food Selection
        JLabel specificFoodLabel = new JLabel("Select Specific Food: ");
        specificFoodLabel.setFont(font);
        specificFoodLabel.setForeground(Color.WHITE);
        specificFoodLabel.setBackground(new Color(255, 112, 67, 200));
        specificFoodLabel.setOpaque(true);
        specificFoodLabel.setBorder(margin);
        add(specificFoodLabel);

        specificFoodComboBox = new JComboBox<>();
        specificFoodComboBox.setFont(font);
        add(specificFoodComboBox);

        // Name Field
        JLabel nameLabel = new JLabel("Name: ");
        nameLabel.setFont(font);
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setBackground(new Color(255, 112, 67, 200));
        nameLabel.setOpaque(true);
        nameLabel.setBorder(margin);
        add(nameLabel);

        nameField = new JTextField();
        nameField.setFont(font);
        add(nameField);

        // Phone Field
        JLabel phoneLabel = new JLabel("Phone: ");
        phoneLabel.setFont(font);
        phoneLabel.setForeground(Color.WHITE);
        phoneLabel.setBackground(new Color(255, 112, 67, 200));
        phoneLabel.setOpaque(true);
        phoneLabel.setBorder(margin);
        add(phoneLabel);

        phoneField = new JTextField();
        phoneField.setFont(font);
        add(phoneField);

        // Address Field
        JLabel addressLabel = new JLabel("Address: ");
        addressLabel.setFont(font);
        addressLabel.setForeground(Color.WHITE);
        addressLabel.setBackground(new Color(255, 112, 67, 200));
        addressLabel.setOpaque(true);
        addressLabel.setBorder(margin);
        add(addressLabel);

        addressField = new JTextField();
        addressField.setFont(font);
        add(addressField);

        // Additional Comments Field
        JLabel commentsLabel = new JLabel("Additional Comments: ");
        commentsLabel.setFont(font);
        commentsLabel.setForeground(Color.WHITE);
        commentsLabel.setBackground(new Color(255, 112, 67, 200));
        commentsLabel.setOpaque(true);
        commentsLabel.setBorder(margin);
        add(commentsLabel);

        additionalCommentsField = new JTextArea();
        additionalCommentsField.setFont(font);
        additionalCommentsField.setBackground(new Color(255, 255, 255, 200)); // Semi-transparent background
        add(new JScrollPane(additionalCommentsField));

        // Payment Method Selection
        JLabel paymentMethodLabel = new JLabel("Payment Method: ");
        paymentMethodLabel.setFont(font);
        paymentMethodLabel.setForeground(Color.WHITE);
        paymentMethodLabel.setBackground(new Color(255, 112, 67, 200));
        paymentMethodLabel.setOpaque(true);
        paymentMethodLabel.setBorder(margin);
        add(paymentMethodLabel);

        String[] paymentMethods = { "Cash on Delivery", "Bank Transfer" };
        paymentMethodComboBox = new JComboBox<>(paymentMethods);
        paymentMethodComboBox.setFont(font);
        add(paymentMethodComboBox);

        // Total Bill Label
        totalBillLabel = new JLabel("Total Bill: RS 0.0");
        totalBillLabel.setFont(font);
        totalBillLabel.setForeground(Color.WHITE);
        totalBillLabel.setBackground(new Color(255, 112, 67, 200));
        totalBillLabel.setOpaque(true);
        totalBillLabel.setBorder(margin);
        add(totalBillLabel);

        // Buttons
        addToCartButton = createStyledButton("Add to Cart");
        addToCartButton.addActionListener(this);
        add(addToCartButton);

        viewCartButton = createStyledButton("View Cart");
        viewCartButton.addActionListener(this);
        add(viewCartButton);

        orderButton = createStyledButton("Place Order");
        orderButton.addActionListener(this);
        add(orderButton);

        cancelOrderButton = createStyledButton("Clear Cart");
        cancelOrderButton.addActionListener(this);
        add(cancelOrderButton);

        orderQueue = new DefaultListModel<>();
        updateFoodCategories();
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

    private void updateFoodCategories() {
        foodCategoryComboBox.removeAllItems();
        specificFoodComboBox.removeAllItems();
        String selectedRestaurant = (String) restaurantComboBox.getSelectedItem();
        if (selectedRestaurant != null) {
            for (String category : restaurantFoodOptions.get(selectedRestaurant).keySet()) {
                foodCategoryComboBox.addItem(category);
            }
        }
        updateSpecificFoodItems();
    }

    private void updateSpecificFoodItems() {
        specificFoodComboBox.removeAllItems();
        String selectedRestaurant = (String) restaurantComboBox.getSelectedItem();
        String selectedCategory = (String) foodCategoryComboBox.getSelectedItem();
        if (selectedRestaurant != null && selectedCategory != null) {
            restaurantFoodOptions.get(selectedRestaurant).get(selectedCategory).forEach((food, price) -> {
                specificFoodComboBox.addItem(food + " (RS " + String.format("%.2f", price) + ")");
            });
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == addToCartButton) {
            String selectedFood = (String) specificFoodComboBox.getSelectedItem();
            if (selectedFood != null && selectedFood.contains("RS")) {
                orderQueue.addElement(selectedFood);
                totalBill += Double.parseDouble(selectedFood.replaceAll("[^0-9.]", ""));
                totalBillLabel.setText("Total Bill: RS " + String.format("%.2f", totalBill));
            }
        } else if (e.getSource() == viewCartButton) {
            StringBuilder cartItems = new StringBuilder();
            for (int i = 0; i < orderQueue.size(); i++) {
                cartItems.append(orderQueue.get(i)).append("\n");
            }
            JOptionPane.showMessageDialog(this, cartItems.toString(), "Cart", JOptionPane.INFORMATION_MESSAGE);
        } else if (e.getSource() == orderButton) {
            if (orderQueue.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Your cart is empty. Please add items to your cart.", "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (nameField.getText().isEmpty() || phoneField.getText().isEmpty() || addressField.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all required fields (Name, Phone, Address).",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String selectedRestaurant = (String) restaurantComboBox.getSelectedItem();
            StringBuilder orderSummary = new StringBuilder();
            orderSummary.append("Order Summary:\n\n");
            orderSummary.append("Restaurant: ").append(selectedRestaurant).append("\n");
            orderSummary.append("Name: ").append(nameField.getText()).append("\n");
            orderSummary.append("Phone: ").append(phoneField.getText()).append("\n");
            orderSummary.append("Address: ").append(addressField.getText()).append("\n");
            orderSummary.append("Payment Method: ").append(paymentMethodComboBox.getSelectedItem()).append("\n\n");
            orderSummary.append("Ordered Items:\n");
            for (int i = 0; i < orderQueue.size(); i++) {
                orderSummary.append(orderQueue.get(i)).append("\n");
            }
            orderSummary.append("\nTotal Bill: RS ").append(String.format("%.2f", totalBill));

            saveOrder(orderSummary.toString());

            JOptionPane.showMessageDialog(this, orderSummary.toString(), "Order Placed",
                    JOptionPane.INFORMATION_MESSAGE);

            orderQueue.clear();
            totalBill = 0;
            totalBillLabel.setText("Total Bill: RS 0.0");
            nameField.setText("");
            phoneField.setText("");
            addressField.setText("");
            additionalCommentsField.setText("");
        } else if (e.getSource() == cancelOrderButton) {
            orderQueue.clear();
            totalBill = 0;
            totalBillLabel.setText("Total Bill: RS 0.0");
            nameField.setText("");
            phoneField.setText("");
            addressField.setText("");
            additionalCommentsField.setText("");
            JOptionPane.showMessageDialog(this, "Cart and form cleared successfully!", "Cart Cleared",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void saveOrder(String orderDetails) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("orders_log.txt", true))) {
            writer.write(orderDetails);
            writer.write("\n\n");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving order: " + e.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        new HungerHive();
    }
}
