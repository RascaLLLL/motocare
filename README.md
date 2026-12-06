# MotoCare Phase 1

MotoCare adalah aplikasi web untuk pencatatan pelanggan dan kendaraan bengkel. Overview menampilkan ringkasan data yang sama dengan direktori pelanggan. Petugas dapat mencari, menambah, mengedit, menonaktifkan pelanggan, dan mendaftarkan kendaraan milik pelanggan aktif.

Saat pertama dibuka tersedia 8 pelanggan dan 11 kendaraan fiktif. Semua perubahan digunakan bersama selama aplikasi berjalan dan direset ke data awal saat restart atau redeploy. Demo dapat berjalan tanpa MySQL.

## Buka dan jalankan di Apache NetBeans

1. Siapkan **Apache NetBeans** dengan dukungan Java Web/EE, **JDK 17** untuk proyek dan Tomcat, serta **Apache Tomcat 10.1**. NetBeans 31 dapat berjalan dengan JDK bawaan installer. JDK yang menjalankan IDE bisa berbeda dari target Java 17 proyek. [Dokumentasi NetBeans 31](https://netbeans.apache.org/front/main/download/nb31/)
2. Unduh distribusi ZIP **Core** Tomcat 10.1 dan ekstrak ke folder yang dapat ditulis, misalnya `D:\tools\apache-tomcat-10.1.x`. Pilih folder hasil ekstrak yang langsung berisi `bin`, `conf`, dan `webapps`. [Unduhan Apache Tomcat 10.1](https://tomcat.apache.org/download-10)
3. Di NetBeans pilih **File > Open Project**. Buka `D:\Download_D\Motocare`, yaitu folder yang berisi `pom.xml`. NetBeans akan mengenali proyek Maven dan memakai Maven bawaan jika belum ada Maven di `PATH`.
4. Buka **Tools > Servers > Add Server**, pilih **Apache Tomcat or TomEE**, lalu arahkan **Server Location** ke folder Tomcat yang diekstrak. Isi kredensial lokal untuk Tomcat Manager dan centang **Create user if it does not exist** untuk instalasi baru. Jika memakai akun yang sudah ada, pastikan akun itu memiliki peran `manager-script`. Biarkan akses Tomcat Manager terbatas pada komputer lokal. [Konfigurasi Tomcat Manager](https://tomcat.apache.org/tomcat-10.1-doc/manager-howto.html#Configuring_Manager_Application_Access)
5. Jika JDK 17 belum terdaftar, tambahkan lewat **Tools > Java Platforms > Add Platform**. Pada panel **Services > Servers**, buka **Properties** Tomcat dan pilih JDK 17 di pengaturan **Platform**. Di proyek **MotoCare**, klik kanan **Properties > Run**, pilih Tomcat tadi pada **Server**, lalu isi **Context Path** dengan `/motocare`.
6. Klik kanan proyek **MotoCare > Clean and Build**. Setelah `BUILD SUCCESS`, klik kanan **Run** atau tekan **F6** jika MotoCare adalah proyek utama. Buka [http://localhost:8080/motocare/](http://localhost:8080/motocare/) jika browser belum terbuka. Jika memakai port lain, sesuaikan `8080` dengan port HTTP Tomcat.

Build pertama membutuhkan internet untuk mengunduh dependensi Maven. Bootstrap, ikon, dan font sudah dilayani dari WAR saat demo. Jika **Apache Tomcat or TomEE** belum muncul di daftar server, periksa atau aktifkan dukungan Java Web/EE dan Tomcat melalui **Tools > Plugins**.

## Build dan deploy tanpa fitur Run NetBeans

Jalankan dari folder proyek dengan Java 17 dan Maven pada `PATH`.

```powershell
mvn clean package
```

Build menghasilkan `target/motocare.war`. Salin WAR ke `webapps` pada Tomcat 10.1 yang akan digunakan. Dari folder utama Tomcat, jalankan `.\bin\startup.bat` dan buka [http://localhost:8080/motocare/](http://localhost:8080/motocare/). Bila Maven belum masuk `PATH` pada komputer ini, gunakan `& 'D:\Apache NetBeans\java\maven\bin\mvn.cmd' clean package`.

## Demo singkat

1. Buka **Pelanggan & Kendaraan** dan cari `PLG-0008` atau `Rizky`.
2. Tambah pelanggan dengan nama dan telepon seperti `+6281200001234`. ID dibuat otomatis dan tetap sama saat nama atau telepon diedit.
3. Dari detail pelanggan, pilih **Tambah kendaraan**. Jenis **Sepeda motor** meminta kapasitas mesin, sedangkan **Mobil** meminta jumlah kursi. Coba nomor polisi yang sama dengan variasi huruf atau spasi pada pelanggan lain untuk melihat penolakan duplikat.
4. Konfirmasikan **Nonaktifkan pelanggan**. Profil dan daftar kendaraan tetap tersedia. Pendaftaran kendaraan baru untuk pelanggan itu diblokir.
5. Kembali ke **Overview** untuk melihat perubahan jumlah dan daftar pelanggan terbaru.

## Struktur MVC

| Lokasi | Peran |
| --- | --- |
| `src/main/java/motocare/model/` | Hierarki `Person` dan `Vehicle`, asosiasi pemilik, dan validasi domain dalam `AppData`. |
| `src/main/java/motocare/controller/` | Servlet untuk navigasi, pemrosesan form, dan penerusan data ke JSP. |
| `src/main/java/motocare/service/` | Operasi demo, pencarian, dan ringkasan Overview. |
| `src/main/java/motocare/config/` | Inisialisasi data demo dan utilitas uji koneksi JDBC. |
| `src/main/java/motocare/repository/` | Package untuk integrasi repository pada fase berikutnya. |
| `src/main/webapp/WEB-INF/` | Halaman JSP dan komponen reusable dengan JSTL serta Expression Language. |
| `src/main/webapp/assets/` | CSS, JavaScript vanilla, dan aset lokal. |
| `database/` | Skrip inisialisasi schema dan template konfigurasi JDBC. |

`Customer` mewarisi data identitas dari `Person`. `Motorcycle` dan `Car` mewarisi data kendaraan dari `Vehicle`; masing-masing mengimplementasikan `getDescription()`. Pendaftaran melalui `AppData.registerVehicle()` menjaga satu pemilik per kendaraan dan keunikan nomor polisi. Setter digunakan untuk nama dan telepon, sementara ID dan pemilik tetap sejak objek dibuat.

## Uji koneksi MySQL opsional

1. Jalankan server MySQL. Masuk melalui klien MySQL atau Workbench dengan akun yang dapat membuat schema. Jalankan isi `database/setup.sql` untuk membuat schema `motocare`.
2. Salin template konfigurasi dan isi URL, nama user, serta kata sandi akun lokal yang punya akses ke schema `motocare`. File `database/mysql.properties` diabaikan oleh Git.

   ```powershell
   Copy-Item database/mysql.properties.example database/mysql.properties
   ```

3. Jalankan uji JDBC dari folder proyek. Gunakan Maven bawaan NetBeans dengan mengganti `mvn` menggunakan path pada bagian build bila diperlukan.

   ```powershell
   mvn compile exec:java '-Dexec.mainClass=motocare.config.DatabaseConnection'
   ```

4. Jika berhasil, program mencetak `Koneksi JDBC berhasil` beserta nama schema dan versi server. Untuk `Communications link failure`, periksa apakah MySQL berjalan serta apakah host dan port benar. Untuk `Access denied`, periksa akun, kata sandi, dan izin schema.

Pengujian fase ini memverifikasi pemuatan Connector/J dan kegagalan koneksi ketika port uji tidak memiliki server. Koneksi ke server MySQL aktif belum terverifikasi. Aplikasi web menggunakan penyimpanan demo di memori. Lihat [PROGRESS.md](PROGRESS.md) untuk hasil pengujian.

## Aset antarmuka

Bootstrap 5.3.8 disediakan melalui WebJars. Ikon Lucide 1.88.0, Inter Variable 5.3.0, dan Plus Jakarta Sans Variable 5.3.0 disertakan bersama lisensi di `src/main/webapp/assets/`.
