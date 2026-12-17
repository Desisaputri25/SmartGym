package smartgym.model;

/** Aturan login petugas SmartGym. */
public final class Autentikasi {

    private static final String KODE_LOGIN = "admin";
    private static final String PASSWORD_LOGIN = "25122006";

    private Autentikasi() {
    }

    /**
     * Memeriksa kode dan password petugas.
     *
     * @param kode     kode (username); spasi di tepi diabaikan
     * @param password password persis seperti yang diketik
     * @return {@code true} jika keduanya cocok
     */
    public static boolean cocok(String kode, String password) {
        return kode != null && password != null
                && KODE_LOGIN.equals(kode.trim())
                && PASSWORD_LOGIN.equals(password);
    }
}
