package src;

/**
 * Abstract class Person sebagai parent class
 * Menggunakan encapsulation (private attributes) dan abstraksi
 */
public abstract class Person {
    private String id;
    private String name;
    private String phone;

    // Constructor
    public Person(String id, String name, String phone) {
        this.id = id;
        this.name = name;
        this.phone = phone;
    }

    // Getters & Setters (Encapsulation)
    public String getId() { return id; }
    public String getName() { return name; }
    public String getPhone() { return phone; }

    public void setName(String name) { this.name = name; }
    public void setPhone(String phone) { this.phone = phone; }

    // Abstract method - wajib diimplementasi child class
    public abstract String getRole();

    @Override
    public String toString() {
        return "[" + getRole() + "] " + name + " (ID: " + id + ")";
    }
}