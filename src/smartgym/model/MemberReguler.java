package smartgym.model;

/** Member reguler: memakai loker harian bernomor. */
public class MemberReguler extends MemberGym implements DapatLocker {

    private static final long serialVersionUID = 2L;
    public static final String PESAN_NO_LOKER = "No Loker harus berupa angka lebih dari 0.";
    private static final String ATURAN =
            "Akses area fitness umum & kunci loker harian wajib dikembalikan.";

    private int noLoker;

    /**
     * @param idMember     ID member
     * @param nama         nama member
     * @param biayaBulanan biaya per bulan
     * @param noLoker      nomor loker, harus lebih dari 0
     * @throws IllegalArgumentException jika ada aturan domain yang dilanggar
     */
    public MemberReguler(String idMember, String nama, double biayaBulanan, int noLoker) {
        super(idMember, nama, biayaBulanan);
        validasiNoLoker(noLoker);
        this.noLoker = noLoker;
    }

    /**
     * @param noLoker nomor loker yang diperiksa
     * @throws IllegalArgumentException jika nomor tidak lebih dari 0
     */
    public static void validasiNoLoker(int noLoker) {
        if (noLoker <= 0) {
            throw new IllegalArgumentException(PESAN_NO_LOKER);
        }
    }

    public int getNoLoker() {
        return noLoker;
    }

    /**
     * @param noLoker nomor loker baru
     * @throws IllegalArgumentException jika nomor tidak lebih dari 0
     */
    public void setNoLoker(int noLoker) {
        validasiNoLoker(noLoker);
        this.noLoker = noLoker;
    }

    @Override
    public String getJenis() {
        return TipeMember.REGULER;
    }

    @Override
    public String getKeterangan() {
        return "No Loker: " + noLoker;
    }

    @Override
    public String getAturanFasilitas() {
        return "[Aturan]: " + ATURAN;
    }

    @Override
    public String klaimLocker() {
        return "[Aksi Locker]: Loker Nomor " + noLoker + " berhasil diklaim & dikunci.";
    }
}
