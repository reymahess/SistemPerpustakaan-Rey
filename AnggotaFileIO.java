import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class AnggotaFileIO {

    // Menulis daftar anggota ke file, format tiap baris: TIPE;id;nama;infoTambahan
    // (memakai Anggota.toFileString() yang di-override di Mahasiswa/Dosen)
    public static void simpanKeFile(List<Anggota> daftarAnggota, String namaFile) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(namaFile))) {
            for (Anggota a : daftarAnggota) {
                writer.write(a.toFileString());
                writer.newLine();
            }
            System.out.println("Data anggota berhasil disimpan ke " + namaFile);
        } catch (IOException e) {
            System.out.println("Gagal menyimpan data anggota: " + e.getMessage());
        }
    }

    // Membaca file dan mengembalikan List<Anggota>
    // Anggota itu abstract, jadi parsing di sini yang menentukan
    // apakah baris dibuat jadi Mahasiswa atau Dosen berdasarkan tipe di kolom pertama.
    public static List<Anggota> bacaDariFile(String namaFile) {
        List<Anggota> daftarAnggota = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(namaFile))) {
            String baris;
            while ((baris = reader.readLine()) != null) {
                if (baris.isBlank()) continue; // lewati baris kosong

                try {
                    String[] bagian = baris.split(";");
                    String tipe = bagian[0];
                    String id = bagian[1];
                    String nama = bagian[2];
                    String infoTambahan = bagian[3];

                    if (tipe.equalsIgnoreCase("MAHASISWA")) {
                        daftarAnggota.add(new Mahasiswa(id, nama, infoTambahan));
                    } else if (tipe.equalsIgnoreCase("DOSEN")) {
                        daftarAnggota.add(new Dosen(id, nama, infoTambahan));
                    } else {
                        System.out.println("Tipe anggota tidak dikenali, baris dilewati: " + baris);
                    }
                } catch (ArrayIndexOutOfBoundsException e) {
                    System.out.println("Baris anggota rusak/dilewati: " + baris);
                }
            }
        } catch (IOException e) {
            System.out.println("Belum ada file data anggota tersimpan (" + namaFile + ").");
        }

        return daftarAnggota;
    }
}