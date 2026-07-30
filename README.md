# HungerHive - Desktop Food Ordering & Admin Portal

HungerHive is a Java Swing-based desktop application designed for seamless food ordering and management. It provides a user-friendly interface for customers to select food items and place orders, along with an Admin Portal to view and process orders efficiently.

## 🚀 Features

- **Main Portal (`MainFrame.java`)**: Central hub allowing navigation between Food Ordering and Admin Login.
- **Customer Ordering System (`HungerHive.java`)**: 
  - Browse restaurants, food categories, and specific dishes with prices.
  - Add items to cart and calculate total bill automatically.
  - Enter order details (Name, Phone, Address, Payment Method, Comments).
  - Save orders to a local transaction log (`orders_log.txt`).
- **Admin Management (`AdminPortal.java`)**:
  - View all active/pending orders loaded from logs.
  - Inspect specific order details using `OrderFrame.java`.
  - Track recently viewed orders using a Stack data structure.
  - Delete orders permanently with automatic file updating.

## 🛠️ Data Structures Used

- **HashMap**: Maps Order IDs to Customer Names and organizes multi-level restaurant menus.
- **Queue**: Manages pending orders waiting for processing.
- **Stack**: Tracks recently viewed orders history for quick reference.
- **LinkedList**: Maintains the sequential list of order entries.

## ⚙️ How to Run

1. Clone this repository to your local machine:
   ```bash
   git clone [https://github.com/YOUR-USERNAME/hungerhive.git](https://github.com/YOUR-USERNAME/hungerhive.git)