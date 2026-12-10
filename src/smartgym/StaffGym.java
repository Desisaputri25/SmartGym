package smartgym;

public class StaffGym {
    private String idStaff;
    private String nama;

    public StaffGym(String idStaff, String nama) {
        this.idStaff = idStaff;
        this.nama = nama;
    }

    public String getIdStaff() {
        return idStaff;
    }

    public String getNama() {
        return nama;
    }

    public void infoStaff() {
        System.out.println("- ID: " + idStaff + " | Nama: " + nama);
    }
}