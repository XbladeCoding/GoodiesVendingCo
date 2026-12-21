/**
 * At this stage, your application should be able to have
 * 1. A menu for the customer.
 * 2. The customer selects the following products and your application should display information relevant to the purchase and the interaction with the shopper.
 * 3. After the purchase is done, it prints messages related to what is updated in the background/backend. These are only messages and I am not expecting the updates to take place yet.
 * Authors: Rohan B and Graydon R, as part of the Goodies Vending Co.
 * Date of Completion: 12/20/2026
 * Language: Java 21.0.13.1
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
}