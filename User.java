package bank;
import java.util.List;
import java.util.ArrayList;
import java.util.Scanner;

// Represents a customer - holds their username and list of accounts
// Extends CreatAccount so it inherits account operations (used by Transaction and Staff)
public class User extends CreatAccount implements java.io.Serializable {
	private static final long serialVersionUID = 1L;
	private String username;
	private List<CreatAccount> accounts;
	
	// Console version - reads from keyboard
	public void setuser() {
		Scanner input = new Scanner(System.in);
		username = input.nextLine();
	}
	// GUI version - sets directly without Scanner
	public void setuser(String name) {
		username = name;
	}
	public String getusername() {
		return username;
	}
	
	public User() {
		accounts = new ArrayList<>();
	}
	
	public void addAccount(CreatAccount account) {
		accounts.add(account);
	}
	public List<CreatAccount> getaccounts() {
		return accounts;
	}
}
