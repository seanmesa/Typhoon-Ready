package typhoonready.models;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Holds purchased items, the budget, and the go-bag contents. Every mutation validates its input. */
public class Inventory {
    private final Map<String, Item> catalog;
    private final int budget;
    private final Map<String, Integer> items = new LinkedHashMap<>();
    private final Set<String> gobag = new LinkedHashSet<>();

    public Inventory(Map<String, Item> catalog, int budget) {
        if (budget < 0) {
            throw new IllegalArgumentException("Budget cannot be negative.");
        }
        this.catalog = catalog;
        this.budget = budget;
    }

    // --- helpers -----------------------------------------------------------
    private Item item(String itemId) {
        Item item = catalog.get(itemId);
        if (item == null) {
            throw new InventoryException("No such item: " + itemId);
        }
        return item;
    }

    public int getBudget() {
        return budget;
    }

    public int spent() {
        int total = 0;
        for (Map.Entry<String, Integer> e : items.entrySet()) {
            total += catalog.get(e.getKey()).price() * e.getValue();
        }
        return total;
    }

    public int moneyLeft() {
        return budget - spent();
    }

    public int count(String itemId) {
        return items.getOrDefault(itemId, 0);
    }

    public boolean has(String itemId) {
        return count(itemId) > 0;
    }

    /** Owned item ids, in catalog order. */
    public List<String> ownedIds() {
        List<String> result = new ArrayList<>();
        for (String id : catalog.keySet()) {
            if (count(id) > 0) {
                result.add(id);
            }
        }
        return result;
    }

    // --- shopping ----------------------------------------------------------
    public Item buy(String itemId) {
        Item item = item(itemId);
        if (item.price() > moneyLeft()) {
            throw new InventoryException.InsufficientFunds(
                    "Not enough budget for " + item.name() + " (needs ₱" + item.price()
                            + ", you have ₱" + moneyLeft() + ").");
        }
        items.merge(itemId, 1, Integer::sum);
        return item;
    }

    public Item refund(String itemId) {
        Item item = item(itemId);
        if (!has(itemId)) {
            throw new InventoryException.ItemNotOwned("You have no " + item.name() + " to return.");
        }
        int left = items.get(itemId) - 1;
        if (left == 0) {
            items.remove(itemId);
            gobag.remove(itemId);
        } else {
            items.put(itemId, left);
        }
        return item;
    }

    /** Consume an item during the storm. Returns false when there is none left. */
    public boolean use(String itemId, int amount) {
        if (!has(itemId)) {
            return false;
        }
        int left = Math.max(0, items.get(itemId) - amount);
        if (left == 0) {
            items.remove(itemId);
        } else {
            items.put(itemId, left);
        }
        return true;
    }

    public boolean use(String itemId) {
        return use(itemId, 1);
    }

    // --- go-bag ------------------------------------------------------------
    public void pack(String itemId) {
        Item item = item(itemId);
        if (!item.gobag()) {
            throw new InventoryException.NotGoBagItem(item.name() + " doesn't go in the go-bag.");
        }
        if (!has(itemId)) {
            throw new InventoryException.ItemNotOwned("Buy " + item.name() + " before packing it.");
        }
        gobag.add(itemId);
    }

    public void unpack(String itemId) {
        gobag.remove(itemId);
    }

    /** Pack or unpack an item. Returns true when the item ends up packed. */
    public boolean togglePack(String itemId) {
        if (gobag.contains(itemId)) {
            unpack(itemId);
            return false;
        }
        pack(itemId);
        return true;
    }

    public boolean isPacked(String itemId) {
        return gobag.contains(itemId) && has(itemId);
    }

    public List<String> gobagIds() {
        List<String> result = new ArrayList<>();
        for (String id : catalog.keySet()) {
            if (isPacked(id)) {
                result.add(id);
            }
        }
        return result;
    }

    public List<String> gobagCandidates() {
        List<String> result = new ArrayList<>();
        for (String id : ownedIds()) {
            if (catalog.get(id).gobag()) {
                result.add(id);
            }
        }
        return result;
    }
}
