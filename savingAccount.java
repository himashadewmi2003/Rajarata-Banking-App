package bank;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Scanner;

// Savings account - minimum balance Rs.500, interest 3% per 30 days
public class savingAccount extends CreatAccount implements java.io.Serializable {
	private static final long serialVersionUID = 1L;
	public LocalDate startDate;

	public void creatAccount(String username) {
		setUsername(username);
		setAccNum();
		setBalance();
		setPin();
		System.out.println("Account Name : "    + getUsername());
		System.out.println("Account Number : "  + getAccNumber());
		System.out.println("Account Balance is Rs." + getbalance());
		System.out.println("Account pin : "     + getPin());
		startDate = LocalDate.now();
	}

	// Minimum Rs.500 must remain after withdrawal
	public void withdrawmoney() {
		System.out.println("Enter the Withdraw ammount");
		double x = input.nextDouble();
		if (x < (getbalance() - 500)) {
			withdraw(x);
		} else {
			System.out.println("Account must have munimam Rs.500.00");
		}
	}

	public void Deposite() {
		System.out.println("Enter the Deposite ammount");
		double r = input.nextDouble();
		input.nextLine();
		deposite(r);
	}

	// Calculates interest for every full 30-day period since last update
	// 3% per period, applied to running balance
	public void interestrate() { 
		LocalDate currentDate = LocalDate.now();
		double interstMoney;
		Long differance = ChronoUnit.DAYS.between(startDate, currentDate);

		if (differance > 30) {
			int count = 0;
			while (differance >= 30) {
				differance = differance - 30;
				count = count + 1;
			}
			for (int i = 0; i < count; i++) {
				interstMoney = (getbalance() / 100) * 3;
				setInterstBalance(interstMoney);
			}
			startDate = currentDate;
		}
	}
}
