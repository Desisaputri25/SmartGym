package smartgym;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.InputMismatchException;
import java.util.Scanner;

public class SmartGym {

    // Method dengan 'throws' Custom Exception untuk pencarian member
    public static void cariMember(String nama, ArrayList<MemberGym> daftar) throws AnggotaTidakDitemukanException {
        System.out.println("\n--- Hasil Pencarian Nama: " + nama + " ---");
        boolean ditemukan = false;
        
        for (int i = 0; i < daftar.size(); i++) {
            if (daftar.get(i).getNama().equalsIgnoreCase(nama)) {
                daftar.get(i).tampilkanInfo();
                ditemukan = true;
            }
        }
        
        if (!ditemukan) {
            throw new AnggotaTidakDitemukanException("Peringatan: Member dengan nama \"" + nama + "\" tidak terdaftar di sistem.");
        }
    }

    // Method Overloading: Mencari berdasarkan Maksimal Biaya Bulanan menggunakan ArrayList
    public static void cariMember(double maxBiaya, ArrayList<MemberGym> daftar) throws AnggotaTidakDitemukanException {
        System.out.printf("\n------------------------------------ Hasil Pencarian Biaya <= Rp %,.2f ------------------------------------\n", maxBiaya);
        boolean ditemukan = false;
        
        for (MemberGym m : daftar) {
            if (m.getBiayaBulanan() <= maxBiaya) {
                m.tampilkanInfo();
                ditemukan = true;
            }
        }
        
        if (!ditemukan) {
            throw new AnggotaTidakDitemukanException("Peringatan: Tidak ada member yang sesuai dengan batas biaya tersebut.");
        }
    }
    
    // Method dengan parameter Superclass untuk mengeksekusi Dynamic Binding
    public static void simulasiLatihan(MemberGym member) {
        System.out.println("\n========================================== SIMULASI FASILITAS LATIHAN ==========================================");
        System.out.println("Memproses fasilitas untuk member berikut:");
       
        member.tampilkanInfo(); 
        member.cetakAturanFasilitas();
        
        if (member instanceof DapatLocker) {
            DapatLocker itemLocker = (DapatLocker) member;
            itemLocker.klaimLocker();
        }
        
        if (member instanceof DapatPersonalTrainer) {
            DapatPersonalTrainer itemTrainer = (DapatPersonalTrainer) member;
            itemTrainer.jadwalkanTrainer();
        }
        
        System.out.println("Status Fasilitas: Berhasil diaktifkan untuk sesi latihan hari ini.");
        System.out.println("================================================================================================================");
    }
    
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        // COLLECTION FRAMEWORK: ArrayList untuk menggantikan Array statis
        ArrayList<MemberGym> daftarMember = new ArrayList<>();
        
        // COLLECTION FRAMEWORK: HashMap untuk menyimpan Data Anggota 
        HashMap<String, String> dataAnggotaMap = new HashMap<>();

        // Inisialisasi Data Awal Menggunakan ArrayList
        daftarMember.add(new MemberReguler("MG-01", "Desi Saputri", 200000, 101));
        daftarMember.add(new MemberReguler("MG-02", "Suci Widia Ningsih", 200000, 102));
        daftarMember.add(new MemberVIP("MG-03", "Ayu Wardani", 500000, "Coach Rafli"));
        daftarMember.add(new MemberVIP("MG-04", "Muhammad Ramadani", 500000, "Coach Miftah"));
        daftarMember.add(new MemberPelajar("MG-05", "Rian Pratama", 150000, "KP-001"));

        // Inisialisasi Data Awal HashMap
        dataAnggotaMap.put("STF-001", "Ikhe Efilianti (Admin Utama)");
        dataAnggotaMap.put("STF-002", "Yana Aprita (Resepsionis)");
        dataAnggotaMap.put("STF-003", "Novita Sari (Maintenance)");
        
        boolean isRunning = true;

        System.out.println("==================================================");
        System.out.println("          SELAMAT DATANG DI SMARTGYM              ");
        System.out.println("==================================================");

        while (isRunning) {
            System.out.println("\n---------------- MENU UTAMA ----------------");
            System.out.println("1. Tambah Member Baru");
            System.out.println("2. Lihat Daftar Member");
            System.out.println("3. Cari Member");
            System.out.println("4. Manajemen Staff/Anggota");
            System.out.println("5. Hitung Estimasi Pembayaran Member");
            System.out.println("6. Simulasi Fasilitas Latihan");
            System.out.println("7. Keluar");
            System.out.print("Pilih Menu (1-7): ");

            // Exception Handling untuk mengantisipasi input salah huruf / tipe data
            try {
                int pilihan = scanner.nextInt();
                scanner.nextLine(); 

                switch (pilihan) {
                    case 1 -> {
                        System.out.println("\n--- Pilih Tipe Member ---");
                        System.out.println("1. Member Reguler");
                        System.out.println("2. Member VIP");
                        System.out.println("3. Member Pelajar/Mahasiswa");
                        System.out.print("Pilihan (1-3): ");
                        int tipe = scanner.nextInt();
                        scanner.nextLine();

                        System.out.print("Masukkan ID Member : ");
                        String id = scanner.nextLine();
                        System.out.print("Masukkan Nama Member: ");
                        String nama = scanner.nextLine();
                        System.out.print("Masukkan Biaya Bulanan: ");
                        double biaya = scanner.nextDouble();
                        scanner.nextLine();

                        if (tipe == 1) {
                            System.out.print("Masukkan Nomor Loker: ");
                            int loker = scanner.nextInt();
                            scanner.nextLine();
                            daftarMember.add(new MemberReguler(id, nama, biaya, loker));
                        } else if (tipe == 2) {
                            System.out.print("Masukkan Nama Personal Trainer: ");
                            String trainer = scanner.nextLine();
                            daftarMember.add(new MemberVIP(id, nama, biaya, trainer));
                        } else if (tipe == 3) {
                            System.out.print("Masukkan Nomor Kartu Pelajar: ");
                            String nomorKartu = scanner.nextLine();
                            daftarMember.add(new MemberPelajar(id, nama, biaya, nomorKartu));
                        } else {
                            System.out.println("Pilihan tipe member tidak valid!");
                            break;
                        }
                        System.out.println("Sukses: Data member berhasil ditambahkan! (Total: " + daftarMember.size() + ")");
                    }
                    
                    case 2 -> {
                        System.out.println("\n================================================ DAFTAR MEMBER SMARTGYM ===============================================");
                        if (daftarMember.isEmpty()) {
                            System.out.println("Belum ada data member.");
                        } else {
                            for (int i = 0; i < daftarMember.size(); i++) {
                                System.out.print((i + 1) + ". ");
                                daftarMember.get(i).tampilkanInfo();
                            }
                            System.out.println("----------------------------------------------------------------------------------------------------------------------");
                            System.out.println("Total Member Terdaftar: " + MemberGym.totalMember);
                            System.out.println("Total Ukuran saat ini: " + daftarMember.size() + " data");
                        }
                        System.out.print("\nTekan Enter untuk melanjutkan...");
                        scanner.nextLine();
                    }
                    
                    case 3 -> {
                        System.out.println("\n--- Cari Member ---");
                        System.out.println("1. Cari Berdasarkan Nama");
                        System.out.println("2. Cari Berdasarkan Batas Maksimal Biaya");
                        System.out.print("Pilih Kriteria (1/2): ");
                        int kriteria = scanner.nextInt();
                        scanner.nextLine();

                        // Blok try-catch untuk menangkap Custom Exception
                        try {
                            if (kriteria == 1) {
                                System.out.print("Masukkan Nama Member: ");
                                String namaCari = scanner.nextLine();
                                cariMember(namaCari, daftarMember);
                            } else if (kriteria == 2) {
                                System.out.print("Masukkan Batas Biaya Bulanan Maksimal: ");
                                double maxBiaya = scanner.nextDouble();
                                scanner.nextLine();
                                cariMember(maxBiaya, daftarMember);
                            } else {
                                System.out.println("Pilihan kriteria pencarian tidak valid.");
                            }
                        } catch (AnggotaTidakDitemukanException e) {
                            System.out.println("[MENANGKAP CUSTOM EXCEPTION] " + e.getMessage());
                        } finally {
                            System.out.println("Sesi pencarian member selesai dieksekusi.");
                        }

                        System.out.print("\nTekan Enter untuk melanjutkan...");
                        scanner.nextLine();
                    }
                    
                    case 4 -> {
                        System.out.println("\n--- Kelola Staff & Anggota  ---");
                        System.out.println("1. Tambah Staff Baru ");
                        System.out.println("2. Cari Staff via ID / Kode ");
                        System.out.println("3. Tampilkan Semua Staff ");
                        System.out.print("Pilih Menu (1-3): ");
                        int menuMap = scanner.nextInt();
                        scanner.nextLine();

                        if (menuMap == 1) {
                            System.out.print("Masukkan Kode ID Staff : ");
                            String keyId = scanner.nextLine();
                            System.out.print("Masukkan Nama & Jabatan Staff : ");
                            String valNama = scanner.nextLine();
                            
                            dataAnggotaMap.put(keyId, valNama);
                            System.out.println("Sukses! Data staff berhasil ditambahkan.");
                        } else if (menuMap == 2) {
                            System.out.print("Masukkan ID Staff yang dicari: ");
                            String cariId = scanner.nextLine();
                            
                            if (dataAnggotaMap.containsKey(cariId)) {
                                System.out.println("Ditemukan! Detail Staff: " + dataAnggotaMap.get(cariId));
                            } else {
                                System.out.println("Staff dengan ID tersebut tidak terdaftar.");
                            }
                        } else if (menuMap == 3) {
                            System.out.println("Total Staff Terdaftar : " + dataAnggotaMap.size());
                            for (String key : dataAnggotaMap.keySet()) {
                                System.out.println("- ID Key: " + key + " | Keterangan: " + dataAnggotaMap.get(key));
                            }
                        } else {
                            System.out.println("Pilihan menu tidak valid.");
                        }
                        
                        System.out.print("\nTekan Enter untuk melanjutkan...");
                        scanner.nextLine();
                    }
                    
                    case 5 -> {
                        System.out.println("\n--- Hitung Estimasi Pembayaran Member ---");
                        System.out.print("Masukkan Nomor Urut Member (1-" + daftarMember.size() + "): ");
                        int idx = scanner.nextInt() - 1;
                        scanner.nextLine();
                        
                        if (idx >= 0 && idx < daftarMember.size()) {
                            System.out.print("Masukkan Durasi Berlangganan (Bulan): ");
                            int bulan = scanner.nextInt();
                            scanner.nextLine();

                            if (bulan > 0) {
                                double total = daftarMember.get(idx).hitungTotalBayar(bulan);
                                System.out.printf("Total Biaya Member %s selama %d bulan: Rp %,.2f\n", 
                                        daftarMember.get(idx).getNama(), bulan, total);
                            } else {
                                System.out.println("[Peringatan] Durasi berlangganan harus lebih dari 0 bulan!");
                            }
                        } else {
                            System.out.println("Nomor urut member tidak valid.");
                        }
                        System.out.print("\nTekan Enter untuk melanjutkan...");
                        scanner.nextLine(); 
                    }
                    
                    case 6 -> {
                        System.out.println("\n--- Simulasi Fasilitas Latihan ---");
                        System.out.print("Masukkan Nomor Urut Member (1-" + daftarMember.size() + "): ");
                        int idx = scanner.nextInt() - 1;
                        scanner.nextLine();
                        
                        if (idx >= 0 && idx < daftarMember.size()) {
                            simulasiLatihan(daftarMember.get(idx));
                        } else {
                            System.out.println("Nomor urut member tidak valid.");
                        }
                        System.out.print("\nTekan Enter untuk melanjutkan...");
                        scanner.nextLine();
                    }
                    
                    case 7 -> {
                        isRunning = false;
                        System.out.println("\nTerima kasih telah menggunakan layanan SmartGym!");
                    }
                    
                    default -> System.out.println("Pilihan menu tidak valid. Silakan coba lagi.");
                }
                
            } catch (InputMismatchException e) {
                // Menangkap kesalahan tipe data input dari Scanner (contohnya itu user memasukkan huruf saat diminta angka)
                System.out.println("\n[TERJADI KESALAHAN INPUT] Input harus berupa angka yang valid!");
                scanner.nextLine(); 
                System.out.print("\nTekan Enter untuk melanjutkan...");
                scanner.nextLine();
            }
        }
        scanner.close();
    }
}