package com.unika.pmb.dao;

import com.mongodb.client.model.Filters;
import com.unika.pmb.model.Pendaftaran;
import com.unika.pmb.model.ProgramStudi;
import com.unika.pmb.model.StatusPendaftaran;
import com.unika.pmb.util.DocUtil;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Akses collection pendaftaran. Pilihan prodi disimpan sebagai referensi ObjectId. */
public class PendaftaranDao extends AbstractMongoDao<Pendaftaran> {

    private final Map<ObjectId, ProgramStudi> cacheProdi = new HashMap<>();

    public PendaftaranDao() {
        super("pendaftaran");
        for (ProgramStudi p : new ProgramStudiDao().findAll()) {
            cacheProdi.put(p.getId(), p);
        }
    }

    @Override
    protected Document toDocument(Pendaftaran p) {
        return new Document("_id", p.getId())
                .append("noPendaftaran", p.getNoPendaftaran())
                .append("calonMahasiswaId", p.getCalonMahasiswaId())
                .append("jalur", p.getJalur())
                .append("gelombang", p.getGelombang())
                .append("pilihan1Id", p.getPilihan1() == null ? null : p.getPilihan1().getId())
                .append("pilihan2Id", p.getPilihan2() == null ? null : p.getPilihan2().getId())
                .append("status", p.getStatus().name())
                .append("tanggalDaftar", DocUtil.toDate(p.getTanggalDaftar()))
                .append("catatanPanitia", p.getCatatanPanitia());
    }

    @Override
    protected Pendaftaran fromDocument(Document doc) {
        Pendaftaran p = new Pendaftaran();
        p.setId(doc.getObjectId("_id"));
        p.setNoPendaftaran(doc.getString("noPendaftaran"));
        p.setCalonMahasiswaId(doc.getObjectId("calonMahasiswaId"));
        p.setJalur(doc.getString("jalur"));
        p.setGelombang(DocUtil.toInt(doc.get("gelombang")));
        p.setPilihan1(cacheProdi.get(doc.getObjectId("pilihan1Id")));
        p.setPilihan2(cacheProdi.get(doc.getObjectId("pilihan2Id")));
        p.setStatus(StatusPendaftaran.valueOf(doc.getString("status")));
        p.setTanggalDaftar(DocUtil.toLocalDate(doc.getDate("tanggalDaftar")));
        String catatan = doc.getString("catatanPanitia");
        p.setCatatanPanitia(catatan == null ? "" : catatan);
        return p;
    }

    public Pendaftaran findByCalonMahasiswaId(ObjectId calonMahasiswaId) {
        return findOne(Filters.eq("calonMahasiswaId", calonMahasiswaId));
    }

    public List<Pendaftaran> findByStatus(StatusPendaftaran status) {
        return findMany(Filters.eq("status", status.name()));
    }

    /** Membuat nomor pendaftaran berikutnya, contoh: PMB-2027-00129. */
    public String buatNomorBaru() {
        int max = 0;
        for (Pendaftaran p : findAll()) {
            String no = p.getNoPendaftaran();
            if (no != null && no.length() >= 5) {
                try {
                    max = Math.max(max, Integer.parseInt(no.substring(no.length() - 5)));
                } catch (NumberFormatException ignored) {
                    // abaikan nomor yang formatnya tidak sesuai
                }
            }
        }
        int tahun = LocalDate.now().getYear() + 1;
        return String.format("PMB-%d-%05d", tahun, max + 1);
    }
}
