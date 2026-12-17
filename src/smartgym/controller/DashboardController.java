package smartgym.controller;

import java.io.IOException;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import smartgym.model.AnggotaTidakDitemukanException;
import smartgym.model.MemberGym;
import smartgym.model.PusatSmartGym;
import smartgym.model.StaffGym;
import smartgym.model.TransaksiLayanan;
import smartgym.view.DialogHelper;
import smartgym.view.TampilanTeks;

/** Mengendalikan halaman utama: daftar, pencarian, transaksi, simpan, dan log. */
public class DashboardController {

    private static final String PEMISAH_PILIHAN = " - ";
    private static final String PESAN_DATA_AWAL = "Data awal berhasil dimuat.";
    private static final String PESAN_MASUK = "Masuk ke halaman manajemen member.";
    private static final String PESAN_DAFTAR = "Daftar member saat ini:";
    private static final String PESAN_NAMA_KOSONG =
            "Ketik Nama Member di kolom Nama terlebih dahulu untuk mencari.";
    private static final String PESAN_BIAYA_KOSONG =
            "Ketik batas biaya di kolom Cari Biaya terlebih dahulu (cth: 200000).";
    private static final String PESAN_BIAYA_BUKAN_ANGKA = "Batas biaya harus berupa angka (cth: 200000).";
    private static final String PESAN_BIAYA_NOL = "Batas biaya harus lebih dari 0.";
    private static final String PESAN_TRANSAKSI_BELUM_LENGKAP =
            "Pilih Staff, pilih Member, dan isi Jenis Layanan terlebih dahulu.";
    private static final String PESAN_STAFF_TIDAK_ADA = "Data staff tidak ditemukan.";
    private static final String PESAN_LOG_BELUM_ADA =
            "Belum ada log transaksi tersimpan (" + TransaksiLayanan.FILE_LOG + " belum ditemukan).";
    private static final String PESAN_SIMPAN_BERHASIL =
            "Data member & staff berhasil disimpan ke " + PusatSmartGym.FILE_DATA + ".";
    private static final String JUDUL_GAGAL_SIMPAN = "Gagal Menyimpan Data";
    private static final String JUDUL_GAGAL_LOG = "Gagal Menulis/Membaca Log";

    @FXML private ComboBox<String> pilihStaff;
    @FXML private ComboBox<String> pilihMember;
    @FXML private TextField inputLayanan;
    @FXML private TextField inputBatasBiaya;
    @FXML private TextArea areaOutput;
    /** Controller form tambah member, disuntikkan otomatis dari fx:include id="formTambah". */
    @FXML private TambahMemberController formTambahController;

    private PusatSmartGym pusatGym;
    private Runnable kembaliKeLogin;

    /**
     * Dependency Injection dari kelas utama.
     *
     * @param pusatGym       Model yang dipakai bersama seluruh Controller
     * @param kembaliKeLogin aksi untuk kembali ke halaman login
     */
    public void initData(PusatSmartGym pusatGym, Runnable kembaliKeLogin) {
        this.pusatGym = pusatGym;
        this.kembaliKeLogin = kembaliKeLogin;
        formTambahController.initData(pusatGym, this::setelahMemberDitambah, this::prosesCariNama);
        tampilkanDaftarMember(PESAN_DATA_AWAL);
    }

    /** Dipanggil kelas utama tepat setelah login berhasil. */
    public void saatMasuk() {
        segarkanPilihan();
        tampilkanDaftarMember(PESAN_MASUK);
    }

    /** Menyimpan data ke berkas .dat; dipakai tombol Simpan dan shortcut Ctrl+S. */
    public void simpanData() {
        try {
            pusatGym.simpanDataKeFile();
            areaOutput.setText(PESAN_SIMPAN_BERHASIL);
        } catch (IOException ex) {
            DialogHelper.tampilkanAlert(Alert.AlertType.ERROR, JUDUL_GAGAL_SIMPAN,
                    "Data tidak dapat disimpan: " + ex.getMessage());
        }
    }

    @FXML
    private void handleKembali() {
        kembaliKeLogin.run();
    }

    @FXML
    private void handleLihat() {
        tampilkanDaftarMember(PESAN_DAFTAR);
    }

    @FXML
    private void handleCari() {
        prosesCariNama(formTambahController.getNamaDiketik());
    }

    @FXML
    private void handleSimpan() {
        simpanData();
    }

    @FXML
    private void handleLog() {
        if (!TransaksiLayanan.adaLog(TransaksiLayanan.FILE_LOG)) {
            areaOutput.setText(PESAN_LOG_BELUM_ADA);
            return;
        }
        try {
            List<String> baris = TransaksiLayanan.bacaLog();
            areaOutput.setText(TampilanTeks.riwayatLog(baris));
        } catch (IOException ex) {
            DialogHelper.tampilkanAlert(Alert.AlertType.ERROR, JUDUL_GAGAL_LOG,
                    "Gagal membaca file log: " + ex.getMessage());
        }
    }

    @FXML
    private void handleCariBiaya() {
        prosesCariBiaya(inputBatasBiaya.getText().trim());
    }

    @FXML
    private void handleEnterBiaya(KeyEvent e) {
        if (e.getCode() == KeyCode.ENTER) {
            handleCariBiaya();
        }
    }

    @FXML
    private void handleTransaksi() {
        int idxStaff = pilihStaff.getSelectionModel().getSelectedIndex();
        int idxMember = pilihMember.getSelectionModel().getSelectedIndex();
        String layanan = inputLayanan.getText().trim();

        if (idxStaff < 0 || idxMember < 0 || layanan.isEmpty()) {
            areaOutput.setText(PESAN_TRANSAKSI_BELUM_LENGKAP);
            return;
        }
        String idStaff = pilihStaff.getValue().split(PEMISAH_PILIHAN)[0];
        StaffGym staff = pusatGym.getStaff(idStaff);
        if (staff == null) {
            areaOutput.setText(PESAN_STAFF_TIDAK_ADA);
            return;
        }
        MemberGym member = pusatGym.getDaftarMember().get(idxMember);

        try {
            TransaksiLayanan.catat(staff, member, layanan);
        } catch (IOException ex) {
            DialogHelper.tampilkanAlert(Alert.AlertType.ERROR, JUDUL_GAGAL_LOG,
                    "Transaksi gagal dicatat ke " + TransaksiLayanan.FILE_LOG + ": " + ex.getMessage());
            return;
        }
        inputLayanan.clear();
        areaOutput.setText("Transaksi berhasil dicatat ke " + TransaksiLayanan.FILE_LOG + "\n\n"
                + "Staff   : " + staff.getNama() + " (" + staff.getIdStaff() + ")\n"
                + "Member  : " + member.getNama() + " (" + member.getIdMember() + ")\n"
                + "Layanan : " + layanan);
    }

    private void setelahMemberDitambah(String info) {
        segarkanPilihan();
        tampilkanDaftarMember(info);
    }

    private void prosesCariNama(String namaCari) {
        if (namaCari.isEmpty()) {
            areaOutput.setText(PESAN_NAMA_KOSONG);
            return;
        }
        try {
            List<MemberGym> hasil = pusatGym.cariBerdasarkanNama(namaCari);
            areaOutput.setText(TampilanTeks.hasilCariNama(namaCari, hasil));
        } catch (AnggotaTidakDitemukanException ex) {
            areaOutput.setText(ex.getMessage());
        }
    }

    private void prosesCariBiaya(String teksBatas) {
        if (teksBatas.isEmpty()) {
            areaOutput.setText(PESAN_BIAYA_KOSONG);
            return;
        }
        double batas;
        try {
            batas = Double.parseDouble(bersihkanAngka(teksBatas));
        } catch (NumberFormatException ex) {
            areaOutput.setText(PESAN_BIAYA_BUKAN_ANGKA);
            return;
        }
        if (batas <= 0) {
            areaOutput.setText(PESAN_BIAYA_NOL);
            return;
        }
        areaOutput.setText(TampilanTeks.hasilCariBiaya(batas, pusatGym.cariBerdasarkanBiaya(batas)));
    }

    /** Membuang awalan "Rp" dan pemisah ribuan agar teks bisa dibaca sebagai angka. */
    private static String bersihkanAngka(String teks) {
        return teks.replace("Rp", "").replace("rp", "").replace(".", "").trim();
    }

    private void tampilkanDaftarMember(String pesanStatus) {
        areaOutput.setText(TampilanTeks.daftarMember(pesanStatus, pusatGym.getDaftarMember()));
    }

    private void segarkanPilihan() {
        pilihStaff.getItems().clear();
        for (StaffGym s : pusatGym.getDaftarStaff()) {
            pilihStaff.getItems().add(s.getIdStaff() + PEMISAH_PILIHAN + s.getNama()
                    + " (" + s.getJabatan() + ")");
        }
        pilihMember.getItems().clear();
        List<MemberGym> daftar = pusatGym.getDaftarMember();
        for (int i = 0; i < daftar.size(); i++) {
            MemberGym m = daftar.get(i);
            pilihMember.getItems().add((i + 1) + ". " + m.getNama() + " (" + m.getIdMember() + ")");
        }
    }
}