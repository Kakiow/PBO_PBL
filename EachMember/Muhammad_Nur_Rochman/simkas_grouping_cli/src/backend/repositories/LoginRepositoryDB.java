package backend.repositories;

import backend.Database;
import backend.entities.Pengguna;
import backend.interfaces.LoginRepository;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LoginRepositoryDB implements LoginRepository {

    @Override
    public Pengguna cariBerdasarkanEmail(String email) throws SQLException {
        String sql = "SELECT id, nama, email, hash_kata_sandi, apakah_aktif "
                + "FROM pengguna WHERE email = ?";

        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Pengguna(
                            rs.getInt("id"),
                            rs.getString("nama"),
                            rs.getString("email"),
                            rs.getString("hash_kata_sandi"),
                            rs.getBoolean("apakah_aktif"));
                }
            }
        }
        return null;
    }

    @Override
    public Pengguna daftarkan(String nama, String email, String hashKataSandi)
            throws SQLException {
        String sql = "INSERT INTO pengguna "
                + "(nama, email, hash_kata_sandi, apakah_aktif) "
                + "VALUES (?, ?, ?, TRUE) RETURNING id";

        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setString(2, email);
            ps.setString(3, hashKataSandi);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Pengguna(
                            rs.getInt("id"), nama, email, hashKataSandi, true);
                }
            }
        }
        return null;
    }
}
