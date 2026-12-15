package smartgym;

import java.io.Serializable;

public abstract class MemberGym implements Serializable {
    private static final long serialVersionUID = 1L;
    private String idMember;
    private String nama;
    private double biayaBulanan;

    // Variable static untuk counter total objek (tidak ikut di-serialize otomatis)
    public static int totalMember = 0;

    // Constructor
    public MemberGym(String idMember, String nama, double biayaBulanan) {
        setIdMember(idMember);
        setNama(nama);
        setBiayaBulanan(biayaBulanan); 
        totalMember++;
    }

    // Getter dan Setter dengan validasi
    public String getIdMember() {
        return idMember;
    }

    public void setIdMember(String idMember) {
        if (idMember != null && !idMember.trim().isEmpty()){
            this.idMember = idMember;
        } else{
            this.idMember = "MG-000";
        }
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama != null && !nama.trim().isEmpty()) {
            this.nama = nama;
        } else{
            this.nama = "Tanpa Nama";
        }
    }

    public double getBiayaBulanan() {
        return biayaBulanan;
    }

    public void setBiayaBulanan(double biayaBulanan) {
        if (biayaBulanan > 0) {
            this.biayaBulanan = biayaBulanan;
        } else {
            this.biayaBulanan = 150000;
        }
    }
    
    public void tampilkanInfo() {
        System.out.printf("ID: %-6s| Nama: %-20s | Biaya/Bulan: Rp %,.2f", 
                          this.idMember, this.nama, this.biayaBulanan);
    }

    public double hitungTotalBayar(int jumlahBulan) {
        return this.biayaBulanan * jumlahBulan;
    }
    
    public abstract void cetakAturanFasilitas();
}