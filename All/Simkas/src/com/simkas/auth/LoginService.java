package com.simkas.auth;

import java.sql.SQLException;
import org.mindrot.jbcrypt.BCrypt;

public class LoginService {
    private final LoginRepository loginRepository;

    public LoginService(LoginRepository loginRepository) {
        if (loginRepository == null) {
            throw new IllegalArgumentException("LoginRepository wajib diberikan.");
        }
        this.loginRepository = loginRepository;
    }

    public Pengguna login(String email, String password) throws SQLException {
        if (email == null || email.trim().isEmpty() || password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Email dan password harus diisi.");
        }

        Pengguna pengguna = loginRepository.cariBerdasarkanEmail(email.trim());
        if (pengguna == null || !pengguna.isAktif()) {
            throw new IllegalArgumentException("Email atau password salah, atau akun tidak aktif.");
        }

        String hash = pengguna.getHashKataSandi();
        if (hash == null || hash.isEmpty()) {
            throw new IllegalArgumentException("Email atau password salah, atau akun tidak aktif.");
        }
        if (hash.startsWith("$2y$") || hash.startsWith("$2b$")) {
            hash = "$2a$" + hash.substring(4);
        }

        boolean cocok;
        try {
            cocok = BCrypt.checkpw(password, hash);
        } catch (IllegalArgumentException e) {
            cocok = false;
        }

        if (!cocok) {
            throw new IllegalArgumentException("Email atau password salah, atau akun tidak aktif.");
        }
        return pengguna;
    }

    public Pengguna register(String nama, String email, String password, String konfirmasi) throws SQLException {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama harus diisi.");
        }
        if (email == null || !email.trim().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException("Format email tidak valid.");
        }
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("Password minimal 6 karakter.");
        }
        if (!password.equals(konfirmasi)) {
            throw new IllegalArgumentException("Konfirmasi password tidak sama.");
        }

        String emailBersih = email.trim();
        if (loginRepository.cariBerdasarkanEmail(emailBersih) != null) {
            throw new IllegalArgumentException("Email sudah terdaftar.");
        }

        String hash = BCrypt.hashpw(password, BCrypt.gensalt());
        return loginRepository.daftarkan(nama.trim(), emailBersih, hash);
    }
}
