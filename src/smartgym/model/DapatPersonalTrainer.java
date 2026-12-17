package smartgym.model;

/** Kemampuan member untuk menjadwalkan sesi personal trainer. */
public interface DapatPersonalTrainer {

    /**
     * Menjadwalkan sesi latihan bersama trainer.
     *
     * @return pesan hasil penjadwalan
     */
    String jadwalkanTrainer();
}
