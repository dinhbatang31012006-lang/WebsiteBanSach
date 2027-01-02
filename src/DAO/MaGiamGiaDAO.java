package DAO;

import DTO.MaGiamGiaDTO;
import database.DBConnection;
import java.sql.*;

public class MaGiamGiaDAO {

    public MaGiamGiaDTO kiemTraMa(
            int maTaiKhoan, String maCode)
            throws SQLException {

        String sql =
            "SELECT m.MaCode, m.PhanTram, "
            + "m.GioiHan - COALESCE(s.SoLanDaDung, 0) AS ConLai "
            + "FROM MaGiamGia m "
            + "LEFT JOIN LuotSuDungMaGiamGia s "
            + "ON m.MaCode = s.MaCode "
            + "AND s.MaTaiKhoan = ? "
            + "WHERE m.MaCode = ? AND m.TrangThai = 1";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, maTaiKhoan);
            ps.setString(2, maCode);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return new MaGiamGiaDTO(
                        rs.getString("MaCode"),
                        rs.getBigDecimal("PhanTram"),
                        Math.max(0, rs.getInt("ConLai"))
                    );
                }
            }
        }

        return null;
    }
}