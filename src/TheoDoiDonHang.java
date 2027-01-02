/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */

/**
 *
 * @author PC
 */
import database.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.awt.Color;
import java.text.NumberFormat;
import java.util.Locale;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.Box;
import javax.swing.BoxLayout;
public class TheoDoiDonHang extends javax.swing.JFrame {
    private int maTaiKhoan = 2;

private int maDonHangDangChon = -1;

private String trangThaiDangChon = "";
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(TheoDoiDonHang.class.getName());

    /**
     * Creates new form TheoDoiDonHang
     */
    public TheoDoiDonHang() {

    initComponents();
    

    pnlDanhSach.setLayout(
        new BoxLayout(
            pnlDanhSach,
            BoxLayout.Y_AXIS
        )
    );

    btnCapNhatTrangThai.setEnabled(false);

    taiDanhSachDonHang();
}
    public TheoDoiDonHang(int maDonHang) {

    this();

    hienThiChiTietDonHang(maDonHang);
}
   
private void hienThiChiTietDonHang(int maDonHang) {

    String sql = """
        SELECT dh.MaDonHang,
               dh.TrangThai,
               dh.DiaChiGiaoHang,
               dh.TongTien,
               COALESCE(
                   dh.TenNguoiNhan,
                   kh.HoTen
               ) AS HoTen
        FROM DonHang dh
        JOIN KhachHang kh
            ON dh.MaKhachHang = kh.MaKhachHang
        WHERE dh.MaDonHang = ?
          AND kh.MaTaiKhoan = ?
        """;

    try (Connection conn = DBConnection.getConnection();

         PreparedStatement ps =
             conn.prepareStatement(sql)) {

        ps.setInt(1, maDonHang);
        ps.setInt(2, maTaiKhoan);

        try (ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {

                // Luu ma don hang dang chon
                maDonHangDangChon =
                    rs.getInt("MaDonHang");

                // Lay trang thai
                trangThaiDangChon =
                    rs.getString("TrangThai");

                // Hien thi tieu de
                lblTieuDeChiTiet.setText(
                    String.format(
                        "Chi tiết đơn hàng #DH%03d",
                        maDonHangDangChon
                    )
                );

                // Hien thi nguoi nhan va dia chi
                lblDiaChiNhan.setText(
                    rs.getString("HoTen")
                    + " - "
                    + rs.getString("DiaChiGiaoHang")
                );

                // Dinh dang tien
                NumberFormat nf =
                    NumberFormat.getNumberInstance(
                        Locale.forLanguageTag("vi-VN")
                    );

                // Hien thi tong tien
                lblTongTienBenPhai.setText(
                    nf.format(
                        rs.getBigDecimal("TongTien")
                    ) + " đ"
                );

                // Cap nhat mau tien trinh
                capNhatTienTrinh(trangThaiDangChon);

            } else {

                maDonHangDangChon = -1;
                trangThaiDangChon = "";

                lblTieuDeChiTiet.setText(
                    "Không tìm thấy đơn hàng"
                );

                lblDiaChiNhan.setText(
                    "Chưa có thông tin"
                );

                lblTongTienBenPhai.setText("0 đ");

                capNhatTienTrinh("");
            }
        }

    } catch (SQLException e) {

        JOptionPane.showMessageDialog(
            this,
            "Lỗi tải chi tiết đơn hàng: "
            + e.getMessage()
        );

        e.printStackTrace();
    }
}

    private void capNhatTienTrinh(String trangThai) {

    JLabel[] danhSachTrangThai = {
        lblChoXacNhan,
        lblDaXacNhan,
        lblDangGiao,
        lblHoanThanh
    };

    int buocHienTai;

    switch (trangThai) {

        case "Cho xac nhan":
            buocHienTai = 0;
            break;

        case "Da xac nhan":
            buocHienTai = 1;
            break;

        case "Dang giao":
            buocHienTai = 2;
            break;

        case "Hoan thanh":
            buocHienTai = 3;
            break;

        default:
            buocHienTai = -1;
            break;
    }

    for (int i = 0; i < danhSachTrangThai.length; i++) {

        if (buocHienTai == 3 || i < buocHienTai) {

            // Mau xanh la: da hoan tat
            danhSachTrangThai[i].setForeground(
                new Color(22, 163, 74)
            );

        } else if (i == buocHienTai) {

            // Mau xanh duong: dang thuc hien
            danhSachTrangThai[i].setForeground(
                new Color(37, 99, 235)
            );

        } else {

            // Mau xam: chua thuc hien
            danhSachTrangThai[i].setForeground(
                new Color(156, 163, 175)
            );
        }
    }

    btnCapNhatTrangThai.setEnabled(
        buocHienTai >= 0 && buocHienTai < 3
    );
}
    private void taiDanhSachDonHang() {

    String sql =
        "SELECT dh.MaDonHang, dh.NgayDat, "
        + "dh.TrangThai, dh.TongTien "
        + "FROM DonHang dh "
        + "JOIN KhachHang kh "
        + "ON dh.MaKhachHang = kh.MaKhachHang "
        + "WHERE kh.MaTaiKhoan = ? "
        + "ORDER BY dh.NgayDat DESC, dh.MaDonHang DESC";

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setInt(1, maTaiKhoan);

        try (ResultSet rs = ps.executeQuery()) {

            pnlDanhSach.removeAll();

            while (rs.next()) {

    int maDonHang = rs.getInt("MaDonHang");

    DonHangItemPanel item = new DonHangItemPanel(
        maDonHang,
        rs.getTimestamp("NgayDat"),
        rs.getString("TrangThai"),
        rs.getBigDecimal("TongTien")
    );

    // Lien ket don hang ben trai voi panel ben phai
    item.setOnChonDonHang(() -> {
        hienThiChiTietDonHang(maDonHang);
    });

    pnlDanhSach.add(item);

    pnlDanhSach.add(Box.createVerticalStrut(10));
}
        }

        pnlDanhSach.revalidate();
        pnlDanhSach.repaint();

    } catch (SQLException e) {

        JOptionPane.showMessageDialog(
            this,
            "Lỗi khi tải đơn hàng!"
        );

        e.printStackTrace();
    }
}
    

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlTieuDe = new javax.swing.JPanel();
        lblDuongDan = new javax.swing.JLabel();
        lblTieuDe = new javax.swing.JLabel();
        lblMoTa = new javax.swing.JLabel();
        btnTiepTucMuaSam = new javax.swing.JButton();
        pnlDanhSachDonHang = new javax.swing.JPanel();
        lblDanhSachDonHang = new javax.swing.JLabel();
        cboTrangThai = new javax.swing.JComboBox<>();
        btnLamMoi = new javax.swing.JButton();
        scrDonHang = new javax.swing.JScrollPane();
        pnlDanhSach = new javax.swing.JPanel();
        lblMaDonHang = new javax.swing.JLabel();
        lblNgayDat = new javax.swing.JLabel();
        lblTrangThai = new javax.swing.JLabel();
        lblTongTien = new javax.swing.JLabel();
        btnMoRong = new javax.swing.JButton();
        pnlChiTietDonHang = new javax.swing.JPanel();
        lblTieuDeChiTiet = new javax.swing.JLabel();
        lblTieuDeDiaChi = new javax.swing.JLabel();
        lblDiaChiNhan = new javax.swing.JLabel();
        pnlTienTrinh = new javax.swing.JPanel();
        lblTieuDeTienTrinh = new javax.swing.JLabel();
        lblChoXacNhan = new javax.swing.JLabel();
        lblDaXacNhan = new javax.swing.JLabel();
        lblDangGiao = new javax.swing.JLabel();
        lblHoanThanh = new javax.swing.JLabel();
        btnCapNhatTrangThai = new javax.swing.JButton();
        lblTieuDeTongTien = new javax.swing.JLabel();
        lblTongTienBenPhai = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        pnlTieuDe.setBackground(new java.awt.Color(255, 255, 255));

        lblDuongDan.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblDuongDan.setText("Trang chủ > Đơn hàng của tôi");

        lblTieuDe.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblTieuDe.setText("Đơn hàng của tôi");

        lblMoTa.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblMoTa.setText("Theo dõi trạng thái các đơn hàng đã đặt");

        btnTiepTucMuaSam.setText("← Tiếp tục mua sắm");

        javax.swing.GroupLayout pnlTieuDeLayout = new javax.swing.GroupLayout(pnlTieuDe);
        pnlTieuDe.setLayout(pnlTieuDeLayout);
        pnlTieuDeLayout.setHorizontalGroup(
            pnlTieuDeLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlTieuDeLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(btnTiepTucMuaSam)
                .addGap(80, 80, 80))
            .addGroup(pnlTieuDeLayout.createSequentialGroup()
                .addGroup(pnlTieuDeLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlTieuDeLayout.createSequentialGroup()
                        .addGap(27, 27, 27)
                        .addComponent(lblTieuDe, javax.swing.GroupLayout.PREFERRED_SIZE, 264, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlTieuDeLayout.createSequentialGroup()
                        .addGap(16, 16, 16)
                        .addComponent(lblDuongDan, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlTieuDeLayout.createSequentialGroup()
                        .addGap(44, 44, 44)
                        .addComponent(lblMoTa, javax.swing.GroupLayout.PREFERRED_SIZE, 264, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlTieuDeLayout.setVerticalGroup(
            pnlTieuDeLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTieuDeLayout.createSequentialGroup()
                .addComponent(lblDuongDan)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblTieuDe)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblMoTa)
                .addGap(12, 12, 12)
                .addComponent(btnTiepTucMuaSam)
                .addContainerGap(12, Short.MAX_VALUE))
        );

        lblDanhSachDonHang.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblDanhSachDonHang.setText("Danh sách đơn hàng");

        cboTrangThai.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả đơn hàng", "Chờ xác nhận", "Đã xác nhận", "Đang giao", "Hoàn thành", "Đã hủy" }));

        btnLamMoi.setText("Làm mới");
        btnLamMoi.addActionListener(this::btnLamMoiActionPerformed);

        scrDonHang.setBorder(null);
        scrDonHang.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        pnlDanhSach.setBackground(new java.awt.Color(241, 243, 245));

        lblMaDonHang.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblMaDonHang.setText("#DH001");

        lblNgayDat.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblNgayDat.setText("23/12/2026");

        lblTrangThai.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblTrangThai.setText("Đang giao");

        lblTongTien.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        lblTongTien.setText("375.000 đ");

        btnMoRong.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnMoRong.setForeground(new java.awt.Color(75, 85, 99));
        btnMoRong.setText("▼");
        btnMoRong.setBorderPainted(false);
        btnMoRong.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnMoRong.addActionListener(this::btnMoRongActionPerformed);

        javax.swing.GroupLayout pnlDanhSachLayout = new javax.swing.GroupLayout(pnlDanhSach);
        pnlDanhSach.setLayout(pnlDanhSachLayout);
        pnlDanhSachLayout.setHorizontalGroup(
            pnlDanhSachLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDanhSachLayout.createSequentialGroup()
                .addGroup(pnlDanhSachLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlDanhSachLayout.createSequentialGroup()
                        .addGap(45, 45, 45)
                        .addGroup(pnlDanhSachLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(pnlDanhSachLayout.createSequentialGroup()
                                .addComponent(lblMaDonHang, javax.swing.GroupLayout.PREFERRED_SIZE, 86, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlDanhSachLayout.createSequentialGroup()
                                .addGap(0, 5, Short.MAX_VALUE)
                                .addComponent(lblNgayDat)
                                .addGap(296, 296, 296))))
                    .addGroup(pnlDanhSachLayout.createSequentialGroup()
                        .addGap(61, 61, 61)
                        .addComponent(lblTongTien, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)))
                .addGroup(pnlDanhSachLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnMoRong, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblTrangThai, javax.swing.GroupLayout.PREFERRED_SIZE, 81, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(194, 194, 194))
        );
        pnlDanhSachLayout.setVerticalGroup(
            pnlDanhSachLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDanhSachLayout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addGroup(pnlDanhSachLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblMaDonHang)
                    .addComponent(lblTrangThai))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblNgayDat)
                .addGroup(pnlDanhSachLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlDanhSachLayout.createSequentialGroup()
                        .addGap(30, 30, 30)
                        .addComponent(btnMoRong))
                    .addGroup(pnlDanhSachLayout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addComponent(lblTongTien)))
                .addContainerGap(373, Short.MAX_VALUE))
        );

        scrDonHang.setViewportView(pnlDanhSach);

        javax.swing.GroupLayout pnlDanhSachDonHangLayout = new javax.swing.GroupLayout(pnlDanhSachDonHang);
        pnlDanhSachDonHang.setLayout(pnlDanhSachDonHangLayout);
        pnlDanhSachDonHangLayout.setHorizontalGroup(
            pnlDanhSachDonHangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlDanhSachDonHangLayout.createSequentialGroup()
                .addContainerGap(37, Short.MAX_VALUE)
                .addGroup(pnlDanhSachDonHangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlDanhSachDonHangLayout.createSequentialGroup()
                        .addComponent(lblDanhSachDonHang, javax.swing.GroupLayout.PREFERRED_SIZE, 204, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(240, 240, 240)
                        .addComponent(cboTrangThai, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(29, 29, 29)
                        .addComponent(btnLamMoi))
                    .addComponent(scrDonHang, javax.swing.GroupLayout.PREFERRED_SIZE, 683, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );
        pnlDanhSachDonHangLayout.setVerticalGroup(
            pnlDanhSachDonHangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDanhSachDonHangLayout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(pnlDanhSachDonHangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cboTrangThai, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnLamMoi)
                    .addComponent(lblDanhSachDonHang))
                .addGap(20, 20, 20)
                .addComponent(scrDonHang, javax.swing.GroupLayout.PREFERRED_SIZE, 451, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pnlChiTietDonHang.setBackground(new java.awt.Color(255, 255, 255));

        lblTieuDeChiTiet.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblTieuDeChiTiet.setText("Chi tiết");

        lblTieuDeDiaChi.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblTieuDeDiaChi.setText("Địa chỉ giao hàng");

        lblDiaChiNhan.setText("Chưa có thông tin");

        pnlTienTrinh.setBackground(new java.awt.Color(255, 255, 255));

        lblTieuDeTienTrinh.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblTieuDeTienTrinh.setText("Tiến trình giao hàng");

        lblChoXacNhan.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblChoXacNhan.setText("● Chờ xác nhận");

        lblDaXacNhan.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblDaXacNhan.setText("● Đã xác nhận");

        lblDangGiao.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblDangGiao.setText("● Đang giao");

        lblHoanThanh.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblHoanThanh.setText("● Hoàn thành");

        javax.swing.GroupLayout pnlTienTrinhLayout = new javax.swing.GroupLayout(pnlTienTrinh);
        pnlTienTrinh.setLayout(pnlTienTrinhLayout);
        pnlTienTrinhLayout.setHorizontalGroup(
            pnlTienTrinhLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTienTrinhLayout.createSequentialGroup()
                .addGroup(pnlTienTrinhLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlTienTrinhLayout.createSequentialGroup()
                        .addGap(53, 53, 53)
                        .addGroup(pnlTienTrinhLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(pnlTienTrinhLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(lblDaXacNhan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(lblDangGiao, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(lblHoanThanh, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addComponent(lblChoXacNhan)))
                    .addGroup(pnlTienTrinhLayout.createSequentialGroup()
                        .addGap(17, 17, 17)
                        .addComponent(lblTieuDeTienTrinh, javax.swing.GroupLayout.PREFERRED_SIZE, 161, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(255, Short.MAX_VALUE))
        );
        pnlTienTrinhLayout.setVerticalGroup(
            pnlTienTrinhLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTienTrinhLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(lblTieuDeTienTrinh)
                .addGap(18, 18, 18)
                .addComponent(lblChoXacNhan)
                .addGap(18, 18, 18)
                .addComponent(lblDaXacNhan)
                .addGap(18, 18, 18)
                .addComponent(lblDangGiao)
                .addGap(18, 18, 18)
                .addComponent(lblHoanThanh)
                .addContainerGap(51, Short.MAX_VALUE))
        );

        btnCapNhatTrangThai.setBackground(new java.awt.Color(33, 33, 33));
        btnCapNhatTrangThai.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnCapNhatTrangThai.setForeground(new java.awt.Color(255, 255, 255));
        btnCapNhatTrangThai.setText("Mô phỏng cập nhật trạng thái");
        btnCapNhatTrangThai.addActionListener(this::btnCapNhatTrangThaiActionPerformed);

        lblTieuDeTongTien.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblTieuDeTongTien.setText("Tổng thanh toán ");

        lblTongTienBenPhai.setText("0 đ");

        javax.swing.GroupLayout pnlChiTietDonHangLayout = new javax.swing.GroupLayout(pnlChiTietDonHang);
        pnlChiTietDonHang.setLayout(pnlChiTietDonHangLayout);
        pnlChiTietDonHangLayout.setHorizontalGroup(
            pnlChiTietDonHangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlChiTietDonHangLayout.createSequentialGroup()
                .addGap(46, 46, 46)
                .addGroup(pnlChiTietDonHangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlTienTrinh, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblTieuDeChiTiet, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlChiTietDonHangLayout.createSequentialGroup()
                        .addGroup(pnlChiTietDonHangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblTieuDeDiaChi)
                            .addComponent(lblDiaChiNhan, javax.swing.GroupLayout.PREFERRED_SIZE, 111, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(87, 87, 87)
                        .addGroup(pnlChiTietDonHangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblTongTienBenPhai, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblTieuDeTongTien, javax.swing.GroupLayout.PREFERRED_SIZE, 127, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(106, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlChiTietDonHangLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnCapNhatTrangThai)
                .addGap(98, 98, 98))
        );
        pnlChiTietDonHangLayout.setVerticalGroup(
            pnlChiTietDonHangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlChiTietDonHangLayout.createSequentialGroup()
                .addGap(42, 42, 42)
                .addComponent(lblTieuDeChiTiet)
                .addGap(26, 26, 26)
                .addComponent(pnlTienTrinh, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(38, 38, 38)
                .addGroup(pnlChiTietDonHangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTieuDeDiaChi)
                    .addComponent(lblTieuDeTongTien))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlChiTietDonHangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblDiaChiNhan, javax.swing.GroupLayout.PREFERRED_SIZE, 16, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblTongTienBenPhai))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 34, Short.MAX_VALUE)
                .addComponent(btnCapNhatTrangThai)
                .addGap(68, 68, 68))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(pnlDanhSachDonHang, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(pnlChiTietDonHang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(pnlTieuDe, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(pnlTieuDe, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlDanhSachDonHang, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlChiTietDonHang, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnMoRongActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMoRongActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnMoRongActionPerformed

    private void btnLamMoiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLamMoiActionPerformed
        // TODO add your handling code here:
        taiDanhSachDonHang();
    }//GEN-LAST:event_btnLamMoiActionPerformed

    private void btnCapNhatTrangThaiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCapNhatTrangThaiActionPerformed
        // TODO add your handling code here:
        if (maDonHangDangChon == -1) {

    JOptionPane.showMessageDialog(
        this,
        "Vui lòng chọn đơn hàng!"
    );

    return;
}

String trangThaiMoi;

switch (trangThaiDangChon) {

    case "Cho xac nhan":
        trangThaiMoi = "Da xac nhan";
        break;

    case "Da xac nhan":
        trangThaiMoi = "Dang giao";
        break;

    case "Dang giao":
        trangThaiMoi = "Hoan thanh";
        break;

    default:
        return;
}

String sql = """
    UPDATE DonHang dh
    JOIN KhachHang kh
        ON dh.MaKhachHang = kh.MaKhachHang
    SET dh.TrangThai = ?
    WHERE dh.MaDonHang = ?
      AND kh.MaTaiKhoan = ?
      AND dh.TrangThai = ?
    """;

try (Connection conn = DBConnection.getConnection();
     PreparedStatement ps = conn.prepareStatement(sql)) {

    int maDonHang = maDonHangDangChon;

    ps.setString(1, trangThaiMoi);
    ps.setInt(2, maDonHang);
    ps.setInt(3, maTaiKhoan);
    ps.setString(4, trangThaiDangChon);

    int ketQua = ps.executeUpdate();

    if (ketQua > 0) {

        // Cap nhat danh sach ben trai
        taiDanhSachDonHang();

        // Cap nhat chi tiet ben phai
        hienThiChiTietDonHang(maDonHang);

        JOptionPane.showMessageDialog(
            this,
            "Cập nhật trạng thái thành công!"
        );

    } else {

        hienThiChiTietDonHang(maDonHang);

        JOptionPane.showMessageDialog(
            this,
            "Đơn hàng không còn ở trạng thái cũ!"
        );
    }

} catch (SQLException e) {

    JOptionPane.showMessageDialog(
        this,
        "Lỗi cập nhật: " + e.getMessage()
    );
}
    }//GEN-LAST:event_btnCapNhatTrangThaiActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new TheoDoiDonHang().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCapNhatTrangThai;
    private javax.swing.JButton btnLamMoi;
    private javax.swing.JButton btnMoRong;
    private javax.swing.JButton btnTiepTucMuaSam;
    private javax.swing.JComboBox<String> cboTrangThai;
    private javax.swing.JLabel lblChoXacNhan;
    private javax.swing.JLabel lblDaXacNhan;
    private javax.swing.JLabel lblDangGiao;
    private javax.swing.JLabel lblDanhSachDonHang;
    private javax.swing.JLabel lblDiaChiNhan;
    private javax.swing.JLabel lblDuongDan;
    private javax.swing.JLabel lblHoanThanh;
    private javax.swing.JLabel lblMaDonHang;
    private javax.swing.JLabel lblMoTa;
    private javax.swing.JLabel lblNgayDat;
    private javax.swing.JLabel lblTieuDe;
    private javax.swing.JLabel lblTieuDeChiTiet;
    private javax.swing.JLabel lblTieuDeDiaChi;
    private javax.swing.JLabel lblTieuDeTienTrinh;
    private javax.swing.JLabel lblTieuDeTongTien;
    private javax.swing.JLabel lblTongTien;
    private javax.swing.JLabel lblTongTienBenPhai;
    private javax.swing.JLabel lblTrangThai;
    private javax.swing.JPanel pnlChiTietDonHang;
    private javax.swing.JPanel pnlDanhSach;
    private javax.swing.JPanel pnlDanhSachDonHang;
    private javax.swing.JPanel pnlTienTrinh;
    private javax.swing.JPanel pnlTieuDe;
    private javax.swing.JScrollPane scrDonHang;
    // End of variables declaration//GEN-END:variables
}
