package admin;
import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.time.*;
import java.math.*;
import javax.swing.table.*;

public class PnlDonHang extends javax.swing.JPanel implements Reloadable {

    private final AdminData data;
    private int selected=-1;
    public PnlDonHang() {this(new AdminData());}
    public PnlDonHang(AdminData data) {
        this.data=data;
        initComponents(); Ui.stylePage(this);
        Ui.table(tblData);
        Ui.search(txtSearch,tblData);
        btnRefresh.addActionListener(e->reload());
        tblData.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting()){if(tblData.getSelectedRow()>=0){selected=Ui.selectedId(tblData);loadSelected();}else selected=-1;}});
        setup();
        reload();
    }
    private static final String[] COLS = new String[]{"Mã đơn","Khách hàng","Ngày đặt","Tổng tiền (đ)","Trạng thái"};

    private void setup() {

    txtMa.setEditable(false);
    txtKH.setEditable(false);
    txtSDT.setEditable(false);
    txtDiaChi.setEditable(false);
    txtTien.setEditable(false);
    txtThanhToan.setEditable(false);

    // Lọc trạng thái đơn hàng
    cboFilter.addActionListener(e -> reload());

    // Cập nhật trạng thái
    btnUpdate.addActionListener(e -> {

        if (!data.orders.containsKey(selected)) {

            Ui.warn(this, "Hãy chọn đơn hàng.");
            return;
        }

        String trangThai =
                (String) cboTrangThai.getSelectedItem();

        if (trangThai == null) {

            Ui.warn(this, "Hãy chọn trạng thái.");
            return;
        }

        if (!Ui.confirm(this,
                "Bạn muốn cập nhật trạng thái đơn hàng?")) {

            return;
        }

        try {

            QuanLyDAO.updateDonHang(
                    selected,
                    trangThai
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Cập nhật đơn hàng thành công!"
            );

            reload();

        } catch (java.sql.SQLException |
                 IllegalArgumentException ex) {

            Ui.warn(this, "Lỗi: " + ex.getMessage());

            ex.printStackTrace();
        }
    });

    // Xem chi tiết đơn hàng
    btnDetail.addActionListener(e -> {

        if (!data.orders.containsKey(selected)) {

            Ui.warn(this, "Hãy chọn đơn hàng.");
            return;
        }

        Ui.showRows(
            this,
            "Chi tiết đơn hàng #" + selected,
            new String[]{
                "Tên sách",
                "Số lượng",
                "Đơn giá (đ)",
                "Thành tiền (đ)"
            },
            data.details(selected)
        );
    });
}
@Override
public void reload() {

    try {

        SachDAO.load(data);

        QuanLyDAO.load(data);

        String status =
                (String) cboFilter.getSelectedItem();

        Ui.rows(tblData, COLS,
            data.orders.values().stream()

                .filter(o ->
                    cboFilter.getSelectedIndex() == 0
                    || o.status.equals(status)
                )

                .map(o -> new Object[]{
                    o.id,
                    data.customerName(o.customer),
                    o.date.toString(),
                    o.total,
                    o.status
                })

                .toArray(Object[][]::new)
        );

        selected = -1;

        txtMa.setText("");
        txtKH.setText("");
        txtSDT.setText("");
        txtDiaChi.setText("");
        txtTien.setText("");
        txtThanhToan.setText("");

        Ui.filter(txtSearch, tblData);

    } catch (java.sql.SQLException ex) {

        Ui.warn(this,
                "Lỗi tải đơn hàng: " + ex.getMessage());

        ex.printStackTrace();
    }
}    private void loadSelected(){AdminData.Order o=data.orders.get(selected);if(o==null)return;txtMa.setText(""+o.id);txtKH.setText(data.customerName(o.customer));txtSDT.setText(o.phone);txtDiaChi.setText(o.address);txtTien.setText(o.total.toPlainString());txtThanhToan.setText(o.payment);cboTrangThai.setSelectedItem(o.status);}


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
        cboFilter = new javax.swing.JComboBox <>();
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
        rowKH = new javax.swing.JPanel();
        lblKH = new javax.swing.JLabel();
        txtKH = new javax.swing.JTextField();
        rowSDT = new javax.swing.JPanel();
        lblSDT = new javax.swing.JLabel();
        txtSDT = new javax.swing.JTextField();
        rowDiaChi = new javax.swing.JPanel();
        lblDiaChi = new javax.swing.JLabel();
        txtDiaChi = new javax.swing.JTextField();
        rowTien = new javax.swing.JPanel();
        lblTien = new javax.swing.JLabel();
        txtTien = new javax.swing.JTextField();
        rowThanhToan = new javax.swing.JPanel();
        lblThanhToan = new javax.swing.JLabel();
        txtThanhToan = new javax.swing.JTextField();
        rowTrangThai = new javax.swing.JPanel();
        lblTrangThai = new javax.swing.JLabel();
        cboTrangThai = new javax.swing.JComboBox <>();
        pnlActions = new javax.swing.JPanel();
        btnUpdate = new javax.swing.JButton();
        btnDetail = new javax.swing.JButton();
        this.setBackground(new java.awt.Color(245, 247, 250));
        this.setBorder(javax.swing.BorderFactory.createEmptyBorder(18, 18, 18, 18));
        this.setLayout(new java.awt.BorderLayout(14, 14));
        pnlHeading.setBackground(new java.awt.Color(245, 247, 250));
        pnlHeading.setLayout(new java.awt.BorderLayout(0, 5));
        pnlTitles.setBackground(new java.awt.Color(245, 247, 250));
        pnlTitles.setLayout(new java.awt.GridLayout(2, 1, 0, 0));
        lblTitle.setText("Quản lý đơn hàng");
        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 25));
        lblTitle.setForeground(new java.awt.Color(30, 46, 65));
        pnlTitles.add(lblTitle);
        lblSubtitle.setText("Theo dõi đơn hàng và cập nhật trạng thái xử lý");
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
        cboFilter.setFont(new java.awt.Font("Segoe UI", 0, 14));
        cboFilter.setModel(new javax.swing.DefaultComboBoxModel<String>(new String[]{"Tất cả trạng thái", "Chờ xác nhận", "Đã xác nhận", "Đang giao", "Hoàn thành", "Đã hủy"}));
        pnlSearch.add(cboFilter);
        pnlHeading.add(pnlSearch, java.awt.BorderLayout.SOUTH);
        this.add(pnlHeading, java.awt.BorderLayout.NORTH);
        tblData.setModel(new javax.swing.table.DefaultTableModel(new Object[][]{}, new String[]{"Mã đơn", "Khách hàng", "Ngày đặt", "Tổng tiền (đ)", "Trạng thái"}) { public boolean isCellEditable(int r,int c){return false;} });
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
        lblMa.setText("Mã đơn");
        lblMa.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblMa.setForeground(new java.awt.Color(96, 112, 130));
        rowMa.add(lblMa, java.awt.BorderLayout.NORTH);
        txtMa.setText("");
        txtMa.setColumns(18);
        txtMa.setFont(new java.awt.Font("Segoe UI", 0, 14));
        rowMa.add(txtMa, java.awt.BorderLayout.CENTER);
        pnlFields.add(rowMa);
        rowKH.setBackground(new java.awt.Color(255, 255, 255));
        rowKH.setLayout(new java.awt.BorderLayout(0, 3));
        lblKH.setText("Khách hàng");
        lblKH.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblKH.setForeground(new java.awt.Color(96, 112, 130));
        rowKH.add(lblKH, java.awt.BorderLayout.NORTH);
        txtKH.setText("");
        txtKH.setColumns(18);
        txtKH.setFont(new java.awt.Font("Segoe UI", 0, 14));
        rowKH.add(txtKH, java.awt.BorderLayout.CENTER);
        pnlFields.add(rowKH);
        rowSDT.setBackground(new java.awt.Color(255, 255, 255));
        rowSDT.setLayout(new java.awt.BorderLayout(0, 3));
        lblSDT.setText("SĐT người nhận");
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
        lblDiaChi.setText("Địa chỉ giao hàng");
        lblDiaChi.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblDiaChi.setForeground(new java.awt.Color(96, 112, 130));
        rowDiaChi.add(lblDiaChi, java.awt.BorderLayout.NORTH);
        txtDiaChi.setText("");
        txtDiaChi.setColumns(18);
        txtDiaChi.setFont(new java.awt.Font("Segoe UI", 0, 14));
        rowDiaChi.add(txtDiaChi, java.awt.BorderLayout.CENTER);
        pnlFields.add(rowDiaChi);
        rowTien.setBackground(new java.awt.Color(255, 255, 255));
        rowTien.setLayout(new java.awt.BorderLayout(0, 3));
        lblTien.setText("Tổng tiền (đ)");
        lblTien.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblTien.setForeground(new java.awt.Color(96, 112, 130));
        rowTien.add(lblTien, java.awt.BorderLayout.NORTH);
        txtTien.setText("");
        txtTien.setColumns(18);
        txtTien.setFont(new java.awt.Font("Segoe UI", 0, 14));
        rowTien.add(txtTien, java.awt.BorderLayout.CENTER);
        pnlFields.add(rowTien);
        rowThanhToan.setBackground(new java.awt.Color(255, 255, 255));
        rowThanhToan.setLayout(new java.awt.BorderLayout(0, 3));
        lblThanhToan.setText("Thanh toán");
        lblThanhToan.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblThanhToan.setForeground(new java.awt.Color(96, 112, 130));
        rowThanhToan.add(lblThanhToan, java.awt.BorderLayout.NORTH);
        txtThanhToan.setText("");
        txtThanhToan.setColumns(18);
        txtThanhToan.setFont(new java.awt.Font("Segoe UI", 0, 14));
        rowThanhToan.add(txtThanhToan, java.awt.BorderLayout.CENTER);
        pnlFields.add(rowThanhToan);
        rowTrangThai.setBackground(new java.awt.Color(255, 255, 255));
        rowTrangThai.setLayout(new java.awt.BorderLayout(0, 3));
        lblTrangThai.setText("Trạng thái");
        lblTrangThai.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblTrangThai.setForeground(new java.awt.Color(96, 112, 130));
        rowTrangThai.add(lblTrangThai, java.awt.BorderLayout.NORTH);
        cboTrangThai.setFont(new java.awt.Font("Segoe UI", 0, 14));
        cboTrangThai.setModel(new javax.swing.DefaultComboBoxModel<String>(new String[]{"Chờ xác nhận", "Đã xác nhận", "Đang giao", "Hoàn thành", "Đã hủy"}));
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
        btnDetail.setText("Chi tiết sách");
        btnDetail.setFont(new java.awt.Font("Segoe UI", 0, 14));
        btnDetail.setForeground(new java.awt.Color(30, 46, 65));
        btnDetail.setBackground(new java.awt.Color(237, 242, 249));
        btnDetail.setFocusPainted(false);
        btnDetail.setOpaque(true);
        btnDetail.setBorderPainted(false);
        btnDetail.setPreferredSize(new java.awt.Dimension(126, 36));
        pnlActions.add(btnDetail);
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
    private javax.swing.JComboBox<String> cboFilter;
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
    private javax.swing.JPanel rowKH;
    private javax.swing.JLabel lblKH;
    private javax.swing.JTextField txtKH;
    private javax.swing.JPanel rowSDT;
    private javax.swing.JLabel lblSDT;
    private javax.swing.JTextField txtSDT;
    private javax.swing.JPanel rowDiaChi;
    private javax.swing.JLabel lblDiaChi;
    private javax.swing.JTextField txtDiaChi;
    private javax.swing.JPanel rowTien;
    private javax.swing.JLabel lblTien;
    private javax.swing.JTextField txtTien;
    private javax.swing.JPanel rowThanhToan;
    private javax.swing.JLabel lblThanhToan;
    private javax.swing.JTextField txtThanhToan;
    private javax.swing.JPanel rowTrangThai;
    private javax.swing.JLabel lblTrangThai;
    private javax.swing.JComboBox<String> cboTrangThai;
    private javax.swing.JPanel pnlActions;
    private javax.swing.JButton btnUpdate;
    private javax.swing.JButton btnDetail;
    // End of variables declaration//GEN-END:variables
}
