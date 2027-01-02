package admin;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;

public class PnlTaiKhoan extends javax.swing.JPanel implements Reloadable {

    private final AdminData data;
    private int selected = -1;
    private boolean dangCapNhatBoLoc = false;
    private String boLocKpiHienTai = "ALL";

    private static final String[] COLS = new String[]{"Mã TK", "Tên đăng nhập", "Vai trò", "Trạng thái"};
    private static final String LOC_TAT_CA_VAI_TRO = "Tất cả vai trò";
    private static final String LOC_TAT_CA_TRANG_THAI = "Tất cả trạng thái";
    private static final DateTimeFormatter LOG_TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss dd/MM/yyyy");
    private static final DateTimeFormatter FILE_TIME_FMT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmm");
    private static final SecureRandom RANDOM = new SecureRandom();

    private final Map<Integer, String> lyDoKhoa = new HashMap<>();
    private final Map<Integer, String> matKhauTam = new HashMap<>();
    private final List<LogEntry> nhatKy = new ArrayList<>();

    private JComboBox<String> cboLocVaiTro;
    private JComboBox<String> cboLocTrangThai;
    private JButton btnToggleLock;
    private JButton btnResetPass;
    private JButton btnAuditLog;
    private JButton btnExportCsv;

    private JPanel cardTong;
    private JPanel cardHoatDong;
    private JPanel cardBiKhoa;
    private JPanel cardKhach;
    private JLabel lblKpiTong;
    private JLabel lblKpiHoatDong;
    private JLabel lblKpiBiKhoa;
    private JLabel lblKpiKhach;

    private JPanel pnlCardBaoMat;
    private JLabel lblTrangThaiBadge;
    private JTextArea txtThongTinPhu;

    private static class LogEntry {
        final String thoiGian;
        final String hanhDong;
        final String taiKhoan;
        final String chiTiet;

        LogEntry(String thoiGian, String hanhDong, String taiKhoan, String chiTiet) {
            this.thoiGian = thoiGian;
            this.hanhDong = hanhDong;
            this.taiKhoan = taiKhoan;
            this.chiTiet = chiTiet;
        }
    }

    public PnlTaiKhoan() {
        this(new AdminData());
    }

    public PnlTaiKhoan(AdminData data) {
        this.data = data;
        initComponents();
        Ui.stylePage(this);
        Ui.table(tblData);
        Ui.search(txtSearch, tblData);

        btnRefresh.addActionListener(e -> {
            dangCapNhatBoLoc = true;
            txtSearch.setText("");
            cboLocVaiTro.setSelectedIndex(0);
            cboLocTrangThai.setSelectedIndex(0);
            boLocKpiHienTai = "ALL";
            dangCapNhatBoLoc = false;
            reload();
        });

        tblData.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                if (tblData.getSelectedRow() >= 0) {
                    selected = Ui.selectedId(tblData);
                    loadSelected();
                } else {
                    selected = -1;
                    capNhatTrangThaiNut(null);
                    capNhatCardBaoMat(null);
                }
            }
        });

        setup();
        reload();
    }

    private void setup() {
        Color nenChiDoc = new Color(241, 245, 249);
        txtMa.setEditable(false);
        txtTen.setEditable(false);
        txtMa.setBackground(nenChiDoc);
        txtTen.setBackground(nenChiDoc);
        txtSearch.setColumns(12);
        txtSearch.setToolTipText("Phím tắt Ctrl+F · Nhập mã TK, tên đăng nhập, vai trò hoặc trạng thái");
        btnRefresh.setPreferredSize(new Dimension(96, 34));
        btnRefresh.setToolTipText("Xóa toàn bộ bộ lọc và tải lại danh sách");
        cboVaiTro.setToolTipText("Bản demo chưa hỗ trợ đổi vai trò khi chưa chuyển hồ sơ khách hàng");

        // 1. Dải 4 thẻ KPI bấm để lọc nhanh (đặt vào vùng CENTER đang trống của pnlHeading)
        pnlHeading.setLayout(new BorderLayout(0, 8));
        pnlHeading.add(taoPanelKpi(), BorderLayout.CENTER);
        pnlHeading.revalidate();

        // 2. Thêm 2 bộ lọc Vai trò & Trạng thái vào thanh tìm kiếm
        cboLocVaiTro = new JComboBox<>(new String[]{LOC_TAT_CA_VAI_TRO, "Admin", "KhachHang"});
        cboLocVaiTro.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cboLocVaiTro.setPreferredSize(new Dimension(124, 34));
        cboLocVaiTro.addActionListener(e -> {
            if (!dangCapNhatBoLoc) {
                dongBoTrangThaiKpiTuCombo();
                capNhatBang();
            }
        });

        cboLocTrangThai = new JComboBox<>(new String[]{LOC_TAT_CA_TRANG_THAI, "Hoạt động", "Bị khóa"});
        cboLocTrangThai.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cboLocTrangThai.setPreferredSize(new Dimension(132, 34));
        cboLocTrangThai.addActionListener(e -> {
            if (!dangCapNhatBoLoc) {
                dongBoTrangThaiKpiTuCombo();
                capNhatBang();
            }
        });

        pnlSearch.add(cboLocVaiTro);
        pnlSearch.add(cboLocTrangThai);
        pnlSearch.revalidate();
        pnlSearch.repaint();

        // 3. Thẻ "Bảo mật & Ghi chú" lấp gọn vùng trống CENTER của pnlFieldsHolder
        JPanel pnlInfoWrap = new JPanel(new BorderLayout());
        pnlInfoWrap.setBackground(Color.WHITE);
        pnlInfoWrap.setBorder(BorderFactory.createEmptyBorder(14, 0, 8, 0));

        pnlCardBaoMat = new JPanel(new BorderLayout(0, 6));
        lblTrangThaiBadge = new JLabel("Chưa chọn tài khoản");
        lblTrangThaiBadge.setFont(new Font("Segoe UI", Font.BOLD, 12));

        txtThongTinPhu = new JTextArea();
        txtThongTinPhu.setEditable(false);
        txtThongTinPhu.setOpaque(false);
        txtThongTinPhu.setLineWrap(true);
        txtThongTinPhu.setWrapStyleWord(true);
        txtThongTinPhu.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtThongTinPhu.setForeground(new Color(71, 85, 105));
        txtThongTinPhu.setFocusable(false);

        pnlCardBaoMat.add(lblTrangThaiBadge, BorderLayout.NORTH);
        pnlCardBaoMat.add(txtThongTinPhu, BorderLayout.CENTER);
        pnlInfoWrap.add(pnlCardBaoMat, BorderLayout.NORTH);

        pnlFieldsHolder.add(pnlInfoWrap, BorderLayout.CENTER);
        pnlFieldsHolder.revalidate();

        // 4. Mở rộng cụm nút thành lưới 3x2: Cập nhật | Bỏ chọn | Khóa/Mở | Đặt lại MK | Nhật ký | Xuất CSV
        btnToggleLock = taoNutPhu("Khóa / Mở", new Color(203, 213, 225), new Color(100, 116, 139), true);
        btnResetPass = taoNutPhu("Đặt lại MK", new Color(203, 213, 225), new Color(100, 116, 139), true);
        btnAuditLog = taoNutPhu("Nhật ký", new Color(237, 242, 249), new Color(30, 46, 65), false);
        btnExportCsv = taoNutPhu("Xuất CSV", new Color(237, 242, 249), new Color(30, 46, 65), false);

        btnResetPass.setToolTipText("Sinh mật khẩu ngẫu nhiên tạm thời (demo) và tự sao chép");
        btnAuditLog.setToolTipText("Xem lịch sử thao tác quản trị tài khoản trong phiên");
        btnExportCsv.setToolTipText("Xuất danh sách đang lọc ra tệp CSV mở bằng Excel");

        pnlActions.add(btnToggleLock);
        pnlActions.add(btnResetPass);
        pnlActions.add(btnAuditLog);
        pnlActions.add(btnExportCsv);
        pnlActions.revalidate();
        pnlActions.repaint();

        btnClear.addActionListener(e -> clear());
        btnUpdate.addActionListener(e -> capNhatTaiKhoan());
        btnToggleLock.addActionListener(e -> daoTrangThaiKhoa());
        btnResetPass.addActionListener(e -> datLaiMatKhauDemo());
        btnAuditLog.addActionListener(e -> xemNhatKy());
        btnExportCsv.addActionListener(e -> xuatCsv());

        // 5. Nháy đúp dòng trên bảng để mở hộp thoại xem nhanh chi tiết & lịch sử của riêng tài khoản
        tblData.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tblData.getSelectedRow() >= 0) {
                    xemChiTietNhanh();
                }
            }
        });

        dangKyPhimTat();
    }

    private JPanel taoPanelKpi() {
        JPanel pnlKpi = new JPanel(new GridLayout(1, 4, 10, 0));
        pnlKpi.setBackground(new Color(245, 247, 250));
        pnlKpi.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));

        lblKpiTong = new JLabel("0");
        lblKpiHoatDong = new JLabel("0");
        lblKpiBiKhoa = new JLabel("0");
        lblKpiKhach = new JLabel("0");

        cardTong = taoTheKpi("Tổng tài khoản (tất cả)", lblKpiTong, new Color(39, 91, 160), () -> apDungLocKpi("ALL"));
        cardHoatDong = taoTheKpi("Đang hoạt động", lblKpiHoatDong, new Color(22, 163, 74), () -> apDungLocKpi("ACTIVE"));
        cardBiKhoa = taoTheKpi("Bị khóa", lblKpiBiKhoa, new Color(220, 53, 69), () -> apDungLocKpi("LOCKED"));
        cardKhach = taoTheKpi("Tài khoản khách", lblKpiKhach, new Color(2, 132, 199), () -> apDungLocKpi("CUSTOMER"));

        pnlKpi.add(cardTong);
        pnlKpi.add(cardHoatDong);
        pnlKpi.add(cardBiKhoa);
        pnlKpi.add(cardKhach);
        return pnlKpi;
    }

    private JPanel taoTheKpi(String tieuDe, JLabel lblGiaTri, Color mauNhan, Runnable onClick) {
        JPanel card = new JPanel(new GridLayout(2, 1, 0, 1));
        card.setBackground(Color.WHITE);
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.setToolTipText("Bấm để lọc nhanh: " + tieuDe);

        JLabel lblTieuDe = new JLabel(tieuDe);
        lblTieuDe.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblTieuDe.setForeground(new Color(100, 116, 139));

        lblGiaTri.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblGiaTri.setForeground(mauNhan);

        card.add(lblTieuDe);
        card.add(lblGiaTri);
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                onClick.run();
            }
        });
        return card;
    }

    private void capNhatVienKpi() {
        setVienCard(cardTong, new Color(39, 91, 160), "ALL".equals(boLocKpiHienTai));
        setVienCard(cardHoatDong, new Color(22, 163, 74), "ACTIVE".equals(boLocKpiHienTai));
        setVienCard(cardBiKhoa, new Color(220, 53, 69), "LOCKED".equals(boLocKpiHienTai));
        setVienCard(cardKhach, new Color(2, 132, 199), "CUSTOMER".equals(boLocKpiHienTai));
    }

    private void setVienCard(JPanel card, Color mauNhan, boolean dangChon) {
        if (card == null) {
            return;
        }
        Border vienNgoai = dangChon
            ? BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 0, 0, 0, mauNhan),
                BorderFactory.createLineBorder(mauNhan, 1)
            )
            : BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 0, 0, 0, mauNhan),
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1)
            );
        card.setBorder(BorderFactory.createCompoundBorder(
            vienNgoai,
            BorderFactory.createEmptyBorder(7, 12, 7, 12)
        ));
    }

    private void apDungLocKpi(String loai) {
        dangCapNhatBoLoc = true;
        if ("ALL".equals(loai)) {
            cboLocVaiTro.setSelectedIndex(0);
            cboLocTrangThai.setSelectedIndex(0);
        } else if ("ACTIVE".equals(loai)) {
            cboLocVaiTro.setSelectedIndex(0);
            cboLocTrangThai.setSelectedItem("Hoạt động");
        } else if ("LOCKED".equals(loai)) {
            cboLocVaiTro.setSelectedIndex(0);
            cboLocTrangThai.setSelectedItem("Bị khóa");
        } else if ("CUSTOMER".equals(loai)) {
            cboLocVaiTro.setSelectedItem("KhachHang");
            cboLocTrangThai.setSelectedIndex(0);
        }
        boLocKpiHienTai = loai;
        dangCapNhatBoLoc = false;
        capNhatBang();
    }

    private void dongBoTrangThaiKpiTuCombo() {
        String vt = String.valueOf(cboLocVaiTro.getSelectedItem());
        String tt = String.valueOf(cboLocTrangThai.getSelectedItem());
        if (LOC_TAT_CA_VAI_TRO.equals(vt) && LOC_TAT_CA_TRANG_THAI.equals(tt)) {
            boLocKpiHienTai = "ALL";
        } else if (LOC_TAT_CA_VAI_TRO.equals(vt) && "Hoạt động".equals(tt)) {
            boLocKpiHienTai = "ACTIVE";
        } else if (LOC_TAT_CA_VAI_TRO.equals(vt) && "Bị khóa".equals(tt)) {
            boLocKpiHienTai = "LOCKED";
        } else if ("KhachHang".equals(vt) && LOC_TAT_CA_TRANG_THAI.equals(tt)) {
            boLocKpiHienTai = "CUSTOMER";
        } else {
            boLocKpiHienTai = "";
        }
    }

    private JButton taoNutPhu(String text, Color bg, Color fg, boolean bold) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", bold ? Font.BOLD : Font.PLAIN, 14));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setPreferredSize(new Dimension(126, 36));
        return btn;
    }

    private void dangKyPhimTat() {
        getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
            .put(KeyStroke.getKeyStroke(KeyEvent.VK_F, KeyEvent.CTRL_DOWN_MASK), "focusSearch");
        getActionMap().put("focusSearch", new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                txtSearch.requestFocusInWindow();
                txtSearch.selectAll();
            }
        });

        getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
            .put(KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0), "refreshKeepFilter");
        getActionMap().put("refreshKeepFilter", new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                capNhatBang();
            }
        });

        getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
            .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "clearSelection");
        getActionMap().put("clearSelection", new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                clear();
            }
        });
    }

    @Override
    public void reload() {
        capNhatBang();
    }

    private void capNhatBang() {
        String locVaiTro = String.valueOf(cboLocVaiTro.getSelectedItem());
        String locTrangThai = String.valueOf(cboLocTrangThai.getSelectedItem());

        Object[][] rows = data.accounts.values().stream()
            .filter(a -> LOC_TAT_CA_VAI_TRO.equals(locVaiTro)
                || locVaiTro.equalsIgnoreCase(safe(a.role)))
            .filter(a -> {
                String trangThaiText = a.active ? "Hoạt động" : "Bị khóa";
                return LOC_TAT_CA_TRANG_THAI.equals(locTrangThai)
                    || locTrangThai.equals(trangThaiText);
            })
            .map(a -> new Object[]{
                a.id,
                safe(a.username),
                safe(a.role),
                a.active ? "Hoạt động" : "Bị khóa"
            })
            .toArray(Object[][]::new);

        Ui.rows(tblData, COLS, rows);
        chinhGiaoDienCot();

        long tong = data.accounts.size();
        long hoatDong = data.accounts.values().stream().filter(a -> a.active).count();
        long biKhoa = tong - hoatDong;
        long khach = data.accounts.values().stream()
            .filter(a -> "KhachHang".equalsIgnoreCase(safe(a.role))).count();

        lblKpiTong.setText(String.valueOf(tong));
        lblKpiHoatDong.setText(String.valueOf(hoatDong));
        lblKpiBiKhoa.setText(String.valueOf(biKhoa));
        lblKpiKhach.setText(String.valueOf(khach));
        capNhatVienKpi();

        lblSubtitle.setText(
            "Hiển thị " + rows.length + "/" + tong + " tài khoản · Phím tắt: Ctrl+F tìm, F5 tải lại, Esc bỏ chọn"
        );

        clear();
        Ui.filter(txtSearch, tblData);
    }

    private void clear() {
        selected = -1;
        tblData.clearSelection();
        txtMa.setText("");
        txtTen.setText("");
        cboVaiTro.setSelectedIndex(0);
        cboTrangThai.setSelectedIndex(0);
        capNhatTrangThaiNut(null);
        capNhatCardBaoMat(null);
    }

    private void loadSelected() {
        AdminData.Account a = data.accounts.get(selected);
        if (a != null) {
            txtMa.setText(String.valueOf(a.id));
            txtTen.setText(safe(a.username));
            cboVaiTro.setSelectedItem(safe(a.role));
            cboTrangThai.setSelectedIndex(a.active ? 0 : 1);
            capNhatTrangThaiNut(a);
            capNhatCardBaoMat(a);
        } else {
            capNhatTrangThaiNut(null);
            capNhatCardBaoMat(null);
        }
    }

    private void capNhatTrangThaiNut(AdminData.Account a) {
        if (btnToggleLock == null || btnResetPass == null) {
            return;
        }
        boolean laAdmin = a != null && "Admin".equalsIgnoreCase(safe(a.role));
        if (a == null || laAdmin) {
            btnToggleLock.setText(a == null ? "Khóa / Mở" : "Khóa TK");
            btnToggleLock.setEnabled(false);
            btnToggleLock.setBackground(new Color(203, 213, 225));
            btnToggleLock.setForeground(new Color(100, 116, 139));

            btnResetPass.setEnabled(false);
            btnResetPass.setBackground(new Color(203, 213, 225));
            btnResetPass.setForeground(new Color(100, 116, 139));
        } else {
            if (a.active) {
                btnToggleLock.setText("Khóa TK");
                btnToggleLock.setBackground(new Color(220, 53, 69));
                btnToggleLock.setForeground(Color.WHITE);
            } else {
                btnToggleLock.setText("Mở khóa");
                btnToggleLock.setBackground(new Color(22, 163, 74));
                btnToggleLock.setForeground(Color.WHITE);
            }
            btnToggleLock.setEnabled(true);

            btnResetPass.setEnabled(true);
            btnResetPass.setBackground(new Color(2, 132, 199));
            btnResetPass.setForeground(Color.WHITE);
        }
    }

    private void capNhatCardBaoMat(AdminData.Account a) {
        if (pnlCardBaoMat == null) {
            return;
        }
        if (a == null) {
            pnlCardBaoMat.setBackground(new Color(248, 250, 252));
            pnlCardBaoMat.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
            ));
            lblTrangThaiBadge.setForeground(new Color(71, 85, 105));
            lblTrangThaiBadge.setText("Bảo mật & Ghi chú");
            txtThongTinPhu.setText(
                "Chọn một dòng để xem quyền hạn, lý do khóa hoặc thao tác nhanh.\n"
                + "Mẹo: nháy đúp vào dòng để xem lịch sử riêng của tài khoản."
            );
            return;
        }

        if (a.active) {
            pnlCardBaoMat.setBackground(new Color(240, 253, 244));
            pnlCardBaoMat.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(187, 247, 208), 1),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
            ));
            lblTrangThaiBadge.setForeground(new Color(22, 101, 52));
            lblTrangThaiBadge.setText("● Hoạt động · " + safe(a.role));
        } else {
            pnlCardBaoMat.setBackground(new Color(254, 242, 242));
            pnlCardBaoMat.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(254, 202, 202), 1),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
            ));
            lblTrangThaiBadge.setForeground(new Color(153, 27, 27));
            lblTrangThaiBadge.setText("● Bị khóa · Đã chặn truy cập");
        }

        StringBuilder sb = new StringBuilder();
        if ("Admin".equalsIgnoreCase(safe(a.role))) {
            sb.append("Quyền hạn: Toàn quyền quản trị (được bảo vệ ở bản demo).");
        } else {
            sb.append("Quyền hạn: Đặt sách và theo dõi đơn hàng cá nhân.");
        }
        if (!a.active) {
            String lyDo = lyDoKhoa.getOrDefault(a.id, "Không ghi rõ lý do");
            sb.append("\nLý do khóa: ").append(lyDo);
        }
        String mkTam = matKhauTam.get(a.id);
        if (mkTam != null) {
            sb.append("\nMật khẩu tạm (phiên này): ").append(mkTam);
        }

        LogEntry ganNhat = nhatKy.stream()
            .filter(log -> safe(a.username).equalsIgnoreCase(log.taiKhoan))
            .findFirst()
            .orElse(null);
        if (ganNhat != null) {
            sb.append("\nGần nhất: ").append(ganNhat.hanhDong).append(" (").append(ganNhat.thoiGian).append(")");
        }
        txtThongTinPhu.setText(sb.toString());
    }

    private void capNhatTaiKhoan() {
        AdminData.Account a = data.accounts.get(selected);
        if (a == null) {
            Ui.warn(this, "Vui lòng chọn một tài khoản trên bảng.");
            return;
        }

        String vaiTroCu = safe(a.role);
        String vaiTroMoi = String.valueOf(cboVaiTro.getSelectedItem());
        boolean activeMoi = cboTrangThai.getSelectedIndex() == 0;

        if ("Admin".equalsIgnoreCase(vaiTroCu)
                && (!"Admin".equalsIgnoreCase(vaiTroMoi) || !activeMoi)) {
            Ui.warn(this, "Bản demo không cho phép khóa hoặc hạ quyền tài khoản Admin.");
            loadSelected();
            return;
        }
        if (!vaiTroCu.equals(vaiTroMoi)) {
            Ui.warn(this, "Không thể đổi vai trò khi chưa có chức năng chuyển hồ sơ khách hàng.");
            cboVaiTro.setSelectedItem(vaiTroCu);
            return;
        }
        if (a.active == activeMoi) {
            JOptionPane.showMessageDialog(
                this,
                "Trạng thái tài khoản \"" + safe(a.username) + "\" không có thay đổi.",
                "Thông báo",
                JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        if (!activeMoi) {
            String lyDo = hoiLyDoKhoa(safe(a.username));
            if (lyDo == null) {
                cboTrangThai.setSelectedIndex(0);
                return;
            }
            a.active = false;
            lyDoKhoa.put(a.id, lyDo);
            ghiNhatKy("Khóa tài khoản", safe(a.username), "Lý do: " + lyDo);
        } else {
            a.active = true;
            lyDoKhoa.remove(a.id);
            ghiNhatKy("Mở khóa tài khoản", safe(a.username), "Khôi phục quyền đăng nhập");
        }

        int idVuaSua = a.id;
        reload();
        chonLaiDongTheoId(idVuaSua);

        String trangThaiMoi = activeMoi ? "Hoạt động" : "Bị khóa";
        JOptionPane.showMessageDialog(
            this,
            "Đã cập nhật tài khoản \"" + safe(a.username) + "\" sang trạng thái: " + trangThaiMoi + ".",
            "Thông báo",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void daoTrangThaiKhoa() {
        AdminData.Account a = data.accounts.get(selected);
        if (a == null) {
            Ui.warn(this, "Vui lòng chọn một tài khoản trên bảng.");
            return;
        }
        if ("Admin".equalsIgnoreCase(safe(a.role))) {
            Ui.warn(this, "Bản demo không cho phép khóa tài khoản Admin.");
            return;
        }

        boolean seMoKhoa = !a.active;
        if (!seMoKhoa) {
            String lyDo = hoiLyDoKhoa(safe(a.username));
            if (lyDo == null) {
                return;
            }
            a.active = false;
            lyDoKhoa.put(a.id, lyDo);
            ghiNhatKy("Khóa tài khoản", safe(a.username), "Lý do: " + lyDo);
        } else {
            int chon = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc chắn muốn mở khóa tài khoản \"" + safe(a.username) + "\"?",
                "Xác nhận mở khóa",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
            );
            if (chon != JOptionPane.YES_OPTION) {
                return;
            }
            a.active = true;
            lyDoKhoa.remove(a.id);
            ghiNhatKy("Mở khóa tài khoản", safe(a.username), "Khôi phục quyền đăng nhập");
        }

        int idVuaSua = a.id;
        reload();
        chonLaiDongTheoId(idVuaSua);

        String hanhDong = seMoKhoa ? "mở khóa" : "khóa";
        JOptionPane.showMessageDialog(
            this,
            "Đã " + hanhDong + " tài khoản \"" + safe(a.username) + "\" thành công!",
            "Thông báo",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    private String hoiLyDoKhoa(String username) {
        String[] goiY = {
            "Vi phạm điều khoản sử dụng",
            "Nghi ngờ đăng nhập bất thường",
            "Khách hàng yêu cầu tạm khóa",
            "Thông tin tài khoản không hợp lệ"
        };
        JComboBox<String> cboLyDo = new JComboBox<>(goiY);
        cboLyDo.setEditable(true);
        cboLyDo.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JPanel panel = new JPanel(new GridLayout(0, 1, 0, 6));
        panel.add(new JLabel("Chọn hoặc tự nhập lý do khóa tài khoản \"" + username + "\":"));
        panel.add(cboLyDo);

        int chon = JOptionPane.showConfirmDialog(
            this,
            panel,
            "Xác nhận khóa tài khoản",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        if (chon != JOptionPane.OK_OPTION) {
            return null;
        }
        String lyDo = String.valueOf(cboLyDo.getEditor().getItem()).trim();
        return lyDo.isEmpty() ? "Không ghi rõ lý do" : lyDo;
    }

    private void datLaiMatKhauDemo() {
        AdminData.Account a = data.accounts.get(selected);
        if (a == null) {
            Ui.warn(this, "Vui lòng chọn một tài khoản trên bảng.");
            return;
        }
        if ("Admin".equalsIgnoreCase(safe(a.role))) {
            Ui.warn(this, "Bản demo không cho phép đặt lại mật khẩu Admin.");
            return;
        }

        String matKhauMoi = taoMatKhauNgauNhien(10);
        int chon = JOptionPane.showConfirmDialog(
            this,
            "Đặt lại mật khẩu tạm cho tài khoản \"" + safe(a.username) + "\"?\n"
            + "Mật khẩu mới: " + matKhauMoi + "\n"
            + "(Tự sao chép vào bộ nhớ tạm · bản demo lưu trong phiên làm việc)",
            "Đặt lại mật khẩu tạm",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        if (chon != JOptionPane.OK_OPTION) {
            return;
        }

        matKhauTam.put(a.id, matKhauMoi);
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(matKhauMoi), null);
        ghiNhatKy("Đặt lại MK (demo)", safe(a.username), "Đã sinh mật khẩu tạm & sao chép");
        capNhatCardBaoMat(a);

        JOptionPane.showMessageDialog(
            this,
            "Đã đặt lại mật khẩu tạm và sao chép vào Clipboard:\n" + matKhauMoi,
            "Thành công",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    private String taoMatKhauNgauNhien(int doDai) {
        String hoa = "ABCDEFGHJKLMNPQRSTUVWXYZ";
        String thuong = "abcdefghijkmnopqrstuvwxyz";
        String so = "23456789";
        String dacBiet = "@#%*!";
        String tatCa = hoa + thuong + so + dacBiet;

        List<Character> chars = new ArrayList<>();
        chars.add(hoa.charAt(RANDOM.nextInt(hoa.length())));
        chars.add(thuong.charAt(RANDOM.nextInt(thuong.length())));
        chars.add(so.charAt(RANDOM.nextInt(so.length())));
        chars.add(dacBiet.charAt(RANDOM.nextInt(dacBiet.length())));
        while (chars.size() < doDai) {
            chars.add(tatCa.charAt(RANDOM.nextInt(tatCa.length())));
        }
        Collections.shuffle(chars, RANDOM);

        StringBuilder sb = new StringBuilder();
        for (char c : chars) {
            sb.append(c);
        }
        return sb.toString();
    }

    private void xemNhatKy() {
        if (nhatKy.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Chưa có thao tác nào được ghi nhận trong phiên làm việc này.",
                "Nhật ký hoạt động",
                JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }
        Object[][] rows = nhatKy.stream()
            .map(l -> new Object[]{l.thoiGian, l.hanhDong, l.taiKhoan, l.chiTiet})
            .toArray(Object[][]::new);
        Ui.showRows(
            this,
            "Nhật ký quản trị tài khoản (" + nhatKy.size() + " thao tác)",
            new String[]{"Thời gian", "Hành động", "Tài khoản", "Chi tiết"},
            rows
        );
    }

    private void xemChiTietNhanh() {
        AdminData.Account a = data.accounts.get(selected);
        if (a == null) {
            return;
        }
        List<Object[]> rows = new ArrayList<>();
        rows.add(new Object[]{"Mã tài khoản", String.valueOf(a.id)});
        rows.add(new Object[]{"Tên đăng nhập", safe(a.username)});
        rows.add(new Object[]{"Vai trò", safe(a.role)});
        rows.add(new Object[]{"Trạng thái", a.active ? "Hoạt động" : "Bị khóa"});
        if (!a.active) {
            rows.add(new Object[]{"Lý do khóa", lyDoKhoa.getOrDefault(a.id, "Không ghi rõ lý do")});
        }
        if (matKhauTam.containsKey(a.id)) {
            rows.add(new Object[]{"Mật khẩu tạm (demo)", matKhauTam.get(a.id)});
        }
        for (LogEntry log : nhatKy) {
            if (safe(a.username).equalsIgnoreCase(log.taiKhoan)) {
                rows.add(new Object[]{log.thoiGian, log.hanhDong + " — " + log.chiTiet});
            }
        }
        Ui.showRows(
            this,
            "Hồ sơ & lịch sử tài khoản: " + safe(a.username),
            new String[]{"Mục / Thời gian", "Thông tin"},
            rows.toArray(Object[][]::new)
        );
    }

    private void xuatCsv() {
        int soDong = tblData.getRowCount();
        if (soDong == 0) {
            Ui.warn(this, "Không có dữ liệu nào đang hiển thị để xuất CSV.");
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Chọn nơi lưu danh sách tài khoản");
        chooser.setFileFilter(new FileNameExtensionFilter("Tệp CSV mở bằng Excel (*.csv)", "csv"));
        chooser.setSelectedFile(new File("danh_sach_tai_khoan_" + LocalDateTime.now().format(FILE_TIME_FMT) + ".csv"));

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getParentFile(), file.getName() + ".csv");
        }

        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            // Ghi BOM UTF-8 để Microsoft Excel đọc đúng tiếng Việt có dấu
            bw.write('\uFEFF');
            bw.write("Mã TK,Tên đăng nhập,Vai trò,Trạng thái,Lý do khóa");
            bw.newLine();

            for (int r = 0; r < soDong; r++) {
                String idStr = safe(tblData.getValueAt(r, 0));
                String user = safe(tblData.getValueAt(r, 1));
                String role = safe(tblData.getValueAt(r, 2));
                String status = safe(tblData.getValueAt(r, 3));
                String lyDo = "";
                try {
                    lyDo = lyDoKhoa.getOrDefault(Integer.parseInt(idStr), "");
                } catch (NumberFormatException ignored) {
                }

                bw.write(csvEscape(idStr) + ","
                        + csvEscape(user) + ","
                        + csvEscape(role) + ","
                        + csvEscape(status) + ","
                        + csvEscape(lyDo));
                bw.newLine();
            }

            ghiNhatKy("Xuất CSV", soDong + " tài khoản", file.getName());
            JOptionPane.showMessageDialog(
                this,
                "Đã xuất " + soDong + " tài khoản ra tệp:\n" + file.getAbsolutePath(),
                "Xuất CSV thành công",
                JOptionPane.INFORMATION_MESSAGE
            );
        } catch (Exception ex) {
            Ui.warn(this, "Không thể xuất tệp CSV: " + ex.getMessage());
        }
    }

    private String csvEscape(String value) {
        String s = safe(value);
        if (s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("\r")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }

    private void ghiNhatKy(String hanhDong, String taiKhoan, String chiTiet) {
        nhatKy.add(0, new LogEntry(LocalDateTime.now().format(LOG_TIME_FMT), hanhDong, taiKhoan, chiTiet));
        if (nhatKy.size() > 200) {
            nhatKy.remove(nhatKy.size() - 1);
        }
    }

    private void chinhGiaoDienCot() {
        if (tblData.getColumnModel().getColumnCount() < 4) {
            return;
        }
        tblData.getColumnModel().getColumn(0).setPreferredWidth(64);
        tblData.getColumnModel().getColumn(1).setPreferredWidth(210);
        tblData.getColumnModel().getColumn(2).setPreferredWidth(115);
        tblData.getColumnModel().getColumn(3).setPreferredWidth(115);

        DefaultTableCellRenderer idRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(SwingConstants.CENTER);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                    c.setForeground(new Color(100, 116, 139));
                }
                return c;
            }
        };

        DefaultTableCellRenderer userRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String role = safe(table.getValueAt(row, 2));
                setFont(new Font("Segoe UI", "Admin".equalsIgnoreCase(role) ? Font.BOLD : Font.PLAIN, 13));
                setHorizontalAlignment(SwingConstants.LEFT);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                    c.setForeground(new Color(30, 46, 65));
                }
                return c;
            }
        };

        DefaultTableCellRenderer roleRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                boolean laAdmin = "Admin".equalsIgnoreCase(safe(value));
                setHorizontalAlignment(SwingConstants.CENTER);
                setFont(new Font("Segoe UI", laAdmin ? Font.BOLD : Font.PLAIN, 13));
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                    c.setForeground(laAdmin ? new Color(39, 91, 160) : new Color(71, 85, 105));
                }
                return c;
            }
        };

        DefaultTableCellRenderer statusRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                boolean active = "Hoạt động".equalsIgnoreCase(safe(value));
                setHorizontalAlignment(SwingConstants.CENTER);
                setFont(new Font("Segoe UI", Font.BOLD, 12));
                if (!isSelected) {
                    c.setBackground(active ? new Color(220, 252, 231) : new Color(254, 226, 226));
                    c.setForeground(active ? new Color(22, 101, 52) : new Color(153, 27, 27));
                }
                return c;
            }
        };

        tblData.getColumnModel().getColumn(0).setCellRenderer(idRenderer);
        tblData.getColumnModel().getColumn(1).setCellRenderer(userRenderer);
        tblData.getColumnModel().getColumn(2).setCellRenderer(roleRenderer);
        tblData.getColumnModel().getColumn(3).setCellRenderer(statusRenderer);
    }

    private void chonLaiDongTheoId(int id) {
        String idStr = String.valueOf(id);
        for (int row = 0; row < tblData.getRowCount(); row++) {
            Object val = tblData.getValueAt(row, 0);
            if (val != null && idStr.equals(val.toString())) {
                tblData.setRowSelectionInterval(row, row);
                tblData.scrollRectToVisible(tblData.getCellRect(row, 0, true));
                return;
            }
        }
    }

    private String safe(Object value) {
        return value == null ? "" : value.toString();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlHeading = new javax.swing.JPanel();
        pnlTitles = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        lblSubtitle = new javax.swing.JLabel();
        pnlSearch = new javax.swing.JPanel();
        lblSearch = new javax.swing.JLabel();
        txtSearch = new javax.swing.JTextField();
        btnRefresh = new javax.swing.JButton();
        spTable = new javax.swing.JScrollPane();
        tblData = new javax.swing.JTable();
        pnlDetail = new javax.swing.JPanel();
        lblDetail = new javax.swing.JLabel();
        spFields = new javax.swing.JScrollPane();
        pnlFieldsHolder = new javax.swing.JPanel();
        pnlFields = new javax.swing.JPanel();
        rowMa = new javax.swing.JPanel();
        lblMa = new javax.swing.JLabel();
        txtMa = new javax.swing.JTextField();
        rowTen = new javax.swing.JPanel();
        lblTen = new javax.swing.JLabel();
        txtTen = new javax.swing.JTextField();
        rowVaiTro = new javax.swing.JPanel();
        lblVaiTro = new javax.swing.JLabel();
        cboVaiTro = new javax.swing.JComboBox<>();
        rowTrangThai = new javax.swing.JPanel();
        lblTrangThai = new javax.swing.JLabel();
        cboTrangThai = new javax.swing.JComboBox<>();
        pnlActions = new javax.swing.JPanel();
        btnUpdate = new javax.swing.JButton();
        btnClear = new javax.swing.JButton();

        setBackground(new java.awt.Color(245, 247, 250));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(18, 18, 18, 18));
        setLayout(new java.awt.BorderLayout(14, 14));

        pnlHeading.setBackground(new java.awt.Color(245, 247, 250));
        pnlHeading.setLayout(new java.awt.BorderLayout(0, 5));

        pnlTitles.setBackground(new java.awt.Color(245, 247, 250));
        pnlTitles.setLayout(new java.awt.GridLayout(2, 1, 0, 0));

        lblTitle.setText("Quản lý tài khoản");
        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 25)); // NOI18N
        lblTitle.setForeground(new java.awt.Color(30, 46, 65));
        pnlTitles.add(lblTitle);

        lblSubtitle.setText("Theo dõi vai trò và trạng thái tài khoản");
        lblSubtitle.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblSubtitle.setForeground(new java.awt.Color(96, 112, 130));
        pnlTitles.add(lblSubtitle);

        pnlHeading.add(pnlTitles, java.awt.BorderLayout.NORTH);

        pnlSearch.setBackground(new java.awt.Color(255, 255, 255));
        pnlSearch.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 8));

        lblSearch.setText("Tìm kiếm:");
        lblSearch.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblSearch.setForeground(new java.awt.Color(30, 46, 65));
        pnlSearch.add(lblSearch);

        txtSearch.setColumns(19);
        txtSearch.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        pnlSearch.add(txtSearch);

        btnRefresh.setText("Làm mới");
        btnRefresh.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnRefresh.setForeground(new java.awt.Color(30, 46, 65));
        btnRefresh.setBackground(new java.awt.Color(237, 242, 249));
        btnRefresh.setFocusPainted(false);
        btnRefresh.setOpaque(true);
        btnRefresh.setBorderPainted(false);
        btnRefresh.setPreferredSize(new java.awt.Dimension(126, 36));
        pnlSearch.add(btnRefresh);

        pnlHeading.add(pnlSearch, java.awt.BorderLayout.SOUTH);

        add(pnlHeading, java.awt.BorderLayout.NORTH);

        tblData.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Mã TK", "Tên đăng nhập", "Vai trò", "Trạng thái"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblData.setRowHeight(32);
        tblData.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblData.setAutoCreateRowSorter(true);
        tblData.setFillsViewportHeight(true);
        spTable.setViewportView(tblData);

        add(spTable, java.awt.BorderLayout.CENTER);

        pnlDetail.setBackground(new java.awt.Color(255, 255, 255));
        pnlDetail.setPreferredSize(new java.awt.Dimension(300, 0));
        pnlDetail.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        pnlDetail.setLayout(new java.awt.BorderLayout(0, 12));

        lblDetail.setText("Thông tin chi tiết");
        lblDetail.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblDetail.setForeground(new java.awt.Color(30, 46, 65));
        pnlDetail.add(lblDetail, java.awt.BorderLayout.NORTH);

        spFields.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        spFields.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        pnlFieldsHolder.setBackground(new java.awt.Color(255, 255, 255));
        pnlFieldsHolder.setLayout(new java.awt.BorderLayout(0, 0));

        pnlFields.setBackground(new java.awt.Color(255, 255, 255));
        pnlFields.setPreferredSize(new java.awt.Dimension(252, 224));
        pnlFields.setLayout(new java.awt.GridLayout(4, 1, 0, 5));

        rowMa.setBackground(new java.awt.Color(255, 255, 255));
        rowMa.setLayout(new java.awt.BorderLayout(0, 3));

        lblMa.setText("Mã tài khoản");
        lblMa.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblMa.setForeground(new java.awt.Color(96, 112, 130));
        rowMa.add(lblMa, java.awt.BorderLayout.NORTH);

        txtMa.setColumns(18);
        txtMa.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        rowMa.add(txtMa, java.awt.BorderLayout.CENTER);

        pnlFields.add(rowMa);

        rowTen.setBackground(new java.awt.Color(255, 255, 255));
        rowTen.setLayout(new java.awt.BorderLayout(0, 3));

        lblTen.setText("Tên đăng nhập");
        lblTen.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblTen.setForeground(new java.awt.Color(96, 112, 130));
        rowTen.add(lblTen, java.awt.BorderLayout.NORTH);

        txtTen.setColumns(18);
        txtTen.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        rowTen.add(txtTen, java.awt.BorderLayout.CENTER);

        pnlFields.add(rowTen);

        rowVaiTro.setBackground(new java.awt.Color(255, 255, 255));
        rowVaiTro.setLayout(new java.awt.BorderLayout(0, 3));

        lblVaiTro.setText("Vai trò");
        lblVaiTro.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblVaiTro.setForeground(new java.awt.Color(96, 112, 130));
        rowVaiTro.add(lblVaiTro, java.awt.BorderLayout.NORTH);

        cboVaiTro.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cboVaiTro.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Admin", "KhachHang" }));
        rowVaiTro.add(cboVaiTro, java.awt.BorderLayout.CENTER);

        pnlFields.add(rowVaiTro);

        rowTrangThai.setBackground(new java.awt.Color(255, 255, 255));
        rowTrangThai.setLayout(new java.awt.BorderLayout(0, 3));

        lblTrangThai.setText("Trạng thái");
        lblTrangThai.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblTrangThai.setForeground(new java.awt.Color(96, 112, 130));
        rowTrangThai.add(lblTrangThai, java.awt.BorderLayout.NORTH);

        cboTrangThai.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cboTrangThai.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Hoạt động", "Bị khóa" }));
        rowTrangThai.add(cboTrangThai, java.awt.BorderLayout.CENTER);

        pnlFields.add(rowTrangThai);

        pnlFieldsHolder.add(pnlFields, java.awt.BorderLayout.NORTH);

        spFields.setViewportView(pnlFieldsHolder);

        pnlDetail.add(spFields, java.awt.BorderLayout.CENTER);

        pnlActions.setBackground(new java.awt.Color(255, 255, 255));
        pnlActions.setLayout(new java.awt.GridLayout(0, 2, 8, 8));

        btnUpdate.setBackground(new java.awt.Color(39, 91, 160));
        btnUpdate.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnUpdate.setForeground(new java.awt.Color(255, 255, 255));
        btnUpdate.setText("Cập nhật");
        btnUpdate.setBorderPainted(false);
        btnUpdate.setFocusPainted(false);
        btnUpdate.setOpaque(true);
        btnUpdate.setPreferredSize(new java.awt.Dimension(126, 36));
        btnUpdate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUpdateActionPerformed(evt);
            }
        });
        pnlActions.add(btnUpdate);

        btnClear.setText("Bỏ chọn");
        btnClear.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnClear.setForeground(new java.awt.Color(30, 46, 65));
        btnClear.setBackground(new java.awt.Color(237, 242, 249));
        btnClear.setFocusPainted(false);
        btnClear.setOpaque(true);
        btnClear.setBorderPainted(false);
        btnClear.setPreferredSize(new java.awt.Dimension(126, 36));
        pnlActions.add(btnClear);

        pnlDetail.add(pnlActions, java.awt.BorderLayout.SOUTH);

        add(pnlDetail, java.awt.BorderLayout.EAST);
    }// </editor-fold>//GEN-END:initComponents

    private void btnUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateActionPerformed
        // TODO add your handling code here:
        
    }//GEN-LAST:event_btnUpdateActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnClear;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnUpdate;
    private javax.swing.JComboBox<String> cboTrangThai;
    private javax.swing.JComboBox<String> cboVaiTro;
    private javax.swing.JLabel lblDetail;
    private javax.swing.JLabel lblMa;
    private javax.swing.JLabel lblSearch;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JLabel lblTen;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblTrangThai;
    private javax.swing.JLabel lblVaiTro;
    private javax.swing.JPanel pnlActions;
    private javax.swing.JPanel pnlDetail;
    private javax.swing.JPanel pnlFields;
    private javax.swing.JPanel pnlFieldsHolder;
    private javax.swing.JPanel pnlHeading;
    private javax.swing.JPanel pnlSearch;
    private javax.swing.JPanel pnlTitles;
    private javax.swing.JPanel rowMa;
    private javax.swing.JPanel rowTen;
    private javax.swing.JPanel rowTrangThai;
    private javax.swing.JPanel rowVaiTro;
    private javax.swing.JScrollPane spFields;
    private javax.swing.JScrollPane spTable;
    private javax.swing.JTable tblData;
    private javax.swing.JTextField txtMa;
    private javax.swing.JTextField txtSearch;
    private javax.swing.JTextField txtTen;
    // End of variables declaration//GEN-END:variables
}
