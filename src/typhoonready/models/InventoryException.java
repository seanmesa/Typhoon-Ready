package typhoonready.models;

/** Base class for inventory errors. Its message is shown to the player as a toast. */
public class InventoryException extends RuntimeException {
    public InventoryException(String message) {
        super(message);
    }

    /** Not enough money left for the item. */
    public static class InsufficientFunds extends InventoryException {
        public InsufficientFunds(String message) {
            super(message);
        }
    }

    /** The player does not own the item. */
    public static class ItemNotOwned extends InventoryException {
        public ItemNotOwned(String message) {
            super(message);
        }
    }

    /** The item cannot go in the go-bag. */
    public static class NotGoBagItem extends InventoryException {
        public NotGoBagItem(String message) {
            super(message);
        }
    }
}
