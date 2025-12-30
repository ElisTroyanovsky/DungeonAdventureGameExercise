package game;

import model.characters.Character;
import model.items.Item;
import model.items.Weapon;
import model.items.Armor;
import model.items.Potion;
import model.exceptions.InventoryFullException;
import model.exceptions.ItemNotFoundException;
import model.exceptions.InsufficientGoldException;
import model.exceptions.InvalidActionException;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * מחלקה המייצגת חנות במשחק.
 * מאפשרת קנייה ומכירה של פריטים.
 */
public class Shop {
    
    private String name;
    private ArrayList<Item> inventory;
    private HashMap<String, Integer> stock; // מיפוי שם פריט לכמות במלאי
    
    public Shop(String name) {
        this.name = name;
        this.inventory = new ArrayList<>();
        this.stock = new HashMap<>();
    }
    
    // ============================================================
    // ============================================================
    
    /**
     * מוסיף פריט לחנות עם כמות מסוימת.
     * 
     * @param item הפריט להוספה
     * @param quantity הכמות
     */
    public void addItemToShop(Item item, int quantity) {
        if(!inventory.contains(item)) {
            this.inventory.add(item);
        }

        if (!stock.containsKey(item.getName())) {
            this.stock.put(item.getName(), quantity);
        }
        else {
            this.stock.put(item.getName(), stock.get(item.getName()) + quantity);
        }
        // 1. הוסף את הפריט ל-inventory (אם לא קיים)
        // 2. עדכן את הכמות ב-stock (הוסף לכמות הקיימת או צור חדש)
    }
    
    /**
     * מחזיר רשימה של כל הפריטים הזמינים (שיש מהם במלאי).
     * 
     * @return רשימת פריטים זמינים
     */
    public ArrayList<Item> getAvailableItems() {
        ArrayList<Item> availableItems = new ArrayList<>();
        for (Item item : inventory) {
            if (stock.containsKey(item.getName())) {
                availableItems.add(item);
            }
        }
    return availableItems;
    }
    
    /**
     * מחזיר פריטים לפי קטגוריה (Weapon, Armor, Potion).
     * השתמש ב-instanceof.
     * 
     * @param category שם הקטגוריה ("weapon", "armor", "potion")
     * @return רשימת פריטים מהקטגוריה
     */
    public ArrayList<Item> getItemsByCategory(String category) {
        ArrayList<Item> catrgoryItems = new ArrayList<>();
        for (Item item : getAvailableItems()) {
            switch (category.toLowerCase()) {
                case "weapon":
                    if (item instanceof Weapon) catrgoryItems.add(item);
                    break;
                case "armor":
                    if (item instanceof Armor) catrgoryItems.add(item);
                    break;
                case "potion":
                    if (item instanceof Potion) catrgoryItems.add(item);
                    break;
            }
        }
        return catrgoryItems;
    }
    
    // ============================================================
    // ============================================================
    
    /**
     * השחקן קונה פריט מהחנות.
     * 
     * @param customer השחקן הקונה
     * @param itemName שם הפריט לקנייה
     * @return הפריט שנקנה
     * @throws ItemNotFoundException אם הפריט לא קיים בחנות
     * @throws InsufficientGoldException אם אין מספיק זהב
     * @throws InventoryFullException אם המלאי של השחקן מלא
     */
    public Item buyItem(Character customer, String itemName) 
            throws ItemNotFoundException, InsufficientGoldException, 
                   InventoryFullException {
        Item itemToBuy = null;
        for (Item item : inventory) {
            if (item.getName().equals(itemName)) {
                itemToBuy = item;
                break;
            }
        }

        if (itemToBuy == null || stock.getOrDefault(itemName, 0) <= 0) {
            throw new ItemNotFoundException(itemName);
        }

        int price = itemToBuy.getBuyPrice();
        if (customer.getGold() < price) {
            throw new InsufficientGoldException(price, customer.getGold());
        }

        // Perform transaction
        customer.spendGold(price);
        customer.addItem(itemToBuy);
        stock.put(itemName, stock.get(itemName) - 1);

        return itemToBuy;
    }
    
    /**
\     * השחקן מוכר פריט לחנות.
     * 
     * @param seller השחקן המוכר
     * @param itemName שם הפריט למכירה
     * @return כמות הזהב שהתקבלה
     * @throws ItemNotFoundException אם הפריט לא נמצא במלאי השחקן
     * @throws InvalidActionException אם הפריט לא ניתן למכירה
     */
    public int sellItem(Character seller, String itemName) 
            throws ItemNotFoundException {
        Item itemToSell = seller.removeItem(itemName);

        if (!itemToSell.isSellable()) {
            // Return item to seller and throw
            try {
                seller.addItem(itemToSell);
            } catch (InventoryFullException e) {
                // Should not happen
            }
            throw new ItemNotFoundException(itemName);
        }

        int sellPrice = itemToSell.getSellPrice();
        seller.addGold(sellPrice);

        // Add to shop inventory
        addItemToShop(itemToSell, 1);

        return sellPrice;
    }
    
    /**

     * מחזיר את כמות המלאי של פריט מסוים.
     * 
     * @param itemName שם הפריט
     * @return הכמות במלאי, או 0 אם לא קיים
     */
    public int getItemStock(String itemName) {
        return stock.get(itemName);
    }
    
    /**
     * מחשב את הערך הכולל של כל הפריטים בחנות.
     * 
     * @return הערך הכולל
     */
    public int getTotalValue() {
        // סכום של (מחיר קנייה * כמות) לכל פריט
        int totalValue = 0;
        for (Item item : inventory) {
            totalValue += item.getBuyPrice() * stock.get(item.getName());
        }
        return totalValue;
    }
    
    // ============================================================
    // ============================================================
    
    /**
     * מחזיר HashMap עם דוח מלאי: שם פריט -> מידע (מחיר וכמות).
     * 
     * @return HashMap של (String -> String) בפורמט "Price: X, Stock: Y"
     */
    public HashMap<String, String> getInventoryReport() {
        HashMap<String, String> inventoryReport = new HashMap<>();
        for (Item item : inventory) {
            inventoryReport.put(item.getName(), "Price: " + item.getBuyPrice() + ", Stock:  " + stock.get(item.getName()));
        }
        return inventoryReport;
    }
    
    /**
     * משווה מחירים בין קנייה למכירה.
     * 
     * @return HashMap של (String -> int[]) כאשר [0]=buyPrice, [1]=sellPrice
     */
    public HashMap<String, int[]> getPriceComparison() {
        HashMap<String, int[]> priceComparison = new HashMap<>();
        for (Item item : inventory) {
            priceComparison.put(item.getName(), new int[]{item.getBuyPrice(), item.getSellPrice()});
        }
        return priceComparison;
    }
    
    // Getters
    public String getName() {
        return name;
    }
    
    public int getUniqueItemCount() {
        return inventory.size();
    }
    
    public int getTotalItemCount() {
        int total = 0;
        for (int count : stock.values()) {
            total += count;
        }
        return total;
    }
    
    @Override
    public String toString() {
        return String.format("Shop: %s | Items: %d unique, %d total",
            name, getUniqueItemCount(), getTotalItemCount());
    }
}
