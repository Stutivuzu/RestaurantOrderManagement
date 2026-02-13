import java.io.*;
import java.util.*;

// ==========================
// ABSTRACT CLASS (Abstraction)
// ==========================
abstract class Payment {
    protected double amount;

    public Payment(double amount) {
        this.amount = amount;
    }

    public abstract void processPayment();   // Must be overridden
}

// ==========================
// INHERITANCE + POLYMORPHISM (Method Overriding)
// ==========================
class CashPayment extends Payment {
    public CashPayment(double amount) {
        super(amount);
    }

    @Override
    public void processPayment() {
        System.out.println("Payment of $" + amount + " received in Cash.");
    }
}

class CardPayment extends Payment {
    public CardPayment(double amount) {
        super(amount);
    }

    @Override
    public void processPayment() {
        System.out.println("Payment of $" + amount + " processed via Card.");
    }
}

// ==========================
// Encapsulation
// ==========================
class MenuItem {
    private String name;
    private double price;

    public MenuItem(String name, double price) {
        this.name = name;
        this.price = price;
    }

    public String getName() { return name; }
    public double getPrice() { return price; }

    public void displayItem() {
        System.out.println(name + " - $" + price);
    }
}

// ==========================
// Category Class
// ==========================
class MenuCategory {
    private String categoryName;
    private List<MenuItem> items;

    public MenuCategory(String categoryName) {
        this.categoryName = categoryName;
        this.items = new ArrayList<>();
    }

    public String getCategoryName() { return categoryName; }
    public List<MenuItem> getItems() { return items; }

    public void addItem(MenuItem item) {
        items.add(item);
    }

    public void displayItems() {
        System.out.println("\n--- " + categoryName + " ---");
        for (int i = 0; i < items.size(); i++) {
            System.out.print((i + 1) + ". ");
            items.get(i).displayItem();
        }
    }
}

// ==========================
// Order Class (Polymorphism - Overloading)
// ==========================
class Order {
    private Map<MenuItem, Integer> orderItems;

    public Order() {
        orderItems = new LinkedHashMap<>();
    }

    // Method Overloading
    public void addItem(MenuItem item) {
        addItem(item, 1);
    }

    public void addItem(MenuItem item, int quantity) {
        orderItems.put(item, orderItems.getOrDefault(item, 0) + quantity);
    }

    public void updateItem(MenuItem item, int quantity) {
        if (quantity <= 0) {
            orderItems.remove(item);
        } else {
            orderItems.put(item, quantity);
        }
    }

    public double calculateTotal() {
        double total = 0;
        for (Map.Entry<MenuItem, Integer> entry : orderItems.entrySet()) {
            total += entry.getKey().getPrice() * entry.getValue();
        }
        return total;
    }

    public void displayOrder() {
        System.out.println("\n--- Order Summary ---");
        for (Map.Entry<MenuItem, Integer> entry : orderItems.entrySet()) {
            System.out.println(entry.getKey().getName() + " x " + entry.getValue()
                    + " = $" + (entry.getKey().getPrice() * entry.getValue()));
        }
        System.out.println("Total: $" + calculateTotal());
    }

    public Map<MenuItem, Integer> getOrderItems() {
        return orderItems;
    }
}

// ==========================
// MAIN SYSTEM CLASS
// ==========================
public class RestaurantOrderManagement {

    private static Scanner sc = new Scanner(System.in);
    private static List<MenuCategory> menu = new ArrayList<>();
    private static Order currentOrder = new Order();

    public static void main(String[] args) {
        initializeMenu();

        boolean exit = false;
        while (!exit) {
            System.out.println("\n==== Restaurant Management System ====");
            System.out.println("1. View Menu");
            System.out.println("2. Place Order");
            System.out.println("3. Modify Order");
            System.out.println("4. View Current Order");
            System.out.println("5. Checkout");
            System.out.println("6. Exit");
            System.out.print("Choose option: ");

            int choice = getIntInput();

            switch (choice) {
                case 1 -> displayMenu();
                case 2 -> placeOrder();
                case 3 -> modifyOrder();
                case 4 -> currentOrder.displayOrder();
                case 5 -> checkout();
                case 6 -> exit = true;
                default -> System.out.println("Invalid option!");
            }
        }
    }

    private static void initializeMenu() {
        MenuCategory starters = new MenuCategory("Starters");
        starters.addItem(new MenuItem("Spring Rolls", 5));
        starters.addItem(new MenuItem("Garlic Bread", 4));

        MenuCategory main = new MenuCategory("Main Course");
        main.addItem(new MenuItem("Grilled Chicken", 12));
        main.addItem(new MenuItem("Pasta", 10));

        MenuCategory desserts = new MenuCategory("Desserts");
        desserts.addItem(new MenuItem("Cake", 6));
        desserts.addItem(new MenuItem("Ice Cream", 4));

        MenuCategory beverages = new MenuCategory("Beverages");
        beverages.addItem(new MenuItem("Coke", 2));
        beverages.addItem(new MenuItem("Juice", 3));

        menu.add(starters);
        menu.add(main);
        menu.add(desserts);
        menu.add(beverages);
    }

    private static void displayMenu() {
        for (MenuCategory category : menu) {
            category.displayItems();
        }
    }

    private static void placeOrder() {
        displayMenu();
        System.out.print("Select category (1-4): ");
        int cat = getIntInput() - 1;

        if (cat < 0 || cat >= menu.size()) {
            System.out.println("Invalid category!");
            return;
        }

        MenuCategory selected = menu.get(cat);
        selected.displayItems();

        System.out.print("Select item number: ");
        int itemIndex = getIntInput() - 1;

        if (itemIndex < 0 || itemIndex >= selected.getItems().size()) {
            System.out.println("Invalid item!");
            return;
        }

        System.out.print("Enter quantity: ");
        int qty = getIntInput();

        if (qty <= 0) {
            System.out.println("Invalid quantity!");
            return;
        }

        currentOrder.addItem(selected.getItems().get(itemIndex), qty);
        System.out.println("Item added successfully!");
    }

    private static void modifyOrder() {
        currentOrder.displayOrder();
        System.out.print("Enter item name to modify: ");
        String name = sc.nextLine();

        MenuItem found = null;
        for (MenuItem item : currentOrder.getOrderItems().keySet()) {
            if (item.getName().equalsIgnoreCase(name)) {
                found = item;
                break;
            }
        }

        if (found == null) {
            System.out.println("Item not found!");
            return;
        }

        System.out.print("Enter new quantity (0 to remove): ");
        int qty = getIntInput();
        currentOrder.updateItem(found, qty);
        System.out.println("Order updated.");
    }

    private static void checkout() {
        if (currentOrder.getOrderItems().isEmpty()) {
            System.out.println("No items in order!");
            return;
        }

        currentOrder.displayOrder();
        double total = currentOrder.calculateTotal();

        if (total > 50) {
            System.out.println("10% discount applied!");
            total *= 0.9;
        }

        System.out.println("Final Amount: $" + total);

        System.out.println("Choose Payment Method:");
        System.out.println("1. Cash");
        System.out.println("2. Card");

        int choice = getIntInput();
        Payment payment = null;

        switch (choice) {
            case 1 -> payment = new CashPayment(total);
            case 2 -> payment = new CardPayment(total);
            default -> System.out.println("Invalid payment method!");
        }

        if (payment != null) {
            payment.processPayment();   // Polymorphism (Runtime)
            saveToFile(total);
            System.out.println("Order saved successfully!");
            currentOrder = new Order();
        }
    }

    private static void saveToFile(double total) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("orders.txt", true))) {
            writer.write("Order Details:\n");
            for (Map.Entry<MenuItem, Integer> entry : currentOrder.getOrderItems().entrySet()) {
                writer.write(entry.getKey().getName() + " x " + entry.getValue() + "\n");
            }
            writer.write("Total Paid: $" + total + "\n");
            writer.write("-------------------------\n");
        } catch (IOException e) {
            System.out.println("Error saving file: " + e.getMessage());
        }
    }

    private static int getIntInput() {
        while (true) {
            try {
                return Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.print("Invalid input! Enter a number: ");
            }
        }
    }
}
