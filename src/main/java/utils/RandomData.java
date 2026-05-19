package utils;

public class RandomData {

    public static String generateUsername(String prefix) {
        return prefix + System.currentTimeMillis() % 100000;
    }
}