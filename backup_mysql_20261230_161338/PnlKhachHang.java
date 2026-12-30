package admin;
import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.time.*;
import java.math.*;
import javax.swing.table.*;

public class PnlKhachHang extends javax.swing.JPanel implements Reloadable {

    private final AdminData data;
    private int selected=-1;
    public PnlKhachHang() {this(new AdminData());}
    public PnlKhachHang(AdminData data) {
        this.data=data;
        initComponents(); Ui.stylePage(this);
        Ui.table(tblData);
        Ui.search(txtSearch,tblData);
        btnRefresh.addActionListener(e->reload());
        tblData.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting()){if(tblData.getSelectedRow()>=0){selected=Ui.selectedId(tblData);loadSelected();}else selected=-1;}});
        setup();
        reload();
    }
    private static final String[] COLS = new String[]{"Mã KH","Họ tên","Email","Điện thoại","Địa chỉ"};

    private void setup() {

    txtMa.setEditable(false);

    // Xem đơn hàng của khách hàng
    btnOrders.addActionListener(e -> {

        if (!data.customers.containsKey(selected)) {

            Ui.warn(this, "Hãy chọn khách hàng.");
            return;
        }

        Ui.showRows(
            this,
            "Đơn hàng của khách hàng",
            new String[]{
                "Mã đơn",
                "Ngày đặt",
                "Tổng tiền (đ)",
                "Trạng thái"
            },

            data.orders.values().stream()
                .filter(o -> o.customer == selected)
                .map(o -> new Object[]{
                    o.id,
                    o.date.toString(),
                    o.total,
                    o.status
                })
                .toArray(Object[][]::new)
        );
    });

    // Sửa thông tin khách hàng
    btnEdit.addActionListener(e -> {

        if (!data.customers.containsKey(selected)) {

            Ui.warn(this, "Hãy chọn khách hàng cần sửa.");
            return;
        }

        try {

            String ten = txtTen.getText().trim();
            String email = txtEmail.getText().trim();
            String sdt = txtSDT.getText().trim();
            String diaChi = txtDiaChi.getText().trim();
            String ngaySinh = txtSinh.getText().trim();
            String gioiTinh = txtGioiTinh.getText().trim();

            if (ten.isEmpty()) {

                Ui.warn(this, "Họ tên không được để trống.");
                return;
            }

            if (ten.length() > 100 ||
                    email.length() > 100 ||
                    sdt.length() > 15 ||
                    diaChi.length() > 255 ||
                    gioiTinh.length() > 10) {

                Ui.warn(this, "Thông tin vượt quá độ dài cho phép.");
                return;
            }

            if (!ngaySinh.isEmpty()) {
                LocalDate.parse(ngaySinh);
            }

            QuanLyDAO.updateKhachHang(
                    selected,
                    ten,
                    email,
                    sdt,
                    diaChi,
                    ngaySinh,
                    gioiTinh
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Cập nhật khách hàng thành công!"
            );

            reload();

        } catch (java.time.format.DateTimeParseException ex) {

            Ui.warn(this, "Ngày sinh phải có dạng yyyy-MM-dd.");

        } catch (java.sql.SQLException ex) {

            if (ex.getErrorCode() == 2627 ||
                    ex.getErrorCode() == 2601) {

                Ui.warn(this, "Email đã tồn tại hoặc bị trùng.");

            } else {

                Ui.warn(this, "Lỗi SQL: " + ex.getMessage());
            }
        }
    });
}
@Override
public void reload() {

    try {

        QuanLyDAO.load(data);

        Ui.rows(tblData, COLS,
            data.customers.values().stream()
                .map(c -> new Object[]{
                    c.id,
                    c.name,
                    c.email,
                    c.phone,
                    c.address
                })
                .toArray(Object[][]::new)
        );

        selected = -1;

        txtMa.setText("");
        txtTen.setText("");
        txtEmail.setText("");
        txtSDT.setText("");
        txtDiaChi.setText("");
        txtSinh.setText("");
        txtGioiTinh.setText("");

        Ui.filter(txtSearch, tblData);

    } catch (java.sql.SQLException ex) {

        Ui.warn(this,
                "Lỗi tải khách hàng: " + ex.getMessage());

        ex.printStackTrace();
    }
}    private void loadSelected(){AdminData.Customer c=data.customers.get(selected);if(c!=null){txtMa.setText(""+c.id);txtTen.setText(c.name);txtEmail.setText(c.email);txtSDT.setText(c.phone);txtDiaChi.setText(c.address);txtSinh.setText(c.birth);txtGioiTinh.setText(c.gender);}}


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
        rowEmail = new javax.swing.JPanel();
        lblEmail = new javax.swing.JLabel();
        txtEmail = new javax.swing.JTextField();
        rowSDT = new javax.swing.JPanel();
        lblSDT = new javax.swing.JLabel();
        txtSDT = new javax.swing.JTextField();
        rowDiaChi = new javax.swing.JPanel();
        lblDiaChi = new javax.swing.JLabel();
        txtDiaChi = new javax.swing.JTextField();
        rowSinh = new javax.swing.JPanel();
        lblSinh = new javax.swing.JLabel();
        txtSinh = new javax.swing.JTextField();
        rowGioiTinh = new javax.swing.JPanel();
        lblGioiTinh = new javax.swing.JLabel();
        txtGioiTinh = new javax.swing.JTextField();
        pnlActions = new javax.swing.JPanel();
        btnOrders = new javax.swing.JButton();
        btnEdit = new javax.swing.JButton();
        this.setBackground(new java.awt.Color(245, 247, 250));
        this.setBorder(javax.swing.BorderFactory.createEmptyBorder(18, 18, 18, 18));
        this.setLayout(new java.awt.BorderLayout(14, 14));
        pnlHeading.setBackground(new java.awt.Color(245, 247, 250));
        pnlHeading.setLayout(new java.awt.BorderLayout(0, 5));
        pnlTitles.setBackground(new java.awt.Color(245, 247, 250));
        pnlTitles.setLayout(new java.awt.GridLayout(2, 1, 0, 0));
        lblTitle.setText("Quản lý khách hàng");
        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 25));
        lblTitle.setForeground(new java.awt.Color(30, 46, 65));
        pnlTitles.add(lblTitle);
        lblSubtitle.setText("Tra cứu thông tin và lịch sử mua hàng");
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
        tblData.setModel(new javax.swing.table.DefaultTableModel(new Object[][]{}, new String[]{"Mã KH", "Họ tên", "Email", "Điện thoại", "Địa chỉ"}) { public boolean isCellEditable(int r,int c){return false;} });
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
        pnlFields.setPreferredSize(new java.awt.Dimension(252, 385));
        pnlFields.setLayout(new java.awt.GridLayout(7, 1, 0, 5));
        rowMa.setBackground(new java.awt.Color(255, 255, 255));
        rowMa.setLayout(new java.awt.BorderLayout(0, 3));
        lblMa.setText("Mã khách hàng");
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
        lblTen.setText("Họ và tên");
        lblTen.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblTen.setForeground(new java.awt.Color(96, 112, 130));
        rowTen.add(lblTen, java.awt.BorderLayout.NORTH);
        txtTen.setText("");
        txtTen.setColumns(18);
        txtTen.setFont(new java.awt.Font("Segoe UI", 0, 14));
        rowTen.add(txtTen, java.awt.BorderLayout.CENTER);
        pnlFields.add(rowTen);
        rowEmail.setBackground(new java.awt.Color(255, 255, 255));
        rowEmail.setLayout(new java.awt.BorderLayout(0, 3));
        lblEmail.setText("Email");
        lblEmail.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblEmail.setForeground(new java.awt.Color(96, 112, 130));
        rowEmail.add(lblEmail, java.awt.BorderLayout.NORTH);
        txtEmail.setText("");
        txtEmail.setColumns(18);
        txtEmail.setFont(new java.awt.Font("Segoe UI", 0, 14));
        rowEmail.add(txtEmail, java.awt.BorderLayout.CENTER);
        pnlFields.add(rowEmail);
        rowSDT.setBackground(new java.awt.Color(255, 255, 255));
        rowSDT.setLayout(new java.awt.BorderLayout(0, 3));
        lblSDT.setText("Số điện thoại");
        lblSDT.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblSDT.setForeground(new java.awt.Color(96, 112, 130));
        rowSDT.add(lblSDT, java.awt.BorderLayout.NORTH);
        txtSDT.setText("");
        txtSDT.setColumns(18);
        txtSDT.setFont(new java.awt.Font("Segoe UI", 0, 14));
        rowSDT.add(txtSDT, java.awt.BorderLayout.CENTER);
        pnlFields.add(rowSDT);
        rowDiaChi.setBackground(new java.awt.Color(255, 255, 255));
        rowDiaChi.setLayout(new java.awt.BorderLayout(0, 3));
        lblDiaChi.setText("Địa chỉ");
        lblDiaChi.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblDiaChi.setForeground(new java.awt.Color(96, 112, 130));
        rowDiaChi.add(lblDiaChi, java.awt.BorderLayout.NORTH);
        txtDiaChi.setText("");
        txtDiaChi.setColumns(18);
        txtDiaChi.setFont(new java.awt.Font("Segoe UI", 0, 14));
        rowDiaChi.add(txtDiaChi, java.awt.BorderLayout.CENTER);
        pnlFields.add(rowDiaChi);
        rowSinh.setBackground(new java.awt.Color(255, 255, 255));
        rowSinh.setLayout(new java.awt.BorderLayout(0, 3));
        lblSinh.setText("Ngày sinh");
        lblSinh.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblSinh.setForeground(new java.awt.Color(96, 112, 130));
        rowSinh.add(lblSinh, java.awt.BorderLayout.NORTH);
        txtSinh.setText("");
        txtSinh.setColumns(18);
        txtSinh.setFont(new java.awt.Font("Segoe UI", 0, 14));
        rowSinh.add(txtSinh, java.awt.BorderLayout.CENTER);
        pnlFields.add(rowSinh);
        rowGioiTinh.setBackground(new java.awt.Color(255, 255, 255));
        rowGioiTinh.setLayout(new java.awt.BorderLayout(0, 3));
        lblGioiTinh.setText("Giới tính");
        lblGioiTinh.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblGioiTinh.setForeground(new java.awt.Color(96, 112, 130));
        rowGioiTinh.add(lblGioiTinh, java.awt.BorderLayout.NORTH);
        txtGioiTinh.setText("");
        txtGioiTinh.setColumns(18);
        txtGioiTinh.setFont(new java.awt.Font("Segoe UI", 0, 14));
        rowGioiTinh.add(txtGioiTinh, java.awt.BorderLayout.CENTER);
        pnlFields.add(rowGioiTinh);
        pnlFieldsHolder.add(pnlFields, java.awt.BorderLayout.NORTH);
        spFields.setViewportView(pnlFieldsHolder);
        pnlDetail.add(spFields, java.awt.BorderLayout.CENTER);
        pnlActions.setBackground(new java.awt.Color(255, 255, 255));
        pnlActions.setLayout(new java.awt.GridLayout(0, 2, 8, 8));
        btnOrders.setText("Xem đơn");
        btnOrders.setFont(new java.awt.Font("Segoe UI", 1, 14));
        btnOrders.setForeground(new java.awt.Color(255, 255, 255));
        btnOrders.setBackground(new java.awt.Color(39, 91, 160));
        btnOrders.setFocusPainted(false);
        btnOrders.setOpaque(true);
        btnOrders.setBorderPainted(false);
        btnOrders.setPreferredSize(new java.awt.Dimension(126, 36));
        pnlActions.add(btnOrders);
        btnEdit.setText("Cập nhật");
        btnEdit.setFont(new java.awt.Font("Segoe UI", 0, 14));
        btnEdit.setForeground(new java.awt.Color(30, 46, 65));
        btnEdit.setBackground(new java.awt.Color(237, 242, 249));
        btnEdit.setFocusPainted(false);
        btnEdit.setOpaque(true);
        btnEdit.setBorderPainted(false);
        btnEdit.setPreferredSize(new java.awt.Dimension(126, 36));
        pnlActions.add(btnEdit);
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
    private javax.swing.JPanel rowEmail;
    private javax.swing.JLabel lblEmail;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JPanel rowSDT;
    private javax.swing.JLabel lblSDT;
    private javax.swing.JTextField txtSDT;
    private javax.swing.JPanel rowDiaChi;
    private javax.swing.JLabel lblDiaChi;
    private javax.swing.JTextField txtDiaChi;
    private javax.swing.JPanel rowSinh;
    private javax.swing.JLabel lblSinh;
    private javax.swing.JTextField txtSinh;
    private javax.swing.JPanel rowGioiTinh;
    private javax.swing.JLabel lblGioiTinh;
    private javax.swing.JTextField txtGioiTinh;
    private javax.swing.JPanel pnlActions;
    private javax.swing.JButton btnOrders;
    private javax.swing.JButton btnEdit;
    // End of variables declaration//GEN-END:variables
}
