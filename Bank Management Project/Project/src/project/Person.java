package project;

public abstract class Person {
    protected String name;
    private String password;

    public Person(String name, String password) {
        this.name = name;
        this.password = password;
    }

    // Changed to return String for GUI usage
    public abstract String showInfo();
    
    public String getName() {
        return name;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
}