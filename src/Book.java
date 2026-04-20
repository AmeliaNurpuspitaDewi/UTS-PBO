package src;

/**
 * Class Book – merepresentasikan buku di perpustakaan
 * Menggunakan Encapsulation (semua atribut private)
 */
public class Book {

    // Private attributes
    private String bookId;
    private String title;
    private String author;
    private String category;
    private boolean isAvailable;

    /**
     * Constructor 1 – Buku dengan semua detail
     * Overloading Constructor
     */
    public Book(String bookId, String title, String author, String category) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.category = category;
        this.isAvailable = true;
    }

    /**
     * Constructor 2 – Buku dengan detail minimal (tanpa kategori, default "Umum")
     * Overloading Constructor
     */
    public Book(String bookId, String title, String author) {
        this(bookId, title, author, "Umum");
    }

    // ── Getters & Setters (Encapsulation) ────────────────────────────────────
    public String getBookId() { return bookId; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getCategory() { return category; }
    public boolean isAvailable() { return isAvailable; }

    public void setAvailable(boolean available) { isAvailable = available; }
    public void setCategory(String category) { this.category = category; }

    // ── Method bisnis ─────────────────────────────────────────────────────────

    /** Tandai buku sebagai dipinjam */
    public boolean checkout() {
        if (!isAvailable) {
            System.out.println("❌ Buku \"" + title + "\" sedang dipinjam.");
            return false;
        }
        isAvailable = false;
        return true;
    }

    /** Tandai buku sebagai tersedia kembali */
    public void returnBook() {
        isAvailable = true;
    }

    @Override
    public String toString() {
        return "[" + bookId + "] " + title
                + " by " + author
                + " | Kategori: " + category
                + " | Status: " + (isAvailable ? "✅ Tersedia" : "📕 Dipinjam");
    }
}