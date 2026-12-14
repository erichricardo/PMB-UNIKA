package com.unika.pmb.dao;

import com.mongodb.client.model.Filters;
import com.unika.pmb.model.CalonMahasiswa;
import com.unika.pmb.util.DocUtil;
import org.bson.Document;
import org.bson.types.ObjectId;

/**
 * Akses collection calonMahasiswa (biodata).
 * _id dokumen = biodataId, sedangkan userId merujuk ke collection users.
 */
public class CalonMahasiswaDao extends AbstractMongoDao<CalonMahasiswa> {

    public CalonMahasiswaDao() {
        super("calonMahasiswa");
    }

    @Override
    protected ObjectId idOf(CalonMahasiswa cm) {
        return cm.getBiodataId();
    }

    @Override
    protected void assignId(CalonMahasiswa cm, ObjectId id) {
        cm.setBiodataId(id);
    }

    @Override
    protected Document toDocument(CalonMahasiswa cm) {
        return new Document("_id", cm.getBiodataId())
                .append("userId", cm.getId())
                .append("nama", cm.getNama())
                .append("nik", cm.getNik())
                .append("tempatLahir", cm.getTempatLahir())
                .append("tanggalLahir", DocUtil.toDate(cm.getTanggalLahir()))
                .append("jenisKelamin", cm.getJenisKelamin())
                .append("agama", cm.getAgama())
                .append("noHp", cm.getNoHp())
                .append("alamat", cm.getAlamat())
                .append("asalSekolah", cm.getAsalSekolah())
                .append("jurusan", cm.getJurusan())
                .append("tahunLulus", cm.getTahunLulus())
                .append("nilaiRapor", cm.getNilaiRapor());
    }

    @Override
    protected CalonMahasiswa fromDocument(Document doc) {
        CalonMahasiswa cm = new CalonMahasiswa();
        isiDariDokumen(cm, doc);
        return cm;
    }

    private void isiDariDokumen(CalonMahasiswa cm, Document doc) {
        cm.setBiodataId(doc.getObjectId("_id"));
        cm.setId(doc.getObjectId("userId"));
        cm.setNama(doc.getString("nama"));
        cm.setNik(doc.getString("nik"));
        cm.setTempatLahir(doc.getString("tempatLahir"));
        cm.setTanggalLahir(DocUtil.toLocalDate(doc.getDate("tanggalLahir")));
        cm.setJenisKelamin(doc.getString("jenisKelamin"));
        cm.setAgama(doc.getString("agama"));
        cm.setNoHp(doc.getString("noHp"));
        cm.setAlamat(doc.getString("alamat"));
        cm.setAsalSekolah(doc.getString("asalSekolah"));
        cm.setJurusan(doc.getString("jurusan"));
        cm.setTahunLulus(DocUtil.toInt(doc.get("tahunLulus")));
        cm.setNilaiRapor(DocUtil.toDouble(doc.get("nilaiRapor")));
    }

    public CalonMahasiswa findByUserId(ObjectId userId) {
        return findOne(Filters.eq("userId", userId));
    }

    /** Melengkapi objek CalonMahasiswa yang sedang login dengan biodatanya. */
    public void lengkapiBiodata(CalonMahasiswa cm) {
        Document doc = collection.find(Filters.eq("userId", cm.getId())).first();
        if (doc != null) {
            String email = cm.getEmail();
            isiDariDokumen(cm, doc);
            cm.setEmail(email);
        }
    }
}
