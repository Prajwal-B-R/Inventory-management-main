import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

// Abstraction: Abstract base class for products
abstract class Product {
    abstract String getDetails();

    abstract boolean updateStock(int quantity);

    abstract double getPrice();
}

// Encapsulation: Base class with private attributes and public methods
class BaseProduct extends Product {
    private final String productId;
    private String name;
    private double price;
    private int quantity;
    private final List<String> stockHistory;

    public BaseProduct(String productId, String name, double price, int quantity) {
        this.productId = productId;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.stockHistory = new ArrayList<>();
        stockHistory.add("Initial stock: " + quantity + " units on " + java.time.LocalDateTime.now());
    }

    public String getProductId() {
        return productId;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setName(String name) {
        if (name != null && !name.trim().isEmpty()) {
            this.name = name;
        }
    }

    public void setPrice(double price) {
        if (price >= 0) {
            this.price = price;
        }
    }

    @Override
    public boolean updateStock(int quantity) {
        if (quantity >= 0) {
            this.quantity = quantity;
            stockHistory.add("Stock updated to: " + quantity + " units on " + java.time.LocalDateTime.now());
            return true;
        }
        return false;
    }

    @Override
    public String getDetails() {
        return "ID: " + productId + ", Name: " + name + ", Price: $" + String.format("%.2f", price) + ", Quantity: "
                + quantity;
    }

    public List<String> getStockHistory() {
        return new ArrayList<>(stockHistory);
    }
}

// Inheritance: Electronics class inherits from BaseProduct
class Electronics extends BaseProduct {
    private final int warrantyMonths;

    public Electronics(String productId, String name, double price, int quantity, int warrantyMonths) {
        super(productId, name, price, quantity);
        this.warrantyMonths = warrantyMonths;
    }

    @Override
    public String getDetails() {
        return super.getDetails() + ", Warranty: " + warrantyMonths + " months";
    }

    @Override
    public boolean updateStock(int quantity) {
        if (quantity >= 10) {
            return super.updateStock(quantity);
        }
        return false;
    }

    public int getWarrantyMonths() {
        return warrantyMonths;
    }
}

// Inheritance: Clothing class inherits from BaseProduct
class Clothing extends BaseProduct {
    private final String size;

    public Clothing(String productId, String name, double price, int quantity, String size) {
        super(productId, name, price, quantity);
        this.size = size;
    }

    @Override
    public String getDetails() {
        return super.getDetails() + ", Size: " + size;
    }

    @Override
    public boolean updateStock(int quantity) {
        if (quantity >= 0) {
            return super.updateStock(quantity);
        }
        return false;
    }

    public String getSize() {
        return size;
    }
}

// Inventory Management System
class InventoryManager {
    private final List<Product> products;

    public InventoryManager() {
        this.products = new ArrayList<>();
    }

    public void addProduct(Product product) {
        products.add(product);
    }

    public boolean removeProduct(String productId) {
        return products.removeIf(product -> productId.equals(((BaseProduct) product).getProductId()));
    }

    public Product findProduct(String productId) {
        for (Product product : products) {
            if (((BaseProduct) product).getProductId().equals(productId)) {
                return product;
            }
        }
        return null;
    }

    public List<Product> getProducts() {
        return new ArrayList<>(products);
    }
}

// Main class with Swing GUI
public class InventorySystemGUI extends JFrame {
    private final InventoryManager manager;
    private final DefaultTableModel tableModel;
    private final JTextArea outputArea;

    public InventorySystemGUI() {
        manager = new InventoryManager();
        setTitle("Inventory Management System");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Initialize table for inventory report
        String[] columns = { "ID", "Name", "Price", "Quantity", "Details" };
        tableModel = new DefaultTableModel(columns, 0);
        JTable inventoryTable = new JTable(tableModel);
        JScrollPane tableScrollPane = new JScrollPane(inventoryTable);

        // Output area for messages and stock history
        outputArea = new JTextArea(10, 50);
        outputArea.setEditable(false);
        JScrollPane outputScrollPane = new JScrollPane(outputArea);

        // Buttons panel
        JPanel buttonPanel = new JPanel(new GridLayout(1, 5, 10, 10));
        JButton addButton = new JButton("Add Product");
        JButton removeButton = new JButton("Remove Product");
        JButton updateButton = new JButton("Update Stock");
        JButton reportButton = new JButton("View Inventory");
        JButton historyButton = new JButton("View Stock History");

        buttonPanel.add(addButton);
        buttonPanel.add(removeButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(reportButton);
        buttonPanel.add(historyButton);

        // Main layout
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        mainPanel.add(buttonPanel, BorderLayout.NORTH);
        mainPanel.add(tableScrollPane, BorderLayout.CENTER);
        mainPanel.add(outputScrollPane, BorderLayout.SOUTH);

        add(mainPanel);

        // Button actions
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showAddProductDialog();
            }
        });

        removeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showRemoveProductDialog();
            }
        });

        updateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showUpdateStockDialog();
            }
        });

        reportButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateInventoryTable();
            }
        });

        historyButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showStockHistoryDialog();
            }
        });
    }

    private void showAddProductDialog() {
        JDialog dialog = new JDialog(this, "Add Product", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridLayout(7, 2, 10, 10));

        JLabel typeLabel = new JLabel("Product Type:");
        JComboBox<String> typeCombo = new JComboBox<>(new String[] { "Electronics", "Clothing" });
        JLabel idLabel = new JLabel("Product ID:");
        JTextField idField = new JTextField();
        JLabel nameLabel = new JLabel("Name:");
        JTextField nameField = new JTextField();
        JLabel priceLabel = new JLabel("Price:");
        JTextField priceField = new JTextField();
        JLabel quantityLabel = new JLabel("Quantity:");
        JTextField quantityField = new JTextField();
        JLabel extraLabel = new JLabel("Warranty (months) or Size:");
        JTextField extraField = new JTextField();
        JButton submitButton = new JButton("Add");
        JButton cancelButton = new JButton("Cancel");

        dialog.add(typeLabel);
        dialog.add(typeCombo);
        dialog.add(idLabel);
        dialog.add(idField);
        dialog.add(nameLabel);
        dialog.add(nameField);
        dialog.add(priceLabel);
        dialog.add(priceField);
        dialog.add(quantityLabel);
        dialog.add(quantityField);
        dialog.add(extraLabel);
        dialog.add(extraField);
        dialog.add(submitButton);
        dialog.add(cancelButton);

        submitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    String id = idField.getText();
                    String name = nameField.getText();
                    double price = Double.parseDouble(priceField.getText());
                    int quantity = Integer.parseInt(quantityField.getText());
                    String extra = extraField.getText();

                    if (id.isEmpty() || name.isEmpty() || price < 0 || quantity < 0) {
                        outputArea.setText("Invalid input. Ensure all fields are valid.");
                        return;
                    }

                    Product product;
                    if (typeCombo.getSelectedItem().equals("Electronics")) {
                        int warranty = Integer.parseInt(extra);
                        if (warranty < 0) {
                            outputArea.setText("Warranty months must be non-negative.");
                            return;
                        }
                        product = new Electronics(id, name, price, quantity, warranty);
                    } else {
                        if (extra.isEmpty()) {
                            outputArea.setText("Size cannot be empty for Clothing.");
                            return;
                        }
                        product = new Clothing(id, name, price, quantity, extra);
                    }

                    manager.addProduct(product);
                    outputArea.setText("Product added successfully!");
                    dialog.dispose();
                } catch (NumberFormatException ex) {
                    outputArea.setText("Invalid number format in price, quantity, or warranty.");
                }
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());
        dialog.setVisible(true);
    }

    private void showRemoveProductDialog() {
        String id = JOptionPane.showInputDialog(this, "Enter Product ID to remove:");
        if (id != null && !id.isEmpty()) {
            if (manager.removeProduct(id)) {
                outputArea.setText("Product removed successfully!");
            } else {
                outputArea.setText("Product not found!");
            }
        } else {
            outputArea.setText("Product ID cannot be empty.");
        }
    }

    private void showUpdateStockDialog() {
        String id = JOptionPane.showInputDialog(this, "Enter Product ID:");
        if (id == null || id.isEmpty()) {
            outputArea.setText("Product ID cannot be empty.");
            return;
        }
        Product product = manager.findProduct(id);
        if (product == null) {
            outputArea.setText("Product not found!");
            return;
        }
        try {
            String quantityStr = JOptionPane.showInputDialog(this, "Enter new stock quantity:");
            if (quantityStr == null)
                return;
            int quantity = Integer.parseInt(quantityStr);
            if (product.updateStock(quantity)) {
                outputArea.setText("Stock updated successfully!");
            } else {
                outputArea.setText("Stock update failed. Check quantity requirements.");
            }
        } catch (NumberFormatException e) {
            outputArea.setText("Invalid quantity format.");
        }
    }

    private void showStockHistoryDialog() {
        String id = JOptionPane.showInputDialog(this, "Enter Product ID for stock history:");
        if (id == null || id.isEmpty()) {
            outputArea.setText("Product ID cannot be empty.");
            return;
        }
        Product product = manager.findProduct(id);
        if (product == null) {
            outputArea.setText("Product not found!");
            return;
        }
        outputArea.setText("Stock History for " + ((BaseProduct) product).getName() + ":\n");
        for (String history : ((BaseProduct) product).getStockHistory()) {
            outputArea.append(history + "\n");
        }
    }

    private void updateInventoryTable() {
        tableModel.setRowCount(0); // Clear existing rows
        for (Product product : manager.getProducts()) {
            String details = "";
            if (product instanceof Electronics) {
                details = "Warranty: " + ((Electronics) product).getWarrantyMonths() + " months";
            } else if (product instanceof Clothing) {
                details = "Size: " + ((Clothing) product).getSize();
            }
            tableModel.addRow(new Object[] {
                    ((BaseProduct) product).getProductId(),
                    ((BaseProduct) product).getName(),
                    String.format("%.2f", ((BaseProduct) product).getPrice()),
                    ((BaseProduct) product).getQuantity(),
                    details
            });
        }
        outputArea.setText("Inventory report updated!");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            InventorySystemGUI gui = new InventorySystemGUI();
            gui.setVisible(true);
        });
    }
}