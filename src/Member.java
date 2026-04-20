package src;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Class Member (child dari Person)
 * Mengelola data keanggotaan, batas pinjam, dan daftar buku dipinjam
 * Inheritance: extends Person
 */
public class Member extends Person {

    // Private attributes (Encapsulation)
    private LocalDate memberSince;
    private LocalDate activeUntil;
    private int maxBorrow;          // Ditentukan dari digit akhir NIM
    private List<String> borrowedBookIds;
    private boolean hasPaidFine;

    // Biaya keanggotaan (konstanta)
    public static final int MEMBERSHIP_FEE = 30000;
    public static final int MEMBERSHIP_DAYS = 30;

    /**
     * Constructor 1 – Member baru dengan NIM digit akhir
     * NIM digit akhir mahasiswa = 7 → batas pinjam 5 buku (range 7-9)
     * Overloading Constructor
     */
    public Member(String memberId, String name, String phone, int nimLastDigit) {
        super(memberId, name, phone);
        this.memberSince = LocalDate.now();
        this.activeUntil = LocalDate.now().plusDays(MEMBERSHIP_DAYS);
        this.maxBorrow = resolveMaxBorrow(nimLastDigit);
        this.borrowedBookIds = new ArrayList<>();
        this.hasPaidFine = true;
    }

    /**
     * Constructor 2 – Member dengan tanggal aktif kustom (misal: perpanjangan)
     * Overloading Constructor
     */
    public Member(String memberId, String name, String phone, int nimLastDigit, LocalDate activeUntil) {
        super(memberId, name, phone);
        this.memberSince = LocalDate.now();
        this.activeUntil = activeUntil;
        this.maxBorrow = resolveMaxBorrow(nimLastDigit);
        this.borrowedBookIds = new ArrayList<>();
        this.hasPaidFine = true;
    }

    // ── Logika batas pinjam berdasarkan digit akhir NIM ──────────────────────
    private int resolveMaxBorrow(int nimLastDigit) {
        if (nimLastDigit >= 0 && nimLastDigit <= 3) return 2;
        else if (nimLastDigit >= 4 && nimLastDigit <= 6) return 3;
        else return 5; // 7-9
    }

    // ── Method bisnis ─────────────────────────────────────────────────────────

    /** Cek apakah member masih aktif */
    public boolean isActive() {
        return LocalDate.now().isBefore(activeUntil) || LocalDate.now().isEqual(activeUntil);
    }

    /** Perpanjang keanggotaan 30 hari dari sekarang */
    public void renewMembership() {
        this.activeUntil = LocalDate.now().plusDays(MEMBERSHIP_DAYS);
        System.out.println("✅ Keanggotaan " + getName() + " diperpanjang hingga " + activeUntil);
    }

    /** Tambah ID buku ke daftar pinjaman */
    public boolean addBorrowedBook(String bookId) {
        if (borrowedBookIds.size() >= maxBorrow) {
            System.out.println("❌ Kuota pinjam penuh! Maksimal " + maxBorrow + " buku.");
            return false;
        }
        borrowedBookIds.add(bookId);
        return true;
    }

    /** Hapus ID buku dari daftar pinjaman */
    public boolean removeBorrowedBook(String bookId) {
        return borrowedBookIds.remove(bookId);
    }

    /** Cek apakah member bisa meminjam */
    public boolean canBorrow() {
        return isActive() && borrowedBookIds.size() < maxBorrow && hasPaidFine;
    }

    // ── Getters & Setters ─────────────────────────────────────────────────────
    public LocalDate getActiveUntil() { return activeUntil; }
    public int getMaxBorrow() { return maxBorrow; }
    public List<String> getBorrowedBookIds() { return new ArrayList<>(borrowedBookIds); }
    public int getCurrentBorrowCount() { return borrowedBookIds.size(); }
    public boolean isHasPaidFine() { return hasPaidFine; }
    public void setHasPaidFine(boolean hasPaidFine) { this.hasPaidFine = hasPaidFine; }

    @Override
    public String getRole() { return "Member"; }

    @Override
    public String toString() {
        return super.toString()
                + "\n   Status       : " + (isActive() ? "✅ Aktif" : "❌ Tidak Aktif")
                + "\n   Aktif hingga : " + activeUntil
                + "\n   Pinjam       : " + getCurrentBorrowCount() + "/" + maxBorrow + " buku";
    }
}