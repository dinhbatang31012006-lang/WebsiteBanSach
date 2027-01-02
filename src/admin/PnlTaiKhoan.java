package admin;
import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.time.*;
import java.math.*;
import javax.swing.table.*;

public class PnlTaiKhoan extends javax.swing.JPanel implements Reloadable {

    private final AdminData data;
    private int selected=-1;
    public PnlTaiKhoan() {this(new AdminData());}
    public PnlTaiKhoan(AdminData data) {
        this.data=data;
        initComponents(); Ui.stylePage(this);
        Ui.table(tblData);
        Ui.search(txtSearch,tblData);
        btnRefresh.addActionListener(e->reload());
        tblData.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting()){if(tblData.getSelectedRow()>=0){selected=Ui.selectedId(tblData);loadSelected();}else selected=-1;}});
        setup();
        reload();
    }
    private static final String[] COLS = new String[]{"Mã TK","Tên đăng nhập","Vai trò","Trạng thái"};

    private void setup() {

    txtMa.setEditable(false);
    txtTen.setEditable(false);

    // Giữ nguyên vai trò hiện tại
    cboVaiTro.setEnabled(false);

    btnClear.addActionListener(e -> clear());

    btnUpdate.addActionListener(e -> {

        AdminData.Account account =
                data.accounts.get(selected);

        if (account == null) {

            Ui.warn(this, "Hãy chọn tài khoản.");
            return;
        }

        if (account.role.equals("Admin")) {

            Ui.warn(this, "Không được khóa tài khoản Admin.");
            return;
        }

        boolean trangThai =
                cboTrangThai.getSelectedIndex() == 0;

        if (!Ui.confirm(this,
                "Bạn có muốn cập nhật tài khoản này?")) {

            return;
        }

        try {

            QuanLyDAO.updateTaiKhoan(
                    selected,
                    trangThai
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Cập nhật tài khoản thành công!"
            );

            reload();

        } catch (java.sql.SQLException ex) {

            Ui.warn(this, "Lỗi SQL: " + ex.getMessage());

            ex.printStackTrace();
        }
    });
}
@Override
public void reload() {

    try {

        QuanLyDAO.load(data);

        Ui.rows(tblData, COLS,
            data.accounts.values().stream()
                .map(a -> new Object[]{
                    a.id,
                    a.username,
                    a.role,
                    a.active
                        ? "Hoạt động"
                        : "Bị khóa"
                })
                .toArray(Object[][]::new)
        );

        clear();

        Ui.filter(txtSearch, tblData);

    } catch (java.sql.SQLException ex) {

        Ui.warn(this,
                "Lỗi tải tài khoản: " + ex.getMessage());

        ex.printStackTrace();
    }
}    private void clear(){selected=-1;tblData.clearSelection();txtMa.setText("");txtTen.setText("");cboVaiTro.setSelectedIndex(0);cboTrangThai.setSelectedIndex(0);}
    private void loadSelected(){AdminData.Account a=data.accounts.get(selected);if(a!=null){txtMa.setText(""+a.id);txtTen.setText(a.username);cboVaiTro.setSelectedItem(a.role);cboTrangThai.setSelectedIndex(a.active?0:1);}}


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
        cboVaiTro = new javax.swing.JComboBox <>();
        rowTrangThai = new javax.swing.JPanel();
        lblTrangThai = new javax.swing.JLabel();
        cboTrangThai = new javax.swing.JComboBox <>();
        pnlActions = new javax.swing.JPanel();
        btnUpdate = new javax.swing.JButton();
        btnClear = new javax.swing.JButton();
        this.setBackground(new java.awt.Color(245, 247, 250));
        this.setBorder(javax.swing.BorderFactory.createEmptyBorder(18, 18, 18, 18));
        this.setLayout(new java.awt.BorderLayout(14, 14));
        pnlHeading.setBackground(new java.awt.Color(245, 247, 250));
        pnlHeading.setLayout(new java.awt.BorderLayout(0, 5));
        pnlTitles.setBackground(new java.awt.Color(245, 247, 250));
        pnlTitles.setLayout(new java.awt.GridLayout(2, 1, 0, 0));
        lblTitle.setText("Quản lý tài khoản");
        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 25));
        lblTitle.setForeground(new java.awt.Color(30, 46, 65));
        pnlTitles.add(lblTitle);
        lblSubtitle.setText("Theo dõi vai trò và trạng thái tài khoản");
        lblSubtitle.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblSubtitle.setForeground(new java.awt.Color(96, 112, 130));
        pnlTitles.add(lblSubtitle);
        pnlHeading.add(pnlTitles, java.awt.BorderLayout.NORTH);
        pnlSearch.setBackground(new java.awt.Color(255, 255, 255));
        pnlSearch.setLayout(new java.awt.FlowLayout(0, 8, 8));
        lblSearch.setText("Tìm kiếm:");
        lblSearch.setFont(new java.awt.Font("Segoe UI", 0, 14));
        lblSearch.setForeground(new java.awt.Color(30, 46, 65));
        pnlSearch.add(lblSearch);
        txtSearch.setText("");
        txtSearch.setColumns(19);
        txtSearch.setFont(new java.awt.Font("Segoe UI", 0, 14));
        pnlSearch.add(txtSearch);
        btnRefresh.setText("Làm mới");
        btnRefresh.setFont(new java.awt.Font("Segoe UI", 0, 14));
        btnRefresh.setForeground(new java.awt.Color(30, 46, 65));
        btnRefresh.setBackground(new java.awt.Color(237, 242, 249));
        btnRefresh.setFocusPainted(false);
        btnRefresh.setOpaque(true);
        btnRefresh.setBorderPainted(false);
        btnRefresh.setPreferredSize(new java.awt.Dimension(126, 36));
        pnlSearch.add(btnRefresh);
        pnlHeading.add(pnlSearch, java.awt.BorderLayout.SOUTH);
        this.add(pnlHeading, java.awt.BorderLayout.NORTH);
        tblData.setModel(new javax.swing.table.DefaultTableModel(new Object[][]{}, new String[]{"Mã TK", "Tên đăng nhập", "Vai trò", "Trạng thái"}) { public boolean isCellEditable(int r,int c){return false;} });
        tblData.setRowHeight(32);
        tblData.setFont(new java.awt.Font("Segoe UI", 0, 13));
        tblData.setAutoCreateRowSorter(true);
        tblData.setFillsViewportHeight(true);
        spTable.setViewportView(tblData);
        this.add(spTable, java.awt.BorderLayout.CENTER);
        pnlDetail.setBackground(new java.awt.Color(255, 255, 255));
        pnlDetail.setPreferredSize(new java.awt.Dimension(300, 0));
        pnlDetail.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        pnlDetail.setLayout(new java.awt.BorderLayout(0, 12));
        lblDetail.setText("Thông tin chi tiết");
        lblDetail.setFont(new java.awt.Font("Segoe UI", 1, 18));
        lblDetail.setForeground(new java.awt.Color(30, 46, 65));
        pnlDetail.add(lblDetail, java.awt.BorderLayout.NORTH);
        spFields.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        spFields.setHorizontalScrollBarPolicy(31);
        pnlFieldsHolder.setBackground(new java.awt.Color(255, 255, 255));
        pnlFieldsHolder.setLayout(new java.awt.BorderLayout(0, 0));
        pnlFields.setBackground(new java.awt.Color(255, 255, 255));
        pnlFields.setPreferredSize(new java.awt.Dimension(252, 224));
        pnlFields.setLayout(new java.awt.GridLayout(4, 1, 0, 5));
        rowMa.setBackground(new java.awt.Color(255, 255, 255));
        rowMa.setLayout(new java.awt.BorderLayout(0, 3));
        lblMa.setText("Mã tài khoản");
        lblMa.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblMa.setForeground(new java.awt.Color(96, 112, 130));
        rowMa.add(lblMa, java.awt.BorderLayout.NORTH);
        txtMa.setText("");
        txtMa.setColumns(18);
        txtMa.setFont(new java.awt.Font("Segoe UI", 0, 14));
        rowMa.add(txtMa, java.awt.BorderLayout.CENTER);
        pnlFields.add(rowMa);
        rowTen.setBackground(new java.awt.Color(255, 255, 255));
        rowTen.setLayout(new java.awt.BorderLayout(0, 3));
        lblTen.setText("Tên đăng nhập");
        lblTen.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblTen.setForeground(new java.awt.Color(96, 112, 130));
        rowTen.add(lblTen, java.awt.BorderLayout.NORTH);
        txtTen.setText("");
        txtTen.setColumns(18);
        txtTen.setFont(new java.awt.Font("Segoe UI", 0, 14));
        rowTen.add(txtTen, java.awt.BorderLayout.CENTER);
        pnlFields.add(rowTen);
        rowVaiTro.setBackground(new java.awt.Color(255, 255, 255));
        rowVaiTro.setLayout(new java.awt.BorderLayout(0, 3));
        lblVaiTro.setText("Vai trò");
        lblVaiTro.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblVaiTro.setForeground(new java.awt.Color(96, 112, 130));
        rowVaiTro.add(lblVaiTro, java.awt.BorderLayout.NORTH);
        cboVaiTro.setFont(new java.awt.Font("Segoe UI", 0, 14));
        cboVaiTro.setModel(new javax.swing.DefaultComboBoxModel<String>(new String[]{"Admin", "KhachHang"}));
        rowVaiTro.add(cboVaiTro, java.awt.BorderLayout.CENTER);
        pnlFields.add(rowVaiTro);
        rowTrangThai.setBackground(new java.awt.Color(255, 255, 255));
        rowTrangThai.setLayout(new java.awt.BorderLayout(0, 3));
        lblTrangThai.setText("Trạng thái");
        lblTrangThai.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblTrangThai.setForeground(new java.awt.Color(96, 112, 130));
        rowTrangThai.add(lblTrangThai, java.awt.BorderLayout.NORTH);
        cboTrangThai.setFont(new java.awt.Font("Segoe UI", 0, 14));
        cboTrangThai.setModel(new javax.swing.DefaultComboBoxModel<String>(new String[]{"Hoạt động", "Bị khóa"}));
        rowTrangThai.add(cboTrangThai, java.awt.BorderLayout.CENTER);
        pnlFields.add(rowTrangThai);
        pnlFieldsHolder.add(pnlFields, java.awt.BorderLayout.NORTH);
        spFields.setViewportView(pnlFieldsHolder);
        pnlDetail.add(spFields, java.awt.BorderLayout.CENTER);
        pnlActions.setBackground(new java.awt.Color(255, 255, 255));
        pnlActions.setLayout(new java.awt.GridLayout(0, 2, 8, 8));
        btnUpdate.setText("Cập nhật");
        btnUpdate.setFont(new java.awt.Font("Segoe UI", 1, 14));
        btnUpdate.setForeground(new java.awt.Color(255, 255, 255));
        btnUpdate.setBackground(new java.awt.Color(39, 91, 160));
        btnUpdate.setFocusPainted(false);
        btnUpdate.setOpaque(true);
        btnUpdate.setBorderPainted(false);
        btnUpdate.setPreferredSize(new java.awt.Dimension(126, 36));
        pnlActions.add(btnUpdate);
        btnClear.setText("Bỏ chọn");
        btnClear.setFont(new java.awt.Font("Segoe UI", 0, 14));
        btnClear.setForeground(new java.awt.Color(30, 46, 65));
        btnClear.setBackground(new java.awt.Color(237, 242, 249));
        btnClear.setFocusPainted(false);
        btnClear.setOpaque(true);
        btnClear.setBorderPainted(false);
        btnClear.setPreferredSize(new java.awt.Dimension(126, 36));
        pnlActions.add(btnClear);
        pnlDetail.add(pnlActions, java.awt.BorderLayout.SOUTH);
        this.add(pnlDetail, java.awt.BorderLayout.EAST);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel pnlHeading;
    private javax.swing.JPanel pnlTitles;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JPanel pnlSearch;
    private javax.swing.JLabel lblSearch;
    private javax.swing.JTextField txtSearch;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JScrollPane spTable;
    private javax.swing.JTable tblData;
    private javax.swing.JPanel pnlDetail;
    private javax.swing.JLabel lblDetail;
    private javax.swing.JScrollPane spFields;
    private javax.swing.JPanel pnlFieldsHolder;
    private javax.swing.JPanel pnlFields;
    private javax.swing.JPanel rowMa;
    private javax.swing.JLabel lblMa;
    private javax.swing.JTextField txtMa;
    private javax.swing.JPanel rowTen;
    private javax.swing.JLabel lblTen;
    private javax.swing.JTextField txtTen;
    private javax.swing.JPanel rowVaiTro;
    private javax.swing.JLabel lblVaiTro;
    private javax.swing.JComboBox<String> cboVaiTro;
    private javax.swing.JPanel rowTrangThai;
    private javax.swing.JLabel lblTrangThai;
    private javax.swing.JComboBox<String> cboTrangThai;
    private javax.swing.JPanel pnlActions;
    private javax.swing.JButton btnUpdate;
    private javax.swing.JButton btnClear;
    // End of variables declaration//GEN-END:variables
}
