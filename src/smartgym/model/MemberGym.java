package smartgym.model;

import java.io.Serializable;

public abstract class MemberGym implements Serializable {

    private static final long serialVersionUID = 2L;
    public static final String FORMAT_ID = "MG-\\d{2,3}";
    public static final String PESAN_FORMAT_ID =
            "ID harus berbentuk MG- diikuti 2 atau 3 angka (cth: MG-09).";
    public static final String PESAN_NAMA_KOSONG = "Nama member tidak boleh kosong.";
    public static final String PESAN_BIAYA_TIDAK_VALID = "Biaya/Bulan harus lebih dari 0.";

    private final String idMember;
    private String nama;
    private double biayaBulanan;

    /**
     * @param idMember     ID member, harus sesuai {@link #FORMAT_ID}
     * @param nama         nama member, tidak boleh kosong
     * @param biayaBulanan biaya per bulan, harus lebih dari 0
     * @throws IllegalArgumentException jika salah satu aturan domain dilanggar
     */
    protected MemberGym(String idMember, String nama, double biayaBulanan) {
        validasiId(idMember);
        validasiNama(nama);
        validasiBiaya(biayaBulanan);
        this.idMember = idMember.trim();
        this.nama = nama.trim();
        this.biayaBulanan = biayaBulanan;
    }

    /**
     * Memeriksa format ID member.
     *
     * @param id ID yang diperiksa
     * @throws IllegalArgumentException jika ID kosong atau formatnya salah
     */
    public static void validasiId(String id) {
        if (id == null || !id.trim().matches(FORMAT_ID)) {
            throw new IllegalArgumentException(PESAN_FORMAT_ID);
        }
    }

    /**
     * @param nama nama yang diperiksa
     * @throws IllegalArgumentException jika nama kosong
     */
    public static void validasiNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException(PESAN_NAMA_KOSONG);
        }
    }

    /**
     * @param biaya biaya per bulan yang diperiksa
     * @throws IllegalArgumentException jika biaya tidak lebih dari 0 atau tak hingga
     */
    public static void validasiBiaya(double biaya) {
        if (!(biaya > 0) || Double.isInfinite(biaya)) {
            throw new IllegalArgumentException(PESAN_BIAYA_TIDAK_VALID);
        }
    }

    public String getIdMember() {
        return idMember;
    }

    public String getNama() {
        return nama;
    }

    /**
     * @param nama nama baru, tidak boleh kosong
     * @throws IllegalArgumentException jika nama kosong
     */
    public void setNama(String nama) {
        validasiNama(nama);
        this.nama = nama.trim();
    }

    public double getBiayaBulanan() {
        return biayaBulanan;
    }

    /**
     * @param biayaBulanan biaya baru, harus lebih dari 0
     * @throws IllegalArgumentException jika biaya tidak valid
     */
    public void setBiayaBulanan(double biayaBulanan) {
        validasiBiaya(biayaBulanan);
        this.biayaBulanan = biayaBulanan;
    }

    /**
     * @param jumlahBulan jumlah bulan langganan
     * @return total yang harus dibayar (subclass dapat memberi diskon)
     */
    public double hitungTotalBayar(int jumlahBulan) {
        return this.biayaBulanan * jumlahBulan;
    }

    /**
     * @return ringkasan data dasar member dalam satu baris
     */
    public String getInfo() {
        return String.format("[%s] ID: %s | Nama: %s | Biaya/Bulan: %,.2f | %s",
                getJenis(), idMember, nama, biayaBulanan, getKeterangan());
    }

    /**
     * @return nama tipe member, salah satu konstanta {@link TipeMember}
     */
    public abstract String getJenis();

    /**
     * @return keterangan khusus tipe, misalnya "No Loker: 12"
     */
    public abstract String getKeterangan();

    /**
     * @return aturan fasilitas yang berlaku untuk tipe member ini
     */
    public abstract String getAturanFasilitas();
}