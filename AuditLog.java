package bank;
import java.io.*;
import java.time.LocalDateTime;
import java.util.ArrayList;

// Records invalid or suspicious operations to a persistent log
// Events: FailedLogin, Overdraft, UnauthorizedAccess, FraudFlag, AccountFrozen, AccountUnfrozen
public class AuditLog implements Serializable {

	private static final long serialVersionUID = 1L;

	private String event;
	private String details;
	private LocalDateTime timestamp;
	private String accountNumber;  // null if not account-specific

	public AuditLog(String event, String details, String accountNumber) {
		this.event         = event;
		this.details       = details;
		this.accountNumber = accountNumber;
		this.timestamp     = LocalDateTime.now();
	}

	public String getEvent()            { return event; }
	public String getDetails()          { return details; }
	public LocalDateTime getTimestamp() { return timestamp; }
	public String getAccountNumber()    { return accountNumber; }

	@Override
	public String toString() {
		return "[" + timestamp.toLocalDate() + " " +
		       timestamp.toLocalTime().toString().substring(0, 8) + "]" +
		       " [" + event + "] " + details +
		       (accountNumber != null ? "  (Acc: " + accountNumber + ")" : "");
	}

	// Static log list + persistence

	private static ArrayList<AuditLog> logList = new ArrayList<>();

	// Creates a new log entry, prints it, and saves to file
	public static void log(String event, String details, String accountNumber) {
		AuditLog entry = new AuditLog(event, details, accountNumber);
		logList.add(entry);
		System.out.println("AUDIT: " + entry);
		appendToFile(entry);
	}

	public static ArrayList<AuditLog> getLogList() {
		return logList;
	}

	public static void loadFromFile() {
		try {
			ObjectInputStream ois = new ObjectInputStream(new FileInputStream("auditlog.dat"));
			logList = (ArrayList<AuditLog>) ois.readObject();
			ois.close();
		} catch (FileNotFoundException e) {
			logList = new ArrayList<>();
		} catch (Exception e) {
			logList = new ArrayList<>();
		}
	}

	// Re-saves the full list each time (simple approach matching project style)
	private static void appendToFile(AuditLog entry) {
		try {
			ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("auditlog.dat"));
			oos.writeObject(logList);
			oos.close();
		} catch (IOException e) {
			System.out.println("Error writing audit log: " + e.getMessage());
		}
	}
}
