package smartgym.model;

/** Dilempar ketika member yang dicari tidak ada di daftar. */
public class AnggotaTidakDitemukanException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * @param message pesan kesalahan yang akan ditampilkan ke pengguna
     */
    public AnggotaTidakDitemukanException(String message) {
        super(message);
    }
}