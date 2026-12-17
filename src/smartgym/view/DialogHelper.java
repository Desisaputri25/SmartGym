package smartgym.view;

import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextInputDialog;

public final class DialogHelper {

    private static final String JUDUL_KONFIRMASI = "Konfirmasi";
    private DialogHelper() {
    }

    /**
     * Menampilkan Alert dan menunggu sampai ditutup.
     *
     * @param jenis jenis Alert (INFORMATION, WARNING, ERROR, ...)
     * @param judul judul jendela
     * @param pesan isi pesan
     */
    public static void tampilkanAlert(Alert.AlertType jenis, String judul, String pesan) {
        Alert alert = new Alert(jenis);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.showAndWait();
    }

    /**
     * Menampilkan dialog konfirmasi OK/Cancel.
     *
     * @param pesan pertanyaan konfirmasi
     * @return {@code true} jika pengguna menekan OK
     */
    public static boolean konfirmasi(String pesan) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(JUDUL_KONFIRMASI);
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        Optional<ButtonType> pilihan = alert.showAndWait();
        return pilihan.isPresent() && pilihan.get() == ButtonType.OK;
    }

    /**
     * Menampilkan dialog isian teks.
     *
     * @param judul  judul jendela
     * @param header teks header
     * @param prompt label kolom isian
     * @return teks yang diketik, atau kosong jika pengguna menekan Cancel
     */
    public static Optional<String> inputTeks(String judul, String header, String prompt) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle(judul);
        dialog.setHeaderText(header);
        dialog.setContentText(prompt);
        return dialog.showAndWait();
    }
}