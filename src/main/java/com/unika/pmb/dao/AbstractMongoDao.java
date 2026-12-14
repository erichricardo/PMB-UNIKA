package com.unika.pmb.dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.unika.pmb.db.DatabaseConnection;
import com.unika.pmb.model.Identifiable;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementasi umum CRUD ke MongoDB (ABSTRACTION).
 * Turunannya cukup menjelaskan cara mengubah objek menjadi Document dan sebaliknya
 * dengan meng-override toDocument() dan fromDocument() (POLYMORPHISM).
 */
public abstract class AbstractMongoDao<T extends Identifiable> implements CrudDao<T> {

    protected final MongoCollection<Document> collection;

    protected AbstractMongoDao(String namaCollection) {
        this.collection = DatabaseConnection.getInstance().getDatabase().getCollection(namaCollection);
    }

    /** Mengubah objek Java menjadi dokumen MongoDB. */
    protected abstract Document toDocument(T obj);

    /** Mengubah dokumen MongoDB menjadi objek Java. */
    protected abstract T fromDocument(Document doc);

    /** Id yang dipakai sebagai _id dokumen. Bisa di-override oleh turunan. */
    protected ObjectId idOf(T obj) {
        return obj.getId();
    }

    protected void assignId(T obj, ObjectId id) {
        obj.setId(id);
    }

    @Override
    public void insert(T obj) {
        if (idOf(obj) == null) {
            assignId(obj, new ObjectId());
        }
        collection.insertOne(toDocument(obj));
    }

    @Override
    public T findById(ObjectId id) {
        return findOne(Filters.eq("_id", id));
    }

    @Override
    public List<T> findAll() {
        return findMany(new Document());
    }

    @Override
    public void update(T obj) {
        collection.replaceOne(Filters.eq("_id", idOf(obj)), toDocument(obj));
    }

    @Override
    public void delete(ObjectId id) {
        collection.deleteOne(Filters.eq("_id", id));
    }

    protected T findOne(Bson filter) {
        Document doc = collection.find(filter).first();
        return doc == null ? null : fromDocument(doc);
    }

    protected List<T> findMany(Bson filter) {
        List<T> hasil = new ArrayList<>();
        for (Document doc : collection.find(filter)) {
            hasil.add(fromDocument(doc));
        }
        return hasil;
    }
}
