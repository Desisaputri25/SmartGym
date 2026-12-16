package smartgym;

import java.io.Serializable;

public class StaffGym implements Serializable {
    private static final long serialVersionUID = 1L;
    private String idStaff;
    private String nama;
    private String jabatan;

    public StaffGym(String idStaff, String nama, String jabatan) {
        this.idStaff = idStaff;
        this.nama = nama;
        this.jabatan = jabatan;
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

    public void tampilkanInfoStaff() {
        System.out.println("ID Staff: " + idStaff + " | Nama: " + nama + " | Jabatan: " + jabatan);
    }
}