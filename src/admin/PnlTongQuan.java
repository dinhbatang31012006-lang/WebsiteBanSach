package admin;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.math.BigDecimal;
import java.util.*;
import java.util.List;

public class PnlTongQuan extends javax.swing.JPanel implements Reloadable {
    private final AdminData data;
    private final RevenueChart revenueChart = new RevenueChart();
    private final CategoryChart categoryChart = new CategoryChart();
    public PnlTongQuan(){this(new AdminData());}
    public PnlTongQuan(AdminData data){
        this.data=data;
        initComponents();
        Ui.stylePage(this);
        pnlRevenueChart.removeAll();pnlRevenueChart.add(revenueChart,BorderLayout.CENTER);
        pnlCategoryChart.removeAll();pnlCategoryChart.add(categoryChart,BorderLayout.CENTER);
        for(JTable t:new JTable[]{tblRecent,tblCategories,tblAccounts}){Ui.table(t);t.setRowHeight(27);}
        tblCategories.setRowHeight(23);tblCategories.getTableHeader().setPreferredSize(new Dimension(0,30));
        tblAccounts.setRowHeight(25);tblAccounts.getTableHeader().setPreferredSize(new Dimension(0,30));
        lblRevenueLabel.setIcon(new MetricIcon(0));lblBooksLabel.setIcon(new MetricIcon(1));
        lblOrdersLabel.setIcon(new MetricIcon(2));lblCustomersLabel.setIcon(new MetricIcon(3));
        btnOrderDetail.addActionListener(e->showOrder());
        tblRecent.addMouseListener(new MouseAdapter(){@Override public void mouseClicked(MouseEvent e){if(e.getClickCount()==2&&tblRecent.getSelectedRow()>=0)showOrder();}});
        btnCategories.addActionListener(e->Ui.showRows(this,"Danh mục thể loại",new String[]{"Thể loại","Số sách"},categoriesAll()));
        btnAccounts.addActionListener(e->Ui.showRows(this,"Danh sách tài khoản",new String[]{"Tên đăng nhập","Vai trò","Trạng thái"},data.accounts.values().stream().map(a->new Object[]{a.username,a.role.equals("KhachHang")?"Khách hàng":a.role,a.active?"Hoạt động":"Bị khóa"}).toArray(Object[][]::new)));
        reload();
    }
    private Object[][] categoriesAll(){
        return data.categories.values().stream().map(c->new Object[]{c.name,data.books.values().stream().filter(b->b.category==c.id).count()}).sorted(Comparator.comparingLong((Object[] r)->((Number)r[1]).longValue()).reversed()).toArray(Object[][]::new);
    }
    private void showOrder(){
        if(tblRecent.getSelectedRow()<0){Ui.warn(this,"Hãy chọn một đơn hàng trong bảng.");return;}
        int id=Ui.selectedId(tblRecent);
        Ui.showRows(this,"Chi tiết đơn hàng #"+id,new String[]{"Tên sách","Số lượng","Đơn giá (đ)","Thành tiền (đ)"},data.details(id));
    }
    public void reload(){
        try {

    SachDAO.load(data);

    QuanLyDAO.load(data);

} catch (java.sql.SQLException ex) {

    Ui.warn(this,
            "Lỗi tải dữ liệu tổng quan: " + ex.getMessage());

    ex.printStackTrace();

    return;
}
        lblRevenue.setText(Ui.money(data.revenue(null,null))+" đ");
        lblBooks.setText(""+data.books.size());
        lblOrders.setText(""+data.orders.size());
        lblCustomers.setText(""+data.customers.size());
        lblRevenueNote.setText(data.completed(null,null).size()+" đơn hoàn thành");
        lblBooksNote.setText(data.books.values().stream().filter(b->b.active&&b.stock<=15).count()+" sách tồn kho thấp");
        lblOrdersNote.setText(data.orders.values().stream().filter(o->o.status.equals("Chờ xác nhận")).count()+" đơn chờ xác nhận");
        lblCustomersNote.setText(data.customers.values().stream().filter(c->data.accounts.containsKey(c.account)&&data.accounts.get(c.account).active).count()+" tài khoản hoạt động");
        DateTimeFormatter fmt=DateTimeFormatter.ofPattern("dd/MM/yyyy");
        Ui.rows(tblRecent,new String[]{"Mã đơn","Khách hàng","Ngày đặt","Tổng (đ)","Trạng thái"},
          data.orders.values().stream().sorted(Comparator.comparing((AdminData.Order o)->o.date).thenComparingInt(o->o.id).reversed()).limit(4)
            .map(o->new Object[]{o.id,data.customerName(o.customer),o.date.format(fmt),o.total,o.status}).toArray(Object[][]::new));
        // Show four most represented categories; full table is available in the button.
        Object[][] all=categoriesAll();
        Ui.rows(tblCategories,new String[]{"Thể loại","Sách"},Arrays.copyOf(all,Math.min(4,all.length)));
        long locked=data.accounts.values().stream().filter(a->!a.active).count();
        lblAccountSummary.setText(data.accounts.size()+" tài khoản • "+locked+" bị khóa");
        Map<String,Long> roles=new LinkedHashMap<>();
        for(var a:data.accounts.values())roles.merge(a.role.equals("KhachHang")?"Khách hàng":a.role,1L,Long::sum);
        Ui.rows(tblAccounts,new String[]{"Vai trò","SL"},roles.entrySet().stream().map(e->new Object[]{e.getKey(),e.getValue()}).toArray(Object[][]::new));
        revenueChart.load(data);lblRevenueChartNote.setText("Đơn hoàn thành • Đơn vị: "+revenueChart.unit());categoryChart.load(all);
    }
    // Hai bieu do Swing tu ve; khong can them thu vien ngoai.
    private static final Color INK=new Color(30,46,65), MUTED=new Color(96,112,130), BLUE=new Color(39,91,160);
    private static final Font SMALL=new Font("Segoe UI",Font.PLAIN,11);
    private static class MetricIcon implements Icon {
        private final int kind;MetricIcon(int kind){this.kind=kind;}
        public int getIconWidth(){return 17;}public int getIconHeight(){return 17;}
        public void paintIcon(Component c,Graphics g,int x,int y){
            Graphics2D a=(Graphics2D)g.create();a.translate(x,y);
            a.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            a.setColor(new Color(229,238,250));a.fillRoundRect(0,0,17,17,5,5);
            a.setColor(BLUE);a.setStroke(new BasicStroke(1.15f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
            switch(kind){
                case 0:a.drawRoundRect(3,5,11,7,2,2);a.drawOval(7,7,3,3);break;
                case 1:a.drawRoundRect(4,3,9,11,1,1);a.drawLine(7,3,7,14);a.drawLine(8,7,11,7);break;
                case 2:a.drawRoundRect(4,4,9,10,2,2);a.drawRoundRect(6,2,5,4,1,1);a.drawLine(6,9,11,9);a.drawLine(6,11,11,11);break;
                default:a.drawOval(6,3,5,5);a.drawArc(3,8,11,8,0,180);
            }
            a.dispose();
        }
    }
    private static class RevenueChart extends JPanel {
        final LocalDate[] days=new LocalDate[7];final BigDecimal[] values=new BigDecimal[7];
        double divisor=1000;
        RevenueChart(){setBackground(Color.WHITE);setToolTipText("");}
        void load(AdminData data){
            for(int i=0;i<7;i++){days[i]=LocalDate.now().minusDays(6-i);values[i]=data.revenue(days[i],days[i]);}
            double peak=Arrays.stream(values).mapToDouble(BigDecimal::doubleValue).max().orElse(0);
            divisor=peak>=1000000000?1000000000:peak>=1000000?1000000:1000;
            repaint();
        }
        String unit(){return divisor==1000000000?"tỷ đồng":divisor==1000000?"triệu đồng":"nghìn đồng";}
        @Override public String getToolTipText(MouseEvent e){
            int width=getWidth()-58;if(width<=0)return null;
            int i=(int)Math.floor((e.getX()-44)/(width/7.0));
            if(i<0||i>=7||days[i]==null)return null;
            return days[i].format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))+": "+Ui.money(values[i])+" đ";
        }
        @Override protected void paintComponent(Graphics g){
            super.paintComponent(g);if(days[0]==null)return;
            Graphics2D a=(Graphics2D)g.create();a.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);a.setFont(SMALL);
            int w=getWidth(),h=getHeight(),left=44,right=14,top=12,bottom=26,plotW=w-left-right,plotH=h-top-bottom;
            if(plotW<80||plotH<45){a.dispose();return;}
            double peak=Arrays.stream(values).mapToDouble(BigDecimal::doubleValue).max().orElse(0)/divisor;
            double raw=Math.max(0.01,peak/4),base=Math.pow(10,Math.floor(Math.log10(raw))),norm=raw/base;
            double step=(norm<=1?1:norm<=2?2:norm<=5?5:10)*base;
            double max=step*4;
            for(int i=0;i<=4;i++){
                int y=top+plotH-(int)Math.round(i*plotH/4.0);
                a.setColor(new Color(228,234,242));a.drawLine(left,y,w-right,y);
                String tick=formatTick(i*step);a.setColor(MUTED);a.drawString(tick,left-7-a.getFontMetrics().stringWidth(tick),y+4);
            }
            double cell=plotW/7.0;int barW=Math.max(8,Math.min(27,(int)(cell*.54)));
            int[] xs=new int[7],ys=new int[7];
            for(int i=0;i<7;i++){
                int x=left+(int)((i+.5)*cell);double val=values[i].doubleValue()/divisor;
                int bh=(int)Math.round(plotH*val/max);int y=top+plotH-bh;xs[i]=x;ys[i]=y;
                a.setColor(new Color(85,138,203));
                if(bh>0)a.fillRoundRect(x-barW/2,y,barW,bh,5,5);
                a.setColor(MUTED);String day=days[i].format(DateTimeFormatter.ofPattern("dd/MM"));a.drawString(day,x-a.getFontMetrics().stringWidth(day)/2,h-7);
            }
            a.setColor(BLUE);a.setStroke(new BasicStroke(1.6f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
            for(int i=1;i<7;i++)a.drawLine(xs[i-1],ys[i-1],xs[i],ys[i]);
            for(int i=0;i<7;i++){a.fillOval(xs[i]-3,ys[i]-3,6,6);}
            a.dispose();
        }
        static String formatTick(double v){return Ui.money(BigDecimal.valueOf(v));}
    }
    private static class CategoryChart extends JPanel {
        final Color[] colors={new Color(39,91,160),new Color(51,148,135),new Color(231,168,77),new Color(118,116,182),new Color(181,193,209)};
        final List<String> names=new ArrayList<>();final List<Long> counts=new ArrayList<>();long total=0;
        CategoryChart(){setBackground(Color.WHITE);}
        void load(Object[][] rows){
            names.clear();counts.clear();total=0;long other=0;
            for(int i=0;i<rows.length;i++){
                long n=((Number)rows[i][1]).longValue();total+=n;
                if(n==0)continue;if(names.size()<4){names.add((String)rows[i][0]);counts.add(n);}else other+=n;
            }
            if(other>0){names.add("Khác");counts.add(other);}repaint();
        }
        @Override protected void paintComponent(Graphics g){
            super.paintComponent(g);Graphics2D a=(Graphics2D)g.create();a.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            int w=getWidth(),h=getHeight();if(w<160||h<55){a.dispose();return;}
            int diameter=Math.min(Math.min(h-12,w/2-12),142),x=4,y=(h-diameter)/2;
            a.setColor(new Color(238,242,248));a.fillOval(x,y,diameter,diameter);
            double angle=90;
            if(total>0)for(int i=0;i<counts.size();i++){
                double extent=360.0*counts.get(i)/total;a.setColor(colors[i]);a.fill(new Arc2D.Double(x,y,diameter,diameter,angle,-extent,Arc2D.PIE));angle-=extent;
            }
            int inner=(int)(diameter*.59),ix=x+(diameter-inner)/2,iy=y+(diameter-inner)/2;
            a.setColor(Color.WHITE);a.fillOval(ix,iy,inner,inner);
            a.setFont(new Font("Segoe UI",Font.BOLD,20));a.setColor(INK);String n=Long.toString(total);
            a.drawString(n,x+diameter/2-a.getFontMetrics().stringWidth(n)/2,y+diameter/2-2);
            a.setFont(SMALL);a.setColor(MUTED);String note="đầu sách";
            a.drawString(note,x+diameter/2-a.getFontMetrics().stringWidth(note)/2,y+diameter/2+14);
            int lx=x+diameter+14, lineH=24,sy=Math.max(8,(h-counts.size()*lineH)/2);
            a.setFont(new Font("Segoe UI",Font.PLAIN,12));
            for(int i=0;i<names.size();i++){
                int yy=sy+i*lineH;a.setColor(colors[i]);a.fillRoundRect(lx,yy+3,10,10,3,3);
                String count=Long.toString(counts.get(i));a.setColor(INK);a.drawString(count,w-4-a.getFontMetrics().stringWidth(count),yy+13);
                String name=fit(a,names.get(i),Math.max(20,w-lx-18-a.getFontMetrics().stringWidth(count)-10));
                a.setColor(MUTED);a.drawString(name,lx+17,yy+13);
            }
            a.dispose();
        }
        String fit(Graphics2D a,String s,int width){if(a.getFontMetrics().stringWidth(s)<=width)return s;while(s.length()>0&&a.getFontMetrics().stringWidth(s+"…")>width)s=s.substring(0,s.length()-1);return s+"…";}
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        pnlTop = new javax.swing.JPanel();
        pnlHeading = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        lblSubtitle = new javax.swing.JLabel();
        pnlKpis = new javax.swing.JPanel();
        cardRevenue = new javax.swing.JPanel();
        lblRevenueLabel = new javax.swing.JLabel();
        lblRevenue = new javax.swing.JLabel();
        lblRevenueNote = new javax.swing.JLabel();
        cardBooks = new javax.swing.JPanel();
        lblBooksLabel = new javax.swing.JLabel();
        lblBooks = new javax.swing.JLabel();
        lblBooksNote = new javax.swing.JLabel();
        cardOrders = new javax.swing.JPanel();
        lblOrdersLabel = new javax.swing.JLabel();
        lblOrders = new javax.swing.JLabel();
        lblOrdersNote = new javax.swing.JLabel();
        cardCustomers = new javax.swing.JPanel();
        lblCustomersLabel = new javax.swing.JLabel();
        lblCustomers = new javax.swing.JLabel();
        lblCustomersNote = new javax.swing.JLabel();
        pnlMain = new javax.swing.JPanel();
        pnlAnalytics = new javax.swing.JPanel();
        pnlRevenue = new javax.swing.JPanel();
        lblpnlRevenue = new javax.swing.JLabel();
        pnlRevenueChart = new javax.swing.JPanel();
        pnlRevenueChartPlaceholder = new javax.swing.JLabel();
        lblRevenueChartNote = new javax.swing.JLabel();
        pnlDistribution = new javax.swing.JPanel();
        lblpnlDistribution = new javax.swing.JLabel();
        pnlCategoryChart = new javax.swing.JPanel();
        pnlCategoryChartPlaceholder = new javax.swing.JLabel();
        pnlOperations = new javax.swing.JPanel();
        pnlRecent = new javax.swing.JPanel();
        lblpnlRecent = new javax.swing.JLabel();
        spRecent = new javax.swing.JScrollPane();
        tblRecent = new javax.swing.JTable();
        pnlRecentButtons = new javax.swing.JPanel();
        btnOrderDetail = new javax.swing.JButton();
        pnlManagement = new javax.swing.JPanel();
        pnlCategories = new javax.swing.JPanel();
        lblpnlCategories = new javax.swing.JLabel();
        spCategories = new javax.swing.JScrollPane();
        tblCategories = new javax.swing.JTable();
        pnlCategoryButtons = new javax.swing.JPanel();
        btnCategories = new javax.swing.JButton();
        pnlAccounts = new javax.swing.JPanel();
        lblpnlAccounts = new javax.swing.JLabel();
        pnlAccountBody = new javax.swing.JPanel();
        lblAccountSummary = new javax.swing.JLabel();
        spAccounts = new javax.swing.JScrollPane();
        tblAccounts = new javax.swing.JTable();
        pnlAccountButtons = new javax.swing.JPanel();
        btnAccounts = new javax.swing.JButton();
        this.setBackground(new java.awt.Color(245, 247, 250));
        this.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        this.setLayout(new java.awt.BorderLayout(12, 12));
        pnlTop.setBackground(new java.awt.Color(245, 247, 250));
        pnlTop.setLayout(new java.awt.BorderLayout(0, 10));
        pnlHeading.setBackground(new java.awt.Color(245, 247, 250));
        pnlHeading.setPreferredSize(new java.awt.Dimension(0, 53));
        pnlHeading.setLayout(new java.awt.GridLayout(2, 1, 0, 0));
        lblTitle.setText("Tổng quan");
        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 25));
        lblTitle.setForeground(new java.awt.Color(30, 46, 65));
        pnlHeading.add(lblTitle);
        lblSubtitle.setText("Theo dõi hoạt động cửa hàng sách");
        lblSubtitle.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblSubtitle.setForeground(new java.awt.Color(96, 112, 130));
        pnlHeading.add(lblSubtitle);
        pnlTop.add(pnlHeading, java.awt.BorderLayout.NORTH);
        pnlKpis.setBackground(new java.awt.Color(245, 247, 250));
        pnlKpis.setLayout(new java.awt.GridLayout(1, 4, 12, 0));
        cardRevenue.setBackground(new java.awt.Color(255, 255, 255));
        cardRevenue.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 14, 12, 14));
        cardRevenue.setPreferredSize(new java.awt.Dimension(180, 102));
        cardRevenue.setLayout(new java.awt.GridLayout(3, 1, 0, 1));
        lblRevenueLabel.setText("TỔNG DOANH THU");
        lblRevenueLabel.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblRevenueLabel.setForeground(new java.awt.Color(96, 112, 130));
        cardRevenue.add(lblRevenueLabel);
        lblRevenue.setText("1.321.000 đ");
        lblRevenue.setFont(new java.awt.Font("Segoe UI", 1, 23));
        lblRevenue.setForeground(new java.awt.Color(39, 91, 160));
        cardRevenue.add(lblRevenue);
        lblRevenueNote.setText("4 đơn hoàn thành");
        lblRevenueNote.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblRevenueNote.setForeground(new java.awt.Color(96, 112, 130));
        cardRevenue.add(lblRevenueNote);
        pnlKpis.add(cardRevenue);
        cardBooks.setBackground(new java.awt.Color(255, 255, 255));
        cardBooks.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 14, 12, 14));
        cardBooks.setPreferredSize(new java.awt.Dimension(180, 102));
        cardBooks.setLayout(new java.awt.GridLayout(3, 1, 0, 1));
        lblBooksLabel.setText("QUẢN LÝ SÁCH");
        lblBooksLabel.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblBooksLabel.setForeground(new java.awt.Color(96, 112, 130));
        cardBooks.add(lblBooksLabel);
        lblBooks.setText("30");
        lblBooks.setFont(new java.awt.Font("Segoe UI", 1, 23));
        lblBooks.setForeground(new java.awt.Color(39, 91, 160));
        cardBooks.add(lblBooks);
        lblBooksNote.setText("5 sách tồn kho thấp");
        lblBooksNote.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblBooksNote.setForeground(new java.awt.Color(96, 112, 130));
        cardBooks.add(lblBooksNote);
        pnlKpis.add(cardBooks);
        cardOrders.setBackground(new java.awt.Color(255, 255, 255));
        cardOrders.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 14, 12, 14));
        cardOrders.setPreferredSize(new java.awt.Dimension(180, 102));
        cardOrders.setLayout(new java.awt.GridLayout(3, 1, 0, 1));
        lblOrdersLabel.setText("ĐƠN HÀNG");
        lblOrdersLabel.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblOrdersLabel.setForeground(new java.awt.Color(96, 112, 130));
        cardOrders.add(lblOrdersLabel);
        lblOrders.setText("10");
        lblOrders.setFont(new java.awt.Font("Segoe UI", 1, 23));
        lblOrders.setForeground(new java.awt.Color(39, 91, 160));
        cardOrders.add(lblOrders);
        lblOrdersNote.setText("2 đơn chờ xác nhận");
        lblOrdersNote.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblOrdersNote.setForeground(new java.awt.Color(96, 112, 130));
        cardOrders.add(lblOrdersNote);
        pnlKpis.add(cardOrders);
        cardCustomers.setBackground(new java.awt.Color(255, 255, 255));
        cardCustomers.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 14, 12, 14));
        cardCustomers.setPreferredSize(new java.awt.Dimension(180, 102));
        cardCustomers.setLayout(new java.awt.GridLayout(3, 1, 0, 1));
        lblCustomersLabel.setText("KHÁCH HÀNG");
        lblCustomersLabel.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblCustomersLabel.setForeground(new java.awt.Color(96, 112, 130));
        cardCustomers.add(lblCustomersLabel);
        lblCustomers.setText("5");
        lblCustomers.setFont(new java.awt.Font("Segoe UI", 1, 23));
        lblCustomers.setForeground(new java.awt.Color(39, 91, 160));
        cardCustomers.add(lblCustomers);
        lblCustomersNote.setText("5 tài khoản hoạt động");
        lblCustomersNote.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblCustomersNote.setForeground(new java.awt.Color(96, 112, 130));
        cardCustomers.add(lblCustomersNote);
        pnlKpis.add(cardCustomers);
        pnlTop.add(pnlKpis, java.awt.BorderLayout.CENTER);
        this.add(pnlTop, java.awt.BorderLayout.NORTH);
        pnlMain.setBackground(new java.awt.Color(245, 247, 250));
        pnlMain.setLayout(new java.awt.BorderLayout(12, 0));
        pnlAnalytics.setBackground(new java.awt.Color(245, 247, 250));
        pnlAnalytics.setPreferredSize(new java.awt.Dimension(390, 0));
        pnlAnalytics.setLayout(new java.awt.BorderLayout(0, 12));
        pnlRevenue.setBackground(new java.awt.Color(255, 255, 255));
        pnlRevenue.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));
        pnlRevenue.setPreferredSize(new java.awt.Dimension(0, 260));
        pnlRevenue.setLayout(new java.awt.BorderLayout(0, 8));
        lblpnlRevenue.setText("Doanh thu 7 ngày gần nhất");
        lblpnlRevenue.setFont(new java.awt.Font("Segoe UI", 1, 16));
        lblpnlRevenue.setForeground(new java.awt.Color(30, 46, 65));
        pnlRevenue.add(lblpnlRevenue, java.awt.BorderLayout.NORTH);
        pnlRevenueChart.setBackground(new java.awt.Color(255, 255, 255));
        pnlRevenueChart.setLayout(new java.awt.BorderLayout(0, 0));
        pnlRevenueChartPlaceholder.setText("Biểu đồ doanh thu hiển thị khi chạy");
        pnlRevenueChartPlaceholder.setFont(new java.awt.Font("Segoe UI", 0, 13));
        pnlRevenueChartPlaceholder.setForeground(new java.awt.Color(96, 112, 130));
        pnlRevenueChart.add(pnlRevenueChartPlaceholder, java.awt.BorderLayout.CENTER);
        pnlRevenue.add(pnlRevenueChart, java.awt.BorderLayout.CENTER);
        lblRevenueChartNote.setText("Đơn hoàn thành • Đơn vị: nghìn đồng");
        lblRevenueChartNote.setFont(new java.awt.Font("Segoe UI", 0, 11));
        lblRevenueChartNote.setForeground(new java.awt.Color(96, 112, 130));
        pnlRevenue.add(lblRevenueChartNote, java.awt.BorderLayout.SOUTH);
        pnlAnalytics.add(pnlRevenue, java.awt.BorderLayout.NORTH);
        pnlDistribution.setBackground(new java.awt.Color(255, 255, 255));
        pnlDistribution.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));
        pnlDistribution.setLayout(new java.awt.BorderLayout(0, 8));
        lblpnlDistribution.setText("Phân loại đầu sách");
        lblpnlDistribution.setFont(new java.awt.Font("Segoe UI", 1, 16));
        lblpnlDistribution.setForeground(new java.awt.Color(30, 46, 65));
        pnlDistribution.add(lblpnlDistribution, java.awt.BorderLayout.NORTH);
        pnlCategoryChart.setBackground(new java.awt.Color(255, 255, 255));
        pnlCategoryChart.setLayout(new java.awt.BorderLayout(0, 0));
        pnlCategoryChartPlaceholder.setText("Biểu đồ thể loại hiển thị khi chạy");
        pnlCategoryChartPlaceholder.setFont(new java.awt.Font("Segoe UI", 0, 13));
        pnlCategoryChartPlaceholder.setForeground(new java.awt.Color(96, 112, 130));
        pnlCategoryChart.add(pnlCategoryChartPlaceholder, java.awt.BorderLayout.CENTER);
        pnlDistribution.add(pnlCategoryChart, java.awt.BorderLayout.CENTER);
        pnlAnalytics.add(pnlDistribution, java.awt.BorderLayout.CENTER);
        pnlMain.add(pnlAnalytics, java.awt.BorderLayout.WEST);
        pnlOperations.setBackground(new java.awt.Color(245, 247, 250));
        pnlOperations.setLayout(new java.awt.BorderLayout(0, 12));
        pnlRecent.setBackground(new java.awt.Color(255, 255, 255));
        pnlRecent.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));
        pnlRecent.setPreferredSize(new java.awt.Dimension(0, 260));
        pnlRecent.setLayout(new java.awt.BorderLayout(0, 8));
        lblpnlRecent.setText("Đơn hàng gần đây");
        lblpnlRecent.setFont(new java.awt.Font("Segoe UI", 1, 16));
        lblpnlRecent.setForeground(new java.awt.Color(30, 46, 65));
        pnlRecent.add(lblpnlRecent, java.awt.BorderLayout.NORTH);
        tblRecent.setModel(new javax.swing.table.DefaultTableModel(new Object[][]{}, new String[]{"Mã đơn", "Khách hàng", "Ngày đặt", "Tổng (đ)", "Trạng thái"}) { public boolean isCellEditable(int r,int c){return false;} });
        tblRecent.setFont(new java.awt.Font("Segoe UI", 0, 12));
        tblRecent.setRowHeight(27);
        tblRecent.setFillsViewportHeight(true);
        tblRecent.setAutoCreateRowSorter(true);
        spRecent.setViewportView(tblRecent);
        pnlRecent.add(spRecent, java.awt.BorderLayout.CENTER);
        pnlRecentButtons.setBackground(new java.awt.Color(255, 255, 255));
        pnlRecentButtons.setLayout(new java.awt.FlowLayout(2, 0, 0));
        btnOrderDetail.setText("Chi tiết đơn");
        btnOrderDetail.setFont(new java.awt.Font("Segoe UI", 0, 13));
        btnOrderDetail.setBackground(new java.awt.Color(237, 242, 249));
        btnOrderDetail.setForeground(new java.awt.Color(30, 46, 65));
        btnOrderDetail.setFocusPainted(false);
        btnOrderDetail.setBorderPainted(false);
        btnOrderDetail.setOpaque(true);
        btnOrderDetail.setPreferredSize(new java.awt.Dimension(132, 31));
        pnlRecentButtons.add(btnOrderDetail);
        pnlRecent.add(pnlRecentButtons, java.awt.BorderLayout.SOUTH);
        pnlOperations.add(pnlRecent, java.awt.BorderLayout.NORTH);
        pnlManagement.setBackground(new java.awt.Color(245, 247, 250));
        pnlManagement.setLayout(new java.awt.GridLayout(1, 2, 12, 0));
        pnlCategories.setBackground(new java.awt.Color(255, 255, 255));
        pnlCategories.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));
        pnlCategories.setLayout(new java.awt.BorderLayout(0, 8));
        lblpnlCategories.setText("Quản lý thể loại");
        lblpnlCategories.setFont(new java.awt.Font("Segoe UI", 1, 16));
        lblpnlCategories.setForeground(new java.awt.Color(30, 46, 65));
        pnlCategories.add(lblpnlCategories, java.awt.BorderLayout.NORTH);
        tblCategories.setModel(new javax.swing.table.DefaultTableModel(new Object[][]{}, new String[]{"Thể loại", "Sách"}) { public boolean isCellEditable(int r,int c){return false;} });
        tblCategories.setFont(new java.awt.Font("Segoe UI", 0, 12));
        tblCategories.setRowHeight(27);
        tblCategories.setFillsViewportHeight(true);
        tblCategories.setAutoCreateRowSorter(true);
        spCategories.setViewportView(tblCategories);
        pnlCategories.add(spCategories, java.awt.BorderLayout.CENTER);
        pnlCategoryButtons.setBackground(new java.awt.Color(255, 255, 255));
        pnlCategoryButtons.setLayout(new java.awt.FlowLayout(2, 0, 0));
        btnCategories.setText("Xem tất cả");
        btnCategories.setFont(new java.awt.Font("Segoe UI", 0, 13));
        btnCategories.setBackground(new java.awt.Color(237, 242, 249));
        btnCategories.setForeground(new java.awt.Color(30, 46, 65));
        btnCategories.setFocusPainted(false);
        btnCategories.setBorderPainted(false);
        btnCategories.setOpaque(true);
        btnCategories.setPreferredSize(new java.awt.Dimension(132, 31));
        pnlCategoryButtons.add(btnCategories);
        pnlCategories.add(pnlCategoryButtons, java.awt.BorderLayout.SOUTH);
        pnlManagement.add(pnlCategories);
        pnlAccounts.setBackground(new java.awt.Color(255, 255, 255));
        pnlAccounts.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));
        pnlAccounts.setLayout(new java.awt.BorderLayout(0, 8));
        lblpnlAccounts.setText("Quản lý tài khoản");
        lblpnlAccounts.setFont(new java.awt.Font("Segoe UI", 1, 16));
        lblpnlAccounts.setForeground(new java.awt.Color(30, 46, 65));
        pnlAccounts.add(lblpnlAccounts, java.awt.BorderLayout.NORTH);
        pnlAccountBody.setBackground(new java.awt.Color(255, 255, 255));
        pnlAccountBody.setLayout(new java.awt.BorderLayout(0, 6));
        lblAccountSummary.setText("6 tài khoản • 0 bị khóa");
        lblAccountSummary.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblAccountSummary.setForeground(new java.awt.Color(96, 112, 130));
        pnlAccountBody.add(lblAccountSummary, java.awt.BorderLayout.NORTH);
        tblAccounts.setModel(new javax.swing.table.DefaultTableModel(new Object[][]{}, new String[]{"Vai trò", "SL"}) { public boolean isCellEditable(int r,int c){return false;} });
        tblAccounts.setFont(new java.awt.Font("Segoe UI", 0, 12));
        tblAccounts.setRowHeight(27);
        tblAccounts.setFillsViewportHeight(true);
        tblAccounts.setAutoCreateRowSorter(true);
        spAccounts.setViewportView(tblAccounts);
        pnlAccountBody.add(spAccounts, java.awt.BorderLayout.CENTER);
        pnlAccounts.add(pnlAccountBody, java.awt.BorderLayout.CENTER);
        pnlAccountButtons.setBackground(new java.awt.Color(255, 255, 255));
        pnlAccountButtons.setLayout(new java.awt.FlowLayout(2, 0, 0));
        btnAccounts.setText("Xem tài khoản");
        btnAccounts.setFont(new java.awt.Font("Segoe UI", 0, 13));
        btnAccounts.setBackground(new java.awt.Color(237, 242, 249));
        btnAccounts.setForeground(new java.awt.Color(30, 46, 65));
        btnAccounts.setFocusPainted(false);
        btnAccounts.setBorderPainted(false);
        btnAccounts.setOpaque(true);
        btnAccounts.setPreferredSize(new java.awt.Dimension(132, 31));
        pnlAccountButtons.add(btnAccounts);
        pnlAccounts.add(pnlAccountButtons, java.awt.BorderLayout.SOUTH);
        pnlManagement.add(pnlAccounts);
        pnlOperations.add(pnlManagement, java.awt.BorderLayout.CENTER);
        pnlMain.add(pnlOperations, java.awt.BorderLayout.CENTER);
        this.add(pnlMain, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel pnlTop;
    private javax.swing.JPanel pnlHeading;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JPanel pnlKpis;
    private javax.swing.JPanel cardRevenue;
    private javax.swing.JLabel lblRevenueLabel;
    private javax.swing.JLabel lblRevenue;
    private javax.swing.JLabel lblRevenueNote;
    private javax.swing.JPanel cardBooks;
    private javax.swing.JLabel lblBooksLabel;
    private javax.swing.JLabel lblBooks;
    private javax.swing.JLabel lblBooksNote;
    private javax.swing.JPanel cardOrders;
    private javax.swing.JLabel lblOrdersLabel;
    private javax.swing.JLabel lblOrders;
    private javax.swing.JLabel lblOrdersNote;
    private javax.swing.JPanel cardCustomers;
    private javax.swing.JLabel lblCustomersLabel;
    private javax.swing.JLabel lblCustomers;
    private javax.swing.JLabel lblCustomersNote;
    private javax.swing.JPanel pnlMain;
    private javax.swing.JPanel pnlAnalytics;
    private javax.swing.JPanel pnlRevenue;
    private javax.swing.JLabel lblpnlRevenue;
    private javax.swing.JPanel pnlRevenueChart;
    private javax.swing.JLabel pnlRevenueChartPlaceholder;
    private javax.swing.JLabel lblRevenueChartNote;
    private javax.swing.JPanel pnlDistribution;
    private javax.swing.JLabel lblpnlDistribution;
    private javax.swing.JPanel pnlCategoryChart;
    private javax.swing.JLabel pnlCategoryChartPlaceholder;
    private javax.swing.JPanel pnlOperations;
    private javax.swing.JPanel pnlRecent;
    private javax.swing.JLabel lblpnlRecent;
    private javax.swing.JScrollPane spRecent;
    private javax.swing.JTable tblRecent;
    private javax.swing.JPanel pnlRecentButtons;
    private javax.swing.JButton btnOrderDetail;
    private javax.swing.JPanel pnlManagement;
    private javax.swing.JPanel pnlCategories;
    private javax.swing.JLabel lblpnlCategories;
    private javax.swing.JScrollPane spCategories;
    private javax.swing.JTable tblCategories;
    private javax.swing.JPanel pnlCategoryButtons;
    private javax.swing.JButton btnCategories;
    private javax.swing.JPanel pnlAccounts;
    private javax.swing.JLabel lblpnlAccounts;
    private javax.swing.JPanel pnlAccountBody;
    private javax.swing.JLabel lblAccountSummary;
    private javax.swing.JScrollPane spAccounts;
    private javax.swing.JTable tblAccounts;
    private javax.swing.JPanel pnlAccountButtons;
    private javax.swing.JButton btnAccounts;
    // End of variables declaration//GEN-END:variables
}
