package SplitApp;

import java.util.Arrays;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        SplitBillService service = new SplitBillService();

        System.out.println("════════════════════════════════");
        System.out.println("       SPLIT BILL APP           ");
        System.out.println("════════════════════════════════\n");

        System.out.println("── Adding Users ──");
        service.addUser(new User("U1", "Rohan"));
        service.addUser(new User("U2", "Priya"));
        service.addUser(new User("U3", "Nitesh"));


        System.out.println("\n── Adding Expenses ──");

        service.addExpense("Dinner", 300.0, "U1",
                Arrays.asList("U1", "U2", "U3"));

        service.addExpense("Movie", 200.0, "U2",
                Arrays.asList("U2", "U3"));

        System.out.println("\n── Balances Before Settlement ──");
        service.printBalances();

        System.out.println("\n── Settling Up ──");

        service.settleUp("U3", "U1", 100.0);

        System.out.println("\n── Balances After Settlement ──");
        service.printBalances();

        service.printAllExpenses();

        System.out.println("\n── Edge Cases ──");

        try {
            service.addUser(new User("U1", "Rohan"));
        } catch (IllegalArgumentException e) {
            System.out.println("Duplicate user: " + e.getMessage());
        }

        try {
            service.addExpense("Snacks", 90.0, "U1",
                    Arrays.asList("U2", "U3")); // U1 paid but not in split
        } catch (IllegalArgumentException e) {
            System.out.println("Payer not in split: " + e.getMessage());
        }

        try {
            service.settleUp("U3", "U2", 500.0); // Nitesh only owes Priya ₹100
        } catch (IllegalArgumentException e) {
            System.out.println("Overpaying: " + e.getMessage());
        }

        // user not found
        try {
            service.addExpense("Coffee", 60.0, "U99",
                    Arrays.asList("U99", "U1"));
        } catch (IllegalArgumentException e) {
            System.out.println("User not found: " + e.getMessage());
        }
    }
}

/*
* Map<String, Double> userBalances = balances.get(userId);
*
* balances has key and value paired, and get method gives you the value not key, then how does it stores the value to the key-paired map object.
*
*Map.Entry<String, Double> entry : userBalances.entrySet())
*
* what is does ?
*
*    System.out.printf("   gets back ₹%.2f from %s%n", amount, otherName);
*
* Explain this line.
* */