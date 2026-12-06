# Progres MotoCare

## Tanggung jawab

Anggota 1, Riyandi Heri Pitono, bertanggung jawab atas Manajemen Pelanggan dan Kendaraan pada Phase 1. Pekerjaan lanjutan melengkapi antarmuka layanan, order servis, invoice, dan riwayat dengan data demo bersama. Aturan bisnis dan pemodelan mengikuti rancangan pada halaman 8–14 dan 21–27. [Proposal MotoCare](<docs/Review_Proposal Tubes PBO_Kelompok 3.pdf>)

Referensi visual yang tersedia adalah `docs/ui-references.jpg`. File `docs/ketentuan-progres.txt` kosong, sehingga cakupan laporan mengikuti spesifikasi Phase 1 dan hasil pengujian aktual.

## Selesai

- Proyek Maven WAR dengan target JDK 17, Jakarta Servlet, JSP, JSTL, dan Tomcat 10.1.
- Overview dengan statistik pelanggan, komposisi kendaraan, dan aktivitas order terbaru.
- Daftar dan pencarian pelanggan berdasarkan ID atau nama, penambahan, pengeditan nama dan telepon, serta penonaktifan dengan konfirmasi.
- Detail pelanggan dan kendaraan, form mobil dan sepeda motor, validasi nomor polisi lintas pemilik, serta penolakan pendaftaran untuk pelanggan nonaktif.
- Tema biru responsif dengan komponen JSP yang dapat dipakai ulang, Bootstrap 5, dan ikon Lucide.
- Connector/J, utilitas `DatabaseConnection`, konfigurasi lokal, inisialisasi schema `motocare`, dan package untuk repository.
- Katalog dengan form tambah dan edit layanan, serta direktori dan form pendaftaran mekanik.
- Pembuatan order dari kendaraan pelanggan aktif, layanan tambahan dan penugasan mekanik saat menunggu, serta alur mulai, selesai, dan batal sesuai status.
- Estimasi biaya dan diskon persentase, penerbitan satu invoice per order selesai, serta tampilan invoice untuk dicetak dari browser.
- Riwayat dengan filter nomor polisi dan status, detail pengerjaan, serta tautan ke invoice terkait.

## Dalam proses

- Verifikasi koneksi ke server MySQL aktif. Pengujian lokal mencapai Connector/J dan mendapat penolakan koneksi saat port uji sengaja dibiarkan tanpa server.

## Belum dikerjakan

- Tabel MySQL, repository JDBC, dan penyimpanan permanen seluruh data dijadwalkan untuk integrasi berikutnya.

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
| `motocare.controller` | `OverviewServlet.java` | Ringkasan pelanggan, kendaraan, dan order terbaru. |
| `motocare.controller` | `WorkshopServlet.java`, `FormTokenFilter.java` | Rute modul bengkel serta token formulir bersama. |
| `motocare.model` | `Mechanic.java`, `ServiceItem.java`, `OrderStatus.java`, `ServiceOrder.java`, `Invoice.java` | Model katalog, penugasan, transisi order, dan salinan rincian invoice. |
| `motocare.service` | `WorkshopService.java`, `BillingService.java` | Pengelolaan katalog, mekanik, order, riwayat, estimasi, dan penerbitan invoice. |
| `motocare.service` | `DiscountPolicy.java`, `NoDiscountPolicy.java`, `PercentageDiscountPolicy.java` | Kebijakan diskon di estimasi dan penerbitan. |
| `motocare.config` | `ApplicationSetup.java` | Membentuk satu penyimpanan demo bersama saat aplikasi dimuat. |
| `motocare.config` | `DatabaseConnection.java` | Membaca konfigurasi lokal dan menyediakan uji koneksi JDBC terpisah. |
| `motocare.repository` | `package-info.java` | Menyiapkan package repository untuk fase berikutnya. |

## Hasil pengujian Phase 1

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

## Hasil pengujian UI lanjutan

Diuji 6 Desember 2026 di lingkungan yang sama dengan Phase 1. Build Maven mengompilasi 24 file Java dan menghasilkan `target/motocare.war`.

| Skenario | Hasil aktual |
| --- | --- |
| Katalog dan mekanik | Lulus. Layanan dan mekanik dapat didaftarkan. Nama serta tarif layanan dapat diubah dengan kode tetap. Kode duplikat, tarif negatif, dan keahlian kosong ditolak. |
| Pembuatan order | Lulus. Tombol dari detail kendaraan mengisi nomor polisi di form. Order tanpa layanan, tanpa keluhan, atau untuk kendaraan pelanggan nonaktif ditolak. |
| Pengerjaan | Lulus. Layanan tambahan serta mekanik dapat ditetapkan saat menunggu. Layanan duplikat, mulai tanpa mekanik, pembatalan saat diproses, dan perubahan status setelah pembatalan ditolak. |
| Estimasi | Lulus. Subtotal Rp110.001 dengan diskon 10% menghasilkan potongan Rp11.000 dan total Rp99.001. Persentase 101 ditolak. |
| Penerbitan invoice | Lulus. Order belum selesai ditolak. Dua permintaan bersamaan untuk order selesai menghasilkan satu invoice dan satu penolakan. Invoice menyimpan nama dan tarif awal setelah data katalog serta pelanggan diubah. |
| Riwayat dan cetak | Lulus. Pencarian dengan kapital dan spasi bervariasi menemukan plat yang sama. Filter menampilkan status yang diminta dan tautan membuka invoice terkait. Tombol cetak memanggil dialog browser, dan gaya cetak menyembunyikan navigasi. |
| Tampilan dan regresi | Lulus. Halaman diuji di desktop 1440 px dan ponsel 390 px. Navigasi berfungsi dan pengujian ulang pelanggan, kendaraan, serta statistik Overview lulus. |
| Redeploy | Lulus. Lima order dan satu invoice contoh kembali setelah redeploy. Invoice uji mendapat HTTP 404. |

## Penyimpanan sementara

Aplikasi membuat 8 pelanggan, 11 kendaraan, 5 layanan, 3 mekanik, 5 order, dan 1 invoice fiktif ketika konteks Tomcat dimulai. Data tersimpan di memori proses dan dipakai bersama oleh pengguna pada instance yang sama. Restart atau redeploy menghapus perubahan demo dan memuat ulang data contoh.
