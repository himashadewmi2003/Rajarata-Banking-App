package bank;

import java.io.*;
import java.util.ArrayList;

// Saves and loads the full list of users to/from bankusers.dat
// Replaces the old saveAccount.java which only saved one account at a time
public class UserManager {
	protected ArrayList<User> users;

	public UserManager() {
		users = new ArrayList<>();
	}

	public void readData() {
		try {
			ObjectInputStream ois = new ObjectInputStream(new FileInputStream("bankusers.dat"));
			users = (ArrayList<User>) ois.readObject();
			ois.close();
		} catch (FileNotFoundException e) {
			// First run - no file yet, start with empty list
			users = new ArrayList<>();
		} catch (Exception e) {
			System.out.println("Error reading data: " + e.getMessage());
			users = new ArrayList<>();
		}
	}

	public void saveData() {
		try {
			ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("bankusers.dat"));
			oos.writeObject(users);
			oos.close();
			System.out.println("Data saved successfully.");
		} catch (IOException e) {
			System.out.println("Error saving data: " + e.getMessage());
		}
	}
}
