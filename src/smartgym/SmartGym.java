package smartgym;

import java.io.File;
import java.util.InputMismatchException;
import java.util.Scanner;

public class SmartGym {

    public static void simulasiLatihan(MemberGym member) {
        System.out.println("\n=== SIMULASI FASILITAS ===");
        member.tampilkanInfo();
        System.out.println();
        member.cetakAturanFasilitas();
        if (member instanceof DapatLocker) {
            ((DapatLocker) member).klaimLocker();
        }
        if (member instanceof DapatPersonalTrainer) {
            ((DapatPersonalTrainer) member).jadwalkanTrainer();
        }
    }
    
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String namaCabang = "SmartGym Unila";
        PusatSmartGym gym = new PusatSmartGym(namaCabang);
        gym.bukaCabang();

        File fileData = new File("data_smartgym.dat");
        if (fileData.exists()) {
            gym.muatDataDariFile();
        } else {
            gym.tambahMember(new MemberReguler("MG-01", "Desi Saputri", 200000, 101));
            gym.tambahMember(new MemberReguler("MG-02", "Suci Widia Ningsih", 200000, 102));
            gym.tambahMember(new MemberVIP("MG-03", "Ayu Wardani", 500000, "Coach Rafli"));
            gym.tambahMember(new MemberVIP("MG-04", "Muhammad Ramadani", 500000, "Coach Miftah"));
            gym.tambahMember(new MemberPelajar("MG-05", "Rian Pratama", 150000, "KTP-501"));

            gym.tambahStaff(new StaffGym("STF-001", "Ikhe Efilianti", "Resepsionis"));
            gym.tambahStaff(new StaffGym("STF-002", "Yana Aprita", "Admin"));
            gym.tambahStaff(new StaffGym("STF-003", "Novita Sari", "Kasir"));
        }

        int pilihan = -1;
        while (pilihan != 9) {
            System.out.println("\n--- MENU UTAMA ---");
            System.out.println("1. Tambah Member");
            System.out.println("2. Lihat Member");
            System.out.println("3. Cari Member");
            System.out.println("4. Kelola Staff");
            System.out.println("5. Hitung Bayar");
            System.out.println("6. Simulasi Fasilitas");
            System.out.println("7. Transaksi Layanan");
            System.out.println("8. Baca File Log Transaksi");
            System.out.println("9. Simpan & Keluar");
            System.out.print("Pilih (1-9): ");

            try {
                pilihan = scanner.nextInt();
                scanner.nextLine();
            } catch (InputMismatchException e) {
                System.out.println("Input harus berupa angka!");
                scanner.nextLine();
                continue;
            }

            switch (pilihan) {
                case 1 -> {
                    System.out.println("1. Reguler");
                    System.out.println("2. VIP");
                    System.out.println("3. Pelajar");
                    System.out.print("Pilih jenis: ");
                    int jenis = scanner.nextInt();
                    scanner.nextLine();

                    System.out.print("ID Member: ");
                    String id = scanner.nextLine();
                    System.out.print("Nama Member: ");
                    String nama = scanner.nextLine();
                    System.out.print("Biaya/Bulan: ");
                    double biaya = scanner.nextDouble();
                    scanner.nextLine();

                    if (jenis == 1) {
                        System.out.print("No Loker: ");
                        int loker = scanner.nextInt();
                        scanner.nextLine();
                        gym.tambahMember(new MemberReguler(id, nama, biaya, loker));
                    } else if (jenis == 2) {
                        System.out.print("Nama Trainer: ");
                        String trainer = scanner.nextLine();
                        gym.tambahMember(new MemberVIP(id, nama, biaya, trainer));
                    } else {
                        System.out.print("No Kartu Pelajar: ");
                        String kartu = scanner.nextLine();
                        gym.tambahMember(new MemberPelajar(id, nama, biaya, kartu));
                    }
                }
                case 2 -> gym.lihatSemuaMember();
                case 3 -> {
                    System.out.println("1. Nama");
                    System.out.println("2. Max Biaya");
                    System.out.print("Cari: ");
                    int mode = scanner.nextInt();
                    scanner.nextLine();

                    try {
                        if (mode == 1) {
                            System.out.print("Masukkan nama: ");
                            gym.cariMember(scanner.nextLine());
                        } else if (mode == 2) {
                            System.out.print("Masukkan batas maksimal biaya: ");
                            double maks = scanner.nextDouble();
                            scanner.nextLine();
                            gym.cariMember(maks);
                        } else {
                            System.out.println("Pilihan pencarian tidak valid.");
                        }
                    } catch (AnggotaTidakDitemukanException e) {
                        System.out.println(e.getMessage());
                    }
                }
                case 4 -> {
                    System.out.println("1. Tambah");
                    System.out.println("2. Cari");
                    System.out.println("3. Lihat Semua");
                    int pilStaff = scanner.nextInt();
                    scanner.nextLine();

                    if (pilStaff == 1) {
                        System.out.print("ID Staff: ");
                        String idStaff = scanner.nextLine();
                        System.out.print("Nama Staff: ");
                        String namaStaff = scanner.nextLine();
                        System.out.print("Jabatan Staff: ");
                        String jabatanStaff = scanner.nextLine();
                        gym.tambahStaff(new StaffGym(idStaff, namaStaff, jabatanStaff));
                    } else if (pilStaff == 2) {
                        System.out.print("Masukkan ID Staff: ");
                        gym.cariStaff(scanner.nextLine());
                    } else if (pilStaff == 3) {
                        gym.lihatSemuaStaff();
                    } else {
                        System.out.println("Pilihan staff tidak valid.");
                    }
                }
                case 5 -> {
                    gym.lihatSemuaMember();
                    System.out.print("Pilih nomor member: ");
                    int idx = scanner.nextInt() - 1;
                    scanner.nextLine();
                    if (idx >= 0 && idx < gym.daftarMember.size()) {
                        MemberGym m = gym.daftarMember.get(idx);
                        System.out.print("Masukkan jumlah bulan: ");
                        int bulan = scanner.nextInt();
                        scanner.nextLine();
                        System.out.println("Total bayar: Rp " + m.hitungTotalBayar(bulan));
                    } else {
                        System.out.println("Nomor member tidak valid.");
                    }
                }
                case 6 -> {
                    gym.lihatSemuaMember();
                    System.out.print("Pilih nomor member: ");
                    int idx = scanner.nextInt() - 1;
                    scanner.nextLine();
                    if (idx >= 0 && idx < gym.daftarMember.size()) {
                        MemberGym m = gym.daftarMember.get(idx);
                        simulasiLatihan(m);
                    } else {
                        System.out.println("Nomor member tidak valid.");
                    }
                }
                case 7 -> {
                    gym.lihatSemuaStaff();
                    System.out.print("Masukkan ID Staff: ");
                    String idStaff = scanner.nextLine();
                    StaffGym s = gym.dataStaff.get(idStaff);

                    gym.lihatSemuaMember();
                    System.out.print("Pilih nomor member: ");
                    int idx = scanner.nextInt() - 1;
                    scanner.nextLine();
                    MemberGym m = (idx >= 0 && idx < gym.daftarMember.size()) ? gym.daftarMember.get(idx) : null;

                    System.out.print("Jenis layanan: ");
                    String layanan = scanner.nextLine();

                    if (s != null && m != null) {
                        TransaksiLayanan.proses(s, m, layanan);
                    } else {
                        System.out.println("Data staff atau member tidak valid.");
                    }
                }
                case 8 -> gym.bacaLogTransaksi();
                case 9 -> {
                    gym.simpanDataKeFile();
                    System.out.println("Terima kasih telah menggunakan " + namaCabang + "!");
                }
                default -> System.out.println("Pilihan menu harus antara 1 sampai 9.");
            }
        }

        scanner.close();
    }
}