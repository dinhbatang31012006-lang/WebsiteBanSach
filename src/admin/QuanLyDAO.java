package admin;

import java.sql.*;
import java.util.*;

public class QuanLyDAO {

    // Xử lý giá trị NULL
    private static String text(ResultSet rs, String column)
            throws SQLException {

        return Objects.toString(rs.getString(column), "");
    }

    // Chuyển trạng thái SQL sang tiếng Việt có dấu
    private static String hienThiTrangThai(String status) {

        return switch (status) {
            case "Cho xac nhan" -> "Chờ xác nhận";
            case "Da xac nhan" -> "Đã xác nhận";
            case "Dang giao" -> "Đang giao";
            case "Hoan thanh" -> "Hoàn thành";
            case "Da huy" -> "Đã hủy";
            default -> status;
        };
    }

    // Chuyển trạng thái giao diện sang dữ liệu SQL
    private static String trangThaiSQL(String status) {

        return switch (status) {
            case "Chờ xác nhận" -> "Cho xac nhan";
            case "Đã xác nhận" -> "Da xac nhan";
            case "Đang giao" -> "Dang giao";
            case "Hoàn thành" -> "Hoan thanh";
            case "Đã hủy" -> "Da huy";
            default -> throw new IllegalArgumentException(
                    "Trạng thái không hợp lệ."
            );
        };
    }

    // Đọc dữ liệu từ SQL Server
    public static void load(AdminData data)
            throws SQLException {

        Map<Integer, AdminData.Customer> customers =
                new LinkedHashMap<>();

        Map<Integer, AdminData.Account> accounts =
                new LinkedHashMap<>();

        Map<Integer, AdminData.Order> orders =
                new LinkedHashMap<>();

        List<AdminData.Line> lines = new ArrayList<>();

        try (Connection conn = ConnectDB.getConnection();
             Statement st = conn.createStatement()) {

            // 1. Đọc khách hàng
            String sql = "SELECT * FROM KhachHang "
                    + "ORDER BY MaKhachHang";

            try (ResultSet rs = st.executeQuery(sql)) {

                while (rs.next()) {

                    int id = rs.getInt("MaKhachHang");

                    customers.put(id,
                        new AdminData.Customer(
                            id,
                            rs.getInt("MaTaiKhoan"),
                            rs.getString("HoTen"),
                            text(rs, "Email"),
                            text(rs, "SoDienThoai"),
                            text(rs, "DiaChi"),
                            text(rs, "NgaySinh"),
                            text(rs, "GioiTinh")
                        )
                    );
                }
            }

            // 2. Đọc tài khoản
            sql = "SELECT MaTaiKhoan, TenDangNhap, "
                    + "VaiTro, TrangThai "
                    + "FROM TaiKhoan ORDER BY MaTaiKhoan";

            try (ResultSet rs = st.executeQuery(sql)) {

                while (rs.next()) {

                    int id = rs.getInt("MaTaiKhoan");

                    accounts.put(id,
                        new AdminData.Account(
                            id,
                            rs.getString("TenDangNhap"),
                            rs.getString("VaiTro"),
                            rs.getBoolean("TrangThai")
                        )
                    );
                }
            }

            // 3. Đọc đơn hàng
            sql = "SELECT * FROM DonHang "
                    + "ORDER BY MaDonHang DESC";

            try (ResultSet rs = st.executeQuery(sql)) {

                while (rs.next()) {

                    int id = rs.getInt("MaDonHang");

                    orders.put(id,
                        new AdminData.Order(
                            id,
                            rs.getInt("MaKhachHang"),
                            rs.getDate("NgayDat").toLocalDate(),
                            text(rs, "DiaChiGiaoHang"),
                            text(rs, "SoDienThoaiNhan"),
                            rs.getBigDecimal("TongTien"),
                            text(rs, "PhuongThucThanhToan"),
                            hienThiTrangThai(
                                rs.getString("TrangThai")
                            )
                        )
                    );
                }
            }

            // 4. Đọc chi tiết đơn hàng
            sql = "SELECT * FROM ChiTietDonHang";

            try (ResultSet rs = st.executeQuery(sql)) {

                while (rs.next()) {

                    lines.add(
                        new AdminData.Line(
                            rs.getInt("MaDonHang"),
                            rs.getInt("MaSach"),
                            rs.getInt("SoLuong"),
                            rs.getBigDecimal("DonGia")
                        )
                    );
                }
            }
        }

        // Cập nhật dữ liệu dùng chung
        data.customers.clear();
        data.customers.putAll(customers);

        data.accounts.clear();
        data.accounts.putAll(accounts);

        data.orders.clear();
        data.orders.putAll(orders);

        data.orderLines.clear();
        data.orderLines.addAll(lines);
    }

    // 5. Cập nhật thông tin khách hàng
    public static void updateKhachHang(
            int ma,
            String ten,
            String email,
            String sdt,
            String diaChi,
            String ngaySinh,
            String gioiTinh
    ) throws SQLException {

        String sql = "UPDATE KhachHang SET "
                + "HoTen = ?, Email = ?, "
                + "SoDienThoai = ?, DiaChi = ?, "
                + "NgaySinh = ?, GioiTinh = ? "
                + "WHERE MaKhachHang = ?";

        try (Connection conn = ConnectDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setNString(1, ten);

            if (email.isBlank()) {
                ps.setNull(2, Types.NVARCHAR);
            } else {
                ps.setNString(2, email);
            }

            ps.setString(3, sdt);
            ps.setNString(4, diaChi);

            if (ngaySinh.isBlank()) {
                ps.setNull(5, Types.DATE);
            } else {
                ps.setDate(5, java.sql.Date.valueOf(ngaySinh));
            }

            ps.setNString(6, gioiTinh);
            ps.setInt(7, ma);

            if (ps.executeUpdate() != 1) {
                throw new SQLException(
                        "Không tìm thấy khách hàng."
                );
            }
        }
    }

    // 6. Khóa hoặc mở khóa tài khoản khách hàng
    public static void updateTaiKhoan(
            int ma,
            boolean trangThai
    ) throws SQLException {

        String sql = "UPDATE TaiKhoan "
                + "SET TrangThai = ? "
                + "WHERE MaTaiKhoan = ? "
                + "AND VaiTro = N'KhachHang'";

        try (Connection conn = ConnectDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setBoolean(1, trangThai);
            ps.setInt(2, ma);

            if (ps.executeUpdate() != 1) {
                throw new SQLException(
                        "Không thể cập nhật tài khoản này."
                );
            }
        }
    }

    // 7. Cập nhật trạng thái đơn hàng
    public static void updateDonHang(
            int ma,
            String trangThai
    ) throws SQLException {

        String sql = "UPDATE DonHang "
                + "SET TrangThai = ? "
                + "WHERE MaDonHang = ?";

        try (Connection conn = ConnectDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setNString(1, trangThaiSQL(trangThai));
            ps.setInt(2, ma);

            if (ps.executeUpdate() != 1) {
                throw new SQLException(
                        "Không tìm thấy đơn hàng."
                );
            }
        }
    }
}