import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class UsernameChecker {
    private ConcurrentHashMap<String, String> users; // username -> userId
    private ConcurrentHashMap<String, AtomicInteger> attempts; // username -> attempts

    public UsernameChecker() {
        users = new ConcurrentHashMap<>();
        attempts = new ConcurrentHashMap<>();
    }

    // Check availability
    public boolean checkAvailability(String username) {
        // Increment attempt count atomically
        attempts.putIfAbsent(username, new AtomicInteger(0));
        attempts.get(username).incrementAndGet();

        return !users.containsKey(username);
    }

    // Suggest alternatives
    public List<String> suggestAlternatives(String username) {
        List<String> suggestions = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            String newUsername = username + i;
            if (!users.containsKey(newUsername)) suggestions.add(newUsername);
        }
        suggestions.add(username.replace("_", ".")); // simple variation
        return suggestions;
    }

    // Register username
    public boolean register(String username, String userId) {
        if (checkAvailability(username)) {
            users.put(username, userId);
            return true;
        }
        return false;
    }

    // Most attempted username
    public String getMostAttempted() {
        return attempts.entrySet().stream()
                .max(Comparator.comparingInt(e -> e.getValue().get()))
                .map(Map.Entry::getKey)
                .orElse(null);
    }

    public static void main(String[] args) {
        UsernameChecker checker = new UsernameChecker();

        checker.register("john_doe", "user123");
        System.out.println(checker.checkAvailability("john_doe")); // false
        System.out.println(checker.checkAvailability("jane_smith")); // true
        System.out.println(checker.suggestAlternatives("john_doe")); // [john_doe1, john_doe2, ..., john.doe]

        System.out.println(checker.getMostAttempted());
    }
}
