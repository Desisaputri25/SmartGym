package smartgym.model;

import java.util.Optional;

public final class EntriLog {

    private static final String PEMISAH = " | ";
    private static final String AWALAN_STAFF = "Staff: ";
    private static final String AWALAN_MEMBER = "Member: ";
    private static final String AWALAN_LAYANAN = "Layanan: ";

    private final String staff;
    private final String member;
    private final String layanan;

    private EntriLog(String staff, String member, String layanan) {
        this.staff = staff;
        this.member = member;
        this.layanan = layanan;
    }

    /**
     * Membuat baris log dengan format baku.
     *
     * @param staff   teks staff, misalnya "Budi (ST-01)"
     * @param member  teks member, misalnya "Andi (MG-09)"
     * @param layanan jenis layanan
     * @return baris log tanpa karakter akhir baris
     */
    public static String susunBaris(String staff, String member, String layanan) {
        return AWALAN_STAFF + staff + PEMISAH + AWALAN_MEMBER + member + PEMISAH + AWALAN_LAYANAN + layanan;
    }

    /**
     * Memecah satu baris log.
     *
     * @param baris baris teks dari berkas log
     * @return entri log, atau kosong jika format baris tidak dikenali
     */
    public static Optional<EntriLog> dariBaris(String baris) {
        String[] bagian = baris.split(" \\| ");
        if (bagian.length == 3
                && bagian[0].startsWith(AWALAN_STAFF)
                && bagian[1].startsWith(AWALAN_MEMBER)
                && bagian[2].startsWith(AWALAN_LAYANAN)) {
            return Optional.of(new EntriLog(
                    bagian[0].substring(AWALAN_STAFF.length()),
                    bagian[1].substring(AWALAN_MEMBER.length()),
                    bagian[2].substring(AWALAN_LAYANAN.length())));
        }
        return Optional.empty();
    }

    public String getStaff() {
        return staff;
    }

    public String getMember() {
        return member;
    }

    public String getLayanan() {
        return layanan;
    }
}
