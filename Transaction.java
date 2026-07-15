package bank;
import java.util.Scanner;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

// Handles all transaction operations - transfer, deposit, withdraw, bill payment
// Extends User so it has access to the accounts list
public class Transaction extends User {
	private List<TransactionHistory> trans;
	Scanner input = new Scanner(System.in);
	int transactionid;
	String type;

	public Transaction() {
		trans = new ArrayList<>();
	}

	// Transfers money from sender to another account in the system
	public void moneyDepositAnotheraccTransAction(CreatAccount sender) {
		String payeeAcc;
		String payeeName;
		double payeeAmount;
		LocalDateTime currentTime = LocalDateTime.now();
		LocalDateTime time;
		
		System.out.println("Enter the accountnumber");
		payeeAcc = input.nextLine();
		System.out.println("Enter the AccountholderName");
		payeeName = input.nextLine();
		System.out.println("Enter the Amount");
		payeeAmount = input.nextDouble();

		if (sender.getbalance() > payeeAmount) {
			for (CreatAccount acc : getaccounts()) {
				if (acc.getAccNumber().equals(payeeAcc) && acc.getUsername().equals(payeeName)) {
					getusername();
					time = currentTime;
					transactionid++;
					type = "Transfer";
					double balance    = acc.getbalance();
					double newbalance = balance + payeeAmount;
					acc.transermoney(newbalance);
					sender.setnewbalanceaftertrans(payeeAmount);
					TransactionHistory transaction = new TransactionHistory(transactionid, type, payeeAmount, time);
					sender.addToTransaction(transaction);
				}	
			}
		} else {
			System.out.println("Insuffient account balance");
		}
	}

	// Withdrawal with minimum balance check (must keep Rs.300)
	public void moneyWithdrawalTransAction(CreatAccount sender) {
		LocalDateTime currentTime = LocalDateTime.now();
		LocalDateTime time;
		type = "Withdraw";
		transactionid++;
		time = currentTime;
		System.out.println("Enter the Withdraw ammount");
		double x = input.nextDouble();
		
		if (x < (getbalance() - 300)) {
			withdraw(x);
			TransactionHistory transaction = new TransactionHistory(transactionid, type, x, time);
			sender.addToTransaction(transaction);
		} else {
			System.out.println("Account must have munimam Rs.300.00");
		}
	}

	public void moneyDepositeTransaction(CreatAccount sender) {
		LocalDateTime currentTime = LocalDateTime.now();
		LocalDateTime time;
		time = currentTime;
		type = "Deposite";
		transactionid++;
		System.out.println("Enter the Deposite ammount");
		double r = input.nextDouble();
		input.nextLine();
		deposite(r);
		TransactionHistory transaction = new TransactionHistory(transactionid, type, r, time);
		sender.addToTransaction(transaction);
	}

	// Pays a utility bill and records it as a transaction
	public void utilityBillPayment(CreatAccount sender) {
	    LocalDateTime currentTime = LocalDateTime.now();
	    LocalDateTime time;
	    transactionid++;

	    System.out.println("------ Utility Bill Payment ------");
	    System.out.println("Enter Bill Type (Water / Electricity / Other): ");
	    String billType = input.nextLine();
	    System.out.println("Enter Bill Number: ");
	    String billNo = input.nextLine();
	    System.out.println("Enter Amount: ");
	    double amount = input.nextDouble();
	    input.nextLine();

	    type = billType + " Bill";

	    // Must keep Rs.300 minimum after bill payment
	    if (amount < (sender.getbalance() - 300)) {
	        sender.withdraw(amount);
	        time = currentTime;
	        TransactionHistory transaction = new TransactionHistory(transactionid, type, amount, time);
	        sender.addToTransaction(transaction);
	        System.out.println(billType + " Bill Paid Successfully!");
	    } else {
	        System.out.println("Account must have minimum Rs.300.00");
	    }
	}
}
