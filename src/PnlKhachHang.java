package admin;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JTextField;

public class PnlKhachHang extends javax.swing.JPanel implements Reloadable {

    private final AdminData data;
    private int selected = -1;

    private static final String[] COLS = new String[]{"Mã KH", "Họ tên", "Email", "Điện thoại", "Địa chỉ"};
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final DateTimeFormatter VN_DATE_FMT =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private JButton btnDelete;
    private JButton btnClear;

    public PnlKhachHang() {
        this(new AdminData());
    }

    public PnlKhachHang(AdminData data) {
        this.data = data;
        initComponents();
        Ui.stylePage(this);
        Ui.table(tblData);
        Ui.search(txtSearch, tblData);

        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            reload();
        });

        tblData.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                if (tblData.getSelectedRow() >= 0) {
                    selected = Ui.selectedId(tblData);
                    loadSelected();
                } else {
                    selected = -1;
                }
            }
        });

        setup();
        reload();
    }

    private void setup() {
        txtMa.setEditable(false);
        txtMa.setBackground(new Color(241, 245, 249));
        txtSearch.setToolTipText("Nhập mã KH, họ tên, email, SĐT hoặc địa chỉ để tự lọc");
        txtSinh.setToolTipText("Nhập theo dạng dd/MM/yyyy hoặc yyyy-MM-dd (ví dụ: 15/08/2000)");

        // Thêm 2 nút Xóa và Bỏ chọn vào lưới 2 cột có sẵn của pnlActions
        btnDelete = new JButton("Xóa");
        btnDelete.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnDelete.setForeground(Color.WHITE);
        btnDelete.setBackground(new Color(220, 53, 69));
        btnDelete.setFocusPainted(false);
        btnDelete.setOpaque(true);
        btnDelete.setBorderPainted(false);
        btnDelete.setPreferredSize(new Dimension(126, 36));
        pnlActions.add(btnDelete);

        btnClear = new JButton("Bỏ chọn");
        btnClear.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btnClear.setForeground(new Color(30, 46, 65));
        btnClear.setBackground(new Color(237, 242, 249));
        btnClear.setFocusPainted(false);
        btnClear.setOpaque(true);
        btnClear.setBorderPainted(false);
        btnClear.setPreferredSize(new Dimension(126, 36));
        pnlActions.add(btnClear);

        pnlActions.revalidate();
        pnlActions.repaint();

        btnOrders.addActionListener(e -> xemDonCuaKhach());
        btnEdit.addActionListener(e -> capNhatKhachHang());
        btnDelete.addActionListener(e -> xoaKhachHang());
        btnClear.addActionListener(e -> xoaTrangForm());

        // Nháy đúp chuột vào dòng trên bảng để mở nhanh lịch sử đơn hàng
        tblData.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tblData.getSelectedRow() >= 0) {
                    xemDonCuaKhach();
                }
            }
        });
    }

    @Override
    public void reload() {
        Ui.rows(
            tblData,
            COLS,
            data.customers.values().stream()
                .map(c -> new Object[]{
                    c.id,
                    safe(c.name),
                    safe(c.email),
                    safe(c.phone),
                    safe(c.address)
                })
                .toArray(Object[][]::new)
        );
        chinhDoRongCot();
        lblSubtitle.setText("Tra cứu thông tin và lịch sử mua hàng (" + data.customers.size() + " khách hàng)");
        xoaTrangForm();
        Ui.filter(txtSearch, tblData);
    }

    private void loadSelected() {
        AdminData.Customer c = data.customers.get(selected);
        if (c != null) {
            txtMa.setText(String.valueOf(c.id));
            txtTen.setText(safe(c.name));
            txtEmail.setText(safe(c.email));
            txtSDT.setText(safe(c.phone));
            txtDiaChi.setText(safe(c.address));
            txtSinh.setText(safe(c.birth));
            txtGioiTinh.setText(safe(c.gender));
        }
    }

    private void xoaTrangForm() {
        selected = -1;
        tblData.clearSelection();
        for (JTextField f : new JTextField[]{txtMa, txtTen, txtEmail, txtSDT, txtDiaChi, txtSinh, txtGioiTinh}) {
            f.setText("");
        }
    }

    private void capNhatKhachHang() {
        AdminData.Customer c = data.customers.get(selected);
        if (c == null) {
            Ui.warn(this, "Vui lòng chọn một khách hàng trên bảng để cập nhật.");
            return;
        }
        try {
            String name = Ui.required(txtTen, "Họ tên");
            String email = txtEmail.getText().trim();
            String phoneClean = txtSDT.getText().trim().replaceAll("[\\s.-]", "");
            String address = txtDiaChi.getText().trim();
            String birthInput = txtSinh.getText().trim();
            String gender = txtGioiTinh.getText().trim();

            if (!email.isEmpty()) {
                if (!EMAIL_PATTERN.matcher(email).matches()) {
                    txtEmail.requestFocus();
                    throw new IllegalArgumentException("Email không đúng định dạng (ví dụ: ten@gmail.com).");
                }
                boolean trungEmail = data.customers.values().stream()
                    .anyMatch(x -> x.id != c.id && x.email != null && email.equalsIgnoreCase(x.email.trim()));
                if (trungEmail) {
                    txtEmail.requestFocus();
                    throw new IllegalArgumentException("Email này đã được khách hàng khác sử dụng.");
                }
            }

            if (!phoneClean.isEmpty()) {
                if (!phoneClean.matches("(\\+84|0)\\d{8,10}") && !phoneClean.matches("\\d{9,11}")) {
                    txtSDT.requestFocus();
                    throw new IllegalArgumentException("Số điện thoại chỉ gồm 9-11 chữ số (ví dụ: 0912345678).");
                }
                boolean trungSDT = data.customers.values().stream()
                    .anyMatch(x -> x.id != c.id && x.phone != null
                        && phoneClean.equals(x.phone.trim().replaceAll("[\\s.-]", "")));
                if (trungSDT) {
                    txtSDT.requestFocus();
                    throw new IllegalArgumentException("Số điện thoại này đã được khách hàng khác sử dụng.");
                }
            }

            String birthNormalized = "";
            if (!birthInput.isEmpty()) {
                LocalDate birthDate = parseNgaySinh(birthInput);
                if (birthDate.isAfter(LocalDate.now())) {
                    txtSinh.requestFocus();
                    throw new IllegalArgumentException("Ngày sinh không được lớn hơn ngày hiện tại.");
                }
                birthNormalized = birthDate.toString();
            }

            c.name = name;
            c.email = email;
            c.phone = phoneClean;
            c.address = address;
            c.birth = birthNormalized;
            c.gender = gender;

            int idCapNhat = c.id;
            reload();
            chonLaiDongTheoId(idCapNhat);

            JOptionPane.showMessageDialog(
                this,
                "Cập nhật thông tin khách hàng \"" + name + "\" thành công!",
                "Thông báo",
                JOptionPane.INFORMATION_MESSAGE
            );
        } catch (Exception ex) {
            Ui.warn(this, "Thông tin chưa hợp lệ: " + ex.getMessage());
        }
    }

    private void xemDonCuaKhach() {
        AdminData.Customer c = data.customers.get(selected);
        if (c == null) {
            Ui.warn(this, "Vui lòng chọn một khách hàng trên bảng để xem đơn.");
            return;
        }

        var dsDon = data.orders.values().stream()
            .filter(o -> o.customer == selected)
            .sorted((a, b) -> {
                String da = (a.date == null) ? "" : a.date.toString();
                String db = (b.date == null) ? "" : b.date.toString();
                return db.compareTo(da);
            })
            .toList();

        if (dsDon.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Khách hàng \"" + safe(c.name) + "\" chưa có đơn hàng nào.",
                "Lịch sử mua hàng",
                JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        BigDecimal tongChiTieu = BigDecimal.ZERO;
        List<Object[]> rows = new ArrayList<>();
        for (var o : dsDon) {
            Object totalObj = o.total;
            tongChiTieu = tongChiTieu.add(toBigDecimal(totalObj));
            rows.add(new Object[]{
                o.id,
                safe(o.date),
                formatTien(totalObj),
                safe(o.status)
            });
        }

        String tieuDe = "Đơn hàng của " + safe(c.name)
                + " (" + dsDon.size() + " đơn · Tổng: " + formatTien(tongChiTieu) + " đ)";
        Ui.showRows(
            this,
            tieuDe,
            new String[]{"Mã đơn", "Ngày đặt", "Tổng tiền (đ)", "Trạng thái"},
            rows.toArray(Object[][]::new)
        );
    }

    private void xoaKhachHang() {
        AdminData.Customer c = data.customers.get(selected);
        if (c == null) {
            Ui.warn(this, "Vui lòng chọn một khách hàng trên bảng để xóa.");
            return;
        }

        long soDon = data.orders.values().stream()
            .filter(o -> o.customer == selected)
            .count();
        if (soDon > 0) {
            Ui.warn(
                this,
                "Không thể xóa khách hàng \"" + safe(c.name) + "\" vì đang có "
                    + soDon + " đơn hàng liên quan."
            );
            return;
        }

        int chon = JOptionPane.showConfirmDialog(
            this,
            "Bạn có chắc chắn muốn xóa khách hàng \"" + safe(c.name) + "\" (Mã: " + c.id + ")?",
            "Xác nhận xóa",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        if (chon == JOptionPane.YES_OPTION) {
            data.customers.remove(selected);
            reload();
            JOptionPane.showMessageDialog(
                this,
                "Đã xóa khách hàng thành công!",
                "Thông báo",
                JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    private void chinhDoRongCot() {
        if (tblData.getColumnModel().getColumnCount() >= 5) {
            tblData.getColumnModel().getColumn(0).setPreferredWidth(65);
            tblData.getColumnModel().getColumn(1).setPreferredWidth(155);
            tblData.getColumnModel().getColumn(2).setPreferredWidth(180);
            tblData.getColumnModel().getColumn(3).setPreferredWidth(110);
            tblData.getColumnModel().getColumn(4).setPreferredWidth(145);
        }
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

    private LocalDate parseNgaySinh(String input) {
        try {
            return LocalDate.parse(input);
        } catch (DateTimeParseException ignored) {
            try {
                return LocalDate.parse(input, VN_DATE_FMT);
            } catch (DateTimeParseException ex) {
                throw new IllegalArgumentException(
                    "Ngày sinh phải theo dạng dd/MM/yyyy hoặc yyyy-MM-dd (ví dụ: 15/08/2000)."
                );
            }
        }
    }

    private BigDecimal toBigDecimal(Object val) {
        if (val == null) return BigDecimal.ZERO;
        if (val instanceof BigDecimal bd) return bd;
        if (val instanceof Number) {
            try {
                return new BigDecimal(val.toString());
            } catch (NumberFormatException ignored) {
                return BigDecimal.valueOf(((Number) val).doubleValue());
            }
        }
        try {
            return new BigDecimal(val.toString().replaceAll("[^\\d.-]", ""));
        } catch (Exception ignored) {
            return BigDecimal.ZERO;
        }
    }

    private String formatTien(Object val) {
        DecimalFormatSymbols sym = new DecimalFormatSymbols(Locale.US);
        sym.setGroupingSeparator('.');
        DecimalFormat df = new DecimalFormat("#,##0", sym);
        return df.format(toBigDecimal(val));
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
