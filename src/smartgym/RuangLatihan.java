package smartgym;

import java.io.Serializable;

public class RuangLatihan implements Serializable {
    private static final long serialVersionUID = 1L;
    private String namaRuang;
    private int kapasitas;

    public RuangLatihan(String namaRuang, int kapasitas) {
        this.namaRuang = namaRuang;
        this.kapasitas = kapasitas;
    }
    
    public void infoRuang() {
        System.out.println("[" + namaRuang + "] | Kapasitas: " + kapasitas + " orang");
    }
}