package bank;
import java.util.Scanner;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

// Fixed deposit account - locked for a set number of months
// Early withdrawal incurs a 2% penalty per elapsed month
public class FixedDeposite extends CreatAccount implements java.io.Serializable {
	private static final long serialVersionUID = 1L;
	private Long durationMonths;
	private LocalDate startDate;
	transient Scanner input = new Scanner(System.in);
	LocalDate currentDate = LocalDate.now();
	
	public void setMonths() {
		System.out.println("Enter the deposite months");
		Long R = input.nextLong();
		durationMonths = R;
	}
	public Long getMonths() {
		return durationMonths;
	}
	// Used by GUI to set duration without Scanner
	public void setMonthsReflect(Long months) {
	    this.durationMonths = months;
	}
	public void setStartMonths() {
		startDate = currentDate;
	}
	public LocalDate getStartMonths() {
		return startDate;
	}

	public void creatAccount(String username) {
		setUsername(username);
		setAccNum();
		setBalance();
		setMonths();
		setPin();
		System.out.println("Account Name : "        + getUsername());
		System.out.println("Account Number : "      + getAccNumber());
		System.out.println("Account Balance is Rs." + getbalance());
		System.out.println("Fixed Monthes"          + getMonths());
		System.out.println("Account pin : "         + getPin());	
	}

	// If duration is not completed, user can choose to accept penalty
	// Penalty = 2% per elapsed month deducted from balance
	public void withdraw() {
		double interstMoney = 0;
		Long difference = ChronoUnit.MONTHS.between(startDate, currentDate);
		if (difference >= durationMonths) {
			System.out.println("Withdrawal Sucessfull Rs." + getbalance());
			setbalanceFixed();
		} else {
			System.out.println("Not Completed the deposite dutation ");
			System.out.println("Withdrawal will incur a penalty. Do you wan to continue if yes press 1 else press 2");
			System.out.println("1. Yes");
			System.out.println("2. No");
			int e = input.nextInt();
			if (e == 1) {
				double currentbalance = getbalance();
				for (int i = 0; i < difference; i++) {
					interstMoney = (getbalance() / 100) * 2;
					reduceInterstBalance(interstMoney);
				}
				System.out.println("Panlty amount is Rs."  + (currentbalance - getbalance()));
				System.out.println("Withdrawal Sucessfull Rs." + (currentbalance - getbalance()));
				setbalanceFixed();
			} else {
				System.out.println("Thnak you");
			}
		}
	}

	// Tiered interest based on how many months have passed since deposit start
	// 3m=7%  6m=8%  12m=10%  24m=12.5%  48m=15%  >48m=20%
	public void interstRate() {
		double interstMoney = 0;
		Long difference = ChronoUnit.MONTHS.between(startDate, currentDate);
		if (difference <= 3) {
			for (int count = 1; count < difference; count++) {
				interstMoney = (getbalance() / 100) * 7;
				setInterstBalance(interstMoney);
			}
			interstMoney = 0;
		} else if (difference <= 6) {
			for (int count = 1; count < difference; count++) {
				interstMoney = (getbalance() / 100) * 8;
				setInterstBalance(interstMoney);
			}
			interstMoney = 0;	
		} else if (difference <= 12) {
			for (int count = 1; count < difference; count++) {
				interstMoney = (getbalance() / 100) * 10;
				setInterstBalance(interstMoney);
			}
			interstMoney = 0;	
		} else if (difference <= 24) {
			for (int count = 1; count < difference; count++) {
				interstMoney = (getbalance() / 100) * 12.5;
				setInterstBalance(interstMoney);
			}
			interstMoney = 0;	
		} else if (difference < 48) {
			for (int count = 1; count < difference; count++) {
				interstMoney = (getbalance() / 100) * 15;
				setInterstBalance(interstMoney);
			}
			interstMoney = 0;	
		} else {
			for (int count = 1; count < difference; count++) {
				interstMoney = (getbalance() / 100) * 20;
				setInterstBalance(interstMoney);
			}
			interstMoney = 0;	
		}
	}
}
