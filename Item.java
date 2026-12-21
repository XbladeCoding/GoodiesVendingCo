/** *
 * Represents an item in the vending machine.
 * Has attributes for the item's name, quantity, selling price, and cost per case.
 * Has methods to check availability, deplete stock, restock, and retrieve item details.
 */
public class Item {
    private String name;
    private int quantity;
    private double sellPrice;
    private double costPerCase;

    public Item(String name, int quantity, double sellPrice, double costPerCase) {
        this.name = name;
        this.quantity = quantity;
        this.sellPrice = sellPrice;
        this.costPerCase = costPerCase;
    }

    public String getName() {
        return name;
    }

    public boolean isAvailable() {
        return quantity > 0;
    }

    public int getQuantity() {
        return quantity;
    }

    public void deplete(int amount) {
        if (amount <= quantity) {
            quantity -= amount;
        } else {
            System.out.println("Insufficient stock available.");
        }
    }

    public void restock(int amount) {
        quantity += amount;
    }

    public double getSellPrice() {
        return sellPrice;
    }

    public double getCostPerCase() {
        return costPerCase;
    }

    @Override
    public String toString() {
        return "Item{" +
                "name='" + name + '\'' +
                ", quantity=" + quantity +
                ", sellPrice=" + sellPrice +
                ", costPerCase=" + costPerCase +
                '}';
    }
}
