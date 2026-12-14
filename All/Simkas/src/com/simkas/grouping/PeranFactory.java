package com.simkas.grouping;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public class PeranFactory {
    private static final Map<String, Supplier<Peran>> daftarPeran = new HashMap<>();

    static {
        daftarPeran.put("Admin", Admin::new);
        daftarPeran.put("Bendahara", Bendahara::new);
        daftarPeran.put("Anggota", Anggota::new);
    }

    public static Peran buatPeran(String namaPeran) {
        Supplier<Peran> pembuat = daftarPeran.get(namaPeran);
        if (pembuat == null) {
            throw new IllegalArgumentException("Peran tidak valid: " + namaPeran);
        }
        return pembuat.get();
    }
}
