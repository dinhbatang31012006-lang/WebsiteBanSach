import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.Collections;
import java.util.Map;
import javax.swing.*;
import javax.swing.event.MouseInputAdapter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicButtonUI;

/**
 * Bản thử F8. Trong NetBeans, TrangChu truyền vào các điều khiển của form.
 * Có thể chạy riêng lớp này để xem giao diện mà không cần các màn hình khác.
 */
public final class TrangChuF7 extends JPanel {
    private static final int W = 1250, H = 800;
    private static final Color HEADER = new Color(0x10251b), FOREST = new Color(0x264333),
            GOLD = new Color(0xffcc00), PAPER = new Color(0xf8f5f1), WHITE = Color.WHITE;
    private enum Kind { HOME, MENU, SEARCH, EXPLORE, CATEGORY, BUY, HEART, ALL }
    private final Map<String, JComponent> controls;

    public TrangChuF7() {
        this(Collections.emptyMap());
    }

    TrangChuF7(Map<String, JComponent> controls) {
        super(null);
        this.controls = controls;
        setPreferredSize(new Dimension(W, H));
        setBackground(PAPER);
        dh.capNhatTrangChu = this::dongBoTim;
        headerAndFooter();
        addRows();
    }

    private void headerAndFooter() {
        label("label2", "Pages & Puree", 20,8,210,30, "Georgia",1,FONTS.contains("Georgia")?23:27,0xffffff);
        label("label4", "BOOKSTORE", 55,38,140,20, "Arial",1,11,0xffcc00);
        label("jTextField1", "Tìm kiếm sách...", 878,10,200,32, "Arial",0,13,0x000000);
        label("jLabel1", "WELCOME TO PAGES & PUREE", 40,110,400,25, "Arial",1,12,0xffcc00);
        label("jLabel2", "Your Next Chapter Starts Here", 40,135,1100,55, "Georgia",1,40,0xffffff);
        label("jLabel3", "Khám phá hàng nghìn cuốn sách thuộc nhiều thể loại.", 40,190,800,25, "Arial",0,15,0xffffff);
        label("jLabel4", "Tìm những câu chuyện truyền cảm hứng cho bạn.", 40,210,800,25, "Arial",0,15,0xffffff);
        label("jLabel27", "Pages & Puree - BookStore", 20,755,350,25, "Arial",1,13,0xffffff);
        label("jLabel28", "Nhà sách trực tuyến", 20,780,350,20, "Arial",0,12,0xffffff);
        label("jLabel29", "Liên hệ: bookstore2006@gmail.com", 400,765,400,30, "Arial",0,12,0xffffff);
        label("jLabel30", "@2006BookStore", 1000,765,180,30, "Arial",1,13,0xffffff);
        placeButton("jButton6","🔍",Kind.SEARCH,1088,10,40,32,12);
        placeButton("btnHome","Trang chủ",Kind.HOME,278,54,98,30,13);
        placeButton("btnCategories","Danh Sách Sách",Kind.MENU,382,54,136,30,13);
        placeButton("btnBestsellers","Giỏ hàng",Kind.MENU,529,54,100,30,13);
        placeButton("btnNewArrivals","Đặt hàng và thanh toán",Kind.MENU,637,54,178,30,13);
        placeButton("btnTheoDoiDon","Theo dõi đơn hàng",Kind.MENU,830,54,152,30,13);
        placeButton("btnYeuThich","Yêu thích",Kind.MENU,1000,54,98,30,13);
        placeButton("btnTaiKhoan","Account",Kind.MENU,1106,54,98,30,13);
        placeButton("btnKhamPhaSach","KHÁM PHÁ SÁCH",Kind.EXPLORE,40,241,190,35,13);
    }

    private HorizontalRow categories;
    private JComponent currentBooks;
    private final DieuHuong dh = new DieuHuong();
    private final java.util.List<JButton> genres = new java.util.ArrayList<>();
    private JLabel bestHeading;
    private JButton menuHome, menuList, menuFavorites;
    private JTextField search;
    private String selectedGenre;
    private boolean inList;

    private void addRows() {
        label("jLabel6", "Danh mục sách", 20,305,300,40, "Arial",1,23,0x000000);
        label("jLabel5", "Sách bán chạy", 20,455,990,40, "Arial",1,24,0x000000);
        placeButton("btnXemTatCa","Xem tất cả -->",Kind.ALL,1030,460,150,30,12);
        for (Component c:getComponents()) {
            switch(c.getName()){
                case "btnHome" -> menuHome=(JButton)c;
                case "btnCategories" -> menuList=(JButton)c;
                case "btnYeuThich" -> menuFavorites=(JButton)c;
                case "jTextField1" -> search=(JTextField)c;
                case "jButton6" -> ((JButton)c).addActionListener(e->runSearch());
                case "jLabel5" -> bestHeading=(JLabel)c;
                case "btnXemTatCa" -> ((JButton)c).addActionListener(e->xemTatCa());
                case "btnKhamPhaSach" -> ((JButton)c).addActionListener(e->navigate(true));
            }
        }
        menuHome.addActionListener(e->navigate(false));
        menuList.addActionListener(e->navigate(true));
        menuFavorites.addActionListener(e->navigate(true,true));
        dh.danhSach.yeuThich.addItemListener(e->updateMenu());
        menuHome.setSelected(true);
        categories = new HorizontalRow("Danh mục sách",350,65,195,14,dh.theLoai.size());
        for (String title:dh.theLoai) {
            int i=genres.size();
            JButton category=button("btnDanhMuc"+(i+1),title,Kind.CATEGORY,16);
            category.addActionListener(e->filter(title));
            categories.addItem(category,i);
            genres.add(category);
        }
        add(categories);
        filter(null);
        dh.danhSach.setBounds(0,100,1250,650);
        dh.danhSach.setVisible(false);
        add(dh.danhSach);
        search.setText("");
        search.setBackground(Color.WHITE);
        search.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xaaaaaa)),
                BorderFactory.createEmptyBorder(0,6,0,4)));
        search.getAccessibleContext().setAccessibleName("Tên sách, tác giả hoặc thể loại");
        search.addActionListener(e->runSearch());
        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { runSearch(); }
            public void removeUpdate(DocumentEvent e) { runSearch(); }
            public void changedUpdate(DocumentEvent e) { runSearch(); }
        });
        dh.danhSach.tatCa.addActionListener(e->search.setText(""));
    }

    private void runSearch() {
        if(inList) dh.danhSach.tim(search.getText());
        else filter(selectedGenre);
    }

    private void xemTatCa() {
        search.setText("");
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
        menuHome.setSelected(!inList);
        menuList.setSelected(inList && !favorites);
        menuFavorites.setSelected(inList && favorites);
    }

    private void navigate(boolean catalog,boolean onlyFavorites) {
        search.setText("");
        if (catalog) dh.danhSach.datLaiBoLoc(onlyFavorites);
        if (!catalog && !inList) xemTatCa();
        inList=catalog;
        for (Component component:getComponents()) {
            if (component.getY()>=100 && component.getY()<750) {
                component.setVisible(component==dh.danhSach ? catalog : !catalog);
            }
        }
        updateMenu();
        revalidate();
        repaint();
    }

    private void filter(String genre) {
        selectedGenre=genre;
        String keyword=DieuHuong.chuanHoa(search.getText());
        for (JButton b:genres) b.setSelected(b.getText().equals(genre));
        bestHeading.setText(genre==null?"Sách bán chạy":"Sách bán chạy · "+genre);
        if (currentBooks!=null) remove(currentBooks);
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
        add(currentBooks);
        revalidate();
        repaint();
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
        JLabel field = controls.containsKey(id) ? (JLabel) controls.get(id) : new JLabel(text);
        field.setName(id);
        field.setForeground(Color.BLACK);
        field.setFont(font("Arial", style, size));
        field.setBounds(15, y, 219, h);
        card.add(field);
        return field;
    }

    private void label(String id, String text, int x, int y, int w, int h,
                       String family, int style, int size, int rgb) {
        JComponent c = controls.get(id);
        if (c == null) c = id.equals("jTextField1") ? new JTextField() {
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
        } : new JLabel(text);
        c.setName(id);
        c.setFont(font(family, style, size));
        c.setForeground(new Color(rgb));
        c.setBounds(x, y, w, h);
        add(c);
    }

    private void placeButton(String id, String text, Kind kind, int x, int y, int w, int h, int size) {
        JButton b = button(id, text, kind, size);
        b.setBounds(x, y, w, h);
        add(b);
    }

    private JButton button(String id, String text, Kind kind, int size) {
        JButton b = controls.containsKey(id) ? (JButton) controls.get(id) : new JButton(text);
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
        return b;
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

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(HEADER);
        g.fillRect(0, 0, W, 100);
        g.setColor(FOREST);
        g.fillRect(0, 100, W, 200);
        g.setColor(new Color(0x222222));
        g.fillRect(0, 750, W, 50);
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

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
            } catch (ReflectiveOperationException | UnsupportedLookAndFeelException ex) {
                // Dùng giao diện mặc định nếu Nimbus không có sẵn.
            }
            JFrame window = new JFrame("Pages & Puree Trangchu");
            window.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
            window.setContentPane(new TrangChuF7());
            window.setResizable(false);
            window.pack();
            window.setLocationRelativeTo(null);
            window.setVisible(true);
        });
    }
}
