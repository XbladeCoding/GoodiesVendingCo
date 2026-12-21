import java.util.ArrayList;

/**
 * Represents a customer of the vending machine.
 * Has attributes for the customer's name and wallet money.
 * Has methods to retrieve customer details and withdraw money.
 */
public class Customer {
    private String name;
    private double walletMoney;
    private double totalCost;
    private ArrayList<String> cart;

    public Customer(String name, double walletMoney) {
        this.name = name;
        this.walletMoney = walletMoney;
        this.totalCost = 0.0;
        this.cart = new ArrayList<>();
    }

    public ArrayList<String> getCart() {
        return cart;
    }

    public void addToCart(String item) {
        cart.add(item);
    }

    public void removeFromCart(String item) {
        cart.remove(item);
    }

    public String getName() {
        return name;
    }

    public double getTotalCost() {
        return totalCost;
    }

    public void addCost(double cost) {
        totalCost += cost;
    }

    public void subtractCost(double cost) {
        totalCost -= cost;
    }

    public double getWalletMoney() {
        return walletMoney;
    }

    public void withdrawMoney(double amount) {
        if (amount <= walletMoney) {
            walletMoney -= amount;
        } else {
            System.out.println("Insufficient funds in wallet.");
        }
    }
}
