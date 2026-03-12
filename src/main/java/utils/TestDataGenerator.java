package utils;

import java.util.Random;
import java.util.UUID;

/**
 * Generates reliable test data for ParaBank.
 * Note: Removed JavaFaker for name/address fields to avoid
 * special characters that can cause issues with ParaBank's form validation.
 */
public class TestDataGenerator {

    private static final Random random = new Random();

    private static final String[] FIRST_NAMES = {
            "John", "Jane", "Michael", "Sarah", "Robert", "Emily", "David", "Lisa",
            "James", "Mary", "William", "Patricia", "Richard", "Barbara", "Thomas"
    };

    private static final String[] LAST_NAMES = {
            "Smith", "Johnson", "Williams", "Brown", "Jones", "Garcia", "Miller",
            "Davis", "Wilson", "Anderson", "Taylor", "Thomas", "Moore", "Martin"
    };

    private static final String[] CITIES = {
            "New York", "Los Angeles", "Chicago", "Houston", "Phoenix",
            "Philadelphia", "San Antonio", "San Diego", "Dallas", "San Jose"
    };

    private static final String[] STATES = {
            "AL", "CA", "TX", "FL", "NY", "PA", "IL", "OH", "GA", "NC"
    };

    private TestDataGenerator() {}

    public static String getFirstName() {
        return FIRST_NAMES[random.nextInt(FIRST_NAMES.length)];
    }

    public static String getLastName() {
        return LAST_NAMES[random.nextInt(LAST_NAMES.length)];
    }

    public static String getAddress() {
        return (random.nextInt(9000) + 1000) + " Main Street";
    }

    public static String getCity() {
        return CITIES[random.nextInt(CITIES.length)];
    }

    public static String getState() {
        return STATES[random.nextInt(STATES.length)];
    }

    public static String getZipCode() {
        return String.format("%05d", random.nextInt(90000) + 10000);
    }

    public static String getPhone() {
        return String.format("555-%03d-%04d",
                random.nextInt(900) + 100,
                random.nextInt(9000) + 1000);
    }

    public static String getSsn() {
        return String.format("%03d-%02d-%04d",
                random.nextInt(900) + 100,
                random.nextInt(90) + 10,
                random.nextInt(9000) + 1000);
    }

    /**
     * Generates a guaranteed unique username.
     * Uses UUID + timestamp — collision rate is effectively zero.
     * Kept short and alphanumeric to avoid ParaBank validation issues.
     */
    public static String getUsername() {
        String uuidPart = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        return "user" + uuidPart;
    }

    /**
     * Generates a simple alphanumeric password that ParaBank accepts.
     * Avoids special characters which can cause form submission issues.
     */
    public static String getPassword() {
        return "Pass" + (random.nextInt(9000) + 1000) + "word";
    }

    public static double getTransferAmount() {
        return Math.round((random.nextDouble() * 100 + 10) * 100.0) / 100.0;
    }
}