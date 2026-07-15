package bank;
import java.util.List;
import java.util.ArrayList;
import java.util.Scanner;

public class AdminManager  {
	private List<Admin>admins;
	Scanner input=new Scanner(System.in);
	
	
	public AdminManager() {
		admins=new ArrayList<>();
	}
	public void addStaff(Admin admin) {
		admins.add(admin);
	}
	 public void displayStaff() {
	        for (Admin admin : admins) {
	            System.out.println("Name: " + admin.getAdminName());
	            System.out.println("ID: " + admin.getAdminId());
	        }
	 }
	 public List<Admin> getstaffs(){
		 return admins;
		 
	 }
}

