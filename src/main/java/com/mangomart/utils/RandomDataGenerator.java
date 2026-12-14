package com.mangomart.utils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Makes random but realistic test data.
 * Set -Drandom.seed=123 (or random.seed in config.properties) to get the same data every run.
 */
public final class RandomDataGenerator {

    private static final Random RANDOM = createRandom();

    private static final String[] FIRST_NAMES = {
        "Aarav", "Vivaan", "Aditya", "Ishaan", "Rohan", "Kabir", "Arjun", "Karan",
        "Ananya", "Diya", "Isha", "Kavya", "Meera", "Neha", "Priya", "Riya", "Sanya", "Tara"
    };
    private static final String[] LAST_NAMES = {
        "Sharma", "Verma", "Gupta", "Singh", "Patel", "Mehta", "Iyer", "Nair",
        "Reddy", "Joshi", "Kapoor", "Malhotra", "Bose", "Chopra", "Desai", "Kulkarni"
    };
    private static final String[] STREETS = {
        "MG Road", "Park Street", "Residency Road", "Lake View Lane", "Station Road",
        "Gandhi Nagar", "Nehru Colony", "Rose Garden Road", "Temple Street", "Market Lane"
    };
    private static final String[] CITIES = {
        "Pune", "Mumbai", "Delhi", "Bengaluru", "Chennai", "Kolkata", "Lucknow", "Kanpur", "Jaipur", "Hyderabad"
    };
    /** Well-known public TEST card numbers (16 digits). They are not real cards. */
    private static final String[] TEST_CARDS = {
        "4242424242424242", "4111111111111111", "5555555555554444",
        "6011111111111117", "5105105105105100"
    };
    private static final String[] UPI_BANKS = {"okaxis", "oksbi", "okhdfcbank", "ybl"};
    private static final String ALPHANUM = "abcdefghijkmnpqrstuvwxyzABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private RandomDataGenerator() { }

    private static Random createRandom() {
        String seed = ConfigReader.get("random.seed", "");
        return seed.isEmpty() ? new Random() : new Random(Long.parseLong(seed));
    }

    /** Random whole number between min and max, both included. */
    public static int between(int min, int max) {
        return min + RANDOM.nextInt(max - min + 1);
    }

    public static <T> T pick(T[] items) {
        return items[RANDOM.nextInt(items.length)];
    }

    public static <T> List<T> pickSome(List<T> items, int count) {
        List<T> copy = new ArrayList<>(items);
        Collections.shuffle(copy, RANDOM);
        return new ArrayList<>(copy.subList(0, Math.min(count, copy.size())));
    }

    public static String firstName() { return pick(FIRST_NAMES); }

    public static String lastName() { return pick(LAST_NAMES); }

    public static String email(String first, String last) {
        return (first + "." + last + between(1000, 9999) + "@example.com").toLowerCase();
    }

    /** 10 characters, always has an upper-case letter, a lower-case letter and a digit. */
    public static String password() {
        StringBuilder sb = new StringBuilder("Aa1");
        while (sb.length() < 10) {
            sb.append(ALPHANUM.charAt(RANDOM.nextInt(ALPHANUM.length())));
        }
        List<Character> chars = new ArrayList<>();
        for (char c : sb.toString().toCharArray()) {
            chars.add(c);
        }
        Collections.shuffle(chars, RANDOM);
        StringBuilder out = new StringBuilder();
        for (char c : chars) {
            out.append(c);
        }
        return out.toString();
    }

    /** Indian mobile number: 10 digits starting with 6-9. */
    public static String phone() {
        StringBuilder sb = new StringBuilder(String.valueOf(between(6, 9)));
        for (int i = 0; i < 9; i++) {
            sb.append(between(0, 9));
        }
        return sb.toString();
    }

    public static String streetAddress() {
        return between(1, 999) + ", " + pick(STREETS);
    }

    public static String city() { return pick(CITIES); }

    /** 6-digit PIN code that does not start with 0. */
    public static String pin() {
        StringBuilder sb = new StringBuilder(String.valueOf(between(1, 9)));
        for (int i = 0; i < 5; i++) {
            sb.append(between(0, 9));
        }
        return sb.toString();
    }

    public static String cardNumber() { return pick(TEST_CARDS); }

    /** Expiry as MM/YY, always in the future (1 to 5 years from now). */
    public static String cardExpiry() {
        int month = between(1, 12);
        int year = (LocalDate.now().getYear() + between(1, 5)) % 100;
        return String.format("%02d/%02d", month, year);
    }

    public static String cvv() { return String.valueOf(between(100, 999)); }

    public static String upiId(String first) {
        return first.toLowerCase() + between(10, 99) + "@" + pick(UPI_BANKS);
    }
}
