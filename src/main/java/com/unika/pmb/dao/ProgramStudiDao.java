package com.unika.pmb.dao;

import com.unika.pmb.model.ProgramStudi;
import com.unika.pmb.util.DocUtil;
import org.bson.Document;

/** Akses collection programStudi. */
public class ProgramStudiDao extends AbstractMongoDao<ProgramStudi> {

    public ProgramStudiDao() {
        super("programStudi");
    }

    @Override
    protected Document toDocument(ProgramStudi p) {
        return new Document("_id", p.getId())
                .append("kode", p.getKode())
                .append("nama", p.getNama())
                .append("fakultas", p.getFakultas())
                .append("jenjang", p.getJenjang())
                .append("kuota", p.getKuota());
    }

    @Override
    protected ProgramStudi fromDocument(Document doc) {
        ProgramStudi p = new ProgramStudi(doc.getString("kode"), doc.getString("nama"),
                doc.getString("fakultas"), doc.getString("jenjang"), DocUtil.toInt(doc.get("kuota")));
        p.setId(doc.getObjectId("_id"));
        return p;
    }
}
