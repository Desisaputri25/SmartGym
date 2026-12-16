package smartgym;

import java.time.LocalDate;
import java.util.Optional;
import java.util.function.Consumer;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

public class TambahMemberController {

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
        pilihTipe.getItems().addAll("Reguler", "VIP", "Pelajar");
        bersihkanForm();
    }

    // Menghubungkan form dengan data dan tampilan di ClassGUI
    public void hubungkan(PusatSmartGym pusatGym, Consumer<String> setelahTambah, Consumer<String> cariNama) {
        this.pusatGym = pusatGym;
        this.setelahTambah = setelahTambah;
        this.cariNama = cariNama;
    }

    public String getNamaDiketik() {
        return inputNama.getText().trim();
    }

    // Event dengan parameter KeyEvent
    @FXML
    private void handleEnterNama(KeyEvent e) {
        if (e.getCode() == KeyCode.ENTER) {
            cariNama.accept(getNamaDiketik());
        }
    }

    // Event dengan parameter ActionEvent
    @FXML
    private void handleTipe(ActionEvent e) {
        ComboBox<?> sumber = (ComboBox<?>) e.getSource();
        Object tipe = sumber.getValue();
        if ("VIP".equals(tipe)) {
            inputKeterangan.setPromptText("Nama Trainer (opsional)");
        } else if ("Pelajar".equals(tipe)) {
            inputKeterangan.setPromptText("No Kartu Pelajar (opsional)");
        } else {
            inputKeterangan.setPromptText("No Loker (angka, cth: 12)");
        }
    }

    @FXML
    private void handleTambah(ActionEvent e) {
        String id = inputId.getText().trim();
        String nama = inputNama.getText().trim();
        String tipe = pilihTipe.getValue();
        String ket = inputKeterangan.getText().trim();
        String teksBiaya = inputBiaya.getText().trim();

        // Validasi 1: data wajib tidak boleh kosong
        if (id.isEmpty() || nama.isEmpty() || teksBiaya.isEmpty()) {
            tampilkanAlert(Alert.AlertType.WARNING, "Data Belum Lengkap",
                    "ID Member, Nama Member, dan Biaya/Bulan wajib diisi.");
            return;
        }

        // format ID
        if (!id.matches("MG-\\d{2,3}")) {
            tampilkanAlert(Alert.AlertType.ERROR, "Format ID Salah",
                    "ID harus berbentuk MG- diikuti 2 atau 3 angka (cth: MG-09).");
            return;
        }

        // ID tidak boleh kembar
        for (MemberGym m : pusatGym.daftarMember) {
            if (m.getIdMember().equalsIgnoreCase(id)) {
                tampilkanAlert(Alert.AlertType.ERROR, "ID Sudah Dipakai",
                        "ID Member \"" + id + "\" sudah dipakai. Gunakan ID lain.");
                return;
            }
        }

        // biaya harus angka lebih dari 0
        double biaya;
        try {
            biaya = Double.parseDouble(teksBiaya);
        } catch (NumberFormatException ex) {
            tampilkanAlert(Alert.AlertType.ERROR, "Biaya Tidak Valid",
                    "Biaya/Bulan harus berupa angka (cth: 250000).");
            return;
        }
        if (!(biaya > 0) || Double.isInfinite(biaya)) {
            tampilkanAlert(Alert.AlertType.ERROR, "Biaya Tidak Valid", "Biaya/Bulan harus lebih dari 0.");
            return;
        }

        // Member Reguler wajib punya No Loker
        int noLoker = 0;
        if ("Reguler".equals(tipe)) {
            try {
                noLoker = Integer.parseInt(ket);
            } catch (NumberFormatException ex) {
                tampilkanAlert(Alert.AlertType.ERROR, "No Loker Tidak Valid",
                        "No Loker untuk Member Reguler wajib diisi angka.");
                return;
            }
        }

        // tanggal wajib benar 
        LocalDate tanggal;
        try {
            tanggal = inputTanggal.getConverter().fromString(inputTanggal.getEditor().getText());
        } catch (RuntimeException ex) {
            tampilkanAlert(Alert.AlertType.ERROR, "Tanggal Tidak Valid", "Pilih tanggal dari kalender.");
            return;
        }
        if (tanggal == null || tanggal.isAfter(LocalDate.now())) {
            tampilkanAlert(Alert.AlertType.WARNING, "Tanggal Tidak Valid",
                    "Tanggal Daftar wajib diisi dan tidak boleh melewati hari ini.");
            return;
        }

        // kotak centang
        if (!cekSetuju.isSelected()) {
            tampilkanAlert(Alert.AlertType.WARNING, "Belum Dicentang",
                    "Centang \"Data member sudah benar\" terlebih dahulu.");
            return;
        }

        // Dialog: minta nama trainer kalau member VIP belum mengisinya
        if ("VIP".equals(tipe) && ket.isEmpty()) {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Trainer VIP");
            dialog.setHeaderText("Nama trainer belum diisi");
            dialog.setContentText("Nama Trainer (boleh kosong):");
            Optional<String> jawaban = dialog.showAndWait();
            if (!jawaban.isPresent()) {
                return; // pengguna menekan Cancel
            }
            ket = jawaban.get().trim();
        }

        // konfirmasi sebelum data disimpan
        Alert konfirmasi = new Alert(Alert.AlertType.CONFIRMATION);
        konfirmasi.setTitle("Konfirmasi");
        konfirmasi.setHeaderText(null);
        konfirmasi.setContentText("Tambahkan " + nama + " (" + id + ") sebagai member " + tipe + "?");
        Optional<ButtonType> pilihan = konfirmasi.showAndWait();
        if (!pilihan.isPresent() || pilihan.get() != ButtonType.OK) {
            return;
        }

        MemberGym anggotaBaru;
        if ("VIP".equals(tipe)) {
            anggotaBaru = new MemberVIP(id, nama, biaya, ket);
        } else if ("Pelajar".equals(tipe)) {
            anggotaBaru = new MemberPelajar(id, nama, biaya, ket);
        } else {
            anggotaBaru = new MemberReguler(id, nama, biaya, noLoker);
        }
        pusatGym.tambahMember(anggotaBaru);

        String catatan = inputCatatan.getText().trim();
        String info = "Member \"" + nama + "\" (" + tipe + ") berhasil ditambahkan."
                + "\nTanggal daftar: " + tanggal
                + "\nCatatan: " + (catatan.isEmpty() ? "-" : catatan);
        bersihkanForm();
        setelahTambah.accept(info);
        tampilkanAlert(Alert.AlertType.INFORMATION, "Berhasil", info);
    }

    @FXML
    private void handleBersihkan(ActionEvent e) {
        bersihkanForm();
    }

    private void bersihkanForm() {
        inputId.clear();
        inputNama.clear();
        inputKeterangan.clear();
        inputBiaya.clear();
        inputCatatan.clear();
        cekSetuju.setSelected(false);
        pilihTipe.setValue("Reguler");
        inputKeterangan.setPromptText("No Loker (angka, cth: 12)");
        inputTanggal.setValue(LocalDate.now());
    }

    private void tampilkanAlert(Alert.AlertType jenis, String judul, String pesan) {
        Alert alert = new Alert(jenis);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.showAndWait();
    }
}