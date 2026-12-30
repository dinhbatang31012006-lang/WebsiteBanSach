import java.awt.Color;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.text.Normalizer;
import java.util.*;

final class DieuHuong {

    static final Color XANH = new Color(38, 67, 51);
    static final Color KEM = new Color(248, 245, 241);

    record Sach(
            int ma,
            String ten,
            String tacGia,
            String loai,
            String nxb,
            double gia,
            String diem,
            long daBan,
            String moTa,
            String hinhAnh
    ) {
        Sach(int ma, String ten, String tacGia, String loai,
             String nxb, double gia, String diem, long daBan,
             String moTa) {
            this(ma, ten, tacGia, loai, nxb, gia,
                 diem, daBan, moTa, "");
        }
    }

    record DuLieu(List<String> theLoai, List<Sach> sach) {}

    final List<Sach> sach;
    final List<String> theLoai;

    private final Set<Integer> daThich = new HashSet<>();

    Runnable capNhatTrangChu = () -> {};

    final DanhSachSach danhSach;

    DieuHuong(DuLieu duLieu) {

        theLoai = duLieu.theLoai();

        sach = duLieu.sach().stream()
                .sorted(Comparator
                        .comparingLong(Sach::daBan)
                        .reversed()
                        .thenComparingInt(Sach::ma))
                .toList();

        danhSach = new DanhSachSach(theLoai);
        danhSach.ketNoi(this);

        datLai();
    }

    // Truy van du lieu tu MySQL
    private static final String SACH = """
            SELECT s.MaSach,
                   s.TenSach,
                   tl.TenTheLoai,
                   COALESCE(n.TenNXB, '') AS TenNXB,
                   s.Gia,
                   COALESCE(s.MoTa, '') AS MoTa,
                   dg.Diem,
                   COALESCE(b.DaBan, 0) AS DaBan,
                   COALESCE(s.HinhAnh, '') AS HinhAnh
            FROM Sach AS s
            JOIN TheLoai AS tl
                ON tl.MaTheLoai = s.MaTheLoai
            LEFT JOIN NhaXuatBan AS n
                ON n.MaNXB = s.MaNXB
            LEFT JOIN (
                SELECT ct.MaSach,
                       SUM(ct.SoLuong) AS DaBan
                FROM ChiTietDonHang AS ct
                JOIN DonHang AS dh
                    ON dh.MaDonHang = ct.MaDonHang
                WHERE dh.TrangThai = 'Hoan thanh'
                GROUP BY ct.MaSach
            ) AS b ON b.MaSach = s.MaSach
            LEFT JOIN (
                SELECT MaSach,
                       AVG(CAST(SoSao AS DECIMAL(5,2))) AS Diem
                FROM DanhGia
                GROUP BY MaSach
            ) AS dg ON dg.MaSach = s.MaSach
            ORDER BY s.MaSach
            """;

    // Ket noi va tai du lieu
    static DuLieu taiDuLieu() throws SQLException {

        try (Connection con = ConnectDB.getConnection()) {

            if (con == null) {
                throw new SQLException(
                        "ConnectDB không trả về kết nối MySQL."
                );
            }

            return docDuLieu(con);
        }
    }

    // Doc du lieu tu database
    private static DuLieu docDuLieu(Connection con)
            throws SQLException {

        var theLoai = new ArrayList<String>();
        var tacGia = new HashMap<Integer, String>();
        var sach = new ArrayList<Sach>();

        try (var st = con.createStatement()) {

            st.setQueryTimeout(15);

            // Lay danh sach the loai
            try (var rs = st.executeQuery(
                    "SELECT TenTheLoai FROM TheLoai ORDER BY MaTheLoai")) {

                while (rs.next()) {
                    theLoai.add(
                            rs.getString("TenTheLoai")
                    );
                }
            }

            // Lay danh sach tac gia
            try (var rs = st.executeQuery("""
                    SELECT stg.MaSach, tg.TenTacGia
                    FROM Sach_TacGia AS stg
                    JOIN TacGia AS tg
                        ON tg.MaTacGia = stg.MaTacGia
                    ORDER BY stg.MaSach, tg.MaTacGia
                    """)) {

                while (rs.next()) {

                    tacGia.merge(
                            rs.getInt("MaSach"),
                            rs.getString("TenTacGia"),
                            (a, b) -> a + ", " + b
                    );
                }
            }

            // Lay thong tin sach
            try (var rs = st.executeQuery(SACH)) {

                while (rs.next()) {

                    int ma = rs.getInt("MaSach");

                    var diem = rs.getBigDecimal("Diem");

                    String sao = diem == null ? ""
                            : diem.setScale(
                                    1, RoundingMode.HALF_UP)
                                  .stripTrailingZeros()
                                  .toPlainString() + "/5";

                    sach.add(new Sach(
                            ma,
                            rs.getString("TenSach"),
                            tacGia.getOrDefault(ma, ""),
                            rs.getString("TenTheLoai"),
                            rs.getString("TenNXB"),
                            rs.getDouble("Gia"),
                            sao,
                            rs.getLong("DaBan"),
                            rs.getString("MoTa"),
                            rs.getString("HinhAnh")
                    ));
                }
            }
        }

        return new DuLieu(
                List.copyOf(theLoai),
                List.copyOf(sach)
        );
    }

    // Lay danh sach sach ban chay
    List<Sach> banChay(String loai) {

        return sach.stream()
                .filter(s -> s.daBan() > 0
                        && (loai == null
                        || loai.equals(s.loai())))
                .limit(30)
                .toList();
    }

    // Lay toan bo sach
    List<Sach> tatCaSach(String loai) {

        return sach.stream()
                .filter(s -> loai == null
                        || loai.equals(s.loai()))
                .toList();
    }

    // Chuan hoa chuoi tieng Viet
    static String chuanHoa(String text) {

        if (text == null) {
            return "";
        }

        return Normalizer.normalize(
                        text.toLowerCase(Locale.ROOT),
                        Normalizer.Form.NFD
                )
                .replaceAll("\\p{M}+", "")
                .replace('đ', 'd')
                .replaceAll("(?U)[\\s–—-]+", " ")
                .trim();
    }

    // Tim kiem sach
    static boolean khop(Sach s, String tuKhoa) {

        String tuKhoaChuan = chuanHoa(tuKhoa);

        return tuKhoaChuan.isEmpty()
                || chuanHoa(s.ten()).contains(tuKhoaChuan)
                || chuanHoa(s.tacGia()).contains(tuKhoaChuan)
                || chuanHoa(s.loai()).contains(tuKhoaChuan);
    }

    // Dat lai bo loc
    void datLai() {

        danhSach.datLaiBoLoc(false);
    }

    // Hien thi ten sach vua kich thuoc JLabel
    static void hienTen(javax.swing.JLabel label,
                       String name) {

        label.setToolTipText(name);

        var base = (java.awt.Font)
                label.getClientProperty("originalFont");

        if (base == null) {

            base = label.getFont();

            label.putClientProperty(
                    "originalFont", base
            );
        }

        for (int size = base.getSize();
                size >= 12; size--) {

            label.setFont(
                    base.deriveFont((float) size)
            );

            var fm = label.getFontMetrics(
                    label.getFont()
            );

            if (fm.stringWidth(name)
                    <= label.getWidth() - 2) {

                label.setText(name);
                return;
            }

            int split = -1;
            int best = Integer.MAX_VALUE;

            for (int i = name.indexOf(' ');
                    i >= 0;
                    i = name.indexOf(' ', i + 1)) {

                int width = Math.max(
                        fm.stringWidth(
                                name.substring(0, i)),
                        fm.stringWidth(
                                name.substring(i + 1))
                );

                if (width < best) {

                    split = i;
                    best = width;
                }
            }

            if (split < 0
                    || best > label.getWidth() - 2) {

                continue;
            }

            label.setText(
                    "<html>"
                    + esc(name.substring(0, split))
                    + "<br>"
                    + esc(name.substring(split + 1))
                    + "</html>"
            );

            var dim = label.getPreferredSize();

            if (dim.height <= label.getHeight()
                    && dim.width <= label.getWidth()) {

                return;
            }
        }

        label.setText(name);
    }

    // Xu ly ky tu HTML
    private static String esc(String name) {

        return name.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;");
    }

    // Kiem tra sach yeu thich
    boolean yeuThich(int ma) {

        return daThich.contains(ma);
    }

    // Them hoac xoa sach yeu thich
    void doiYeuThich(Sach s) {

        if (!daThich.add(s.ma())) {

            daThich.remove(s.ma());
        }

        danhSach.capNhat();
        capNhatTrangChu.run();
    }

    // Dinh dang tien Viet Nam
    static String tien(double gia) {

        return Double.isNaN(gia) ? ""
                : NumberFormat.getIntegerInstance(
                        Locale.forLanguageTag("vi-VN"))
                        .format(gia) + " đ";
    }
}