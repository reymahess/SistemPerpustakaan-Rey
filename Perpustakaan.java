import java.util.ArrayList;
import java.util.List;

public class Perpustakaan {

    private final List<Buku> koleksiBuku;
    private final List<Anggota> daftarAnggota;
    private final List<Transaksi> daftarTransaksi;

    private static final String FILE_BUKU = "data_buku.txt";
    private static final String FILE_ANGGOTA = "data_anggota.txt";

    public Perpustakaan() {
        this.koleksiBuku = new ArrayList<>();
        this.daftarAnggota = new ArrayList<>();
        this.daftarTransaksi = new ArrayList<>();
    }

    // ================= BUKU =================
    public void tambahBuku(Buku buku) {
        koleksiBuku.add(buku);
        System.out.println("Buku berhasil ditambahkan: " + buku);
    }

    public Buku cariBukuByKode(String kode) {
        for (Buku b : koleksiBuku) {
            if (b.getKodeBuku().equalsIgnoreCase(kode)) {
                return b;
            }
        }
        return null; // tidak ditemukan
    }

    public void tampilkanSemuaBuku() {
        if (koleksiBuku.isEmpty()) {
            System.out.println("Belum ada data buku.");
            return;
        }
        System.out.println("=== DAFTAR BUKU ===");
        for (Buku b : koleksiBuku) {
            System.out.println(b);
        }
    }

    // ================= ANGGOTA =================
    public void tambahAnggota(Anggota anggota) {
        daftarAnggota.add(anggota);
        System.out.println("Anggota berhasil ditambahkan.");
    }

    public Anggota cariAnggotaById(String id) {
        for (Anggota a : daftarAnggota) {
            if (a.getIdAnggota().equalsIgnoreCase(id)) {
                return a;
            }
        }
        return null;
    }

    public void tampilkanSemuaAnggota() {
        if (daftarAnggota.isEmpty()) {
            System.out.println("Belum ada data anggota.");
            return;
        }
        System.out.println("=== DAFTAR ANGGOTA ===");

        for (Anggota a : daftarAnggota) {
            a.tampilkanInfo();
        }
    }

    // ================= TRANSAKSI PEMINJAMAN =================
    public boolean pinjamBuku(String kodeBuku, String idAnggota) {
        Buku buku = cariBukuByKode(kodeBuku);
        Anggota anggota = cariAnggotaById(idAnggota);

        if (buku == null) {
            System.out.println("Buku dengan kode " + kodeBuku + " tidak ditemukan.");
            return false;
        }
        if (anggota == null) {
            System.out.println("Anggota dengan id " + idAnggota + " tidak ditemukan.");
            return false;
        }
        if (!buku.kurangiStok()) {
            System.out.println("Stok buku \"" + buku.getJudul() + "\" habis, tidak bisa dipinjam.");
            return false;
        }

        anggota.pinjamBuku(buku);
        Transaksi transaksi = new Transaksi(buku, anggota);
        daftarTransaksi.add(transaksi);
        System.out.println("Peminjaman berhasil dicatat: " + transaksi.getIdTransaksi());
        return true;
    }

    public void kembalikanBuku(String idTransaksi) {
        for (Transaksi t : daftarTransaksi) {
            if (t.getIdTransaksi().equalsIgnoreCase(idTransaksi) && !t.isSudahKembali()) {
                double denda = t.kembalikanBuku();
                System.out.println("Buku \"" + t.getBuku().getJudul() + "\" berhasil dikembalikan.");
                if (denda > 0) {
                    System.out.println("Terlambat! Denda yang harus dibayar: Rp" + (int) denda);
                } else {
                    System.out.println("Tidak telat, denda: Rp0");
                }
                return;
            }
        }
        System.out.println("Transaksi dengan id " + idTransaksi + " tidak ditemukan / sudah dikembalikan.");
    }

    public void tampilkanSemuaTransaksi() {
        if (daftarTransaksi.isEmpty()) {
            System.out.println("Belum ada transaksi peminjaman.");
            return;
        }
        System.out.println("=== DAFTAR TRANSAKSI ===");
        for (Transaksi t : daftarTransaksi) {
            System.out.println(t);
        }
    }

    // ================= FILE IO =================
    // Sekarang delegasi penuh ke BukuFileIO & AnggotaFileIO,
    // Perpustakaan tidak lagi menulis/membaca file secara manual.
    public void simpanDataKeFile() {
        BukuFileIO.simpanKeFile(koleksiBuku, FILE_BUKU);
        AnggotaFileIO.simpanKeFile(daftarAnggota, FILE_ANGGOTA);
        System.out.println("Semua data berhasil disimpan ke " + FILE_BUKU + " dan " + FILE_ANGGOTA);
    }

    public void muatDataDariFile() {
        koleksiBuku.clear();
        koleksiBuku.addAll(BukuFileIO.bacaDariFile(FILE_BUKU));

        daftarAnggota.clear();
        daftarAnggota.addAll(AnggotaFileIO.bacaDariFile(FILE_ANGGOTA));

        System.out.println("Proses memuat data selesai.");
    }
}