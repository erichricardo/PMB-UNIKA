package com.unika.pmb.dao;

import com.mongodb.client.model.Filters;
import com.unika.pmb.model.Admin;
import com.unika.pmb.model.CalonMahasiswa;
import com.unika.pmb.model.User;
import com.unika.pmb.util.DocUtil;
import org.bson.Document;

/** Akses collection users. */
public class UserDao extends AbstractMongoDao<User> {

    public UserDao() {
        super("users");
    }

    @Override
    protected Document toDocument(User user) {
        Document doc = new Document("_id", user.getId())
                .append("nama", user.getNama())
                .append("email", user.getEmail())
                .append("passwordHash", user.getPasswordHash())
                .append("role", user.getRole())
                .append("createdAt", DocUtil.toDate(user.getCreatedAt()));
        if (user instanceof Admin) {
            doc.append("jabatan", ((Admin) user).getJabatan());
        }
        return doc;
    }

    /** Membuat objek Admin atau CalonMahasiswa sesuai role (POLYMORPHISM). */
    @Override
    protected User fromDocument(Document doc) {
        User user;
        if ("ADMIN".equals(doc.getString("role"))) {
            Admin admin = new Admin();
            admin.setJabatan(doc.getString("jabatan"));
            user = admin;
        } else {
            user = new CalonMahasiswa();
        }
        user.setId(doc.getObjectId("_id"));
        user.setNama(doc.getString("nama"));
        user.setEmail(doc.getString("email"));
        user.setPasswordHash(doc.getString("passwordHash"));
        user.setCreatedAt(DocUtil.toLocalDateTime(doc.getDate("createdAt")));
        return user;
    }

    public User findByEmail(String email) {
        return findOne(Filters.eq("email", email.trim().toLowerCase()));
    }

    public boolean emailSudahAda(String email) {
        return findByEmail(email) != null;
    }
}
