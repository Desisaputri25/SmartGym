package smartgym.model;

import java.io.Serializable;

/** Ruang latihan pada sebuah cabang SmartGym. */
public class RuangLatihan implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String namaRuang;
    private final int kapasitas;

    /**
     * @param namaRuang nama ruang latihan
     * @param kapasitas kapasitas maksimum (orang)
     */
    public RuangLatihan(String namaRuang, int kapasitas) {
        this.namaRuang = namaRuang;
        this.kapasitas = kapasitas;
    }

    /**
     * @return ringkasan ruang, misalnya "[Area Fitness Utama] | Kapasitas: 40 orang"
     */
    public String getInfo() {
        return "[" + namaRuang + "] | Kapasitas: " + kapasitas + " orang";
    }
}
