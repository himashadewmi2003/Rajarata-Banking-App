package bank;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Scanner;

// Handles a single utility bill payment - Electricity, Water, or Internet
public class BillPayment implements Serializable {

	private static final long serialVersionUID = 1L;

	private int billId;
	private String billType;     // "Electricity", "Water", "Internet"
	private String billNumber;
	private double amount;
	private LocalDateTime paidAt;
	private String accountNumber;
	private String status;       // "Pending", "Paid", "Failed"

	transient Scanner input = new Scanner(System.in);

	public BillPayment() {
		this.status = "Pending";
	}

	// Constructor used by GUI - all details passed directly
	public BillPayment(int billId, String billType, String billNumber,
	                   double amount, String accountNumber) {
		this.billId        = billId;
		this.billType      = billType;
		this.billNumber    = billNumber;
		this.amount        = amount;
		this.accountNumber = accountNumber;
		this.paidAt        = LocalDateTime.now();
		this.status        = "Pending";
	}

	// Deducts amount from account and records the transaction
	// Returns false if balance is insufficient
	public boolean processPayment(CreatAccount acc) {
		if (acc.getbalance() < amount) {
			status = "Failed";
			System.out.println("Insufficient balance to pay " + billType + " bill.");
			return false;
		}
		acc.withdraw(amount);
		acc.addToTransaction(new TransactionHistory(
			billId, billType + " Bill", amount, LocalDateTime.now()
		));
		paidAt = LocalDateTime.now();
		status = "Paid";
		System.out.println(billType + " Bill No." + billNumber +
			" of Rs." + String.format("%.2f", amount) + " paid successfully.");
		return true;
	}

	public int getBillId()           { return billId; }
	public String getBillType()      { return billType; }
	public String getBillNumber()    { return billNumber; }
	public double getAmount()        { return amount; }
	public LocalDateTime getPaidAt() { return paidAt; }
	public String getAccountNumber() { return accountNumber; }
	public String getStatus()        { return status; }
	public void setBillId(int billId)     { this.billId = billId; }
	public void setStatus(String status)  { this.status = status; }

	@Override
	public String toString() {
		return "Bill ID: " + billId + " | Type: " + billType +
		       " | Bill No: " + billNumber + " | Amount: Rs." + String.format("%.2f", amount) +
		       " | Status: " + status + " | Date: " + (paidAt != null ? paidAt.toString() : "N/A");
	}
}
