package smartgym.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import smartgym.model.Autentikasi;

/** Mengendalikan halaman login */
public class LoginController {

    private static final String PESAN_LOGIN_GAGAL = "Kode atau password salah. Coba lagi.";

    @FXML private TextField inputKode;
    @FXML private PasswordField inputPassword;
    @FXML private Label pesanLogin;

    private Runnable setelahLoginBerhasil;

    /**
     * Dependency Injection dari kelas utama
     *
     * @param setelahLoginBerhasil aksi yang dijalankan setelah login benar (pindah ke dashboard)
     */
    public void initData(Runnable setelahLoginBerhasil) {
        this.setelahLoginBerhasil = setelahLoginBerhasil;
    }

    @FXML
    private void handleMasuk() {
        if (!Autentikasi.cocok(inputKode.getText(), inputPassword.getText())) {
            pesanLogin.setText(PESAN_LOGIN_GAGAL);
            inputPassword.clear();
            return;
        }
        pesanLogin.setText("");
        inputKode.clear();
        inputPassword.clear();
        setelahLoginBerhasil.run();
    }

    @FXML
    private void handleEnterPassword(KeyEvent e) {
        if (e.getCode() == KeyCode.ENTER) {
            handleMasuk();
        }
    }
}
