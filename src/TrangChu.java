/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.event.MouseInputAdapter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicButtonUI;

/**
 *
 * @author PC
 */

public class TrangChu extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(TrangChu.class.getName());

    private static final int W = 1250, H = 800;
    private static final Color HEADER = new Color(0x10251b), FOREST = new Color(0x264333),
            GOLD = new Color(0xffcc00), PAPER = new Color(0xf8f5f1), WHITE = Color.WHITE;
    private enum Kind { HOME, MENU, SEARCH, EXPLORE, CATEGORY, BUY, HEART, ALL }

    private final DieuHuong dh;
    private HorizontalRow categories;
    private JComponent currentBooks;
    private final java.util.List<JButton> genres = new java.util.ArrayList<>();
    private String selectedGenre;
    private boolean inList;

    private final JPanel noiDung = new JPanel(null) {
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            g.setColor(HEADER);
            g.fillRect(0, 0, W, 100);
            g.setColor(FOREST);
            g.fillRect(0, 100, W, 200);
            g.setColor(new Color(0x222222));
            g.fillRect(0, 750, W, 50);
        }
    };

    public TrangChu(DieuHuong.DuLieu duLieu) {
        initComponents();
        dh = new DieuHuong(duLieu);
        noiDung.setPreferredSize(new Dimension(W, H));
        noiDung.setBackground(PAPER);
        dh.capNhatTrangChu = this::dongBoTim;
        headerAndFooter();
        addRows();
        setContentPane(noiDung);
        setResizable(false);
        pack();
        setLocationRelativeTo(null);
    }

    private void headerAndFooter() {
        label(new JLabel(label2.getText()), "label2", 20,8,210,30, "Georgia",1,FONTS.contains("Georgia")?23:27,0xffffff);
        label(new JLabel(label4.getText()), "label4", 55,38,140,20, "Arial",1,11,0xffcc00);
        jTextField1 = oTimKiem(jTextField1.getText());
        label(jTextField1, "jTextField1", 878,10,200,32, "Arial",0,13,0x000000);
        label(jLabel1, "jLabel1", 40,110,400,25, "Arial",1,12,0xffcc00);
        label(jLabel2, "jLabel2", 40,135,1100,55, "Georgia",1,40,0xffffff);
        label(jLabel3, "jLabel3", 40,190,800,25, "Arial",0,15,0xffffff);
        label(jLabel4, "jLabel4", 40,210,800,25, "Arial",0,15,0xffffff);
        label(jLabel27, "jLabel27", 20,755,350,25, "Arial",1,13,0xffffff);
        label(jLabel28, "jLabel28", 20,780,350,20, "Arial",0,12,0xffffff);
        label(jLabel29, "jLabel29", 400,765,400,30, "Arial",0,12,0xffffff);
        label(jLabel30, "jLabel30", 1000,765,180,30, "Arial",1,13,0xffffff);
        placeButton(jButton6, "jButton6", Kind.SEARCH,1088,10,40,32,12);
        placeButton(btnHome, "btnHome", Kind.HOME,278,54,98,30,13);
        placeButton(btnCategories, "btnCategories", Kind.MENU,382,54,136,30,13);
        placeButton(btnBestsellers, "btnBestsellers", Kind.MENU,529,54,100,30,13);
        placeButton(btnNewArrivals, "btnNewArrivals", Kind.MENU,637,54,178,30,13);
        placeButton(btnTheoDoiDon, "btnTheoDoiDon", Kind.MENU,830,54,152,30,13);
        placeButton(btnYeuThich, "btnYeuThich", Kind.MENU,1000,54,98,30,13);
        placeButton(btnTaiKhoan, "btnTaiKhoan", Kind.MENU,1106,54,98,30,13);
        placeButton(btnKhamPhaSach, "btnKhamPhaSach", Kind.EXPLORE,40,241,190,35,13);
    }

    private void addRows() {
        label(jLabel6, "jLabel6", 20,305,300,40, "Arial",1,23,0x000000);
        label(jLabel5, "jLabel5", 20,455,990,40, "Arial",1,24,0x000000);
        placeButton(btnXemTatCa, "btnXemTatCa", Kind.ALL,1030,460,150,30,12);

        jButton6.addActionListener(e -> runSearch());
        btnXemTatCa.addActionListener(e -> xemTatCa());
        btnKhamPhaSach.addActionListener(e -> navigate(true));
        btnHome.addActionListener(e->navigate(false));
        btnCategories.addActionListener(e->navigate(true));
        btnYeuThich.addActionListener(e->navigate(true,true));
        dh.danhSach.yeuThich.addItemListener(e->updateMenu());
        btnHome.setSelected(true);
        categories = new HorizontalRow("Danh mục sách",350,65,195,14,dh.theLoai.size());
        for (String title:dh.theLoai) {
            int i=genres.size();
            JButton category=button("btnDanhMuc"+(i+1),title,Kind.CATEGORY,16);
            category.addActionListener(e->filter(title));
            categories.addItem(category,i);
            genres.add(category);
        }
        noiDung.add(categories);
        filter(null);
        dh.danhSach.setBounds(0,100,1250,650);
        dh.danhSach.setVisible(false);
        noiDung.add(dh.danhSach);
        jTextField1.setText("");
        jTextField1.setBackground(Color.WHITE);
        jTextField1.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xaaaaaa)),
                BorderFactory.createEmptyBorder(0,6,0,4)));
        jTextField1.getAccessibleContext().setAccessibleName("Tên sách, tác giả hoặc thể loại");
        jTextField1.addActionListener(e->runSearch());
        jTextField1.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { runSearch(); }
            public void removeUpdate(DocumentEvent e) { runSearch(); }
            public void changedUpdate(DocumentEvent e) { runSearch(); }
        });
        dh.danhSach.tatCa.addActionListener(e->jTextField1.setText(""));
    }

    private void runSearch() {
        if(inList) dh.danhSach.tim(jTextField1.getText());
        else filter(selectedGenre);
    }

    private void xemTatCa() {
        jTextField1.setText("");
        filter(null);
        categories.dauHang();
    }

    private void dongBoTim() {
        if (!(currentBooks instanceof HorizontalRow row)) return;
        for (Component c:row.strip.getComponents()) {
            JPanel card=(JPanel)c;
            int ma=(Integer)card.getClientProperty("MaSach");
            JButton heart=(JButton)card.getClientProperty("nutTim");
            heart.setSelected(dh.yeuThich(ma));
            heart.repaint();
        }
    }

    private void navigate(boolean catalog) {
        navigate(catalog,false);
    }

    private void updateMenu() {
        boolean favorites=dh.danhSach.yeuThich.isSelected();
        btnHome.setSelected(!inList);
        btnCategories.setSelected(inList && !favorites);
        btnYeuThich.setSelected(inList && favorites);
    }

    private void navigate(boolean catalog,boolean onlyFavorites) {
        jTextField1.setText("");
        if (catalog) dh.danhSach.datLaiBoLoc(onlyFavorites);
        if (!catalog && !inList) xemTatCa();
        inList=catalog;
        for (Component component:noiDung.getComponents()) {
            if (component.getY()>=100 && component.getY()<750) {
                component.setVisible(component==dh.danhSach ? catalog : !catalog);
            }
        }
        updateMenu();
        noiDung.revalidate();
        noiDung.repaint();
    }

    private void filter(String genre) {
        selectedGenre=genre;
        String keyword=DieuHuong.chuanHoa(jTextField1.getText());
        for (JButton b:genres) b.setSelected(b.getText().equals(genre));
        jLabel5.setText(genre==null?"Sách bán chạy":"Sách bán chạy · "+genre);
        if (currentBooks!=null) noiDung.remove(currentBooks);
        var results=dh.banChay(genre).stream().filter(s->DieuHuong.khop(s,keyword)).toList();
        int count=results.size();
        if(count==0){
            JLabel message=new JLabel(keyword.isEmpty()?"Chưa có sách bán chạy.":"Không tìm thấy sách bán chạy phù hợp.");
            message.setForeground(FOREST);
            message.setFont(font("Arial",0,15));
            message.setBounds(20,505,1160,215);
            currentBooks=message;
        } else {
            HorizontalRow books=new HorizontalRow("Sách bán chạy",505,215,249,21,count);
            for(int i=0;i<count;i++) books.addItem(bookCard(i+1,results.get(i)),i);
            currentBooks=books;
        }
        noiDung.add(currentBooks);
        noiDung.revalidate();
        noiDung.repaint();
    }

    private JPanel bookCard(int i, DieuHuong.Sach s) {
        JPanel card = new JPanel(null);
        card.setName("pnlSach" + i);
        card.setBackground(WHITE);
        card.setBorder(BorderFactory.createLineBorder(new Color(0xdcdcdc)));
        JLabel name = detail(card,"lblTenSach"+i,s.ten(),8,40,16,Font.BOLD);
        name.setToolTipText(s.ten());
        DieuHuong.hienTen(name,s.ten());
        JLabel author = detail(card,"lblTacGia"+i,s.tacGia(),50,20,13,Font.PLAIN);
        JLabel review = detail(card,"lblDanhGia"+i,s.diem().isBlank()?"Chưa đánh giá":"★ "+s.diem(),76,21,14,Font.PLAIN);
        JLabel price = detail(card,"lblGia"+i,DieuHuong.tien(s.gia()),100,30,20,Font.BOLD);
        card.putClientProperty("MaSach",s.ma());
        author.setForeground(new Color(0x505b53));
        review.setForeground(new Color(0x936108));
        review.setFont(new Font("Dialog",0,14));
        price.setForeground(FOREST);
        JButton buy = button("btnMua" + i, "Thêm vào giỏ", Kind.BUY, 13);
        JButton heart = button(i == 1 ? "jButton20" : "btnYeuThich" + i, "♡ Yêu thích", Kind.HEART, 12);
        card.putClientProperty("nutTim",heart);
        heart.setSelected(dh.yeuThich(s.ma()));
        heart.getAccessibleContext().setAccessibleName("Yêu thích, "+s.ten());
        heart.addActionListener(e->dh.doiYeuThich(s));
        buy.setBounds(15, 140, 219, 32);
        heart.setBounds(15, 180, 219, 25);
        card.add(buy);
        card.add(heart);
        return card;
    }

    private JLabel detail(JPanel card, String id, String text, int y, int h, int size, int style) {
        JLabel field = new JLabel(text);
        field.setName(id);
        field.setForeground(Color.BLACK);
        field.setFont(font("Arial", style, size));
        field.setBounds(15, y, 219, h);
        card.add(field);
        return field;
    }

    private JTextField oTimKiem(String text) {
        return new JTextField() {
            @Override protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                if(getDocument().getLength()!=0 || hasFocus())return;
                Graphics2D g=(Graphics2D)graphics.create();
                smooth(g);
                g.setColor(Color.BLACK);
                var fm=g.getFontMetrics();
                g.drawString(text,getInsets().left,(getHeight()+fm.getAscent()-fm.getDescent())/2);
                g.dispose();
            }
        };
    }

    private void label(JComponent c, String id, int x, int y, int w, int h,
                       String family, int style, int size, int rgb) {
        c.setName(id);
        c.setFont(font(family, style, size));
        c.setForeground(new Color(rgb));
        c.setBounds(x, y, w, h);
        noiDung.add(c);
    }

    private void placeButton(JButton b, String id, Kind kind, int x, int y, int w, int h, int size) {
        styleButton(b, id, kind, size);
        b.setBounds(x, y, w, h);
        noiDung.add(b);
    }

    private JButton button(String id, String text, Kind kind, int size) {
        JButton b = new JButton(text);
        styleButton(b, id, kind, size);
        return b;
    }

    private void styleButton(JButton b, String id, Kind kind, int size) {
        b.setName(id);
        b.setUI(new ButtonStyle(kind));
        b.setOpaque(false);
        b.setBorder(BorderFactory.createEmptyBorder());
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setRolloverEnabled(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setFont(font("Arial", Font.BOLD, size));
        if (kind == Kind.SEARCH) b.getAccessibleContext().setAccessibleName("Tìm kiếm sách");
    }

    private static final java.util.List<String> FONTS = java.util.Arrays.asList(
            GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());

    private static Font font(String family, int style, int size) {
        if (!FONTS.contains(family)) {
            if (family.equals("Georgia")) family = FONTS.contains("Liberation Serif") ? "Liberation Serif" : "Serif";
            else family = FONTS.contains("Liberation Sans") ? "Liberation Sans" : "SansSerif";
        }
        return new Font(family, style, size);
    }

    /** Mỗi hàng có vị trí cuộn, thao tác kéo và bộ hẹn giờ riêng. */
    static final class HorizontalRow extends JViewport {
        private static final int WIDTH = 1160;
        private final JPanel strip = new JPanel(null);
        private final int itemWidth, pitch, limit;
        private final Drag drag = new Drag();
        private final Timer timer = new Timer(15, e -> tick());
        private int from, target;
        private long start;

        HorizontalRow(String title, int y, int height, int itemWidth, int gap, int count) {
            this.itemWidth = itemWidth;
            pitch = itemWidth + gap;
            int total = Math.max(WIDTH, count * pitch - gap);
            limit = Math.max(0, total - WIDTH);
            setName(title);
            getAccessibleContext().setAccessibleName(title);
            setBounds(20, y, WIDTH, height);
            setBackground(PAPER);
            setScrollMode(SIMPLE_SCROLL_MODE);
            strip.setBackground(PAPER);
            strip.setPreferredSize(new Dimension(total, height));
            setView(strip);
            setViewSize(strip.getPreferredSize());
            listen(strip);
            bind(KeyEvent.VK_LEFT, () -> slide(next(positionForKey(), -1)));
            bind(KeyEvent.VK_RIGHT, () -> slide(next(positionForKey(), 1)));
            bind(KeyEvent.VK_HOME, () -> slide(0));
            bind(KeyEvent.VK_END, () -> slide(limit));
            addMouseWheelListener(e -> {
                if (e.isShiftDown() && e.getWheelRotation() != 0) {
                    slide(next(positionForKey(), Integer.signum(e.getWheelRotation())));
                    e.consume();
                }
            });
        }

        void addItem(JComponent item, int index) {
            item.setBounds(index * pitch, 0, itemWidth, getHeight());
            strip.add(item);
            listen(item);
        }

        private void listen(Component c) {
            c.addMouseListener(drag);
            c.addMouseMotionListener(drag);
            if (c instanceof JButton) {
                c.addFocusListener(new FocusAdapter() {
                    @Override public void focusGained(FocusEvent e) {
                        if (e.getCause() == FocusEvent.Cause.MOUSE_EVENT || drag.pressed) return;
                        Rectangle bounds = SwingUtilities.convertRectangle(c.getParent(), c.getBounds(), strip);
                        if (bounds.x < x() || bounds.x + bounds.width > x() + WIDTH) {
                            slide((bounds.x / pitch) * pitch);
                        }
                    }
                });
            }
            if (c instanceof Container) {
                for (Component child : ((Container)c).getComponents()) listen(child);
            }
        }

        private void bind(int key, Runnable fn) {
            String cmd = "scroll-" + key;
            getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(KeyStroke.getKeyStroke(key, 0), cmd);
            getActionMap().put(cmd, new AbstractAction() {
                @Override public void actionPerformed(ActionEvent e) { fn.run(); }
            });
        }

        private int x() { return getViewPosition().x; }
        private int positionForKey() { return timer.isRunning() ? target : x(); }
        private int clamp(int value) { return Math.max(0, Math.min(limit, value)); }

        private int next(int value, int direction) {
            if (direction < 0) return Math.max(0, (value - 1) / pitch * pitch);
            return Math.min(limit, (value / pitch + 1) * pitch);
        }

        private int nearest(int value) {
            int left = value / pitch * pitch;
            int right = Math.min(limit, left + pitch);
            return value - left <= right - value ? left : right;
        }

        private void dauHang() {
            timer.stop();
            setViewPosition(new Point(0,0));
        }

        private void slide(int destination) {
            timer.stop();
            from = x();
            target = clamp(destination);
            if (from == target) return;
            start = System.nanoTime();
            timer.start();
        }

        private void tick() {
            double t = Math.min(1.0, (System.nanoTime() - start) / 180_000_000.0);
            int px = target + (int)Math.round((from - target) * Math.pow(1 - t, 3));
            setViewPosition(new Point(px, 0));
            if (t >= 1) timer.stop();
        }

        @Override public void removeNotify() {
            timer.stop();
            super.removeNotify();
        }

        private final class Drag extends MouseInputAdapter {
            private int mouseStart, scrollStart;
            private boolean pressed, moved;
            private AbstractButton origin;

            private int pointerX(MouseEvent e) {
                return SwingUtilities.convertPoint(e.getComponent(), e.getPoint(), HorizontalRow.this).x;
            }

            @Override public void mousePressed(MouseEvent e) {
                if (!SwingUtilities.isLeftMouseButton(e)) return;
                timer.stop();
                pressed = true;
                moved = false;
                mouseStart = pointerX(e);
                scrollStart = x();
                origin = e.getComponent() instanceof AbstractButton ? (AbstractButton)e.getComponent() : null;
            }

            @Override public void mouseDragged(MouseEvent e) {
                if (!pressed) return;
                int distance = mouseStart - pointerX(e);
                if (!moved && Math.abs(distance) < 5) return;
                moved = true;
                // Bỏ kích hoạt trước khi nhả nút để kéo không tạo sự kiện mua/yêu thích.
                if (origin != null) {
                    ButtonModel model = origin.getModel();
                    model.setArmed(false);
                    model.setPressed(false);
                }
                setViewPosition(new Point(clamp(scrollStart + distance), 0));
            }

            @Override public void mouseReleased(MouseEvent e) {
                if (!pressed || !SwingUtilities.isLeftMouseButton(e)) return;
                pressed = false;
                origin = null;
                int delta = x() - scrollStart;
                int stop = nearest(x());
                if (moved && Math.abs(delta) > 22 && stop == scrollStart) {
                    stop = next(scrollStart, Integer.signum(delta));
                }
                slide(stop);
                moved = false;
            }
        }

        @Override protected void paintChildren(Graphics source) {
            super.paintChildren(source);
            Graphics2D g = (Graphics2D)source.create();
            Color clearPaper = new Color(PAPER.getRed(), PAPER.getGreen(), PAPER.getBlue(), 0);
            if (x() % pitch != 0) {
                g.setPaint(new GradientPaint(0, 0, PAPER, 35, 0, clearPaper));
                g.fillRect(0, 0, 35, getHeight());
            }
            if (x() < limit) {
                g.setPaint(new GradientPaint(WIDTH - 41, 0, clearPaper, WIDTH, 0, PAPER));
                g.fillRect(WIDTH - 41, 0, 41, getHeight());
            }
            g.dispose();
        }
    }


    static void smooth(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL,RenderingHints.VALUE_STROKE_PURE);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS,RenderingHints.VALUE_FRACTIONALMETRICS_ON);
    }
    static final class ButtonStyle extends BasicButtonUI {
        private final Kind kind;
        ButtonStyle(Kind kind) { this.kind=kind; }
        private static Color color(int hex) { return new Color(hex); }
        @Override public void paint(Graphics original,JComponent c) {
            JButton b=(JButton)c;
            ButtonModel model=b.getModel();
            boolean down=model.isArmed() && model.isPressed(), over=model.isRollover();
            int w=b.getWidth(),h=b.getHeight();
            Color fill=null, ink=FOREST, line=null;
            float inset=0;
            switch(kind) {
                case HOME:
                case MENU:
                    inset=2;
                    if(down) fill=GOLD;
                    else if(over) fill=color(0x305540);
                    ink=down?HEADER:WHITE;
                    break;
                case SEARCH:
                    fill=down?color(0xb6b600):over?color(0xdcdc02):color(0xcccc00);
                    line=color(0xb1b78b);
                    ink=HEADER;
                    break;
                case EXPLORE:
                    fill=down?color(0xe6b500):over?color(0xffdf55):GOLD;
                    ink=HEADER;
                    break;
                case BUY:
                    fill=down?HEADER:over?color(0x38694d):FOREST;
                    ink=WHITE;
                    break;
                case HEART:
                    if(b.isSelected()&&!down){
                        fill=color(0xfff6f6);
                        ink=color(0x992a3c);
                        line=color(0xd0939d);
                        break;
                    }
                case CATEGORY:
                    if(kind==Kind.CATEGORY && b.isSelected()){fill=FOREST;ink=WHITE;line=FOREST;break;}
                case ALL:
                    fill=down?FOREST:over?color(0xe5f1e9):WHITE;
                    line=down||over?FOREST:kind==Kind.HEART?color(0x9eb6a7):color(0x668674);
                    ink=down?WHITE:FOREST;
                    break;
            }
            Graphics2D g=(Graphics2D)original.create();
            smooth(g);
            float arc=kind==Kind.SEARCH?5:19;
            Shape base=new RoundRectangle2D.Float(inset+.5f,.5f,w-inset*2-1,h-1,arc,arc);
            if(fill!=null){g.setColor(fill);g.fill(base);}
            if(line!=null){g.setColor(line);g.setStroke(new BasicStroke(over?1.45f:1));g.draw(base);}
            if(b.hasFocus()){
                g.setColor(kind==Kind.MENU||kind==Kind.HOME||kind==Kind.BUY?GOLD:HEADER);
                g.setStroke(new BasicStroke(1.5f));
                g.draw(new RoundRectangle2D.Float(inset+3,3,w-2*inset-6,h-6,15,15));
            }
            g.setColor(ink);
            float cy=h*.5f+(down?1:0);
            if(kind==Kind.SEARCH) {
                g.setStroke(new BasicStroke(2,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
                float cx=w*.5f;
                g.draw(new Ellipse2D.Float(cx-7,cy-7,11,11));
                g.draw(new Line2D.Float(cx+2.5f,cy+2.5f,cx+7,cy+7));
            } else {
                boolean heart=kind==Kind.HEART;
                String label=b.getText();
                if (heart && label.startsWith("♡ ")) label=label.substring(2);
                Font f=b.getFont();
                float extra=heart?19:0;
                while(f.getStringBounds(label,g.getFontRenderContext()).getWidth()+extra>w-10 && f.getSize2D()>10)
                    f=f.deriveFont(f.getSize2D()-.25f);
                g.setFont(f);
                FontMetrics fm=g.getFontMetrics();
                float tw=(float)f.getStringBounds(label,g.getFontRenderContext()).getWidth();
                float x=(w-tw-extra)/2;
                if(heart) {
                    Graphics2D icon=(Graphics2D)g.create();
                    icon.translate(x+6.5,cy);
                    icon.setStroke(new BasicStroke(1.4f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
                    Path2D path=new Path2D.Float();
                    path.moveTo(0,5.5);
                    path.curveTo(-2,4,-6.1,1,-6.1,-2);
                    path.curveTo(-6.1,-5.7,-2.1,-6.7,0,-3.7);
                    path.curveTo(2.1,-6.7,6.1,-5.7,6.1,-2);
                    path.curveTo(6.1,1,2,4,0,5.5);
                    path.closePath();
                    if(down || b.isSelected()) icon.fill(path); else icon.draw(path);
                    icon.dispose();
                }
                g.drawString(label,x+extra,cy+(fm.getAscent()-fm.getDescent())/2f);
            }
            g.dispose();
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panel5 = new java.awt.Panel();
        label2 = new java.awt.Label();
        label4 = new java.awt.Label();
        btnHome = new javax.swing.JButton();
        btnCategories = new javax.swing.JButton();
        btnBestsellers = new javax.swing.JButton();
        btnNewArrivals = new javax.swing.JButton();
        btnTheoDoiDon = new javax.swing.JButton();
        jTextField1 = new javax.swing.JTextField();
        jButton6 = new javax.swing.JButton();
        btnTaiKhoan = new javax.swing.JButton();
        btnYeuThich = new javax.swing.JButton();
        panel6 = new java.awt.Panel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        btnKhamPhaSach = new javax.swing.JButton();
        panel7 = new java.awt.Panel();
        btnDanhMuc1 = new javax.swing.JButton();
        btnDanhMuc2 = new javax.swing.JButton();
        btnDanhMuc3 = new javax.swing.JButton();
        btnDanhMuc4 = new javax.swing.JButton();
        btnDanhMuc5 = new javax.swing.JButton();
        btnDanhMuc6 = new javax.swing.JButton();
        jLabel6 = new javax.swing.JLabel();
        panel8 = new java.awt.Panel();
        pnlSach1 = new javax.swing.JPanel();
        lblTenSach1 = new javax.swing.JLabel();
        lblTacGia1 = new javax.swing.JLabel();
        lblDanhGia1 = new javax.swing.JLabel();
        lblGia1 = new javax.swing.JLabel();
        btnMua1 = new javax.swing.JButton();
        jButton20 = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        pnlSach2 = new javax.swing.JPanel();
        lblTenSach2 = new javax.swing.JLabel();
        lblTacGia2 = new javax.swing.JLabel();
        lblDanhGia2 = new javax.swing.JLabel();
        lblGia2 = new javax.swing.JLabel();
        btnMua2 = new javax.swing.JButton();
        btnYeuThich2 = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        pnlSach3 = new javax.swing.JPanel();
        lblTenSach3 = new javax.swing.JLabel();
        lblTacGia3 = new javax.swing.JLabel();
        lblDanhGia3 = new javax.swing.JLabel();
        lblGia3 = new javax.swing.JLabel();
        btnMua3 = new javax.swing.JButton();
        btnYeuThich3 = new javax.swing.JButton();
        jPanel4 = new javax.swing.JPanel();
        pnlSach4 = new javax.swing.JPanel();
        lblTenSach4 = new javax.swing.JLabel();
        lblTacGia4 = new javax.swing.JLabel();
        lblDanhGia4 = new javax.swing.JLabel();
        lblGia4 = new javax.swing.JLabel();
        btnMua4 = new javax.swing.JButton();
        btnYeuThich4 = new javax.swing.JButton();
        jPanel5 = new javax.swing.JPanel();
        pnlSach5 = new javax.swing.JPanel();
        lblTenSach5 = new javax.swing.JLabel();
        lblTacGia5 = new javax.swing.JLabel();
        lblDanhGia5 = new javax.swing.JLabel();
        lblGia5 = new javax.swing.JLabel();
        btnMua5 = new javax.swing.JButton();
        btnYeuThich5 = new javax.swing.JButton();
        jLabel5 = new javax.swing.JLabel();
        btnXemTatCa = new javax.swing.JButton();
        panel9 = new java.awt.Panel();
        jLabel27 = new javax.swing.JLabel();
        jLabel28 = new javax.swing.JLabel();
        jLabel29 = new javax.swing.JLabel();
        jLabel30 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Pages & Puree Trangchu");
        getContentPane().setLayout(null);

        panel5.setBackground(new java.awt.Color(16, 37, 27));
        panel5.setForeground(new java.awt.Color(255, 255, 255));
        panel5.setName("pnlHeader"); // NOI18N
        panel5.setLayout(null);

        label2.setFont(new java.awt.Font("Georgia", 1, 23)); // NOI18N
        label2.setForeground(new java.awt.Color(255, 255, 255));
        label2.setName("lblLogo"); // NOI18N
        label2.setText("Pages & Puree");
        panel5.add(label2);
        label2.setBounds(20, 8, 210, 30);

        label4.setFont(new java.awt.Font("Arial", 1, 11)); // NOI18N
        label4.setForeground(new java.awt.Color(255, 204, 0));
        label4.setName("lblBookstore"); // NOI18N
        label4.setText("BOOKSTORE");
        panel5.add(label4);
        label4.setBounds(55, 38, 140, 20);

        btnHome.setBackground(new java.awt.Color(16, 37, 27));
        btnHome.setFont(new java.awt.Font("Arial", 1, 13)); // NOI18N
        btnHome.setForeground(new java.awt.Color(255, 255, 255));
        btnHome.setText("Trang chủ");
        btnHome.setAlignmentX(0.5F);
        btnHome.setBorderPainted(false);
        btnHome.setContentAreaFilled(false);
        btnHome.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnHome.setFocusPainted(false);
        btnHome.setName("btnHome"); // NOI18N
        panel5.add(btnHome);
        btnHome.setBounds(278, 54, 98, 30);

        btnCategories.setBackground(new java.awt.Color(16, 37, 27));
        btnCategories.setFont(new java.awt.Font("Arial", 1, 13)); // NOI18N
        btnCategories.setForeground(new java.awt.Color(255, 255, 255));
        btnCategories.setText("Danh Sách Sách");
        btnCategories.setBorderPainted(false);
        btnCategories.setContentAreaFilled(false);
        btnCategories.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnCategories.setFocusPainted(false);
        btnCategories.setName("btnCategories"); // NOI18N
        panel5.add(btnCategories);
        btnCategories.setBounds(382, 54, 136, 30);

        btnBestsellers.setBackground(new java.awt.Color(16, 37, 27));
        btnBestsellers.setFont(new java.awt.Font("Arial", 1, 13)); // NOI18N
        btnBestsellers.setForeground(new java.awt.Color(255, 255, 255));
        btnBestsellers.setText("Giỏ hàng");
        btnBestsellers.setBorderPainted(false);
        btnBestsellers.setContentAreaFilled(false);
        btnBestsellers.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnBestsellers.setFocusPainted(false);
        btnBestsellers.setName("btnBestsellers"); // NOI18N
        btnBestsellers.addActionListener(this::btnBestsellersActionPerformed);
        panel5.add(btnBestsellers);
        btnBestsellers.setBounds(529, 54, 100, 30);

        btnNewArrivals.setBackground(new java.awt.Color(16, 37, 27));
        btnNewArrivals.setFont(new java.awt.Font("Arial", 1, 13)); // NOI18N
        btnNewArrivals.setForeground(new java.awt.Color(255, 255, 255));
        btnNewArrivals.setText("Đặt hàng và thanh toán");
        btnNewArrivals.setBorderPainted(false);
        btnNewArrivals.setContentAreaFilled(false);
        btnNewArrivals.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnNewArrivals.setFocusPainted(false);
        btnNewArrivals.setName("btnNewArrivals"); // NOI18N
        panel5.add(btnNewArrivals);
        btnNewArrivals.setBounds(637, 54, 178, 30);

        btnTheoDoiDon.setBackground(new java.awt.Color(16, 37, 27));
        btnTheoDoiDon.setFont(new java.awt.Font("Arial", 1, 13)); // NOI18N
        btnTheoDoiDon.setForeground(new java.awt.Color(255, 255, 255));
        btnTheoDoiDon.setText("Theo dõi đơn hàng");
        btnTheoDoiDon.setBorderPainted(false);
        btnTheoDoiDon.setContentAreaFilled(false);
        btnTheoDoiDon.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnTheoDoiDon.setFocusPainted(false);
        btnTheoDoiDon.setName("btnTheoDoiDon"); // NOI18N
        panel5.add(btnTheoDoiDon);
        btnTheoDoiDon.setBounds(830, 54, 152, 30);

        jTextField1.setFont(new java.awt.Font("Arial", 0, 13)); // NOI18N
        jTextField1.setText("Tìm kiếm sách...");
        jTextField1.setName("txtTimKiem"); // NOI18N
        panel5.add(jTextField1);
        jTextField1.setBounds(878, 10, 200, 32);

        jButton6.setBackground(new java.awt.Color(204, 204, 0));
        jButton6.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jButton6.setText("🔍");
        jButton6.setName("btnTimKiem"); // NOI18N
        panel5.add(jButton6);
        jButton6.setBounds(1088, 10, 40, 32);

        btnTaiKhoan.setBackground(new java.awt.Color(16, 37, 27));
        btnTaiKhoan.setFont(new java.awt.Font("Arial", 1, 13)); // NOI18N
        btnTaiKhoan.setForeground(new java.awt.Color(255, 255, 255));
        btnTaiKhoan.setText("Account");
        btnTaiKhoan.setBorderPainted(false);
        btnTaiKhoan.setContentAreaFilled(false);
        btnTaiKhoan.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnTaiKhoan.setFocusPainted(false);
        btnTaiKhoan.setName("btnTaiKhoan"); // NOI18N
        btnTaiKhoan.addActionListener(this::btnTaiKhoanActionPerformed);
        panel5.add(btnTaiKhoan);
        btnTaiKhoan.setBounds(1106, 54, 98, 30);

        btnYeuThich.setBackground(new java.awt.Color(16, 37, 27));
        btnYeuThich.setFont(new java.awt.Font("Arial", 1, 13)); // NOI18N
        btnYeuThich.setForeground(new java.awt.Color(255, 255, 255));
        btnYeuThich.setText("Yêu thích");
        btnYeuThich.setBorderPainted(false);
        btnYeuThich.setContentAreaFilled(false);
        btnYeuThich.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnYeuThich.setFocusPainted(false);
        btnYeuThich.setName("btnYeuThich"); // NOI18N
        panel5.add(btnYeuThich);
        btnYeuThich.setBounds(1000, 54, 98, 30);


        getContentPane().add(panel5);
        panel5.setBounds(0, 0, 1250, 100);

        panel6.setBackground(new java.awt.Color(38, 67, 51));
        panel6.setName("pnlBanner"); // NOI18N

        jLabel1.setBackground(new java.awt.Color(38, 67, 51));
        jLabel1.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 204, 0));
        jLabel1.setText("WELCOME TO PAGES & PUREE");
        jLabel1.setName("lblWelcome"); // NOI18N

        jLabel2.setBackground(new java.awt.Color(38, 67, 51));
        jLabel2.setFont(new java.awt.Font("Georgia", 1, 40)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("Your Next Chapter Starts Here");
        jLabel2.setName("lblTieuDe"); // NOI18N

        jLabel3.setBackground(new java.awt.Color(38, 67, 51));
        jLabel3.setFont(new java.awt.Font("Arial", 0, 15)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText("Khám phá hàng nghìn cuốn sách thuộc nhiều thể loại.");
        jLabel3.setName("lblMoTa1"); // NOI18N

        jLabel4.setBackground(new java.awt.Color(38, 67, 51));
        jLabel4.setFont(new java.awt.Font("Arial", 0, 15)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setText("Tìm những câu chuyện truyền cảm hứng cho bạn.");
        jLabel4.setName("lblMoTa2"); // NOI18N

        btnKhamPhaSach.setBackground(new java.awt.Color(255, 204, 0));
        btnKhamPhaSach.setFont(new java.awt.Font("Arial", 1, 13)); // NOI18N
        btnKhamPhaSach.setText("KHÁM PHÁ SÁCH");
        btnKhamPhaSach.setName("btnKhamPha"); // NOI18N

        javax.swing.GroupLayout panel6Layout = new javax.swing.GroupLayout(panel6);
        panel6.setLayout(panel6Layout);
        panel6Layout.setHorizontalGroup(
            panel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel6Layout.createSequentialGroup()
                .addGap(40, 40, 40)
                .addGroup(panel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 400, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 1100, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 800, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 800, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnKhamPhaSach, javax.swing.GroupLayout.PREFERRED_SIZE, 190, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );
        panel6Layout.setVerticalGroup(
            panel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel6Layout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(panel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(panel6Layout.createSequentialGroup()
                        .addGap(20, 20, 20)
                        .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnKhamPhaSach, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        getContentPane().add(panel6);
        panel6.setBounds(0, 100, 1250, 200);

        panel7.setBackground(new java.awt.Color(248, 245, 241));

        btnDanhMuc1.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N
        btnDanhMuc1.setForeground(new java.awt.Color(16, 37, 27));
        btnDanhMuc1.setText("Văn học");
        btnDanhMuc1.setToolTipText("");
        btnDanhMuc1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        btnDanhMuc1.setFocusPainted(false);

        btnDanhMuc2.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N
        btnDanhMuc2.setForeground(new java.awt.Color(16, 37, 27));
        btnDanhMuc2.setText("Kinh tế");
        btnDanhMuc2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        btnDanhMuc2.setFocusPainted(false);

        btnDanhMuc3.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N
        btnDanhMuc3.setForeground(new java.awt.Color(16, 37, 27));
        btnDanhMuc3.setText("Công nghệ");
        btnDanhMuc3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        btnDanhMuc3.setFocusPainted(false);
        btnDanhMuc3.setName("btnCongNghe"); // NOI18N

        btnDanhMuc4.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N
        btnDanhMuc4.setForeground(new java.awt.Color(16, 37, 27));
        btnDanhMuc4.setText("Kỹ năng sống");
        btnDanhMuc4.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        btnDanhMuc4.setFocusPainted(false);
        btnDanhMuc4.setName("btnKyNang"); // NOI18N

        btnDanhMuc5.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N
        btnDanhMuc5.setForeground(new java.awt.Color(16, 37, 27));
        btnDanhMuc5.setText("Thiếu nhi");
        btnDanhMuc5.setToolTipText("");
        btnDanhMuc5.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        btnDanhMuc5.setFocusPainted(false);
        btnDanhMuc5.setName("btnThieuNhi"); // NOI18N

        btnDanhMuc6.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N
        btnDanhMuc6.setForeground(new java.awt.Color(16, 37, 27));
        btnDanhMuc6.setText("Lịch sử");
        btnDanhMuc6.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        btnDanhMuc6.setFocusPainted(false);
        btnDanhMuc6.setName("btnLichSu"); // NOI18N

        jLabel6.setBackground(new java.awt.Color(248, 245, 241));
        jLabel6.setFont(new java.awt.Font("Arial", 1, 23)); // NOI18N
        jLabel6.setText("Danh mục sách");
        jLabel6.setName("lblDanhMuc"); // NOI18N

        javax.swing.GroupLayout panel7Layout = new javax.swing.GroupLayout(panel7);
        panel7.setLayout(panel7Layout);
        panel7Layout.setHorizontalGroup(
            panel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel7Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(panel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(panel7Layout.createSequentialGroup()
                        .addComponent(btnDanhMuc1, javax.swing.GroupLayout.PREFERRED_SIZE, 185, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(btnDanhMuc2, javax.swing.GroupLayout.PREFERRED_SIZE, 185, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(btnDanhMuc3, javax.swing.GroupLayout.PREFERRED_SIZE, 185, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(btnDanhMuc4, javax.swing.GroupLayout.PREFERRED_SIZE, 185, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(btnDanhMuc5, javax.swing.GroupLayout.PREFERRED_SIZE, 185, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(btnDanhMuc6, javax.swing.GroupLayout.PREFERRED_SIZE, 185, javax.swing.GroupLayout.PREFERRED_SIZE))))
        );
        panel7Layout.setVerticalGroup(
            panel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel7Layout.createSequentialGroup()
                .addGap(5, 5, 5)
                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addGroup(panel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnDanhMuc1, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnDanhMuc2, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnDanhMuc3, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnDanhMuc4, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnDanhMuc5, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnDanhMuc6, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );

        getContentPane().add(panel7);
        panel7.setBounds(0, 300, 1250, 150);

        panel8.setBackground(new java.awt.Color(248, 245, 241));
        panel8.setName("pnlSachBanChay"); // NOI18N
        panel8.setLayout(null);

        pnlSach1.setBackground(new java.awt.Color(255, 255, 255));
        pnlSach1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 220, 220)));
        pnlSach1.setName("pnlSach1"); // NOI18N
        pnlSach1.setLayout(null);

        lblTenSach1.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N
        lblTenSach1.setText("jLabel7");
        lblTenSach1.setName("lblTenSach1"); // NOI18N
        pnlSach1.add(lblTenSach1);
        lblTenSach1.setBounds(15, 10, 190, 30);

        lblTacGia1.setFont(new java.awt.Font("Arial", 0, 13)); // NOI18N
        lblTacGia1.setText("jLabel8");
        lblTacGia1.setName("lblTacGia1"); // NOI18N
        pnlSach1.add(lblTacGia1);
        lblTacGia1.setBounds(15, 40, 190, 25);

        lblDanhGia1.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        lblDanhGia1.setText("jLabel9");
        lblDanhGia1.setName("lblDanhGia1"); // NOI18N
        pnlSach1.add(lblDanhGia1);
        lblDanhGia1.setBounds(15, 70, 190, 25);

        lblGia1.setFont(new java.awt.Font("Arial", 1, 20)); // NOI18N
        lblGia1.setText("jLabel10");
        lblGia1.setName("lblGia1"); // NOI18N
        pnlSach1.add(lblGia1);
        lblGia1.setBounds(15, 100, 190, 30);

        btnMua1.setFont(new java.awt.Font("Arial", 1, 13)); // NOI18N
        btnMua1.setText("Thêm vào giỏ");
        btnMua1.setName("btnMua1"); // NOI18N
        btnMua1.addActionListener(this::btnMua1ActionPerformed);
        pnlSach1.add(btnMua1);
        btnMua1.setBounds(15, 140, 170, 32);

        jButton20.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jButton20.setText("♡ Yêu thích");
        jButton20.setName("btnYeuThich1"); // NOI18N
        pnlSach1.add(jButton20);
        jButton20.setBounds(15, 180, 170, 25);

        panel8.add(pnlSach1);
        pnlSach1.setBounds(20, 55, 200, 215);

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 220, 220)));
        jPanel2.setName("pnlSach2"); // NOI18N

        pnlSach2.setBackground(new java.awt.Color(255, 255, 255));
        pnlSach2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 220, 220)));
        pnlSach2.setName("pnlSach1"); // NOI18N
        pnlSach2.setLayout(null);

        lblTenSach2.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N
        lblTenSach2.setText("jLabel11");
        lblTenSach2.setName("lblTenSach2"); // NOI18N
        pnlSach2.add(lblTenSach2);
        lblTenSach2.setBounds(15, 10, 190, 30);

        lblTacGia2.setFont(new java.awt.Font("Arial", 0, 13)); // NOI18N
        lblTacGia2.setText("jLabel12");
        lblTacGia2.setName("lblTacGia2"); // NOI18N
        pnlSach2.add(lblTacGia2);
        lblTacGia2.setBounds(15, 40, 190, 25);

        lblDanhGia2.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        lblDanhGia2.setText("jLabel13");
        lblDanhGia2.setName("lblTacGia2"); // NOI18N
        pnlSach2.add(lblDanhGia2);
        lblDanhGia2.setBounds(15, 70, 190, 25);

        lblGia2.setFont(new java.awt.Font("Arial", 1, 20)); // NOI18N
        lblGia2.setText("jLabel14");
        lblGia2.setName("lblGia2"); // NOI18N
        pnlSach2.add(lblGia2);
        lblGia2.setBounds(15, 100, 190, 30);

        btnMua2.setFont(new java.awt.Font("Arial", 1, 13)); // NOI18N
        btnMua2.setText("Thêm vào giỏ");
        btnMua2.setName("btnMua2"); // NOI18N
        btnMua2.addActionListener(this::btnMua2ActionPerformed);
        pnlSach2.add(btnMua2);
        btnMua2.setBounds(15, 140, 170, 32);

        btnYeuThich2.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        btnYeuThich2.setText("♡ Yêu thích");
        btnYeuThich2.setName("btnYeuThich2"); // NOI18N
        pnlSach2.add(btnYeuThich2);
        btnYeuThich2.setBounds(15, 180, 170, 25);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 200, Short.MAX_VALUE)
            .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel2Layout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(pnlSach2, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 215, Short.MAX_VALUE)
            .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel2Layout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(pnlSach2, javax.swing.GroupLayout.PREFERRED_SIZE, 215, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );

        panel8.add(jPanel2);
        jPanel2.setBounds(255, 55, 200, 215);

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 220, 220)));
        jPanel3.setName("pnlSach3"); // NOI18N

        pnlSach3.setBackground(new java.awt.Color(255, 255, 255));
        pnlSach3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 220, 220)));
        pnlSach3.setName("pnlSach1"); // NOI18N
        pnlSach3.setLayout(null);

        lblTenSach3.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N
        lblTenSach3.setText("jLabel15");
        lblTenSach3.setName("lblTenSach3"); // NOI18N
        pnlSach3.add(lblTenSach3);
        lblTenSach3.setBounds(15, 10, 190, 30);

        lblTacGia3.setFont(new java.awt.Font("Arial", 0, 13)); // NOI18N
        lblTacGia3.setText("jLabel16");
        lblTacGia3.setToolTipText("");
        lblTacGia3.setName("lblTacGia3"); // NOI18N
        pnlSach3.add(lblTacGia3);
        lblTacGia3.setBounds(15, 40, 190, 25);

        lblDanhGia3.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        lblDanhGia3.setText("jLabel17");
        lblDanhGia3.setName("lblDanhGia3"); // NOI18N
        pnlSach3.add(lblDanhGia3);
        lblDanhGia3.setBounds(15, 70, 190, 25);

        lblGia3.setFont(new java.awt.Font("Arial", 1, 20)); // NOI18N
        lblGia3.setText("jLabel18");
        lblGia3.setName("lblGia3"); // NOI18N
        pnlSach3.add(lblGia3);
        lblGia3.setBounds(15, 100, 190, 30);

        btnMua3.setFont(new java.awt.Font("Arial", 1, 13)); // NOI18N
        btnMua3.setText("Thêm vào giỏ");
        btnMua3.setName("btnMua3"); // NOI18N
        btnMua3.addActionListener(this::btnMua3ActionPerformed);
        pnlSach3.add(btnMua3);
        btnMua3.setBounds(15, 140, 170, 32);

        btnYeuThich3.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        btnYeuThich3.setText("♡ Yêu thích");
        btnYeuThich3.setName("btnYeuThich3"); // NOI18N
        pnlSach3.add(btnYeuThich3);
        btnYeuThich3.setBounds(15, 180, 170, 25);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 200, Short.MAX_VALUE)
            .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel3Layout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(pnlSach3, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 215, Short.MAX_VALUE)
            .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel3Layout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(pnlSach3, javax.swing.GroupLayout.PREFERRED_SIZE, 215, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );

        panel8.add(jPanel3);
        jPanel3.setBounds(490, 55, 200, 215);

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));
        jPanel4.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 220, 220)));
        jPanel4.setName("pnlSach4"); // NOI18N

        pnlSach4.setBackground(new java.awt.Color(255, 255, 255));
        pnlSach4.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 220, 220)));
        pnlSach4.setName("pnlSach1"); // NOI18N
        pnlSach4.setLayout(null);

        lblTenSach4.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N
        lblTenSach4.setText("jLabel19");
        lblTenSach4.setName("lblTenSach4"); // NOI18N
        pnlSach4.add(lblTenSach4);
        lblTenSach4.setBounds(15, 10, 190, 30);

        lblTacGia4.setFont(new java.awt.Font("Arial", 0, 13)); // NOI18N
        lblTacGia4.setText("jLabel20");
        lblTacGia4.setName("lblTacGia4"); // NOI18N
        pnlSach4.add(lblTacGia4);
        lblTacGia4.setBounds(15, 40, 190, 25);

        lblDanhGia4.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        lblDanhGia4.setText("jLabel21");
        lblDanhGia4.setName("lblDanhGia4"); // NOI18N
        pnlSach4.add(lblDanhGia4);
        lblDanhGia4.setBounds(15, 70, 190, 25);

        lblGia4.setFont(new java.awt.Font("Arial", 1, 20)); // NOI18N
        lblGia4.setText("jLabel22");
        lblGia4.setName("lblGia4"); // NOI18N
        pnlSach4.add(lblGia4);
        lblGia4.setBounds(15, 100, 190, 30);

        btnMua4.setFont(new java.awt.Font("Arial", 1, 13)); // NOI18N
        btnMua4.setText("Thêm vào giỏ");
        btnMua4.setName("btnMua4"); // NOI18N
        btnMua4.addActionListener(this::btnMua4ActionPerformed);
        pnlSach4.add(btnMua4);
        btnMua4.setBounds(15, 140, 170, 32);

        btnYeuThich4.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        btnYeuThich4.setText("♡ Yêu thích");
        btnYeuThich4.setName("btnYeuThich4"); // NOI18N
        pnlSach4.add(btnYeuThich4);
        btnYeuThich4.setBounds(15, 180, 170, 25);

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 200, Short.MAX_VALUE)
            .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel4Layout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(pnlSach4, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 215, Short.MAX_VALUE)
            .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel4Layout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(pnlSach4, javax.swing.GroupLayout.PREFERRED_SIZE, 215, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );

        panel8.add(jPanel4);
        jPanel4.setBounds(725, 55, 200, 215);

        jPanel5.setBackground(new java.awt.Color(255, 255, 255));
        jPanel5.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 220, 220)));
        jPanel5.setName("pnlSach5"); // NOI18N

        pnlSach5.setBackground(new java.awt.Color(255, 255, 255));
        pnlSach5.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 220, 220)));
        pnlSach5.setName("pnlSach1"); // NOI18N
        pnlSach5.setLayout(null);

        lblTenSach5.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N
        lblTenSach5.setText("jLabel23");
        lblTenSach5.setName("lblTenSach5"); // NOI18N
        pnlSach5.add(lblTenSach5);
        lblTenSach5.setBounds(15, 10, 190, 30);

        lblTacGia5.setFont(new java.awt.Font("Arial", 0, 13)); // NOI18N
        lblTacGia5.setText("jLabel24");
        lblTacGia5.setName("lblTacGia5"); // NOI18N
        pnlSach5.add(lblTacGia5);
        lblTacGia5.setBounds(15, 40, 190, 25);

        lblDanhGia5.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        lblDanhGia5.setText("jLabel25");
        lblDanhGia5.setName("lblDanhGia5"); // NOI18N
        pnlSach5.add(lblDanhGia5);
        lblDanhGia5.setBounds(15, 70, 190, 25);

        lblGia5.setFont(new java.awt.Font("Arial", 1, 20)); // NOI18N
        lblGia5.setText("jLabel26");
        lblGia5.setName("lblGia5"); // NOI18N
        pnlSach5.add(lblGia5);
        lblGia5.setBounds(15, 100, 190, 30);

        btnMua5.setFont(new java.awt.Font("Arial", 1, 13)); // NOI18N
        btnMua5.setText("Thêm vào giỏ");
        btnMua5.setName("btnMua5"); // NOI18N
        btnMua5.addActionListener(this::btnMua5ActionPerformed);
        pnlSach5.add(btnMua5);
        btnMua5.setBounds(15, 140, 170, 32);

        btnYeuThich5.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        btnYeuThich5.setText("♡ Yêu thích");
        btnYeuThich5.setName("btnYeuThich5"); // NOI18N
        pnlSach5.add(btnYeuThich5);
        btnYeuThich5.setBounds(15, 180, 170, 25);

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 200, Short.MAX_VALUE)
            .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel5Layout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(pnlSach5, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 215, Short.MAX_VALUE)
            .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel5Layout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(pnlSach5, javax.swing.GroupLayout.PREFERRED_SIZE, 215, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );

        panel8.add(jPanel5);
        jPanel5.setBounds(960, 55, 200, 215);

        jLabel5.setFont(new java.awt.Font("Arial", 1, 24)); // NOI18N
        jLabel5.setText("Sách bán chạy");
        jLabel5.setName("lblSachBanChay"); // NOI18N
        panel8.add(jLabel5);
        jLabel5.setBounds(20, 5, 300, 40);

        btnXemTatCa.setBackground(new java.awt.Color(248, 245, 241));
        btnXemTatCa.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        btnXemTatCa.setText("Xem tất cả -->");
        btnXemTatCa.setBorderPainted(false);
        btnXemTatCa.setFocusPainted(false);
        btnXemTatCa.setName("lblGia2"); // NOI18N
        panel8.add(btnXemTatCa);
        btnXemTatCa.setBounds(1030, 10, 150, 30);

        getContentPane().add(panel8);
        panel8.setBounds(0, 450, 1250, 300);

        panel9.setBackground(new java.awt.Color(34, 34, 34));
        panel9.setName("pnlFooter"); // NOI18N
        panel9.setLayout(null);

        jLabel27.setBackground(new java.awt.Color(0, 0, 0));
        jLabel27.setFont(new java.awt.Font("Arial", 1, 13)); // NOI18N
        jLabel27.setForeground(new java.awt.Color(255, 255, 255));
        jLabel27.setText("Pages & Puree - BookStore");
        jLabel27.setName("lblTenCuaHang"); // NOI18N
        panel9.add(jLabel27);
        jLabel27.setBounds(20, 5, 350, 25);

        jLabel28.setBackground(java.awt.Color.black);
        jLabel28.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jLabel28.setForeground(new java.awt.Color(255, 255, 255));
        jLabel28.setText("Nhà sách trực tuyến");
        jLabel28.setName("lblGioiThieu"); // NOI18N
        panel9.add(jLabel28);
        jLabel28.setBounds(20, 30, 350, 20);

        jLabel29.setBackground(java.awt.Color.black);
        jLabel29.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jLabel29.setForeground(new java.awt.Color(255, 255, 255));
        jLabel29.setText("Liên hệ: bookstore2006@gmail.com");
        jLabel29.setName("lblLienHe"); // NOI18N
        panel9.add(jLabel29);
        jLabel29.setBounds(400, 15, 400, 30);

        jLabel30.setBackground(java.awt.Color.black);
        jLabel30.setFont(new java.awt.Font("Arial", 1, 13)); // NOI18N
        jLabel30.setForeground(new java.awt.Color(255, 255, 255));
        jLabel30.setText("@2006BookStore");
        jLabel30.setName("lblBanQuyen"); // NOI18N
        panel9.add(jLabel30);
        jLabel30.setBounds(1000, 15, 180, 30);

        getContentPane().add(panel9);
        panel9.setBounds(0, 750, 1250, 50);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnMua1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMua1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnMua1ActionPerformed

    private void btnMua2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMua2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnMua2ActionPerformed

    private void btnMua3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMua3ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnMua3ActionPerformed

    private void btnMua4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMua4ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnMua4ActionPerformed

    private void btnMua5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMua5ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnMua5ActionPerformed

    private void btnBestsellersActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBestsellersActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnBestsellersActionPerformed

    private void btnTaiKhoanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTaiKhoanActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnTaiKhoanActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        try {
    DieuHuong.DuLieu duLieu = DieuHuong.taiDuLieu();

    EventQueue.invokeLater(() ->
        new TrangChu(duLieu).setVisible(true)
    );

} catch (SQLException ex) {
    EventQueue.invokeLater(() ->
        JOptionPane.showMessageDialog(
            null,
            "Không thể đọc dữ liệu từ WebsiteBanSach.\n"
            + ex.getMessage(),
            "WebsiteBanSach",
            JOptionPane.ERROR_MESSAGE
        )
    );
}
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBestsellers;
    private javax.swing.JButton btnCategories;
    private javax.swing.JButton btnDanhMuc1;
    private javax.swing.JButton btnDanhMuc2;
    private javax.swing.JButton btnDanhMuc3;
    private javax.swing.JButton btnDanhMuc4;
    private javax.swing.JButton btnDanhMuc5;
    private javax.swing.JButton btnDanhMuc6;
    private javax.swing.JButton btnHome;
    private javax.swing.JButton btnKhamPhaSach;
    private javax.swing.JButton btnMua1;
    private javax.swing.JButton btnMua2;
    private javax.swing.JButton btnMua3;
    private javax.swing.JButton btnMua4;
    private javax.swing.JButton btnMua5;
    private javax.swing.JButton btnNewArrivals;
    private javax.swing.JButton btnTaiKhoan;
    private javax.swing.JButton btnTheoDoiDon;
    private javax.swing.JButton btnXemTatCa;
    private javax.swing.JButton btnYeuThich;
    private javax.swing.JButton btnYeuThich2;
    private javax.swing.JButton btnYeuThich3;
    private javax.swing.JButton btnYeuThich4;
    private javax.swing.JButton btnYeuThich5;
    private javax.swing.JButton jButton20;
    private javax.swing.JButton jButton6;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel29;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel30;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JTextField jTextField1;
    private java.awt.Label label2;
    private java.awt.Label label4;
    private javax.swing.JLabel lblDanhGia1;
    private javax.swing.JLabel lblDanhGia2;
    private javax.swing.JLabel lblDanhGia3;
    private javax.swing.JLabel lblDanhGia4;
    private javax.swing.JLabel lblDanhGia5;
    private javax.swing.JLabel lblGia1;
    private javax.swing.JLabel lblGia2;
    private javax.swing.JLabel lblGia3;
    private javax.swing.JLabel lblGia4;
    private javax.swing.JLabel lblGia5;
    private javax.swing.JLabel lblTacGia1;
    private javax.swing.JLabel lblTacGia2;
    private javax.swing.JLabel lblTacGia3;
    private javax.swing.JLabel lblTacGia4;
    private javax.swing.JLabel lblTacGia5;
    private javax.swing.JLabel lblTenSach1;
    private javax.swing.JLabel lblTenSach2;
    private javax.swing.JLabel lblTenSach3;
    private javax.swing.JLabel lblTenSach4;
    private javax.swing.JLabel lblTenSach5;
    private java.awt.Panel panel5;
    private java.awt.Panel panel6;
    private java.awt.Panel panel7;
    private java.awt.Panel panel8;
    private java.awt.Panel panel9;
    private javax.swing.JPanel pnlSach1;
    private javax.swing.JPanel pnlSach2;
    private javax.swing.JPanel pnlSach3;
    private javax.swing.JPanel pnlSach4;
    private javax.swing.JPanel pnlSach5;
    // End of variables declaration//GEN-END:variables
}
