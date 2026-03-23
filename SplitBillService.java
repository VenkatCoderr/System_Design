package SplitApp;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class SplitBillService {

    private final Map<String, User> users = new ConcurrentHashMap<>();

    private final List<Expense> expenses = new ArrayList<>();

    private final Map<String, Map<String, Double>> balances = new ConcurrentHashMap<>();

    public void addUser(User user) {
        if (users.containsKey(user.getUserId())) {
            throw new IllegalArgumentException("User already exists: " + user.getUserId());
        }

        users.put(user.getUserId(), user);

        balances.put(user.getUserId(), new ConcurrentHashMap<>());

        System.out.println("User added: " + user);
    }


    public void addExpense(String description, double totalAmount,
                           String paidByUserId, List<String> splitAmongIds) {

        getUser(paidByUserId);

        for (String uid : splitAmongIds) {
            getUser(uid);
        }

        if (!splitAmongIds.contains(paidByUserId)) {
            throw new IllegalArgumentException(
                    "Payer " + paidByUserId + " must be included in the split list.");
        }

        if (totalAmount <= 0) {
            throw new IllegalArgumentException("Expense amount must be greater than 0.");
        }

        Expense expense = new Expense(description, totalAmount, paidByUserId, splitAmongIds);
        expenses.add(expense);

        System.out.println("\nExpense added: " + expense);


        for (String uid : splitAmongIds) {

            if (uid.equals(paidByUserId)) continue;

            double amount = expense.getSplitAmount();

            updateBalance(uid, paidByUserId, amount);

            System.out.println("   " + uid + " owes " + paidByUserId + " ₹" + amount);
        }
    }

    public void settleUp(String fromUserId, String toUserId, double amount) {

        getUser(fromUserId);
        getUser(toUserId);

        if (amount <= 0) {
            throw new IllegalArgumentException("Settlement amount must be greater than 0.");
        }

        double currentDebt = getBalance(fromUserId, toUserId);

        if (currentDebt >= 0) {
            throw new IllegalArgumentException(
                    fromUserId + " does not owe anything to " + toUserId);
        }

        if (amount > Math.abs(currentDebt)) {
            throw new IllegalArgumentException(
                    fromUserId + " only owes ₹" + Math.abs(currentDebt) +
                            " to " + toUserId + ". Cannot settle ₹" + amount);
        }

        updateBalance(toUserId, fromUserId, -amount); // toUser is now owed less
        System.out.println("\n" + fromUserId + " settled ₹" + amount + " with " + toUserId);
    }

    public void printBalances() {
        System.out.println("\n════════════════════════════════");
        System.out.println("         BALANCES SUMMARY        ");
        System.out.println("════════════════════════════════");

        for (String userId : users.keySet()) {
            String userName = users.get(userId).getName();
            Map<String, Double> userBalances = balances.get(userId);

            System.out.println("\n" + userName + ":");

            boolean hasAnyBalance = false;

            for (Map.Entry<String, Double> entry : userBalances.entrySet()) {
                String otherUserId = entry.getKey();
                double amount      = entry.getValue();
                String otherName   = users.get(otherUserId).getName();

                if (amount == 0) continue;

                hasAnyBalance = true;

                if (amount > 0) {
                    System.out.printf("   gets back ₹%.2f from %s%n", amount, otherName);
                } else {
                    System.out.printf("   owes ₹%.2f to %s%n", Math.abs(amount), otherName);
                }
            }

            if (!hasAnyBalance) {
                System.out.println("   all settled up!");
            }
        }

        System.out.println("\n════════════════════════════════");
    }

    public void printAllExpenses() {
        System.out.println("\n════════════════════════════════");
        System.out.println("         ALL EXPENSES            ");
        System.out.println("════════════════════════════════");
        expenses.forEach(e -> System.out.println("  " + e));
        System.out.println("════════════════════════════════");
    }

    private void updateBalance(String fromId, String toId, double amount) {

        balances.get(fromId).merge(toId, -amount, Double::sum);

        balances.get(toId).merge(fromId, amount, Double::sum);
    }

    private double getBalance(String userId, String otherUserId) {
        return balances.get(userId).getOrDefault(otherUserId, 0.0);
    }

    private User getUser(String userId) {
        User user = users.get(userId);
        if (user == null) {
            throw new IllegalArgumentException("User not found: " + userId);
        }
        return user;
    }
}