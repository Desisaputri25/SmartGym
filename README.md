# SmartGym - Aplikasi Manajemen Member
Aplikasi desktop berbasis JavaFX untuk mengelola member pusat kebugaran (SmartGym).
Proyek ini adalah hasil pengembangan Modul 14 yang direstrukturisasi pada Modul 15 dengan
prinsip Separation of Concerns (SoC) dan arsitektur Model-View-Controller (MVC).

## Fitur
- Login petugas
- Tambah member (tipe Reguler, VIP, Pelajar) dengan validasi data
- Lihat semua member, cari berdasarkan nama, cari berdasarkan batas biaya
- Catat transaksi layanan (staff, member, jenis layanan)
- Simpan dan muat data member dalam berkas.dat
- Catat dan baca log transaksi dalam berkas.txt
- Pencadangan otomatis berkas data yang tidak dapat dibaca

## Arsitektur MVC

```
SmartGym
└── src
    ├── css                    -> gaya tampilan (smartgym.css)
    ├── fxml                   -> View: LoginView.fxml, DashboardView.fxml, TambahMember.fxml
    ├── smartgym               -> ClassGUI (Application, wiring FXMLLoader + DI), Launcher
    ├── smartgym.controller    -> Controller: LoginController, DashboardController, dst.
    ├── smartgym.model         -> Model: PusatSmartGym, MemberGym (+ Reguler/VIP/Pelajar),
    │                             StaffGym, TransaksiLayanan, Autentikasi, EntriLog, dst.
    ├── smartgym.view          -> DialogHelper (penampil Alert)
    └── smartgym.test          -> ModelTest (pengujian lapisan Model tanpa GUI)
```

| Lapisan | Tanggung jawab |
|---|---|
| Model | Data, aturan bisnis, validasi domain, dan File I/O. Bebas dari import javafx. |
| View | Berkas .fxml sebagai dumb view (hanya tata letak, tanpa logika bisnis) dan CSS. |
| Controller | Menerima event dari View, memanggil Model, lalu memperbarui tampilan dan menampilkan Alert. |

### Prinsip yang diterapkan
- Aturan Emas Model & View: paket model 100% bebas JavaFX; FXML tidak berisi logika bisnis.
- Dependency Injection: ClassGUI memakai new FXMLLoader(...)  non-statis, mengambil controller lewat
  loader.getController(), lalu menyuntikkan Model lewat initData(...).
- Enkapsulasi: getter koleksi pada Model mengembalikan Collections.unmodifiableList(...).
- File I/O aman: memakai try-with-resources; IOException / ClassNotFoundException
  diteruskan ke Controller dan ditampilkan lewat Alert.
- Refactoring: Introduce Constant (misalnya FXML_LOGIN, FXML_DASHBOARD, LEBAR_LOGIN)
  dan Extract Method pada Controller.

## Prasyarat Sistem
- JDK: JDK 26
- JavaFX SDK: OpenJFX 26 (Windows x64), ditambahkan sebagai library "JavaFX" pada Classpath proyek
  (Project Properties -> Libraries)
- IDE: Apache NetBeans (proyek berbasis Ant)
- Opsi VM untuk menjalankan aplikasi: --enable-native-access=ALL-UNNAMED

## Cara Menjalankan Aplikasi
Lewat NetBeans
1. Buka proyek SmartGym di NetBeans.
2. Klik kanan proyek, pilih Clean and Build dan tunggu BUILD SUCCESSFUL.
3. Klik kanan proyek, pilih Run. Kelas utama adalah smartgym.Launcher.
4. Login dengan akun petugas yang tersedia.

Data tersimpan di data_smartgym.dat pada folder root proyek.

## Cara Menjalankan Pengujian

Pengujian lapisan Model berjalan tanpa membuka GUI dan memakai assert, sehingga wajib diaktifkan
dengan opsi VM -ea.

1. Klik kanan proyek, pilih Properties -> Run -> VM Options, lalu isi:
   --enable-native-access=ALL-UNNAMED -ea
2. Buka paket smartgym.test, klik kanan ModelTest.java, pilih Run File (Shift + F6).
3. Hasil yang diharapkan di panel Output:

```
=== MENJALANKAN UNIT & INTEGRATION TEST SMARTGYM ===
[PASS] TC-01 ... s.d. [PASS] TC-09
Hasil: 9 lulus, 0 gagal
```

### Cakupan ModelTest
| Kode | Jenis | Yang diuji |
|---|---|---|
| TC-01, TC-02 | Positive | Pembuatan tipe member valid, diskon VIP dan Pelajar |
| TC-03, TC-04 | Negative | Data tidak valid ditolak, ID kembar ditolak, member tidak ditemukan |
| TC-05 | Enkapsulasi | Koleksi read-only melempar UnsupportedOperationException |
| TC-06 - TC-08 | Integration | Simpan/muat .dat, berkas .dat rusak, catat dan baca log .txt |
| TC-09 | Positive/Negative | Login petugas |

## Pengujian UI
Tujuh skenario UI (positif, negatif, dan integrasi persistensi) beserta Checklist Code Review MVC
didokumentasikan pada laporan praktikum.