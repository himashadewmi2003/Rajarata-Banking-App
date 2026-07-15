package bank;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Scanner;

// Represents a single loan - tracks repayment, due dates, and overdue status
public class Loan implements Serializable {

	private static final long serialVersionUID = 1L;

	private int loanId;
	private String holderName;
	private String accountNumber;
	private double loanAmount;
	private double interestRate;       // annual interest rate %
	private int durationMonths;        // total repayment period
	private double monthlyInstalment;
	private double remainingBalance;
	private LocalDate startDate;
	private LocalDate nextDueDate;
	private String status;             // Pending / Approved / Active / Closed / Rejected
	private boolean isLate;

	transient Scanner input = new Scanner(System.in);

	public Loan() {
		this.status = "Pending";
		this.isLate = false;
	}

	// Constructor used by GUI - no Scanner needed
	public Loan(int loanId, String holderName, String accountNumber,
	            double loanAmount, double interestRate, int durationMonths) {
		this.loanId         = loanId;
		this.holderName     = holderName;
		this.accountNumber  = accountNumber;
		this.loanAmount     = loanAmount;
		this.interestRate   = interestRate;
		this.durationMonths = durationMonths;
		this.remainingBalance = loanAmount;
		this.status         = "Pending";
		this.isLate         = false;
		calculateInstalment();
	}

	// Simple interest formula: total interest = (P * R * N) / (100 * 12)
	public void calculateInstalment() {
		double totalInterest = (loanAmount * interestRate * durationMonths) / (100.0 * 12);
		double totalPayable  = loanAmount + totalInterest;
		monthlyInstalment    = totalPayable / durationMonths;
	}

	// Called by staff when approving - sets start date and first due date
	public void approveLoan() {
		this.status      = "Approved";
		this.startDate   = LocalDate.now();
		this.nextDueDate = LocalDate.now().plusMonths(1);
		this.remainingBalance = loanAmount;
		calculateInstalment();
	}

	// Deducts one instalment and advances the next due date
	public boolean payInstalment() {
		if (!status.equals("Active") && !status.equals("Approved")) {
			System.out.println("Loan is not active.");
			return false;
		}
		if (remainingBalance <= 0) {
			status = "Closed";
			System.out.println("Loan already fully paid.");
			return false;
		}
		double pay = Math.min(monthlyInstalment, remainingBalance);
		remainingBalance -= pay;
		nextDueDate = nextDueDate.plusMonths(1);
		isLate = false;
		if (remainingBalance <= 0.01) {
			remainingBalance = 0;
			status = "Closed";
			System.out.println("Loan fully repaid!");
		} else {
			status = "Active";
			System.out.println("Instalment of Rs." + String.format("%.2f", pay) +
				" paid. Remaining: Rs." + String.format("%.2f", remainingBalance));
		}
		return true;
	}

	// 2% penalty added to remaining balance for late payment
	public void applyLatePenalty() {
		double penalty = (remainingBalance / 100.0) * 2.0;
		remainingBalance += penalty;
		isLate = true;
		System.out.println("Late penalty of Rs." + String.format("%.2f", penalty) + " applied.");
	}

	// Returns true if today is past the next due date
	public boolean isOverdue() {
		if (status.equals("Active") || status.equals("Approved")) {
			return LocalDate.now().isAfter(nextDueDate);
		}
		return false;
	}

	// Getters
	public int getLoanId()               { return loanId; }
	public String getHolderName()        { return holderName; }
	public String getAccountNumber()     { return accountNumber; }
	public double getLoanAmount()        { return loanAmount; }
	public double getInterestRate()      { return interestRate; }
	public int getDurationMonths()       { return durationMonths; }
	public double getMonthlyInstalment() { return monthlyInstalment; }
	public double getRemainingBalance()  { return remainingBalance; }
	public LocalDate getStartDate()      { return startDate; }
	public LocalDate getNextDueDate()    { return nextDueDate; }
	public String getStatus()            { return status; }
	public boolean getIsLate()           { return isLate; }

	// Setters
	public void setLoanId(int loanId)         { this.loanId = loanId; }
	public void setStatus(String status)      { this.status = status; }
	public void setRemainingBalance(double b) { this.remainingBalance = b; }
	public void setStartDate(LocalDate d)     { this.startDate = d; }
	public void setNextDueDate(LocalDate d)   { this.nextDueDate = d; }

	@Override
	public String toString() {
		return "Loan ID: " + loanId + " | Holder: " + holderName +
		       " | Amount: Rs." + String.format("%.2f", loanAmount) +
		       " | Rate: " + interestRate + "% | Months: " + durationMonths +
		       " | Instalment: Rs." + String.format("%.2f", monthlyInstalment) +
		       " | Remaining: Rs." + String.format("%.2f", remainingBalance) +
		       " | Status: " + status;
	}
}
