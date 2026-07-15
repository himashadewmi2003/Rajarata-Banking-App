package bank;

import java.io.Serializable;
import java.util.List;
import java.util.Scanner;

// Staff class - bank employee with loan approval and account management rights
// Extends User so it can access the accounts list
public class Staff extends User implements Serializable {

	private static final long serialVersionUID = 1L;

	// Hardcoded credentials - change these to update staff login
	private static final String STAFF_ID       = "STAFF001";
	private static final String STAFF_PASSWORD = "staff123";
	private String staffName = "Bank Staff";

	Scanner input = new Scanner(System.in);
	double ammount;

	// Returns true if the given ID and password match staff credentials
	public static boolean login(String id, String password) {
		return STAFF_ID.equals(id) && STAFF_PASSWORD.equals(password);
	}

	public String getStaffId()   { return STAFF_ID; }
	public String getStaffName() { return staffName; }

	// Approves a loan and credits the amount to the customer's account
	public void approveLoan(Loan loan, UserManager manager) {
		loan.approveLoan();
		loan.setStatus("Active");
		for (User u : manager.users) {
			for (CreatAccount a : u.getaccounts()) {
				if (a.getAccNumber().equals(loan.getAccountNumber())) {
					a.deposite(loan.getLoanAmount());
					a.addToTransaction(new TransactionHistory(
						(int)(Math.random() * 100000),
						"Loan Disbursement",
						loan.getLoanAmount(),
						java.time.LocalDateTime.now()
					));
				}
			}
		}
	}

	// Rejects a loan application
	public void rejectLoan(Loan loan) {
		loan.setStatus("Rejected");
	}

	// Freezes an account by account number and holder name
	// Returns true if account was found and frozen
	public boolean freezeAccount(String accNumber, String holderName, UserManager manager) {
		for (User u : manager.users) {
			for (CreatAccount acc : u.getaccounts()) {
				if (acc.getAccNumber().equals(accNumber) &&
				    u.getusername() != null &&
				    u.getusername().equalsIgnoreCase(holderName)) {
					acc.setfrozen(true);
					AuditLog.log("AccountFrozen", "Account " + accNumber + " frozen by staff.", accNumber);
					return true;
				}
			}
		}
		return false;
	}

	// Unfreezes an account
	public boolean unfreezeAccount(String accNumber, String holderName, UserManager manager) {
		for (User u : manager.users) {
			for (CreatAccount acc : u.getaccounts()) {
				if (acc.getAccNumber().equals(accNumber) &&
				    u.getusername() != null &&
				    u.getusername().equalsIgnoreCase(holderName)) {
					acc.setfrozen(false);
					AuditLog.log("AccountUnfrozen", "Account " + accNumber + " unfrozen by staff.", accNumber);
					return true;
				}
			}
		}
		return false;
	}

	// Console-based methods (original style kept)

	public void staffCreatAccount(String username, AdminManager manager) {
		System.out.println("Enter the Staffusername");
		String n = input.nextLine();
		System.out.println("Enter the StaffID");
		String h = input.nextLine();
		System.out.println("Enter the Account type");
		System.out.println("1. Saving Account");
		System.out.println("2. Fixed Account");
		System.out.println("3. Checking Account");
		System.out.println("4. Student Account");
		int s = input.nextInt();
		input.nextLine();
		switch (s) {
		case 1:
			savingAccount newacc = new savingAccount();
			newacc.creatAccount(username);
			break;
		case 2:
			FixedDeposite newacc1 = new FixedDeposite();
			newacc1.creatAccount(username);
			break;
		case 3:
			checkingAccount newacc2 = new checkingAccount();
			newacc2.creatAccount(username);
			break;
		case 4:
			studentAccount newacc3 = new studentAccount();
			newacc3.creatAccount(username);
			break;
		}
	}

	public void deposite(double amount) {
		System.out.println("Enter the Account number");
		String s = input.nextLine();
		System.out.println("Enter the Account name");
		String h = input.nextLine();
		boolean found = false;
		for (CreatAccount acc : getaccounts()) {
			if (acc.getAccNumber().equals(s) && acc.getUsername().equals(h)) {
				double newbalance = acc.getbalance();
				newbalance = newbalance + amount;
				acc.setbalance(newbalance);
				found = true;
			}
		}
		if (!found) {
			System.out.println("No Account found");
		}
	}

	public void withdraw(double amount) {
		System.out.println("Enter the Account number");
		String s = input.nextLine();
		System.out.println("Enter the Account name");
		String h = input.nextLine();
		boolean found = false;
		for (CreatAccount acc : getaccounts()) {
			if (acc.getAccNumber().equals(s) && acc.getUsername().equals(h)) {
				double newbalance = acc.getbalance();
				newbalance = newbalance - amount;
				acc.setbalance(newbalance);
				found = true;
			}
		}
		if (!found) {
			System.out.println("No Account found");
		}
	}

	public void viewAllAccount() {
		for (CreatAccount acc : getaccounts()) {
			System.out.println("Name    : " + acc.getUsername());
			System.out.println("Acc No  : " + acc.getAccNumber());
			System.out.println("Balance : Rs." + acc.getbalance());
		}
	}

	public void viewAccount() {
		System.out.println("Enter the Account number");
		String s = input.nextLine();
		System.out.println("Enter the Account name");
		String h = input.nextLine();
		boolean found = false;
		for (CreatAccount acc : getaccounts()) {
			if (acc.getAccNumber().equals(s) || acc.getUsername().equals(h)) {
				System.out.println("Name    : " + acc.getUsername());
				System.out.println("Acc No  : " + acc.getAccNumber());
				System.out.println("Balance : Rs." + acc.getbalance());
				found = true;
			}
		}
		if (!found) {
			System.out.println("No Account found");
		}
	}

	public void freezAccount() {
		System.out.println("Enter the Account number");
		String s = input.nextLine();
		System.out.println("Enter the Account name");
		String h = input.nextLine();
		boolean found = false;
		for (CreatAccount acc : getaccounts()) {
			if (acc.getAccNumber().equals(s) && acc.getUsername().equals(h)) {
				acc.setfrozen(true);
				found = true;
			}
		}
		if (!found) {
			System.out.println("No Account found");
		}
	}
}
