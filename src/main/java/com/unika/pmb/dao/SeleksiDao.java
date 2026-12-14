package com.unika.pmb.dao;

import com.mongodb.client.model.Filters;
import com.unika.pmb.model.Seleksi;
import com.unika.pmb.util.DocUtil;
import org.bson.Document;
import org.bson.types.ObjectId;

/** Akses collection seleksi. */
public class SeleksiDao extends AbstractMongoDao<Seleksi> {

    public SeleksiDao() {
        super("seleksi");
    }

    @Override
    protected Document toDocument(Seleksi s) {
        return new Document("_id", s.getId())
                .append("pendaftaranId", s.getPendaftaranId())
                .append("nilaiTes", s.getNilaiTes())
                .append("nilaiRapor", s.getNilaiRapor())
                .append("nilaiTotal", s.hitungNilaiTotal())
                .append("hasil", s.getHasil())
                .append("tanggalDinilai", DocUtil.toDate(s.getTanggalDinilai()));
    }

    @Override
    protected Seleksi fromDocument(Document doc) {
        Seleksi s = new Seleksi();
        s.setId(doc.getObjectId("_id"));
        s.setPendaftaranId(doc.getObjectId("pendaftaranId"));
        s.setNilaiTes(DocUtil.toDouble(doc.get("nilaiTes")));
        s.setNilaiRapor(DocUtil.toDouble(doc.get("nilaiRapor")));
        s.setHasil(doc.getString("hasil"));
        s.setTanggalDinilai(DocUtil.toLocalDate(doc.getDate("tanggalDinilai")));
        return s;
    }

    public Seleksi findByPendaftaranId(ObjectId pendaftaranId) {
        return findOne(Filters.eq("pendaftaranId", pendaftaranId));
    }

    public void deleteByPendaftaranId(ObjectId pendaftaranId) {
        collection.deleteMany(Filters.eq("pendaftaranId", pendaftaranId));
    }
}
