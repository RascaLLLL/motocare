# Progres MotoCare Phase 1

## Tanggung jawab

Anggota 1, Riyandi Heri Pitono, bertanggung jawab atas Manajemen Pelanggan dan Kendaraan. Implementasi mencakup identitas pelanggan, pencarian, penonaktifan, pendaftaran kendaraan, hubungan kendaraan dan pemilik, serta demonstrasi OOP. Proposal menjelaskan aturan bisnis di halaman 8–9 dan kontrak class di halaman 21–23 serta 26. [Proposal MotoCare](<docs/Review_Proposal Tubes PBO_Kelompok 3.pdf>)

Referensi visual yang tersedia adalah `docs/ui-references.jpg`. File `docs/ketentuan-progres.txt` kosong, sehingga cakupan laporan mengikuti spesifikasi Phase 1 dan hasil pengujian aktual.

## Selesai

- Proyek Maven WAR dengan target JDK 17, Jakarta Servlet, JSP, JSTL, dan Tomcat 10.1.
- Overview dengan statistik serta komposisi kendaraan dari data demo yang sama dengan daftar pelanggan.
- Daftar dan pencarian pelanggan berdasarkan ID atau nama, penambahan, pengeditan nama dan telepon, serta penonaktifan dengan konfirmasi.
- Detail pelanggan dan kendaraan, form mobil dan sepeda motor, validasi nomor polisi lintas pemilik, serta penolakan pendaftaran untuk pelanggan nonaktif.
- Tema biru responsif dengan komponen JSP yang dapat dipakai ulang, Bootstrap 5, dan ikon Lucide.
- Connector/J, utilitas `DatabaseConnection`, konfigurasi lokal, inisialisasi schema `motocare`, dan package untuk repository.
- Kerangka navigasi untuk Layanan & Order Servis, Biaya & Invoice, dan Riwayat Servis.

## Dalam proses

- Verifikasi koneksi ke server MySQL aktif. Pengujian lokal mencapai Connector/J dan mendapat penolakan koneksi saat port uji sengaja dibiarkan tanpa server.

## Belum dikerjakan

- Tabel final, CRUD JDBC, dan penyimpanan permanen untuk data pelanggan atau kendaraan dijadwalkan untuk integrasi berikutnya.
- Logika katalog, mekanik, order, estimasi, invoice, dan riwayat servis berada di cakupan modul anggota lain. Ketiga halaman saat ini menampilkan status dalam pengembangan.

## File Java

| Package | File | Tanggung jawab |
| --- | --- | --- |
| `motocare.model` | `Person.java` | Abstraksi identitas, ID tetap, setter untuk nama dan nomor telepon, kontrak `getRole()`. |
| `motocare.model` | `Customer.java` | Status pelanggan, koleksi kendaraan, override `getRole()`, dan `addVehicle()` dengan akses package. |
| `motocare.model` | `Vehicle.java` | Abstraksi kendaraan, normalisasi nomor polisi, tahun, pemilik tetap, dan kontrak `getDescription()`. |
| `motocare.model` | `Motorcycle.java` | Validasi kapasitas mesin dan override deskripsi sepeda motor. |
| `motocare.model` | `Car.java` | Validasi jumlah kursi dan override deskripsi mobil. |
| `motocare.model` | `AppData.java` | Koleksi pelanggan serta validasi ID, pemilik, dan keunikan nomor polisi. |
| `motocare.service` | `CustomerService.java` | Operasi pelanggan dan kendaraan, pencarian, serta ringkasan Overview. |
| `motocare.controller` | `CustomerServlet.java` | Rute daftar, detail, form, validasi pengiriman, dan penonaktifan. |
| `motocare.controller` | `OverviewServlet.java` | Overview dan navigasi ke halaman kerangka modul. |
| `motocare.config` | `ApplicationSetup.java` | Membentuk satu penyimpanan demo bersama saat aplikasi dimuat. |
| `motocare.config` | `DatabaseConnection.java` | Membaca konfigurasi lokal dan menyediakan uji koneksi JDBC terpisah. |
| `motocare.repository` | `package-info.java` | Menyiapkan package repository untuk fase berikutnya. |

## Hasil pengujian aktual

Diuji 6 Desember 2026 di Windows 11 dengan Microsoft OpenJDK 17.0.19, Maven 3.9.16 bawaan Apache NetBeans 31, Tomcat 10.1.62, dan Microsoft Edge. Build dijalankan lewat Maven bawaan NetBeans dari terminal dan WAR dipasang pada Tomcat secara langsung. Tombol **Run** dari antarmuka NetBeans belum diuji.

| Skenario | Hasil aktual |
| --- | --- |
| `mvn clean package` | Lulus. Build mengompilasi 12 file Java dan menghasilkan `target/motocare.war`. |
| Buka aplikasi dan ketiga modul kerangka | Lulus. Overview merespons HTTP 200. Menu kerangka menampilkan status dalam pengembangan. Demo berjalan tanpa konfigurasi MySQL. |
| Daftar dan pencarian | Lulus. Data awal memuat 8 pelanggan. `naDIa` menemukan Nadia Kusuma, `PLG-0005` menemukan Sari Wulandari yang nonaktif, dan kata kunci tanpa hasil menampilkan pesan yang sesuai. |
| Tambah dan edit pelanggan | Lulus. Dewi dibuat sebagai `PLG-0009`; nama dan telepon berubah setelah penyimpanan dengan ID yang sama. HTTP 400 untuk nama kosong atau telepon salah. Edit yang gagal mempertahankan nilai lama. |
| Daftarkan sepeda motor dan mobil | Lulus. Form mengganti kapasitas mesin dan jumlah kursi saat jenis berubah. Detail menampilkan Yamaha Fazzio 125 cc dan Toyota Avanza 7 kursi pada pelanggan yang sama. |
| Validasi kendaraan | Lulus. Tahun di atas tahun berjalan, kapasitas atau kursi nol, plat kosong, dan merek kosong mendapat HTTP 400. |
| Keunikan nomor polisi | Lulus. `b 98 21 uji` ditolak untuk pemilik kedua setelah `B9821UJI` terdaftar. Daftar kendaraan pemilik kedua tetap sama. |
| Nonaktifkan pelanggan | Lulus. Batal mempertahankan status aktif. Konfirmasi menonaktifkan pelanggan sambil mempertahankan dua kendaraan lama. Pendaftaran berikutnya mendapat HTTP 400. |
| Validasi model Java | Lulus. ID ganda dan pemilik berbeda ditolak, batas telepon berlaku, `getDescription()` mengikuti subclass, koleksi kendaraan tidak bisa dimutasi lewat getter, dan `addVehicle()` memiliki akses package. |
| Navigasi, formulir, dan tampilan responsif | Lulus. ID yang tidak ditemukan mendapat HTTP 404 dan pengiriman form tanpa token mendapat HTTP 403. Layout diperiksa pada lebar 1440 dan 390 piksel. Menu ponsel berfungsi melalui keyboard dan aset lokal dimuat tanpa error JavaScript. |
| Overview dan reset data | Lulus. Statistik berubah dari 8 pelanggan, 7 aktif, 11 kendaraan, 1 nonaktif menjadi 9, 7, 13, 2. Redeploy mengembalikan statistik awal dan `PLG-0009` memberi HTTP 404. |
| Utilitas koneksi JDBC | Connector/J berhasil dimuat. Pemeriksaan ke port lokal tanpa server menghasilkan `Communications link failure` dan `Connection refused`. Koneksi ke MySQL aktif belum terverifikasi. |

## Penyimpanan sementara

Aplikasi membuat 8 pelanggan dan 11 kendaraan fiktif ketika konteks Tomcat dimulai. Data tersimpan di memori proses dan dipakai bersama oleh pengguna pada instance yang sama. Restart atau redeploy menghapus perubahan demo dan memuat ulang data contoh.
