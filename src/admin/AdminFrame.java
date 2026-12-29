package admin;
import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.time.*;
import java.math.*;
import javax.swing.table.*;

public class AdminFrame extends javax.swing.JFrame {

    private final AdminData data = new AdminData();
    private final Map<String,JPanel> pages = new LinkedHashMap<>();
    private JButton[] menuButtons;
    public AdminFrame() {
        this(null);
    }

    // Truyền hàm xóa phiên và mở lại form đăng nhập nếu ứng dụng có quản lý phiên.
    public AdminFrame(Runnable onLogout) {
        initComponents();
        Ui.stylePage(getContentPane());
        setMinimumSize(new Dimension(1050,700));
        pnlContent.removeAll();
        pnlContent.setLayout(new CardLayout());
        pages.put("tongquan",new PnlTongQuan(data));
        pages.put("sach",new PnlSach(data));
        pages.put("theloai",new PnlTheLoai(data));
        pages.put("donhang",new PnlDonHang(data));
        pages.put("khachhang",new PnlKhachHang(data));
        pages.put("doanhthu",new PnlDoanhThu(data));
        pages.put("taikhoan",new PnlTaiKhoan(data));
        pages.forEach((key,page)->pnlContent.add(page,key));
        menuButtons = new JButton[]{btnTongQuan,btnSach,btnTheLoai,btnDonHang,btnKhachHang,btnDoanhThu,btnTaiKhoan};
        for(int i=0;i<menuButtons.length;i++) Ui.navButton(menuButtons[i],i);
        int i=0; for(String key:pages.keySet()){ final int index=i; menuButtons[i++].addActionListener(e->showPage(key,index)); }
        btnDangXuat.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnDangXuat.setOpaque(true);
        btnDangXuat.setForeground(Color.WHITE);
        btnDangXuat.setBackground(new Color(150,45,63));
        btnDangXuat.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnDangXuat.setMnemonic(java.awt.event.KeyEvent.VK_X);
        btnDangXuat.addActionListener(e -> {
            String message = "Bạn muốn đăng xuất khỏi trang quản trị?\nCác thay đổi chưa lưu sẽ bị mất.";
            Object[] options = {"Đăng xuất", "Hủy"};
            int choice = JOptionPane.showOptionDialog(this, message, "Xác nhận đăng xuất",
                    JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE,
                    null, options, options[1]);
            if (choice != 0) return;
            btnDangXuat.setEnabled(false);
            dispose();
            if (onLogout != null) onLogout.run();
        });
        showPage("tongquan",0);
    }
    private void showPage(String key,int index) {
        ((Reloadable)pages.get(key)).reload();
        ((CardLayout)pnlContent.getLayout()).show(pnlContent,key);
        for(int i=0;i<menuButtons.length;i++) { menuButtons[i].setBackground(i==index?new Color(48,84,128):Ui.NAV); menuButtons[i].setForeground(i==index?Color.WHITE:new Color(211,223,238)); }
    }
    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(()->{
            try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); } catch(Exception ignored) {}
            UIManager.put("Button.select",new Color(35,73,126));
            new AdminFrame().setVisible(true);
        });
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        pnlMenu = new javax.swing.JPanel();
        pnlBrand = new javax.swing.JPanel();
        lblBrand = new javax.swing.JLabel();
        lblBrandSub = new javax.swing.JLabel();
        pnlNavHolder = new javax.swing.JPanel();
        pnlNav = new javax.swing.JPanel();
        btnTongQuan = new javax.swing.JButton();
        btnSach = new javax.swing.JButton();
        btnTheLoai = new javax.swing.JButton();
        btnDonHang = new javax.swing.JButton();
        btnKhachHang = new javax.swing.JButton();
        btnDoanhThu = new javax.swing.JButton();
        btnTaiKhoan = new javax.swing.JButton();
        btnDangXuat = new javax.swing.JButton();
        pnlBody = new javax.swing.JPanel();
        pnlHeader = new javax.swing.JPanel();
        lblHeader = new javax.swing.JLabel();
        lblAdmin = new javax.swing.JLabel();
        pnlContent = new javax.swing.JPanel();
        lblPlaceholder = new javax.swing.JLabel();
        this.setTitle("Quản trị cửa hàng sách");
        this.setDefaultCloseOperation(3);
        getContentPane().setLayout(new java.awt.BorderLayout(0, 0));
        pnlMenu.setBackground(new java.awt.Color(25, 42, 64));
        pnlMenu.setPreferredSize(new java.awt.Dimension(232, 0));
        pnlMenu.setBorder(javax.swing.BorderFactory.createEmptyBorder(22, 14, 18, 14));
        pnlMenu.setLayout(new java.awt.BorderLayout(0, 18));
        pnlBrand.setBackground(new java.awt.Color(25, 42, 64));
        pnlBrand.setLayout(new java.awt.GridLayout(2, 1, 0, 0));
        lblBrand.setText("BookStore");
        lblBrand.setFont(new java.awt.Font("Segoe UI", 1, 23));
        lblBrand.setForeground(new java.awt.Color(255, 255, 255));
        pnlBrand.add(lblBrand);
        lblBrandSub.setText("Quản trị cửa hàng");
        lblBrandSub.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblBrandSub.setForeground(new java.awt.Color(166, 187, 214));
        pnlBrand.add(lblBrandSub);
        pnlMenu.add(pnlBrand, java.awt.BorderLayout.NORTH);
        pnlNav.setBackground(new java.awt.Color(25, 42, 64));
        pnlNavHolder.setBackground(new java.awt.Color(25, 42, 64));
        pnlNavHolder.setLayout(new java.awt.BorderLayout());
        pnlNav.setLayout(new java.awt.GridLayout(7, 1, 0, 6));
        btnTongQuan.setText("Tổng quan");
        btnTongQuan.setFont(new java.awt.Font("Segoe UI", 1, 14));
        btnTongQuan.setForeground(new java.awt.Color(255, 255, 255));
        btnTongQuan.setBackground(new java.awt.Color(25, 42, 64));
        btnTongQuan.setFocusPainted(false);
        btnTongQuan.setOpaque(true);
        btnTongQuan.setBorderPainted(false);
        btnTongQuan.setPreferredSize(new java.awt.Dimension(210, 48));
        btnTongQuan.setHorizontalAlignment(2);
        pnlNav.add(btnTongQuan);
        btnSach.setText("Quản lý sách");
        btnSach.setFont(new java.awt.Font("Segoe UI", 1, 14));
        btnSach.setForeground(new java.awt.Color(255, 255, 255));
        btnSach.setBackground(new java.awt.Color(25, 42, 64));
        btnSach.setFocusPainted(false);
        btnSach.setOpaque(true);
        btnSach.setBorderPainted(false);
        btnSach.setPreferredSize(new java.awt.Dimension(210, 48));
        btnSach.setHorizontalAlignment(2);
        pnlNav.add(btnSach);
        btnTheLoai.setText("Quản lý thể loại");
        btnTheLoai.setFont(new java.awt.Font("Segoe UI", 1, 14));
        btnTheLoai.setForeground(new java.awt.Color(255, 255, 255));
        btnTheLoai.setBackground(new java.awt.Color(25, 42, 64));
        btnTheLoai.setFocusPainted(false);
        btnTheLoai.setOpaque(true);
        btnTheLoai.setBorderPainted(false);
        btnTheLoai.setPreferredSize(new java.awt.Dimension(210, 48));
        btnTheLoai.setHorizontalAlignment(2);
        pnlNav.add(btnTheLoai);
        btnDonHang.setText("Quản lý đơn hàng");
        btnDonHang.setFont(new java.awt.Font("Segoe UI", 1, 14));
        btnDonHang.setForeground(new java.awt.Color(255, 255, 255));
        btnDonHang.setBackground(new java.awt.Color(25, 42, 64));
        btnDonHang.setFocusPainted(false);
        btnDonHang.setOpaque(true);
        btnDonHang.setBorderPainted(false);
        btnDonHang.setPreferredSize(new java.awt.Dimension(210, 48));
        btnDonHang.setHorizontalAlignment(2);
        pnlNav.add(btnDonHang);
        btnKhachHang.setText("Quản lý khách hàng");
        btnKhachHang.setFont(new java.awt.Font("Segoe UI", 1, 14));
        btnKhachHang.setForeground(new java.awt.Color(255, 255, 255));
        btnKhachHang.setBackground(new java.awt.Color(25, 42, 64));
        btnKhachHang.setFocusPainted(false);
        btnKhachHang.setOpaque(true);
        btnKhachHang.setBorderPainted(false);
        btnKhachHang.setPreferredSize(new java.awt.Dimension(210, 48));
        btnKhachHang.setHorizontalAlignment(2);
        pnlNav.add(btnKhachHang);
        btnDoanhThu.setText("Thống kê doanh thu");
        btnDoanhThu.setFont(new java.awt.Font("Segoe UI", 1, 14));
        btnDoanhThu.setForeground(new java.awt.Color(255, 255, 255));
        btnDoanhThu.setBackground(new java.awt.Color(25, 42, 64));
        btnDoanhThu.setFocusPainted(false);
        btnDoanhThu.setOpaque(true);
        btnDoanhThu.setBorderPainted(false);
        btnDoanhThu.setPreferredSize(new java.awt.Dimension(210, 48));
        btnDoanhThu.setHorizontalAlignment(2);
        pnlNav.add(btnDoanhThu);
        btnTaiKhoan.setText("Quản lý tài khoản");
        btnTaiKhoan.setFont(new java.awt.Font("Segoe UI", 1, 14));
        btnTaiKhoan.setForeground(new java.awt.Color(255, 255, 255));
        btnTaiKhoan.setBackground(new java.awt.Color(25, 42, 64));
        btnTaiKhoan.setFocusPainted(false);
        btnTaiKhoan.setOpaque(true);
        btnTaiKhoan.setBorderPainted(false);
        btnTaiKhoan.setPreferredSize(new java.awt.Dimension(210, 48));
        btnTaiKhoan.setHorizontalAlignment(2);
        pnlNav.add(btnTaiKhoan);
        pnlNavHolder.add(pnlNav, java.awt.BorderLayout.NORTH);
        pnlMenu.add(pnlNavHolder, java.awt.BorderLayout.CENTER);
        btnDangXuat.setText("Đăng xuất");
        btnDangXuat.setFont(new java.awt.Font("Segoe UI", 1, 14));
        btnDangXuat.setForeground(new java.awt.Color(255, 255, 255));
        btnDangXuat.setBackground(new java.awt.Color(150, 45, 63));
        btnDangXuat.setPreferredSize(new java.awt.Dimension(190, 44));
        pnlMenu.add(btnDangXuat, java.awt.BorderLayout.SOUTH);
        getContentPane().add(pnlMenu, java.awt.BorderLayout.WEST);
        pnlBody.setBackground(new java.awt.Color(245, 247, 250));
        pnlBody.setLayout(new java.awt.BorderLayout(0, 0));
        pnlHeader.setBackground(new java.awt.Color(255, 255, 255));
        pnlHeader.setBorder(javax.swing.BorderFactory.createEmptyBorder(15, 22, 15, 22));
        pnlHeader.setLayout(new java.awt.BorderLayout(8, 0));
        lblHeader.setText("Hệ thống bán sách");
        lblHeader.setFont(new java.awt.Font("Segoe UI", 1, 22));
        lblHeader.setForeground(new java.awt.Color(30, 46, 65));
        pnlHeader.add(lblHeader, java.awt.BorderLayout.WEST);
        lblAdmin.setText("Quản trị viên");
        lblAdmin.setFont(new java.awt.Font("Segoe UI", 1, 14));
        lblAdmin.setForeground(new java.awt.Color(96, 112, 130));
        pnlHeader.add(lblAdmin, java.awt.BorderLayout.EAST);
        pnlBody.add(pnlHeader, java.awt.BorderLayout.NORTH);
        pnlContent.setBackground(new java.awt.Color(245, 247, 250));
        pnlContent.setPreferredSize(new java.awt.Dimension(1040, 720));
        pnlContent.setLayout(new java.awt.BorderLayout(0, 0));
        lblPlaceholder.setText("Chọn chức năng bên trái");
        lblPlaceholder.setFont(new java.awt.Font("Segoe UI", 1, 20));
        lblPlaceholder.setForeground(new java.awt.Color(30, 46, 65));
        pnlContent.add(lblPlaceholder, java.awt.BorderLayout.CENTER);
        pnlBody.add(pnlContent, java.awt.BorderLayout.CENTER);
        getContentPane().add(pnlBody, java.awt.BorderLayout.CENTER);
        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel pnlMenu;
    private javax.swing.JPanel pnlBrand;
    private javax.swing.JLabel lblBrand;
    private javax.swing.JLabel lblBrandSub;
    private javax.swing.JPanel pnlNavHolder;
    private javax.swing.JPanel pnlNav;
    private javax.swing.JButton btnTongQuan;
    private javax.swing.JButton btnSach;
    private javax.swing.JButton btnTheLoai;
    private javax.swing.JButton btnDonHang;
    private javax.swing.JButton btnKhachHang;
    private javax.swing.JButton btnDoanhThu;
    private javax.swing.JButton btnTaiKhoan;
    private javax.swing.JButton btnDangXuat;
    private javax.swing.JPanel pnlBody;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JLabel lblHeader;
    private javax.swing.JLabel lblAdmin;
    private javax.swing.JPanel pnlContent;
    private javax.swing.JLabel lblPlaceholder;
    // End of variables declaration//GEN-END:variables
}
