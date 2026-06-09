package project;

import java.util.ArrayList;
import java.util.List;

public class UserAccount extends Person implements TransactionActions {

    private static int nextId = 1;

    private int id;
    private String dob;
    private double balance;
    private String nid;
    private String status; 
    
    private List<FDAccount> fds;
    private List<LoanAccount> loans;

    //For registering new users
    public UserAccount(String name, String password, String dob, double balance, String nid) {
        super(name, password);
        this.id = 0; // ID is 0 until approved
        this.dob = dob;
        this.balance = balance;
        this.nid = nid;
        this.status = "PENDING"; 
        this.fds = new ArrayList<>();
        this.loans = new ArrayList<>();
    }

    //For loading data from file
    public UserAccount(int id, String name, String password, String dob, double balance, String nid, String status) {
        super(name, password);
        this.id = id;
        this.dob = dob;
        this.balance = balance;
        this.nid = nid;
        this.status = status;
        this.fds = new ArrayList<>();
        this.loans = new ArrayList<>();

        if (id >= nextId) {
            nextId = id + 1;
        }
    }
    
    // Method to assign ID upon approval
    public void assignId() {
        if (this.id == 0) {
            this.id = nextId;
            nextId++;
        }
    }

    public int getId() {
        return id;
    }

    public String getDob() {
        return dob;
    }

    public double getBalance() {
        return balance;
    }

    public String getNid() {
        return nid;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
    
    public List<FDAccount> getFds() {
        return fds;
    }
    
    public List<LoanAccount> getLoans() {
        return loans;
    }

    @Override
    public boolean deposit(double amount) {
        if (amount > 0) {
            this.balance += amount;
            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean withdraw(double amount) {
        if (amount <= balance) {
            this.balance -= amount;
            return true;
        } else {
            return false;
        }
    }

    @Override
    public String showInfo() {
        String displayId = (id == 0) ? "N/A" : String.valueOf(id);
        return String.format("[USER] ID: %-5s | Name: %-20s | NID: %-10s | DOB - %-12s | Status: %-20s | Balance: $%.2f", displayId, name, nid, dob, status, balance);
    }
}