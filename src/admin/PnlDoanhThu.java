package admin;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.time.format.DateTimeFormatter;
import java.math.*;
import java.util.*;
import java.util.List;

public class PnlDoanhThu extends javax.swing.JPanel implements Reloadable {
    private final AdminData data;
    private final TrendChart trendChart = new TrendChart();
    private final PaymentChart paymentChart = new PaymentChart();
    private boolean adjusting;
    private static final Color INK=new Color(30,46,65), MUTED=new Color(96,112,130), BLUE=new Color(39,91,160);
    private static final Font SMALL=new Font("Segoe UI",Font.PLAIN,11);
    public PnlDoanhThu(){this(new AdminData());}
    public PnlDoanhThu(AdminData data){
        this.data=data;initComponents();Ui.stylePage(this);Ui.table(tblRevenue);tblRevenue.setRowHeight(27);
        pnlTrendChart.removeAll();pnlTrendChart.add(trendChart,BorderLayout.CENTER);
        pnlPaymentChart.removeAll();pnlPaymentChart.add(paymentChart,BorderLayout.CENTER);
        cboRange.addActionListener(e->{if(!adjusting)applyPreset();});
        cboGroup.addActionListener(e->{if(!adjusting)reload();});
        lblRevenueLabel.setIcon(new RevenueIcon(0));lblCountLabel.setIcon(new RevenueIcon(1));
        lblSoldLabel.setIcon(new RevenueIcon(2));lblAverageLabel.setIcon(new RevenueIcon(3));
        btnFilter.addActionListener(e->customFilter());
        txtFrom.addActionListener(e->customFilter());txtTo.addActionListener(e->customFilter());
        applyPreset();
    }
    private void customFilter(){
        LocalDate today=LocalDate.now();int selected=cboRange.getSelectedIndex();
        boolean same=selected==0&&txtFrom.getText().trim().equals(today.minusDays(6).toString())&&txtTo.getText().trim().equals(today.toString())
            ||selected==1&&txtFrom.getText().trim().equals(today.minusDays(29).toString())&&txtTo.getText().trim().equals(today.toString())
            ||selected==2&&txtFrom.getText().isBlank()&&txtTo.getText().isBlank();
        if(!same){adjusting=true;cboRange.setSelectedIndex(3);adjusting=false;}reload();
    }
    private void applyPreset(){
        LocalDate today=LocalDate.now();
        switch(cboRange.getSelectedIndex()){
            case 0:txtFrom.setText(today.minusDays(6).toString());txtTo.setText(today.toString());break;
            case 1:txtFrom.setText(today.minusDays(29).toString());txtTo.setText(today.toString());break;
            case 2:txtFrom.setText("");txtTo.setText("");break;
            default:return;
        }
        reload();
    }
    private static class PeriodStats {
        long orders,quantity;BigDecimal amount=BigDecimal.ZERO;
        void add(AdminData.Order o,long sold){orders++;quantity+=sold;amount=amount.add(o.total);}
        BigDecimal average(){return orders==0?BigDecimal.ZERO:amount.divide(BigDecimal.valueOf(orders),0,RoundingMode.HALF_UP);}
    }
    public void reload(){
        try {

    SachDAO.load(data);

    QuanLyDAO.load(data);

} catch (java.sql.SQLException ex) {

    Ui.warn(this,
            "Lỗi tải dữ liệu doanh thu: " + ex.getMessage());

    ex.printStackTrace();

    return;
}
        LocalDate from,to;
        try{
            from=txtFrom.getText().isBlank()?null:LocalDate.parse(txtFrom.getText().trim());
            to=txtTo.getText().isBlank()?null:LocalDate.parse(txtTo.getText().trim());
            if(from!=null&&to!=null&&from.isAfter(to))throw new IllegalArgumentException();
        } catch(Exception e){Ui.warn(this,"Nhập ngày theo dạng yyyy-MM-dd. Từ ngày không được sau Đến ngày.");return;}
        List<AdminData.Order> orders=data.completed(from,to);
        Map<Integer,Long> quantity=new HashMap<>();
        for(var l:data.orderLines)quantity.merge(l.order(),(long)l.quantity(),Long::sum);
        PeriodStats totals=new PeriodStats();
        Map<String,BigDecimal> payments=new TreeMap<>();
        for(var o:orders){
            totals.add(o,quantity.getOrDefault(o.id,0L));
            String payment=o.payment==null||o.payment.isBlank()?"Chưa xác định":o.payment;
            payments.merge(payment,o.total,BigDecimal::add);
        }
        lblRevenue.setText(Ui.money(totals.amount)+" đ");lblCount.setText(""+totals.orders);
        lblSold.setText(""+totals.quantity);lblAverage.setText(Ui.money(totals.average())+" đ");
        lblCountNote.setText(orders.stream().map(o->o.date).distinct().count()+" ngày phát sinh đơn");
        boolean monthly=cboGroup.getSelectedIndex()==1;
        LocalDate start=from!=null?from:orders.stream().map(o->o.date).min(LocalDate::compareTo).orElse(null);
        LocalDate end=to!=null?to:orders.stream().map(o->o.date).max(LocalDate::compareTo).orElse(null);
        boolean automatic=false;
        if(start!=null&&end!=null&&!start.isAfter(end)&&ChronoUnit.DAYS.between(start,end)>90&&!monthly){
            monthly=true;automatic=true;adjusting=true;cboGroup.setSelectedIndex(1);adjusting=false;
        }
        TreeMap<LocalDate,PeriodStats> groups=new TreeMap<>();boolean tooWide=false;
        // Cac ngay/thang khong phat sinh van hien thi 0 khi khoang loc huu han.
        if(start!=null&&end!=null&&!start.isAfter(end)){
            LocalDate cursor=monthly?start.withDayOfMonth(1):start;
            LocalDate last=monthly?end.withDayOfMonth(1):end;
            long steps=monthly?ChronoUnit.MONTHS.between(cursor,last):ChronoUnit.DAYS.between(cursor,last);
            if(steps<=240){
                while(!cursor.isAfter(last)){
                    groups.put(cursor,new PeriodStats());
                    if(cursor.equals(last))break;
                    cursor=monthly?cursor.plusMonths(1):cursor.plusDays(1);
                }
            }else tooWide=true;
        }
        for(var o:orders){LocalDate key=monthly?o.date.withDayOfMonth(1):o.date;
            groups.computeIfAbsent(key,k->new PeriodStats()).add(o,quantity.getOrDefault(o.id,0L));
        }
        DateTimeFormatter tf=DateTimeFormatter.ofPattern(monthly?"yyyy-MM":"yyyy-MM-dd");
        DateTimeFormatter cf=DateTimeFormatter.ofPattern(monthly?"MM/yyyy":"dd/MM");
        List<String> chartLabels=new ArrayList<>();List<BigDecimal> chartValues=new ArrayList<>();
        List<Object[]> rows=new ArrayList<>();
        for(var entry:groups.entrySet()){
            var k=entry.getKey();var st=entry.getValue();
            rows.add(new Object[]{k.format(tf),st.orders,st.quantity,st.amount,st.average()});
            chartLabels.add(k.format(cf));chartValues.add(st.amount);
        }
        Ui.rows(tblRevenue,new String[]{monthly?"Tháng đặt":"Ngày đặt","Đơn hoàn thành","Sách đã bán","Doanh thu (đ)","TB/đơn (đ)"},rows.toArray(Object[][]::new));
        lblpnlDetail.setText(monthly?"Chi tiết doanh thu theo tháng":"Chi tiết doanh thu theo ngày");
        trendChart.load(tooWide?List.of():chartLabels,tooWide?List.of():chartValues);
        trendChart.emptyMessage=tooWide?"Khoảng thời gian quá rộng. Hãy thu hẹp để xem biểu đồ.":"Không có dữ liệu trong khoảng đã chọn.";
        lblTrendNote.setText("Đơn vị: "+trendChart.unit()+" • Theo "+(monthly?"tháng":"ngày")+" đặt"+(tooWide?" • Bảng chỉ hiện tháng có đơn":automatic?" • Tự động gom theo tháng":""));
        paymentChart.load(payments,totals.amount);
    }
    private static final class RevenueIcon implements Icon {
        private final int kind;RevenueIcon(int kind){this.kind=kind;}
        public int getIconWidth(){return 17;}public int getIconHeight(){return 17;}
        public void paintIcon(Component c,Graphics g,int x,int y){
            Graphics2D a=(Graphics2D)g.create();a.translate(x,y);
            a.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            a.setColor(new Color(229,238,250));a.fillRoundRect(0,0,17,17,5,5);a.setColor(BLUE);
            a.setStroke(new BasicStroke(1.2f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
            switch(kind){
                case 0:a.drawRoundRect(3,5,11,7,2,2);a.drawOval(7,7,3,3);break;
                case 1:a.drawRoundRect(3,3,11,11,2,2);a.drawLine(6,8,8,10);a.drawLine(8,10,12,6);break;
                case 2:a.drawRoundRect(3,4,11,10,1,1);a.drawLine(7,4,7,14);a.drawLine(9,7,12,7);break;
                default:a.drawLine(3,13,3,4);a.drawLine(3,13,14,13);a.drawLine(5,11,8,7);a.drawLine(8,7,10,9);a.drawLine(10,9,14,4);
            }a.dispose();
        }
    }
    private static final class TrendChart extends JPanel {
        List<String> labels=List.of();List<BigDecimal> points=List.of();double divisor=1000;String emptyMessage="Không có dữ liệu trong khoảng đã chọn.";
        TrendChart(){setBackground(Color.WHITE);setToolTipText("");}
        void load(List<String> l,List<BigDecimal> p){
            labels=List.copyOf(l);points=List.copyOf(p);double peak=points.stream().mapToDouble(BigDecimal::doubleValue).max().orElse(0);
            divisor=peak>=1e9?1e9:peak>=1e6?1e6:1000;repaint();
        }
        String unit(){return divisor==1e9?"tỷ đồng":divisor==1e6?"triệu đồng":"nghìn đồng";}
        int xAt(int i,int w){return 46+(int)Math.round((w-64)*(points.size()==1?.5:i/(double)(points.size()-1)));}
        @Override public String getToolTipText(MouseEvent e){
            if(points.isEmpty()||getWidth()<70||e.getX()<42||e.getX()>getWidth()-12)return null;
            int i=points.size()==1?0:(int)Math.round((e.getX()-46.0)/(getWidth()-64)*(points.size()-1));i=Math.max(0,Math.min(points.size()-1,i));
            return labels.get(i)+": "+Ui.money(points.get(i))+" đ";
        }
        @Override protected void paintComponent(Graphics g){
            super.paintComponent(g);Graphics2D a=(Graphics2D)g.create();a.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);a.setFont(SMALL);
            int w=getWidth(),h=getHeight(),top=10,bottom=26,left=46,right=18,ph=h-top-bottom;
            if(w<100||ph<30){a.dispose();return;}
            if(points.isEmpty()){a.setColor(MUTED);String note=emptyMessage;a.drawString(note,Math.max(8,(w-a.getFontMetrics().stringWidth(note))/2),h/2);a.dispose();return;}
            double peak=points.stream().mapToDouble(BigDecimal::doubleValue).max().orElse(0)/divisor;
            double raw=Math.max(.01,peak/4),base=Math.pow(10,Math.floor(Math.log10(raw))),norm=raw/base,step=(norm<=1?1:norm<=2?2:norm<=5?5:10)*base,maximum=step*4;
            for(int j=0;j<=4;j++){
                int y=top+ph-(int)Math.round(ph*j/4.0);a.setColor(new Color(228,234,242));a.drawLine(left,y,w-right,y);
                String tick=Ui.money(BigDecimal.valueOf(j*step));a.setColor(MUTED);a.drawString(tick,left-7-a.getFontMetrics().stringWidth(tick),y+4);
            }
            int n=points.size();int[] ys=new int[n];Path2D path=new Path2D.Double();
            for(int i=0;i<n;i++){
                int x=xAt(i,w),y=top+ph-(int)Math.round(ph*points.get(i).doubleValue()/divisor/maximum);ys[i]=y;
                if(i==0)path.moveTo(x,y);else path.lineTo(x,y);
            }
            a.setColor(BLUE);a.setStroke(new BasicStroke(2f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));a.draw(path);
            // Marker va nhan ngay khong chen len nhau.
            if(n<=30)for(int i=0;i<n;i++){int x=xAt(i,w);a.setColor(Color.WHITE);a.fillOval(x-4,ys[i]-4,8,8);a.setColor(BLUE);a.drawOval(x-3,ys[i]-3,6,6);}
            int stride=n<=7?1:Math.max(1,(int)Math.ceil((n-1)/5.0));Set<Integer> ticks=new LinkedHashSet<>();
            for(int i=0;i<n;i+=stride)ticks.add(i);ticks.add(n-1);
            for(int i:ticks){
                int x=xAt(i,w);a.setColor(MUTED);String text=labels.get(i);int width=a.getFontMetrics().stringWidth(text);
                int px=Math.max(0,Math.min(w-width,x-width/2));a.drawString(text,px,h-7);
            }
            a.dispose();
        }
    }
    private static final class PaymentChart extends JPanel {
        private List<Map.Entry<String,BigDecimal>> entries=List.of();private BigDecimal total=BigDecimal.ZERO;
        private final Color[] colors={new Color(39,91,160),new Color(51,148,135),new Color(231,168,77),new Color(159,173,195)};
        PaymentChart(){setBackground(Color.WHITE);}
        void load(Map<String,BigDecimal> values,BigDecimal sum){
            List<Map.Entry<String,BigDecimal>> sorted=new ArrayList<>(values.entrySet());sorted.sort(Map.Entry.<String,BigDecimal>comparingByValue().reversed());
            if(sorted.size()>4){
                BigDecimal rest=sorted.subList(3,sorted.size()).stream().map(Map.Entry::getValue).reduce(BigDecimal.ZERO,BigDecimal::add);
                sorted=new ArrayList<>(sorted.subList(0,3));sorted.add(Map.entry("Khác",rest));
            }
            entries=sorted;total=sum;repaint();
        }
        @Override protected void paintComponent(Graphics g){
            super.paintComponent(g);Graphics2D a=(Graphics2D)g.create();a.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            if(entries.isEmpty()){a.setColor(MUTED);a.setFont(SMALL);a.drawString("Không có dữ liệu.",6,20);a.dispose();return;}
            int w=getWidth(),h=getHeight(),rh=Math.max(39,Math.min(65,h/entries.size())),start=Math.max(5,(h-rh*entries.size())/2);
            for(int i=0;i<entries.size();i++){
                var e=entries.get(i);int y=start+i*rh;
                double share=total.signum()==0?0:e.getValue().doubleValue()/total.doubleValue();
                a.setColor(INK);a.setFont(new Font("Segoe UI",Font.BOLD,12));
                String pct=Ui.money(BigDecimal.valueOf(share*100).setScale(1,RoundingMode.HALF_UP))+"%";
                int pw=a.getFontMetrics().stringWidth(pct);
                String name=e.getKey();while(name.length()>0&&a.getFontMetrics().stringWidth(name)>w-pw-20)name=name.substring(0,name.length()-1);
                a.drawString(name,4,y+12);a.setColor(MUTED);a.drawString(pct,w-pw-4,y+12);
                a.setColor(new Color(233,239,246));a.fillRoundRect(4,y+19,Math.max(0,w-8),9,5,5);
                a.setColor(colors[i]);a.fillRoundRect(4,y+19,(int)Math.round(Math.max(0,w-8)*Math.max(0,Math.min(1,share))),9,5,5);
                a.setColor(MUTED);a.setFont(SMALL);a.drawString(Ui.money(e.getValue())+" đ",4,y+41);
            }
            a.dispose();
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        pnlTop = new javax.swing.JPanel();
        pnlHeaderFilter = new javax.swing.JPanel();
        pnlHeading = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        lblSubtitle = new javax.swing.JLabel();
        pnlFilter = new javax.swing.JPanel();
        lblRange = new javax.swing.JLabel();
        cboRange = new javax.swing.JComboBox<>();
        lblFrom = new javax.swing.JLabel();
        txtFrom = new javax.swing.JTextField();
        lblTo = new javax.swing.JLabel();
        txtTo = new javax.swing.JTextField();
        cboGroup = new javax.swing.JComboBox<>();
        btnFilter = new javax.swing.JButton();
        pnlKpis = new javax.swing.JPanel();
        cardRevenue = new javax.swing.JPanel();
        lblRevenueLabel = new javax.swing.JLabel();
        lblRevenue = new javax.swing.JLabel();
        lblRevenueNote = new javax.swing.JLabel();
        cardCount = new javax.swing.JPanel();
        lblCountLabel = new javax.swing.JLabel();
        lblCount = new javax.swing.JLabel();
        lblCountNote = new javax.swing.JLabel();
        cardSold = new javax.swing.JPanel();
        lblSoldLabel = new javax.swing.JLabel();
        lblSold = new javax.swing.JLabel();
        lblSoldNote = new javax.swing.JLabel();
        cardAverage = new javax.swing.JPanel();
        lblAverageLabel = new javax.swing.JLabel();
        lblAverage = new javax.swing.JLabel();
        lblAverageNote = new javax.swing.JLabel();
        pnlMain = new javax.swing.JPanel();
        pnlVisuals = new javax.swing.JPanel();
        pnlTrendCard = new javax.swing.JPanel();
        lblpnlTrendCard = new javax.swing.JLabel();
        pnlTrendChart = new javax.swing.JPanel();
        pnlTrendChartPlaceholder = new javax.swing.JLabel();
        lblTrendNote = new javax.swing.JLabel();
        pnlPaymentCard = new javax.swing.JPanel();
        lblpnlPaymentCard = new javax.swing.JLabel();
        pnlPaymentChart = new javax.swing.JPanel();
        pnlPaymentChartPlaceholder = new javax.swing.JLabel();
        pnlDetail = new javax.swing.JPanel();
        lblpnlDetail = new javax.swing.JLabel();
        spRevenue = new javax.swing.JScrollPane();
        tblRevenue = new javax.swing.JTable();
        this.setBackground(new java.awt.Color(245, 247, 250));
        this.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        this.setLayout(new java.awt.BorderLayout(12, 12));
        pnlTop.setBackground(new java.awt.Color(245, 247, 250));
        pnlTop.setLayout(new java.awt.BorderLayout(0, 10));
        pnlHeaderFilter.setBackground(new java.awt.Color(245, 247, 250));
        pnlHeaderFilter.setLayout(new java.awt.BorderLayout(0, 10));
        pnlHeading.setBackground(new java.awt.Color(245, 247, 250));
        pnlHeading.setPreferredSize(new java.awt.Dimension(0, 53));
        pnlHeading.setLayout(new java.awt.GridLayout(2, 1, 0, 0));
        lblTitle.setText("Thống kê doanh thu");
        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 25));
        lblTitle.setForeground(new java.awt.Color(30, 46, 65));
        pnlHeading.add(lblTitle);
        lblSubtitle.setText("Chỉ tính đơn hoàn thành • Thống kê theo ngày đặt");
        lblSubtitle.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblSubtitle.setForeground(new java.awt.Color(96, 112, 130));
        pnlHeading.add(lblSubtitle);
        pnlHeaderFilter.add(pnlHeading, java.awt.BorderLayout.NORTH);
        pnlFilter.setBackground(new java.awt.Color(255, 255, 255));
        pnlFilter.setBorder(javax.swing.BorderFactory.createEmptyBorder(2, 4, 2, 4));
        pnlFilter.setLayout(new java.awt.FlowLayout(0, 8, 8));
        lblRange.setText("Khoảng thời gian");
        lblRange.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblRange.setForeground(new java.awt.Color(30, 46, 65));
        pnlFilter.add(lblRange);
        cboRange.setModel(new javax.swing.DefaultComboBoxModel<String>(new String[]{"7 ngày gần nhất", "30 ngày gần nhất", "Tất cả", "Tùy chọn"}));
        cboRange.setFont(new java.awt.Font("Segoe UI", 0, 13));
        pnlFilter.add(cboRange);
        lblFrom.setText("Từ ngày");
        lblFrom.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblFrom.setForeground(new java.awt.Color(30, 46, 65));
        pnlFilter.add(lblFrom);
        txtFrom.setText("");
        txtFrom.setColumns(9);
        txtFrom.setFont(new java.awt.Font("Segoe UI", 0, 13));
        pnlFilter.add(txtFrom);
        lblTo.setText("Đến ngày");
        lblTo.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblTo.setForeground(new java.awt.Color(30, 46, 65));
        pnlFilter.add(lblTo);
        txtTo.setText("");
        txtTo.setColumns(9);
        txtTo.setFont(new java.awt.Font("Segoe UI", 0, 13));
        pnlFilter.add(txtTo);
        cboGroup.setModel(new javax.swing.DefaultComboBoxModel<String>(new String[]{"Theo ngày", "Theo tháng"}));
        cboGroup.setFont(new java.awt.Font("Segoe UI", 0, 13));
        pnlFilter.add(cboGroup);
        btnFilter.setText("Thống kê");
        btnFilter.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnFilter.setForeground(new java.awt.Color(255, 255, 255));
        btnFilter.setBackground(new java.awt.Color(39, 91, 160));
        btnFilter.setFocusPainted(false);
        btnFilter.setOpaque(true);
        btnFilter.setBorderPainted(false);
        btnFilter.setPreferredSize(new java.awt.Dimension(110, 34));
        pnlFilter.add(btnFilter);
        pnlHeaderFilter.add(pnlFilter, java.awt.BorderLayout.CENTER);
        pnlTop.add(pnlHeaderFilter, java.awt.BorderLayout.NORTH);
        pnlKpis.setBackground(new java.awt.Color(245, 247, 250));
        pnlKpis.setLayout(new java.awt.GridLayout(1, 4, 12, 0));
        cardRevenue.setBackground(new java.awt.Color(255, 255, 255));
        cardRevenue.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 14, 12, 14));
        cardRevenue.setPreferredSize(new java.awt.Dimension(180, 91));
        cardRevenue.setLayout(new java.awt.GridLayout(3, 1, 0, 1));
        lblRevenueLabel.setText("TỔNG DOANH THU");
        lblRevenueLabel.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblRevenueLabel.setForeground(new java.awt.Color(96, 112, 130));
        cardRevenue.add(lblRevenueLabel);
        lblRevenue.setText("1.321.000 đ");
        lblRevenue.setFont(new java.awt.Font("Segoe UI", 1, 23));
        lblRevenue.setForeground(new java.awt.Color(39, 91, 160));
        cardRevenue.add(lblRevenue);
        lblRevenueNote.setText("Tổng tiền đơn hoàn thành");
        lblRevenueNote.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblRevenueNote.setForeground(new java.awt.Color(96, 112, 130));
        cardRevenue.add(lblRevenueNote);
        pnlKpis.add(cardRevenue);
        cardCount.setBackground(new java.awt.Color(255, 255, 255));
        cardCount.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 14, 12, 14));
        cardCount.setPreferredSize(new java.awt.Dimension(180, 91));
        cardCount.setLayout(new java.awt.GridLayout(3, 1, 0, 1));
        lblCountLabel.setText("ĐƠN HOÀN THÀNH");
        lblCountLabel.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblCountLabel.setForeground(new java.awt.Color(96, 112, 130));
        cardCount.add(lblCountLabel);
        lblCount.setText("4");
        lblCount.setFont(new java.awt.Font("Segoe UI", 1, 23));
        lblCount.setForeground(new java.awt.Color(39, 91, 160));
        cardCount.add(lblCount);
        lblCountNote.setText("3 ngày phát sinh đơn");
        lblCountNote.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblCountNote.setForeground(new java.awt.Color(96, 112, 130));
        cardCount.add(lblCountNote);
        pnlKpis.add(cardCount);
        cardSold.setBackground(new java.awt.Color(255, 255, 255));
        cardSold.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 14, 12, 14));
        cardSold.setPreferredSize(new java.awt.Dimension(180, 91));
        cardSold.setLayout(new java.awt.GridLayout(3, 1, 0, 1));
        lblSoldLabel.setText("SÁCH ĐÃ BÁN");
        lblSoldLabel.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblSoldLabel.setForeground(new java.awt.Color(96, 112, 130));
        cardSold.add(lblSoldLabel);
        lblSold.setText("9");
        lblSold.setFont(new java.awt.Font("Segoe UI", 1, 23));
        lblSold.setForeground(new java.awt.Color(39, 91, 160));
        cardSold.add(lblSold);
        lblSoldNote.setText("Số lượng trong chi tiết đơn");
        lblSoldNote.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblSoldNote.setForeground(new java.awt.Color(96, 112, 130));
        cardSold.add(lblSoldNote);
        pnlKpis.add(cardSold);
        cardAverage.setBackground(new java.awt.Color(255, 255, 255));
        cardAverage.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 14, 12, 14));
        cardAverage.setPreferredSize(new java.awt.Dimension(180, 91));
        cardAverage.setLayout(new java.awt.GridLayout(3, 1, 0, 1));
        lblAverageLabel.setText("GIÁ TRỊ TB/ĐƠN");
        lblAverageLabel.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblAverageLabel.setForeground(new java.awt.Color(96, 112, 130));
        cardAverage.add(lblAverageLabel);
        lblAverage.setText("330.250 đ");
        lblAverage.setFont(new java.awt.Font("Segoe UI", 1, 23));
        lblAverage.setForeground(new java.awt.Color(39, 91, 160));
        cardAverage.add(lblAverage);
        lblAverageNote.setText("Doanh thu / số đơn");
        lblAverageNote.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblAverageNote.setForeground(new java.awt.Color(96, 112, 130));
        cardAverage.add(lblAverageNote);
        pnlKpis.add(cardAverage);
        pnlTop.add(pnlKpis, java.awt.BorderLayout.CENTER);
        this.add(pnlTop, java.awt.BorderLayout.NORTH);
        pnlMain.setBackground(new java.awt.Color(245, 247, 250));
        pnlMain.setLayout(new java.awt.BorderLayout(0, 12));
        pnlVisuals.setBackground(new java.awt.Color(245, 247, 250));
        pnlVisuals.setPreferredSize(new java.awt.Dimension(0, 235));
        pnlVisuals.setLayout(new java.awt.BorderLayout(12, 0));
        pnlTrendCard.setBackground(new java.awt.Color(255, 255, 255));
        pnlTrendCard.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));
        pnlTrendCard.setLayout(new java.awt.BorderLayout(0, 8));
        lblpnlTrendCard.setText("Biến động doanh thu");
        lblpnlTrendCard.setFont(new java.awt.Font("Segoe UI", 1, 16));
        lblpnlTrendCard.setForeground(new java.awt.Color(30, 46, 65));
        pnlTrendCard.add(lblpnlTrendCard, java.awt.BorderLayout.NORTH);
        pnlTrendChart.setBackground(new java.awt.Color(255, 255, 255));
        pnlTrendChart.setLayout(new java.awt.BorderLayout(0, 0));
        pnlTrendChartPlaceholder.setText("Biểu đồ đường hiển thị khi chạy");
        pnlTrendChartPlaceholder.setFont(new java.awt.Font("Segoe UI", 0, 13));
        pnlTrendChartPlaceholder.setForeground(new java.awt.Color(96, 112, 130));
        pnlTrendChart.add(pnlTrendChartPlaceholder, java.awt.BorderLayout.CENTER);
        pnlTrendCard.add(pnlTrendChart, java.awt.BorderLayout.CENTER);
        lblTrendNote.setText("Đơn vị: nghìn đồng • Theo ngày đặt");
        lblTrendNote.setFont(new java.awt.Font("Segoe UI", 0, 11));
        lblTrendNote.setForeground(new java.awt.Color(96, 112, 130));
        pnlTrendCard.add(lblTrendNote, java.awt.BorderLayout.SOUTH);
        pnlVisuals.add(pnlTrendCard, java.awt.BorderLayout.CENTER);
        pnlPaymentCard.setBackground(new java.awt.Color(255, 255, 255));
        pnlPaymentCard.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));
        pnlPaymentCard.setPreferredSize(new java.awt.Dimension(310, 0));
        pnlPaymentCard.setLayout(new java.awt.BorderLayout(0, 8));
        lblpnlPaymentCard.setText("Theo phương thức thanh toán");
        lblpnlPaymentCard.setFont(new java.awt.Font("Segoe UI", 1, 16));
        lblpnlPaymentCard.setForeground(new java.awt.Color(30, 46, 65));
        pnlPaymentCard.add(lblpnlPaymentCard, java.awt.BorderLayout.NORTH);
        pnlPaymentChart.setBackground(new java.awt.Color(255, 255, 255));
        pnlPaymentChart.setLayout(new java.awt.BorderLayout(0, 0));
        pnlPaymentChartPlaceholder.setText("Biểu đồ thanh toán hiển thị khi chạy");
        pnlPaymentChartPlaceholder.setFont(new java.awt.Font("Segoe UI", 0, 13));
        pnlPaymentChartPlaceholder.setForeground(new java.awt.Color(96, 112, 130));
        pnlPaymentChart.add(pnlPaymentChartPlaceholder, java.awt.BorderLayout.CENTER);
        pnlPaymentCard.add(pnlPaymentChart, java.awt.BorderLayout.CENTER);
        pnlVisuals.add(pnlPaymentCard, java.awt.BorderLayout.EAST);
        pnlMain.add(pnlVisuals, java.awt.BorderLayout.NORTH);
        pnlDetail.setBackground(new java.awt.Color(255, 255, 255));
        pnlDetail.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));
        pnlDetail.setLayout(new java.awt.BorderLayout(0, 8));
        lblpnlDetail.setText("Chi tiết theo ngày");
        lblpnlDetail.setFont(new java.awt.Font("Segoe UI", 1, 16));
        lblpnlDetail.setForeground(new java.awt.Color(30, 46, 65));
        pnlDetail.add(lblpnlDetail, java.awt.BorderLayout.NORTH);
        tblRevenue.setModel(new javax.swing.table.DefaultTableModel(new Object[][]{}, new String[]{"Ngày đặt", "Đơn hoàn thành", "Sách đã bán", "Doanh thu (đ)", "TB/đơn (đ)"}) { public boolean isCellEditable(int r,int c){return false;} });
        tblRevenue.setFont(new java.awt.Font("Segoe UI", 0, 12));
        tblRevenue.setRowHeight(27);
        tblRevenue.setFillsViewportHeight(true);
        tblRevenue.setAutoCreateRowSorter(true);
        spRevenue.setViewportView(tblRevenue);
        pnlDetail.add(spRevenue, java.awt.BorderLayout.CENTER);
        pnlMain.add(pnlDetail, java.awt.BorderLayout.CENTER);
        this.add(pnlMain, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel pnlTop;
    private javax.swing.JPanel pnlHeaderFilter;
    private javax.swing.JPanel pnlHeading;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JPanel pnlFilter;
    private javax.swing.JLabel lblRange;
    private javax.swing.JComboBox<String> cboRange;
    private javax.swing.JLabel lblFrom;
    private javax.swing.JTextField txtFrom;
    private javax.swing.JLabel lblTo;
    private javax.swing.JTextField txtTo;
    private javax.swing.JComboBox<String> cboGroup;
    private javax.swing.JButton btnFilter;
    private javax.swing.JPanel pnlKpis;
    private javax.swing.JPanel cardRevenue;
    private javax.swing.JLabel lblRevenueLabel;
    private javax.swing.JLabel lblRevenue;
    private javax.swing.JLabel lblRevenueNote;
    private javax.swing.JPanel cardCount;
    private javax.swing.JLabel lblCountLabel;
    private javax.swing.JLabel lblCount;
    private javax.swing.JLabel lblCountNote;
    private javax.swing.JPanel cardSold;
    private javax.swing.JLabel lblSoldLabel;
    private javax.swing.JLabel lblSold;
    private javax.swing.JLabel lblSoldNote;
    private javax.swing.JPanel cardAverage;
    private javax.swing.JLabel lblAverageLabel;
    private javax.swing.JLabel lblAverage;
    private javax.swing.JLabel lblAverageNote;
    private javax.swing.JPanel pnlMain;
    private javax.swing.JPanel pnlVisuals;
    private javax.swing.JPanel pnlTrendCard;
    private javax.swing.JLabel lblpnlTrendCard;
    private javax.swing.JPanel pnlTrendChart;
    private javax.swing.JLabel pnlTrendChartPlaceholder;
    private javax.swing.JLabel lblTrendNote;
    private javax.swing.JPanel pnlPaymentCard;
    private javax.swing.JLabel lblpnlPaymentCard;
    private javax.swing.JPanel pnlPaymentChart;
    private javax.swing.JLabel pnlPaymentChartPlaceholder;
    private javax.swing.JPanel pnlDetail;
    private javax.swing.JLabel lblpnlDetail;
    private javax.swing.JScrollPane spRevenue;
    private javax.swing.JTable tblRevenue;
    // End of variables declaration//GEN-END:variables
}
