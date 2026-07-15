package bank;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

// Manages all loans in the system - add, find, save, load
public class LoanManager implements Serializable {

	private static final long serialVersionUID = 1L;
	protected ArrayList<Loan> loans;
	private int nextLoanId = 1;  // auto-increments each time a loan is added

	public LoanManager() {
		loans = new ArrayList<>();
	}

	public void addLoan(Loan loan) {
		loan.setLoanId(nextLoanId++);
		loans.add(loan);
		System.out.println("Loan application submitted. Loan ID: " + loan.getLoanId());
	}

	// Returns all loans linked to a specific account number
	public List<Loan> getLoansForAccount(String accountNumber) {
		List<Loan> result = new ArrayList<>();
		for (Loan l : loans) {
			if (l.getAccountNumber().equals(accountNumber)) {
				result.add(l);
			}
		}
		return result;
	}

	// Returns only loans waiting for staff approval
	public List<Loan> getPendingLoans() {
		List<Loan> result = new ArrayList<>();
		for (Loan l : loans) {
			if (l.getStatus().equals("Pending")) {
				result.add(l);
			}
		}
		return result;
	}

	public ArrayList<Loan> getAllLoans() {
		return loans;
	}

	public Loan findLoanById(int id) {
		for (Loan l : loans) {
			if (l.getLoanId() == id) return l;
		}
		return null;
	}

	public void saveData() {
		try {
			ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("bankloans.dat"));
			oos.writeObject(this);
			oos.close();
			System.out.println("Loan data saved successfully.");
		} catch (IOException e) {
			System.out.println("Error saving loan data: " + e.getMessage());
		}
	}

	public static LoanManager readData() {
		try {
			ObjectInputStream ois = new ObjectInputStream(new FileInputStream("bankloans.dat"));
			LoanManager lm = (LoanManager) ois.readObject();
			ois.close();
			return lm;
		} catch (FileNotFoundException e) {
			// No file yet - return a fresh manager
			return new LoanManager();
		} catch (Exception e) {
			System.out.println("Error reading loan data: " + e.getMessage());
			return new LoanManager();
		}
	}
}
