# Sistem Informasi PMB - Universitas Katolik Santo Thomas Medan

Aplikasi desktop pendaftaran mahasiswa baru berbasis **Java 17 + JavaFX (FXML & CSS) + Maven + MongoDB**.
Proyek individu mata kuliah Pemrograman Berorientasi Objek. Semua data adalah data simulasi.

## Kebutuhan
- JDK 17 atau lebih baru
- Maven (atau Extension Pack for Java di VS Code)
- MongoDB Community Server berjalan di `mongodb://localhost:27017`
- Database `db_pmb_unika` beserta 7 collection (users, calonMahasiswa, programStudi, pendaftaran, dokumen, seleksi, pengumuman)

## Cara menjalankan
```
mvn clean javafx:run
```
Atau di VS Code: buka `src/main/java/com/unika/pmb/Launcher.java`, lalu klik **Run**.

## Akun demo (data simulasi)
| Peran | Email | Password |
|---|---|---|
| Admin | admin@pmb-simulasi.ac.id | password123 |
| Calon mahasiswa | andi.pratama@email.com | password123 |

## Struktur proyek
```
src/main/java/com/unika/pmb
  App.java, Launcher.java        -> titik awal aplikasi
  model/                         -> class OOP (User, CalonMahasiswa, Admin, Pendaftaran, ...)
  dao/                           -> akses MongoDB (CrudDao, AbstractMongoDao, UserDao, ...)
  db/DatabaseConnection.java     -> koneksi MongoDB (Singleton)
  service/                       -> penggabungan data untuk halaman admin
  controller/                    -> controller JavaFX (publik, mahasiswa, admin)
  util/                          -> Navigator, Session, PasswordUtil, dll.
src/main/resources/com/unika/pmb
  view/*.fxml                    -> 16 halaman + 2 sidebar
  css/style.css                  -> tema burgundy & emas
```

## Penerapan OOP
| Konsep | Contoh |
|---|---|
| Encapsulation | Semua atribut model `private` + getter/setter |
| Inheritance | `CalonMahasiswa` dan `Admin` mewarisi `User`; semua controller halaman mewarisi `BasePageController` |
| Polymorphism | `getRole()` dan `getDashboardPath()` di-override; `toDocument()`/`fromDocument()` di setiap DAO |
| Abstraction | `User` (abstract class), `CrudDao<T>` (interface), `AbstractMongoDao<T>` (abstract class) |
| Relasi | Pendaftaran memiliki Dokumen (komposisi), memilih ProgramStudi (asosiasi) |
