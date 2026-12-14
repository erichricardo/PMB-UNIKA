package com.unika.pmb.model;

import com.unika.pmb.util.PasswordUtil;
import org.bson.types.ObjectId;

import java.time.LocalDateTime;

/**
 * Class abstract induk semua pengguna (ABSTRACTION + INHERITANCE).
 * Atribut dibuat private dan diakses lewat getter/setter (ENCAPSULATION).
 */
public abstract class User implements Identifiable {

    private ObjectId id;
    private String nama;
    private String email;
    private String passwordHash;
    private LocalDateTime createdAt;

    protected User() {
        this.createdAt = LocalDateTime.now();
    }

    protected User(String nama, String email, String password) {
        this();
        this.nama = nama;
        this.email = email;
        this.passwordHash = PasswordUtil.hash(password);
    }

    /** Mengecek password yang diketik dengan hash yang tersimpan. */
    public boolean cekPassword(String password) {
        return passwordHash != null && passwordHash.equals(PasswordUtil.hash(password));
    }

    /** POLYMORPHISM: setiap turunan mengembalikan peran yang berbeda. */
    public abstract String getRole();

    /** POLYMORPHISM: setiap turunan membuka dashboard yang berbeda. */
    public abstract String getDashboardPath();

    @Override
    public ObjectId getId() { return id; }

    @Override
    public void setId(ObjectId id) { this.id = id; }

    public String getNama() { return nama; }

    public void setNama(String nama) { this.nama = nama; }

    public String getEmail() { return email; }

    public void setEmail(String email) { this.email = email; }

    public String getPasswordHash() { return passwordHash; }

    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
