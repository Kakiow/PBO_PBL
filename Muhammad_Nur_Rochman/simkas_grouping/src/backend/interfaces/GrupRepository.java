package backend.interfaces;

import backend.entities.Grup;
import backend.entities.AnggotaGrup;
import java.sql.SQLException;
import java.util.ArrayList;

public interface GrupRepository {

    ArrayList<Grup> getGrupPengguna(int idPengguna) throws SQLException;

    Grup getGrup(int idGrup) throws SQLException;

    void tambahGrup(Grup grup, int idPengguna) throws SQLException;

    void gabungGrup(String kodeGrup, int idPengguna) throws SQLException;

    void ubahGrup(Grup grup) throws SQLException;

    ArrayList<AnggotaGrup> getAnggota(int idGrup) throws SQLException;

    void ubahPeran(int idAnggotaGrup, String peran) throws SQLException;

    void hapusAnggota(int idAnggotaGrup) throws SQLException;

    void hapusGrup(int idGrup) throws SQLException;
}
