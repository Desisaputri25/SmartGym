package smartgym.model;

import java.io.Serializable;

public class StaffGym implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String idStaff;
    private final String nama;
    private final String jabatan;

    /**
     * @param idStaff ID staff, tidak boleh kosong
     * @param nama    nama staff, tidak boleh kosong
     * @param jabatan jabatan staff, tidak boleh kosong
     * @throws IllegalArgumentException jika salah satu isian kosong
     */
    public StaffGym(String idStaff, String nama, String jabatan) {
        this.idStaff = wajibIsi(idStaff, "ID staff");
        this.nama = wajibIsi(nama, "Nama staff");
        this.jabatan = wajibIsi(jabatan, "Jabatan staff");
    }

    private static String wajibIsi(String nilai, String namaField) {
        if (nilai == null || nilai.trim().isEmpty()) {
            throw new IllegalArgumentException(namaField + " tidak boleh kosong.");
        }
        return nilai.trim();
    }

    public String getIdStaff() {
        return idStaff;
    }

    public String getNama() {
        return nama;
    }

    public String getJabatan() {
        return jabatan;
    }
    
    public String getInfo() {
        return "ID Staff: " + idStaff + " | Nama: " + nama + " | Jabatan: " + jabatan;
    }
}
