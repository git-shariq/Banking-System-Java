import java.util.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

class Transaction {
    private LocalDateTime timestamp;
    private String type;
    private double amount;
    public String description;

    public Transaction(String type, double amount, String description) {
        this.timestamp = LocalDateTime.now();
        this.type = type;
        this.amount = amount;
        this.description = description;
    }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return String.format("[%s] %s: $%.2f (%s)", timestamp.format(formatter), type, amount, description);
    }
}

abstract class Account {
    private static int nextAccountNumber = 1000;
    protected int accountNumber;
    protected double balance;
    public List<Transaction> transactionHistory;
    protected String accountType;

    public Account(String accountType) {
        this.accountNumber = nextAccountNumber++;
        this.balance = 0.0;
        this.transactionHistory = new ArrayList<>();
        this.accountType = accountType;
    }

    public int getAccountNumber() { return accountNumber; }
    public double getBalance() { return balance; }
    public String getAccountType() { return accountType; }

    public void deposit(double amount) {
        if (amount > 0) {
            balance += amount;
            transactionHistory.add(new Transaction("Deposit", amount, "Regular deposit"));
            System.out.println("Successfully deposited $" + amount);
        } else {
            System.out.println("Error: Deposit amount must be positive.");
        }
    }

    public boolean withdraw(double amount) {
        if (amount > 0 && balance >= amount) {
            balance -= amount;
            transactionHistory.add(new Transaction("Withdrawal", amount, "Regular withdrawal"));
            System.out.println("Successfully withdrew $" + amount);
            return true;
        } else if (amount > balance) {
            System.out.println("Error: Insufficient funds.");
            return false;
        } else {
            System.out.println("Error: Withdrawal amount must be positive.");
            return false;
        }
    }

    public void printHistory() {
        System.out.println("\n--- Transaction History for " + accountType + " (" + accountNumber + ") ---");
        if (transactionHistory.isEmpty()) {
            System.out.println("No transactions yet.");
        } else {
            for (Transaction t : transactionHistory) {
                System.out.println(t);
            }
        }
        System.out.println("Current Balance: $" + balance);
    }
}

class CheckingAccount extends Account {
    public CheckingAccount() {
        super("Checking");
    }
}

class SavingsAccount extends Account {
    private double interestRate = 0.02; // 2% interest

    public SavingsAccount() {
        super("Savings");
    }

    public void applyInterest() {
        double interest = balance * interestRate;
        balance += interest;
        transactionHistory.add(new Transaction("Interest", interest, "Monthly interest applied"));
        System.out.println("Interest applied: $" + interest);
    }
}

class User {
    private String username;
    private String password;
    private List<Account> accounts;

    public User(String username, String password) {
        this.username = username;
        this.password = password;
        this.accounts = new ArrayList<>();
        // Give every user a checking and savings account by default
        this.accounts.add(new CheckingAccount());
        this.accounts.add(new SavingsAccount());
    }

    public String getUsername() { return username; }
    public boolean checkPassword(String pwd) { return this.password.equals(pwd); }
    public List<Account> getAccounts() { return accounts; }
}

public class Bank {
    private static Map<String, User> users = new HashMap<>();
    private static User currentUser = null;
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        // Seed some data
        users.put("admin", new User("admin", "password123"));

        System.out.println("======================================");
        System.out.println("    Welcome to the Enterprise Bank    ");
        System.out.println("======================================");

        boolean isRunning = true;
        while (isRunning) {
            if (currentUser == null) {
                isRunning = handleAuthMenu();
            } else {
                handleMainMenu();
            }
        }
        
        System.out.println("System shutting down. Goodbye!");
        scanner.close();
    }

    private static boolean handleAuthMenu() {
        System.out.println("\n--- Authentication Menu ---");
        System.out.println("1. Login");
        System.out.println("2. Register");
        System.out.println("3. Exit System");
        System.out.print("Choose an option: ");

        int choice = getIntInput();

        switch (choice) {
            case 1:
                login();
                return true;
            case 2:
                register();
                return true;
            case 3:
                return false;
            default:
                System.out.println("Invalid option.");
                return true;
        }
    }

    private static void login() {
        System.out.print("Username: ");
        String username = scanner.nextLine();
        System.out.print("Password: ");
        String password = scanner.nextLine();

        User user = users.get(username);
        if (user != null && user.checkPassword(password)) {
            currentUser = user;
            System.out.println("Login successful! Welcome, " + username + ".");
        } else {
            System.out.println("Invalid username or password.");
        }
    }

    private static void register() {
        System.out.print("Choose a username: ");
        String username = scanner.nextLine();
        if (users.containsKey(username)) {
            System.out.println("Username already exists.");
            return;
        }
        System.out.print("Choose a password: ");
        String password = scanner.nextLine();
        
        users.put(username, new User(username, password));
        System.out.println("Registration successful! You can now log in.");
    }

    private static void handleMainMenu() {
        System.out.println("\n--- Main Dashboard (" + currentUser.getUsername() + ") ---");
        System.out.println("1. View Accounts & Balances");
        System.out.println("2. Deposit Funds");
        System.out.println("3. Withdraw Funds");
        System.out.println("4. Transfer Funds");
        System.out.println("5. View Transaction History");
        System.out.println("6. Logout");
        System.out.print("Choose an option: ");

        int choice = getIntInput();

        switch (choice) {
            case 1:
                viewAccounts();
                break;
            case 2:
                handleTransaction(true);
                break;
            case 3:
                handleTransaction(false);
                break;
            case 4:
                handleTransfer();
                break;
            case 5:
                viewHistory();
                break;
            case 6:
                System.out.println("Logging out...");
                currentUser = null;
                break;
            default:
                System.out.println("Invalid option.");
        }
    }

    private static void viewAccounts() {
        System.out.println("\n--- Your Accounts ---");
        for (int i = 0; i < currentUser.getAccounts().size(); i++) {
            Account acc = currentUser.getAccounts().get(i);
            System.out.printf("%d. %s Account (#%d) - Balance: $%.2f\n", 
                i + 1, acc.getAccountType(), acc.getAccountNumber(), acc.getBalance());
        }
    }

    private static void handleTransaction(boolean isDeposit) {
        viewAccounts();
        System.out.print("Select account number (1-" + currentUser.getAccounts().size() + "): ");
        int accIndex = getIntInput() - 1;

        if (accIndex >= 0 && accIndex < currentUser.getAccounts().size()) {
            Account acc = currentUser.getAccounts().get(accIndex);
            System.out.print("Enter amount: $");
            double amount = getDoubleInput();
            
            if (isDeposit) {
                acc.deposit(amount);
            } else {
                acc.withdraw(amount);
            }
        } else {
            System.out.println("Invalid account selection.");
        }
    }

    private static void handleTransfer() {
        viewAccounts();
        List<Account> accounts = currentUser.getAccounts();
        if (accounts.size() < 2) {
            System.out.println("You need at least two accounts to transfer funds.");
            return;
        }

        System.out.print("Select SOURCE account (1-" + accounts.size() + "): ");
        int fromIndex = getIntInput() - 1;
        System.out.print("Select DESTINATION account (1-" + accounts.size() + "): ");
        int toIndex = getIntInput() - 1;

        if (fromIndex >= 0 && fromIndex < accounts.size() && toIndex >= 0 && toIndex < accounts.size()) {
            if (fromIndex == toIndex) {
                System.out.println("Cannot transfer to the same account.");
                return;
            }
            
            Account fromAcc = accounts.get(fromIndex);
            Account toAcc = accounts.get(toIndex);

            System.out.print("Enter transfer amount: $");
            double amount = getDoubleInput();

            if (fromAcc.withdraw(amount)) {
                toAcc.deposit(amount);
                // Adjust descriptions manually for transfers
                fromAcc.transactionHistory.get(fromAcc.transactionHistory.size()-1).description = "Transfer to " + toAcc.getAccountType();
                toAcc.transactionHistory.get(toAcc.transactionHistory.size()-1).description = "Transfer from " + fromAcc.getAccountType();
                System.out.println("Transfer successful!");
            }
        } else {
            System.out.println("Invalid account selection.");
        }
    }

    private static void viewHistory() {
        viewAccounts();
        System.out.print("Select account to view history (1-" + currentUser.getAccounts().size() + "): ");
        int accIndex = getIntInput() - 1;

        if (accIndex >= 0 && accIndex < currentUser.getAccounts().size()) {
            currentUser.getAccounts().get(accIndex).printHistory();
        } else {
            System.out.println("Invalid account selection.");
        }
    }

    // Helper methods for robust input
    private static int getIntInput() {
        try {
            int input = Integer.parseInt(scanner.nextLine().trim());
            return input;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static double getDoubleInput() {
        try {
            double input = Double.parseDouble(scanner.nextLine().trim());
            return input;
        } catch (NumberFormatException e) {
            return -1.0;
        }
    }
}