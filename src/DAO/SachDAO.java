package DAO;

import DTO.SachDTO;
import database.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SachDAO {

    public List<SachDTO> layDanhSachSach() throws SQLException {

        List<SachDTO> danhSach = new ArrayList<>();

        String sql = "SELECT MaSach, TenSach, Gia, "
                   + "SoLuongTon, MoTa, HinhAnh "
                   + "FROM Sach WHERE TrangThai = 1 "
                   + "ORDER BY MaSach";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                SachDTO sach = new SachDTO(
                    rs.getInt("MaSach"),
                    rs.getString("TenSach"),
                    rs.getBigDecimal("Gia"),
                    rs.getInt("SoLuongTon"),
                    rs.getString("MoTa"),
                    rs.getString("HinhAnh")
                );

                danhSach.add(sach);
            }
        }

        return danhSach;
    }
}