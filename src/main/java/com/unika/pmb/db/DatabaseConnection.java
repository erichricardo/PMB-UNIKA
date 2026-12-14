package com.unika.pmb.db;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

/**
 * Koneksi tunggal ke MongoDB (pola Singleton).
 * Hanya ada satu objek koneksi yang dipakai bersama oleh semua DAO.
 */
public final class DatabaseConnection {

    private static final String CONNECTION_URI = "mongodb://localhost:27017";
    private static final String DATABASE_NAME = "db_pmb_unika";

    private static DatabaseConnection instance;

    private final MongoClient client;
    private final MongoDatabase database;

    private DatabaseConnection() {
        this.client = MongoClients.create(CONNECTION_URI);
        this.database = client.getDatabase(DATABASE_NAME);
    }

    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    public MongoDatabase getDatabase() {
        return database;
    }

    public void close() {
        client.close();
    }
}
