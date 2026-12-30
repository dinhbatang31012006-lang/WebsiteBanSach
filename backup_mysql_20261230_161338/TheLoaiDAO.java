
package admin;

import java.sql.*;
import java.util.*;

public class TheLoaiDAO {

    // Hien thi danh sach the loai
    public static Object[][] getAll() throws SQLException {

        String sql = "SELECT t.MaTheLoai, t.TenTheLoai, "
                + "t.MoTa, COUNT(s.MaSach) AS SoSach "
                + "FROM TheLoai t "
                + "LEFT JOIN Sach s "
                + "ON t.MaTheLoai = s.MaTheLoai "
                + "GROUP BY t.MaTheLoai, t.TenTheLoai, t.MoTa "
                + "ORDER BY t.MaTheLoai";

        List<Object[]> list = new ArrayList<>();

        try (Connection conn = ConnectDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                list.add(new Object[]{
                    rs.getInt("MaTheLoai"),
                    rs.getString("TenTheLoai"),
                    rs.getString("MoTa"),
                    rs.getInt("SoSach")
                });

            }
        }

        return list.toArray(new Object[0][]);
    }

    // Them the loai
    public static void insert(String ten, String mota)
            throws SQLException {

        String sql = "INSERT INTO TheLoai "
                + "(TenTheLoai, MoTa) VALUES (?, ?)";

        try (Connection conn = ConnectDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setNString(1, ten);
            ps.setNString(2, mota);

            ps.executeUpdate();
        }
    }

    // Sua the loai
    public static void update(int ma, String ten, String mota)
            throws SQLException {

        String sql = "UPDATE TheLoai "
                + "SET TenTheLoai = ?, MoTa = ? "
                + "WHERE MaTheLoai = ?";

        try (Connection conn = ConnectDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setNString(1, ten);
            ps.setNString(2, mota);
            ps.setInt(3, ma);

            ps.executeUpdate();
        }
    }

    // Xoa the loai
    public static void delete(int ma)
            throws SQLException {

        String sql = "DELETE FROM TheLoai "
                + "WHERE MaTheLoai = ?";

        try (Connection conn = ConnectDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, ma);

            ps.executeUpdate();
        }
    }
}
