# Progres MotoCare

## Tanggung jawab

Anggota 1, Riyandi Heri Pitono, bertanggung jawab atas Manajemen Pelanggan dan Kendaraan pada Phase 1. Pekerjaan lanjutan melengkapi antarmuka layanan, order servis, invoice, dan riwayat dengan data demo bersama. Aturan bisnis dan pemodelan mengikuti rancangan pada halaman 8–14 dan 21–27. [Proposal MotoCare](<docs/Review_Proposal Tubes PBO_Kelompok 3.pdf>)

Referensi visual yang tersedia adalah `docs/ui-references.jpg`. Cakupan laporan mengikuti spesifikasi Phase 1 dan hasil pengujian aktual.

## Selesai

- Proyek Maven WAR dengan target JDK 17, Jakarta Servlet, JSP, JSTL, dan Tomcat 10.1.
- Overview dengan statistik pelanggan, komposisi kendaraan, dan aktivitas order terbaru.
- Daftar dan pencarian pelanggan berdasarkan ID atau nama, penambahan, pengeditan nama dan telepon, serta penonaktifan dengan konfirmasi.
- Detail pelanggan dan kendaraan, form mobil dan sepeda motor, validasi nomor polisi lintas pemilik, serta penolakan pendaftaran untuk pelanggan nonaktif.
- Tema biru responsif dengan komponen JSP yang dapat dipakai ulang, Bootstrap 5, dan ikon Lucide.
- Connector/J, `DatabaseConnection`, konfigurasi lokal, serta schema `motocare` dengan 8 tabel dan foreign key.
- Penyimpanan permanen lewat `AppDataRepository` dan `JdbcAppDataRepository`: data dimuat saat aplikasi dimulai, disimpan setelah setiap perubahan dalam satu transaksi, dan data contoh diisi otomatis bila database kosong. Aplikasi beralih ke mode memori bila MySQL tidak tersedia.
- Exception `DataAccessException` untuk kegagalan database dan peringatan di halaman bila penyimpanan gagal.
- Katalog dengan form tambah dan edit layanan, serta direktori dan form pendaftaran mekanik.
- Pembuatan order dari kendaraan pelanggan aktif, layanan tambahan dan penugasan mekanik saat menunggu, serta alur mulai, selesai, dan batal sesuai status.
- Estimasi biaya dan diskon persentase, penerbitan satu invoice per order selesai, serta tampilan invoice untuk dicetak dari browser.
- Riwayat dengan filter nomor polisi dan status, detail pengerjaan, serta tautan ke invoice terkait.
- Penyesuaian class diagram: `HistoryService` (`findOrdersByPlate`, `countByStatus`), `OrderStatus` dengan `deskripsi` dan `finalStatus`, `Invoice.printSummary()`, serta `BillingService` dengan field `discountPolicy`, `estimateTotal()`, dan `createInvoice()`.
- Class diagram di laporan disesuaikan dengan aplikasi web: `JdbcAppDataRepository`, `CustomerService`, `WorkshopService`, `DataAccessException`, serta Servlet dan JSP.
- Perapian kode: komentar peran di setiap class dan package, pembentukan ID di satu tempat (`IdSequence`), serta pemecahan baris panjang di Java dan JSP.

## Belum dikerjakan

- Pengujian pada MySQL 8 dan penyimpanan JDBC di Tomcat 10.1.

## File Java

| Package | File | Tanggung jawab |
| --- | --- | --- |
| `motocare.model` | `Person.java` | Abstraksi identitas, ID tetap, setter untuk nama dan nomor telepon, kontrak `getRole()`. |
| `motocare.model` | `Customer.java` | Status pelanggan, koleksi kendaraan, override `getRole()`, dan `addVehicle()` dengan akses package. |
| `motocare.model` | `Vehicle.java` | Abstraksi kendaraan, normalisasi nomor polisi, tahun, pemilik tetap, dan kontrak `getDescription()`. |
| `motocare.model` | `Motorcycle.java` | Validasi kapasitas mesin dan override deskripsi sepeda motor. |
| `motocare.model` | `Car.java` | Validasi jumlah kursi dan override deskripsi mobil. |
| `motocare.model` | `AppData.java` | Koleksi pelanggan, mekanik, layanan, order, dan invoice, serta validasi ID, nomor polisi, dan relasi antarobjek. |
| `motocare.service` | `CustomerService.java` | Operasi pelanggan dan kendaraan, pencarian, serta ringkasan Overview. |
| `motocare.controller` | `CustomerServlet.java` | Rute daftar, detail, form, validasi pengiriman, dan penonaktifan. |
| `motocare.controller` | `OverviewServlet.java` | Ringkasan pelanggan, kendaraan, dan order terbaru. |
| `motocare.controller` | `WorkshopServlet.java`, `FormTokenFilter.java` | Rute modul bengkel serta token formulir bersama. |
| `motocare.model` | `Mechanic.java`, `ServiceItem.java`, `OrderStatus.java`, `ServiceOrder.java`, `Invoice.java` | Model katalog, penugasan, transisi order, dan salinan rincian invoice. |
| `motocare.service` | `WorkshopService.java`, `BillingService.java` | Pengelolaan katalog, mekanik, dan order, serta estimasi dan penerbitan invoice. `BillingService` memegang satu `DiscountPolicy`; `withDiscountPolicy()` membuat salinan dengan kebijakan lain. |
| `motocare.service` | `DiscountPolicy.java`, `NoDiscountPolicy.java`, `PercentageDiscountPolicy.java` | Kebijakan diskon di estimasi dan penerbitan. |
| `motocare.config` | `ApplicationSetup.java` | Memuat data dari MySQL saat aplikasi dimulai, membentuk service, dan mengisi data contoh. Beralih ke memori bila MySQL tidak tersedia. |
| `motocare.config` | `DatabaseConnection.java` | Membaca `mysql.properties` dari classpath dan membuka koneksi JDBC. |
| `motocare.repository` | `AppDataRepository.java` | Interface `save(AppData)` dan `load()`. |
| `motocare.repository` | `JdbcAppDataRepository.java` | Query `PreparedStatement`, transaksi, serta pemetaan tabel ke objek model. |
| `motocare.repository` | `DataAccessException.java` | Exception untuk kegagalan akses database. |
| `motocare.controller` | `AppServlet.java` | Kelas dasar servlet dengan `saveData()` setelah perubahan berhasil. |
| `motocare.service` | `IdSequence.java` | Membentuk ID berikutnya, misalnya `PLG-0009`, dari data yang sudah tersimpan. |
| `motocare.service` | `HistoryService.java` | Penelusuran order per nomor polisi dan jumlah order per status. Dipakai daftar order, riwayat, dan Overview. |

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

## Hasil pengujian JDBC

Diuji 18 Desember 2026 dengan JDK 17.0.19, Maven bawaan NetBeans, Tomcat 11.0.29, dan MariaDB 12.2.2 sebagai server uji terpisah di port 3307. Connector/J yang dipakai adalah versi 9.7.0. Pengujian belum dilakukan pada MySQL 8 atau Tomcat 10.1.

| Skenario | Hasil aktual |
| --- | --- |
| `setup.sql` | Lulus. Schema `motocare` dan 8 tabel terbentuk. |
| `DatabaseConnection.main` | Lulus. Mencetak `Koneksi JDBC berhasil. Database: motocare (12.2.2-MariaDB)`. |
| Database kosong | Lulus. Saat Tomcat dimulai, data contoh tersimpan: 8 pelanggan, 11 kendaraan, 3 mekanik, 5 layanan, 5 order, dan 1 invoice. |
| Perubahan lewat aplikasi | Lulus. Pelanggan `PLG-0009`, sepeda motor `D9090UJI`, mekanik dan layanan tambahan untuk `ORD-0005`, status Diproses, serta `INV-0002` dengan diskon 10% tercatat di tabel. |
| Restart Tomcat | Lulus. Overview menampilkan 9 pelanggan dan 12 kendaraan. Pelanggan berikutnya mendapat `PLG-0010`. |
| Database mati saat aplikasi berjalan | Lulus. Edit tarif menampilkan peringatan gagal simpan tanpa pesan sukses. Setelah database hidup, penyimpanan berikutnya ikut menulis tarif tersebut. Rincian `INV-0001` dan `INV-0002` tetap memakai tarif lama. |
| Aplikasi dimulai tanpa database | Lulus. Aplikasi berjalan dengan data demo, sidebar menampilkan Mode demo, dan banner menampilkan `Communications link failure`. |

## Hasil pengujian penyesuaian class diagram

Diuji 18 Desember 2026 dengan program pemeriksa terhadap kelas hasil build, lalu melalui aplikasi di Tomcat 11.0.29 dan MariaDB 12.2.2 uji.

| Skenario | Hasil aktual |
| --- | --- |
| `OrderStatus` | Lulus. `SELESAI` dan `DIBATALKAN` bernilai final. Perubahan status order yang dibatalkan ditolak dengan pesan `Order berstatus Dibatalkan tidak dapat diubah lagi.` Label status di tabel, filter, dan pilihan order memakai `getDeskripsi()`. |
| `HistoryService` | Lulus. `b 1 abc` menemukan order plat `B1ABC` dari yang terbaru. Plat kosong mengembalikan semua order. `countByStatus` benar untuk semua order dan per plat. Riwayat `b 4307 umc` menampilkan `ORD-0001` dengan hitungan Selesai 1. |
| `BillingService` | Lulus. `estimateTotal` memberi 185.001 tanpa diskon dan 166.501 dengan diskon 10%. `createInvoice` menolak order yang belum selesai dan invoice ganda. Penerbitan lewat web menghasilkan `INV-0003` dengan diskon 20% (Rp125.000 menjadi Rp100.000). |
| `Invoice.printSummary()` | Lulus. Ringkasan teks berisi identitas, rincian layanan, subtotal, diskon, dan total, dan dicatat ke log Tomcat saat invoice terbit. |

## Hasil pengujian perapian kode

Diuji 25 Desember 2026 di Tomcat 11.0.29 dan MariaDB 12.2.2 uji. Versi sebelum dan sesudah perapian dijalankan bersamaan dengan database terpisah.

| Skenario | Hasil aktual |
| --- | --- |
| `mvn clean package` | Lulus. Kompilasi dengan `-Xlint:all` tidak memberi peringatan. |
| Perbandingan respons | Lulus. 92 permintaan ke semua modul, termasuk input salah, 403, dan 404, memberi status, alamat, dan isi yang sama. Isi tabel kedua database juga sama. |
| Perbandingan tata letak | Lulus. Posisi dan ukuran elemen pada 24 halaman sama di lebar 1440 dan 390 piksel. |
| Restart Tomcat | Lulus. `INV-0002` tetap tersedia dan pelanggan berikutnya mendapat `PLG-0011`. |
| Aplikasi dimulai tanpa database | Lulus. Aplikasi memakai data contoh dan menampilkan Mode demo. |

## Mode penyimpanan

Dengan MySQL, data dimuat dari database saat konteks Tomcat dimulai dan disimpan setelah setiap perubahan. Data contoh berisi 8 pelanggan, 11 kendaraan, 5 layanan, 3 mekanik, 5 order, dan 1 invoice fiktif, dan hanya diisi ketika semua tabel kosong. Tanpa MySQL, data contoh dibuat di memori proses, sehingga restart atau redeploy menghapus perubahan.
