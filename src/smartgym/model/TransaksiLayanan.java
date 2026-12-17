package smartgym.model;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** Mencatat dan membaca riwayat transaksi layanan ke berkas teks (.txt). */
public final class TransaksiLayanan {

    /** Nama berkas log bawaan. */
    public static final String FILE_LOG = "log_transaksi_gym.txt";

    private TransaksiLayanan() {
    }

    /**
     * Mencatat transaksi ke {@link #FILE_LOG}.
     *
     * @param staff   staff yang melayani
     * @param member  member yang dilayani
     * @param layanan jenis layanan
     * @return baris log yang ditulis
     * @throws IOException jika berkas log gagal ditulis
     */
    public static String catat(StaffGym staff, MemberGym member, String layanan) throws IOException {
        return catat(staff, member, layanan, FILE_LOG);
    }

    /**
     * @param staff   staff yang melayani
     * @param member  member yang dilayani
     * @param layanan jenis layanan, tidak boleh kosong
     * @param pathLog lokasi berkas log
     * @return baris log yang ditulis
     * @throws IOException              jika berkas log gagal ditulis
     * @throws IllegalArgumentException jika layanan kosong
     */
    public static String catat(StaffGym staff, MemberGym member, String layanan, String pathLog)
            throws IOException {
        if (layanan == null || layanan.trim().isEmpty()) {
            throw new IllegalArgumentException("Jenis layanan tidak boleh kosong.");
        }
        String baris = EntriLog.susunBaris(
                staff.getNama() + " (" + staff.getIdStaff() + ")",
                member.getNama() + " (" + member.getIdMember() + ")",
                layanan.trim());
        try (BufferedWriter penulis = new BufferedWriter(new FileWriter(pathLog, true))) {
            penulis.write(baris);
            penulis.newLine();
        }
        return baris;
    }

    /**
     * @return daftar baris; kosong jika berkas belum ada
     * @throws IOException jika berkas ada tetapi gagal dibaca
     */
    public static List<String> bacaLog() throws IOException {
        return bacaLog(FILE_LOG);
    }

    /**
     * Membaca seluruh baris log tidak kosong dari berkas tertentu.
     *
     * @param pathLog lokasi berkas log
     * @return daftar baris; kosong jika berkas belum ada
     * @throws IOException jika berkas ada tetapi gagal dibaca
     */
    public static List<String> bacaLog(String pathLog) throws IOException {
        List<String> hasil = new ArrayList<>();
        File berkas = new File(pathLog);
        if (!berkas.exists()) {
            return hasil;
        }
        try (BufferedReader pembaca = new BufferedReader(new FileReader(berkas))) {
            String baris;
            while ((baris = pembaca.readLine()) != null) {
                if (!baris.trim().isEmpty()) {
                    hasil.add(baris.trim());
                }
            }
        }
        return hasil;
    }

    /**
     * @param pathLog lokasi berkas log
     * @return {@code true} jika berkas log sudah ada
     */
    public static boolean adaLog(String pathLog) {
        return new File(pathLog).exists();
    }
}
