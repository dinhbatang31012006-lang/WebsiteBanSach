import java.awt.Color;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.text.Normalizer;
import java.util.*;

final class DieuHuong {
    static final Color XANH = new Color(38,67,51), KEM = new Color(248,245,241);
    record Sach(int ma, String ten, String tacGia, String loai, String nxb, double gia, String diem, long daBan, String moTa) {}
    record DuLieu(List<String> theLoai, List<Sach> sach) {}

    final List<Sach> sach;
    final List<String> theLoai;
    private final Set<Integer> daThich = new HashSet<>();
    Runnable capNhatTrangChu = () -> {};
    final DanhSachSach danhSach;

    DieuHuong(DuLieu duLieu) {
        theLoai = duLieu.theLoai();
        sach = duLieu.sach().stream()
                .sorted(Comparator.comparingLong(Sach::daBan).reversed().thenComparingInt(Sach::ma))
                .toList();
        danhSach=new DanhSachSach(theLoai);
        danhSach.ketNoi(this);
        datLai();
    }

    // Tính riêng số bán và điểm để sách nhiều tác giả, nhiều đánh giá không bị nhân số bán.
    private static final String SACH = """
            SELECT s.MaSach, s.TenSach, tl.TenTheLoai, COALESCE(n.TenNXB, N'') AS TenNXB,
                   s.Gia, COALESCE(s.MoTa, N'') AS MoTa, dg.Diem, COALESCE(b.DaBan, 0) AS DaBan
            FROM dbo.Sach AS s
            JOIN dbo.TheLoai AS tl ON tl.MaTheLoai = s.MaTheLoai
            LEFT JOIN dbo.NhaXuatBan AS n ON n.MaNXB = s.MaNXB
            LEFT JOIN (
                SELECT ct.MaSach, SUM(CAST(ct.SoLuong AS BIGINT)) AS DaBan
                FROM dbo.ChiTietDonHang AS ct
                JOIN dbo.DonHang AS dh ON dh.MaDonHang = ct.MaDonHang
                WHERE dh.TrangThai = N'Hoan thanh'
                GROUP BY ct.MaSach
            ) AS b ON b.MaSach = s.MaSach
            LEFT JOIN (
                SELECT MaSach, AVG(CAST(SoSao AS DECIMAL(5,2))) AS Diem
                FROM dbo.DanhGia GROUP BY MaSach
            ) AS dg ON dg.MaSach = s.MaSach
            ORDER BY s.MaSach
            """;

    // Chỉ đọc một lần khi mở trang, dùng chung kết quả cho cả hai form.
    static DuLieu taiDuLieu() throws SQLException {
        try (Connection con = ConnectDB.getConnection()) {
            if (con == null) throw new SQLException("ConnectDB không trả về kết nối SQL Server.");
            return docDuLieu(con);
        }
    }

    private static DuLieu docDuLieu(Connection con) throws SQLException {
        var theLoai = new ArrayList<String>();
        var tacGia = new HashMap<Integer, String>();
        var sach = new ArrayList<Sach>();
        try (var st = con.createStatement()) {
            st.setQueryTimeout(15);
            try (var rs = st.executeQuery("SELECT TenTheLoai FROM dbo.TheLoai ORDER BY MaTheLoai")) {
                while (rs.next()) theLoai.add(rs.getString("TenTheLoai"));
            }
            try (var rs = st.executeQuery("""
                    SELECT stg.MaSach, tg.TenTacGia
                    FROM dbo.Sach_TacGia AS stg
                    JOIN dbo.TacGia AS tg ON tg.MaTacGia = stg.MaTacGia
                    ORDER BY stg.MaSach, tg.MaTacGia
                    """)) {
                while (rs.next()) {
                    tacGia.merge(rs.getInt("MaSach"), rs.getString("TenTacGia"), (a, b) -> a + ", " + b);
                }
            }
            try (var rs = st.executeQuery(SACH)) {
                while (rs.next()) {
                    int ma = rs.getInt("MaSach");
                    var diem = rs.getBigDecimal("Diem");
                    String sao = diem == null ? "" : diem.setScale(1, RoundingMode.HALF_UP)
                            .stripTrailingZeros().toPlainString() + "/5";
                    sach.add(new Sach(ma, rs.getString("TenSach"), tacGia.getOrDefault(ma, ""),
                            rs.getString("TenTheLoai"), rs.getString("TenNXB"), rs.getDouble("Gia"),
                            sao, rs.getLong("DaBan"), rs.getString("MoTa")));
                }
            }
        }
        return new DuLieu(List.copyOf(theLoai), List.copyOf(sach));
    }

    List<Sach> banChay(String loai) {
        return sach.stream().filter(s->s.daBan()>0 && (loai==null||loai.equals(s.loai()))).limit(30).toList();
    }
    static String chuanHoa(String text) {
        return Normalizer.normalize(text.toLowerCase(Locale.ROOT),Normalizer.Form.NFD)
            .replaceAll("\\p{M}+","").replace('đ','d').replaceAll("(?U)[\\s–—-]+"," ").trim();
    }
    static boolean khop(Sach s, String tuKhoa) {
        return tuKhoa.isEmpty() || chuanHoa(s.ten()).contains(tuKhoa)
                || chuanHoa(s.tacGia()).contains(tuKhoa) || chuanHoa(s.loai()).contains(tuKhoa);
    }
    void datLai() { danhSach.datLaiBoLoc(false); }
    static void hienTen(javax.swing.JLabel label,String name) {
        label.setToolTipText(name);
        var base=(java.awt.Font)label.getClientProperty("originalFont");
        if(base==null){
            base=label.getFont();
            label.putClientProperty("originalFont",base);
        }
        for(int size=base.getSize();size>=12;size--){
            label.setFont(base.deriveFont((float)size));
            var fm=label.getFontMetrics(label.getFont());
            if(fm.stringWidth(name)<=label.getWidth()-2){
                label.setText(name);
                return;
            }
            int split=-1,best=Integer.MAX_VALUE;
            for(int i=name.indexOf(' ');i>=0;i=name.indexOf(' ',i+1)){
                int width=Math.max(fm.stringWidth(name.substring(0,i)),fm.stringWidth(name.substring(i+1)));
                if(width<best){split=i;best=width;}
            }
            if(split<0 || best>label.getWidth()-2)continue;
            label.setText("<html>"+esc(name.substring(0,split))+"<br>"+esc(name.substring(split+1))+"</html>");
            var dim=label.getPreferredSize();
            if(dim.height<=label.getHeight() && dim.width<=label.getWidth())return;
        }
        label.setText(name);
    }
    private static String esc(String name){
        return name.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");
    }
    boolean yeuThich(int ma) { return daThich.contains(ma); }
    void doiYeuThich(Sach s) {
        if(!daThich.add(s.ma())) daThich.remove(s.ma());
        danhSach.capNhat();
        capNhatTrangChu.run();
    }
    static String tien(double gia) {
        return Double.isNaN(gia)?"":NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN")).format(gia)+" đ";
    }
}
