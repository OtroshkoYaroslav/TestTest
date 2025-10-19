package utils;

import java.util.Random;

public class TestUtils {
    private static final Random random = new Random();

    public static String generateRandomSearchQuery() {
        int digitCount = random.nextInt(3) + 2;
        StringBuilder query = new StringBuilder();
        
        for (int i = 0; i < digitCount; i++) {
            query.append(random.nextInt(10));
        }
        
        return query.toString();
    }

    public static int getRandomNumber(int min, int max) {
        return random.nextInt(max - min + 1) + min;
    }

    public static void wait(int milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
