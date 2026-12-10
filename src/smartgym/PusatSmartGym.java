package smartgym;

import java.util.ArrayList;
import java.util.HashMap;

public class PusatSmartGym {
    private String namaCabang;
    private RuangLatihan ruangUtama;
    public ArrayList<MemberGym> daftarMember;
    public HashMap<String, StaffGym> dataStaff;

    public PusatSmartGym(String namaCabang) {
        this.namaCabang = namaCabang;
        this.ruangUtama = new RuangLatihan("Area Fitness Utama", 40);
        this.daftarMember = new ArrayList<>();
        this.dataStaff = new HashMap<>();
    }

    public void bukaCabang() {
        System.out.println("\n*** " + namaCabang + " ***");
        ruangUtama.infoRuang();
    }

    public void tambahMember(MemberGym m) {
        daftarMember.add(m);
    }

    public void lihatSemuaMember() {
        for (int i = 0; i < daftarMember.size(); i++) {
            System.out.print((i + 1) + ". ");
            daftarMember.get(i).tampilkanInfo();
        }
    }

    public void cariMember(String nama) throws AnggotaTidakDitemukanException {
        boolean ketemu = false;
        for (MemberGym m : daftarMember) {
            if (m.getNama().equalsIgnoreCase(nama)) {
                m.tampilkanInfo();
                ketemu = true;
            }
        }
        if (!ketemu) {
            throw new AnggotaTidakDitemukanException("Member \"" + nama + "\" tidak ditemukan.");
        }
    }

    public void cariMember(double maxBiaya) throws AnggotaTidakDitemukanException {
        boolean ketemu = false;
        for (MemberGym m : daftarMember) {
            if (m.getBiayaBulanan() <= maxBiaya) {
                m.tampilkanInfo();
                ketemu = true;
            }
        }
        if (!ketemu) {
            throw new AnggotaTidakDitemukanException("Tidak ada member dengan biaya <= " + maxBiaya);
        }
    }

    public void tambahStaff(StaffGym s) {
        dataStaff.put(s.getIdStaff(), s);
    }

    public void cariStaff(String id) {
        if (dataStaff.containsKey(id)) {
            dataStaff.get(id).infoStaff();
        } else {
            System.out.println("Staff tidak ditemukan.");
        }
    }

    public void lihatSemuaStaff() {
        for (StaffGym s : dataStaff.values()) {
            s.infoStaff();
        }
    }
}