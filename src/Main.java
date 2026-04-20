package src;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

/**
 * Main class – Entry point aplikasi Sistem Manajemen Perpustakaan
 * Menampilkan menu interaktif dan demonstrasi semua konsep OOP
 */
public class Main {

    private static Library library;
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {

        // ── Inisialisasi sistem ───────────────────────────────────────────────
        library = new Library("Perpustakaan Nusantara");
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║   " + library.getLibraryName() + "             ║");
        System.out.println("║   Sistem Manajemen Perpustakaan Mini     ║");
        System.out.println("╚══════════════════════════════════════════╝\n");

        // ── Seed data awal ────────────────────────────────────────────────────
        seedData();

        // ── Menu utama ────────────────────────────────────────────────────────
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Pilih menu: ");

            switch (choice) {
                case 1  -> menuDaftarMember();
                case 2  -> menuPerpanjangMember();
                case 3  -> library.listAllBooks();
                case 4  -> library.listAllMembers();
                case 5  -> menuCariBuku();
                case 6  -> menuPinjamBuku();
                case 7  -> menuKembalikanBuku();
                case 8  -> menuBayarDenda();
                case 9  -> menuRiwayatPinjam();
                case 10 -> menuTambahBuku();
                case 0  -> { running = false; System.out.println("👋 Terima kasih!"); }
                default -> System.out.println("⚠️  Pilihan tidak valid.");
            }
        }

        scanner.close();
    }

    // ════════════════════════════════════════════════════════════════
    //  SEED DATA – Data awal untuk demonstrasi
    // ════════════════════════════════════════════════════════════════
    private static void seedData() {
        System.out.println("── Menginisialisasi data awal... ──");

        // Pustakawan
        Librarian lib1 = new Librarian("L001", "Budi Santoso", "08111", "EMP-01", "Pagi");
        library.addLibrarian(lib1);

        // Buku – menggunakan dua constructor berbeda (Overloading)
        library.addBook(new Book("B001", "Pemrograman Java Modern", "Agus Permana", "Teknologi"));
        library.addBook(new Book("B002", "Struktur Data & Algoritma", "Dewi Rahayu", "Teknologi"));
        library.addBook(new Book("B003", "Basis Data Relasional", "Hendra Wijaya", "Teknologi"));
        library.addBook(new Book("B004", "Laskar Pelangi", "Andrea Hirata"));        // constructor 2
        library.addBook(new Book("B005", "Bumi Manusia", "Pramoedya Ananta Toer")); // constructor 2
        library.addBook(new Book("B006", "Filosofi Teras", "Henry Manampiring", "Filsafat"));

        // Member – digit akhir NIM = 7 → batas 5 buku (NIM range 7-9)
        // Gunakan konstruktor 1 dan 2 (Overloading)
        Member m1 = new Member("M001", "Andi Pratama", "08222", 7);
        Member m2 = new Member("M002", "Sari Dewi", "08333", 2);  // batas 2 buku
        // Member dengan tanggal aktif kustom (sudah hampir kadaluarsa)
        Member m3 = new Member("M003", "Riko Habibie", "08444", 8,
                LocalDate.now().plusDays(2)); // hampir expire

        library.registerMember(m1);
        library.registerMember(m2);
        library.registerMember(m3);

        System.out.println("── Data awal siap. ──\n");
    }

    // ════════════════════════════════════════════════════════════════
    //  MENU HANDLERS
    // ════════════════════════════════════════════════════════════════

    private static void printMenu() {
        System.out.println("\n╔══════════════════════════════╗");
        System.out.println("║         MENU UTAMA           ║");
        System.out.println("╠══════════════════════════════╣");
        System.out.println("║  1. Daftar Member Baru       ║");
        System.out.println("║  2. Perpanjang Keanggotaan   ║");
        System.out.println("║  3. Lihat Semua Buku         ║");
        System.out.println("║  4. Lihat Semua Member       ║");
        System.out.println("║  5. Cari Buku                ║");
        System.out.println("║  6. Pinjam Buku              ║");
        System.out.println("║  7. Kembalikan Buku          ║");
        System.out.println("║  8. Bayar Denda              ║");
        System.out.println("║  9. Riwayat Pinjam           ║");
        System.out.println("║ 10. Tambah Buku Baru         ║");
        System.out.println("║  0. Keluar                   ║");
        System.out.println("╚══════════════════════════════╝");
    }

    private static void menuDaftarMember() {
        System.out.println("\n── PENDAFTARAN MEMBER BARU ──");
        System.out.print("ID Member baru : "); String id = scanner.nextLine().trim();
        System.out.print("Nama           : "); String name = scanner.nextLine().trim();
        System.out.print("Telepon        : "); String phone = scanner.nextLine().trim();
        int nim = readInt("Digit akhir NIM (0-9): ");

        Member m = new Member(id, name, phone, nim);
        library.registerMember(m);
        System.out.println("💳 Biaya keanggotaan: Rp " + String.format("%,d", Member.MEMBERSHIP_FEE));
        System.out.println("📅 Masa aktif: " + Member.MEMBERSHIP_DAYS + " hari");
        System.out.println("📦 Batas pinjam: " + m.getMaxBorrow() + " buku");
    }

    private static void menuPerpanjangMember() {
        System.out.print("\nMasukkan ID Member: ");
        String id = scanner.nextLine().trim();
        library.findMember(id).ifPresentOrElse(
                m -> {
                    m.renewMembership();
                    System.out.println("💳 Biaya perpanjangan: Rp " + String.format("%,d", Member.MEMBERSHIP_FEE));
                },
                () -> System.out.println("❌ Member tidak ditemukan.")
        );
    }

    private static void menuCariBuku() {
        System.out.println("\n── CARI BUKU ──");
        System.out.println("1. Cari berdasarkan Judul");
        System.out.println("2. Cari berdasarkan Penulis");
        int mode = readInt("Pilih: ");
        System.out.print("Kata kunci: ");
        String keyword = scanner.nextLine().trim();

        List<Book> results = library.findBook(keyword, mode == 1);
        if (results.isEmpty()) {
            System.out.println("❌ Tidak ada buku ditemukan.");
        } else {
            System.out.println("\n── Hasil Pencarian ──");
            results.forEach(b -> System.out.println("  " + b));
        }
    }

    private static void menuPinjamBuku() {
        System.out.println("\n── PEMINJAMAN BUKU ──");
        System.out.print("ID Member : "); String mId = scanner.nextLine().trim();
        System.out.print("ID Buku   : "); String bId = scanner.nextLine().trim();
        library.borrowBook(mId, bId);
    }

    private static void menuKembalikanBuku() {
        System.out.println("\n── PENGEMBALIAN BUKU ──");
        System.out.print("ID Member : "); String mId = scanner.nextLine().trim();
        System.out.print("ID Buku   : "); String bId = scanner.nextLine().trim();
        library.returnBook(mId, bId);
    }

    private static void menuBayarDenda() {
        System.out.print("\nID Member yang membayar denda: ");
        String mId = scanner.nextLine().trim();
        library.payFine(mId);
    }

    private static void menuRiwayatPinjam() {
        System.out.print("\nMasukkan ID Member: ");
        String mId = scanner.nextLine().trim();
        library.showLoanHistory(mId);
    }

    private static void menuTambahBuku() {
        System.out.println("\n── TAMBAH BUKU BARU ──");
        System.out.print("ID Buku   : "); String id = scanner.nextLine().trim();
        System.out.print("Judul     : "); String title = scanner.nextLine().trim();
        System.out.print("Penulis   : "); String author = scanner.nextLine().trim();
        System.out.print("Kategori (kosongkan = Umum): "); String cat = scanner.nextLine().trim();

        Book book = cat.isEmpty()
                ? new Book(id, title, author)           // Constructor overload 2
                : new Book(id, title, author, cat);     // Constructor overload 1
        library.addBook(book);
    }

    // ── Helper ────────────────────────────────────────────────────────────────
    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int val = Integer.parseInt(scanner.nextLine().trim());
                return val;
            } catch (NumberFormatException e) {
                System.out.println("⚠️  Masukkan angka yang valid.");
            }
        }
    }
}
