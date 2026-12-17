package smartgym;

import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.stage.Stage;
import smartgym.controller.DashboardController;
import smartgym.controller.LoginController;
import smartgym.model.PusatSmartGym;
import smartgym.view.DialogHelper;

public class ClassGUI extends Application {

    private static final String NAMA_CABANG = "SmartGym Way Kanan";
    private static final String JUDUL_APLIKASI = "SmartGym - Aplikasi Manajemen Member";
    private static final String FXML_LOGIN = "/fxml/LoginView.fxml";
    private static final String FXML_DASHBOARD = "/fxml/DashboardView.fxml";
    private static final double LEBAR_LOGIN = 720;
    private static final double TINGGI_LOGIN = 480;
    private static final double LEBAR_DASHBOARD = 820;
    private static final double TINGGI_DASHBOARD = 700;
    private static final double LEBAR_MIN = 680;
    private static final double TINGGI_MIN = 620;
    private static final double POSISI_X = 180;
    private static final double POSISI_Y = 20;

    private PusatSmartGym pusatGym;

    @Override
    public void start(Stage primaryStage) {
        pusatGym = new PusatSmartGym(NAMA_CABANG);
        siapkanData();

        Scene sceneLogin;
        Scene sceneDashboard;
        LoginController loginController;
        DashboardController dashboardController;
        try {
            FXMLLoader loaderLogin = new FXMLLoader(getClass().getResource(FXML_LOGIN));
            Parent rootLogin = loaderLogin.load();
            loginController = loaderLogin.getController();

            FXMLLoader loaderDashboard = new FXMLLoader(getClass().getResource(FXML_DASHBOARD));
            Parent rootDashboard = loaderDashboard.load();
            dashboardController = loaderDashboard.getController();

            sceneLogin = new Scene(rootLogin, LEBAR_LOGIN, TINGGI_LOGIN);
            sceneDashboard = new Scene(rootDashboard, LEBAR_DASHBOARD, TINGGI_DASHBOARD);
        } catch (IOException | IllegalStateException ex) {
            DialogHelper.tampilkanAlert(Alert.AlertType.ERROR, "Halaman Gagal Dimuat",
                    "Pastikan LoginView.fxml, DashboardView.fxml, dan TambahMember.fxml ada di "
                    + "src/main/resources/fxml.\n" + ex.getMessage());
            return;
        }

        // Dependency Injection: Model dan aksi navigasi disuntikkan ke Controller
        final Scene halamanLogin = sceneLogin;
        final Scene halamanUtama = sceneDashboard;
        final DashboardController dashboard = dashboardController;
        dashboard.initData(pusatGym, () -> primaryStage.setScene(halamanLogin));
        loginController.initData(() -> {
            primaryStage.setScene(halamanUtama);
            dashboard.saatMasuk();
        });

        // Shortcut Ctrl+S menyimpan data
        halamanUtama.getAccelerators().put(
                new KeyCodeCombination(KeyCode.S, KeyCombination.CONTROL_DOWN), dashboard::simpanData);

        // Simpan otomatis saat jendela ditutup
        primaryStage.setOnCloseRequest(e -> simpanSaatTutup());

        primaryStage.setTitle(JUDUL_APLIKASI);
        primaryStage.setMinWidth(LEBAR_MIN);
        primaryStage.setMinHeight(TINGGI_MIN);
        primaryStage.setX(POSISI_X);
        primaryStage.setY(POSISI_Y);
        primaryStage.setScene(halamanLogin);
        primaryStage.show();
    }

    private void siapkanData() {
        try {
            pusatGym.muatDataDariFile();
        } catch (IOException | ClassNotFoundException ex) {
            String cadangan = cadangkanBerkasLama();
            DialogHelper.tampilkanAlert(Alert.AlertType.ERROR, "Data Lama Tidak Dapat Dibaca",
                    "Berkas " + PusatSmartGym.FILE_DATA + " gagal dimuat: " + ex.getMessage()
                    + "\n\nAplikasi dimulai dengan data kosong."
                    + (cadangan == null ? "" : "\nBerkas lama disimpan sebagai: " + cadangan));
        }
        pusatGym.isiStaffContohJikaKosong();
    }

    private String cadangkanBerkasLama() {
        try {
            return pusatGym.cadangkanBerkasData();
        } catch (IOException ex) {
            return null;
        }
    }

    private void simpanSaatTutup() {
        try {
            pusatGym.simpanDataKeFile();
        } catch (IOException ex) {
            DialogHelper.tampilkanAlert(Alert.AlertType.ERROR, "Gagal Menyimpan Data",
                    "Data tidak tersimpan saat aplikasi ditutup: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
