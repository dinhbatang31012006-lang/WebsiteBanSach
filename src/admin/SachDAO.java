package admin;

import java.sql.*;
import java.util.*;

public class SachDAO {

    // Xử lý dữ liệu NULL
    static String text(ResultSet rs, String col)
            throws SQLException {
        return Objects.toString(rs.getString(col), "");
    }

    // Đọc dữ liệu từ SQL Server
    static void load(AdminData data) throws SQLException {

        Map<Integer, AdminData.Category> categories = new LinkedHashMap<>();
        Map<Integer, String> publishers = new LinkedHashMap<>();
        Map<Integer, String> authors = new LinkedHashMap<>();
        Map<Integer, AdminData.Book> books = new LinkedHashMap<>();
        Map<Integer, Set<Integer>> bookAuthors = new LinkedHashMap<>();

        try (Connection conn = ConnectDB.getConnection();
             Statement st = conn.createStatement()) {

            // Lấy danh sách thể loại
            String sql = "SELECT * FROM TheLoai ORDER BY MaTheLoai";

            try (ResultSet rs = st.executeQuery(sql)) {
                while (rs.next()) {

                    int id = rs.getInt("MaTheLoai");

                    categories.put(id, new AdminData.Category(
                            id,
                            rs.getString("TenTheLoai"),
                            text(rs, "MoTa")
                    ));
                }
            }

            // Lấy danh sách nhà xuất bản
            sql = "SELECT MaNXB, TenNXB FROM NhaXuatBan ORDER BY MaNXB";

            try (ResultSet rs = st.executeQuery(sql)) {
                while (rs.next()) {
                    publishers.put(
                            rs.getInt("MaNXB"),
                            rs.getString("TenNXB")
                    );
                }
            }

            // Lấy danh sách tác giả
            sql = "SELECT MaTacGia, TenTacGia FROM TacGia ORDER BY MaTacGia";

            try (ResultSet rs = st.executeQuery(sql)) {
                while (rs.next()) {
                    authors.put(
                            rs.getInt("MaTacGia"),
                            rs.getString("TenTacGia")
                    );
                }
            }

            // Lấy danh sách sách
            sql = "SELECT * FROM Sach ORDER BY MaSach";

            try (ResultSet rs = st.executeQuery(sql)) {
                while (rs.next()) {

                    int id = rs.getInt("MaSach");

                    books.put(id, new AdminData.Book(
                            id,
                            rs.getString("TenSach"),
                            rs.getInt("MaTheLoai"),
                            rs.getInt("MaNXB"),
                            text(rs, "ISBN"),
                            rs.getInt("NamXuatBan"),
                            rs.getBigDecimal("Gia"),
                            rs.getInt("SoLuongTon"),
                            text(rs, "MoTa"),
                            text(rs, "HinhAnh"),
                            rs.getBoolean("TrangThai")
                    ));
                }
            }

            // Lấy liên kết sách và tác giả
            sql = "SELECT MaSach, MaTacGia FROM Sach_TacGia";

            try (ResultSet rs = st.executeQuery(sql)) {
                while (rs.next()) {

                    bookAuthors.computeIfAbsent(
                            rs.getInt("MaSach"),
                            k -> new LinkedHashSet<>()
                    ).add(rs.getInt("MaTacGia"));
                }
            }
        }

        data.categories.clear();
        data.categories.putAll(categories);

        data.publishers.clear();
        data.publishers.putAll(publishers);

        data.authors.clear();
        data.authors.putAll(authors);

        data.books.clear();
        data.books.putAll(books);

        data.bookAuthors.clear();
        data.bookAuthors.putAll(bookAuthors);
    }

    // Thêm và sửa sách
    static void save(AdminData.Book b,
                     Set<Integer> authors,
                     boolean edit) throws SQLException {

        String sql;

        if (edit) {

            sql = "UPDATE Sach SET TenSach=?, MaTheLoai=?, "
                    + "MaNXB=?, ISBN=?, NamXuatBan=?, Gia=?, "
                    + "SoLuongTon=?, MoTa=?, HinhAnh=?, "
                    + "TrangThai=? WHERE MaSach=?";

        } else {

            sql = "INSERT INTO Sach "
                    + "(TenSach, MaTheLoai, MaNXB, ISBN, "
                    + "NamXuatBan, Gia, SoLuongTon, MoTa, "
                    + "HinhAnh, TrangThai) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        }

        try (Connection conn = ConnectDB.getConnection()) {

            conn.setAutoCommit(false);

            try {

                int id = b.id;

                try (PreparedStatement ps = conn.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setNString(1, b.name);
                    ps.setInt(2, b.category);

                    if (b.publisher == 0) {
                        ps.setNull(3, Types.INTEGER);
                    } else {
                        ps.setInt(3, b.publisher);
                    }

                    if (b.isbn.isBlank()) {
                        ps.setNull(4, Types.VARCHAR);
                    } else {
                        ps.setString(4, b.isbn);
                    }

                    if (b.year == 0) {
                        ps.setNull(5, Types.INTEGER);
                    } else {
                        ps.setInt(5, b.year);
                    }

                    ps.setBigDecimal(6, b.price);
                    ps.setInt(7, b.stock);
                    ps.setNString(8, b.description);
                    ps.setNString(9, b.image);
                    ps.setBoolean(10, b.active);

                    if (edit) {
                        ps.setInt(11, id);
                    }

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException("Không lưu được sách.");
                    }

                    if (!edit) {

                        try (ResultSet rs = ps.getGeneratedKeys()) {

                            if (rs.next()) {
                                id = rs.getInt(1);
                            } else {
                                throw new SQLException(
                                        "Không lấy được mã sách."
                                );
                            }
                        }
                    }
                }

                // Xóa liên kết tác giả cũ khi sửa
                if (edit) {

                    String deleteSQL =
                            "DELETE FROM Sach_TacGia WHERE MaSach=?";

                    try (PreparedStatement ps =
                            conn.prepareStatement(deleteSQL)) {

                        ps.setInt(1, id);
                        ps.executeUpdate();
                    }
                }

                // Thêm liên kết tác giả
                String insertSQL =
                        "INSERT INTO Sach_TacGia "
                        + "(MaSach, MaTacGia) VALUES (?, ?)";

                try (PreparedStatement ps =
                        conn.prepareStatement(insertSQL)) {

                    for (int author : authors) {

                        ps.setInt(1, id);
                        ps.setInt(2, author);
                        ps.addBatch();
                    }

                    if (!authors.isEmpty()) {
                        ps.executeBatch();
                    }
                }

                conn.commit();

            } catch (SQLException | RuntimeException ex) {

                conn.rollback();
                throw ex;
            }
        }
    }

    // Ngừng bán sách
    static void stop(int id) throws SQLException {

        String sql = "UPDATE Sach SET TrangThai = 0 "
                + "WHERE MaSach = ?";

        try (Connection conn = ConnectDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            if (ps.executeUpdate() != 1) {
                throw new SQLException("Không tìm thấy sách.");
            }
        }
    }
}