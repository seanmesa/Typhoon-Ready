package typhoonready.models;

import java.util.List;

/** One member of the household. Pets count as members but are not people. */
public class Member {
    private static final int MAX_HEALTH = 100;

    private final String name;
    private final String role;          // sprite and effect key: nanay, tatay, lola, baby, pwd, dog
    private final List<String> needs;
    private final String description;
    private final boolean person;
    private int health = MAX_HEALTH;

    public Member(String name, String role, List<String> needs, String description, boolean person) {
        this.name = name;
        this.role = role;
        this.needs = List.copyOf(needs);
        this.description = description;
        this.person = person;
    }

    public Member(String name, String role, List<String> needs, String description) {
        this(name, role, needs, description, true);
    }

    public Member(String name, String role, String description) {
        this(name, role, List.of(), description, true);
    }

    public String getName() {
        return name;
    }

    /** The last word of the name, e.g. "Rosa" for "Nanay Rosa". */
    public String shortName() {
        String[] parts = name.trim().split("\\s+");
        return parts[parts.length - 1];
    }

    public String getRole() {
        return role;
    }

    public List<String> getNeeds() {
        return needs;
    }

    public String getDescription() {
        return description;
    }

    public boolean isPerson() {
        return person;
    }

    public int getHealth() {
        return health;
    }

    public boolean isCritical() {
        return health <= 0;
    }

    /** Apply a health change, clamped to 0-100. Returns the change actually applied. */
    public int changeHealth(int amount) {
        int before = health;
        health = Math.max(0, Math.min(MAX_HEALTH, health + amount));
        return health - before;
    }
}
