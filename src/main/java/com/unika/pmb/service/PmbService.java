package com.unika.pmb.service;

import com.unika.pmb.dao.CalonMahasiswaDao;
import com.unika.pmb.dao.DokumenDao;
import com.unika.pmb.dao.PendaftaranDao;
import com.unika.pmb.dao.ProgramStudiDao;
import com.unika.pmb.dao.SeleksiDao;
import com.unika.pmb.model.CalonMahasiswa;
import com.unika.pmb.model.Pendaftaran;
import com.unika.pmb.model.ProgramStudi;
import com.unika.pmb.model.Seleksi;
import com.unika.pmb.model.StatusPendaftaran;
import com.unika.pmb.util.FormatUtil;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Menggabungkan data dari beberapa collection untuk kebutuhan halaman admin. */
public class PmbService {

    private final PendaftaranDao pendaftaranDao = new PendaftaranDao();
    private final CalonMahasiswaDao calonDao = new CalonMahasiswaDao();
    private final SeleksiDao seleksiDao = new SeleksiDao();
    private final DokumenDao dokumenDao = new DokumenDao();

    /** Semua pendaftar beserta nama dan nilai seleksinya, nomor terbaru di atas. */
    public List<PendaftarRow> semuaPendaftar() {
        Map<ObjectId, String> namaById = new HashMap<>();
        for (CalonMahasiswa cm : calonDao.findAll()) {
            namaById.put(cm.getBiodataId(), cm.getNama());
        }
        Map<ObjectId, Seleksi> seleksiById = new HashMap<>();
        for (Seleksi s : seleksiDao.findAll()) {
            seleksiById.put(s.getPendaftaranId(), s);
        }
        List<PendaftarRow> rows = new ArrayList<>();
        for (Pendaftaran p : pendaftaranDao.findAll()) {
            Seleksi s = seleksiById.get(p.getId());
            rows.add(new PendaftarRow(p.getId(), p.getNoPendaftaran(),
                    namaById.getOrDefault(p.getCalonMahasiswaId(), "-"),
                    p.getPilihan1() == null ? "-" : p.getPilihan1().getNama(),
                    p.getJalur(), FormatUtil.tanggal(p.getTanggalDaftar()), p.getStatus().getLabel(),
                    s == null ? "-" : FormatUtil.angka(s.getNilaiTes()),
                    s == null ? "-" : FormatUtil.angka(s.getNilaiRapor()),
                    s == null ? "-" : FormatUtil.angka(s.hitungNilaiTotal()),
                    s == null ? "Belum Dinilai" : ("LULUS".equals(s.getHasil()) ? "Lulus" : "Tidak Lulus")));
        }
        rows.sort(Comparator.comparing(PendaftarRow::getNoPendaftaran,
                Comparator.nullsLast(Comparator.reverseOrder())));
        return rows;
    }

    /** Jumlah pendaftar per status. */
    public Map<StatusPendaftaran, Integer> hitungPerStatus() {
        Map<StatusPendaftaran, Integer> hasil = new LinkedHashMap<>();
        for (StatusPendaftaran s : StatusPendaftaran.values()) {
            hasil.put(s, 0);
        }
        for (Pendaftaran p : pendaftaranDao.findAll()) {
            hasil.merge(p.getStatus(), 1, Integer::sum);
        }
        return hasil;
    }

    /** Rekap jumlah pendaftar per program studi pilihan 1. */
    public List<RekapRow> rekapPerProdi() {
        Map<String, RekapRow> rekap = new LinkedHashMap<>();
        for (ProgramStudi prodi : new ProgramStudiDao().findAll()) {
            rekap.put(prodi.getNama(), new RekapRow(prodi.getNama()));
        }
        for (Pendaftaran p : pendaftaranDao.findAll()) {
            if (p.getPilihan1() == null) {
                continue;
            }
            RekapRow row = rekap.computeIfAbsent(p.getPilihan1().getNama(), RekapRow::new);
            row.tambah(p.getStatus().sudahDiverifikasi(),
                    p.getStatus() == StatusPendaftaran.LULUS,
                    p.getStatus() == StatusPendaftaran.TIDAK_LULUS);
        }
        return new ArrayList<>(rekap.values());
    }

    /** Menghapus pendaftaran beserta dokumen dan data seleksinya. */
    public void hapusPendaftaran(ObjectId pendaftaranId) {
        dokumenDao.deleteByPendaftaranId(pendaftaranId);
        seleksiDao.deleteByPendaftaranId(pendaftaranId);
        pendaftaranDao.delete(pendaftaranId);
    }
}
