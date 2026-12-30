package admin;
import java.sql.SQLException;
import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.time.*;
import java.math.*;
import javax.swing.table.*;

public class PnlSach extends javax.swing.JPanel implements Reloadable {

    private final AdminData data;
    private int selected=-1;
    public PnlSach() {this(new AdminData());}
    public PnlSach(AdminData data) {
        this.data=data;
        initComponents(); Ui.stylePage(this);
        Ui.table(tblData);
        Ui.search(txtSearch,tblData);
        btnRefresh.addActionListener(e->reload());
        tblData.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting()){if(tblData.getSelectedRow()>=0){selected=Ui.selectedId(tblData);loadSelected();}else selected=-1;}});
        setupCover();
        setup();
        reload();
    }
    private static final String[] COLS = new String[]{"Mã","Bìa","Tên sách","Thể loại","Giá (đ)","Tồn","Trạng thái"};

    private void deleteSelectedBook() {
        int id = selected;
        AdminData.Book book = data.books.get(id);
        if (book == null || tblData.getSelectedRow() < 0) {
            Ui.warn(this, "Hãy chọn sách cần xóa.");
            return;
        }
        Object[] options = {"Xóa vĩnh viễn", "Hủy"};
        String message = "Xóa sách số " + id + " • " + book.name
                + "\nThao tác này không thể hoàn tác. Tệp ảnh bìa vẫn được giữ.";
        int choice = JOptionPane.showOptionDialog(this, message, "Xác nhận xóa sách",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE, null, options, options[1]);
        if (choice != 0) return;
        try {
            SachDAO.delete(id);
        } catch (SQLException ex) {
            Ui.warn(this, ex.getErrorCode() == 547
                    ? "Sách đang có trong đơn hàng, giỏ hàng hoặc đánh giá. Hãy dùng Ngừng bán."
                    : "Không thể xóa sách: " + ex.getMessage());
            return;
        }
        clear();
        reload();
        JOptionPane.showMessageDialog(this, "Đã xóa sách số " + id + ".");
    }

    private void setup() {
        btnDelete.setBackground(new Color(180,40,57));
        btnDelete.setForeground(Color.WHITE);
        btnDelete.addActionListener(e -> deleteSelectedBook());

    btnAdd.addActionListener(e -> save(false));

    btnEdit.addActionListener(e -> save(true));

    btnClear.addActionListener(e -> clear());

    btnStop.addActionListener(e -> {

        if (!data.books.containsKey(selected)) {

            Ui.warn(this, "Hãy chọn sách cần ngừng bán.");
            return;
        }

        if (Ui.confirm(this, "Bạn có muốn ngừng bán sách này?")) {

            try {

                SachDAO.stop(selected);

                JOptionPane.showMessageDialog(
                        this,
                        "Ngừng bán sách thành công!"
                );

                reload();

            } catch (SQLException ex) {

                Ui.warn(this, "Lỗi: " + ex.getMessage());
            }
        }
    });
}
    @Override
public void reload() {

    try {

        // Lấy dữ liệu từ SQL Server
        SachDAO.load(data);

        // Hiển thị thể loại
        cboTheLoai.setModel(
                new DefaultComboBoxModel<>(
                        data.categoryNames()
                )
        );

        // Hiển thị nhà xuất bản
        cboNXB.setModel(
                new DefaultComboBoxModel<>(
                        data.publisherNames()
                )
        );

        // Hiển thị danh sách sách lên JTable
        Ui.rows(tblData, COLS,
                data.books.values().stream()
                        .map(b -> new Object[]{
                            b.id, "",
                            b.name,
                            data.categoryName(b.category),
                            b.price,
                            b.stock,
                            b.active ? "Đang bán" : "Ngừng bán"
                        })
                        .toArray(Object[][]::new)
        );

        thumbnails.clear();
        coverColumn();
        clear();

        Ui.filter(txtSearch, tblData);

    } catch (SQLException ex) {

        Ui.warn(this,
                "Lỗi tải dữ liệu sách: " + ex.getMessage());

        ex.printStackTrace();
    }
}
    private void clear(){
        selected=-1;tblData.clearSelection();for(JTextField f:new JTextField[]{txtTen,txtISBN,txtTacGia,txtNam,txtGia,txtTon,txtHinh})f.setText("");
        showCover("");txtMoTa.setText("");cboTrangThai.setSelectedIndex(0);if(cboTheLoai.getItemCount()>0)cboTheLoai.setSelectedIndex(0);if(cboNXB.getItemCount()>0)cboNXB.setSelectedIndex(0);
    }
    private void loadSelected(){
        AdminData.Book b=data.books.get(selected);if(b==null)return;
        txtTen.setText(b.name);cboTheLoai.setSelectedItem(data.categoryName(b.category));cboNXB.setSelectedItem(data.publisherName(b.publisher));
        txtISBN.setText(b.isbn);txtTacGia.setText(data.authorNames(b.id));txtNam.setText(b.year==0?"":String.valueOf(b.year));txtGia.setText(b.price.toPlainString());txtTon.setText(String.valueOf(b.stock));txtMoTa.setText(b.description);txtHinh.setText(b.image);showCover(b.image);cboTrangThai.setSelectedIndex(b.active?0:1);
    }
    private void save(boolean edit) {

    try {

        // Kiểm tra sách cần sửa
        if (edit && !data.books.containsKey(selected)) {

            Ui.warn(this, "Hãy chọn sách cần sửa.");
            return;
        }

        // Lấy tên sách
        String name = Ui.required(txtTen, "Tên sách");

        // Lấy mã thể loại
        int category = data.categoryId(
                (String) cboTheLoai.getSelectedItem()
        );

        if (category == 0) {
            Ui.warn(this, "Hãy chọn thể loại.");
            return;
        }

        // Lấy mã nhà xuất bản
        int publisher = data.publisherId(
                (String) cboNXB.getSelectedItem()
        );

        // Lấy ISBN
        String isbn = txtISBN.getText().trim();

        if (isbn.length() > 20 || name.length() > 200) {

            Ui.warn(this, "Tên sách hoặc ISBN quá dài.");
            return;
        }

        int id = edit ? selected : 0;

        // Kiểm tra ISBN trùng
        if (!isbn.isEmpty() &&
                data.books.values().stream().anyMatch(
                        b -> b.id != id
                        && b.isbn.equalsIgnoreCase(isbn)
                )) {

            Ui.warn(this, "ISBN đã tồn tại.");
            return;
        }

        // Lấy năm xuất bản
        int year = txtNam.getText().isBlank()
                ? 0
                : Integer.parseInt(txtNam.getText().trim());

        if (year != 0 && (year < 1000 || year > 2100)) {

            Ui.warn(this, "Năm xuất bản không hợp lệ.");
            return;
        }

        // Lấy danh sách tác giả
        java.util.Set<Integer> authorIds =
                data.parseAuthors(txtTacGia.getText());

        // Lấy giá bán
        BigDecimal price = new BigDecimal(
                txtGia.getText().trim()
        );

        // Lấy số lượng tồn
        int stock = Integer.parseInt(
                txtTon.getText().trim()
        );

        if (price.signum() < 0 || stock < 0) {

            Ui.warn(this, "Giá và số lượng không được âm.");
            return;
        }

        if (price.scale() > 2 ||
                price.precision() - price.scale() > 16) {

            Ui.warn(this, "Giá sách không hợp lệ.");
            return;
        }

        // Lấy mô tả
        String description = txtMoTa.getText().trim();

        // Lấy hình ảnh
        String image = txtHinh.getText().trim();

        if (image.length() > 500) {

            Ui.warn(this, "Đường dẫn hình ảnh quá dài.");
            return;
        }

        // Lấy trạng thái
        boolean active = cboTrangThai.getSelectedIndex() == 0;

        // Tạo đối tượng sách
        AdminData.Book book = new AdminData.Book(
                id,
                name,
                category,
                publisher,
                isbn,
                year,
                price,
                stock,
                description,
                image,
                active
        );

        // Lưu vào SQL Server
        saveWithCover(book, authorIds, edit);

        if (edit) {

            JOptionPane.showMessageDialog(
                    this,
                    "Sửa sách thành công!"
            );

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Thêm sách thành công!"
            );
        }

        reload();

    } catch (NumberFormatException ex) {

        Ui.warn(this,
                "Năm xuất bản, giá hoặc số lượng không hợp lệ.");

    } catch (IllegalArgumentException ex) {

        Ui.warn(this, ex.getMessage());

    } catch (SQLException ex) {

        if (ex.getErrorCode() == 2627
                || ex.getErrorCode() == 2601) {

            Ui.warn(this, "ISBN bị trùng. Hãy nhập ISBN khác.");

        } else {

            Ui.warn(this, "Lỗi SQL: " + ex.getMessage());
        }

        ex.printStackTrace();
    }
}

    // Ảnh mới chỉ được ghi khi người dùng lưu sách.
    private java.awt.image.BufferedImage pending;
    private final Map<String,ImageIcon> thumbnails = new LinkedHashMap<>();
    private final Set<String> loading = new HashSet<>();
    private int generation;

    private static java.awt.image.BufferedImage readCover(String path) throws java.io.IOException {
        if(path == null || path.isBlank()) return null;
        java.io.File file = new java.io.File(path);
        if(!file.isFile() || file.length()>16L*1024*1024) return null;
        try(var in = javax.imageio.ImageIO.createImageInputStream(file)) {
            if(in==null) return null;
            var readers=javax.imageio.ImageIO.getImageReaders(in);
            if(!readers.hasNext()) return null;
            var reader=readers.next();
            try {
                reader.setInput(in);
                int w=reader.getWidth(0), h=reader.getHeight(0);
                var params=reader.getDefaultReadParam();
                int step=Math.max(1,Math.max(w,h)/1400);
                params.setSourceSubsampling(step,step,0,0);
                return reader.read(0,params);
            } finally { reader.dispose(); }
        }
    }

    private static ImageIcon fit(java.awt.image.BufferedImage img,int w,int h) {
        double ratio=Math.min((double)w/img.getWidth(),(double)h/img.getHeight());
        int x=Math.max(1,(int)(img.getWidth()*ratio));
        int y=Math.max(1,(int)(img.getHeight()*ratio));
        var out=new java.awt.image.BufferedImage(x,y,java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g=out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(img,0,0,x,y,null);
        g.dispose();
        return new ImageIcon(out);
    }

    private void preview(java.awt.image.BufferedImage img,String label) {
        lblAnhBia.setIcon(img==null?null:fit(img,116,156));
        lblAnhBia.setText(img==null?label:"");
        btnXoaAnh.setEnabled(pending!=null || !txtHinh.getText().isBlank());
        txtHinh.setToolTipText(txtHinh.getText());
    }

    private void showCover(String path) {
        pending=null;
        int token=++generation;
        boolean empty=path==null || path.isBlank();
        preview(null,empty?"Chưa có ảnh":"Đang tải…");
        if(empty) return;
        new SwingWorker<java.awt.image.BufferedImage,Void>() {
            protected java.awt.image.BufferedImage doInBackground() throws Exception {
                return readCover(path);
            }
            protected void done() {
                if(token!=generation) return;
                try { preview(get(),"Thiếu ảnh"); }
                catch(Exception e) { preview(null,"Lỗi ảnh"); }
            }
        }.execute();
    }

    private void setupCover() {
        txtHinh.setEditable(false);
        spFields.getVerticalScrollBar().setUnitIncrement(22);
        lblAnhBia.setOpaque(true);
        lblAnhBia.setBackground(new Color(236,242,248));
        lblAnhBia.setForeground(new Color(53,76,104));
        btnChonAnh.setBackground(new Color(36,88,145));
        btnChonAnh.setForeground(Color.WHITE);
        btnChonAnh.setOpaque(true);
        btnXoaAnh.setToolTipText("Bỏ liên kết khi lưu, giữ nguyên tệp ảnh");
        btnXoaAnh.addActionListener(e->{
            txtHinh.setText("");
            showCover("");
        });
        btnChonAnh.addActionListener(e->{
            JFileChooser fc=new JFileChooser();
            fc.setDialogTitle("Chọn ảnh bìa sách");
            fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "Ảnh JPG, PNG, GIF","jpg","jpeg","png","gif"));
            if(fc.showOpenDialog(this)!=JFileChooser.APPROVE_OPTION) return;
            try {
                var img=readCover(fc.getSelectedFile().getPath());
                if(img==null) throw new java.io.IOException();
                generation++;
                pending=img;
                txtHinh.setText("images/"+UUID.randomUUID()+".png");
                preview(img,"");
            } catch(Exception ex) { Ui.warn(this,"Hãy chọn ảnh JPG, PNG hoặc GIF hợp lệ, tối đa 16 MB."); }
        });
    }

    private void saveWithCover(AdminData.Book book,Set<Integer> ids,boolean edit)
            throws SQLException {
        if(pending!=null) {
            try {
                var path=java.nio.file.Path.of(book.image);
                java.nio.file.Files.createDirectories(path.getParent());
                try(var out=java.nio.file.Files.newOutputStream(path,java.nio.file.StandardOpenOption.CREATE_NEW)){
                    if(!javax.imageio.ImageIO.write(pending,"png",out)) throw new java.io.IOException();
                }
                pending=null;
            } catch(java.io.IOException ex) {
                throw new SQLException("Không ghi được ảnh. Hãy chọn lại ảnh và kiểm tra quyền ghi thư mục images.",ex);
            }
        }
        SachDAO.save(book,ids,edit);
    }

    private void coverColumn() {
        tblData.setRowHeight(78);
        var column=tblData.getColumnModel().getColumn(1);
        column.setMinWidth(60);
        column.setMaxWidth(64);
        column.setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t,Object value,boolean sel,
                    boolean focus,int row,int col) {
                super.getTableCellRendererComponent(t,"",sel,focus,row,col);
                setHorizontalAlignment(CENTER);
                int id=((Number)t.getModel().getValueAt(t.convertRowIndexToModel(row),0)).intValue();
                var book=data.books.get(id);
                String path=book==null?"":Objects.toString(book.image,"");
                setIcon(thumbnails.get(path));
                setText(getIcon()==null?"—":"");
                if(!path.isBlank() && !thumbnails.containsKey(path) && loading.add(path)) {
                    new SwingWorker<ImageIcon,Void>() {
                        protected ImageIcon doInBackground() throws Exception {
                            var img=readCover(path);
                            return img==null?null:fit(img,48,68);
                        }
                        protected void done() {
                            loading.remove(path);
                            try { thumbnails.put(path,get()); }
                            catch(Exception e) { thumbnails.put(path,null); }
                            t.repaint();
                        }
                    }.execute();
                }
                return this;
            }
        });
        ((TableRowSorter<?>)tblData.getRowSorter()).setSortable(1,false);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        pnlCover = new javax.swing.JPanel();
        lblAnhBia = new javax.swing.JLabel();
        pnlCoverActions = new javax.swing.JPanel();
        lblCoverTitle = new javax.swing.JLabel();
        btnChonAnh = new javax.swing.JButton();
        btnXoaAnh = new javax.swing.JButton();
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
        rowTheLoai = new javax.swing.JPanel();
        lblTheLoai = new javax.swing.JLabel();
        cboTheLoai = new javax.swing.JComboBox <>();
        rowNXB = new javax.swing.JPanel();
        lblNXB = new javax.swing.JLabel();
        cboNXB = new javax.swing.JComboBox <>();
        rowISBN = new javax.swing.JPanel();
        lblISBN = new javax.swing.JLabel();
        txtISBN = new javax.swing.JTextField();
        rowTacGia = new javax.swing.JPanel();
        lblTacGia = new javax.swing.JLabel();
        txtTacGia = new javax.swing.JTextField();
        rowNam = new javax.swing.JPanel();
        lblNam = new javax.swing.JLabel();
        txtNam = new javax.swing.JTextField();
        rowGia = new javax.swing.JPanel();
        lblGia = new javax.swing.JLabel();
        txtGia = new javax.swing.JTextField();
        rowTon = new javax.swing.JPanel();
        lblTon = new javax.swing.JLabel();
        txtTon = new javax.swing.JTextField();
        rowMoTa = new javax.swing.JPanel();
        lblMoTa = new javax.swing.JLabel();
        spDesc = new javax.swing.JScrollPane();
        txtMoTa = new javax.swing.JTextArea();
        rowHinh = new javax.swing.JPanel();
        lblHinh = new javax.swing.JLabel();
        txtHinh = new javax.swing.JTextField();
        rowTrangThai = new javax.swing.JPanel();
        lblTrangThai = new javax.swing.JLabel();
        cboTrangThai = new javax.swing.JComboBox <>();
        pnlFooter = new javax.swing.JPanel();
        btnDelete = new javax.swing.JButton();
        pnlActions = new javax.swing.JPanel();
        btnAdd = new javax.swing.JButton();
        btnEdit = new javax.swing.JButton();
        btnStop = new javax.swing.JButton();
        btnClear = new javax.swing.JButton();
        this.setBackground(new java.awt.Color(245, 247, 250));
        this.setBorder(javax.swing.BorderFactory.createEmptyBorder(18, 18, 18, 18));
        this.setLayout(new java.awt.BorderLayout(14, 14));
        pnlHeading.setBackground(new java.awt.Color(245, 247, 250));
        pnlHeading.setLayout(new java.awt.BorderLayout(0, 5));
        pnlTitles.setBackground(new java.awt.Color(245, 247, 250));
        pnlTitles.setLayout(new java.awt.GridLayout(2, 1, 0, 0));
        lblTitle.setText("Quản lý sách");
        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 25));
        lblTitle.setForeground(new java.awt.Color(30, 46, 65));
        pnlTitles.add(lblTitle);
        lblSubtitle.setText("Danh mục sách, tồn kho và giá bán");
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
        tblData.setModel(new javax.swing.table.DefaultTableModel(new Object[][]{}, new String[]{"Mã", "Tên sách", "Thể loại", "Giá (đ)", "Tồn", "Trạng thái"}) { public boolean isCellEditable(int r,int c){return false;} });
        tblData.setRowHeight(32);
        tblData.setFont(new java.awt.Font("Segoe UI", 0, 13));
        tblData.setAutoCreateRowSorter(true);
        tblData.setFillsViewportHeight(true);
        spTable.setViewportView(tblData);
        this.add(spTable, java.awt.BorderLayout.CENTER);
        pnlDetail.setBackground(new java.awt.Color(255, 255, 255));
        pnlDetail.setPreferredSize(new java.awt.Dimension(310, 0));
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
        pnlFields.setPreferredSize(new java.awt.Dimension(262, 605));
        pnlFields.setLayout(new java.awt.GridLayout(11, 1, 0, 5));
        rowTen.setBackground(new java.awt.Color(255, 255, 255));
        rowTen.setLayout(new java.awt.BorderLayout(0, 3));
        lblTen.setText("Tên sách");
        lblTen.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblTen.setForeground(new java.awt.Color(96, 112, 130));
        rowTen.add(lblTen, java.awt.BorderLayout.NORTH);
        txtTen.setText("");
        txtTen.setColumns(18);
        txtTen.setFont(new java.awt.Font("Segoe UI", 0, 14));
        rowTen.add(txtTen, java.awt.BorderLayout.CENTER);
        pnlFields.add(rowTen);
        rowTheLoai.setBackground(new java.awt.Color(255, 255, 255));
        rowTheLoai.setLayout(new java.awt.BorderLayout(0, 3));
        lblTheLoai.setText("Thể loại");
        lblTheLoai.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblTheLoai.setForeground(new java.awt.Color(96, 112, 130));
        rowTheLoai.add(lblTheLoai, java.awt.BorderLayout.NORTH);
        cboTheLoai.setFont(new java.awt.Font("Segoe UI", 0, 14));
        cboTheLoai.setModel(new javax.swing.DefaultComboBoxModel<String>(new String[]{}));
        rowTheLoai.add(cboTheLoai, java.awt.BorderLayout.CENTER);
        pnlFields.add(rowTheLoai);
        rowNXB.setBackground(new java.awt.Color(255, 255, 255));
        rowNXB.setLayout(new java.awt.BorderLayout(0, 3));
        lblNXB.setText("Nhà xuất bản");
        lblNXB.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblNXB.setForeground(new java.awt.Color(96, 112, 130));
        rowNXB.add(lblNXB, java.awt.BorderLayout.NORTH);
        cboNXB.setFont(new java.awt.Font("Segoe UI", 0, 14));
        cboNXB.setModel(new javax.swing.DefaultComboBoxModel<String>(new String[]{}));
        rowNXB.add(cboNXB, java.awt.BorderLayout.CENTER);
        pnlFields.add(rowNXB);
        rowISBN.setBackground(new java.awt.Color(255, 255, 255));
        rowISBN.setLayout(new java.awt.BorderLayout(0, 3));
        lblISBN.setText("ISBN");
        lblISBN.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblISBN.setForeground(new java.awt.Color(96, 112, 130));
        rowISBN.add(lblISBN, java.awt.BorderLayout.NORTH);
        txtISBN.setText("");
        txtISBN.setColumns(18);
        txtISBN.setFont(new java.awt.Font("Segoe UI", 0, 14));
        rowISBN.add(txtISBN, java.awt.BorderLayout.CENTER);
        pnlFields.add(rowISBN);
        rowTacGia.setBackground(new java.awt.Color(255, 255, 255));
        rowTacGia.setLayout(new java.awt.BorderLayout(0, 3));
        lblTacGia.setText("Tác giả (cách nhau bằng ;)");
        lblTacGia.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblTacGia.setForeground(new java.awt.Color(96, 112, 130));
        rowTacGia.add(lblTacGia, java.awt.BorderLayout.NORTH);
        txtTacGia.setText("");
        txtTacGia.setColumns(18);
        txtTacGia.setFont(new java.awt.Font("Segoe UI", 0, 14));
        rowTacGia.add(txtTacGia, java.awt.BorderLayout.CENTER);
        pnlFields.add(rowTacGia);
        rowNam.setBackground(new java.awt.Color(255, 255, 255));
        rowNam.setLayout(new java.awt.BorderLayout(0, 3));
        lblNam.setText("Năm xuất bản");
        lblNam.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblNam.setForeground(new java.awt.Color(96, 112, 130));
        rowNam.add(lblNam, java.awt.BorderLayout.NORTH);
        txtNam.setText("");
        txtNam.setColumns(18);
        txtNam.setFont(new java.awt.Font("Segoe UI", 0, 14));
        rowNam.add(txtNam, java.awt.BorderLayout.CENTER);
        pnlFields.add(rowNam);
        rowGia.setBackground(new java.awt.Color(255, 255, 255));
        rowGia.setLayout(new java.awt.BorderLayout(0, 3));
        lblGia.setText("Giá bán (đ)");
        lblGia.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblGia.setForeground(new java.awt.Color(96, 112, 130));
        rowGia.add(lblGia, java.awt.BorderLayout.NORTH);
        txtGia.setText("");
        txtGia.setColumns(18);
        txtGia.setFont(new java.awt.Font("Segoe UI", 0, 14));
        rowGia.add(txtGia, java.awt.BorderLayout.CENTER);
        pnlFields.add(rowGia);
        rowTon.setBackground(new java.awt.Color(255, 255, 255));
        rowTon.setLayout(new java.awt.BorderLayout(0, 3));
        lblTon.setText("Số lượng tồn");
        lblTon.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblTon.setForeground(new java.awt.Color(96, 112, 130));
        rowTon.add(lblTon, java.awt.BorderLayout.NORTH);
        txtTon.setText("");
        txtTon.setColumns(18);
        txtTon.setFont(new java.awt.Font("Segoe UI", 0, 14));
        rowTon.add(txtTon, java.awt.BorderLayout.CENTER);
        pnlFields.add(rowTon);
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
        rowHinh.setBackground(new java.awt.Color(255, 255, 255));
        rowHinh.setLayout(new java.awt.BorderLayout(0, 3));
        lblHinh.setText("Đường dẫn hình ảnh");
        lblHinh.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblHinh.setForeground(new java.awt.Color(96, 112, 130));
        rowHinh.add(lblHinh, java.awt.BorderLayout.NORTH);
        txtHinh.setText("");
        txtHinh.setColumns(18);
        txtHinh.setFont(new java.awt.Font("Segoe UI", 0, 14));
        rowHinh.add(txtHinh, java.awt.BorderLayout.CENTER);
        pnlFields.add(rowHinh);
        rowTrangThai.setBackground(new java.awt.Color(255, 255, 255));
        rowTrangThai.setLayout(new java.awt.BorderLayout(0, 3));
        lblTrangThai.setText("Trạng thái");
        lblTrangThai.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblTrangThai.setForeground(new java.awt.Color(96, 112, 130));
        rowTrangThai.add(lblTrangThai, java.awt.BorderLayout.NORTH);
        cboTrangThai.setFont(new java.awt.Font("Segoe UI", 0, 14));
        cboTrangThai.setModel(new javax.swing.DefaultComboBoxModel<String>(new String[]{"Đang bán", "Ngừng bán"}));
        rowTrangThai.add(cboTrangThai, java.awt.BorderLayout.CENTER);
        pnlFields.add(rowTrangThai);
        pnlFieldsHolder.add(pnlFields, java.awt.BorderLayout.CENTER);
        pnlCover.setPreferredSize(new java.awt.Dimension(262, 168));
        pnlCover.setLayout(new java.awt.BorderLayout(6,0));
        pnlFieldsHolder.add(pnlCover, java.awt.BorderLayout.NORTH);
        lblAnhBia.setText("Chưa có ảnh");
        lblAnhBia.setHorizontalAlignment(0);
        pnlCover.add(lblAnhBia, java.awt.BorderLayout.CENTER);
        pnlCoverActions.setPreferredSize(new java.awt.Dimension(124, 168));
        pnlCoverActions.setLayout(new java.awt.GridLayout(3,1,0,6));
        pnlCover.add(pnlCoverActions, java.awt.BorderLayout.EAST);
        lblCoverTitle.setText("Ảnh bìa");
        lblCoverTitle.setHorizontalAlignment(0);
        pnlCoverActions.add(lblCoverTitle);
        btnChonAnh.setText("Chọn ảnh…");
        pnlCoverActions.add(btnChonAnh);
        btnXoaAnh.setText("Bỏ ảnh");
        pnlCoverActions.add(btnXoaAnh);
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
        btnStop.setText("Ngừng bán");
        btnStop.setFont(new java.awt.Font("Segoe UI", 0, 14));
        btnStop.setForeground(new java.awt.Color(30, 46, 65));
        btnStop.setBackground(new java.awt.Color(237, 242, 249));
        btnStop.setFocusPainted(false);
        btnStop.setOpaque(true);
        btnStop.setBorderPainted(false);
        btnStop.setPreferredSize(new java.awt.Dimension(126, 36));
        pnlActions.add(btnStop);
        btnClear.setText("Nhập mới");
        btnClear.setFont(new java.awt.Font("Segoe UI", 0, 14));
        btnClear.setForeground(new java.awt.Color(30, 46, 65));
        btnClear.setBackground(new java.awt.Color(237, 242, 249));
        btnClear.setFocusPainted(false);
        btnClear.setOpaque(true);
        btnClear.setBorderPainted(false);
        btnClear.setPreferredSize(new java.awt.Dimension(126, 36));
        pnlActions.add(btnClear);
        pnlFooter.setBackground(java.awt.Color.WHITE);
        pnlFooter.setLayout(new java.awt.BorderLayout(0,8));
        pnlFooter.add(pnlActions, java.awt.BorderLayout.CENTER);
        btnDelete.setText("Xóa sách");
        btnDelete.setFont(new java.awt.Font("Segoe UI", 1, 14));
        btnDelete.setForeground(java.awt.Color.WHITE);
        btnDelete.setBackground(new java.awt.Color(180,40,57));
        btnDelete.setPreferredSize(new java.awt.Dimension(126,36));
        btnDelete.setFocusPainted(false);
        btnDelete.setOpaque(true);
        btnDelete.setBorderPainted(false);
        pnlFooter.add(btnDelete, java.awt.BorderLayout.SOUTH);
        pnlDetail.add(pnlFooter, java.awt.BorderLayout.SOUTH);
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
    private javax.swing.JPanel rowTheLoai;
    private javax.swing.JLabel lblTheLoai;
    private javax.swing.JComboBox<String> cboTheLoai;
    private javax.swing.JPanel rowNXB;
    private javax.swing.JLabel lblNXB;
    private javax.swing.JComboBox<String> cboNXB;
    private javax.swing.JPanel rowISBN;
    private javax.swing.JLabel lblISBN;
    private javax.swing.JTextField txtISBN;
    private javax.swing.JPanel rowTacGia;
    private javax.swing.JLabel lblTacGia;
    private javax.swing.JTextField txtTacGia;
    private javax.swing.JPanel rowNam;
    private javax.swing.JLabel lblNam;
    private javax.swing.JTextField txtNam;
    private javax.swing.JPanel rowGia;
    private javax.swing.JLabel lblGia;
    private javax.swing.JTextField txtGia;
    private javax.swing.JPanel rowTon;
    private javax.swing.JLabel lblTon;
    private javax.swing.JTextField txtTon;
    private javax.swing.JPanel rowMoTa;
    private javax.swing.JLabel lblMoTa;
    private javax.swing.JScrollPane spDesc;
    private javax.swing.JTextArea txtMoTa;
    private javax.swing.JPanel rowHinh;
    private javax.swing.JLabel lblHinh;
    private javax.swing.JTextField txtHinh;
    private javax.swing.JPanel rowTrangThai;
    private javax.swing.JLabel lblTrangThai;
    private javax.swing.JComboBox<String> cboTrangThai;
    private javax.swing.JPanel pnlFooter;
    private javax.swing.JButton btnDelete;
    private javax.swing.JPanel pnlActions;
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnEdit;
    private javax.swing.JButton btnStop;
    private javax.swing.JButton btnClear;
    private javax.swing.JPanel pnlCover;
    private javax.swing.JLabel lblAnhBia;
    private javax.swing.JPanel pnlCoverActions;
    private javax.swing.JLabel lblCoverTitle;
    private javax.swing.JButton btnChonAnh;
    private javax.swing.JButton btnXoaAnh;
    // End of variables declaration//GEN-END:variables
}
