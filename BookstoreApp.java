/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package bookstoreapp;

/**
 *
 * @author PC
 */

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class BookstoreApp {

    static class Book {
        final String title;
        final String author;
        final String category;
        final double price;
        final int discountPercent; // 0 nếu không giảm giá
        final boolean bestseller;
        final Color coverColor;

        Book(String title, String author, String category, double price, int discountPercent, boolean bestseller, Color coverColor) {
            this.title = title;
            this.author = author;
            this.category = category;
            this.price = price;
            this.discountPercent = discountPercent;
            this.bestseller = bestseller;
            this.coverColor = coverColor;
        }

        double finalPrice() {
            if (discountPercent <= 0) return price;
            return price * (100 - discountPercent) / 100.0;
        }
    }

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel pagesPanel = new JPanel(cardLayout);
    private final List<Book> catalog = new ArrayList<>();
    private final JLabel lblGlobalCart = new JLabel("Cart (0)");
    private int cartCount = 0;

    private BrowsePagePanel browsePage;

    public BookstoreApp() {
        seedBooks();

        JFrame frame = new JFrame("Pages & Puree Bookstore - Java Swing");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1220, 820);
        frame.setLocationRelativeTo(null);

        HomePagePanel homePage = new HomePagePanel(this);
        browsePage = new BrowsePagePanel(this);

        pagesPanel.add(homePage, "HOME");
        pagesPanel.add(browsePage, "BROWSE");

        frame.setContentPane(pagesPanel);
        cardLayout.show(pagesPanel, "HOME");
        frame.setVisible(true);
    }

    private void seedBooks() {
        catalog.add(new Book("The Seven Husbands of Evelyn Hugo", "Taylor Jenkins Reid", "Fiction", 16.99, 0, true, new Color(30, 56, 45)));
        catalog.add(new Book("Atomic Habits", "James Clear", "Non-Fiction", 18.00, 15, true, new Color(235, 232, 223)));
        catalog.add(new Book("Midnight Library", "Matt Haig", "Fiction", 15.99, 0, true, new Color(24, 46, 62)));
        catalog.add(new Book("Psychology of Money", "Morgan Housel", "Non-Fiction", 19.99, 10, true, new Color(240, 235, 225)));
        catalog.add(new Book("Where the Crawdads Sing", "Delia Owens", "Fiction", 14.99, 0, true, new Color(110, 86, 58)));
        catalog.add(new Book("It Ends With Us", "Colleen Hoover", "Romance", 16.50, 20, true, new Color(214, 168, 178)));
        catalog.add(new Book("Terrible Madness", "Unknown Author", "Mystery & Thriller", 78.25, 30, false, new Color(35, 35, 38)));
        catalog.add(new Book("Battle Drive", "Action Studio", "Science Fiction", 90.80, 50, false, new Color(45, 52, 58)));
        catalog.add(new Book("Take Out Tango", "Elena Vance", "Romance", 94.00, 40, false, new Color(145, 95, 55)));
        catalog.add(new Book("Little Explorers", "Samira Patel", "Children", 12.99, 0, false, new Color(92, 138, 118)));
    }

    void addToCart(Book book) {
        cartCount++;
        lblGlobalCart.setText("Cart (" + cartCount + ")");
        JOptionPane.showMessageDialog(null, "Đã thêm \"" + book.title + "\" vào giỏ hàng.");
    }

    void openBrowsePage(String categoryFilter, String keyword, boolean onlyBestsellers) {
        browsePage.applyExternalFilter(categoryFilter, keyword, onlyBestsellers);
        cardLayout.show(pagesPanel, "BROWSE");
    }

    void openHomePage() {
        cardLayout.show(pagesPanel, "HOME");
    }

    // ==================== TRANG 1: HOME ====================
    static class HomePagePanel extends JPanel {
        private final BookstoreApp app;

        HomePagePanel(BookstoreApp app) {
            this.app = app;
            setLayout(new BorderLayout());
            setBackground(Color.WHITE);

            add(buildTopHeader(), BorderLayout.NORTH);
            add(buildScrollableContent(), BorderLayout.CENTER);
        }

        private JPanel buildTopHeader() {
            JPanel header = new JPanel(new BorderLayout(16, 0));
            header.setBackground(new Color(18, 46, 33));
            header.setBorder(new EmptyBorder(12, 28, 12, 28));

            JLabel brand = new JLabel("Pages & Puree");
            brand.setForeground(Color.WHITE);
            brand.setFont(new Font("Serif", Font.BOLD, 21));

            JPanel center = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
            center.setOpaque(false);

            JButton btnHome = createNavButton("Home");
            btnHome.addActionListener(e -> app.openHomePage());

            JButton btnCategories = createNavButton("Categories");
            btnCategories.addActionListener(e -> app.openBrowsePage(null, "", false));

            JButton btnBestsellers = createNavButton("Bestsellers");
            btnBestsellers.addActionListener(e -> app.openBrowsePage(null, "", true));

            JTextField txtSearch = new JTextField(18);
            txtSearch.addActionListener(e -> app.openBrowsePage(null, txtSearch.getText().trim(), false));

            center.add(btnHome);
            center.add(btnCategories);
            center.add(btnBestsellers);
            center.add(txtSearch);

            app.lblGlobalCart.setForeground(new Color(224, 172, 56));
            app.lblGlobalCart.setFont(new Font("SansSerif", Font.BOLD, 13));

            header.add(brand, BorderLayout.WEST);
            header.add(center, BorderLayout.CENTER);
            header.add(app.lblGlobalCart, BorderLayout.EAST);
            return header;
        }

        private JButton createNavButton(String text) {
            JButton btn = new JButton(text);
            btn.setForeground(new Color(225, 232, 228));
            btn.setBorderPainted(false);
            btn.setContentAreaFilled(false);
            btn.setFocusPainted(false);
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            return btn;
        }

        private JScrollPane buildScrollableContent() {
            JPanel body = new JPanel();
            body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
            body.setBackground(Color.WHITE);

            body.add(buildHero());
            body.add(buildBenefits());
            body.add(buildCategories());
            body.add(buildBestsellers());
            body.add(buildPromoAndNewsletter());

            JScrollPane scrollPane = new JScrollPane(
                    body,
                    ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                    ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
            );
            scrollPane.setBorder(null);
            scrollPane.getVerticalScrollBar().setUnitIncrement(18);
            return scrollPane;
        }

        private JPanel buildHero() {
            JPanel hero = new JPanel();
            hero.setLayout(new BoxLayout(hero, BoxLayout.Y_AXIS));
            hero.setBackground(new Color(24, 56, 40));
            hero.setBorder(new EmptyBorder(48, 40, 48, 40));
            hero.setAlignmentX(Component.LEFT_ALIGNMENT);
            hero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 310));

            JLabel kicker = new JLabel("WELCOME TO PAGES & PUREE");
            kicker.setForeground(new Color(180, 200, 190));
            kicker.setFont(new Font("SansSerif", Font.BOLD, 11));
            kicker.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel title = new JLabel("<html>Your Next Chapter<br>Starts Here</html>");
            title.setForeground(Color.WHITE);
            title.setFont(new Font("Serif", Font.BOLD, 40));
            title.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel sub = new JLabel("<html>Explore thousands of books across every genre.<br>Find stories that inspire, entertain, and stay with you forever.</html>");
            sub.setForeground(new Color(215, 226, 220));
            sub.setFont(new Font("SansSerif", Font.PLAIN, 13));
            sub.setAlignmentX(Component.LEFT_ALIGNMENT);

            JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
            actions.setOpaque(false);
            actions.setAlignmentX(Component.LEFT_ALIGNMENT);

            JButton btnPrimary = new JButton("EXPLORE COLLECTIONS ->");
            btnPrimary.setBackground(new Color(214, 158, 46));
            btnPrimary.setForeground(Color.BLACK);
            btnPrimary.setFont(new Font("SansSerif", Font.BOLD, 12));
            btnPrimary.setFocusPainted(false);
            btnPrimary.addActionListener(e -> app.openBrowsePage(null, "", false));

            JButton btnSecondary = new JButton("BROWSE CATEGORIES");
            btnSecondary.setBackground(new Color(34, 72, 53));
            btnSecondary.setForeground(Color.WHITE);
            btnSecondary.setFont(new Font("SansSerif", Font.BOLD, 12));
            btnSecondary.setFocusPainted(false);
            btnSecondary.addActionListener(e -> app.openBrowsePage(null, "", false));

            actions.add(btnPrimary);
            actions.add(btnSecondary);

            hero.add(kicker);
            hero.add(Box.createVerticalStrut(8));
            hero.add(title);
            hero.add(Box.createVerticalStrut(10));
            hero.add(sub);
            hero.add(Box.createVerticalStrut(18));
            hero.add(actions);
            return hero;
        }

        private JPanel buildBenefits() {
            JPanel strip = new JPanel(new GridLayout(1, 4, 16, 0));
            strip.setBackground(Color.WHITE);
            strip.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(235, 237, 240)),
                    new EmptyBorder(16, 28, 16, 28)
            ));
            strip.setAlignmentX(Component.LEFT_ALIGNMENT);
            strip.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));

            String[][] items = {
                    {"Free Shipping", "On orders over $50"},
                    {"Secure Payments", "100% secure checkout"},
                    {"Easy Returns", "Hassle-free returns"},
                    {"24/7 Support", "We're here to help"}
            };
            for (String[] item : items) {
                JPanel p = new JPanel();
                p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
                p.setOpaque(false);
                JLabel t = new JLabel(item[0]);
                t.setFont(new Font("SansSerif", Font.BOLD, 13));
                JLabel d = new JLabel(item[1]);
                d.setFont(new Font("SansSerif", Font.PLAIN, 11));
                d.setForeground(Color.GRAY);
                p.add(t);
                p.add(d);
                strip.add(p);
            }
            return strip;
        }

        private JPanel buildCategories() {
            JPanel section = new JPanel(new BorderLayout(20, 0));
            section.setBackground(new Color(250, 250, 249));
            section.setBorder(new EmptyBorder(24, 28, 24, 28));
            section.setAlignmentX(Component.LEFT_ALIGNMENT);
            section.setMaximumSize(new Dimension(Integer.MAX_VALUE, 195));

            JPanel left = new JPanel();
            left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
            left.setOpaque(false);
            left.setPreferredSize(new Dimension(200, 0));

            JLabel lblTitle = new JLabel("Shop By Category");
            lblTitle.setFont(new Font("Serif", Font.BOLD, 22));
            lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

            JButton btnAll = new JButton("VIEW ALL CATEGORIES ->");
            btnAll.setBackground(new Color(24, 56, 40));
            btnAll.setForeground(Color.WHITE);
            btnAll.setFont(new Font("SansSerif", Font.BOLD, 11));
            btnAll.setFocusPainted(false);
            btnAll.setAlignmentX(Component.LEFT_ALIGNMENT);
            btnAll.addActionListener(e -> app.openBrowsePage(null, "", false));

            left.add(lblTitle);
            left.add(Box.createVerticalStrut(12));
            left.add(btnAll);

            String[] cats = {"Fiction", "Non-Fiction", "Mystery & Thriller", "Romance", "Science Fiction", "Children"};
            JPanel grid = new JPanel(new GridLayout(1, cats.length, 10, 0));
            grid.setOpaque(false);

            for (String cat : cats) {
                JPanel box = new JPanel(new BorderLayout());
                box.setBackground(Color.WHITE);
                box.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(228, 230, 234), 1),
                        new EmptyBorder(12, 8, 12, 8)
                ));
                box.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

                JLabel lbl = new JLabel("<html><center>" + cat + "<br><span style='color:gray;font-size:10px'>Explore Now -></span></center></html>", SwingConstants.CENTER);
                lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
                box.add(lbl, BorderLayout.CENTER);

                box.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        app.openBrowsePage(cat, "", false);
                    }
                });
                grid.add(box);
            }

            section.add(left, BorderLayout.WEST);
            section.add(grid, BorderLayout.CENTER);
            return section;
        }

        private JPanel buildBestsellers() {
            JPanel section = new JPanel(new BorderLayout(20, 0));
            section.setBackground(Color.WHITE);
            section.setBorder(new EmptyBorder(24, 28, 24, 28));
            section.setAlignmentX(Component.LEFT_ALIGNMENT);
            section.setMaximumSize(new Dimension(Integer.MAX_VALUE, 330));

            JPanel left = new JPanel();
            left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
            left.setOpaque(false);
            left.setPreferredSize(new Dimension(200, 0));

            JLabel lblTitle = new JLabel("Bestsellers");
            lblTitle.setFont(new Font("Serif", Font.BOLD, 22));
            lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

            JButton btnViewAll = new JButton("VIEW ALL BESTSELLERS ->");
            btnViewAll.setFocusPainted(false);
            btnViewAll.setAlignmentX(Component.LEFT_ALIGNMENT);
            btnViewAll.addActionListener(e -> app.openBrowsePage(null, "", true));

            left.add(lblTitle);
            left.add(Box.createVerticalStrut(12));
            left.add(btnViewAll);

            JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
            row.setBackground(Color.WHITE);
            for (Book b : app.catalog) {
                if (b.bestseller) {
                    row.add(createSimpleCard(b));
                }
            }

            JScrollPane hScroll = new JScrollPane(
        row,
        JScrollPane.VERTICAL_SCROLLBAR_NEVER,
        JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
);
            
            hScroll.setBorder(null);
            hScroll.getHorizontalScrollBar().setUnitIncrement(16);

            section.add(left, BorderLayout.WEST);
            section.add(hScroll, BorderLayout.CENTER);
            return section;
        }

        private JPanel createSimpleCard(Book b) {
            JPanel card = new JPanel();
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.setBackground(Color.WHITE);
            card.setPreferredSize(new Dimension(145, 255));

            JPanel cover = new JPanel(new BorderLayout());
            cover.setBackground(b.coverColor);
            cover.setPreferredSize(new Dimension(145, 180));
            cover.setMaximumSize(new Dimension(145, 180));
            cover.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel lblCover = new JLabel("<html><center>" + b.title + "</center></html>", SwingConstants.CENTER);
            int lum = b.coverColor.getRed() + b.coverColor.getGreen() + b.coverColor.getBlue();
            lblCover.setForeground(lum > 420 ? Color.DARK_GRAY : Color.WHITE);
            lblCover.setFont(new Font("Serif", Font.BOLD, 12));
            cover.add(lblCover, BorderLayout.CENTER);

            JLabel lblTitle = new JLabel(b.title);
            lblTitle.setFont(new Font("SansSerif", Font.BOLD, 12));
            lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel lblPrice = new JLabel(String.format("$%.2f", b.finalPrice()));
            lblPrice.setFont(new Font("SansSerif", Font.BOLD, 12));
            lblPrice.setAlignmentX(Component.LEFT_ALIGNMENT);

            JButton btnAdd = new JButton("Add to cart");
            btnAdd.setFocusPainted(false);
            btnAdd.setAlignmentX(Component.LEFT_ALIGNMENT);
            btnAdd.addActionListener(e -> app.addToCart(b));

            card.add(cover);
            card.add(Box.createVerticalStrut(6));
            card.add(lblTitle);
            card.add(Box.createVerticalStrut(2));
            card.add(lblPrice);
            card.add(Box.createVerticalStrut(4));
            card.add(btnAdd);
            return card;
        }

        private JPanel buildPromoAndNewsletter() {
            JPanel wrapper = new JPanel();
            wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
            wrapper.setBackground(Color.WHITE);
            wrapper.setAlignmentX(Component.LEFT_ALIGNMENT);

            JPanel promos = new JPanel(new GridLayout(1, 3, 14, 0));
            promos.setBackground(Color.WHITE);
            promos.setBorder(new EmptyBorder(8, 28, 20, 28));
            promos.setMaximumSize(new Dimension(Integer.MAX_VALUE, 125));

            String[] promoTitles = {"Join Our Book Club", "Weekend Deals", "New Arrivals"};
            for (String pTitle : promoTitles) {
                JPanel pCard = new JPanel(new BorderLayout());
                pCard.setBackground(new Color(245, 242, 236));
                pCard.setBorder(new EmptyBorder(14, 16, 14, 16));
                JLabel l = new JLabel("<html><b>" + pTitle + "</b><br><span style='color:#555;font-size:11px'>Click to browse books -></span></html>");
                pCard.add(l, BorderLayout.CENTER);
                pCard.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                pCard.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        app.openBrowsePage(null, "", false);
                    }
                });
                promos.add(pCard);
            }

            JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 14));
            footer.setBackground(new Color(18, 46, 33));
            footer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));

            JLabel lblSub = new JLabel("Subscribe to Our Newsletter:");
            lblSub.setForeground(Color.WHITE);
            JTextField txtEmail = new JTextField(22);
            JButton btnSub = new JButton("SUBSCRIBE");
            btnSub.setBackground(new Color(214, 158, 46));
            btnSub.setFocusPainted(false);
            btnSub.addActionListener(e -> {
                if (!txtEmail.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Đã đăng ký nhận tin: " + txtEmail.getText().trim());
                    txtEmail.setText("");
                }
            });

            footer.add(lblSub);
            footer.add(txtEmail);
            footer.add(btnSub);

            wrapper.add(promos);
            wrapper.add(footer);
            return wrapper;
        }
    }

    // ==================== TRANG 2: BROWSE & FILTER ====================
    static class BrowsePagePanel extends JPanel {
        private final BookstoreApp app;
        private final Map<String, JCheckBox> categoryChecks = new LinkedHashMap<>();
        private final JCheckBox chkOnlySale = new JCheckBox("Books on Sale");
        private final JCheckBox chkOnlyBestsellers = new JCheckBox("Bestsellers");
        private final JTextField txtKeyword = new JTextField(16);
        private final JComboBox<String> cmbSort = new JComboBox<>(new String[]{"Default", "Price: Low to High", "Price: High to Low"});
        private final JPanel booksGrid = new JPanel(new GridLayout(0, 4, 16, 16));

        BrowsePagePanel(BookstoreApp app) {
            this.app = app;
            setLayout(new BorderLayout());
            setBackground(new Color(247, 248, 252));

            add(buildTopBar(), BorderLayout.NORTH);
            add(buildSidebar(), BorderLayout.WEST);
            add(buildGridArea(), BorderLayout.CENTER);

            refreshGrid();
        }

        private JPanel buildTopBar() {
            JPanel top = new JPanel(new BorderLayout(12, 0));
            top.setBackground(Color.WHITE);
            top.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(230, 232, 238)),
                    new EmptyBorder(12, 20, 12, 20)
            ));

            JButton btnBack = new JButton("<- Back to Home");
            btnBack.setFocusPainted(false);
            btnBack.addActionListener(e -> app.openHomePage());

            JPanel rightControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            rightControls.setOpaque(false);

            txtKeyword.addActionListener(e -> refreshGrid());
            JButton btnFind = new JButton("Search");
            btnFind.addActionListener(e -> refreshGrid());

            cmbSort.addActionListener(e -> refreshGrid());

            rightControls.add(new JLabel("Keyword:"));
            rightControls.add(txtKeyword);
            rightControls.add(btnFind);
            rightControls.add(new JLabel("Sort:"));
            rightControls.add(cmbSort);
            rightControls.add(app.lblGlobalCart);

            top.add(btnBack, BorderLayout.WEST);
            top.add(rightControls, BorderLayout.EAST);
            return top;
        }

        private JPanel buildSidebar() {
            JPanel side = new JPanel();
            side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
            side.setBackground(Color.WHITE);
            side.setPreferredSize(new Dimension(240, 0));
            side.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(230, 232, 238)),
                    new EmptyBorder(16, 16, 16, 16)
            ));

            JLabel lblTitle = new JLabel("Filter Option");
            lblTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
            lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
            side.add(lblTitle);
            side.add(Box.createVerticalStrut(12));

            chkOnlySale.setOpaque(false);
            chkOnlySale.setAlignmentX(Component.LEFT_ALIGNMENT);
            chkOnlySale.addActionListener(e -> refreshGrid());

            chkOnlyBestsellers.setOpaque(false);
            chkOnlyBestsellers.setAlignmentX(Component.LEFT_ALIGNMENT);
            chkOnlyBestsellers.addActionListener(e -> refreshGrid());

            side.add(chkOnlySale);
            side.add(chkOnlyBestsellers);
            side.add(Box.createVerticalStrut(14));

            JLabel lblCat = new JLabel("Shop by Category");
            lblCat.setFont(new Font("SansSerif", Font.BOLD, 13));
            lblCat.setAlignmentX(Component.LEFT_ALIGNMENT);
            side.add(lblCat);
            side.add(Box.createVerticalStrut(6));

            String[] cats = {"Fiction", "Non-Fiction", "Mystery & Thriller", "Romance", "Science Fiction", "Children"};
            for (String cat : cats) {
                JCheckBox cb = new JCheckBox(cat);
                cb.setOpaque(false);
                cb.setAlignmentX(Component.LEFT_ALIGNMENT);
                cb.addActionListener(e -> refreshGrid());
                categoryChecks.put(cat, cb);
                side.add(cb);
            }

            side.add(Box.createVerticalStrut(14));
            JButton btnClear = new JButton("Reset Filters");
            btnClear.setAlignmentX(Component.LEFT_ALIGNMENT);
            btnClear.addActionListener(e -> applyExternalFilter(null, "", false));
            side.add(btnClear);

            return side;
        }

        private JScrollPane buildGridArea() {
            booksGrid.setBackground(new Color(247, 248, 252));
            booksGrid.setBorder(new EmptyBorder(18, 18, 18, 18));

            JScrollPane scroll = new JScrollPane(
                    booksGrid,
                    ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                    ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
            );
            scroll.setBorder(null);
            scroll.getVerticalScrollBar().setUnitIncrement(16);
            return scroll;
        }

        void applyExternalFilter(String category, String keyword, boolean onlyBestsellers) {
            txtKeyword.setText(keyword == null ? "" : keyword);
            chkOnlyBestsellers.setSelected(onlyBestsellers);
            chkOnlySale.setSelected(false);

            for (Map.Entry<String, JCheckBox> entry : categoryChecks.entrySet()) {
                entry.getValue().setSelected(category != null && category.equalsIgnoreCase(entry.getKey()));
            }
            refreshGrid();
        }

        private void refreshGrid() {
            booksGrid.removeAll();

            List<String> selectedCategories = new ArrayList<>();
            for (Map.Entry<String, JCheckBox> entry : categoryChecks.entrySet()) {
                if (entry.getValue().isSelected()) {
                    selectedCategories.add(entry.getKey());
                }
            }

            String kw = txtKeyword.getText().trim().toLowerCase();
            boolean saleOnly = chkOnlySale.isSelected();
            boolean bestOnly = chkOnlyBestsellers.isSelected();

            List<Book> filtered = new ArrayList<>();
            for (Book b : app.catalog) {
                if (!selectedCategories.isEmpty() && !selectedCategories.contains(b.category)) continue;
                if (saleOnly && b.discountPercent <= 0) continue;
                if (bestOnly && !b.bestseller) continue;
                if (!kw.isEmpty() && !b.title.toLowerCase().contains(kw) && !b.author.toLowerCase().contains(kw)) continue;
                filtered.add(b);
            }

            String sortMode = (String) cmbSort.getSelectedItem();
            if ("Price: Low to High".equals(sortMode)) {
                filtered.sort(Comparator.comparingDouble(Book::finalPrice));
            } else if ("Price: High to Low".equals(sortMode)) {
                filtered.sort(Comparator.comparingDouble(Book::finalPrice).reversed());
            }

            for (Book b : filtered) {
                booksGrid.add(createBrowseCard(b));
            }

            booksGrid.revalidate();
            booksGrid.repaint();
        }

        private JPanel createBrowseCard(Book b) {
            JPanel card = new JPanel();
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.setBackground(Color.WHITE);
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(232, 234, 240), 1),
                    new EmptyBorder(10, 10, 10, 10)
            ));

            JPanel cover = new JPanel(new BorderLayout());
            cover.setBackground(b.coverColor);
            cover.setPreferredSize(new Dimension(160, 190));
            cover.setMaximumSize(new Dimension(Integer.MAX_VALUE, 190));
            cover.setAlignmentX(Component.LEFT_ALIGNMENT);

            if (b.discountPercent > 0) {
                JLabel badge = new JLabel("  -" + b.discountPercent + "%  ");
                badge.setOpaque(true);
                badge.setBackground(new Color(245, 130, 32));
                badge.setForeground(Color.WHITE);
                badge.setFont(new Font("SansSerif", Font.BOLD, 11));
                JPanel topBadge = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
                topBadge.setOpaque(false);
                topBadge.add(badge);
                cover.add(topBadge, BorderLayout.NORTH);
            }

            JLabel lblCover = new JLabel("<html><center>" + b.title + "</center></html>", SwingConstants.CENTER);
            int lum = b.coverColor.getRed() + b.coverColor.getGreen() + b.coverColor.getBlue();
            lblCover.setForeground(lum > 420 ? Color.DARK_GRAY : Color.WHITE);
            lblCover.setFont(new Font("Serif", Font.BOLD, 13));
            cover.add(lblCover, BorderLayout.CENTER);

            JLabel lblTitle = new JLabel(b.title);
            lblTitle.setFont(new Font("SansSerif", Font.BOLD, 13));
            lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel lblMeta = new JLabel(b.category + " • " + b.author);
            lblMeta.setFont(new Font("SansSerif", Font.PLAIN, 11));
            lblMeta.setForeground(Color.GRAY);
            lblMeta.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel lblPrice = new JLabel(b.discountPercent > 0
                    ? String.format("$%.2f  (was $%.2f)", b.finalPrice(), b.price)
                    : String.format("$%.2f", b.price));
            lblPrice.setFont(new Font("SansSerif", Font.BOLD, 12));
            lblPrice.setForeground(new Color(92, 62, 185));
            lblPrice.setAlignmentX(Component.LEFT_ALIGNMENT);

            JButton btnAdd = new JButton("Add to cart");
            btnAdd.setBackground(new Color(92, 62, 185));
            btnAdd.setForeground(Color.WHITE);
            btnAdd.setFocusPainted(false);
            btnAdd.setAlignmentX(Component.LEFT_ALIGNMENT);
            btnAdd.addActionListener(e -> app.addToCart(b));

            card.add(cover);
            card.add(Box.createVerticalStrut(8));
            card.add(lblTitle);
            card.add(Box.createVerticalStrut(2));
            card.add(lblMeta);
            card.add(Box.createVerticalStrut(6));
            card.add(lblPrice);
            card.add(Box.createVerticalStrut(6));
            card.add(btnAdd);
            return card;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(BookstoreApp::new);
    }
}
