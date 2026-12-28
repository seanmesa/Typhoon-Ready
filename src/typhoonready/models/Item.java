package typhoonready.models;

/**
 * A supply in the shop.
 *
 * @param need  household need that makes this essential (meds, infant, pet), or null
 * @param kind  essential | optional | waste
 */
public record Item(String id, String name, int price, String description, boolean gobag, String need,
                   String kind) {
}
