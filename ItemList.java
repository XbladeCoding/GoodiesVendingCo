import java.util.ArrayList;

public class ItemList {
    private String name;
    private ArrayList<Item> items;

    public ItemList(String name, ArrayList<Item> itms) {
        this.name = name;
        this.items = itms;
    }

    public String getName() {
        return name;
    }

    public Item getItems(int index) {
        return items.get(index);
    }

    public ArrayList<Item> getItems() {
        return items;
    }

    public void addItem(Item item) {
        items.add(item);
    }
}