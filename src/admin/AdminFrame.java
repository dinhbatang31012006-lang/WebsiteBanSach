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
        lblMode = new javax.swing.JLabel();
        pnlBody = new javax.swing.JPanel();
        pnlHeader = new javax.swing.JPanel();
        lblHeader = new javax.swing.JLabel();
        lblAdmin = new javax.swing.JLabel();
        pnlContent = new javax.swing.JPanel();
        lblPlaceholder = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Quản trị cửa hàng sách");

        pnlMenu.setBackground(new java.awt.Color(25, 42, 64));
        pnlMenu.setPreferredSize(new java.awt.Dimension(232, 0));
        pnlMenu.setBorder(javax.swing.BorderFactory.createEmptyBorder(22, 14, 18, 14));
        pnlMenu.setLayout(new java.awt.BorderLayout(0, 18));

        pnlBrand.setBackground(new java.awt.Color(25, 42, 64));
        pnlBrand.setLayout(new java.awt.GridLayout(2, 1, 0, 0));

        lblBrand.setText("BookStore");
        lblBrand.setFont(new java.awt.Font("Segoe UI", 1, 23)); // NOI18N
        lblBrand.setForeground(new java.awt.Color(255, 255, 255));
        pnlBrand.add(lblBrand);

        lblBrandSub.setText("Quản trị cửa hàng");
        lblBrandSub.setForeground(new java.awt.Color(166, 187, 214));
        pnlBrand.add(lblBrandSub);

        pnlMenu.add(pnlBrand, java.awt.BorderLayout.NORTH);

        pnlNavHolder.setBackground(new java.awt.Color(25, 42, 64));
        pnlNavHolder.setLayout(new java.awt.BorderLayout());

        pnlNav.setBackground(new java.awt.Color(25, 42, 64));
        pnlNav.setLayout(new java.awt.GridLayout(7, 1, 0, 6));

        btnTongQuan.setText("Tổng quan");
        btnTongQuan.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnTongQuan.setForeground(new java.awt.Color(255, 255, 255));
        btnTongQuan.setBackground(new java.awt.Color(25, 42, 64));
        btnTongQuan.setFocusPainted(false);
        btnTongQuan.setOpaque(true);
        btnTongQuan.setBorderPainted(false);
        btnTongQuan.setPreferredSize(new java.awt.Dimension(210, 48));
        btnTongQuan.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        pnlNav.add(btnTongQuan);

        btnSach.setText("Quản lý sách");
        btnSach.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnSach.setForeground(new java.awt.Color(255, 255, 255));
        btnSach.setBackground(new java.awt.Color(25, 42, 64));
        btnSach.setFocusPainted(false);
        btnSach.setOpaque(true);
        btnSach.setBorderPainted(false);
        btnSach.setPreferredSize(new java.awt.Dimension(210, 48));
        btnSach.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        pnlNav.add(btnSach);

        btnTheLoai.setText("Quản lý thể loại");
        btnTheLoai.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnTheLoai.setForeground(new java.awt.Color(255, 255, 255));
        btnTheLoai.setBackground(new java.awt.Color(25, 42, 64));
        btnTheLoai.setFocusPainted(false);
        btnTheLoai.setOpaque(true);
        btnTheLoai.setBorderPainted(false);
        btnTheLoai.setPreferredSize(new java.awt.Dimension(210, 48));
        btnTheLoai.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        pnlNav.add(btnTheLoai);

        btnDonHang.setText("Quản lý đơn hàng");
        btnDonHang.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnDonHang.setForeground(new java.awt.Color(255, 255, 255));
        btnDonHang.setBackground(new java.awt.Color(25, 42, 64));
        btnDonHang.setFocusPainted(false);
        btnDonHang.setOpaque(true);
        btnDonHang.setBorderPainted(false);
        btnDonHang.setPreferredSize(new java.awt.Dimension(210, 48));
        btnDonHang.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        pnlNav.add(btnDonHang);

        btnKhachHang.setText("Quản lý khách hàng");
        btnKhachHang.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnKhachHang.setForeground(new java.awt.Color(255, 255, 255));
        btnKhachHang.setBackground(new java.awt.Color(25, 42, 64));
        btnKhachHang.setFocusPainted(false);
        btnKhachHang.setOpaque(true);
        btnKhachHang.setBorderPainted(false);
        btnKhachHang.setPreferredSize(new java.awt.Dimension(210, 48));
        btnKhachHang.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        pnlNav.add(btnKhachHang);

        btnDoanhThu.setText("Thống kê doanh thu");
        btnDoanhThu.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnDoanhThu.setForeground(new java.awt.Color(255, 255, 255));
        btnDoanhThu.setBackground(new java.awt.Color(25, 42, 64));
        btnDoanhThu.setFocusPainted(false);
        btnDoanhThu.setOpaque(true);
        btnDoanhThu.setBorderPainted(false);
        btnDoanhThu.setPreferredSize(new java.awt.Dimension(210, 48));
        btnDoanhThu.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        pnlNav.add(btnDoanhThu);

        btnTaiKhoan.setText("Quản lý tài khoản");
        btnTaiKhoan.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnTaiKhoan.setForeground(new java.awt.Color(255, 255, 255));
        btnTaiKhoan.setBackground(new java.awt.Color(25, 42, 64));
        btnTaiKhoan.setFocusPainted(false);
        btnTaiKhoan.setOpaque(true);
        btnTaiKhoan.setBorderPainted(false);
        btnTaiKhoan.setPreferredSize(new java.awt.Dimension(210, 48));
        btnTaiKhoan.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        pnlNav.add(btnTaiKhoan);

        pnlNavHolder.add(pnlNav, java.awt.BorderLayout.NORTH);

        pnlMenu.add(pnlNavHolder, java.awt.BorderLayout.CENTER);

        lblMode.setFont(new java.awt.Font("Segoe UI", 1, 11)); // NOI18N
        lblMode.setForeground(new java.awt.Color(166, 187, 214));
        lblMode.setText("Admin");
        pnlMenu.add(lblMode, java.awt.BorderLayout.SOUTH);

        getContentPane().add(pnlMenu, java.awt.BorderLayout.WEST);

        pnlBody.setBackground(new java.awt.Color(245, 247, 250));
        pnlBody.setLayout(new java.awt.BorderLayout(0, 0));

        pnlHeader.setBackground(new java.awt.Color(255, 255, 255));
        pnlHeader.setBorder(javax.swing.BorderFactory.createEmptyBorder(15, 22, 15, 22));
        pnlHeader.setLayout(new java.awt.BorderLayout(8, 0));

        lblHeader.setText("Hệ thống bán sách");
        lblHeader.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblHeader.setForeground(new java.awt.Color(30, 46, 65));
        pnlHeader.add(lblHeader, java.awt.BorderLayout.WEST);

        lblAdmin.setText("Quản trị viên");
        lblAdmin.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblAdmin.setForeground(new java.awt.Color(96, 112, 130));
        pnlHeader.add(lblAdmin, java.awt.BorderLayout.EAST);

        pnlBody.add(pnlHeader, java.awt.BorderLayout.NORTH);

        pnlContent.setBackground(new java.awt.Color(245, 247, 250));
        pnlContent.setPreferredSize(new java.awt.Dimension(1040, 720));
        pnlContent.setLayout(new java.awt.BorderLayout(0, 0));

        lblPlaceholder.setText("Chọn chức năng bên trái");
        lblPlaceholder.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblPlaceholder.setForeground(new java.awt.Color(30, 46, 65));
        pnlContent.add(lblPlaceholder, java.awt.BorderLayout.CENTER);

        pnlBody.add(pnlContent, java.awt.BorderLayout.CENTER);

        getContentPane().add(pnlBody, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnDoanhThu;
    private javax.swing.JButton btnDonHang;
    private javax.swing.JButton btnKhachHang;
    private javax.swing.JButton btnSach;
    private javax.swing.JButton btnTaiKhoan;
    private javax.swing.JButton btnTheLoai;
    private javax.swing.JButton btnTongQuan;
    private javax.swing.JLabel lblAdmin;
    private javax.swing.JLabel lblBrand;
    private javax.swing.JLabel lblBrandSub;
    private javax.swing.JLabel lblHeader;
    private javax.swing.JLabel lblMode;
    private javax.swing.JLabel lblPlaceholder;
    private javax.swing.JPanel pnlBody;
    private javax.swing.JPanel pnlBrand;
    private javax.swing.JPanel pnlContent;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlMenu;
    private javax.swing.JPanel pnlNav;
    private javax.swing.JPanel pnlNavHolder;
    // End of variables declaration//GEN-END:variables
}
