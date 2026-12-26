import java.awt.*;
import java.text.Collator;
import java.util.*;
import java.util.List;
import javax.swing.*;

public class DanhSachSach extends JPanel {
    private static final Color XANH = new Color(38,67,51), VANG = new Color(255,204,0);
    private static final int SO_SACH = 6;
    private record TheSach(JPanel panel, JLabel loai, JButton tim, JLabel ten, JLabel tacGia,
                           JLabel gia, JLabel diem, JButton xem, JButton mua) {}
    private final List<TheSach> the;
    private final List<JCheckBox> loai;
    private final List<JButton> soTrang;
    private List<DieuHuong.Sach> ketQua = List.of();
    private DieuHuong dh;
    java.util.function.Consumer<DieuHuong.Sach> chiTiet = sach -> ChiTietSach.mo(this, sach);
    private String tuKhoa = "";
    private int trang = 1;
    private JScrollPane khungLoai;
    void datLaiBoLoc(boolean chiYeuThich) {
        tuKhoa="";
        for(JCheckBox b:loai)b.setSelected(false);
        loai0.setSelected(true);
        locGia.setSelectedIndex(0);
        locNXB.setSelectedIndex(0);
        yeuThich.setSelected(chiYeuThich);
        sapXep.setSelectedIndex(0);
        khungLoai.getVerticalScrollBar().setValue(0);
        locSach();
    }

    public DanhSachSach(List<String> categories) {
        initComponents();
        the = List.of(
            new TheSach(pnlSach1, lblLoaiSach1, btnYeuThich1, lblTenSach1, lblTacGia1, lblGia1, lblDanhGia1, btnXem1, btnMua1),
            new TheSach(pnlSach2, lblLoaiSach2, btnYeuThich2, lblTenSach2, lblTacGia2, lblGia2, lblDanhGia2, btnXem2, btnMua2),
            new TheSach(pnlSach3, lblLoaiSach3, btnYeuThich3, lblTenSach3, lblTacGia3, lblGia3, lblDanhGia3, btnXem3, btnMua3),
            new TheSach(pnlSach4, lblLoaiSach4, btnYeuThich4, lblTenSach4, lblTacGia4, lblGia4, lblDanhGia4, btnXem4, btnMua4),
            new TheSach(pnlSach5, lblLoaiSach5, btnYeuThich5, lblTenSach5, lblTacGia5, lblGia5, lblDanhGia5, btnXem5, btnMua5),
            new TheSach(pnlSach6, lblLoaiSach6, btnYeuThich6, lblTenSach6, lblTacGia6, lblGia6, lblDanhGia6, btnXem6, btnMua6));
        loai = new ArrayList<>();
        for (JCheckBox box : List.of(loai0,loai1,loai2,loai3,loai4,loai5,loai6)) boLoc.remove(box);
        JPanel choices = new JPanel(new GridLayout(0,1));
        choices.setBackground(Color.WHITE);
        choices.add(loai0);
        for (String category : categories) {
            JCheckBox box = new JCheckBox(category);
            loai.add(box);
            choices.add(box);
        }
        for(Component item:choices.getComponents()) {
            item.setFont(new Font("SansSerif",Font.PLAIN,14));
            item.setForeground(XANH);
            ((JCheckBox)item).setOpaque(false);
        }
        choices.setPreferredSize(new Dimension(201,25*(categories.size()+1)));
        JScrollPane scroller = new JScrollPane(choices,JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroller.setBorder(BorderFactory.createEmptyBorder());
        scroller.setBounds(16,84,234,175);
        scroller.getVerticalScrollBar().setUnitIncrement(25);
        boLoc.add(scroller); khungLoai=scroller;
        soTrang = List.of(btnTrang1,btnTrang2,btnTrang3);
        setBackground(DieuHuong.KEM);
        trangTri(this);
        tieuDe.setFont(new Font("SansSerif",1,30));
        lblLoc.setFont(new Font("SansSerif",1,20));
        trong.setVisible(false);
        for(String s : new String[]{"Tất cả mức giá","Dưới 50.000 đ","50.000 – 100.000 đ","100.000 – 200.000 đ","Trên 200.000 đ"}) locGia.addItem(s);
        for(String s : new String[]{"Mặc định","Giá thấp đến cao","Giá cao đến thấp","Tên sách A – Z","Tên sách Z – A","Sách bán chạy"}) sapXep.addItem(s);
        locNXB.addItem("Tất cả nhà xuất bản");
        loai0.setSelected(true);
    }

    private void trangTri(JPanel p) {
        for(Component c : p.getComponents()){
            c.setForeground(DieuHuong.XANH);
            c.setFont(new Font("SansSerif",Font.PLAIN,14));
            if(c instanceof JPanel panel){
                panel.setBackground(Color.WHITE);
                panel.setBorder(BorderFactory.createLineBorder(new Color(227,223,214)));
                trangTri(panel);
            } else if(c instanceof JButton b){
                nut(b,Color.WHITE,XANH);
            } else if(c instanceof JCheckBox box) box.setOpaque(false);
            else if(c instanceof JLabel && p==boLoc)c.setFont(c.getFont().deriveFont(Font.BOLD));
        }
        nut(apDung,XANH,Color.WHITE);
    }

    private void nut(JButton b,Color nen,Color chu){
        b.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        b.setBorder(BorderFactory.createLineBorder(new Color(216,221,213)));
        b.setBackground(nen);
        b.setForeground(chu);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setFont(new Font("SansSerif",1,14));
    }

    void ketNoi(DieuHuong dieuHuong){
        dh=dieuHuong;
        dh.sach.stream().map(DieuHuong.Sach::nxb).filter(s->!s.isBlank()).distinct().sorted().forEach(locNXB::addItem);
        locNXB.setEnabled(locNXB.getItemCount()>1);
        loai0.addActionListener(e->{
            loai0.setSelected(true);
            loai.forEach(b->b.setSelected(false));
        });
        for(JCheckBox box:loai) box.addActionListener(e->loai0.setSelected(loai.stream().noneMatch(JCheckBox::isSelected)));
        apDung.addActionListener(e->locSach());
        tatCa.addActionListener(e->dh.datLai());
        sapXep.addActionListener(e->locSach());
        yeuThich.addActionListener(e->locSach());
        btnTruoc.addActionListener(e->hienTrang(trang-1));
        btnSau.addActionListener(e->hienTrang(trang+1));
        for(JButton b:soTrang)b.addActionListener(e->hienTrang(Integer.parseInt(b.getText())));
        for(int i=0;i<the.size();i++){
            TheSach t=the.get(i);
            int viTri=i;
            JButton tim=t.tim;
            JButton xem=t.xem;
            JButton mua=t.mua;
            nut(mua,XANH,Color.WHITE);
            nut(tim,Color.WHITE,XANH);
            tim.setBorderPainted(false);
            tim.setFont(new Font("Dialog",0,24));
            tim.setToolTipText("Yêu thích");
            tim.addActionListener(e->dh.doiYeuThich(sachTai(viTri)));
            xem.addActionListener(e->chiTiet.accept(sachTai(viTri)));
            JLabel ten=t.ten;
            ten.setFont(new Font("SansSerif",1,17)); ten.setBounds(18,42,256,46); t.tacGia.setBounds(18,90,256,24);
            ten.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            ten.addMouseListener(new java.awt.event.MouseAdapter(){
                public void mouseClicked(java.awt.event.MouseEvent e){xem.doClick();}
            });
            t.loai.setForeground(new Color(76,111,88));
            t.tacGia.setForeground(new Color(91,96,93));
            t.gia.setFont(new Font("SansSerif",1,18));
            JLabel diem=t.diem;
            diem.setHorizontalAlignment(SwingConstants.RIGHT);
            diem.setForeground(new Color(147,97,8));
            diem.setFont(new Font("Dialog",1,12)); diem.setBounds(139,121,135,35);
        }
    }

    private DieuHuong.Sach sachTai(int i){return ketQua.get((trang-1)*SO_SACH+i);}

    void tim(String q){
        tuKhoa=DieuHuong.chuanHoa(q);
        locSach();
    }

    private boolean dungGia(double gia){
        return switch(locGia.getSelectedIndex()){
            case 1 -> gia<50000;
            case 2 -> gia>=50000 && gia<100000;
            case 3 -> gia>=100000 && gia<=200000;
            case 4 -> gia>200000;
            default -> true;
        };
    }

    void capNhat(){
        locSach(trang);
    }

    private void locSach(){locSach(1);}

    private void locSach(int so){
        var theoTen=Comparator.comparing(DieuHuong.Sach::ten,Collator.getInstance(Locale.forLanguageTag("vi-VN")));
        var theoGia=Comparator.comparingDouble(DieuHuong.Sach::gia);
        Comparator<DieuHuong.Sach> thuTu=switch(sapXep.getSelectedIndex()){
            case 1 -> theoGia;
            case 2 -> theoGia.reversed();
            case 3 -> theoTen;
            case 4 -> theoTen.reversed();
            case 5 -> (a,b)->0; // Nguồn đã sắp theo số lượng bán giảm dần.
            default -> Comparator.comparingInt(DieuHuong.Sach::ma);
        };
        ketQua=dh.sach.stream()
            .filter(s->DieuHuong.khop(s,tuKhoa))
            .filter(s->loai0.isSelected()||loai.stream().anyMatch(b->b.isSelected()&&b.getText().equalsIgnoreCase(s.loai())))
            .filter(s->dungGia(s.gia()))
            .filter(s->locNXB.getSelectedIndex()==0||s.nxb().equals(locNXB.getSelectedItem()))
            .filter(s->!yeuThich.isSelected()||dh.yeuThich(s.ma()))
            .sorted(thuTu).toList();
        hienTrang(so);
    }

    private void hienTrang(int so){
        int n=ketQua.size(), tong=Math.max(1,(n+SO_SACH-1)/SO_SACH);
        trang=Math.max(1,Math.min(so,tong));
        int dau=(trang-1)*SO_SACH;
        lblSoSanPham.setText(n==0?"0 sách":(dau+1)+" – "+Math.min(n,dau+SO_SACH)+" trên "+n+" sách");
        trong.setText("Không tìm thấy sách phù hợp.");
        trong.setVisible(n==0);
        for(int i=0;i<the.size();i++){
            TheSach t=the.get(i);
            JPanel p=t.panel;
            p.setVisible(dau+i<n);
            if(dau+i>=n)continue;
            var s=sachTai(i);
            p.putClientProperty("MaSach",s.ma());
            t.loai.setText(s.loai());
            boolean favorite=dh.yeuThich(s.ma());
            t.tim.setText(favorite?"♥":"♡");
            t.tim.setSelected(favorite);
            t.tim.setForeground(favorite?new Color(0xb22e46):XANH);
            t.tim.getAccessibleContext().setAccessibleName("Yêu thích, "+s.ten());
            DieuHuong.hienTen(t.ten,s.ten());
            t.ten.setToolTipText(s.ten());
            t.tacGia.setText(s.tacGia());
            t.gia.setText(DieuHuong.tien(s.gia()));
            t.diem.setText(s.diem().contains("/")?"★ "+s.diem():"Chưa đánh giá");
        }
        btnTruoc.setEnabled(trang>1);
        btnSau.setEnabled(trang<tong);
        int start=Math.max(1,Math.min(trang-1,tong-2));
        for(int i=0;i<3;i++){
            JButton b=soTrang.get(i);
            b.setText(""+(start+i));
            b.setVisible(start+i<=tong);
            b.setBackground(start+i==trang?VANG:Color.WHITE);
        }
        btnSau.setLocation(639+54*(1+Math.min(tong,3)),572);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        tieuDe = new javax.swing.JLabel();
        lblSoSanPham = new javax.swing.JLabel();
        yeuThich = new javax.swing.JCheckBox();
        sapXep = new javax.swing.JComboBox();
        boLoc = new javax.swing.JPanel();
        lblLoc = new javax.swing.JLabel();
        lblLoai = new javax.swing.JLabel();
        loai0 = new javax.swing.JCheckBox();
        loai1 = new javax.swing.JCheckBox();
        loai2 = new javax.swing.JCheckBox();
        loai3 = new javax.swing.JCheckBox();
        loai4 = new javax.swing.JCheckBox();
        loai5 = new javax.swing.JCheckBox();
        loai6 = new javax.swing.JCheckBox();
        lblGia = new javax.swing.JLabel();
        locGia = new javax.swing.JComboBox();
        lblNXB = new javax.swing.JLabel();
        locNXB = new javax.swing.JComboBox();
        apDung = new javax.swing.JButton();
        tatCa = new javax.swing.JButton();
        pnlSach1 = new javax.swing.JPanel();
        lblLoaiSach1 = new javax.swing.JLabel();
        btnYeuThich1 = new javax.swing.JButton();
        lblTenSach1 = new javax.swing.JLabel();
        lblTacGia1 = new javax.swing.JLabel();
        lblGia1 = new javax.swing.JLabel();
        lblDanhGia1 = new javax.swing.JLabel();
        btnXem1 = new javax.swing.JButton();
        btnMua1 = new javax.swing.JButton();
        pnlSach2 = new javax.swing.JPanel();
        lblLoaiSach2 = new javax.swing.JLabel();
        btnYeuThich2 = new javax.swing.JButton();
        lblTenSach2 = new javax.swing.JLabel();
        lblTacGia2 = new javax.swing.JLabel();
        lblGia2 = new javax.swing.JLabel();
        lblDanhGia2 = new javax.swing.JLabel();
        btnXem2 = new javax.swing.JButton();
        btnMua2 = new javax.swing.JButton();
        pnlSach3 = new javax.swing.JPanel();
        lblLoaiSach3 = new javax.swing.JLabel();
        btnYeuThich3 = new javax.swing.JButton();
        lblTenSach3 = new javax.swing.JLabel();
        lblTacGia3 = new javax.swing.JLabel();
        lblGia3 = new javax.swing.JLabel();
        lblDanhGia3 = new javax.swing.JLabel();
        btnXem3 = new javax.swing.JButton();
        btnMua3 = new javax.swing.JButton();
        pnlSach4 = new javax.swing.JPanel();
        lblLoaiSach4 = new javax.swing.JLabel();
        btnYeuThich4 = new javax.swing.JButton();
        lblTenSach4 = new javax.swing.JLabel();
        lblTacGia4 = new javax.swing.JLabel();
        lblGia4 = new javax.swing.JLabel();
        lblDanhGia4 = new javax.swing.JLabel();
        btnXem4 = new javax.swing.JButton();
        btnMua4 = new javax.swing.JButton();
        pnlSach5 = new javax.swing.JPanel();
        lblLoaiSach5 = new javax.swing.JLabel();
        btnYeuThich5 = new javax.swing.JButton();
        lblTenSach5 = new javax.swing.JLabel();
        lblTacGia5 = new javax.swing.JLabel();
        lblGia5 = new javax.swing.JLabel();
        lblDanhGia5 = new javax.swing.JLabel();
        btnXem5 = new javax.swing.JButton();
        btnMua5 = new javax.swing.JButton();
        pnlSach6 = new javax.swing.JPanel();
        lblLoaiSach6 = new javax.swing.JLabel();
        btnYeuThich6 = new javax.swing.JButton();
        lblTenSach6 = new javax.swing.JLabel();
        lblTacGia6 = new javax.swing.JLabel();
        lblGia6 = new javax.swing.JLabel();
        lblDanhGia6 = new javax.swing.JLabel();
        btnXem6 = new javax.swing.JButton();
        btnMua6 = new javax.swing.JButton();
        trong = new javax.swing.JLabel();
        btnTruoc = new javax.swing.JButton();
        btnTrang1 = new javax.swing.JButton();
        btnTrang2 = new javax.swing.JButton();
        btnTrang3 = new javax.swing.JButton();
        btnSau = new javax.swing.JButton();

        setPreferredSize(new java.awt.Dimension(1250, 650));
        setLayout(null);

        tieuDe.setText("Danh sách sách");
        add(tieuDe);
        tieuDe.setBounds(26, 14, 295, 54);

        lblSoSanPham.setText("Tất cả sách");
        add(lblSoSanPham);
        lblSoSanPham.setBounds(340, 20, 420, 43);

        yeuThich.setText("Yêu thích");
        add(yeuThich);
        yeuThich.setBounds(842, 22, 134, 38);
        add(sapXep);
        sapXep.setBounds(976, 22, 248, 38);

        boLoc.setLayout(null);

        lblLoc.setText("Bộ lọc sách");
        boLoc.add(lblLoc);
        lblLoc.setBounds(20, 10, 225, 36);

        lblLoai.setText("Thể loại");
        boLoc.add(lblLoai);
        lblLoai.setBounds(20, 57, 225, 24);

        loai0.setText("Tất cả");
        boLoc.add(loai0);
        loai0.setBounds(16, 84, 225, 25);

        loai1.setText("Văn học");
        boLoc.add(loai1);
        loai1.setBounds(16, 109, 225, 25);

        loai2.setText("Kinh tế");
        boLoc.add(loai2);
        loai2.setBounds(16, 134, 225, 25);

        loai3.setText("Công nghệ");
        boLoc.add(loai3);
        loai3.setBounds(16, 159, 225, 25);

        loai4.setText("Kỹ năng sống");
        boLoc.add(loai4);
        loai4.setBounds(16, 184, 225, 25);

        loai5.setText("Thiếu nhi");
        boLoc.add(loai5);
        loai5.setBounds(16, 209, 225, 25);

        loai6.setText("Lịch sử");
        boLoc.add(loai6);
        loai6.setBounds(16, 234, 225, 25);

        lblGia.setText("Khoảng giá");
        boLoc.add(lblGia);
        lblGia.setBounds(20, 270, 225, 24);
        boLoc.add(locGia);
        locGia.setBounds(18, 296, 232, 36);

        lblNXB.setText("Nhà xuất bản");
        boLoc.add(lblNXB);
        lblNXB.setBounds(20, 347, 225, 24);
        boLoc.add(locNXB);
        locNXB.setBounds(18, 373, 232, 36);

        apDung.setText("Áp dụng bộ lọc");
        boLoc.add(apDung);
        apDung.setBounds(18, 429, 232, 39);

        tatCa.setText("Đặt lại bộ lọc");
        boLoc.add(tatCa);
        tatCa.setBounds(18, 476, 232, 37);

        add(boLoc);
        boLoc.setBounds(26, 85, 268, 533);

        pnlSach1.setLayout(null);

        lblLoaiSach1.setText("Thể loại");
        pnlSach1.add(lblLoaiSach1);
        lblLoaiSach1.setBounds(18, 12, 195, 26);

        btnYeuThich1.setText("♡");
        pnlSach1.add(btnYeuThich1);
        btnYeuThich1.setBounds(230, 9, 46, 36);

        lblTenSach1.setText("Tên sách");
        pnlSach1.add(lblTenSach1);
        lblTenSach1.setBounds(18, 47, 256, 32);

        lblTacGia1.setText("Tác giả");
        pnlSach1.add(lblTacGia1);
        lblTacGia1.setBounds(18, 80, 256, 24);

        lblGia1.setText("Giá bán");
        pnlSach1.add(lblGia1);
        lblGia1.setBounds(18, 121, 143, 35);

        lblDanhGia1.setText("Đánh giá");
        pnlSach1.add(lblDanhGia1);
        lblDanhGia1.setBounds(154, 121, 120, 35);

        btnXem1.setText("Chi tiết");
        pnlSach1.add(btnXem1);
        btnXem1.setBounds(16, 171, 99, 37);

        btnMua1.setText("Thêm vào giỏ");
        pnlSach1.add(btnMua1);
        btnMua1.setBounds(122, 171, 154, 37);

        add(pnlSach1);
        pnlSach1.setBounds(316, 85, 292, 225);

        pnlSach2.setLayout(null);

        lblLoaiSach2.setText("Thể loại");
        pnlSach2.add(lblLoaiSach2);
        lblLoaiSach2.setBounds(18, 12, 195, 26);

        btnYeuThich2.setText("♡");
        pnlSach2.add(btnYeuThich2);
        btnYeuThich2.setBounds(230, 9, 46, 36);

        lblTenSach2.setText("Tên sách");
        pnlSach2.add(lblTenSach2);
        lblTenSach2.setBounds(18, 47, 256, 32);

        lblTacGia2.setText("Tác giả");
        pnlSach2.add(lblTacGia2);
        lblTacGia2.setBounds(18, 80, 256, 24);

        lblGia2.setText("Giá bán");
        pnlSach2.add(lblGia2);
        lblGia2.setBounds(18, 121, 143, 35);

        lblDanhGia2.setText("Đánh giá");
        pnlSach2.add(lblDanhGia2);
        lblDanhGia2.setBounds(154, 121, 120, 35);

        btnXem2.setText("Chi tiết");
        pnlSach2.add(btnXem2);
        btnXem2.setBounds(16, 171, 99, 37);

        btnMua2.setText("Thêm vào giỏ");
        pnlSach2.add(btnMua2);
        btnMua2.setBounds(122, 171, 154, 37);

        add(pnlSach2);
        pnlSach2.setBounds(624, 85, 292, 225);

        pnlSach3.setLayout(null);

        lblLoaiSach3.setText("Thể loại");
        pnlSach3.add(lblLoaiSach3);
        lblLoaiSach3.setBounds(18, 12, 195, 26);

        btnYeuThich3.setText("♡");
        pnlSach3.add(btnYeuThich3);
        btnYeuThich3.setBounds(230, 9, 46, 36);

        lblTenSach3.setText("Tên sách");
        pnlSach3.add(lblTenSach3);
        lblTenSach3.setBounds(18, 47, 256, 32);

        lblTacGia3.setText("Tác giả");
        pnlSach3.add(lblTacGia3);
        lblTacGia3.setBounds(18, 80, 256, 24);

        lblGia3.setText("Giá bán");
        pnlSach3.add(lblGia3);
        lblGia3.setBounds(18, 121, 143, 35);

        lblDanhGia3.setText("Đánh giá");
        pnlSach3.add(lblDanhGia3);
        lblDanhGia3.setBounds(154, 121, 120, 35);

        btnXem3.setText("Chi tiết");
        pnlSach3.add(btnXem3);
        btnXem3.setBounds(16, 171, 99, 37);

        btnMua3.setText("Thêm vào giỏ");
        pnlSach3.add(btnMua3);
        btnMua3.setBounds(122, 171, 154, 37);

        add(pnlSach3);
        pnlSach3.setBounds(932, 85, 292, 225);

        pnlSach4.setLayout(null);

        lblLoaiSach4.setText("Thể loại");
        pnlSach4.add(lblLoaiSach4);
        lblLoaiSach4.setBounds(18, 12, 195, 26);

        btnYeuThich4.setText("♡");
        pnlSach4.add(btnYeuThich4);
        btnYeuThich4.setBounds(230, 9, 46, 36);

        lblTenSach4.setText("Tên sách");
        pnlSach4.add(lblTenSach4);
        lblTenSach4.setBounds(18, 47, 256, 32);

        lblTacGia4.setText("Tác giả");
        pnlSach4.add(lblTacGia4);
        lblTacGia4.setBounds(18, 80, 256, 24);

        lblGia4.setText("Giá bán");
        pnlSach4.add(lblGia4);
        lblGia4.setBounds(18, 121, 143, 35);

        lblDanhGia4.setText("Đánh giá");
        pnlSach4.add(lblDanhGia4);
        lblDanhGia4.setBounds(154, 121, 120, 35);

        btnXem4.setText("Chi tiết");
        pnlSach4.add(btnXem4);
        btnXem4.setBounds(16, 171, 99, 37);

        btnMua4.setText("Thêm vào giỏ");
        pnlSach4.add(btnMua4);
        btnMua4.setBounds(122, 171, 154, 37);

        add(pnlSach4);
        pnlSach4.setBounds(316, 326, 292, 225);

        pnlSach5.setLayout(null);

        lblLoaiSach5.setText("Thể loại");
        pnlSach5.add(lblLoaiSach5);
        lblLoaiSach5.setBounds(18, 12, 195, 26);

        btnYeuThich5.setText("♡");
        pnlSach5.add(btnYeuThich5);
        btnYeuThich5.setBounds(230, 9, 46, 36);

        lblTenSach5.setText("Tên sách");
        pnlSach5.add(lblTenSach5);
        lblTenSach5.setBounds(18, 47, 256, 32);

        lblTacGia5.setText("Tác giả");
        pnlSach5.add(lblTacGia5);
        lblTacGia5.setBounds(18, 80, 256, 24);

        lblGia5.setText("Giá bán");
        pnlSach5.add(lblGia5);
        lblGia5.setBounds(18, 121, 143, 35);

        lblDanhGia5.setText("Đánh giá");
        pnlSach5.add(lblDanhGia5);
        lblDanhGia5.setBounds(154, 121, 120, 35);

        btnXem5.setText("Chi tiết");
        pnlSach5.add(btnXem5);
        btnXem5.setBounds(16, 171, 99, 37);

        btnMua5.setText("Thêm vào giỏ");
        pnlSach5.add(btnMua5);
        btnMua5.setBounds(122, 171, 154, 37);

        add(pnlSach5);
        pnlSach5.setBounds(624, 326, 292, 225);

        pnlSach6.setLayout(null);

        lblLoaiSach6.setText("Thể loại");
        pnlSach6.add(lblLoaiSach6);
        lblLoaiSach6.setBounds(18, 12, 195, 26);

        btnYeuThich6.setText("♡");
        pnlSach6.add(btnYeuThich6);
        btnYeuThich6.setBounds(230, 9, 46, 36);

        lblTenSach6.setText("Tên sách");
        pnlSach6.add(lblTenSach6);
        lblTenSach6.setBounds(18, 47, 256, 32);

        lblTacGia6.setText("Tác giả");
        pnlSach6.add(lblTacGia6);
        lblTacGia6.setBounds(18, 80, 256, 24);

        lblGia6.setText("Giá bán");
        pnlSach6.add(lblGia6);
        lblGia6.setBounds(18, 121, 143, 35);

        lblDanhGia6.setText("Đánh giá");
        pnlSach6.add(lblDanhGia6);
        lblDanhGia6.setBounds(154, 121, 120, 35);

        btnXem6.setText("Chi tiết");
        pnlSach6.add(btnXem6);
        btnXem6.setBounds(16, 171, 99, 37);

        btnMua6.setText("Thêm vào giỏ");
        pnlSach6.add(btnMua6);
        btnMua6.setBounds(122, 171, 154, 37);

        add(pnlSach6);
        pnlSach6.setBounds(932, 326, 292, 225);

        trong.setText("Không tìm thấy sách phù hợp.");
        add(trong);
        trong.setBounds(505, 240, 650, 56);

        btnTruoc.setText("‹");
        add(btnTruoc);
        btnTruoc.setBounds(639, 572, 48, 39);

        btnTrang1.setText("1");
        add(btnTrang1);
        btnTrang1.setBounds(693, 572, 48, 39);

        btnTrang2.setText("2");
        add(btnTrang2);
        btnTrang2.setBounds(747, 572, 48, 39);

        btnTrang3.setText("3");
        add(btnTrang3);
        btnTrang3.setBounds(801, 572, 48, 39);

        btnSau.setText("›");
        add(btnSau);
        btnSau.setBounds(855, 572, 48, 39);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    javax.swing.JButton apDung;
    javax.swing.JPanel boLoc;
    javax.swing.JButton btnMua1;
    javax.swing.JButton btnMua2;
    javax.swing.JButton btnMua3;
    javax.swing.JButton btnMua4;
    javax.swing.JButton btnMua5;
    javax.swing.JButton btnMua6;
    javax.swing.JButton btnSau;
    javax.swing.JButton btnTrang1;
    javax.swing.JButton btnTrang2;
    javax.swing.JButton btnTrang3;
    javax.swing.JButton btnTruoc;
    javax.swing.JButton btnXem1;
    javax.swing.JButton btnXem2;
    javax.swing.JButton btnXem3;
    javax.swing.JButton btnXem4;
    javax.swing.JButton btnXem5;
    javax.swing.JButton btnXem6;
    javax.swing.JButton btnYeuThich1;
    javax.swing.JButton btnYeuThich2;
    javax.swing.JButton btnYeuThich3;
    javax.swing.JButton btnYeuThich4;
    javax.swing.JButton btnYeuThich5;
    javax.swing.JButton btnYeuThich6;
    javax.swing.JLabel lblDanhGia1;
    javax.swing.JLabel lblDanhGia2;
    javax.swing.JLabel lblDanhGia3;
    javax.swing.JLabel lblDanhGia4;
    javax.swing.JLabel lblDanhGia5;
    javax.swing.JLabel lblDanhGia6;
    javax.swing.JLabel lblGia;
    javax.swing.JLabel lblGia1;
    javax.swing.JLabel lblGia2;
    javax.swing.JLabel lblGia3;
    javax.swing.JLabel lblGia4;
    javax.swing.JLabel lblGia5;
    javax.swing.JLabel lblGia6;
    javax.swing.JLabel lblLoai;
    javax.swing.JLabel lblLoaiSach1;
    javax.swing.JLabel lblLoaiSach2;
    javax.swing.JLabel lblLoaiSach3;
    javax.swing.JLabel lblLoaiSach4;
    javax.swing.JLabel lblLoaiSach5;
    javax.swing.JLabel lblLoaiSach6;
    javax.swing.JLabel lblLoc;
    javax.swing.JLabel lblNXB;
    javax.swing.JLabel lblSoSanPham;
    javax.swing.JLabel lblTacGia1;
    javax.swing.JLabel lblTacGia2;
    javax.swing.JLabel lblTacGia3;
    javax.swing.JLabel lblTacGia4;
    javax.swing.JLabel lblTacGia5;
    javax.swing.JLabel lblTacGia6;
    javax.swing.JLabel lblTenSach1;
    javax.swing.JLabel lblTenSach2;
    javax.swing.JLabel lblTenSach3;
    javax.swing.JLabel lblTenSach4;
    javax.swing.JLabel lblTenSach5;
    javax.swing.JLabel lblTenSach6;
    javax.swing.JCheckBox loai0;
    javax.swing.JCheckBox loai1;
    javax.swing.JCheckBox loai2;
    javax.swing.JCheckBox loai3;
    javax.swing.JCheckBox loai4;
    javax.swing.JCheckBox loai5;
    javax.swing.JCheckBox loai6;
    javax.swing.JComboBox locGia;
    javax.swing.JComboBox locNXB;
    javax.swing.JPanel pnlSach1;
    javax.swing.JPanel pnlSach2;
    javax.swing.JPanel pnlSach3;
    javax.swing.JPanel pnlSach4;
    javax.swing.JPanel pnlSach5;
    javax.swing.JPanel pnlSach6;
    javax.swing.JComboBox sapXep;
    javax.swing.JButton tatCa;
    javax.swing.JLabel tieuDe;
    javax.swing.JLabel trong;
    javax.swing.JCheckBox yeuThich;
    // End of variables declaration//GEN-END:variables
}
