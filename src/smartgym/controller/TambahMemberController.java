package smartgym.controller;

import java.time.LocalDate;
import java.util.Optional;
import java.util.function.Consumer;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import smartgym.model.MemberGym;
import smartgym.model.MemberPelajar;
import smartgym.model.MemberReguler;
import smartgym.model.MemberVIP;
import smartgym.model.PusatSmartGym;
import smartgym.model.TipeMember;
import smartgym.view.DialogHelper;

/**
 * Mengendalikan form tambah member (TambahMember.fxml)
 * Controller memeriksa masukan mentah dari form, sedangkan aturan domain
 * (format ID, biaya, ID kembar) ditegakkan oleh Model
 */
public class TambahMemberController {

    private static final String PROMPT_LOKER = "No Loker (angka, cth: 12)";
    private static final String PROMPT_TRAINER = "Nama Trainer (opsional)";
    private static final String PROMPT_KARTU = "No Kartu Pelajar (opsional)";

    private static final String JUDUL_BELUM_LENGKAP = "Data Belum Lengkap";
    private static final String JUDUL_FORMAT_ID = "Format ID Salah";
    private static final String JUDUL_ID_DIPAKAI = "ID Sudah Dipakai";
    private static final String JUDUL_BIAYA = "Biaya Tidak Valid";
    private static final String JUDUL_LOKER = "No Loker Tidak Valid";
    private static final String JUDUL_TANGGAL = "Tanggal Tidak Valid";
    private static final String JUDUL_BELUM_CENTANG = "Belum Dicentang";
    private static final String JUDUL_DATA_DITOLAK = "Data Tidak Valid";
    private static final String JUDUL_BERHASIL = "Berhasil";
    private static final String JUDUL_TRAINER = "Trainer VIP";

    private static final String PESAN_BELUM_LENGKAP = "ID Member, Nama Member, dan Biaya/Bulan wajib diisi.";
    private static final String PESAN_BIAYA_BUKAN_ANGKA = "Biaya/Bulan harus berupa angka (cth: 250000).";
    private static final String PESAN_LOKER_WAJIB_ANGKA = "No Loker untuk Member Reguler wajib diisi angka.";
    private static final String PESAN_PILIH_TANGGAL = "Pilih tanggal dari kalender.";
    private static final String PESAN_TANGGAL_LAMPAU =
            "Tanggal Daftar wajib diisi dan tidak boleh melewati hari ini.";
    private static final String PESAN_CENTANG =
            "Centang \"Data member sudah benar\" terlebih dahulu.";
    private static final String CATATAN_KOSONG = "-";

    @FXML private TextField inputId;
    @FXML private TextField inputNama;
    @FXML private ComboBox<String> pilihTipe;
    @FXML private TextField inputKeterangan;
    @FXML private TextField inputBiaya;
    @FXML private DatePicker inputTanggal;
    @FXML private TextArea inputCatatan;
    @FXML private CheckBox cekSetuju;

    private PusatSmartGym pusatGym;
    private Consumer<String> setelahTambah;
    private Consumer<String> cariNama;

    @FXML
    private void initialize() {
        pilihTipe.getItems().addAll(TipeMember.DAFTAR);
        bersihkanForm();
    }

    /**
     * Dependency Injection: menghubungkan form dengan Model dan tampilan induknya.
     *
     * @param pusatGym      Model yang menyimpan data member
     * @param setelahTambah dipanggil dengan pesan sukses setelah member berhasil ditambahkan
     * @param cariNama      dipanggil dengan nama yang diketik ketika pengguna menekan Enter di kolom nama
     */
    public void initData(PusatSmartGym pusatGym, Consumer<String> setelahTambah, Consumer<String> cariNama) {
        this.pusatGym = pusatGym;
        this.setelahTambah = setelahTambah;
        this.cariNama = cariNama;
    }

    /**
     * @return teks pada kolom Nama Member tanpa spasi di tepi
     */
    public String getNamaDiketik() {
        return inputNama.getText().trim();
    }

    // event

    @FXML
    private void handleEnterNama(KeyEvent e) {
        if (e.getCode() == KeyCode.ENTER) {
            cariNama.accept(getNamaDiketik());
        }
    }

    @FXML
    private void handleTipe(ActionEvent e) {
        ComboBox<?> sumber = (ComboBox<?>) e.getSource();
        Object tipe = sumber.getValue();
        if (TipeMember.VIP.equals(tipe)) {
            inputKeterangan.setPromptText(PROMPT_TRAINER);
        } else if (TipeMember.PELAJAR.equals(tipe)) {
            inputKeterangan.setPromptText(PROMPT_KARTU);
        } else {
            inputKeterangan.setPromptText(PROMPT_LOKER);
        }
    }

    @FXML
    private void handleTambah(ActionEvent e) {
        String id = inputId.getText().trim();
        String nama = inputNama.getText().trim();
        String tipe = pilihTipe.getValue();
        String ket = inputKeterangan.getText().trim();
        String teksBiaya = inputBiaya.getText().trim();

        if (!dataWajibLengkap(id, nama, teksBiaya) || !idSah(id)) {
            return;
        }
        Double biaya = bacaBiaya(teksBiaya);
        if (biaya == null) {
            return;
        }
        Integer noLoker = bacaNoLoker(tipe, ket);
        if (noLoker == null) {
            return;
        }
        LocalDate tanggal = bacaTanggal();
        if (tanggal == null || !sudahDicentang()) {
            return;
        }
        ket = lengkapiTrainerVip(tipe, ket);
        if (ket == null || !DialogHelper.konfirmasi(
                "Tambahkan " + nama + " (" + id + ") sebagai member " + tipe + "?")) {
            return;
        }
        tambahKeModel(buatMember(tipe, id, nama, biaya, ket, noLoker), nama, tipe, tanggal);
    }

    @FXML
    private void handleBersihkan(ActionEvent e) {
        bersihkanForm();
    }

    // validasi

    private boolean dataWajibLengkap(String id, String nama, String teksBiaya) {
        if (id.isEmpty() || nama.isEmpty() || teksBiaya.isEmpty()) {
            DialogHelper.tampilkanAlert(Alert.AlertType.WARNING, JUDUL_BELUM_LENGKAP, PESAN_BELUM_LENGKAP);
            return false;
        }
        return true;
    }

    /** Memeriksa format ID (aturan di Model) lalu keunikannya (data di Model). */
    private boolean idSah(String id) {
        try {
            MemberGym.validasiId(id);
        } catch (IllegalArgumentException ex) {
            DialogHelper.tampilkanAlert(Alert.AlertType.ERROR, JUDUL_FORMAT_ID, ex.getMessage());
            return false;
        }
        if (pusatGym.isIdTerpakai(id)) {
            DialogHelper.tampilkanAlert(Alert.AlertType.ERROR, JUDUL_ID_DIPAKAI,
                    "ID Member \"" + id + "\" sudah dipakai. Gunakan ID lain.");
            return false;
        }
        return true;
    }

    /** @return biaya yang sah, atau {@code null} setelah menampilkan Alert */
    private Double bacaBiaya(String teksBiaya) {
        double biaya;
        try {
            biaya = Double.parseDouble(teksBiaya);
        } catch (NumberFormatException ex) {
            DialogHelper.tampilkanAlert(Alert.AlertType.ERROR, JUDUL_BIAYA, PESAN_BIAYA_BUKAN_ANGKA);
            return null;
        }
        try {
            MemberGym.validasiBiaya(biaya);
        } catch (IllegalArgumentException ex) {
            DialogHelper.tampilkanAlert(Alert.AlertType.ERROR, JUDUL_BIAYA, ex.getMessage());
            return null;
        }
        return biaya;
    }

    /** @return nomor loker (0 untuk tipe selain Reguler), atau {@code null} setelah menampilkan Alert */
    private Integer bacaNoLoker(String tipe, String ket) {
        if (!TipeMember.REGULER.equals(tipe)) {
            return 0;
        }
        int noLoker;
        try {
            noLoker = Integer.parseInt(ket);
        } catch (NumberFormatException ex) {
            DialogHelper.tampilkanAlert(Alert.AlertType.ERROR, JUDUL_LOKER, PESAN_LOKER_WAJIB_ANGKA);
            return null;
        }
        try {
            MemberReguler.validasiNoLoker(noLoker);
        } catch (IllegalArgumentException ex) {
            DialogHelper.tampilkanAlert(Alert.AlertType.ERROR, JUDUL_LOKER, ex.getMessage());
            return null;
        }
        return noLoker;
    }

    /** @return tanggal yang sah, atau {@code null} setelah menampilkan Alert */
    private LocalDate bacaTanggal() {
        LocalDate tanggal;
        try {
            tanggal = inputTanggal.getConverter().fromString(inputTanggal.getEditor().getText());
        } catch (RuntimeException ex) {
            DialogHelper.tampilkanAlert(Alert.AlertType.ERROR, JUDUL_TANGGAL, PESAN_PILIH_TANGGAL);
            return null;
        }
        if (tanggal == null || tanggal.isAfter(LocalDate.now())) {
            DialogHelper.tampilkanAlert(Alert.AlertType.WARNING, JUDUL_TANGGAL, PESAN_TANGGAL_LAMPAU);
            return null;
        }
        return tanggal;
    }

    private boolean sudahDicentang() {
        if (!cekSetuju.isSelected()) {
            DialogHelper.tampilkanAlert(Alert.AlertType.WARNING, JUDUL_BELUM_CENTANG, PESAN_CENTANG);
            return false;
        }
        return true;
    }

    /** @return keterangan akhir, atau {@code null} jika pengguna menekan Cancel pada dialog trainer */
    private String lengkapiTrainerVip(String tipe, String ket) {
        if (!TipeMember.VIP.equals(tipe) || !ket.isEmpty()) {
            return ket;
        }
        Optional<String> jawaban = DialogHelper.inputTeks(JUDUL_TRAINER,
                "Nama trainer belum diisi", "Nama Trainer (boleh kosong):");
        return jawaban.isPresent() ? jawaban.get().trim() : null;
    }

    // aksi akhir

    private MemberGym buatMember(String tipe, String id, String nama, double biaya, String ket, int noLoker) {
        if (TipeMember.VIP.equals(tipe)) {
            return new MemberVIP(id, nama, biaya, ket);
        }
        if (TipeMember.PELAJAR.equals(tipe)) {
            return new MemberPelajar(id, nama, biaya, ket);
        }
        return new MemberReguler(id, nama, biaya, noLoker);
    }

    private void tambahKeModel(MemberGym anggotaBaru, String nama, String tipe, LocalDate tanggal) {
        try {
            pusatGym.tambahMember(anggotaBaru);
        } catch (IllegalArgumentException ex) {
            DialogHelper.tampilkanAlert(Alert.AlertType.ERROR, JUDUL_DATA_DITOLAK, ex.getMessage());
            return;
        }
        String catatan = inputCatatan.getText().trim();
        String info = "Member \"" + nama + "\" (" + tipe + ") berhasil ditambahkan."
                + "\nTanggal daftar: " + tanggal
                + "\nCatatan: " + (catatan.isEmpty() ? CATATAN_KOSONG : catatan);
        bersihkanForm();
        setelahTambah.accept(info);
        DialogHelper.tampilkanAlert(Alert.AlertType.INFORMATION, JUDUL_BERHASIL, info);
    }

    private void bersihkanForm() {
        inputId.clear();
        inputNama.clear();
        inputKeterangan.clear();
        inputBiaya.clear();
        inputCatatan.clear();
        cekSetuju.setSelected(false);
        pilihTipe.setValue(TipeMember.REGULER);
        inputKeterangan.setPromptText(PROMPT_LOKER);
        inputTanggal.setValue(LocalDate.now());
    }
}
