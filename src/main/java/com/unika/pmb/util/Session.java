package com.unika.pmb.util;

import com.unika.pmb.model.Admin;
import com.unika.pmb.model.CalonMahasiswa;
import com.unika.pmb.model.User;

/** Menyimpan pengguna yang sedang login. */
public final class Session {

    private static User currentUser;

    private Session() {
    }

    public static void setUser(User user) {
        currentUser = user;
    }

    public static User getUser() {
        return currentUser;
    }

    public static CalonMahasiswa getCalonMahasiswa() {
        return currentUser instanceof CalonMahasiswa ? (CalonMahasiswa) currentUser : null;
    }

    public static Admin getAdmin() {
        return currentUser instanceof Admin ? (Admin) currentUser : null;
    }

    public static void clear() {
        currentUser = null;
    }
}
