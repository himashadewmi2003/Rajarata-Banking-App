package bank;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Scanner;
import java.util.List;

// Admin class - highest access level, generates reports and oversees the system
public class Admin implements Serializable {

	private static final long serialVersionUID = 1L;

	// Hardcoded credentials - change these to update admin login
	private static final String ADMIN_ID       = "ADMIN001";
	private static final String ADMIN_PASSWORD = "admin123";
	private String adminName = "Administrator";

	Scanner input = new Scanner(System.in);

	// Returns true if the given ID and password match admin credentials
	public static boolean login(String id, String password) {
		return ADMIN_ID.equals(id) && ADMIN_PASSWORD.equals(password);
	}

	public String getAdminId()   { return ADMIN_ID; }
	public String getAdminName() { return adminName; }

	// Builds a full customer and account summary - used in admin report panel
	public String generateCustomerReport(UserManager manager) {
		StringBuilder sb = new StringBuilder();
		sb.append("CUSTOMER ACTIVITY REPORT\n");
		sb.append("Generated : ").append(LocalDate.now()).append("\n");
		sb.append("═══════════════════════════════════════════════════════════\n\n");

		double totalFunds    = 0;
		int    totalAccounts = 0;

		for (User u : manager.users) {
			sb.append("Customer : ").append(u.getusername()).append("\n");
			sb.append("Accounts : ").append(u.getaccounts().size()).append("\n");
			double custBalance = 0;
			for (CreatAccount a : u.getaccounts()) {
				custBalance  += a.getbalance();
				totalAccounts++;
				totalFunds   += a.getbalance();
				sb.append("  ").append(a.getClass().getSimpleName())
				  .append(" [").append(a.getAccNumber()).append("]")
				  .append("  Rs.").append(String.format("%.2f", a.getbalance())).append("\n");
			}
			sb.append("  Total Balance : Rs.").append(String.format("%.2f", custBalance)).append("\n\n");
		}
		sb.append("───────────────────────────────────────────────────────────\n");
		sb.append("Total Customers : ").append(manager.users.size()).append("\n");
		sb.append("Total Accounts  : ").append(totalAccounts).append("\n");
		sb.append("Total Funds     : Rs.").append(String.format("%.2f", totalFunds)).append("\n");
		return sb.toString();
	}

	// Builds loan performance summary including overdue flags - used in admin report panel
	public String generateLoanReport(LoanManager loanManager) {
		StringBuilder sb = new StringBuilder();
		sb.append("LOAN PERFORMANCE REPORT\n");
		sb.append("Generated : ").append(LocalDate.now()).append("\n");
		sb.append("═══════════════════════════════════════════════════════════\n\n");

		double totalLoaned    = 0;
		double totalRemaining = 0;
		int pending = 0, active = 0, closed = 0, rejected = 0;

		for (Loan l : loanManager.getAllLoans()) {
			sb.append(l.toString()).append("\n");
			if (l.getNextDueDate() != null) {
				sb.append("  Next Due : ").append(l.getNextDueDate());
				if (l.isOverdue()) sb.append("  *** OVERDUE ***");
				sb.append("\n");
			}
			sb.append("\n");
			totalLoaned    += l.getLoanAmount();
			totalRemaining += l.getRemainingBalance();
			switch (l.getStatus()) {
				case "Pending":  pending++;  break;
				case "Active":   active++;   break;
				case "Closed":   closed++;   break;
				case "Rejected": rejected++; break;
			}
		}
		sb.append("───────────────────────────────────────────────────────────\n");
		sb.append("Total Issued      : Rs.").append(String.format("%.2f", totalLoaned)).append("\n");
		sb.append("Total Outstanding : Rs.").append(String.format("%.2f", totalRemaining)).append("\n");
		sb.append("Pending: ").append(pending)
		  .append("  Active: ").append(active)
		  .append("  Closed: ").append(closed)
		  .append("  Rejected: ").append(rejected).append("\n");
		return sb.toString();
	}

	// Returns the full audit log as a formatted string
	public String generateAuditReport() {
		StringBuilder sb = new StringBuilder();
		sb.append("AUDIT LOG\n");
		sb.append("Generated : ").append(LocalDate.now()).append("\n");
		sb.append("═══════════════════════════════════════════════════════════\n\n");
		if (AuditLog.getLogList().isEmpty()) {
			sb.append("No audit events recorded.\n");
		} else {
			for (AuditLog log : AuditLog.getLogList()) {
				sb.append(log.toString()).append("\n");
			}
		}
		return sb.toString();
	}

	// Filters the audit log for FraudFlag events only
	public String generateFraudReport() {
		StringBuilder sb = new StringBuilder();
		sb.append("FRAUD DETECTION REPORT\n");
		sb.append("Generated : ").append(LocalDate.now()).append("\n");
		sb.append("═══════════════════════════════════════════════════════════\n\n");
		boolean anyFraud = false;
		for (AuditLog log : AuditLog.getLogList()) {
			if (log.getEvent().equals("FraudFlag")) {
				sb.append(log.toString()).append("\n");
				anyFraud = true;
			}
		}
		if (!anyFraud) sb.append("No fraud events detected.\n");
		return sb.toString();
	}

	// Console-based methods (keeping original style)
	public void displayAllCustomers(UserManager manager) {
		System.out.println("------ All Customers ------");
		for (User u : manager.users) {
			System.out.println("Customer : " + u.getusername());
			for (CreatAccount a : u.getaccounts()) {
				System.out.println("  Acc: " + a.getAccNumber() +
					"  Type: " + a.getClass().getSimpleName() +
					"  Balance: Rs." + a.getbalance());
			}
		}
	}

	public void displayAllLoans(LoanManager loanManager) {
		System.out.println("------ All Loans ------");
		for (Loan l : loanManager.getAllLoans()) {
			System.out.println(l.toString());
		}
	}
}
