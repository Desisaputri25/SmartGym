package smartgym.view;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import smartgym.model.EntriLog;
import smartgym.model.MemberGym;

/**
 * Menyusun teks tampilan (tabel daftar member, hasil pencarian, riwayat log) dari data Model.
 * Kelas ini hanya memformat; tidak menyimpan data dan tidak mengubah Model.
 */
public final class TampilanTeks {

    private static final Locale LOKAL_INDONESIA = Locale.forLanguageTag("id-ID");
    private static final int LEBAR_MIN_ID = 2;
    private static final int LEBAR_MIN_NAMA = 4;
    private static final int LEBAR_MIN_BIAYA = 11;
    private static final int TAMBAHAN_GARIS = 14;
    private static final int LEBAR_MIN_STAFF = 5;
    private static final int LEBAR_MIN_MEMBER = 6;
    private static final int LEBAR_MIN_LAYANAN = 7;
    private static final int LEBAR_KOLOM_NO = 4;
    private static final int JEDA_KOLOM = 2;

    private TampilanTeks() {
    }

    /**
     * @param nominal jumlah uang
     * @return nominal berformat rupiah, misalnya "Rp200.000,00"
     */
    public static String formatRupiah(double nominal) {
        return NumberFormat.getCurrencyInstance(LOKAL_INDONESIA).format(nominal);
    }

    /**
     * @param pesanStatus kalimat pembuka di atas tabel
     * @param daftar      member yang ditampilkan
     * @return tabel daftar member berbentuk teks
     */
    public static String daftarMember(String pesanStatus, List<MemberGym> daftar) {
        StringBuilder teks = new StringBuilder(pesanStatus + "\n\n");
        if (daftar.isEmpty()) {
            return teks.append("Belum ada data member.").toString();
        }
        int wId = LEBAR_MIN_ID;
        int wNama = LEBAR_MIN_NAMA;
        int wBiaya = LEBAR_MIN_BIAYA;
        for (MemberGym m : daftar) {
            wId = Math.max(wId, m.getIdMember().length());
            wNama = Math.max(wNama, m.getNama().length());
            wBiaya = Math.max(wBiaya, formatRupiah(m.getBiayaBulanan()).length());
        }
        String format = "%-4s%-9s%-" + wId + "s  %-" + wNama + "s  %" + wBiaya + "s  %s\n";

        String header = String.format(format, "No", "Tipe", "ID", "Nama", "Biaya/Bulan", "Keterangan");
        teks.append(header);
        teks.append("-".repeat(header.length() + TAMBAHAN_GARIS)).append("\n");

        for (int i = 0; i < daftar.size(); i++) {
            MemberGym m = daftar.get(i);
            teks.append(String.format(format, (i + 1) + ".", m.getJenis(), m.getIdMember(),
                    m.getNama(), formatRupiah(m.getBiayaBulanan()), m.getKeterangan()));
        }
        teks.append("\nTotal: ").append(daftar.size()).append(" member");
        return teks.toString();
    }

    /**
     * @param namaCari nama yang dicari
     * @param hasil    member yang cocok
     * @return teks hasil pencarian nama
     */
    public static String hasilCariNama(String namaCari, List<MemberGym> hasil) {
        StringBuilder teks = new StringBuilder("Hasil pencarian \"" + namaCari + "\":\n\n");
        for (MemberGym m : hasil) {
            teks.append("ID: ").append(m.getIdMember())
                .append(" | Nama: ").append(m.getNama())
                .append(" | Biaya/Bulan: ").append(formatRupiah(m.getBiayaBulanan()))
                .append("\n");
        }
        return teks.toString();
    }

    /**
     * @param batas batas biaya yang dicari
     * @param hasil member yang memenuhi
     * @return teks hasil pencarian biaya, atau pesan "tidak ada" jika kosong
     */
    public static String hasilCariBiaya(double batas, List<MemberGym> hasil) {
        if (hasil.isEmpty()) {
            return "Tidak ada member dengan biaya/bulan sampai " + formatRupiah(batas) + ".";
        }
        StringBuilder teks = new StringBuilder("Member dengan biaya/bulan sampai "
                + formatRupiah(batas) + ":\n\n");
        int nomor = 0;
        for (MemberGym m : hasil) {
            nomor++;
            teks.append(nomor).append(". ID: ").append(m.getIdMember())
                .append(" | Nama: ").append(m.getNama())
                .append(" | Biaya/Bulan: ").append(formatRupiah(m.getBiayaBulanan()))
                .append("\n");
        }
        teks.append("\nDitemukan ").append(nomor).append(" member.");
        return teks.toString();
    }

    /**
     * @param barisLog baris mentah dari berkas log
     * @return riwayat transaksi dalam bentuk tabel; baris berformat lain ditampilkan apa adanya
     */
    public static String riwayatLog(List<String> barisLog) {
        StringBuilder teks = new StringBuilder("--- Riwayat Log Transaksi SmartGym ---\n\n");
        List<EntriLog> entri = new ArrayList<>();
        List<String> lainnya = new ArrayList<>();
        for (String baris : barisLog) {
            Optional<EntriLog> hasil = EntriLog.dariBaris(baris);
            if (hasil.isPresent()) {
                entri.add(hasil.get());
            } else {
                lainnya.add(baris);
            }
        }
        if (entri.isEmpty() && lainnya.isEmpty()) {
            return teks.append("Log masih kosong.").toString();
        }

        int wStaff = LEBAR_MIN_STAFF;
        int wMember = LEBAR_MIN_MEMBER;
        int wLayanan = LEBAR_MIN_LAYANAN;
        for (EntriLog e : entri) {
            wStaff = Math.max(wStaff, e.getStaff().length());
            wMember = Math.max(wMember, e.getMember().length());
            wLayanan = Math.max(wLayanan, e.getLayanan().length());
        }
        String format = "%-4s%-" + wStaff + "s  %-" + wMember + "s  %s\n";

        if (!entri.isEmpty()) {
            teks.append(String.format(format, "No", "Staff", "Member", "Layanan"));
            teks.append("-".repeat(LEBAR_KOLOM_NO + wStaff + JEDA_KOLOM + wMember + JEDA_KOLOM + wLayanan))
                .append("\n");
            for (int i = 0; i < entri.size(); i++) {
                EntriLog e = entri.get(i);
                teks.append(String.format(format, (i + 1) + ".", e.getStaff(), e.getMember(), e.getLayanan()));
            }
            teks.append("\nTotal: ").append(entri.size()).append(" transaksi\n");
        }
        for (String sisa : lainnya) {
            teks.append("\n").append(sisa);
        }
        return teks.toString();
    }
}