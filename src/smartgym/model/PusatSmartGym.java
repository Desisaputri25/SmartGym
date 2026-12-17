package smartgym.model;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PusatSmartGym {
    public static final String FILE_DATA = "data_smartgym.dat";
    private static final String NAMA_RUANG_UTAMA = "Area Fitness Utama";
    private static final int KAPASITAS_RUANG_UTAMA = 40;

    private final String namaCabang;
    private final RuangLatihan ruangUtama;
    private final String fileData;
    private ArrayList<MemberGym> daftarMember = new ArrayList<>();
    private HashMap<String, StaffGym> dataStaff = new HashMap<>();

    /**
     * @param namaCabang nama cabang SmartGym
     */
    public PusatSmartGym(String namaCabang) {
        this(namaCabang, FILE_DATA);
    }

    /**
     * @param namaCabang nama cabang SmartGym
     * @param fileData   lokasi berkas .dat (dipakai pengujian agar tidak menimpa data asli)
     */
    public PusatSmartGym(String namaCabang, String fileData) {
        this.namaCabang = namaCabang;
        this.fileData = fileData;
        this.ruangUtama = new RuangLatihan(NAMA_RUANG_UTAMA, KAPASITAS_RUANG_UTAMA);
    }

    /**
     * @return nama cabang beserta info ruang utama
     */
    public String getInfoCabang() {
        return namaCabang + " - " + ruangUtama.getInfo();
    }

    /**
     * Menambah member baru ke memori (belum ke berkas, panggil {@link #simpanDataKeFile()}).
     *
     * @param anggotaBaru member yang ditambahkan
     * @throws IllegalArgumentException jika member null atau ID sudah dipakai
     */
    public void tambahMember(MemberGym anggotaBaru) {
        if (anggotaBaru == null) {
            throw new IllegalArgumentException("Member tidak boleh null.");
        }
        if (isIdTerpakai(anggotaBaru.getIdMember())) {
            throw new IllegalArgumentException(
                    "ID Member \"" + anggotaBaru.getIdMember() + "\" sudah dipakai. Gunakan ID lain.");
        }
        daftarMember.add(anggotaBaru);
    }

    /**
     * @param id ID yang dicek (huruf besar/kecil diabaikan)
     * @return {@code true} jika sudah ada member dengan ID tersebut
     */
    public boolean isIdTerpakai(String id) {
        for (MemberGym m : daftarMember) {
            if (m.getIdMember().equalsIgnoreCase(id)) {
                return true;
            }
        }
        return false;
    }

    /**
     * @return daftar member yang tidak dapat diubah (read-only)
     */
    public List<MemberGym> getDaftarMember() {
        return Collections.unmodifiableList(daftarMember);
    }

    /**
     * @return jumlah member saat ini
     */
    public int getJumlahMember() {
        return daftarMember.size();
    }

    /**
     * @param nama nama yang dicari
     * @return daftar member yang namanya sama, tidak pernah kosong
     * @throws AnggotaTidakDitemukanException jika tidak ada member dengan nama itu
     */
    public List<MemberGym> cariBerdasarkanNama(String nama) throws AnggotaTidakDitemukanException {
        List<MemberGym> hasil = new ArrayList<>();
        for (MemberGym m : daftarMember) {
            if (m.getNama().equalsIgnoreCase(nama)) {
                hasil.add(m);
            }
        }
        if (hasil.isEmpty()) {
            throw new AnggotaTidakDitemukanException("Member \"" + nama + "\" tidak ditemukan.");
        }
        return hasil;
    }

    /**
     * Mencari member yang biaya bulanannya tidak melebihi batas.
     *
     * @param batasBiaya biaya maksimum per bulan
     * @return daftar member yang memenuhi; kosong jika tidak ada
     */
    public List<MemberGym> cariBerdasarkanBiaya(double batasBiaya) {
        List<MemberGym> hasil = new ArrayList<>();
        for (MemberGym m : daftarMember) {
            if (m.getBiayaBulanan() <= batasBiaya) {
                hasil.add(m);
            }
        }
        return hasil;
    }

    // staff
    /**
     * @param s staff yang ditambahkan; jika ID sudah ada, data lama diganti
     */
    public void tambahStaff(StaffGym s) {
        dataStaff.put(s.getIdStaff(), s);
    }

    /**
     * @param id ID staff
     * @return staff yang dicari, atau {@code null} jika tidak ada
     */
    public StaffGym getStaff(String id) {
        return dataStaff.get(id);
    }

    /**
     * @return seluruh staff, tidak dapat diubah (read-only)
     */
    public Collection<StaffGym> getDaftarStaff() {
        return Collections.unmodifiableCollection(dataStaff.values());
    }

    /**
     * @return peta staff berdasarkan ID, tidak dapat diubah (read-only)
     */
    public Map<String, StaffGym> getDataStaff() {
        return Collections.unmodifiableMap(dataStaff);
    }

    /**
     * @return {@code true} jika staff contoh ditambahkan
     */
    public boolean isiStaffContohJikaKosong() {
        if (!dataStaff.isEmpty()) {
            return false;
        }
        tambahStaff(new StaffGym("ST-01", "Rizky Pratama", "Instruktur"));
        tambahStaff(new StaffGym("ST-02", "Dewi Lestari", "Resepsionis"));
        tambahStaff(new StaffGym("ST-03", "Bagas Saputra", "Personal Trainer"));
        return true;
    }

    /**
     * Menyimpan seluruh member dan staff ke berkas .dat.
     *
     * @throws IOException jika berkas gagal ditulis
     */
    public void simpanDataKeFile() throws IOException {
        try (ObjectOutputStream keluar = new ObjectOutputStream(new FileOutputStream(fileData))) {
            keluar.writeObject(daftarMember);
            keluar.writeObject(dataStaff);
        }
    }

    /**
     * Memuat member dan staff dari berkas .dat. Jika gagal, data di memori tidak berubah.
     *
     * @return {@code true} jika berkas ada dan berhasil dimuat; {@code false} jika berkas belum ada
     * @throws IOException            jika berkas rusak atau gagal dibaca
     * @throws ClassNotFoundException jika berkas berisi class yang tidak dikenal
     *                                (misalnya berkas lama sebelum struktur paket MVC)
     */
    @SuppressWarnings("unchecked")
    public boolean muatDataDariFile() throws IOException, ClassNotFoundException {
        File berkas = new File(fileData);
        if (!berkas.exists()) {
            return false;
        }
        try (ObjectInputStream masuk = new ObjectInputStream(new FileInputStream(berkas))) {
            ArrayList<MemberGym> memberDimuat = (ArrayList<MemberGym>) masuk.readObject();
            HashMap<String, StaffGym> staffDimuat = (HashMap<String, StaffGym>) masuk.readObject();
            this.daftarMember = memberDimuat;
            this.dataStaff = staffDimuat;
        }
        return true;
    }

    /**
     * @return lokasi berkas cadangan, atau {@code null} jika berkas data tidak ada
     * @throws IOException jika berkas gagal dipindahkan
     */
    public String cadangkanBerkasData() throws IOException {
        Path asal = new File(fileData).toPath();
        if (!Files.exists(asal)) {
            return null;
        }
        Path cadangan = new File(fileData + ".bak").toPath();
        Files.move(asal, cadangan, StandardCopyOption.REPLACE_EXISTING);
        return cadangan.toString();
    }
}
