package src;

/**
 * Class Librarian (child dari Person)
 * Merepresentasikan petugas perpustakaan
 * Inheritance: extends Person
 */
public class Librarian extends Person {

    private String employeeCode;
    private String shift; // "Pagi" / "Siang" / "Sore"

    // Constructor
    public Librarian(String id, String name, String phone, String employeeCode, String shift) {
        super(id, name, phone);
        this.employeeCode = employeeCode;
        this.shift = shift;
    }

    // Getters
    public String getEmployeeCode() { return employeeCode; }
    public String getShift() { return shift; }
    public void setShift(String shift) { this.shift = shift; }

    @Override
    public String getRole() { return "Pustakawan"; }

    @Override
    public String toString() {
        return super.toString()
                + " | Kode: " + employeeCode
                + " | Shift: " + shift;
    }
}