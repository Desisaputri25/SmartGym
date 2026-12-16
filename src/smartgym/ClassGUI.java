package smartgym;

import java.io.File;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class ClassGUI extends Application {

    private static final String KODE_LOGIN = "admin";
    private static final String PASSWORD_LOGIN = "25122006";

    private PusatSmartGym pusatGym;
    private TextArea areaOutput;
    private Scene sceneAwal;
    private Scene sceneUtama;
    private ComboBox<String> pilihStaff;
    private ComboBox<String> pilihMember;
    private TextField inputLayanan;

    @Override
    public void start(Stage primaryStage) {
        pusatGym = new PusatSmartGym("SmartGym Way Kanan");
        pusatGym.muatDataDariFile();

        // SCENE 1: HALAMAN AWAL
        Label judulAwal = new Label("SmartGym - Aplikasi Manajemen Member");
        judulAwal.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        judulAwal.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #1e3a8a;");

        // Kolom login: kode dan password
        TextField inputKode = new TextField();
        inputKode.setPromptText("Kode (username)");
        inputKode.setMaxWidth(280);

        PasswordField inputPassword = new PasswordField();
        inputPassword.setPromptText("Password");
        inputPassword.setMaxWidth(280);

        Label pesanLogin = new Label("");
        pesanLogin.setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold;");

        Button tombolMasuk = new Button("Masuk ke Aplikasi");
        pasangEfekHover(tombolMasuk);
        pasangEfekHover(tombolMasuk, "#2563eb");

        VBox kotakTengahAwal = new VBox(12, judulAwal, inputKode, inputPassword, pesanLogin, tombolMasuk);
        kotakTengahAwal.setAlignment(Pos.CENTER);
        kotakTengahAwal.setPadding(new Insets(28));
        kotakTengahAwal.setMaxWidth(460);
        kotakTengahAwal.setMaxHeight(Region.USE_PREF_SIZE);
        kotakTengahAwal.setStyle("-fx-background-color: white; -fx-background-radius: 12;");

        BorderPane rootAwal = new BorderPane();
        rootAwal.setCenter(kotakTengahAwal);
        rootAwal.setStyle("-fx-background-color: linear-gradient(to bottom right, #0f172a, #1e3a8a);");
        sceneAwal = new Scene(rootAwal, 720, 480);

        //SCENE 2: HALAMAN UTAMA
        Label judulUtama = new Label("SmartGym - Aplikasi Manajemen Member");
        judulUtama.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: white;");

        Button tombolKembali = new Button("Kembali ke Awal");
        pasangEfekHover(tombolKembali);
        pasangEfekHover(tombolKembali, "#3b82f6");

        BorderPane bagianAtas = new BorderPane();
        bagianAtas.setLeft(judulUtama);
        bagianAtas.setRight(tombolKembali);
        bagianAtas.setPadding(new Insets(10, 14, 10, 14));
        bagianAtas.setStyle("-fx-background-color: #1e3a8a; -fx-background-radius: 8;");
        BorderPane.setMargin(bagianAtas, new Insets(0, 0, 12, 0));

        TextField inputId = new TextField();
        inputId.setPromptText("ID Member (cth: M01)");
        inputId.setPrefWidth(170);

        TextField inputNama = new TextField();
        inputNama.setPromptText("Nama Member (tekan Enter untuk cari)");
        inputNama.setPrefWidth(240);

        ComboBox<String> pilihTipe = new ComboBox<>();
        pilihTipe.getItems().addAll("Reguler", "VIP", "Pelajar");
        pilihTipe.setValue("Reguler");
        pilihTipe.setPrefWidth(170);

        TextField inputKeterangan = new TextField();
        inputKeterangan.setPromptText("No Loker (angka, cth: 12)");
        inputKeterangan.setPrefWidth(240);

        TextField inputBiaya = new TextField();
        inputBiaya.setPromptText("Biaya/Bulan (cth: 250000)");
        inputBiaya.setPrefWidth(170);

        pilihTipe.setOnAction(e -> {
            String tipeDipilih = pilihTipe.getValue();
            if ("VIP".equals(tipeDipilih)) {
                inputKeterangan.setPromptText("Nama Trainer (opsional)");
            } else if ("Pelajar".equals(tipeDipilih)) {
                inputKeterangan.setPromptText("No Kartu Pelajar (opsional)");
            } else {
                inputKeterangan.setPromptText("No Loker (angka, cth: 12)");
            }
        });

        // Layout GridPane untuk form input
        GridPane formGrid = new GridPane();
        formGrid.setHgap(12);
        formGrid.setVgap(10);
        formGrid.setPadding(new Insets(12));
        formGrid.setStyle("-fx-background-color: #f8fafc; -fx-border-color: #cbd5e1; -fx-border-radius: 6; -fx-background-radius: 6;");

        Label labelId = new Label("ID Member:");
        Label labelNama = new Label("Nama Member:");
        Label labelTipe = new Label("Tipe Member:");
        Label labelKet = new Label("Keterangan:");
        labelId.setStyle("-fx-font-weight: bold;");
        labelNama.setStyle("-fx-font-weight: bold;");
        labelTipe.setStyle("-fx-font-weight: bold;");
        labelKet.setStyle("-fx-font-weight: bold;");

        formGrid.add(labelId, 0, 0);
        formGrid.add(inputId, 1, 0);
        formGrid.add(labelNama, 2, 0);
        formGrid.add(inputNama, 3, 0);
        formGrid.add(labelTipe, 0, 1);
        formGrid.add(pilihTipe, 1, 1);
        formGrid.add(labelKet, 2, 1);
        formGrid.add(inputKeterangan, 3, 1);

        Label labelBiaya = new Label("Biaya/Bulan:");
        labelBiaya.setStyle("-fx-font-weight: bold;");
        formGrid.add(labelBiaya, 0, 2);
        formGrid.add(inputBiaya, 1, 2);

        Button tombolTambah = new Button("Tambah Member");
        Button tombolLihat = new Button("Lihat Semua Member");
        Button tombolCari = new Button("Cari Nama");
        Button tombolSimpan = new Button("Simpan Data (.dat)");
        Button tombolLog = new Button("Baca Log (.txt)");

        pasangEfekHover(tombolTambah);
        pasangEfekHover(tombolLihat);
        pasangEfekHover(tombolCari);
        pasangEfekHover(tombolSimpan);
        pasangEfekHover(tombolLog);

        // Warna tombol
        pasangEfekHover(tombolTambah, "#2563eb");
        pasangEfekHover(tombolLihat, "#2563eb");
        pasangEfekHover(tombolCari, "#2563eb");
        pasangEfekHover(tombolSimpan, "#2563eb");
        pasangEfekHover(tombolLog, "#2563eb");

        HBox barisTombol = new HBox(10, tombolTambah, tombolLihat, tombolCari, tombolSimpan, tombolLog);
        barisTombol.setAlignment(Pos.CENTER_LEFT);
        barisTombol.setPadding(new Insets(10, 0, 4, 0));

        //BAGIAN CARI BERDASARKAN BIAYA
        Label labelCariBiaya = new Label("Cari Biaya (maks):");
        labelCariBiaya.setStyle("-fx-font-weight: bold;");

        TextField inputBatasBiaya = new TextField();
        inputBatasBiaya.setPromptText("Batas biaya (cth: 200000, Enter untuk cari)");
        inputBatasBiaya.setPrefWidth(300);

        Button tombolCariBiaya = new Button("Cari Biaya");
        pasangEfekHover(tombolCariBiaya);
        pasangEfekHover(tombolCariBiaya, "#2563eb");

        HBox barisCariBiaya = new HBox(10, labelCariBiaya, inputBatasBiaya, tombolCariBiaya);
        barisCariBiaya.setAlignment(Pos.CENTER_LEFT);
        barisCariBiaya.setPadding(new Insets(0, 0, 8, 0));

        //BAGIAN TRANSAKSI LAYANAN
        Label labelTransaksi = new Label("Transaksi Layanan:");
        labelTransaksi.setStyle("-fx-font-weight: bold;");

        pilihStaff = new ComboBox<>();
        pilihStaff.setPromptText("Pilih Staff");
        pilihStaff.setPrefWidth(210);

        pilihMember = new ComboBox<>();
        pilihMember.setPromptText("Pilih Member");
        pilihMember.setPrefWidth(230);

        inputLayanan = new TextField();
        inputLayanan.setPromptText("Jenis layanan (cth: Sewa Loker)");
        inputLayanan.setPrefWidth(190);

        Button tombolTransaksi = new Button("Catat Transaksi");
        pasangEfekHover(tombolTransaksi);
        pasangEfekHover(tombolTransaksi, "#2563eb");

        HBox barisTransaksi = new HBox(10, pilihStaff, pilihMember, inputLayanan, tombolTransaksi);
        barisTransaksi.setAlignment(Pos.CENTER_LEFT);

        Label labelOutput = new Label("Informasi & Daftar Data:");
        labelOutput.setStyle("-fx-font-weight: bold;");

        areaOutput = new TextArea();
        areaOutput.setEditable(false);
        areaOutput.setPrefHeight(220);
        areaOutput.setStyle("-fx-font-family: 'Consolas', 'Courier New', monospace; -fx-font-size: 12px;");

        VBox kotakTengahUtama = new VBox(6, formGrid, barisTombol, barisCariBiaya,
                labelTransaksi, barisTransaksi, labelOutput, areaOutput);

        BorderPane rootUtama = new BorderPane();
        rootUtama.setTop(bagianAtas);
        rootUtama.setCenter(kotakTengahUtama);
        rootUtama.setPadding(new Insets(16));
        rootUtama.setStyle("-fx-background-color: #eef2f7;");

        sceneUtama = new Scene(rootUtama, 800, 650);

        tombolMasuk.setOnAction(e -> {
            // Cek kode dan password sebelum masuk ke halaman utama
            if (!KODE_LOGIN.equals(inputKode.getText().trim())
                    || !PASSWORD_LOGIN.equals(inputPassword.getText())) {
                pesanLogin.setText("Kode atau password salah. Coba lagi.");
                inputPassword.clear();
                return;
            }
            pesanLogin.setText("");
            inputKode.clear();
            inputPassword.clear();
            primaryStage.setScene(sceneUtama);
            segarkanPilihan();
            tampilkanDaftarMember("Masuk ke halaman manajemen member.");
        });

        // KeyEvent: tekan Enter di kolom password sama dengan klik Masuk
        inputPassword.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) {
                tombolMasuk.fire();
            }
        });

        tombolTransaksi.setOnAction(e -> {
            int idxStaff = pilihStaff.getSelectionModel().getSelectedIndex();
            int idxMember = pilihMember.getSelectionModel().getSelectedIndex();
            String layanan = inputLayanan.getText().trim();

            if (idxStaff < 0 || idxMember < 0 || layanan.isEmpty()) {
                areaOutput.setText("Pilih Staff, pilih Member, dan isi Jenis Layanan terlebih dahulu.");
                return;
            }

            String idStaff = pilihStaff.getValue().split(" - ")[0];
            StaffGym staff = pusatGym.dataStaff.get(idStaff);
            MemberGym member = pusatGym.daftarMember.get(idxMember);

            if (staff == null) {
                areaOutput.setText("Data staff tidak ditemukan.");
                return;
            }

            //TransaksiLayanan menggunakan teks (otomatis)
            TransaksiLayanan.proses(staff, member, layanan);
            inputLayanan.clear();
            areaOutput.setText("Transaksi berhasil dicatat ke log_transaksi_gym.txt\n\n"
                    + "Staff   : " + staff.getNama() + " (" + staff.getIdStaff() + ")\n"
                    + "Member  : " + member.getNama() + " (" + member.getIdMember() + ")\n"
                    + "Layanan : " + layanan);
        });

        tombolKembali.setOnAction(e -> primaryStage.setScene(sceneAwal));

        tombolTambah.setOnAction(e -> {
            String id = inputId.getText().trim();
            String nama = inputNama.getText().trim();
            String tipe = pilihTipe.getValue();
            String ket = inputKeterangan.getText().trim();

            if (id.isEmpty() || nama.isEmpty()) {
                areaOutput.setText("ID Member dan Nama Member wajib diisi.");
                return;
            }

            // Cegah ID member kembar
            for (MemberGym m : pusatGym.daftarMember) {
                if (m.getIdMember().equalsIgnoreCase(id)) {
                    areaOutput.setText("ID Member \"" + id + "\" sudah dipakai. Gunakan ID lain.");
                    return;
                }
            }

            // Biaya wajib diisi manual oleh pengguna
            double biaya;
            String teksBiaya = inputBiaya.getText().trim();
            if (teksBiaya.isEmpty()) {
                areaOutput.setText("Biaya/Bulan wajib diisi (cth: 250000).");
                return;
            } else {
                try {
                    biaya = Double.parseDouble(teksBiaya);
                } catch (NumberFormatException ex) {
                    areaOutput.setText("Biaya/Bulan harus berupa angka (cth: 250000).");
                    return;
                }
                if (biaya <= 0) {
                    areaOutput.setText("Biaya/Bulan harus lebih dari 0.");
                    return;
                }
            }

            MemberGym anggotaBaru;
            if ("VIP".equals(tipe)) {
                anggotaBaru = new MemberVIP(id, nama, biaya, ket);
            } else if ("Pelajar".equals(tipe)) {
                anggotaBaru = new MemberPelajar(id, nama, biaya, ket);
            } else {
                if (ket.isEmpty()) {
                    areaOutput.setText("No Loker wajib diisi untuk Member Reguler.");
                    return;
                }
                int noLoker;
                try {
                    noLoker = Integer.parseInt(ket);
                } catch (NumberFormatException ex) {
                    areaOutput.setText("No Loker untuk Member Reguler harus berupa angka.");
                    return;
                }
                anggotaBaru = new MemberReguler(id, nama, biaya, noLoker);
            }

            pusatGym.tambahMember(anggotaBaru);
            segarkanPilihan();
            inputBiaya.clear();
            inputId.clear();
            inputNama.clear();
            inputKeterangan.clear();
            tampilkanDaftarMember("Member \"" + nama + "\" (" + tipe + ") berhasil ditambahkan.");
        });

        tombolLihat.setOnAction(e -> tampilkanDaftarMember("Daftar member saat ini:"));

        tombolCari.setOnAction(e -> prosesCariNama(inputNama.getText().trim()));

        inputNama.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) {
                prosesCariNama(inputNama.getText().trim());
            }
        });

        tombolCariBiaya.setOnAction(e -> prosesCariBiaya(inputBatasBiaya.getText().trim()));

        inputBatasBiaya.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) {
                prosesCariBiaya(inputBatasBiaya.getText().trim());
            }
        });

        tombolSimpan.setOnAction(e -> {
            pusatGym.simpanDataKeFile();
            areaOutput.setText("Data member & staff berhasil disimpan ke data_smartgym.dat.");
        });

        tombolLog.setOnAction(e -> tampilkanLogTransaksi());

        tampilkanDaftarMember("Data awal berhasil dimuat.");

        primaryStage.setTitle("SmartGym - Aplikasi Manajemen Member");
        primaryStage.setMinWidth(680);
        primaryStage.setMinHeight(620);
        primaryStage.setX(180);
        primaryStage.setY(60);
        primaryStage.setScene(sceneAwal);

        // Simpan otomatis saat jendela ditutup
        primaryStage.setOnCloseRequest(e -> pusatGym.simpanDataKeFile());

        primaryStage.show();
    }

    private void segarkanPilihan() {
        pilihStaff.getItems().clear();
        for (StaffGym s : pusatGym.dataStaff.values()) {
            pilihStaff.getItems().add(s.getIdStaff() + " - " + s.getNama() + " (" + s.getJabatan() + ")");
        }

        pilihMember.getItems().clear();
        for (int i = 0; i < pusatGym.daftarMember.size(); i++) {
            MemberGym m = pusatGym.daftarMember.get(i);
            pilihMember.getItems().add((i + 1) + ". " + m.getNama() + " (" + m.getIdMember() + ")");
        }
    }

    private void pasangEfekHover(Button tombol) {
        tombol.setStyle("-fx-cursor: hand;");
        tombol.setOnMouseEntered(e -> tombol.setStyle("-fx-cursor: hand; -fx-opacity: 0.85;"));
        tombol.setOnMouseExited(e -> tombol.setStyle("-fx-cursor: hand; -fx-opacity: 1.0;"));
    }
    
    private void pasangEfekHover(Button tombol, String warna) {
        String dasar = "-fx-background-color: " + warna + "; -fx-text-fill: white; "
                + "-fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand;";
        tombol.setStyle(dasar + " -fx-opacity: 1.0;");
        tombol.setOnMouseEntered(e -> tombol.setStyle(dasar + " -fx-opacity: 0.85;"));
        tombol.setOnMouseExited(e -> tombol.setStyle(dasar + " -fx-opacity: 1.0;"));
    }

    private void prosesCariNama(String namaCari) {
        if (namaCari.isEmpty()) {
            areaOutput.setText("Ketik Nama Member di kolom Nama terlebih dahulu untuk mencari.");
            return;
        }
        try {
            pusatGym.cariMember(namaCari);
            StringBuilder hasil = new StringBuilder("Hasil pencarian \"" + namaCari + "\":\n\n");
            for (MemberGym m : pusatGym.daftarMember) {
                if (m.getNama().equalsIgnoreCase(namaCari)) {
                    hasil.append("ID: ").append(m.getIdMember())
                         .append(" | Nama: ").append(m.getNama())
                         .append(" | Biaya/Bulan: ").append(formatRupiah(m.getBiayaBulanan()))
                         .append("\n");
                }
            }
            areaOutput.setText(hasil.toString());
        } catch (AnggotaTidakDitemukanException ex) {
            areaOutput.setText(ex.getMessage());
        }
    }

    private void prosesCariBiaya(String teksBatas) {
        if (teksBatas.isEmpty()) {
            areaOutput.setText("Ketik batas biaya di kolom Cari Biaya terlebih dahulu (cth: 200000).");
            return;
        }

        String bersih = teksBatas.replace("Rp", "").replace("rp", "").replace(".", "").trim();

        double batas;
        try {
            batas = Double.parseDouble(bersih);
        } catch (NumberFormatException ex) {
            areaOutput.setText("Batas biaya harus berupa angka (cth: 200000).");
            return;
        }
        if (batas <= 0) {
            areaOutput.setText("Batas biaya harus lebih dari 0.");
            return;
        }

        StringBuilder hasil = new StringBuilder("Member dengan biaya/bulan sampai "
                + formatRupiah(batas) + ":\n\n");
        int jumlah = 0;
        for (MemberGym m : pusatGym.daftarMember) {
            if (m.getBiayaBulanan() <= batas) {
                jumlah++;
                hasil.append(jumlah).append(". ID: ").append(m.getIdMember())
                     .append(" | Nama: ").append(m.getNama())
                     .append(" | Biaya/Bulan: ").append(formatRupiah(m.getBiayaBulanan()))
                     .append("\n");
            }
        }

        if (jumlah == 0) {
            areaOutput.setText("Tidak ada member dengan biaya/bulan sampai " + formatRupiah(batas) + ".");
        } else {
            hasil.append("\nDitemukan ").append(jumlah).append(" member.");
            areaOutput.setText(hasil.toString());
        }
    }

    private void tampilkanDaftarMember(String pesanStatus) {
        StringBuilder teks = new StringBuilder(pesanStatus + "\n\n");
        if (pusatGym.daftarMember.isEmpty()) {
            teks.append("Belum ada data member.");
        } else {
            int wId = 2;
            int wNama = 4;
            int wBiaya = 11;
            for (MemberGym m : pusatGym.daftarMember) {
                wId = Math.max(wId, m.getIdMember().length());
                wNama = Math.max(wNama, m.getNama().length());
                wBiaya = Math.max(wBiaya, formatRupiah(m.getBiayaBulanan()).length());
            }
            String format = "%-4s%-9s%-" + wId + "s  %-" + wNama + "s  %" + wBiaya + "s  %s\n";

            String header = String.format(format, "No", "Tipe", "ID", "Nama", "Biaya/Bulan", "Keterangan");
            teks.append(header);
            teks.append("-".repeat(header.length() + 14)).append("\n");

            for (int i = 0; i < pusatGym.daftarMember.size(); i++) {
                MemberGym m = pusatGym.daftarMember.get(i);
                String jenis = "Member";
                String ket = "-";
                if (m instanceof MemberReguler) {
                    jenis = "Reguler";
                    ket = "No Loker: " + ((MemberReguler) m).getNoLoker();
                } else if (m instanceof MemberVIP) {
                    jenis = "VIP";
                    ket = "Trainer: " + ((MemberVIP) m).getNamaTrainer();
                } else if (m instanceof MemberPelajar) {
                    jenis = "Pelajar";
                    ket = "Kartu Pelajar: " + ((MemberPelajar) m).getNomorKartuPelajar();
                }
                teks.append(String.format(format, (i + 1) + ".", jenis, m.getIdMember(),
                        m.getNama(), formatRupiah(m.getBiayaBulanan()), ket));
            }
            teks.append("\nTotal: ").append(pusatGym.daftarMember.size()).append(" member");
        }
        areaOutput.setText(teks.toString());
    }

    private void tampilkanLogTransaksi() {
        File fileLog = new File("log_transaksi_gym.txt");
        if (!fileLog.exists()) {
            areaOutput.setText("Belum ada log transaksi tersimpan (log_transaksi_gym.txt belum ditemukan).");
            return;
        }
        StringBuilder sb = new StringBuilder("--- Riwayat Log Transaksi SmartGym ---\n\n");
        List<String[]> baris = new ArrayList<>();
        List<String> lainnya = new ArrayList<>();
        try (Scanner pembaca = new Scanner(fileLog)) {
            while (pembaca.hasNextLine()) {
                String line = pembaca.nextLine().trim();
                if (line.isEmpty()) {
                    continue;
                }
                
                String[] bagian = line.split(" \\| ");
                if (bagian.length == 3 && bagian[0].startsWith("Staff: ")
                        && bagian[1].startsWith("Member: ") && bagian[2].startsWith("Layanan: ")) {
                    baris.add(new String[]{bagian[0].substring(7), bagian[1].substring(8), bagian[2].substring(9)});
                } else {
                    lainnya.add(line);
                }
            }

            if (baris.isEmpty() && lainnya.isEmpty()) {
                sb.append("Log masih kosong.");
            } else {
                int wStaff = 5;
                int wMember = 6;
                int wLayanan = 7;
                for (String[] b : baris) {
                    wStaff = Math.max(wStaff, b[0].length());
                    wMember = Math.max(wMember, b[1].length());
                    wLayanan = Math.max(wLayanan, b[2].length());
                }
                String format = "%-4s%-" + wStaff + "s  %-" + wMember + "s  %s\n";

                if (!baris.isEmpty()) {
                    sb.append(String.format(format, "No", "Staff", "Member", "Layanan"));
                    sb.append("-".repeat(4 + wStaff + 2 + wMember + 2 + wLayanan)).append("\n");
                    for (int i = 0; i < baris.size(); i++) {
                        String[] b = baris.get(i);
                        sb.append(String.format(format, (i + 1) + ".", b[0], b[1], b[2]));
                    }
                    sb.append("\nTotal: ").append(baris.size()).append(" transaksi\n");
                }
                for (String sisa : lainnya) {
                    sb.append("\n").append(sisa);
                }
            }
            areaOutput.setText(sb.toString());
        } catch (Exception ex) {
            areaOutput.setText("Gagal membaca file log: " + ex.getMessage());
        }
    }

    private String formatRupiah(double nominal) {
        NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        return nf.format(nominal);
    }

    public static void main(String[] args) {
        launch(args);
    }
}