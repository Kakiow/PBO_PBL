package backend.interfaces;

import backend.entities.Pengguna;
import java.sql.SQLException;

public interface LoginRepository {
    Pengguna cariBerdasarkanEmail(String email) throws SQLException;
    Pengguna daftarkan(String nama, String email, String hashKataSandi) throws SQLException;
}
