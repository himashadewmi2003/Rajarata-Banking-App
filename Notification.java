package bank;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Represents a single notification shown to the customer
// Types: LowBalance, Transfer, Loan, Bill, Fraud, Failed
public class Notification implements Serializable {

	private static final long serialVersionUID = 1L;

	private String message;
	private String type;
	private LocalDateTime sentAt;
	private boolean isRead;
	private String accountNumber;

	public Notification(String accountNumber, String type, String message) {
		this.accountNumber = accountNumber;
		this.type          = type;
		this.message       = message;
		this.sentAt        = LocalDateTime.now();
		this.isRead        = false;
	}

	// Adds a low balance alert if account drops below Rs.1000
	public static void checkLowBalance(CreatAccount acc, List<Notification> notifList) {
		double LOW_BALANCE_THRESHOLD = 1000.0;
		if (acc.getbalance() < LOW_BALANCE_THRESHOLD) {
			notifList.add(new Notification(
				acc.getAccNumber(),
				"LowBalance",
				"⚠ Low Balance Alert: Your account " + acc.getAccNumber() +
				" balance is Rs." + String.format("%.2f", acc.getbalance()) +
				". Please deposit funds."
			));
		}
	}

	// Adds a loan overdue alert if the next due date has passed
	public static void checkLoanDue(Loan loan, List<Notification> notifList) {
		if (loan.isOverdue()) {
			notifList.add(new Notification(
				loan.getAccountNumber(),
				"Loan",
				"🔔 Loan Overdue: Loan ID " + loan.getLoanId() +
				" instalment of Rs." + String.format("%.2f", loan.getMonthlyInstalment()) +
				" was due on " + loan.getNextDueDate() + ". Penalty may apply."
			));
		}
	}

	// Notifies sender that their transfer went through
	public static void transferSuccess(String accNumber, double amount, String destAcc, List<Notification> notifList) {
		notifList.add(new Notification(
			accNumber,
			"Transfer",
			"✅ Transfer Successful: Rs." + String.format("%.2f", amount) +
			" sent to account " + destAcc + "."
		));
	}

	// Records a failed transaction with the reason
	public static void transactionFailed(String accNumber, String reason, List<Notification> notifList) {
		notifList.add(new Notification(
			accNumber,
			"Failed",
			"❌ Transaction Failed: " + reason
		));
	}

	public String getMessage()       { return message; }
	public String getType()          { return type; }
	public LocalDateTime getSentAt() { return sentAt; }
	public boolean isRead()          { return isRead; }
	public String getAccountNumber() { return accountNumber; }
	public void markRead()           { this.isRead = true; }

	@Override
	public String toString() {
		return "[" + type + "] " + message + "  (" + sentAt.toLocalDate() + ")";
	}
}
