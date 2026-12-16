package smartgym;

import java.io.FileWriter;
import java.io.IOException;

public class TransaksiLayanan {
    public static void proses(StaffGym staff, MemberGym member, String layanan) {
        System.out.println("\n======== STRUK LAYANAN ==========");
        System.out.println("Staff  : " + staff.getNama() + " (" + staff.getIdStaff() + ")");
        System.out.println("Member : " + member.getNama() + " (" + member.getIdMember() + ")");
        System.out.println("Layanan: " + layanan);
        System.out.println("Status : Berhasil dicatat");
        System.out.println("=================================");
        
        try {
            FileWriter pipaTulis = new FileWriter("log_transaksi_gym.txt", true);
            String barisLog = "Staff: " + staff.getNama() + " (" + staff.getIdStaff() + ")"
                    + " | Member: " + member.getNama() + " (" + member.getIdMember() + ")"
                    + " | Layanan: " + layanan + "\n";
            pipaTulis.write(barisLog);
            pipaTulis.close();
            System.out.println("Log transaksi tersimpan ke log_transaksi_gym.txt");
        } catch (IOException e) {
            System.out.println("Peringatan: Gagal menulis log transaksi ke file. " + e.getMessage());
        }
    }
}