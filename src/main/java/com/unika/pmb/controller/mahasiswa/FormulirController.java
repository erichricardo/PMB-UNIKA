package com.unika.pmb.controller.mahasiswa;

import com.unika.pmb.controller.BasePageController;
import com.unika.pmb.dao.CalonMahasiswaDao;
import com.unika.pmb.dao.UserDao;
import com.unika.pmb.model.CalonMahasiswa;
import com.unika.pmb.util.AlertUtil;
import com.unika.pmb.util.Navigator;
import com.unika.pmb.util.Session;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

/** Formulir biodata calon mahasiswa (READ dan UPDATE collection calonMahasiswa). */
public class FormulirController extends BasePageController {

    @FXML private TextField txtNama;
    @FXML private TextField txtNik;
    @FXML private TextField txtTempatLahir;
    @FXML private DatePicker dpTanggalLahir;
    @FXML private ComboBox<String> cbJenisKelamin;
    @FXML private ComboBox<String> cbAgama;
    @FXML private TextField txtNoHp;
    @FXML private TextArea txtAlamat;
    @FXML private TextField txtAsalSekolah;
    @FXML private TextField txtJurusan;
    @FXML private TextField txtTahunLulus;
    @FXML private TextField txtNilaiRapor;

    private static final java.util.Locale ID = java.util.Locale.forLanguageTag("id-ID");
    private static final java.time.format.DateTimeFormatter TAMPIL =
            java.time.format.DateTimeFormatter.ofPattern("d MMMM yyyy", ID);
    private static final String[] POLA = {"d MMMM yyyy", "d MMM yyyy", "d/M/yyyy", "d-M-yyyy", "yyyy-M-d"};

    /** Format tanggal Indonesia dan terima ketikan manual (mis. "15 Mei 2003" atau "15/05/2003"). */
    private void aturTanggal() {
        dpTanggalLahir.setPromptText("contoh 15 Mei 2005");
        dpTanggalLahir.setConverter(new javafx.util.StringConverter<java.time.LocalDate>() {
            @Override public String toString(java.time.LocalDate d) { return d == null ? "" : TAMPIL.format(d); }
            @Override public java.time.LocalDate fromString(String s) { return bacaTanggal(s); }
        });
    }

    private static java.time.LocalDate bacaTanggal(String s) {
        if (s == null || s.isBlank()) return null;
        String t = s.trim().replaceAll("\\s+", " ");
        for (String pola : POLA) {
            try {
                return java.time.LocalDate.parse(t, new java.time.format.DateTimeFormatterBuilder()
                        .parseCaseInsensitive().appendPattern(pola).toFormatter(ID));
            } catch (java.time.format.DateTimeParseException ignored) { }
        }
        return null;
    }

    @Override
    protected void muatData() {
        aturTanggal();
        cbJenisKelamin.getItems().setAll("Laki-laki", "Perempuan");
        cbAgama.getItems().setAll("Islam", "Kristen Protestan", "Katolik", "Hindu", "Buddha", "Konghucu");

        CalonMahasiswa cm = Session.getCalonMahasiswa();
        txtNama.setText(nilai(cm.getNama()));
        txtNik.setText(nilai(cm.getNik()));
        txtTempatLahir.setText(nilai(cm.getTempatLahir()));
        dpTanggalLahir.setValue(cm.getTanggalLahir());
        cbJenisKelamin.setValue(cm.getJenisKelamin());
        cbAgama.setValue(cm.getAgama());
        txtNoHp.setText(nilai(cm.getNoHp()));
        txtAlamat.setText(nilai(cm.getAlamat()));
        txtAsalSekolah.setText(nilai(cm.getAsalSekolah()));
        txtJurusan.setText(nilai(cm.getJurusan()));
        txtTahunLulus.setText(cm.getTahunLulus() > 0 ? String.valueOf(cm.getTahunLulus()) : "");
        txtNilaiRapor.setText(cm.getNilaiRapor() > 0 ? String.valueOf(cm.getNilaiRapor()) : "");
    }

    private String nilai(String s) {
        return s == null ? "" : s;
    }

    @FXML
    private void simpan() {
        // Ambil tanggal yang diketik manual meskipun belum menekan Enter
        if (dpTanggalLahir.getEditor() != null) {
            java.time.LocalDate diketik = bacaTanggal(dpTanggalLahir.getEditor().getText());
            if (diketik != null) dpTanggalLahir.setValue(diketik);
        }
        String nik = txtNik.getText().trim();
        String tahun = txtTahunLulus.getText().trim();
        String rapor = txtNilaiRapor.getText().trim().replace(',', '.');

        if (txtNama.getText().isBlank() || txtTempatLahir.getText().isBlank() || dpTanggalLahir.getValue() == null
                || cbJenisKelamin.getValue() == null || cbAgama.getValue() == null || txtNoHp.getText().isBlank()
                || txtAlamat.getText().isBlank() || txtAsalSekolah.getText().isBlank()
                || txtJurusan.getText().isBlank()) {
            AlertUtil.peringatan("Data belum lengkap", "Semua kolom formulir wajib diisi.");
            return;
        }
        if (!nik.matches("\\d{16}")) {
            AlertUtil.peringatan("NIK tidak valid", "NIK harus terdiri dari 16 digit angka.");
            return;
        }
        if (!tahun.matches("\\d{4}")) {
            AlertUtil.peringatan("Tahun lulus tidak valid", "Tahun lulus harus 4 digit angka, contoh 2027.");
            return;
        }
        double nilaiRapor;
        try {
            nilaiRapor = Double.parseDouble(rapor);
        } catch (NumberFormatException e) {
            nilaiRapor = -1;
        }
        if (nilaiRapor <= 0 || nilaiRapor > 100) {
            AlertUtil.peringatan("Nilai rapor tidak valid", "Isi rata-rata nilai rapor antara 1 sampai 100.");
            return;
        }

        CalonMahasiswa cm = Session.getCalonMahasiswa();
        cm.setNama(txtNama.getText().trim());
        cm.setNik(nik);
        cm.setTempatLahir(txtTempatLahir.getText().trim());
        cm.setTanggalLahir(dpTanggalLahir.getValue());
        cm.setJenisKelamin(cbJenisKelamin.getValue());
        cm.setAgama(cbAgama.getValue());
        cm.setNoHp(txtNoHp.getText().trim());
        cm.setAlamat(txtAlamat.getText().trim());
        cm.setAsalSekolah(txtAsalSekolah.getText().trim());
        cm.setJurusan(txtJurusan.getText().trim());
        cm.setTahunLulus(Integer.parseInt(tahun));
        cm.setNilaiRapor(nilaiRapor);

        try {
            CalonMahasiswaDao dao = new CalonMahasiswaDao();
            if (cm.getBiodataId() == null) {
                dao.insert(cm);
            } else {
                dao.update(cm);
            }
            new UserDao().update(cm);
            AlertUtil.info("Tersimpan", "Biodata berhasil disimpan. Lanjutkan dengan memilih program studi.");
            Navigator.go("mhs_prodi");
        } catch (RuntimeException e) {
            AlertUtil.error("Gagal menyimpan", e.getMessage());
        }
    }
}
