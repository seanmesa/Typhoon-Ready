package typhoonready.models;

/**
 * A preparation task that costs hours.
 *
 * @param requiresItem  item that must be bought first, or null
 */
public record Task(String id, String name, int hours, String description, String requiresItem) {
}
