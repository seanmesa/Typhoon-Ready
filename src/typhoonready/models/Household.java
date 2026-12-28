package typhoonready.models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.function.Supplier;

/** A family the player must keep safe. */
public class Household {

    /** Factories for the special members; a new Member is made for every household. */
    private static final List<Supplier<Member>> SPECIAL_MEMBERS = List.of(
            () -> new Member("Lola Ising", "lola", List.of("meds", "elderly"),
                    "Senior citizen with hypertension; needs her maintenance meds."),
            () -> new Member("Baby Mika", "baby", List.of("infant"),
                    "8 months old; needs milk, diapers and clean water."),
            () -> new Member("Kuya Jun", "pwd", List.of("pwd"),
                    "Uses a wheelchair; needs early evacuation and an accessible route."),
            () -> new Member("Bantay", "dog", List.of("pet"),
                    "The family dog; needs a leash, food and water.", false));

    private final List<Member> members;

    public Household(List<Member> members) {
        if (members == null || members.isEmpty()) {
            throw new IllegalArgumentException("A household needs at least one member.");
        }
        this.members = new ArrayList<>(members);
    }

    /** Nanay and Tatay plus 1-2 random members with special needs. */
    public static Household generate(Random rng) {
        List<Member> members = new ArrayList<>();
        members.add(new Member("Nanay Rosa", "nanay", "You plan together with her for the family."));
        members.add(new Member("Tatay Ben", "tatay", "Strong, and usually the one who fixes the house."));
        int count = rng.nextBoolean() ? 1 : 2;
        List<Supplier<Member>> pool = new ArrayList<>(SPECIAL_MEMBERS);
        Collections.shuffle(pool, rng);
        for (Supplier<Member> factory : pool.subList(0, count)) {
            members.add(factory.get());
        }
        return new Household(members);
    }

    // --- queries -----------------------------------------------------------
    public List<Member> getMembers() {
        return Collections.unmodifiableList(members);
    }

    public List<Member> people() {
        List<Member> result = new ArrayList<>();
        for (Member m : members) {
            if (m.isPerson()) {
                result.add(m);
            }
        }
        return result;
    }

    public int peopleCount() {
        return people().size();
    }

    public Set<String> needs() {
        Set<String> result = new LinkedHashSet<>();
        for (Member m : members) {
            result.addAll(m.getNeeds());
        }
        return result;
    }

    public boolean hasNeed(String need) {
        return needs().contains(need);
    }

    /** The member with this role, or null when there is none. */
    public Member byRole(String role) {
        for (Member m : members) {
            if (m.getRole().equals(role)) {
                return m;
            }
        }
        return null;
    }

    public double averageHealth() {
        double total = 0;
        for (Member m : members) {
            total += m.getHealth();
        }
        return total / members.size();
    }

    /** The first member whose health reached 0, or null. */
    public Member criticalMember() {
        for (Member m : members) {
            if (m.isCritical()) {
                return m;
            }
        }
        return null;
    }

    // --- mutations ---------------------------------------------------------
    public void changeHealthAll(int amount) {
        for (Member m : members) {
            m.changeHealth(amount);
        }
    }

    /** Change health for the member with role. Returns false when there is no such member. */
    public boolean changeHealthRole(String role, int amount) {
        Member member = byRole(role);
        if (member == null) {
            return false;
        }
        member.changeHealth(amount);
        return true;
    }
}
