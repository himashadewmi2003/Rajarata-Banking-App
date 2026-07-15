package bank;
import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// BONUS: Fraud detection - flags large withdrawals and repeated failed logins
public class FraudDetection implements Serializable {

	private static final long serialVersionUID = 1L;

	private static final double LARGE_WITHDRAWAL_THRESHOLD = 50000.0;  // flag if above Rs.50,000
	private static final int    MAX_FAILED_LOGINS          = 3;        // flag after 3 failed attempts

	// Tracks how many times each account has failed to login
	private static Map<String, Integer> failedLoginAttempts = new HashMap<>();

	public static boolean isLargeWithdrawal(double amount) {
		return amount >= LARGE_WITHDRAWAL_THRESHOLD;
	}

	// Returns true if the withdrawal is 80% or more of the current balance
	public static boolean isUnusualWithdrawal(double amount, double balance) {
		return balance > 0 && (amount / balance) >= 0.80;
	}

	// Increments failed login count - returns true if threshold is reached
	public static boolean recordFailedLogin(String accountNumber) {
		int attempts = failedLoginAttempts.getOrDefault(accountNumber, 0) + 1;
		failedLoginAttempts.put(accountNumber, attempts);
		if (attempts >= MAX_FAILED_LOGINS) {
			AuditLog.log("FraudFlag",
				"Account " + accountNumber + " had " + attempts + " failed login attempts.",
				accountNumber);
			System.out.println("⚠ FRAUD ALERT: Multiple failed logins detected for account " + accountNumber);
			return true;
		}
		return false;
	}

	// Clears failed login count on successful login
	public static void resetFailedLogin(String accountNumber) {
		failedLoginAttempts.remove(accountNumber);
	}

	public static int getFailedLoginCount(String accountNumber) {
		return failedLoginAttempts.getOrDefault(accountNumber, 0);
	}

	// Checks a withdrawal or transfer for suspicious patterns
	// Flags to audit log and adds a notification if anything looks off
	public static boolean analyseTransaction(CreatAccount acc, double amount, String type,
	                                          List<Notification> notifList) {
		boolean flagged = false;

		if (type.equalsIgnoreCase("Withdraw") || type.equalsIgnoreCase("Transfer Out")) {
			if (isLargeWithdrawal(amount)) {
				String msg = "Large withdrawal of Rs." + String.format("%.2f", amount) +
				             " from account " + acc.getAccNumber();
				AuditLog.log("FraudFlag", msg, acc.getAccNumber());
				notifList.add(new Notification(acc.getAccNumber(), "Fraud",
					"⚠ Fraud Alert: " + msg + ". If this was not you, contact the bank."));
				flagged = true;
			}
			if (isUnusualWithdrawal(amount, acc.getbalance())) {
				String msg = "Unusual withdrawal: Rs." + String.format("%.2f", amount) +
				             " (80%+ of balance) from account " + acc.getAccNumber();
				AuditLog.log("FraudFlag", msg, acc.getAccNumber());
				notifList.add(new Notification(acc.getAccNumber(), "Fraud",
					"⚠ Fraud Alert: " + msg));
				flagged = true;
			}
		}
		return flagged;
	}
}
