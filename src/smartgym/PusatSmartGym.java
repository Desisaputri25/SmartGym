package smartgym;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.Scanner;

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
        if (daftarMember.isEmpty()) {
            System.out.println("Belum ada data member.");
            return;
        }

        NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        String garis = "============================================== DAFTAR MEMBER SMARTGYM ==============================================";
        String penutup = "--------------------------------------------------------------------------------------------------------------------";

        System.out.println("\n" + garis);
        for (int i = 0; i < daftarMember.size(); i++) {
            MemberGym m = daftarMember.get(i);
            String jenis = "[Member]";
            String keterangan = "-";

            if (m instanceof MemberReguler) {
                jenis = "[Member Reguler]";
                keterangan = "No Loker: " + ((MemberReguler) m).getNoLoker();
            } else if (m instanceof MemberVIP) {
                jenis = "[Member VIP]";
                keterangan = "Trainer: " + ((MemberVIP) m).getNamaTrainer();
            } else if (m instanceof MemberPelajar) {
                jenis = "[Member Pelajar]";
                keterangan = "No Kartu Pelajar: " + ((MemberPelajar) m).getNomorKartuPelajar();
            }

            String biayaFormatted = formatRupiah.format(m.getBiayaBulanan());

            System.out.printf("%d. %-16s ID: %-5s | Nama: %-20s | Biaya/Bulan: %-15s | %s%n",
                    (i + 1), jenis, m.getIdMember(), m.getNama(), biayaFormatted, keterangan);
        }
        System.out.println(penutup);
    }

    public void cariMember(String nama) throws AnggotaTidakDitemukanException {
        boolean ketemu = false;
        for (MemberGym m : daftarMember) {
            if (m.getNama().equalsIgnoreCase(nama)) {
                m.tampilkanInfo();
                System.out.println();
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
                System.out.println();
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
            dataStaff.get(id).tampilkanInfoStaff();
        } else {
            System.out.println("Staff tidak ditemukan.");
        }
    }

    public void lihatSemuaStaff() {
        for (StaffGym s : dataStaff.values()) {
            s.tampilkanInfoStaff();
        }
    }

    public void simpanDataKeFile() {
        try {
            FileOutputStream fileKeluar = new FileOutputStream("data_smartgym.dat");
            ObjectOutputStream mesinPembeku = new ObjectOutputStream(fileKeluar);

            mesinPembeku.writeObject(this.daftarMember);
            mesinPembeku.writeObject(this.dataStaff);

            mesinPembeku.close();
            fileKeluar.close();
            System.out.println("Seluruh data SmartGym berhasil disimpan ke data_smartgym.dat");
        } catch (Exception e) {
            System.out.println("Gagal menyimpan data: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public void muatDataDariFile() {
        try {
            File cekFile = new File("data_smartgym.dat");
            if (!cekFile.exists()) {
                System.out.println("File data_smartgym.dat belum ada, mulai dengan data awal.");
                return;
            }

            FileInputStream fileMasuk = new FileInputStream(cekFile);
            ObjectInputStream mesinPembangkit = new ObjectInputStream(fileMasuk);

            this.daftarMember = (ArrayList<MemberGym>) mesinPembangkit.readObject();
            this.dataStaff = (HashMap<String, StaffGym>) mesinPembangkit.readObject();
            MemberGym.totalMember = this.daftarMember.size();

            mesinPembangkit.close();
            fileMasuk.close();
            System.out.println("Data SmartGym berhasil dimuat ulang dari data_smartgym.dat");
        } catch (Exception e) {
            System.out.println("Gagal memuat data: " + e.getMessage());
        }
    }
    
    public void bacaLogTransaksi() {
        System.out.println("\n--- Riwayat Log Transaksi SmartGym ---");
        try {
            File fileLog = new File("log_transaksi_gym.txt");
            if (!fileLog.exists()) {
                System.out.println("Belum ada log transaksi tersimpan.");
                return;
            }

            Scanner mesinBaca = new Scanner(fileLog);
            while (mesinBaca.hasNextLine()) {
                System.out.println(mesinBaca.nextLine());
            }
            mesinBaca.close();
        } catch (FileNotFoundException e) {
            System.out.println("Gagal membuka file log: " + e.getMessage());
        }
    }
}