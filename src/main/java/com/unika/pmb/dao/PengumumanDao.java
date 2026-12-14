package com.unika.pmb.dao;

import com.mongodb.client.model.Filters;
import com.unika.pmb.model.Pengumuman;
import com.unika.pmb.util.DocUtil;
import org.bson.Document;

import java.util.Comparator;
import java.util.List;

/** Akses collection pengumuman. */
public class PengumumanDao extends AbstractMongoDao<Pengumuman> {

    public PengumumanDao() {
        super("pengumuman");
    }

    @Override
    protected Document toDocument(Pengumuman p) {
        return new Document("_id", p.getId())
                .append("judul", p.getJudul())
                .append("kategori", p.getKategori())
                .append("isi", p.getIsi())
                .append("tanggalTerbit", DocUtil.toDate(p.getTanggalTerbit()))
                .append("status", p.getStatus())
                .append("adminId", p.getAdminId());
    }

    @Override
    protected Pengumuman fromDocument(Document doc) {
        Pengumuman p = new Pengumuman();
        p.setId(doc.getObjectId("_id"));
        p.setJudul(doc.getString("judul"));
        p.setKategori(doc.getString("kategori"));
        p.setIsi(doc.getString("isi"));
        p.setTanggalTerbit(DocUtil.toLocalDate(doc.getDate("tanggalTerbit")));
        p.setStatus(doc.getString("status"));
        p.setAdminId(doc.getObjectId("adminId"));
        return p;
    }

    /** Semua pengumuman, terbaru di atas. */
    public List<Pengumuman> findSemuaTerbaru() {
        List<Pengumuman> list = findAll();
        list.sort(Comparator.comparing(Pengumuman::getTanggalTerbit,
                Comparator.nullsLast(Comparator.reverseOrder())));
        return list;
    }

    /** Hanya pengumuman yang sudah terbit, terbaru di atas. */
    public List<Pengumuman> findTerbit() {
        List<Pengumuman> list = findMany(Filters.eq("status", Pengumuman.TERBIT));
        list.sort(Comparator.comparing(Pengumuman::getTanggalTerbit,
                Comparator.nullsLast(Comparator.reverseOrder())));
        return list;
    }
}
