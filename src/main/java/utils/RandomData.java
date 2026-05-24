package utils;

import java.util.List;
import java.util.Random;
import java.util.UUID;

public class RandomData {

    private static final Random RANDOM = new Random();

    private static final String DEFAULT_USERNAME_PREFIX = "user";

    private static final List<String> FIRST_NAMES = List.of(
            "Darya", "Anna", "Maria", "Sofia", "Alina"
    );

    private static final List<String> LAST_NAMES = List.of(
            "Der", "Ivanova", "Petrova", "Smirnova", "Sidorova"
    );

    private RandomData() {
    }

    public static String generateUsername() {
        return generateUsername(DEFAULT_USERNAME_PREFIX);
    }

    public static String generateUsername(String prefix) {
        String username = prefix + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 8);

        return username.substring(0, Math.min(username.length(), 15));
    }

    public static String generateValidName() {
        return FIRST_NAMES.get(RANDOM.nextInt(FIRST_NAMES.size()))
                + " "
                + LAST_NAMES.get(RANDOM.nextInt(LAST_NAMES.size()));
    }

    public static double generateDepositAmount() {
        return 100.00 + RANDOM.nextInt(4000);
    }

    public static double generateTransferAmount() {
        return 100.00 + RANDOM.nextInt(900);
    }
}