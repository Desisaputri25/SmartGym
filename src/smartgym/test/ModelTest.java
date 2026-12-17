package smartgym.test;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import smartgym.model.AnggotaTidakDitemukanException;
import smartgym.model.Autentikasi;
import smartgym.model.EntriLog;
import smartgym.model.MemberGym;
import smartgym.model.MemberPelajar;
import smartgym.model.MemberReguler;
import smartgym.model.MemberVIP;
import smartgym.model.PusatSmartGym;
import smartgym.model.StaffGym;
import smartgym.model.TransaksiLayanan;

public class ModelTest {

    private static final double TOLERANSI = 0.0001;
    private static final String CABANG = "SmartGym Uji";

    private interface Skenario {
        void jalankan() throws Exception;
    }

    private static int lulus = 0;
    private static int gagal = 0;

    public static void main(String[] args) {
        if (!ModelTest.class.desiredAssertionStatus()) {
            System.err.println("Assertion nonaktif. Jalankan dengan opsi VM: -ea");
            System.exit(2);
        }
        System.out.println("=== MENJALANKAN UNIT & INTEGRATION TEST SMARTGYM ===");

        uji("TC-01 (Positive) Pembuatan tiga tipe member valid", ModelTest::tc01MemberValid);
        uji("TC-02 (Positive) Diskon VIP dan Pelajar pada total bayar", ModelTest::tc02Diskon);
        uji("TC-03 (Negative) ID, nama, biaya, dan No Loker tidak valid ditolak", ModelTest::tc03DataTidakValid);
        uji("TC-04 (Negative) ID kembar ditolak dan member tak ditemukan", ModelTest::tc04KembarDanTakDitemukan);
        uji("TC-05 (Encapsulation) Koleksi read-only (UnsupportedOperationException)", ModelTest::tc05Enkapsulasi);
        uji("TC-06 (Integration) Simpan lalu muat ulang dari berkas .dat", ModelTest::tc06SimpanMuat);
        uji("TC-07 (Integration) Berkas .dat rusak diteruskan sebagai IOException", ModelTest::tc07BerkasRusak);
        uji("TC-08 (Integration) Catat dan baca log transaksi (.txt)", ModelTest::tc08Log);
        uji("TC-09 (Positive/Negative) Login petugas", ModelTest::tc09Login);

        System.out.println("-----------------------------------------------");
        System.out.println("Hasil: " + lulus + " lulus, " + gagal + " gagal");
        if (gagal > 0) {
            System.exit(1);
        }
    }

    private static void uji(String nama, Skenario skenario) {
        try {
            skenario.jalankan();
            lulus++;
            System.out.println("[PASS] " + nama);
        } catch (Throwable t) {
            gagal++;
            System.out.println("[FAIL] " + nama + " -> " + t);
        }
    }

    // skenario
    private static void tc01MemberValid() {
        MemberReguler reguler = new MemberReguler("MG-09", "Andi", 200000, 12);
        MemberVIP vip = new MemberVIP("MG-10", "Bunga", 500000, "Coach Rafli");
        MemberPelajar pelajar = new MemberPelajar("MG-11", "Citra", 150000, "KTP-511");

        assert reguler.getIdMember().equals("MG-09");
        assert reguler.getNoLoker() == 12;
        assert reguler.getKeterangan().equals("No Loker: 12");
        assert vip.getNamaTrainer().equals("Coach Rafli");
        assert pelajar.getNomorKartuPelajar().equals("KTP-511");
        assert new MemberVIP("MG-12", "Dedi", 500000, "").getNamaTrainer()
                .equals(MemberVIP.TRAINER_BELUM_DITENTUKAN);
        assert new MemberPelajar("MG-13", "Eka", 150000, " ").getNomorKartuPelajar()
                .equals(MemberPelajar.KARTU_BELUM_DIISI);
    }

    private static void tc02Diskon() {
        MemberReguler reguler = new MemberReguler("MG-09", "Andi", 200000, 12);
        MemberVIP vip = new MemberVIP("MG-10", "Bunga", 500000, "Coach Rafli");
        MemberPelajar pelajar = new MemberPelajar("MG-11", "Citra", 150000, "KTP-511");

        assert Math.abs(reguler.hitungTotalBayar(3) - 600000) < TOLERANSI;
        assert Math.abs(vip.hitungTotalBayar(6) - 3000000) < TOLERANSI;      // belum diskon
        assert Math.abs(vip.hitungTotalBayar(12) - 5100000) < TOLERANSI;     // diskon 15%
        assert Math.abs(pelajar.hitungTotalBayar(2) - 240000) < TOLERANSI;   // diskon 20%
    }

    private static void tc03DataTidakValid() {
        assert melempar(() -> new MemberReguler("abc", "Tes", 200000, 1));
        assert melempar(() -> new MemberReguler("MG-9", "Tes", 200000, 1));
        assert melempar(() -> new MemberReguler("MG-1234", "Tes", 200000, 1));
        assert melempar(() -> new MemberReguler(null, "Tes", 200000, 1));
        assert melempar(() -> new MemberReguler("MG-09", "  ", 200000, 1));
        assert melempar(() -> new MemberReguler("MG-09", "Tes", 0, 1));
        assert melempar(() -> new MemberReguler("MG-09", "Tes", -5, 1));
        assert melempar(() -> new MemberReguler("MG-09", "Tes", Double.NaN, 1));
        assert melempar(() -> new MemberReguler("MG-09", "Tes", Double.POSITIVE_INFINITY, 1));
        assert melempar(() -> new MemberReguler("MG-09", "Tes", 200000, 0));
        assert melempar(() -> new StaffGym("", "Budi", "Pelatih"));
    }

    private static void tc04KembarDanTakDitemukan() throws Exception {
        PusatSmartGym pusat = new PusatSmartGym(CABANG, fileSementara("kembar"));
        pusat.tambahMember(new MemberReguler("MG-09", "Andi", 200000, 12));

        assert pusat.isIdTerpakai("MG-09");
        assert pusat.isIdTerpakai("mg-09");
        assert !pusat.isIdTerpakai("MG-99");
        assert melempar(() -> pusat.tambahMember(new MemberVIP("MG-09", "Lain", 500000, "")));
        assert pusat.getJumlahMember() == 1;

        assert pusat.cariBerdasarkanNama("andi").size() == 1;
        boolean dilempar = false;
        try {
            pusat.cariBerdasarkanNama("Tidak Ada");
        } catch (AnggotaTidakDitemukanException ex) {
            dilempar = true;
        }
        assert dilempar;

        assert pusat.cariBerdasarkanBiaya(100000).isEmpty();
        assert pusat.cariBerdasarkanBiaya(200000).size() == 1;
    }

    private static void tc05Enkapsulasi() {
        PusatSmartGym pusat = new PusatSmartGym(CABANG, fileSementara("enkapsulasi"));
        pusat.tambahMember(new MemberReguler("MG-09", "Andi", 200000, 12));
        pusat.tambahStaff(new StaffGym("ST-01", "Budi", "Pelatih"));

        boolean daftarMemberTerkunci = false;
        try {
            pusat.getDaftarMember().add(new MemberReguler("MG-10", "Curang", 100000, 1));
        } catch (UnsupportedOperationException ex) {
            daftarMemberTerkunci = true;
        }
        assert daftarMemberTerkunci;

        boolean dataStaffTerkunci = false;
        try {
            pusat.getDataStaff().clear();
        } catch (UnsupportedOperationException ex) {
            dataStaffTerkunci = true;
        }
        assert dataStaffTerkunci;
        assert pusat.getJumlahMember() == 1;
    }

    private static void tc06SimpanMuat() throws Exception {
        String berkas = fileSementara("simpanmuat");
        PusatSmartGym asal = new PusatSmartGym(CABANG, berkas);
        asal.tambahMember(new MemberReguler("MG-09", "Andi", 200000, 12));
        asal.tambahMember(new MemberVIP("MG-10", "Bunga", 500000, "Coach Rafli"));
        asal.tambahMember(new MemberPelajar("MG-11", "Citra", 150000, "KTP-511"));
        asal.tambahStaff(new StaffGym("ST-01", "Budi", "Pelatih"));
        asal.simpanDataKeFile();

        PusatSmartGym salinan = new PusatSmartGym(CABANG, berkas);
        assert salinan.muatDataDariFile();
        assert salinan.getJumlahMember() == 3;
        assert salinan.getDaftarMember().get(1) instanceof MemberVIP;
        assert salinan.getDaftarMember().get(1).getNama().equals("Bunga");
        assert salinan.getStaff("ST-01").getNama().equals("Budi");

        PusatSmartGym kosong = new PusatSmartGym(CABANG, fileSementara("tidakada") + ".tidakada");
        assert !kosong.muatDataDariFile();
        assert kosong.getJumlahMember() == 0;
    }

    private static void tc07BerkasRusak() throws Exception {
        String berkas = fileSementara("rusak");
        try (FileOutputStream keluar = new FileOutputStream(berkas)) {
            keluar.write("ini bukan objek serialisasi".getBytes());
        }
        PusatSmartGym pusat = new PusatSmartGym(CABANG, berkas);
        pusat.tambahMember(new MemberReguler("MG-09", "Andi", 200000, 12));

        boolean diteruskan = false;
        try {
            pusat.muatDataDariFile();
        } catch (IOException | ClassNotFoundException ex) {
            diteruskan = true;
        }
        assert diteruskan;
        assert pusat.getJumlahMember() == 1;   
    }

    private static void tc08Log() throws Exception {
        String berkas = fileSementara("log");
        new File(berkas).delete();
        assert TransaksiLayanan.bacaLog(berkas).isEmpty();  

        StaffGym staff = new StaffGym("ST-01", "Budi", "Pelatih");
        MemberGym member = new MemberReguler("MG-09", "Andi", 200000, 12);
        TransaksiLayanan.catat(staff, member, "Sewa Loker", berkas);
        TransaksiLayanan.catat(staff, member, "Sesi Yoga", berkas);

        List<String> baris = TransaksiLayanan.bacaLog(berkas);
        assert baris.size() == 2;
        EntriLog entri = EntriLog.dariBaris(baris.get(0)).orElse(null);
        assert entri != null;
        assert entri.getStaff().equals("Budi (ST-01)");
        assert entri.getMember().equals("Andi (MG-09)");
        assert entri.getLayanan().equals("Sewa Loker");
        assert !EntriLog.dariBaris("baris bebas tanpa format").isPresent();
        assert melempar(() -> TransaksiLayanan.catat(staff, member, "  ", berkas));
    }

    private static void tc09Login() {
        assert Autentikasi.cocok("admin", "25122006");
        assert Autentikasi.cocok("  admin ", "25122006");
        assert !Autentikasi.cocok("admin", "salah");
        assert !Autentikasi.cocok("budi", "25122006");
        assert !Autentikasi.cocok(null, null);
    }

    /** @return true jika {@code aksi} melempar IllegalArgumentException */
    private static boolean melempar(Skenario aksi) {
        try {
            aksi.jalankan();
            return false;
        } catch (IllegalArgumentException ex) {
            return true;
        } catch (Exception ex) {
            return false; 
        }
    }
    
    private static String fileSementara(String awalan) {
        try {
            File f = Files.createTempFile("smartgym_" + awalan + "_", ".tmp").toFile();
            f.deleteOnExit();
            return f.getAbsolutePath();
        } catch (IOException ex) {
            throw new IllegalStateException("Gagal membuat berkas sementara: " + ex.getMessage(), ex);
        }
    }
}
