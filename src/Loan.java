package src;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Class Loan – merepresentasikan transaksi peminjaman
 * Mengandung logika tenggat waktu dan perhitungan denda
 */
public class Loan {

    private static int loanCounter = 1000;

    // Private attributes (Encapsulation)
    private String loanId;
    private String memberId;
    private String bookId;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private boolean isReturned;

    public static final int LOAN_PERIOD_DAYS = 7;
    public static final int FINE_PER_DAY = 10000;

    /**
     * Constructor 1 – Peminjaman baru mulai hari ini
     * Overloading Constructor
     */
    public Loan(String memberId, String bookId) {
        this.loanId = "LN" + (++loanCounter);
        this.memberId = memberId;
        this.bookId = bookId;
        this.borrowDate = LocalDate.now();
        this.dueDate = LocalDate.now().plusDays(LOAN_PERIOD_DAYS);
        this.isReturned = false;
    }

    /**
     * Constructor 2 – Peminjaman dengan tanggal pinjam kustom (untuk testing)
     * Overloading Constructor
     */
    public Loan(String memberId, String bookId, LocalDate borrowDate) {
        this.loanId = "LN" + (++loanCounter);
        this.memberId = memberId;
        this.bookId = bookId;
        this.borrowDate = borrowDate;
        this.dueDate = borrowDate.plusDays(LOAN_PERIOD_DAYS);
        this.isReturned = false;
    }

    // ── Method bisnis ─────────────────────────────────────────────────────────

    /** Hitung hari keterlambatan */
    public long getOverdueDays() {
        LocalDate checkDate = (returnDate != null) ? returnDate : LocalDate.now();
        long overdue = ChronoUnit.DAYS.between(dueDate, checkDate);
        return Math.max(0, overdue);
    }

    /** Hitung total denda */
    public long calculateFine() {
        return getOverdueDays() * FINE_PER_DAY;
    }

    /** Proses pengembalian buku */
    public long processReturn() {
        this.returnDate = LocalDate.now();
        this.isReturned = true;
        return calculateFine();
    }

    /** Cek apakah sudah melewati tenggat */
    public boolean isOverdue() {
        return !isReturned && LocalDate.now().isAfter(dueDate);
    }

    // ── Getters ───────────────────────────────────────────────────────────────
    public String getLoanId() { return loanId; }
    public String getMemberId() { return memberId; }
    public String getBookId() { return bookId; }
    public LocalDate getBorrowDate() { return borrowDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public boolean isReturned() { return isReturned; }

    @Override
    public String toString() {
        String status = isReturned
                ? "✅ Dikembalikan (" + returnDate + ")"
                : (isOverdue() ? "⚠️ Terlambat " + getOverdueDays() + " hari" : "📖 Dipinjam");

        return "Loan [" + loanId + "]"
                + "\n   Member ID   : " + memberId
                + "\n   Book ID     : " + bookId
                + "\n   Pinjam      : " + borrowDate
                + "\n   Tenggat     : " + dueDate
                + "\n   Status      : " + status
                + (calculateFine() > 0 ? "\n   Denda       : Rp " + String.format("%,d", calculateFine()) : "");
    }
}