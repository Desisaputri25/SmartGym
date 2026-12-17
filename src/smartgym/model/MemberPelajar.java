package smartgym.model;

public class MemberPelajar extends MemberGym {

    private static final long serialVersionUID = 2L;
    public static final String KARTU_BELUM_DIISI = "KP-000000";
    public static final double FAKTOR_DISKON_PELAJAR = 0.80;
    private static final String ATURAN =
            "Berlaku pada jam operasional pelajar (08.00 - 17.00 WIB) & wajib sertakan Kartu Pelajar.";

    private String nomorKartuPelajar;

    /**
     * @param idMember          ID member
     * @param nama              nama member
     * @param biayaBulanan      biaya per bulan
     * @param nomorKartuPelajar nomor kartu; jika kosong dipakai {@link #KARTU_BELUM_DIISI}
     * @throws IllegalArgumentException jika ada aturan domain yang dilanggar
     */
    public MemberPelajar(String idMember, String nama, double biayaBulanan, String nomorKartuPelajar) {
        super(idMember, nama, biayaBulanan);
        setNomorKartuPelajar(nomorKartuPelajar);
    }

    public String getNomorKartuPelajar() {
        return nomorKartuPelajar;
    }

    /**
     * @param nomorKartuPelajar nomor kartu; kosong berarti belum diisi
     */
    public final void setNomorKartuPelajar(String nomorKartuPelajar) {
        if (nomorKartuPelajar == null || nomorKartuPelajar.trim().isEmpty()) {
            this.nomorKartuPelajar = KARTU_BELUM_DIISI;
        } else {
            this.nomorKartuPelajar = nomorKartuPelajar.trim();
        }
    }

    /** Diskon khusus pelajar 20%. */
    @Override
    public double hitungTotalBayar(int jumlahBulan) {
        return super.hitungTotalBayar(jumlahBulan) * FAKTOR_DISKON_PELAJAR;
    }

    @Override
    public String getJenis() {
        return TipeMember.PELAJAR;
    }

    @Override
    public String getKeterangan() {
        return "Kartu Pelajar: " + nomorKartuPelajar;
    }

    @Override
    public String getAturanFasilitas() {
        return "[Aturan]: " + ATURAN;
    }
}
