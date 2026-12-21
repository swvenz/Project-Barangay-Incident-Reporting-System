import java.util.Scanner;

public class Act2Main
{
    Scanner sc = new Scanner(System.in);

    // ---------------- MENU ----------------
    public void showMenu()
    {
        int Choose;

        System.out.println("--- TERMINAL OPTIONS ---");
        System.out.println("1. Simple Calculator");
        System.out.println("2. ATM Simulation");
        System.out.println("3. Prime and Composite Checker");
        System.out.println("4. Exit");
        System.out.println();

        System.out.print("Enter the number of your option: ");
        Choose = sc.nextInt();
        System.out.println();

        switch (Choose) {
            case 1:
                calculator();
                break;

            case 2:
                atm();
                break;

            case 3:
                primeChecker();
                break;

            case 4:
                System.out.println("Terminal off");
                System.exit(0);
                break;

            default:
                showMenu();
                break;
        }
    }

    // ---------------- 1. CALCULATOR ----------------
    public void calculator()
    {
        System.out.print("Enter 1st num: ");
        int num1 = sc.nextInt();

        System.out.print("Enter 2st num: ");
        int num2 = sc.nextInt();

        System.out.println("1. Add");
        System.out.println("2. Minus");
        System.out.println("3. Multiplay");
        System.out.println("4. Divide");
        System.out.println("Operation: ");
        int op = sc.nextInt();
        System.out.println();

        switch(op) {
            case 1:
                System.out.println("Final: " + (num1 + num2));
                System.out.println();
                break;
            case 2:
                System.out.println("Final: " + (num1 - num2));
                System.out.println();
                break;
            case 3:
                System.out.println("Final: " + (num1 * num2));
                System.out.println();
                break;
            case 4:
                System.out.println("Final: " + (num1 / num2));
                System.out.println();
                break;
            default:
                break;
        }

        System.out.print("Do you want to try again? [y]/[n]: ");
        char retryChoice = sc.next().charAt(0);
        System.out.println();

        if (retryChoice == 'y') {
            calculator();
        } else {
            showMenu();
        }
    }

    // ---------------- 2. ATM ----------------
    public void atm()
    {
        double balance = 10000;
        int choice;

        do{
            System.out.println("1. Check Balance");
            System.out.println("2. Deposit");
            System.out.println("3. Withdraw");
            System.out.println("4. Exit");

            System.out.print("Choose: ");
            choice = sc.nextInt();
            System.out.println();

            if (choice == 1) {
                System.out.println("Balance: PHP " + balance);
                System.out.println();
            }

            else if (choice == 2) {
                System.out.print("Deposit Amount: ");
                double amount = sc.nextDouble();
                balance += amount;
                System.out.println();
            }

            else if (choice == 3) {
                System.out.print("Withdraw Amount: ");
                double amount2 = sc.nextDouble();
                if (amount2 <= balance && amount2 > 0)
                    balance -= amount2;
                else
                    System.out.println("Insufficient Balance");
                    System.out.println();
            }

            else if (choice == 4) {
                System.out.println("4. Exit");
                System.out.println("Thank you");
            }

            else {
                System.out.println("Invalid Number");
            }

        } while (choice != 4);

        showMenu();
    }

    // ---------------- 3. PRIME AND COMPOSITE CHECKER ----------------
    public void primeChecker()
    {
        System.out.print("Enter number: ");
        int number = sc.nextInt();

        boolean prime = true;

        if (number <= 1) {
            prime = false;
        } else {
            for (int i = 2; i <= Math.sqrt(number); i++ ) {
                if (number % i == 0) {
                    prime = false;
                    break;
                }
            }
        }

        if (number <= 1) {
            System.out.println(number + " is neither prime nor composite");
            System.out.println();
        } else if (prime) {
            System.out.println(number + " is a prime");
            System.out.println();
        } else {
            System.out.println(number + " is a composite");
            System.out.println();
        }

        System.out.print("Do you want to try again? [y]/[n]: ");
        char retryChoice = sc.next().charAt(0);
        System.out.println();

        if (retryChoice == 'y') {
            primeChecker();
        } else {
            showMenu();
        }
    }
}