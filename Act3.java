import java.util.ArrayList;
import java.util.Scanner;

public class Act3 {

    static Scanner input = new Scanner(System.in);
    static ArrayList<String> passwords = new ArrayList<>();

    static final int MIN_LENGTH = 8;
    static final int MAX_LENGTH = 12;
    static final int MIN_UPPERCASE = 1;
    static final int MIN_SPECIAL = 1;

    public static void main(String[] args) {
        String choice;

        do {
            System.out.println("\n===== MENU =====");
            System.out.println("1. Consonant and Vowel Counter");
            System.out.println("2. Palindrome Checker");
            System.out.println("3. Password Validator");
            System.out.println("4. Exit");
            System.out.print("Enter choice: ");
            choice = input.nextLine();
            System.out.println();

            switch (choice) {
                case "1":
                    countLetters();
                    break;
                case "2":
                    checkPalindrome();
                    break;
                case "3":
                    managePassword();
                    break;
                case "4":
                    System.out.println("Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        } while (!choice.equals("4"));
    }

    static void countLetters() {
        System.out.print("Enter text: ");
        String text = input.nextLine().toLowerCase();
        int vowels = 0;
        int consonants = 0;

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);

            if (c >= 'a' && c <= 'z') {
                if (c == 'a' || c == 'e' || c == 'i' || c == 'o' || c == 'u') {
                    vowels++;
                } else {
                    consonants++;
                }
            }
        }

        System.out.println("Vowels: " + vowels);
        System.out.println("Consonants: " + consonants);
    }

    static void checkPalindrome() {
        System.out.print("Enter a word or phrase: ");
        String text = input.nextLine();
        String clean = text.toLowerCase().replaceAll("[^a-z0-9]", "");
        String reversed = "";

        for (int i = clean.length() - 1; i >= 0; i--) {
            reversed += clean.charAt(i);
        }

        if (clean.isEmpty()) {
            System.out.println("Please enter letters or numbers.");
        } else if (clean.equals(reversed)) {
            System.out.println("It is a palindrome.");
        } else {
            System.out.println("It is not a palindrome.");
        }
    }

    static void managePassword() {
        if (passwords.isEmpty()) {
            System.out.println("\nCreate your password.");
        } else {
            System.out.print("Do you want to change your password? (y/n): ");
            if (!input.nextLine().equalsIgnoreCase("y")) {
                return;
            }
        }

        showRules();
        System.out.print("Enter new password: ");
        String password = input.nextLine();

        try {
            validatePassword(password);
            passwords.add(password);
            System.out.println("Password saved successfully.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static void showRules() {
        System.out.println("\nPassword Rules:");
        System.out.println("- " + MIN_LENGTH + " to " + MAX_LENGTH + " characters");
        System.out.println("- At least " + MIN_UPPERCASE + " uppercase letter");
        System.out.println("- At least " + MIN_SPECIAL + " special character");
        System.out.println("- No spaces");
        System.out.println("- Must not be a password you used before");
    }

    static void validatePassword(String password) {
        int uppercase = 0;
        int special = 0;

        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);

            if (Character.isUpperCase(c)) {
                uppercase++;
            } else if (!Character.isLetterOrDigit(c)) {
                special++;
            }
        }

        if (password.length() < MIN_LENGTH || password.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("Password must be 8 to 12 characters.");
        }
        if (password.contains(" ")) {
            throw new IllegalArgumentException("Password must not contain spaces.");
        }
        if (uppercase < MIN_UPPERCASE) {
            throw new IllegalArgumentException("Not enough uppercase letters.");
        }
        if (special < MIN_SPECIAL) {
            throw new IllegalArgumentException("Not enough special characters.");
        }
        if (passwords.contains(password)) {
            throw new IllegalArgumentException("Password was already used.");
        }
    }
}