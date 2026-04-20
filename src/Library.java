package src;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Class Library – pusat kendali sistem perpustakaan
 * Mengelola koleksi buku, member, dan transaksi peminjaman
 */
public class Library {

    private String libraryName;
    private List<Book> books;
    private List<Member> members;
    private List<Loan> loans;
    private List<Librarian> librarians;

    // Constructor
    public Library(String libraryName) {
        this.libraryName = libraryName;
        this.books = new ArrayList<>();
        this.members = new ArrayList<>();
        this.loans = new ArrayList<>();
        this.librarians = new ArrayList<>();
    }

    // ════════════════════════════════════════════════════════════════
    //  MANAJEMEN BUKU
    // ════════════════════════════════════════════════════════════════

    public void addBook(Book book) {
        books.add(book);
        System.out.println("📚 Buku ditambahkan: " + book.getTitle());
    }

    public Optional<Book> findBook(String bookId) {
        return books.stream().filter(b -> b.getBookId().equals(bookId)).findFirst();
    }

    /**
     * Overloading: cari buku berdasarkan judul (sebagian)
     */
    public List<Book> findBook(String keyword, boolean byTitle) {
        List<Book> result = new ArrayList<>();
        for (Book b : books) {
            if (byTitle && b.getTitle().toLowerCase().contains(keyword.toLowerCase())) {
                result.add(b);
            } else if (!byTitle && b.getAuthor().toLowerCase().contains(keyword.toLowerCase())) {
                result.add(b);
            }
        }
        return result;
    }

    public void listAllBooks() {
        System.out.println("\n══════════ DAFTAR BUKU ══════════");
        if (books.isEmpty()) { System.out.println("  (Tidak ada buku)"); return; }
        books.forEach(b -> System.out.println("  " + b));
        System.out.println("═════════════════════════════════");
    }

    // ════════════════════════════════════════════════════════════════
    //  MANAJEMEN MEMBER
    // ════════════════════════════════════════════════════════════════

    public void registerMember(Member member) {
        members.add(member);
        System.out.println("👤 Member terdaftar: " + member.getName()
                + " | Aktif hingga: " + member.getActiveUntil()
                + " | Biaya: Rp " + String.format("%,d", Member.MEMBERSHIP_FEE));
    }

    public Optional<Member> findMember(String memberId) {
        return members.stream().filter(m -> m.getId().equals(memberId)).findFirst();
    }

    public void listAllMembers() {
        System.out.println("\n══════════ DAFTAR MEMBER ══════════");
        if (members.isEmpty()) { System.out.println("  (Tidak ada member)"); return; }
        members.forEach(m -> System.out.println("  " + m + "\n"));
        System.out.println("══════════════════════════════════");
    }

    // ════════════════════════════════════════════════════════════════
    //  TRANSAKSI PEMINJAMAN
    // ════════════════════════════════════════════════════════════════

    /**
     * Proses peminjaman buku
     */
    public boolean borrowBook(String memberId, String bookId) {
        Optional<Member> optMember = findMember(memberId);
        Optional<Book> optBook = findBook(bookId);

        if (optMember.isEmpty()) {
            System.out.println("❌ Member ID '" + memberId + "' tidak ditemukan.");
            return false;
        }
        if (optBook.isEmpty()) {
            System.out.println("❌ Buku ID '" + bookId + "' tidak ditemukan.");
            return false;
        }

        Member member = optMember.get();
        Book book = optBook.get();

        // Validasi member aktif
        if (!member.isActive()) {
            System.out.println("❌ Member tidak aktif. Silakan perpanjang keanggotaan.");
            return false;
        }

        // Validasi denda belum dibayar
        if (!member.isHasPaidFine()) {
            System.out.println("❌ Member masih memiliki denda yang belum dibayar.");
            return false;
        }

        // Validasi kuota pinjam
        if (!member.canBorrow()) {
            System.out.println("❌ Kuota pinjam penuh (" + member.getCurrentBorrowCount()
                    + "/" + member.getMaxBorrow() + " buku).");
            return false;
        }

        // Validasi buku tersedia
        if (!book.checkout()) {
            return false;
        }

        member.addBorrowedBook(bookId);
        Loan loan = new Loan(memberId, bookId);
        loans.add(loan);

        System.out.println("\n📋 PEMINJAMAN BERHASIL");
        System.out.println("   Member  : " + member.getName());
        System.out.println("   Buku    : " + book.getTitle());
        System.out.println("   Tenggat : " + loan.getDueDate());
        System.out.println("   LoanID  : " + loan.getLoanId());
        return true;
    }

    /**
     * Proses pengembalian buku
     */
    public boolean returnBook(String memberId, String bookId) {
        Optional<Member> optMember = findMember(memberId);
        Optional<Book> optBook = findBook(bookId);

        if (optMember.isEmpty() || optBook.isEmpty()) {
            System.out.println("❌ Data tidak ditemukan.");
            return false;
        }

        Member member = optMember.get();
        Book book = optBook.get();

        // Cari loan aktif
        Optional<Loan> optLoan = loans.stream()
                .filter(l -> l.getMemberId().equals(memberId)
                        && l.getBookId().equals(bookId)
                        && !l.isReturned())
                .findFirst();

        if (optLoan.isEmpty()) {
            System.out.println("❌ Tidak ditemukan transaksi pinjam aktif untuk buku ini.");
            return false;
        }

        Loan loan = optLoan.get();
        long fine = loan.processReturn();

        System.out.println("\n📋 PENGEMBALIAN BUKU");
        System.out.println("   Member  : " + member.getName());
        System.out.println("   Buku    : " + book.getTitle());

        if (fine > 0) {
            System.out.println("   ⚠️  Terlambat " + loan.getOverdueDays() + " hari");
            System.out.println("   💰 Denda    : Rp " + String.format("%,d", fine));
            System.out.println("   (Harap bayar denda sebelum meminjam lagi)");
            member.setHasPaidFine(false); // tandai ada denda belum bayar
        } else {
            System.out.println("   ✅ Tepat waktu. Tidak ada denda.");
        }

        member.removeBorrowedBook(bookId);
        book.returnBook();
        System.out.println("   Status buku diperbarui: ✅ Tersedia");
        return true;
    }

    /**
     * Bayar denda member
     */
    public void payFine(String memberId) {
        Optional<Member> opt = findMember(memberId);
        if (opt.isEmpty()) { System.out.println("❌ Member tidak ditemukan."); return; }

        Member member = opt.get();
        if (member.isHasPaidFine()) {
            System.out.println("ℹ️  " + member.getName() + " tidak memiliki denda.");
        } else {
            member.setHasPaidFine(true);
            System.out.println("✅ Denda " + member.getName() + " telah dibayar lunas.");
        }
    }

    /**
     * Lihat riwayat pinjam member
     */
    public void showLoanHistory(String memberId) {
        System.out.println("\n══════════ RIWAYAT PINJAM (" + memberId + ") ══════════");
        boolean found = false;
        for (Loan l : loans) {
            if (l.getMemberId().equals(memberId)) {
                System.out.println(l);
                System.out.println("  ─────────────────────────────────");
                found = true;
            }
        }
        if (!found) System.out.println("  (Tidak ada riwayat pinjam)");
        System.out.println("════════════════════════════════════════");
    }

    /**
     * Tambah pustakawan
     */
    public void addLibrarian(Librarian librarian) {
        librarians.add(librarian);
        System.out.println("👨‍💼 Pustakawan ditambahkan: " + librarian.getName());
    }

    public String getLibraryName() { return libraryName; }
}