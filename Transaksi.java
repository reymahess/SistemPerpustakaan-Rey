import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Transaksi {

    private static int counter = 0;

    private final String idTransaksi;
    private final Buku buku;
    private final Anggota peminjam;
    private final LocalDate tanggalPinjam;
    private LocalDate tanggalKembali; // null selama buku belum dikembalikan
    private boolean sudahKembali;

    // Constructor untuk transaksi BARU (dipakai saat menu "Pinjam Buku")
    public Transaksi(Buku buku, Anggota peminjam) {
        counter++;
        this.idTransaksi = "TRX" + counter;
        this.buku = buku;
        this.peminjam = peminjam;
        this.tanggalPinjam = LocalDate.now();
        this.tanggalKembali = null;
        this.sudahKembali = false;
    }

    // Constructor untuk transaksi yang DIMUAT ULANG dari file.
    // idTransaksi & status dipakai apa adanya (tidak menambah counter).
    public Transaksi(String idTransaksi, Buku buku, Anggota peminjam,
                      LocalDate tanggalPinjam, LocalDate tanggalKembali, boolean sudahKembali) {
        this.idTransaksi = idTransaksi;
        this.buku = buku;
        this.peminjam = peminjam;
        this.tanggalPinjam = tanggalPinjam;
        this.tanggalKembali = tanggalKembali;
        this.sudahKembali = sudahKembali;
    }

    // Dipanggil setelah semua transaksi dimuat dari file, supaya id transaksi
    // BARU (TRX...) tidak bentrok dengan id yang sudah ada di file.
    public static void sinkronkanCounter(int idTerbesar) {
        if (idTerbesar > counter) {
            counter = idTerbesar;
        }
    }

    public String getIdTransaksi() {
        return idTransaksi;
    }

    public Buku getBuku() {
        return buku;
    }

    public Anggota getPeminjam() {
        return peminjam;
    }

    public LocalDate getTanggalPinjam() {
        return tanggalPinjam;
    }

    public LocalDate getTanggalKembali() {
        return tanggalKembali;
    }

    public boolean isSudahKembali() {
        return sudahKembali;
    }

    /**
     * Menandai buku dikembalikan hari ini, lalu menghitung denda.
     * Return: nominal denda (0 kalau tidak telat).
     */
    public double kembalikanBuku() {
        this.tanggalKembali = LocalDate.now();
        this.sudahKembali = true;
        buku.tambahStok();

        long lamaPinjam = ChronoUnit.DAYS.between(tanggalPinjam, tanggalKembali);
        long maksHari = peminjam.getMaksHariPinjam();
        long hariTerlambat = lamaPinjam - maksHari;

        return peminjam.hitungDenda(hariTerlambat);
    }

    // Format: idTransaksi;kodeBuku;idAnggota;tanggalPinjam;tanggalKembali(atau "-");sudahKembali
    public String toFileString() {
        String kembali = (tanggalKembali == null) ? "-" : tanggalKembali.toString();
        return idTransaksi + ";" + buku.getKodeBuku() + ";" + peminjam.getIdAnggota() + ";"
                + tanggalPinjam + ";" + kembali + ";" + sudahKembali;
    }

    @Override
    public String toString() {
        String status = sudahKembali ? "Sudah kembali (" + tanggalKembali + ")" : "Sedang dipinjam";
        return idTransaksi + " | " + buku.getJudul() + " dipinjam oleh " + peminjam.getNama()
                + " sejak " + tanggalPinjam + " | " + status;
    }
}