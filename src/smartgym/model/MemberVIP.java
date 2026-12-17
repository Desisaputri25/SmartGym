package smartgym.model;

public class MemberVIP extends MemberGym implements DapatLocker, DapatPersonalTrainer {

    private static final long serialVersionUID = 2L;
    public static final String TRAINER_BELUM_DITENTUKAN = "Belum Ditentukan";
    public static final int BATAS_BULAN_DISKON = 6;
    public static final double FAKTOR_DISKON_VIP = 0.85;
    private static final String ATURAN =
            "Akses VIP Lounge, saunarium, & prioritas alat tanpa antre.";

    private String namaTrainer;

    /**
     * @param idMember     ID member
     * @param nama         nama member
     * @param biayaBulanan biaya per bulan
     * @param namaTrainer  nama trainer; jika kosong dipakai {@link #TRAINER_BELUM_DITENTUKAN}
     * @throws IllegalArgumentException jika ada aturan domain yang dilanggar
     */
    public MemberVIP(String idMember, String nama, double biayaBulanan, String namaTrainer) {
        super(idMember, nama, biayaBulanan);
        setNamaTrainer(namaTrainer);
    }

    public String getNamaTrainer() {
        return namaTrainer;
    }

    /**
     * @param namaTrainer nama trainer; kosong berarti belum ditentukan
     */
    public final void setNamaTrainer(String namaTrainer) {
        if (namaTrainer == null || namaTrainer.trim().isEmpty()) {
            this.namaTrainer = TRAINER_BELUM_DITENTUKAN;
        } else {
            this.namaTrainer = namaTrainer.trim();
        }
    }

    /** Diskon 15% jika langganan lebih dari 6 bulan. */
    @Override
    public double hitungTotalBayar(int jumlahBulan) {
        double total = super.hitungTotalBayar(jumlahBulan);
        if (jumlahBulan > BATAS_BULAN_DISKON) {
            total *= FAKTOR_DISKON_VIP;
        }
        return total;
    }

    @Override
    public String getJenis() {
        return TipeMember.VIP;
    }

    @Override
    public String getKeterangan() {
        return "Trainer: " + namaTrainer;
    }

    @Override
    public String getAturanFasilitas() {
        return "[Aturan]: " + ATURAN;
    }

    @Override
    public String klaimLocker() {
        return "[Aksi Locker]: Loker Eksklusif VIP berpemanas berhasil diaktifkan.";
    }

    @Override
    public String jadwalkanTrainer() {
        return "[Aksi Trainer]: Sesi latihan privat bersama " + namaTrainer + " telah dijadwalkan.";
    }
}
