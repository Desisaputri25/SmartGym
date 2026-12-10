package smartgym;

public class TransaksiLayanan {
    public static void proses(StaffGym staff, MemberGym member, String layanan) {
        System.out.println("\n=== STRUK LAYANAN ===");
        System.out.println("Staff  : " + staff.getNama() + " (" + staff.getIdStaff() + ")");
        System.out.println("Member : " + member.getNama() + " (" + member.getIdMember() + ")");
        System.out.println("Layanan: " + layanan);
        System.out.println("Status : Berhasil dicatat");
        System.out.println("=====================");
    }
}