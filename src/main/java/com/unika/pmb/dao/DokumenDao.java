package com.unika.pmb.dao;

import com.mongodb.client.model.Filters;
import com.unika.pmb.model.Dokumen;
import com.unika.pmb.util.DocUtil;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.List;

/** Akses collection dokumen. */
public class DokumenDao extends AbstractMongoDao<Dokumen> {

    public DokumenDao() {
        super("dokumen");
    }

    @Override
    protected Document toDocument(Dokumen d) {
        return new Document("_id", d.getId())
                .append("pendaftaranId", d.getPendaftaranId())
                .append("jenis", d.getJenis())
                .append("namaFile", d.getNamaFile())
                .append("path", d.getPath())
                .append("statusVerifikasi", d.getStatusVerifikasi())
                .append("catatan", d.getCatatan())
                .append("tanggalUnggah", DocUtil.toDate(d.getTanggalUnggah()));
    }

    @Override
    protected Dokumen fromDocument(Document doc) {
        Dokumen d = new Dokumen();
        d.setId(doc.getObjectId("_id"));
        d.setPendaftaranId(doc.getObjectId("pendaftaranId"));
        d.setJenis(doc.getString("jenis"));
        d.setNamaFile(doc.getString("namaFile"));
        d.setPath(doc.getString("path"));
        d.setStatusVerifikasi(doc.getString("statusVerifikasi"));
        d.setCatatan(doc.getString("catatan"));
        d.setTanggalUnggah(DocUtil.toLocalDate(doc.getDate("tanggalUnggah")));
        return d;
    }

    public List<Dokumen> findByPendaftaranId(ObjectId pendaftaranId) {
        return findMany(Filters.eq("pendaftaranId", pendaftaranId));
    }

    public void deleteByPendaftaranId(ObjectId pendaftaranId) {
        collection.deleteMany(Filters.eq("pendaftaranId", pendaftaranId));
    }
}
