package com.unika.pmb.controller.admin;

import com.unika.pmb.controller.BasePageController;
import com.unika.pmb.dao.CalonMahasiswaDao;
import com.unika.pmb.dao.PendaftaranDao;
import com.unika.pmb.dao.PengumumanDao;
import com.unika.pmb.dao.SeleksiDao;
import com.unika.pmb.model.Admin;
import com.unika.pmb.model.CalonMahasiswa;
import com.unika.pmb.model.Pendaftaran;
import com.unika.pmb.model.Pengumuman;
import com.unika.pmb.model.Seleksi;
import com.unika.pmb.model.StatusPendaftaran;
import com.unika.pmb.service.PendaftarRow;
import com.unika.pmb.service.PmbService;
import com.unika.pmb.util.AlertUtil;
import com.unika.pmb.util.FormatUtil;
import com.unika.pmb.util.Session;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Input nilai, penetapan hasil seleksi, dan kelola pengumuman (CRUD seleksi & pengumuman). */
public class SeleksiController extends BasePageController {

    @FXML private TableView<PendaftarRow> tblSeleksi;
    @FXML private Label lblTerpilih;
    @FXML private Label lblRapor;
    @FXML private TextField txtNilaiTes;

    @FXML private TextField txtJudul;
    @FXML private ComboBox<String> cbKategori;
    @FXML private TextArea txtIsi;
    @FXML private TableView<Pengumuman> tblPengumuman;

    private PendaftaranDao pendaftaranDao;
    private SeleksiDao seleksiDao;
    private PengumumanDao pengumumanDao;
    private Pendaftaran terpilih;
    private double nilaiRaporTerpilih;

    @Override
    protected void muatData() {
        pendaftaranDao = new PendaftaranDao();
        seleksiDao = new SeleksiDao();
        pengumumanDao = new PengumumanDao();

        List<PendaftarRow> peserta = new ArrayList<>();
        for (PendaftarRow r : new PmbService().semuaPendaftar()) {
            if (r.getStatus().equals(StatusPendaftaran.TERVERIFIKASI.getLabel())
                    || r.getStatus().equals(StatusPendaftaran.LULUS.getLabel())
                    || r.getStatus().equals(StatusPendaftaran.TIDAK_LULUS.getLabel())) {
                peserta.add(r);
            }
        }
        tblSeleksi.getItems().setAll(peserta);
        terpilih = null;
        lblTerpilih.setText("Pilih peserta pada tabel");
        lblRapor.setText("Nilai rapor: -");
        txtNilaiTes.clear();

        if (cbKategori.getItems().isEmpty()) {
            cbKategori.getItems().setAll("Informasi", "Jadwal", "Hasil Seleksi");
        }
        tblPengumuman.getItems().setAll(pengumumanDao.findSemuaTerbaru());
    }

    @FXML
    private void pilih() {
        PendaftarRow row = tblSeleksi.getSelectionModel().getSelectedItem();
        if (row == null) {
            return;
        }
        terpilih = pendaftaranDao.findById(row.getPendaftaranId());
        CalonMahasiswa cm = new CalonMahasiswaDao().findById(terpilih.getCalonMahasiswaId());
        nilaiRaporTerpilih = cm == null ? 0 : cm.getNilaiRapor();
        lblTerpilih.setText(row.getNama() + " (" + row.getNoPendaftaran() + ")");
        lblRapor.setText("Nilai rapor: " + FormatUtil.angka(nilaiRaporTerpilih));
        Seleksi s = seleksiDao.findByPendaftaranId(terpilih.getId());
        txtNilaiTes.setText(s == null ? "" : String.valueOf(s.getNilaiTes()));
    }

    @FXML
    private void simpanNilai() {
        if (terpilih == null) {
            AlertUtil.peringatan("Pilih peserta", "Pilih peserta pada tabel terlebih dahulu.");
            return;
        }
        double nilaiTes;
        try {
            nilaiTes = Double.parseDouble(txtNilaiTes.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            nilaiTes = -1;
        }
        if (nilaiTes < 0 || nilaiTes > 100) {
            AlertUtil.peringatan("Nilai tidak valid", "Isi nilai tes antara 0 sampai 100.");
            return;
        }
        try {
            Seleksi s = seleksiDao.findByPendaftaranId(terpilih.getId());
            boolean baru = s == null;
            if (baru) {
                s = new Seleksi(terpilih.getId(), nilaiTes, nilaiRaporTerpilih);
            } else {
                s.setNilaiTes(nilaiTes);
                s.setNilaiRapor(nilaiRaporTerpilih);
                s.setTanggalDinilai(LocalDate.now());
            }
            Admin admin = Session.getAdmin();
            admin.tetapkanHasil(s);
            if (baru) {
                seleksiDao.insert(s);
            } else {
                seleksiDao.update(s);
            }
            terpilih.ubahStatus(s.isLulus() ? StatusPendaftaran.LULUS : StatusPendaftaran.TIDAK_LULUS);
            pendaftaranDao.update(terpilih);
            AlertUtil.info("Nilai tersimpan", "Nilai total " + FormatUtil.angka(s.hitungNilaiTotal())
                    + " - hasil: " + (s.isLulus() ? "LULUS" : "TIDAK LULUS"));
            refresh();
        } catch (RuntimeException e) {
            AlertUtil.error("Gagal menyimpan", e.getMessage());
        }
    }

    @FXML
    private void simpanDraft() {
        simpanPengumuman(false);
    }

    @FXML
    private void publikasikan() {
        simpanPengumuman(true);
    }

    private void simpanPengumuman(boolean terbitkan) {
        if (txtJudul.getText().isBlank() || cbKategori.getValue() == null || txtIsi.getText().isBlank()) {
            AlertUtil.peringatan("Data belum lengkap", "Isi judul, kategori, dan isi pengumuman.");
            return;
        }
        try {
            Pengumuman p = new Pengumuman(txtJudul.getText().trim(), cbKategori.getValue(),
                    txtIsi.getText().trim(), Session.getAdmin().getId());
            if (terbitkan) {
                p.publikasikan();
            }
            pengumumanDao.insert(p);
            txtJudul.clear();
            txtIsi.clear();
            AlertUtil.info("Tersimpan", terbitkan ? "Pengumuman berhasil dipublikasikan." : "Draft pengumuman tersimpan.");
            tblPengumuman.getItems().setAll(pengumumanDao.findSemuaTerbaru());
        } catch (RuntimeException e) {
            AlertUtil.error("Gagal menyimpan", e.getMessage());
        }
    }

    @FXML
    private void terbitkan() {
        Pengumuman p = tblPengumuman.getSelectionModel().getSelectedItem();
        if (p == null) {
            AlertUtil.peringatan("Pilih pengumuman", "Pilih pengumuman pada tabel.");
            return;
        }
        p.publikasikan();
        pengumumanDao.update(p);
        tblPengumuman.getItems().setAll(pengumumanDao.findSemuaTerbaru());
    }

    @FXML
    private void hapusPengumuman() {
        Pengumuman p = tblPengumuman.getSelectionModel().getSelectedItem();
        if (p == null) {
            AlertUtil.peringatan("Pilih pengumuman", "Pilih pengumuman yang akan dihapus.");
            return;
        }
        if (AlertUtil.konfirmasi("Hapus pengumuman", "Hapus pengumuman \"" + p.getJudul() + "\"?")) {
            pengumumanDao.delete(p.getId());
            tblPengumuman.getItems().setAll(pengumumanDao.findSemuaTerbaru());
        }
    }
}
