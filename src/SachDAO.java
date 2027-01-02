import java.sql.*;
import java.util.*;

public class SachDAO {
    static String text(ResultSet r, String col) throws SQLException {
        return Objects.toString(r.getString(col), "");
    }
    static void load(AdminData d) throws SQLException {
        AdminData temp = new AdminData();
        temp.categories.clear(); temp.publishers.clear(); temp.authors.clear();
        temp.books.clear(); temp.bookAuthors.clear();
        try (Connection c = AdminConnectDB.getConnection(); Statement s = c.createStatement()) {
            try (ResultSet r = s.executeQuery("SELECT * FROM TheLoai ORDER BY MaTheLoai")) {
                while(r.next()) { int id=r.getInt("MaTheLoai"); temp.categories.put(id,new AdminData.Category(id,r.getString("TenTheLoai"),text(r,"MoTa"))); }
            }
            try (ResultSet r=s.executeQuery("SELECT MaNXB,TenNXB FROM NhaXuatBan ORDER BY MaNXB")) {
                while(r.next()) temp.publishers.put(r.getInt(1),r.getString(2));
            }
            try (ResultSet r=s.executeQuery("SELECT MaTacGia,TenTacGia FROM TacGia ORDER BY MaTacGia")) {
                while(r.next()) temp.authors.put(r.getInt(1),r.getString(2));
            }
            try (ResultSet r=s.executeQuery("SELECT * FROM Sach ORDER BY MaSach")) {
                while(r.next()) { int id=r.getInt("MaSach"); temp.books.put(id,new AdminData.Book(id,r.getString("TenSach"),r.getInt("MaTheLoai"),r.getInt("MaNXB"),text(r,"ISBN"),r.getInt("NamXuatBan"),r.getBigDecimal("Gia"),r.getInt("SoLuongTon"),text(r,"MoTa"),text(r,"HinhAnh"),r.getBoolean("TrangThai"))); }
            }
            try (ResultSet r=s.executeQuery("SELECT MaSach,MaTacGia FROM Sach_TacGia")) {
                while(r.next()) temp.bookAuthors.computeIfAbsent(r.getInt(1),k->new LinkedHashSet<>()).add(r.getInt(2));
            }
        }
        d.categories.clear(); d.categories.putAll(temp.categories);
        d.publishers.clear(); d.publishers.putAll(temp.publishers);
        d.authors.clear(); d.authors.putAll(temp.authors);
        d.books.clear(); d.books.putAll(temp.books);
        d.bookAuthors.clear(); d.bookAuthors.putAll(temp.bookAuthors);
    }
    static void save(AdminData.Book b, Set<Integer> authors, boolean edit) throws SQLException {
        String sql=edit ? "UPDATE Sach SET TenSach=?,MaTheLoai=?,MaNXB=?,ISBN=?,NamXuatBan=?,Gia=?,SoLuongTon=?,MoTa=?,HinhAnh=?,TrangThai=? WHERE MaSach=?" : "INSERT INTO Sach(TenSach,MaTheLoai,MaNXB,ISBN,NamXuatBan,Gia,SoLuongTon,MoTa,HinhAnh,TrangThai) VALUES(?,?,?,?,?,?,?,?,?,?)";
        try(Connection c=AdminConnectDB.getConnection()) {
            c.setAutoCommit(false);
            try {
                int id=b.id;
                try(PreparedStatement p=c.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)) {
                    p.setString(1,b.name); p.setInt(2,b.category);
                    if(b.publisher==0)p.setNull(3,Types.INTEGER);else p.setInt(3,b.publisher);
                    if(b.isbn.isBlank())p.setNull(4,Types.VARCHAR);else p.setString(4,b.isbn);
                    if(b.year==0)p.setNull(5,Types.INTEGER);else p.setInt(5,b.year);
                    p.setBigDecimal(6,b.price);p.setInt(7,b.stock);p.setString(8,b.description);p.setString(9,b.image);p.setBoolean(10,b.active);
                    if(edit)p.setInt(11,id);
                    if(p.executeUpdate()!=1)throw new SQLException("Không tìm thấy sách cần lưu.");
                    if(!edit)try(ResultSet r=p.getGeneratedKeys()){if(!r.next())throw new SQLException("Không lấy được mã sách.");id=r.getInt(1);}
                }
                try(PreparedStatement p=c.prepareStatement("DELETE FROM Sach_TacGia WHERE MaSach=?")){p.setInt(1,id);p.executeUpdate();}
                try(PreparedStatement p=c.prepareStatement("INSERT INTO Sach_TacGia(MaSach,MaTacGia) VALUES(?,?)")){
                    for(int a:authors){p.setInt(1,id);p.setInt(2,a);p.addBatch();}p.executeBatch();
                }
                c.commit();
            }catch(SQLException | RuntimeException e){c.rollback();throw e;}
        }
    }
    static void stop(int id) throws SQLException {
        try(Connection c=AdminConnectDB.getConnection();PreparedStatement p=c.prepareStatement("UPDATE Sach SET TrangThai=0 WHERE MaSach=?")){
            p.setInt(1,id);if(p.executeUpdate()!=1)throw new SQLException("Không tìm thấy sách.");
        }
    }

    // Các khóa ngoại của WebsiteBanSach chặn xóa nếu sách còn được tham chiếu.
    public static void delete(int id) throws SQLException {
        try (Connection c = AdminConnectDB.getConnection()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement link = c.prepareStatement(
                        "DELETE FROM Sach_TacGia WHERE MaSach = ?")) {
                    link.setInt(1, id);
                    link.executeUpdate();
                }
                try (PreparedStatement book = c.prepareStatement(
                        "DELETE FROM Sach WHERE MaSach = ?")) {
                    book.setInt(1, id);
                    if (book.executeUpdate() != 1)
                        throw new SQLException("Sách không còn tồn tại. Hãy làm mới danh sách.");
                }
                c.commit();
            } catch (SQLException | RuntimeException ex) {
                try { c.rollback(); } catch (SQLException rollback) { ex.addSuppressed(rollback); }
                throw ex;
            }
        }
    }
}
