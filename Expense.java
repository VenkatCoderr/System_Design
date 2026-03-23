package SplitApp;

import java.util.List;
import java.util.UUID;

public class Expense {

    private String        expenseId;
    private String        description;
    private double        totalAmount;
    private String        paidByUserId;   // who paid the full bill
    private List<String>  splitAmongIds;  // who all are splitting
    private double        splitAmount;    // each person's share

    public Expense(String description, double totalAmount,
                   String paidByUserId, List<String> splitAmongIds) {

        this.expenseId     = UUID.randomUUID().toString().substring(0, 8);
        this.description   = description;
        this.totalAmount   = totalAmount;
        this.paidByUserId  = paidByUserId;
        this.splitAmongIds = splitAmongIds;

        this.splitAmount   = totalAmount / splitAmongIds.size();
    }

    public String       getExpenseId()     { return expenseId; }
    public String       getDescription()   { return description; }
    public double       getTotalAmount()   { return totalAmount; }
    public String       getPaidByUserId()  { return paidByUserId; }
    public List<String> getSplitAmongIds() { return splitAmongIds; }
    public double       getSplitAmount()   { return splitAmount; }

    @Override
    public String toString() {
        return String.format("Expense[%s | %s | Total:%.2f | PaidBy:%s | SplitAmong:%s | EachPays:%.2f]",
                expenseId, description, totalAmount, paidByUserId, splitAmongIds, splitAmount);
    }
}