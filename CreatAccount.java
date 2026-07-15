package bank;
import java.io.Serializable;
import java.util.Scanner;
import java.util.List;
import java.util.ArrayList;

// Base class for all account types - holds common data and operations
public class CreatAccount implements Serializable {
	
	private static final long serialVersionUID = 1L;
	private String accountNumber;
	private String pin;
	protected double balance;
	private String username;
	private boolean isFrozen = false;
	private List<TransactionHistory> trans;
	
	public void addToTransaction(TransactionHistory tran) {
		if (trans == null) {
			trans = new ArrayList<>();
		}
		trans.add(tran);
	}

	public List<TransactionHistory> getTransactions() {
		if (trans == null) {
			trans = new ArrayList<>();
		}
		return trans;
	}
	
	transient Scanner input = new Scanner(System.in);
	
	public CreatAccount() {
		trans = new ArrayList<>();
	}
	
	public void setAccNum() {
		System.out.println("Enter the Account Number : ");
		String H = input.nextLine();
		accountNumber = H;
	}

	// Direct setters used by GUI (no Scanner)
	public void setAccNumDirectly(String accNum) {
		this.accountNumber = accNum;
	}
	public void setPinDirectly(String pin) {
		this.pin = pin;
	}

	public void setUsername(String username) {
	    this.username = username;
	}
	public String getUsername() {
	    return username;
	}
	
	public void setBalance() {
		System.out.println("Enter the Balance : ");
		double P = input.nextDouble();
		balance = P;
		input.nextLine();
	}
	public void setbalance(double newbalance) {
		balance = newbalance;
	}
	// Used by FixedDeposite to zero out balance after full withdrawal
	public void setbalanceFixed() {
		balance = 0;
	}
	
	public void setPin() {
		System.out.println("Enter the Pin Number : ");
		String L = input.nextLine();
		pin = L;
	}

	// Used to add interest earnings to balance
	public void setInterstBalance(double interstMoney) {
		balance = balance + interstMoney;	
	}
	// Used to deduct interest penalty from balance
	public void reduceInterstBalance(double interstMoney) {
		balance = balance - interstMoney;	
	}
	public void transermoney(double transmoney) {
		balance = transmoney;
	}
	public void setfrozen(boolean status) {
		isFrozen = status;
	}
	
	public double getbalance()   { return balance; }
	public String getAccNumber() { return accountNumber; }
	public String getPin()       { return pin; }

	// Deducts the transferred amount from sender's balance
	public void setnewbalanceaftertrans(double bal) {
		balance = balance - bal;
	}

	public void deposite(Double r) {
		if (isFrozen) {
			System.out.println("Account is freeze");
			return;
		}
		if (r > 0) {
			balance += r;
			System.out.println("Your balance is Rs." + balance);
		} else {
			System.out.println("Enter the valid Ammount");
		}
	}

	public void withdraw(double x) {
		if (x <= balance) {
			balance -= x;
			System.out.println("Your balance is Rs." + balance);
		} else {
			System.out.println("Not Enogh money in the account your current balance is Rs." + balance);	
		}
	}

	// Prints monthly statement filtered by month and year
	// Sums up deposits and withdrawals separately
	public void getMonthlyStatment(int month, int year) {
		double totalDeposit  = 0;
		double totalWithdraw = 0;

		System.out.println("------ Monthly Statement ------");
		System.out.println("Account Holder" + username);
		System.out.println("Account Number" + accountNumber);
		System.out.println("Month" + month + " Year" + year);
		System.out.println("--------------------------------");

		for (TransactionHistory t : trans) {
			if (t.gettime().getMonthValue() == month && t.gettime().getYear() == year) {
				System.out.println(t.getTransId() + " | " + t.getType() + " | " + t.getamount() + " | " + t.gettime());
			}
			if (t.getType().equals("Deposite")) {
				totalDeposit += t.getamount();
			}
			if (t.getType().equals("Withdraw") || t.getType().equals("Bill") || t.getType().equals("Transfer")) {
				totalWithdraw += t.getamount();
			}
		}
		System.out.println("--------------------------------");
		System.out.println("Total Deposits: "    + totalDeposit);
		System.out.println("Total Withdrawals: " + totalWithdraw);
		System.out.println("Current Balance: "   + balance);
	}
}
