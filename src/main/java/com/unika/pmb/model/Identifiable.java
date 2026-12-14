package com.unika.pmb.model;

import org.bson.types.ObjectId;

/**
 * Kontrak untuk semua objek yang memiliki id (ObjectId) di MongoDB.
 * Dipakai oleh AbstractMongoDao agar operasi CRUD bisa dibuat umum (abstraction).
 */
public interface Identifiable {
    ObjectId getId();

    void setId(ObjectId id);
}
