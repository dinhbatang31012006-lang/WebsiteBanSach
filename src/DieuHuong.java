import java.awt.Color;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.NumberFormat;
import java.text.Normalizer;
import java.util.*;
import java.util.stream.*;

final class DieuHuong {
    static final Color XANH = new Color(38,67,51), KEM = new Color(248,245,241);
    record Sach(int ma, String ten, String tacGia, String loai, String nxb, double gia, String diem, long daBan, String moTa) {}
    final List<Sach> sach;
    final List<String> theLoai = new ArrayList<>();
    private final Set<Integer> daThich = new HashSet<>();
    Runnable capNhatTrangChu = () -> {};
    final DanhSachSach danhSach;
    DieuHuong() {
        List<Sach> doc = new ArrayList<>();
        try (var stream = DieuHuong.class.getResourceAsStream("/sach.tsv");
             var rows = new BufferedReader(new InputStreamReader(Objects.requireNonNull(stream),StandardCharsets.UTF_8))) {
            for (String row; (row=rows.readLine())!=null; ) {
                String[] col=row.split("\\t",-1);
                if (col.length==1) theLoai.add(col[0]);
                else doc.add(new Sach(Integer.parseInt(col[0]),col[1],col[2],col[3],col[4],
                        col[5].isBlank()?Double.NaN:Double.parseDouble(col[5]),col[6],Long.parseLong(col[7]),col[8]));
            }
        } catch(IOException ex) { throw new UncheckedIOException(ex); }
        sach=doc.stream().sorted(Comparator.comparingLong(Sach::daBan).reversed().thenComparingInt(Sach::ma)).toList();
        danhSach=new DanhSachSach(theLoai);
        danhSach.ketNoi(this);
        datLai();
    }
    List<Sach> banChay(String loai) {
        return sach.stream().filter(s->s.daBan()>0 && (loai==null||loai.equals(s.loai()))).limit(30).toList();
    }
    static String chuanHoa(String text) {
        return Normalizer.normalize(text.toLowerCase(Locale.ROOT),Normalizer.Form.NFD)
            .replaceAll("\\p{M}+","").replace('đ','d').replaceAll("(?U)[\\s–—-]+"," ").trim();
    }
    static boolean khop(Sach s, String tuKhoa) {
        return tuKhoa.isEmpty() || chuanHoa(s.ten()).contains(tuKhoa)
                || chuanHoa(s.tacGia()).contains(tuKhoa) || chuanHoa(s.loai()).contains(tuKhoa);
    }
    void datLai() { danhSach.datLaiBoLoc(false); }
    static void hienTen(javax.swing.JLabel label,String name) {
        label.setToolTipText(name);
        var base=(java.awt.Font)label.getClientProperty("originalFont");
        if(base==null){
            base=label.getFont();
            label.putClientProperty("originalFont",base);
        }
        for(int size=base.getSize();size>=12;size--){
            label.setFont(base.deriveFont((float)size));
            var fm=label.getFontMetrics(label.getFont());
            if(fm.stringWidth(name)<=label.getWidth()-2){
                label.setText(name);
                return;
            }
            int split=-1,best=Integer.MAX_VALUE;
            for(int i=name.indexOf(' ');i>=0;i=name.indexOf(' ',i+1)){
                int width=Math.max(fm.stringWidth(name.substring(0,i)),fm.stringWidth(name.substring(i+1)));
                if(width<best){split=i;best=width;}
            }
            if(split<0 || best>label.getWidth()-2)continue;
            label.setText("<html>"+esc(name.substring(0,split))+"<br>"+esc(name.substring(split+1))+"</html>");
            var dim=label.getPreferredSize();
            if(dim.height<=label.getHeight() && dim.width<=label.getWidth())return;
        }
        label.setText(name);
    }
    private static String esc(String name){
        return name.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");
    }
    boolean yeuThich(int ma) { return daThich.contains(ma); }
    void doiYeuThich(Sach s) {
        if(!daThich.add(s.ma())) daThich.remove(s.ma());
        danhSach.capNhat();
        capNhatTrangChu.run();
    }
    static String tien(double gia) {
        return Double.isNaN(gia)?"":NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN")).format(gia)+" đ";
    }
}
