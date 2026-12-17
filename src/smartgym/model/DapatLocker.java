package smartgym.model;

/** Kemampuan member untuk memakai loker. */
public interface DapatLocker {

    /**
     * Mengklaim loker milik member.
     *
     * @return pesan hasil klaim loker
     */
    String klaimLocker();
}