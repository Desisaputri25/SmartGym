package smartgym;

public class RuangLatihan {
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