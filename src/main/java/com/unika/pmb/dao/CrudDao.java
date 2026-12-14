package com.unika.pmb.dao;

import org.bson.types.ObjectId;

import java.util.List;

/**
 * Interface operasi CRUD (ABSTRACTION).
 * Setiap DAO wajib menyediakan kelima operasi ini.
 */
public interface CrudDao<T> {

    void insert(T obj);

    T findById(ObjectId id);

    List<T> findAll();

    void update(T obj);

    void delete(ObjectId id);
}
