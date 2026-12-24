/**
 * Reading from the data file can be part of the Final Implementation. At this stage, it is more important that you implement the Business aspect of the application.
 * a. Start your application by reading the raw data from the data.txt file to the content array.
 * b. Display the raw data line by line.
 * c. Display the content of the array in well-aligned rows and columns 
 * d. Select the "Business" 
 * e. Select the "Inventory" 
 * 
 * Author: Rohan B, Graydon R
 */

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Scanner;

public class Store {
    private Customer guest;
    private ArrayList<ItemList> inventory;
    private static final String INVENTORY_FILE = "data3.txt";

    public Store(Customer guest, ArrayList<ItemList> inventory) {
        this.guest = guest;
        this.inventory = inventory;
    }

    public Item getItem(int categoryIndex, int itemIndex) {
        if (categoryIndex < 1 || categoryIndex > inventory.size()) {
            System.out.println("Invalid category index.");
            return null;
        }

        ItemList itemList = inventory.get(categoryIndex - 1);

        if (itemIndex < 1 || itemIndex > itemList.getItems().size()) {
            System.out.println("Invalid item index.");
            return null;
        }

        return itemList.getItems().get(itemIndex - 1);
    }

    public void restock(Scanner scanner) {
        System.out.println();
        viewInventory();
        System.out.println();
        System.out.print("Enter the category index and item index to restock (Example: 1,2): ");
        String restockInput = scanner.next();
        String[] restockParts = restockInput.split(",");
        System.out.println(restockInput);
        if (restockParts.length == 2) {
            int categoryIndex = Integer.parseInt(restockParts[0].trim());
            int itemIndex = Integer.parseInt(restockParts[1].trim());
            System.out.println();
            System.out.println("Enter the quantity to restock: ");
            int quantity = scanner.nextInt();
            if (categoryIndex < 1 || categoryIndex > inventory.size()) {
                System.out.println("Invalid category index.");
                return;
            }
            ItemList itemList = inventory.get(categoryIndex - 1);
            if (itemIndex < 1 || itemIndex > itemList.getItems().size()) {
                System.out.println("Invalid item index.");
                return;
            }
            if (quantity <= 0) {
                System.out.println("Quantity must be greater than zero.");
                return;
            }
            getItem(categoryIndex, itemIndex).restock(quantity);
            System.out.println();
            System.out.println("Restocked " + quantity + " units of " + getItem(categoryIndex, itemIndex).getName() + ".");
        } else {
            System.out.println("Invalid input format. Please use 'category, itemName'.");
        }
    }

    public void shopFood(Scanner scanner) {
        listFoodMenu();
        System.out.print("Select a category by number: ");
        int categoryIndex = scanner.nextInt();
        listItemsInCategory(categoryIndex);
        System.out.print("Select an item by number: ");
        int itemIndex = scanner.nextInt();
        System.out.print("Enter quantity: ");
        int quantity = scanner.nextInt();
        addToCart(categoryIndex, itemIndex, quantity);
    }

    public ArrayList<ItemList> getInventory() {
        return inventory;
    }

    public void listFoodMenu() {
        System.out.println("Food Menu:");
        for (int i = 0; i < inventory.size(); i++) {
            ItemList itemList = inventory.get(i);
            System.out.println((i + 1) + ". " + itemList.getName());
        }
    }

    public void listItemsInCategory(int categoryIndex) {
        if (categoryIndex < 1 || categoryIndex > inventory.size()) {
            System.out.println("Invalid category index.");
            return;
        }

        ItemList itemList = inventory.get(categoryIndex - 1);
        System.out.println("Items in " + itemList.getName() + ":");
        ArrayList<Item> items = itemList.getItems();
        for (int i = 0; i < items.size(); i++) {
            Item item = items.get(i);
            System.out.println((i + 1) + ". " + item.getName() + " - Price: $" + item.getSellPrice() + " - Quantity: " + item.getQuantity());
        }
    }

    public void addToCart(int categoryIndex, int itemIndex, int quantity) {
        if (categoryIndex < 1 || categoryIndex > inventory.size()) {
            System.out.println("Invalid category index.");
            return;
        }

        ItemList itemList = inventory.get(categoryIndex - 1);

        if (itemIndex < 1 || itemIndex > itemList.getItems().size()) {
            System.out.println("Invalid item index.");
            return;
        }

        Item item = itemList.getItems().get(itemIndex - 1);
        if (item.isAvailable()) {
            guest.addToCart(item.getName() + " X" + quantity + " - $" + item.getSellPrice() * quantity);
            guest.addCost(item.getSellPrice() * quantity);
            item.deplete(quantity);
            System.out.println(quantity + "x " + item.getName() + " added to cart.");
        } else {
            System.out.println("Item is out of stock.");
        }
    }

    public void viewCart() {
        System.out.println("Cart Contents:");
        for (String item : guest.getCart()) {
            System.out.println(item);
        }
        System.out.println("Total Cost: $" + guest.getTotalCost());
    }

    public void removeFromCart(int index) {
        if (index < 1 || index > guest.getCart().size()) {
            System.out.println("Invalid cart index.");
            return;
        }

        String itemDetails = guest.getCart().remove(index - 1);
        String[] parts = itemDetails.split(" X");
        String itemName = parts[0];
        int quantity = Integer.parseInt(parts[1].split(" - ")[0]);
        double itemPrice = Double.parseDouble(parts[1].split(" - ")[1].substring(1));

        guest.subtractCost(itemPrice);

        // Restock the item
        for (ItemList itemList : inventory) {
            for (Item item : itemList.getItems()) {
                if (item.getName().equals(itemName)) {
                    item.restock(quantity);
                    break;
                }
            }
        }

        System.out.println(quantity + "x " + itemName + " removed from cart.");
    }

    public void checkout() {
        double totalCost = guest.getTotalCost();
        if (totalCost > guest.getWalletMoney()) {
            System.out.println("Insufficient funds in wallet. Please remove items from cart.");
            return;
        }

        guest.withdrawMoney(totalCost);
        System.out.println("Checkout successful! Total Cost: $" + totalCost);
        System.out.println("Remaining Wallet Money: $" + guest.getWalletMoney());
        guest.getCart().clear();
        guest.addCost(-totalCost); // Reset total cost after checkout
    }

    public void loadInventory() {
        // Load the ItemList ArrayList inventory from data3.txt file
        // Logic: When there is a new category, create a new ItemList object and add it to the inventory ArrayList.
        // When there is a new item, create a new Item object and add it to the current ItemList object.
        try {
            Scanner scanner = new Scanner(new File(INVENTORY_FILE));
            ItemList currentItemList = null;

            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) {
                    continue; // Skip empty lines
                }

                if (line.equals("end")) {
                    break; // Stop reading when "end" is encountered
                }

                if (line.split(",").length == 1) {
                    String categoryName = line.trim();
                    currentItemList = new ItemList(categoryName, new ArrayList<>());
                    inventory.add(currentItemList);
                } else if (currentItemList != null) {
                    String[] itemDetails = line.split(",");
                    if (itemDetails.length == 4) {
                        String itemName = itemDetails[0].trim();
                        double sellPrice = Double.parseDouble(itemDetails[3].trim());
                        int quantity = Integer.parseInt(itemDetails[1].trim());
                        double costPrice = Double.parseDouble(itemDetails[2].trim());
                        Item item = new Item(itemName, quantity, sellPrice, costPrice);
                        currentItemList.addItem(item);
                    }
                }
            }

            scanner.close();
        } catch (FileNotFoundException e) {
            System.out.println("Inventory file not found: " + INVENTORY_FILE);
        }
    }

    public void viewInventory() {
        System.out.println("Current Inventory:");
        for (ItemList itemList : inventory) {
            System.out.println("Category: " + itemList.getName());
            for (Item item : itemList.getItems()) {
                // Use prinf to format the output for better readability
                System.out.printf("  - %s: Price: $%.2f, Quantity: %d%n", item.getName(), item.getSellPrice(), item.getQuantity());
                // System.out.println("  - " + item.getName() + ": Price: $" + item.getSellPrice() + ", Quantity: " + item.getQuantity());
            }
        }
    }
}