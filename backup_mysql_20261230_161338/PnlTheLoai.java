package admin;
import java.sql.SQLException;
import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.time.*;
import java.math.*;
import javax.swing.table.*;

public class PnlTheLoai extends javax.swing.JPanel implements Reloadable {

    private final AdminData data;
    private int selected=-1;
    public PnlTheLoai() {this(new AdminData());}
    public PnlTheLoai(AdminData data) {
        this.data=data;
        initComponents(); Ui.stylePage(this);
        Ui.table(tblData);
        Ui.search(txtSearch,tblData);
        btnRefresh.addActionListener(e->reload());
        tblData.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting()){if(tblData.getSelectedRow()>=0){selected=Ui.selectedId(tblData);loadSelected();}else selected=-1;}});
        setup();
        reload();
    }
    private static final String[] COLS = new String[]{"Mã","Tên thể loại","Mô tả","Số sách"};

    
private void setup() {

    btnAdd.addActionListener(e -> save(false));

    btnEdit.addActionListener(e -> save(true));

    btnClear.addActionListener(e -> clear());

    btnDelete.addActionListener(e -> {

        if (selected == -1) {
            Ui.warn(this, "Hãy chọn thể loại.");
            return;
        }

        if (Ui.confirm(this, "Bạn có muốn xóa thể loại này?")) {

            try {

                TheLoaiDAO.delete(selected);

                JOptionPane.showMessageDialog(
                    this, "Xóa thể loại thành công!"
                );

                reload();

            } catch (SQLException ex) {

                if (ex.getErrorCode() == 547) {

                    Ui.warn(this,
                        "Không thể xóa thể loại đang có sách.");

                } else {

                    Ui.warn(this, ex.getMessage());

                }
            }
        }
    });
}

    
@Override
public void reload() {

    try {

        Object[][] rows = TheLoaiDAO.getAll();

        data.categories.clear();

        for (Object[] row : rows) {

            int id = ((Number) row[0]).intValue();

            String name = (String) row[1];

            String description = (String) row[2];

            data.categories.put(id,
                new AdminData.Category(
                    id, name, description
                )
            );
        }

        Ui.rows(tblData, COLS, rows);

        clear();

        Ui.filter(txtSearch, tblData);

    } catch (SQLException ex) {

        Ui.warn(this,
            "Lỗi tải dữ liệu: " + ex.getMessage());

    }
}

    private void clear(){selected=-1;tblData.clearSelection();txtTen.setText("");txtMoTa.setText("");}
    private void loadSelected(){AdminData.Category c=data.categories.get(selected);if(c!=null){txtTen.setText(c.name);txtMoTa.setText(c.description);}}
    
private void save(boolean edit) {

    try {

        if (edit && selected == -1) {

            Ui.warn(this, "Hãy chọn thể loại cần sửa.");

            return;
        }

        String ten = txtTen.getText().trim();

        String mota = txtMoTa.getText().trim();

        if (ten.isEmpty()) {

            Ui.warn(this, "Tên thể loại không được để trống.");

            return;
        }

        if (ten.length() > 100 || mota.length() > 500) {

            Ui.warn(this, "Tên hoặc mô tả quá dài.");

            return;
        }

        if (edit) {

            TheLoaiDAO.update(selected, ten, mota);

            JOptionPane.showMessageDialog(
                this, "Cập nhật thể loại thành công!"
            );

        } else {

            TheLoaiDAO.insert(ten, mota);

            JOptionPane.showMessageDialog(
                this, "Thêm thể loại thành công!"
            );

        }

        reload();

    } catch (SQLException ex) {

        if (ex.getErrorCode() == 2627
                || ex.getErrorCode() == 2601) {

            Ui.warn(this, "Tên thể loại đã tồn tại.");

        } else {

            Ui.warn(this, "Lỗi: " + ex.getMessage());

        }
    }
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
        rowTen = new javax.swing.JPanel();
        lblTen = new javax.swing.JLabel();
        txtTen = new javax.swing.JTextField();
        rowMoTa = new javax.swing.JPanel();
        lblMoTa = new javax.swing.JLabel();
        spDesc = new javax.swing.JScrollPane();
        txtMoTa = new javax.swing.JTextArea();
        pnlActions = new javax.swing.JPanel();
        btnAdd = new javax.swing.JButton();
        btnEdit = new javax.swing.JButton();
        btnDelete = new javax.swing.JButton();
        btnClear = new javax.swing.JButton();
        this.setBackground(new java.awt.Color(245, 247, 250));
        this.setBorder(javax.swing.BorderFactory.createEmptyBorder(18, 18, 18, 18));
        this.setLayout(new java.awt.BorderLayout(14, 14));
        pnlHeading.setBackground(new java.awt.Color(245, 247, 250));
        pnlHeading.setLayout(new java.awt.BorderLayout(0, 5));
        pnlTitles.setBackground(new java.awt.Color(245, 247, 250));
        pnlTitles.setLayout(new java.awt.GridLayout(2, 1, 0, 0));
        lblTitle.setText("Quản lý thể loại");
        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 25));
        lblTitle.setForeground(new java.awt.Color(30, 46, 65));
        pnlTitles.add(lblTitle);
        lblSubtitle.setText("Phân nhóm sách theo danh mục");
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
        tblData.setModel(new javax.swing.table.DefaultTableModel(new Object[][]{}, new String[]{"Mã", "Tên thể loại", "Mô tả", "Số sách"}) { public boolean isCellEditable(int r,int c){return false;} });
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
        pnlFields.setPreferredSize(new java.awt.Dimension(252, 152));
        pnlFields.setLayout(new java.awt.GridLayout(2, 1, 0, 5));
        rowTen.setBackground(new java.awt.Color(255, 255, 255));
        rowTen.setLayout(new java.awt.BorderLayout(0, 3));
        lblTen.setText("Tên thể loại");
        lblTen.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblTen.setForeground(new java.awt.Color(96, 112, 130));
        rowTen.add(lblTen, java.awt.BorderLayout.NORTH);
        txtTen.setText("");
        txtTen.setColumns(18);
        txtTen.setFont(new java.awt.Font("Segoe UI", 0, 14));
        rowTen.add(txtTen, java.awt.BorderLayout.CENTER);
        pnlFields.add(rowTen);
        rowMoTa.setBackground(new java.awt.Color(255, 255, 255));
        rowMoTa.setLayout(new java.awt.BorderLayout(0, 3));
        lblMoTa.setText("Mô tả");
        lblMoTa.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblMoTa.setForeground(new java.awt.Color(96, 112, 130));
        rowMoTa.add(lblMoTa, java.awt.BorderLayout.NORTH);
        txtMoTa.setRows(3);
        txtMoTa.setColumns(19);
        txtMoTa.setLineWrap(true);
        txtMoTa.setWrapStyleWord(true);
        txtMoTa.setFont(new java.awt.Font("Segoe UI", 0, 14));
        spDesc.setViewportView(txtMoTa);
        rowMoTa.add(spDesc, java.awt.BorderLayout.CENTER);
        pnlFields.add(rowMoTa);
        pnlFieldsHolder.add(pnlFields, java.awt.BorderLayout.NORTH);
        spFields.setViewportView(pnlFieldsHolder);
        pnlDetail.add(spFields, java.awt.BorderLayout.CENTER);
        pnlActions.setBackground(new java.awt.Color(255, 255, 255));
        pnlActions.setLayout(new java.awt.GridLayout(0, 2, 8, 8));
        btnAdd.setText("Thêm");
        btnAdd.setFont(new java.awt.Font("Segoe UI", 1, 14));
        btnAdd.setForeground(new java.awt.Color(255, 255, 255));
        btnAdd.setBackground(new java.awt.Color(39, 91, 160));
        btnAdd.setFocusPainted(false);
        btnAdd.setOpaque(true);
        btnAdd.setBorderPainted(false);
        btnAdd.setPreferredSize(new java.awt.Dimension(126, 36));
        pnlActions.add(btnAdd);
        btnEdit.setText("Cập nhật");
        btnEdit.setFont(new java.awt.Font("Segoe UI", 0, 14));
        btnEdit.setForeground(new java.awt.Color(30, 46, 65));
        btnEdit.setBackground(new java.awt.Color(237, 242, 249));
        btnEdit.setFocusPainted(false);
        btnEdit.setOpaque(true);
        btnEdit.setBorderPainted(false);
        btnEdit.setPreferredSize(new java.awt.Dimension(126, 36));
        pnlActions.add(btnEdit);
        btnDelete.setText("Xóa");
        btnDelete.setFont(new java.awt.Font("Segoe UI", 0, 14));
        btnDelete.setForeground(new java.awt.Color(30, 46, 65));
        btnDelete.setBackground(new java.awt.Color(237, 242, 249));
        btnDelete.setFocusPainted(false);
        btnDelete.setOpaque(true);
        btnDelete.setBorderPainted(false);
        btnDelete.setPreferredSize(new java.awt.Dimension(126, 36));
        pnlActions.add(btnDelete);
        btnClear.setText("Nhập mới");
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
    private javax.swing.JPanel rowTen;
    private javax.swing.JLabel lblTen;
    private javax.swing.JTextField txtTen;
    private javax.swing.JPanel rowMoTa;
    private javax.swing.JLabel lblMoTa;
    private javax.swing.JScrollPane spDesc;
    private javax.swing.JTextArea txtMoTa;
    private javax.swing.JPanel pnlActions;
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnEdit;
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnClear;
    // End of variables declaration//GEN-END:variables
}
