import java.util.ArrayList;
import java.util.Scanner;

public class StoreTester {
    // Tester class to drive the operation
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        // Create a customer with a name and wallet money
        Customer customer = new Customer("John Doe", 100);

        // Create an inventory of ItemList objects
        ArrayList<ItemList> inventory = new ArrayList<>();

        // Load the inventory from the data3.txt file
        Store store = new Store(customer, inventory);
        store.loadInventory();

        System.out.println("Welcome to the Vending Machine!");
        System.out.println("Customer: " + customer.getName() + ", Wallet Money: $" + customer.getWalletMoney());
        System.out.println();
        
        boolean exit = false;
        while (!exit) {
            // List Operations
            System.out.println("1. Shop food");
            System.out.println("2. View cart");
            System.out.println("3. Checkout");
            System.out.println("4. Exit");
            System.out.print("Enter your choice: ");
            String input = scanner.next();

            if (input != null && !input.trim().isEmpty()) {
                switch (input) {
                    case "1":
                        store.shopFood(scanner);
                        break;
                    case "2":
                        System.out.println();
                        store.viewCart();
                        // System.out.println("Remove an item from the cart? (yes/no)");
                        // String removeItem = scanner.nextLine();
                        // if (removeItem.equalsIgnoreCase("yes")) {
                        //     System.out.print("Enter the item number to remove: ");
                        //     int itemIndex = scanner.nextInt();
                        //     store.removeFromCart(itemIndex);
                        // } else {
                        //     System.out.println("No items removed from the cart.");
                        // }
                        System.out.println();
                        break;
                    case "3":
                        System.out.println();
                        store.checkout();
                        break;
                    case "4":
                        System.out.println("Thank you for visiting the Vending Machine!");
                        exit = true;
                        break;
                    default:
                        System.out.println("Invalid option. Please try again.");
                }
            }
        }

        // scanner.close();
    }
}
