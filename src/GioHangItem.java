/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author PC
 */
import DTO.SachDTO;
import java.awt.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.*;

public class GioHangItem extends JPanel {

    private final SachDTO sach;
    private int soLuong;

    private JCheckBox chkChon;
    private JLabel lblAnh;
    private JLabel lblTenSP;
    private JLabel lblDonGia;
    private JLabel lblSL;
    private JLabel lblThanhTien;

    private JButton btnTang;
    private JButton btnGiam;
    private JButton btnXoa;

    private final Runnable onCartChanged;

    // CONSTRUCTOR
    public GioHangItem(SachDTO sach, int soLuong,
                       Runnable onCartChanged) {

        this.sach = sach;
        this.soLuong = soLuong;
        this.onCartChanged = onCartChanged;

        khoiTaoGiaoDien();
        capNhatThongTin();
    }

    private void khoiTaoGiaoDien() {

        setLayout(new BorderLayout(15, 0));
        setBackground(Color.WHITE);

        setPreferredSize(new Dimension(650, 130));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));
        setAlignmentX(Component.LEFT_ALIGNMENT);

        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(
                new Color(220, 220, 220)
            ),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        // ===== CHECKBOX =====
        chkChon = new JCheckBox();
        chkChon.setSelected(false);
        chkChon.setOpaque(false);
        chkChon.setFocusPainted(false);
        chkChon.setToolTipText("Chọn sách để thanh toán");

        // ===== ANH SACH =====
        lblAnh = new JLabel("Ảnh sách", SwingConstants.CENTER);
        lblAnh.setPreferredSize(new Dimension(85, 105));
        lblAnh.setBackground(new Color(245, 245, 245));
        lblAnh.setOpaque(true);

        JPanel pnlTrai = new JPanel(new BorderLayout(10, 0));
        pnlTrai.setOpaque(false);

        pnlTrai.add(chkChon, BorderLayout.WEST);
        pnlTrai.add(lblAnh, BorderLayout.CENTER);

        add(pnlTrai, BorderLayout.WEST);

        // ===== THONG TIN SACH =====
        JPanel pnlThongTin = new JPanel();
        pnlThongTin.setOpaque(false);

        pnlThongTin.setLayout(
            new BoxLayout(pnlThongTin, BoxLayout.Y_AXIS)
        );

        lblTenSP = new JLabel();
        lblTenSP.setFont(new Font("Segoe UI", Font.BOLD, 16));

        lblDonGia = new JLabel();
        lblDonGia.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        pnlThongTin.add(lblTenSP);
        pnlThongTin.add(Box.createVerticalStrut(8));
        pnlThongTin.add(lblDonGia);
        pnlThongTin.add(Box.createVerticalStrut(10));

        // ===== CAC NUT SO LUONG =====
        JPanel pnlSoLuong = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 8, 0)
        );

        pnlSoLuong.setOpaque(false);
        pnlSoLuong.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnGiam = new JButton("-");
        lblSL = new JLabel("1");
        btnTang = new JButton("+");
        btnXoa = new JButton("Xóa");

        btnGiam.setFocusPainted(false);
        btnTang.setFocusPainted(false);
        btnXoa.setFocusPainted(false);

        pnlSoLuong.add(btnGiam);
        pnlSoLuong.add(lblSL);
        pnlSoLuong.add(btnTang);
        pnlSoLuong.add(btnXoa);

        pnlThongTin.add(pnlSoLuong);

        add(pnlThongTin, BorderLayout.CENTER);

        // ===== THANH TIEN =====
        lblThanhTien = new JLabel();

        lblThanhTien.setFont(
            new Font("Segoe UI", Font.BOLD, 16)
        );

        add(lblThanhTien, BorderLayout.EAST);

        // ===== SU KIEN CHECKBOX =====
        chkChon.addActionListener(e -> {
            thongBaoThayDoi();
        });

        // ===== SU KIEN TANG =====
        btnTang.addActionListener(e -> {

            if (soLuong < sach.getSoLuongTon()) {

                soLuong++;
                capNhatThongTin();
                thongBaoThayDoi();
            }
        });

        // ===== SU KIEN GIAM =====
        btnGiam.addActionListener(e -> {

            if (soLuong > 1) {

                soLuong--;
                capNhatThongTin();
                thongBaoThayDoi();
            }
        });

        // ===== SU KIEN XOA =====
        btnXoa.addActionListener(e -> {

            Container parent = getParent();

            if (parent != null) {

                parent.remove(this);
                parent.revalidate();
                parent.repaint();

                thongBaoThayDoi();
            }
        });
    }

    // CAP NHAT THONG TIN HIEN THI
    private void capNhatThongTin() {

        lblTenSP.setText(sach.getTenSach());

        lblDonGia.setText(dinhDangTien(sach.getGia()));

        lblSL.setText(String.valueOf(soLuong));

        lblThanhTien.setText(dinhDangTien(getThanhTien()));

        btnGiam.setEnabled(soLuong > 1);

        btnTang.setEnabled(
            soLuong < sach.getSoLuongTon()
        );
    }

    // THONG BAO CHO GIO HANG CHINH
    private void thongBaoThayDoi() {

        if (onCartChanged != null) {
            onCartChanged.run();
        }
    }

    // DINH DANG TIEN VIET NAM
    private String dinhDangTien(BigDecimal tien) {

        return NumberFormat.getNumberInstance(
            Locale.forLanguageTag("vi-VN")
        ).format(tien) + " đ";
    }

    // TINH THANH TIEN
    public BigDecimal getThanhTien() {

        return sach.getGia().multiply(
            BigDecimal.valueOf(soLuong)
        );
    }

    public int getSoLuong() {
        return soLuong;
    }

    public int getMaSach() {
        return sach.getMaSach();
    }

    public boolean isSelected() {
        return chkChon.isSelected();
    }
}