import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class BukuFileIO {

    // Menulis daftar buku ke file, format tiap baris: kodeBuku;judul;penulis;stok
    // (memakai Buku.toFileString() supaya format selalu konsisten dengan class Buku)
    public static void simpanKeFile(List<Buku> daftarBuku, String namaFile) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(namaFile))) {
            for (Buku b : daftarBuku) {
                writer.write(b.toFileString());
                writer.newLine();
            }
            System.out.println("Data buku berhasil disimpan ke " + namaFile);
        } catch (IOException e) {
            System.out.println("Gagal menyimpan data buku: " + e.getMessage());
        }
    }

    // Membaca file dan mengembalikan List<Buku>
    // (memakai Buku.fromFileString() supaya parsing selalu konsisten dengan class Buku)
    public static List<Buku> bacaDariFile(String namaFile) {
        List<Buku> daftarBuku = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(namaFile))) {
            String baris;
            while ((baris = reader.readLine()) != null) {
                if (baris.isBlank()) continue; // lewati baris kosong

                try {
                    daftarBuku.add(Buku.fromFileString(baris));
                } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
                    System.out.println("Baris buku rusak/dilewati: " + baris);
                }
            }
        } catch (IOException e) {
            System.out.println("Belum ada file data buku tersimpan (" + namaFile + ").");
        }

        return daftarBuku;
    }
}