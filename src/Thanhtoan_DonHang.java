/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */

/**
 *
 * @author PC
 * 
 */
import javax.swing.JOptionPane;
import java.util.Map;
import java.util.LinkedHashMap;
import javax.swing.ButtonGroup;
import java.util.prefs.Preferences;
import java.util.prefs.BackingStoreException;
import javax.swing.ButtonGroup;
import java.text.Normalizer;
import java.util.Locale;
import java.time.YearMonth;
import javax.swing.text.AbstractDocument;
import javax.swing.text.DocumentFilter;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import java.sql.SQLException;
public class Thanhtoan_DonHang extends javax.swing.JFrame {
    private Giohang gioHangCu;
    private final Map<String, String[]> danhSachDiaChi
        = new LinkedHashMap<>();
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Thanhtoan_DonHang.class.getName());

    /**
     * Creates new form Thanhtoan_DonHang
     */
    public Thanhtoan_DonHang() {
        initComponents();
         khoiTaoDiaChi();
         cboTinhThanh.addActionListener(
        this::cboTinhThanhActionPerformed );
         grpGiaoHang.add(rdoGiaoMienPhi);
         grpGiaoHang.add(rdoGiaoHoaToc);

// Mac dinh giao hang mien phi
        rdoGiaoMienPhi.setSelected(true);
 // Tai thong tin da luu
        taiThongTinDaLuu();
        // Phuong thuc thanh toan
        khoiTaoThanhToan();

    // Dinh dang ten chu the
        dinhDangTenChuThe();
        
       
    }
    public Thanhtoan_DonHang(
        String phuongThuc, Giohang gioHangCu) {

    this(phuongThuc);

    this.gioHangCu = gioHangCu;
}
    public Thanhtoan_DonHang(String phuongThuc) {

    this();

    switch (phuongThuc) {

        case "THE":
            rdoTheTinDung.setSelected(true);
            break;

        case "COD":
            rdoCOD.setSelected(true);
            break;

        
        case "QR":
            rdoMaQR.setSelected(true);
            break;
    }

    capNhatNhapThe();
}
    private final Preferences prefs =
    Preferences.userNodeForPackage(
        Thanhtoan_DonHang.class
    ).node("diaChiGiaoHang/taiKhoan2");
    private void luuThongTin() {

    try {

        if (chkLuuThongTin.isSelected()) {

            prefs.put("ho", txtHo.getText().trim());

            prefs.put("ten", txtTen.getText().trim());

            prefs.put("email", txtEmail.getText().trim());

            prefs.put("sdt", txtSDT.getText().trim());

            prefs.put("tinhThanh",
                cboTinhThanh.getSelectedItem().toString()
            );

            prefs.put("quanHuyen",
                cboQuanHuyen.getSelectedItem().toString()
            );

            prefs.put("diaChi",
                txtDiaChi.getText().trim()
            );

            prefs.putBoolean("daLuu", true);

        } else {

            // Khong tich thi xoa thong tin da luu
            prefs.clear();
        }

        prefs.flush();

    } catch (BackingStoreException e) {

        JOptionPane.showMessageDialog(
            this,
            "Không thể lưu thông tin cho lần sau!"
        );
    }
}
    private void taiThongTinDaLuu() {

    if (!prefs.getBoolean("daLuu", false)) {
        return;
    }

    txtHo.setText(
        prefs.get("ho", "")
    );

    txtTen.setText(
        prefs.get("ten", "")
    );

    txtEmail.setText(
        prefs.get("email", "")
    );

    txtSDT.setText(
        prefs.get("sdt", "")
    );

    cboTinhThanh.setSelectedItem(
        prefs.get("tinhThanh", "")
    );

    cboQuanHuyen.setSelectedItem(
        prefs.get("quanHuyen", "")
    );

    txtDiaChi.setText(
        prefs.get("diaChi", "")
    );

    chkLuuThongTin.setSelected(true);
}
    private boolean kiemTraThongTin() {

    String ho = txtHo.getText().trim();
    String ten = txtTen.getText().trim();
    String email = txtEmail.getText().trim();
    String sdt = txtSDT.getText().trim();
    String diaChi = txtDiaChi.getText().trim();

    // Kiem tra ho va ten
    if (ho.isEmpty() || ten.isEmpty()) {

        JOptionPane.showMessageDialog(
            this, "Vui lòng nhập đầy đủ họ và tên!"
        );

        return false;
    }

    // Kiem tra email
    if (!email.matches(
        "(?i)^[a-z0-9]+(?:\\.[a-z0-9]+)*@gmail\\.com$"
    )) {

        JOptionPane.showMessageDialog(
            this, "Email phải đúng định dạng @gmail.com!"
        );

        txtEmail.requestFocus();
        return false;
    }

    // Kiem tra so dien thoai
    if (!sdt.matches("^0[0-9]{9}$")) {

        JOptionPane.showMessageDialog(
            this,
            "Số điện thoại phải có 10 số và bắt đầu bằng 0!"
        );

        txtSDT.requestFocus();
        return false;
    }

    // Kiem tra tinh thanh
    if (cboTinhThanh.getSelectedIndex() <= 0) {

        JOptionPane.showMessageDialog(
            this, "Vui lòng chọn tỉnh/thành phố!"
        );

        return false;
    }

    // Kiem tra quan huyen
    if (cboQuanHuyen.getSelectedIndex() <= 0) {

        JOptionPane.showMessageDialog(
            this, "Vui lòng chọn quận/huyện!"
        );

        return false;
    }

    // Kiem tra dia chi
    if (diaChi.isEmpty()) {

        JOptionPane.showMessageDialog(
            this, "Vui lòng nhập địa chỉ cụ thể!"
        );

        txtDiaChi.requestFocus();
        return false;
    }

    return true;
}
    private void khoiTaoDiaChi() {

    danhSachDiaChi.put("Hà Nội", new String[]{
        "Ba Đình",
        "Hoàn Kiếm",
        "Hai Bà Trưng",
        "Đống Đa",
        "Cầu Giấy",
        "Hoàng Mai",
        "Thanh Xuân",
        "Hà Đông",
        "Long Biên",
        "Tây Hồ",
        "Bắc Từ Liêm",
        "Nam Từ Liêm",
        "Đông Anh",
        "Gia Lâm",
        "Sóc Sơn",
        "Thanh Trì",
        "Hoài Đức",
        "Mê Linh"
    });

    danhSachDiaChi.put("TP. Hồ Chí Minh", new String[]{
        "Quận 1",
        "Quận 3",
        "Quận 4",
        "Quận 5",
        "Quận 6",
        "Quận 7",
        "Quận 8",
        "Quận 10",
        "Quận 11",
        "Quận 12",
        "Bình Thạnh",
        "Gò Vấp",
        "Tân Bình",
        "Tân Phú",
        "Phú Nhuận",
        "Bình Tân",
        "Thủ Đức",
        "Củ Chi",
        "Hóc Môn",
        "Bình Chánh",
        "Nhà Bè",
        "Cần Giờ"
    });

    danhSachDiaChi.put("Đà Nẵng", new String[]{
        "Hải Châu",
        "Thanh Khê",
        "Sơn Trà",
        "Ngũ Hành Sơn",
        "Liên Chiểu",
        "Cẩm Lệ",
        "Hòa Vang"
    });

    danhSachDiaChi.put("Hải Phòng", new String[]{
        "Hồng Bàng",
        "Ngô Quyền",
        "Lê Chân",
        "Hải An",
        "Kiến An",
        "Đồ Sơn",
        "Thủy Nguyên",
        "An Dương"
    });

    danhSachDiaChi.put("Cần Thơ", new String[]{
        "Ninh Kiều",
        "Bình Thủy",
        "Cái Răng",
        "Ô Môn",
        "Thốt Nốt",
        "Phong Điền",
        "Cờ Đỏ",
        "Thới Lai",
        "Vĩnh Thạnh"
    });

    // Do du lieu vao ComboBox tinh thanh
    cboTinhThanh.removeAllItems();
    cboTinhThanh.addItem("Chọn tỉnh/thành phố");

    for (String tinh : danhSachDiaChi.keySet()) {
        cboTinhThanh.addItem(tinh);
    }

    // Trang thai mac dinh cua ComboBox quan huyen
    cboQuanHuyen.removeAllItems();
    cboQuanHuyen.addItem("Chọn quận/huyện");
    cboQuanHuyen.setEnabled(false);
}
    private void cboTinhThanhActionPerformed(
        java.awt.event.ActionEvent evt) {

    cboQuanHuyen.removeAllItems();

    cboQuanHuyen.addItem("Chọn quận/huyện");

    String tinh = (String) cboTinhThanh.getSelectedItem();

    if (tinh != null
            && danhSachDiaChi.containsKey(tinh)) {

        for (String huyen : danhSachDiaChi.get(tinh)) {

            cboQuanHuyen.addItem(huyen);
        }

        cboQuanHuyen.setEnabled(true);

    } else {

        cboQuanHuyen.setEnabled(false);
    }
}
    private String layDiaChiDayDu() {

    return txtDiaChi.getText().trim()
        + ", " + cboQuanHuyen.getSelectedItem()
        + ", " + cboTinhThanh.getSelectedItem();
}
     
     private int layPhiVanChuyen() {

    if (rdoGiaoHoaToc.isSelected()) {
        return 25000;
    }

    return 0;
}

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        grpGiaoHang = new javax.swing.ButtonGroup();
        grpThanhToan = new javax.swing.ButtonGroup();
        pnlThongTin = new javax.swing.JPanel();
        lblHo = new javax.swing.JLabel();
        lblTen = new javax.swing.JLabel();
        lblEmail = new javax.swing.JLabel();
        lblSDT = new javax.swing.JLabel();
        lblTinhThanh = new javax.swing.JLabel();
        lblQuanHuyen = new javax.swing.JLabel();
        lblDiaChiCuThe = new javax.swing.JLabel();
        txtHo = new javax.swing.JTextField();
        txtTen = new javax.swing.JTextField();
        txtEmail = new javax.swing.JTextField();
        txtSDT = new javax.swing.JTextField();
        txtDiaChi = new javax.swing.JTextField();
        lblDiaChiGiaoHang = new javax.swing.JLabel();
        cboTinhThanh = new javax.swing.JComboBox<>();
        cboQuanHuyen = new javax.swing.JComboBox<>();
        chkLuuThongTin = new javax.swing.JCheckBox();
        pnlPhuongThucGiaoHang = new javax.swing.JLabel();
        pnlGiaoMienPhi = new javax.swing.JPanel();
        lblThoiGianMienPhi = new javax.swing.JLabel();
        lblPhiMienPhi = new javax.swing.JLabel();
        rdoGiaoMienPhi = new javax.swing.JRadioButton();
        jPanel2 = new javax.swing.JPanel();
        lblThoiGianHoaToc = new javax.swing.JLabel();
        lblPhiHoaToc = new javax.swing.JLabel();
        rdoGiaoHoaToc = new javax.swing.JRadioButton();
        lblPhuongThucThanhToan = new javax.swing.JLabel();
        pnlPayPal = new javax.swing.JPanel();
        rdoMaQR = new javax.swing.JRadioButton();
        pnlTheTinDung = new javax.swing.JPanel();
        rdoTheTinDung = new javax.swing.JRadioButton();
        lblSoThe = new javax.swing.JLabel();
        lblTenChuThe = new javax.swing.JLabel();
        txtSoThe = new javax.swing.JTextField();
        lblNgayHetHan = new javax.swing.JLabel();
        lblCVV = new javax.swing.JLabel();
        txtTenChuThe = new javax.swing.JTextField();
        txtNgayHetHan = new javax.swing.JTextField();
        txtCVV = new javax.swing.JTextField();
        pnlTomTatDonHang = new javax.swing.JPanel();
        lblLogo = new javax.swing.JLabel();
        rdoCOD = new javax.swing.JRadioButton();
        btnXacNhanDatHang = new javax.swing.JButton();
        btnQuayLai = new javax.swing.JButton();
        lblMaQR = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        pnlThongTin.setBackground(new java.awt.Color(255, 255, 255));

        lblHo.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblHo.setText("Họ");

        lblTen.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblTen.setText("Tên");

        lblEmail.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblEmail.setText("Email");

        lblSDT.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblSDT.setText("Số điện thoại");

        lblTinhThanh.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblTinhThanh.setText("Tỉnh/Thành phố");

        lblQuanHuyen.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblQuanHuyen.setText("\tQuận/Huyện");

        lblDiaChiCuThe.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblDiaChiCuThe.setText("Địa chỉ cụ thể");

        txtHo.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        txtTen.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        txtEmail.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        txtSDT.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        lblDiaChiGiaoHang.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblDiaChiGiaoHang.setForeground(new java.awt.Color(30, 30, 30));
        lblDiaChiGiaoHang.setText("Địa chỉ giao hàng");

        cboTinhThanh.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Chọn", " " }));

        cboQuanHuyen.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Chọn", " " }));

        chkLuuThongTin.setText("Lưu thông tin này cho lần sau");
        chkLuuThongTin.setFocusPainted(false);

        pnlPhuongThucGiaoHang.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        pnlPhuongThucGiaoHang.setText("Phương thức giao hàng");

        lblThoiGianMienPhi.setForeground(new java.awt.Color(128, 128, 128));
        lblThoiGianMienPhi.setText("7-10 ngày");
        lblThoiGianMienPhi.setVerticalAlignment(javax.swing.SwingConstants.TOP);

        lblPhiMienPhi.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblPhiMienPhi.setText("\t0đ");

        rdoGiaoMienPhi.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        rdoGiaoMienPhi.setForeground(new java.awt.Color(30, 30, 30));
        rdoGiaoMienPhi.setText("\tGiao hàng miễn phí");

        javax.swing.GroupLayout pnlGiaoMienPhiLayout = new javax.swing.GroupLayout(pnlGiaoMienPhi);
        pnlGiaoMienPhi.setLayout(pnlGiaoMienPhiLayout);
        pnlGiaoMienPhiLayout.setHorizontalGroup(
            pnlGiaoMienPhiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlGiaoMienPhiLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(pnlGiaoMienPhiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlGiaoMienPhiLayout.createSequentialGroup()
                        .addGap(21, 21, 21)
                        .addComponent(lblThoiGianMienPhi, javax.swing.GroupLayout.PREFERRED_SIZE, 193, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(rdoGiaoMienPhi))
                .addGap(18, 18, 18)
                .addComponent(lblPhiMienPhi, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(25, Short.MAX_VALUE))
        );
        pnlGiaoMienPhiLayout.setVerticalGroup(
            pnlGiaoMienPhiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlGiaoMienPhiLayout.createSequentialGroup()
                .addGroup(pnlGiaoMienPhiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlGiaoMienPhiLayout.createSequentialGroup()
                        .addGap(10, 10, 10)
                        .addComponent(rdoGiaoMienPhi)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblThoiGianMienPhi))
                    .addGroup(pnlGiaoMienPhiLayout.createSequentialGroup()
                        .addGap(28, 28, 28)
                        .addComponent(lblPhiMienPhi)))
                .addContainerGap(18, Short.MAX_VALUE))
        );

        lblThoiGianHoaToc.setForeground(new java.awt.Color(128, 128, 128));
        lblThoiGianHoaToc.setText("1-3 ngày");

        lblPhiHoaToc.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblPhiHoaToc.setText("25.000đ");

        rdoGiaoHoaToc.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        rdoGiaoHoaToc.setText("Giao hàng hỏa tốc");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(21, 21, 21)
                        .addComponent(lblThoiGianHoaToc, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(rdoGiaoHoaToc, javax.swing.GroupLayout.PREFERRED_SIZE, 162, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 28, Short.MAX_VALUE)
                .addComponent(lblPhiHoaToc, javax.swing.GroupLayout.PREFERRED_SIZE, 57, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(27, 27, 27))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(rdoGiaoHoaToc)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblThoiGianHoaToc)
                .addGap(29, 29, 29))
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(35, 35, 35)
                .addComponent(lblPhiHoaToc)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        lblPhuongThucThanhToan.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblPhuongThucThanhToan.setText("Chọn phương thức thanh toán");

        pnlPayPal.setBackground(new java.awt.Color(255, 255, 255));
        pnlPayPal.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        rdoMaQR.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        rdoMaQR.setText("Quét mã QR");
        rdoMaQR.setContentAreaFilled(false);
        rdoMaQR.setFocusPainted(false);

        javax.swing.GroupLayout pnlPayPalLayout = new javax.swing.GroupLayout(pnlPayPal);
        pnlPayPal.setLayout(pnlPayPalLayout);
        pnlPayPalLayout.setHorizontalGroup(
            pnlPayPalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPayPalLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(rdoMaQR, javax.swing.GroupLayout.PREFERRED_SIZE, 136, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(111, Short.MAX_VALUE))
        );
        pnlPayPalLayout.setVerticalGroup(
            pnlPayPalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPayPalLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(rdoMaQR))
        );

        pnlTheTinDung.setBackground(new java.awt.Color(235, 238, 242));
        pnlTheTinDung.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        rdoTheTinDung.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        rdoTheTinDung.setText("Thẻ tín dụng");
        rdoTheTinDung.setContentAreaFilled(false);
        rdoTheTinDung.setFocusPainted(false);

        lblSoThe.setForeground(new java.awt.Color(50, 50, 50));
        lblSoThe.setText("Số thẻ");

        lblTenChuThe.setForeground(new java.awt.Color(50, 50, 50));
        lblTenChuThe.setText("Tên trên thẻ");

        txtSoThe.setForeground(new java.awt.Color(30, 30, 30));

        lblNgayHetHan.setForeground(new java.awt.Color(50, 50, 50));
        lblNgayHetHan.setText("Ngày hết hạn");

        lblCVV.setForeground(new java.awt.Color(50, 50, 50));
        lblCVV.setText("CVV");

        txtTenChuThe.setForeground(new java.awt.Color(30, 30, 30));

        txtNgayHetHan.setForeground(new java.awt.Color(30, 30, 30));

        txtCVV.setForeground(new java.awt.Color(30, 30, 30));

        pnlTomTatDonHang.setBackground(new java.awt.Color(255, 255, 255));

        javax.swing.GroupLayout pnlTomTatDonHangLayout = new javax.swing.GroupLayout(pnlTomTatDonHang);
        pnlTomTatDonHang.setLayout(pnlTomTatDonHangLayout);
        pnlTomTatDonHangLayout.setHorizontalGroup(
            pnlTomTatDonHangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 27, Short.MAX_VALUE)
        );
        pnlTomTatDonHangLayout.setVerticalGroup(
            pnlTomTatDonHangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 599, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout pnlTheTinDungLayout = new javax.swing.GroupLayout(pnlTheTinDung);
        pnlTheTinDung.setLayout(pnlTheTinDungLayout);
        pnlTheTinDungLayout.setHorizontalGroup(
            pnlTheTinDungLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTheTinDungLayout.createSequentialGroup()
                .addGroup(pnlTheTinDungLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlTheTinDungLayout.createSequentialGroup()
                        .addGap(28, 28, 28)
                        .addGroup(pnlTheTinDungLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtSoThe, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(pnlTheTinDungLayout.createSequentialGroup()
                                .addGroup(pnlTheTinDungLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(lblSoThe, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(lblTenChuThe, javax.swing.GroupLayout.PREFERRED_SIZE, 81, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtTenChuThe, javax.swing.GroupLayout.PREFERRED_SIZE, 190, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(93, 93, 93)
                                .addGroup(pnlTheTinDungLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(lblNgayHetHan, javax.swing.GroupLayout.PREFERRED_SIZE, 86, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtNgayHetHan, javax.swing.GroupLayout.PREFERRED_SIZE, 116, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGroup(pnlTheTinDungLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(lblCVV, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtCVV, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                    .addGroup(pnlTheTinDungLayout.createSequentialGroup()
                        .addGap(16, 16, 16)
                        .addComponent(rdoTheTinDung, javax.swing.GroupLayout.PREFERRED_SIZE, 152, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 547, Short.MAX_VALUE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pnlTomTatDonHang, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        pnlTheTinDungLayout.setVerticalGroup(
            pnlTheTinDungLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTheTinDungLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(rdoTheTinDung)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblSoThe)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtSoThe, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addGroup(pnlTheTinDungLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTenChuThe)
                    .addComponent(lblNgayHetHan)
                    .addComponent(lblCVV))
                .addGap(4, 4, 4)
                .addGroup(pnlTheTinDungLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtTenChuThe, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtNgayHetHan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtCVV, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlTheTinDungLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(pnlTomTatDonHang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        lblLogo.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblLogo.setForeground(new java.awt.Color(65, 78, 200));
        lblLogo.setText("\tGadget");

        rdoCOD.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        rdoCOD.setText("Thanh toán khi nhận hàng (COD)");
        rdoCOD.setContentAreaFilled(false);
        rdoCOD.setFocusPainted(false);

        btnXacNhanDatHang.setBackground(new java.awt.Color(33, 33, 33));
        btnXacNhanDatHang.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnXacNhanDatHang.setForeground(new java.awt.Color(255, 255, 255));
        btnXacNhanDatHang.setText("Xác nhận đặt hàng →");
        btnXacNhanDatHang.setBorderPainted(false);
        btnXacNhanDatHang.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnXacNhanDatHang.setFocusPainted(false);
        btnXacNhanDatHang.addActionListener(this::btnXacNhanDatHangActionPerformed);

        btnQuayLai.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnQuayLai.setText("Quay lại giỏ hàng");
        btnQuayLai.addActionListener(this::btnQuayLaiActionPerformed);

        lblMaQR.setIcon(new javax.swing.ImageIcon("C:\\Users\\PC\\Downloads\\download(1).jpg")); // NOI18N
        lblMaQR.setPreferredSize(new java.awt.Dimension(19, 16));

        javax.swing.GroupLayout pnlThongTinLayout = new javax.swing.GroupLayout(pnlThongTin);
        pnlThongTin.setLayout(pnlThongTinLayout);
        pnlThongTinLayout.setHorizontalGroup(
            pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlThongTinLayout.createSequentialGroup()
                .addGap(75, 75, 75)
                .addGroup(pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlThongTinLayout.createSequentialGroup()
                        .addGroup(pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(pnlThongTinLayout.createSequentialGroup()
                                .addGroup(pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addGroup(pnlThongTinLayout.createSequentialGroup()
                                        .addComponent(lblEmail, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(347, 347, 347))
                                    .addGroup(pnlThongTinLayout.createSequentialGroup()
                                        .addComponent(txtEmail)
                                        .addGap(83, 83, 83)))
                                .addGap(0, 0, Short.MAX_VALUE))
                            .addGroup(pnlThongTinLayout.createSequentialGroup()
                                .addGroup(pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(lblHo, javax.swing.GroupLayout.PREFERRED_SIZE, 47, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtHo, javax.swing.GroupLayout.PREFERRED_SIZE, 301, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(83, 83, 83)
                                .addGroup(pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(pnlThongTinLayout.createSequentialGroup()
                                        .addComponent(lblTen, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addGap(333, 333, 333))
                                    .addComponent(txtTen)
                                    .addGroup(pnlThongTinLayout.createSequentialGroup()
                                        .addComponent(lblSDT, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(0, 0, Short.MAX_VALUE))
                                    .addComponent(txtSDT))))
                        .addGap(42, 42, 42))
                    .addGroup(pnlThongTinLayout.createSequentialGroup()
                        .addGroup(pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblTinhThanh, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cboTinhThanh, javax.swing.GroupLayout.PREFERRED_SIZE, 176, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblQuanHuyen, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cboQuanHuyen, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(38, 38, 38)
                        .addGroup(pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblDiaChiCuThe, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtDiaChi, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(101, 101, 101))))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlThongTinLayout.createSequentialGroup()
                .addGap(55, 55, 55)
                .addComponent(pnlGiaoMienPhi, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(78, 78, 78))
            .addGroup(pnlThongTinLayout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlThongTinLayout.createSequentialGroup()
                        .addComponent(lblDiaChiGiaoHang, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(187, 187, 187)
                        .addComponent(lblLogo, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(pnlPhuongThucGiaoHang, javax.swing.GroupLayout.PREFERRED_SIZE, 218, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblPhuongThucThanhToan, javax.swing.GroupLayout.PREFERRED_SIZE, 277, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 408, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlThongTinLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlThongTinLayout.createSequentialGroup()
                        .addComponent(rdoCOD, javax.swing.GroupLayout.PREFERRED_SIZE, 313, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap())
                    .addGroup(pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlThongTinLayout.createSequentialGroup()
                            .addComponent(pnlPayPal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(74, 74, 74)
                            .addComponent(lblMaQR, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(388, 388, 388))
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlThongTinLayout.createSequentialGroup()
                            .addComponent(chkLuuThongTin)
                            .addGap(574, 574, 574))
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlThongTinLayout.createSequentialGroup()
                            .addComponent(pnlTheTinDung, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addContainerGap()))))
            .addGroup(pnlThongTinLayout.createSequentialGroup()
                .addGap(229, 229, 229)
                .addComponent(btnXacNhanDatHang, javax.swing.GroupLayout.PREFERRED_SIZE, 295, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(44, 44, 44)
                .addComponent(btnQuayLai)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlThongTinLayout.setVerticalGroup(
            pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlThongTinLayout.createSequentialGroup()
                .addGroup(pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblLogo)
                    .addGroup(pnlThongTinLayout.createSequentialGroup()
                        .addComponent(lblDiaChiGiaoHang)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblHo)
                            .addComponent(lblTen))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtHo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtTen, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblEmail)
                    .addComponent(lblSDT))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtEmail, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtSDT, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTinhThanh)
                    .addComponent(lblQuanHuyen)
                    .addComponent(lblDiaChiCuThe))
                .addGap(2, 2, 2)
                .addGroup(pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cboTinhThanh, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cboQuanHuyen, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtDiaChi))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(chkLuuThongTin)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pnlPhuongThucGiaoHang)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlGiaoMienPhi, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblPhuongThucThanhToan)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(pnlPayPal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblMaQR, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pnlTheTinDung, javax.swing.GroupLayout.PREFERRED_SIZE, 161, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(rdoCOD)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnXacNhanDatHang)
                    .addComponent(btnQuayLai))
                .addGap(12, 12, 12))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(pnlThongTin, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(347, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(pnlThongTin, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnXacNhanDatHangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXacNhanDatHangActionPerformed
        // TODO add your handling code here:
    // Kiem tra thong tin giao hang
    if (!kiemTraThongTin()) {
        return;
    }

    // Kiem tra thanh toan
    if (!kiemTraThanhToan()) {
        return;
    }

    if (gioHangCu == null) {

        JOptionPane.showMessageDialog(
            this,
            "Vui lòng thanh toán từ giỏ hàng!"
        );

        return;
    }

    String hoTen = txtHo.getText().trim()
        + " " + txtTen.getText().trim();

    String email = txtEmail.getText().trim();

    String sdt = txtSDT.getText().trim();

    String diaChi = layDiaChiDayDu();

    String giaoHang;

    if (rdoGiaoHoaToc.isSelected()) {

        giaoHang = "Giao hàng hỏa tốc";

    } else {

        giaoHang = "Giao hàng miễn phí";
    }

    String thanhToan;

    if (rdoTheTinDung.isSelected()) {

        thanhToan = "Thẻ tín dụng";

    } else if (rdoMaQR.isSelected()) {

        thanhToan = "Mã QR";

        // Hien anh QR mo phong
        hienThiMaQR();

    } else {

        thanhToan = "COD";
    }

    int phiShip = layPhiVanChuyen();

    try {

        // Goi ham dat hang ben Giohang
        int maDonHang = gioHangCu.datHang(
            hoTen,
            email,
            sdt,
            diaChi,
            giaoHang,
            thanhToan,
            phiShip
        );

        // Luu dia chi neu khach hang dong y
        luuThongTin();

        String ma = String.format(
            "#DH%03d", maDonHang
        );

        JOptionPane.showMessageDialog(
            this,
            "Đặt hàng thành công!"
            + "\nMã đơn hàng: " + ma
        );

        // Quay lai gio hang sau khi dat thanh cong
        gioHangCu.setVisible(true);

        // Dong trang thanh toan
        this.dispose();

    } catch (SQLException e) {

        JOptionPane.showMessageDialog(
            this,
            "Lỗi đặt hàng: " + e.getMessage()
        );

        e.printStackTrace();
    }
    

    }//GEN-LAST:event_btnXacNhanDatHangActionPerformed

    private void btnQuayLaiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnQuayLaiActionPerformed
        // TODO add your handling code here:
        if (gioHangCu != null) {

        // Hien lai gio hang ban dau
        gioHangCu.setVisible(true);

    } else {

        // Truong hop chay rieng trang thanh toan
        new Giohang().setVisible(true);
    }

    // Dong trang thanh toan
    this.dispose();
    }//GEN-LAST:event_btnQuayLaiActionPerformed
    private void khoiTaoThanhToan() {

    grpThanhToan.add(rdoMaQR);
    grpThanhToan.add(rdoTheTinDung);
    grpThanhToan.add(rdoCOD);

    rdoTheTinDung.addItemListener(e -> {
        capNhatNhapThe();
    });

    rdoCOD.setSelected(true);

    capNhatNhapThe();

    // Luon an anh QR tren giao dien chinh
    lblMaQR.setVisible(false);
}
    private void hienThiMaQR() {

    JOptionPane.showMessageDialog(
        this,
        new javax.swing.JLabel(lblMaQR.getIcon()),
        "Quét mã QR để thanh toán",
        JOptionPane.PLAIN_MESSAGE
    );
}
    private void capNhatNhapThe() {

    boolean chonThe = rdoTheTinDung.isSelected();

    txtSoThe.setEnabled(chonThe);
    txtTenChuThe.setEnabled(chonThe);
    txtNgayHetHan.setEnabled(chonThe);
    txtCVV.setEnabled(chonThe);

    // Xoa thong tin the khi chon QR hoac COD
    if (!chonThe) {

        txtSoThe.setText("");
        txtTenChuThe.setText("");
        txtNgayHetHan.setText("");
        txtCVV.setText("");
    }
}
    private String chuanHoaTenChuThe(String ten) {

    ten = Normalizer.normalize(
        ten, Normalizer.Form.NFD
    );

    ten = ten.replaceAll("\\p{M}", "");

    ten = ten.replace("đ", "d")
             .replace("Đ", "D");

    ten = ten.toUpperCase(Locale.ROOT);

    return ten.replaceAll("[^A-Z ]", "");
}
    private void dinhDangTenChuThe() {

    AbstractDocument doc =
        (AbstractDocument) txtTenChuThe.getDocument();

    doc.setDocumentFilter(new DocumentFilter() {

        @Override
        public void insertString(
                FilterBypass fb,
                int offset,
                String text,
                AttributeSet attr)
                throws BadLocationException {

            replace(fb, offset, 0, text, attr);
        }

        @Override
        public void replace(
                FilterBypass fb,
                int offset,
                int length,
                String text,
                AttributeSet attrs)
                throws BadLocationException {

            if (text != null) {

                text = chuanHoaTenChuThe(text);
            }

            super.replace(
                fb, offset, length, text, attrs
            );
        }
    });
}
    
private boolean kiemTraThanhToan() {

    // Kiem tra phuong thuc thanh toan
    if (grpThanhToan.getSelection() == null) {

        JOptionPane.showMessageDialog(
            this,
            "Vui lòng chọn phương thức thanh toán!"
        );

        return false;
    }

    // QR va COD khong can nhap thong tin the
    if (!rdoTheTinDung.isSelected()) {
        return true;
    }

    String soThe = txtSoThe.getText().trim();

    String tenChuThe =
        txtTenChuThe.getText().trim();

    String ngayHetHan =
        txtNgayHetHan.getText().trim();

    String cvv = txtCVV.getText().trim();

    // 1. Kiem tra so the
    if (!soThe.matches("[0-9]{16}")) {

        JOptionPane.showMessageDialog(
            this,
            "Số thẻ phải có đúng 16 chữ số!"
        );

        txtSoThe.requestFocus();
        return false;
    }

    // 2. Kiem tra ten chu the
    if (!tenChuThe.matches("[A-Z]+(?: +[A-Z]+)*")) {

        JOptionPane.showMessageDialog(
            this,
            "Tên chủ thẻ phải viết hoa không dấu!"
        );

        txtTenChuThe.requestFocus();
        return false;
    }

    // 3. Kiem tra dinh dang ngay het han
    if (!ngayHetHan.matches(
            "(0[1-9]|1[0-2])/[0-9]{2}")) {

        JOptionPane.showMessageDialog(
            this,
            "Ngày hết hạn phải có dạng MM/YY!"
            + "\nVí dụ: 02/27"
        );

        txtNgayHetHan.requestFocus();
        return false;
    }

    // 4. Kiem tra the da het han chua
    int thang = Integer.parseInt(
        ngayHetHan.substring(0, 2)
    );

    int nam = 2000 + Integer.parseInt(
        ngayHetHan.substring(3, 5)
    );

    YearMonth hanThe = YearMonth.of(nam, thang);

    if (hanThe.isBefore(YearMonth.now())) {

        JOptionPane.showMessageDialog(
            this,
            "Thẻ tín dụng đã hết hạn!"
        );

        txtNgayHetHan.requestFocus();
        return false;
    }

    // 5. Kiem tra CVV
    if (!cvv.matches("[0-9]{3}")) {

        JOptionPane.showMessageDialog(
            this,
            "CVV phải có đúng 3 chữ số!"
        );

        txtCVV.requestFocus();
        return false;
    }

    return true;
}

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
        java.awt.EventQueue.invokeLater(() -> new Thanhtoan_DonHang().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnQuayLai;
    private javax.swing.JButton btnXacNhanDatHang;
    private javax.swing.JComboBox<String> cboQuanHuyen;
    private javax.swing.JComboBox<String> cboTinhThanh;
    private javax.swing.JCheckBox chkLuuThongTin;
    private javax.swing.ButtonGroup grpGiaoHang;
    private javax.swing.ButtonGroup grpThanhToan;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JLabel lblCVV;
    private javax.swing.JLabel lblDiaChiCuThe;
    private javax.swing.JLabel lblDiaChiGiaoHang;
    private javax.swing.JLabel lblEmail;
    private javax.swing.JLabel lblHo;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JLabel lblMaQR;
    private javax.swing.JLabel lblNgayHetHan;
    private javax.swing.JLabel lblPhiHoaToc;
    private javax.swing.JLabel lblPhiMienPhi;
    private javax.swing.JLabel lblPhuongThucThanhToan;
    private javax.swing.JLabel lblQuanHuyen;
    private javax.swing.JLabel lblSDT;
    private javax.swing.JLabel lblSoThe;
    private javax.swing.JLabel lblTen;
    private javax.swing.JLabel lblTenChuThe;
    private javax.swing.JLabel lblThoiGianHoaToc;
    private javax.swing.JLabel lblThoiGianMienPhi;
    private javax.swing.JLabel lblTinhThanh;
    private javax.swing.JPanel pnlGiaoMienPhi;
    private javax.swing.JPanel pnlPayPal;
    private javax.swing.JLabel pnlPhuongThucGiaoHang;
    private javax.swing.JPanel pnlTheTinDung;
    private javax.swing.JPanel pnlThongTin;
    private javax.swing.JPanel pnlTomTatDonHang;
    private javax.swing.JRadioButton rdoCOD;
    private javax.swing.JRadioButton rdoGiaoHoaToc;
    private javax.swing.JRadioButton rdoGiaoMienPhi;
    private javax.swing.JRadioButton rdoMaQR;
    private javax.swing.JRadioButton rdoTheTinDung;
    private javax.swing.JTextField txtCVV;
    private javax.swing.JTextField txtDiaChi;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtHo;
    private javax.swing.JTextField txtNgayHetHan;
    private javax.swing.JTextField txtSDT;
    private javax.swing.JTextField txtSoThe;
    private javax.swing.JTextField txtTen;
    private javax.swing.JTextField txtTenChuThe;
    // End of variables declaration//GEN-END:variables
}
