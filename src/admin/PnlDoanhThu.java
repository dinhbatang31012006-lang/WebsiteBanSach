package admin;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.geom.Path2D;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;

public class PnlDoanhThu extends javax.swing.JPanel implements Reloadable {

    private final AdminData data;
    private final TrendChart trendChart = new TrendChart();
    private final PaymentChart paymentChart = new PaymentChart();
    private boolean adjusting;

    private static final Color INK = new Color(30, 46, 65);
    private static final Color MUTED = new Color(96, 112, 130);
    private static final Color BLUE = new Color(39, 91, 160);
    private static final Color GREEN = new Color(22, 163, 74);
    private static final Color RED = new Color(220, 53, 69);
    private static final Color BORDER_LIGHT = new Color(226, 232, 240);
    private static final Font SMALL = new Font("Segoe UI", Font.PLAIN, 11);

    private static final DateTimeFormatter ISO_DATE_FMT =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter VN_DATE_FMT =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter FILE_TIME_FMT =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmm");

    private JComboBox<String> cboChartType;
    private JCheckBox chkHideZero;
    private JButton btnViewOrders;
    private JButton btnExportCsv;

    // Cache kết quả kỳ hiện tại để xem chi tiết đơn khi nháy đúp bảng
    private List<AdminData.Order> currentOrders = List.of();
    private Map<Integer, Long> currentQuantities = Map.of();
    private boolean currentMonthly = false;

    public PnlDoanhThu() {
        this(new AdminData());
    }

    public PnlDoanhThu(AdminData data) {
        this.data = data;
        initComponents();
        Ui.stylePage(this);
        Ui.table(tblRevenue);
        tblRevenue.setRowHeight(26);
        tblRevenue.setShowVerticalLines(false);
        pnlVisuals.setPreferredSize(new Dimension(0, 228));

        trangTriTheKpi();
        setupBoSungGiaoDien();

        pnlTrendChart.removeAll();
        pnlTrendChart.add(trendChart, BorderLayout.CENTER);
        pnlPaymentChart.removeAll();
        pnlPaymentChart.add(paymentChart, BorderLayout.CENTER);

        // Giữ nguyên index 0..3 của initComponents() và bổ sung mốc lọc hay dùng
        adjusting = true;
        cboRange.addItem("Tháng này");    // index 4
        cboRange.addItem("Tháng trước");  // index 5
        cboRange.addItem("Năm nay");      // index 6
        adjusting = false;

        cboRange.addActionListener(e -> {
            if (!adjusting) {
                applyPreset();
            }
        });
        cboGroup.addActionListener(e -> {
            if (!adjusting) {
                reload();
            }
        });

        lblRevenueLabel.setIcon(new RevenueIcon(0));
        lblCountLabel.setIcon(new RevenueIcon(1));
        lblSoldLabel.setIcon(new RevenueIcon(2));
        lblAverageLabel.setIcon(new RevenueIcon(3));

        txtFrom.setToolTipText("Nhập dạng yyyy-MM-dd hoặc dd/MM/yyyy (để trống = không giới hạn)");
        txtTo.setToolTipText("Nhập dạng yyyy-MM-dd hoặc dd/MM/yyyy (để trống = không giới hạn)");

        btnFilter.addActionListener(e -> customFilter());
        txtFrom.addActionListener(e -> customFilter());
        txtTo.addActionListener(e -> customFilter());

        // Nháy đúp dòng trong bảng chi tiết để xem các đơn hàng của ngày/tháng đó
        tblRevenue.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tblRevenue.getSelectedRow() >= 0) {
                    xemDonTheoKyDangChon();
                }
            }
        });

        // Phím tắt F5 tải lại thống kê nhanh
        getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
            .put(KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0), "refreshRevenue");
        getActionMap().put("refreshRevenue", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                reload();
            }
        });

        applyPreset();
    }

    private void trangTriTheKpi() {
        ganVienThe(cardRevenue, BLUE);
        ganVienThe(cardCount, new Color(15, 118, 110));
        ganVienThe(cardSold, new Color(109, 40, 217));
        ganVienThe(cardAverage, new Color(217, 119, 6));
    }

    private void ganVienThe(JPanel card, Color mauNhan) {
        Border vien = BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(3, 0, 0, 0, mauNhan),
            BorderFactory.createLineBorder(BORDER_LIGHT, 1)
        );
        card.setBorder(BorderFactory.createCompoundBorder(
            vien,
            BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));
    }

    private void setupBoSungGiaoDien() {
        // 1. Nút chuyển biểu đồ Đường / Cột ở góc phải tiêu đề pnlTrendCard
        pnlTrendCard.remove(lblpnlTrendCard);
        JPanel pnlTrendHeader = new JPanel(new BorderLayout(8, 0));
        pnlTrendHeader.setOpaque(false);
        pnlTrendHeader.add(lblpnlTrendCard, BorderLayout.WEST);

        cboChartType = new JComboBox<>(new String[]{"Biểu đồ đường", "Biểu đồ cột"});
        cboChartType.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cboChartType.setPreferredSize(new Dimension(126, 26));
        cboChartType.setBackground(Color.WHITE);
        cboChartType.addActionListener(e -> trendChart.setBarMode(cboChartType.getSelectedIndex() == 1));
        pnlTrendHeader.add(cboChartType, BorderLayout.EAST);
        pnlTrendCard.add(pnlTrendHeader, BorderLayout.NORTH);

        // 2. Thanh công cụ ở góc phải tiêu đề bảng chi tiết (Ẩn kỳ 0đ, Xem đơn, Xuất CSV)
        pnlDetail.remove(lblpnlDetail);
        JPanel pnlDetailHeader = new JPanel(new BorderLayout(8, 0));
        pnlDetailHeader.setOpaque(false);
        pnlDetailHeader.add(lblpnlDetail, BorderLayout.WEST);

        JPanel pnlTools = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pnlTools.setOpaque(false);

        chkHideZero = new JCheckBox("Ẩn kỳ 0đ");
        chkHideZero.setOpaque(false);
        chkHideZero.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        chkHideZero.setForeground(MUTED);
        chkHideZero.setFocusPainted(false);
        chkHideZero.setToolTipText("Chỉ hiện những ngày/tháng có phát sinh đơn hoàn thành trong bảng");
        chkHideZero.addActionListener(e -> reload());

        btnViewOrders = taoNutNho("Xem đơn", new Color(237, 242, 249), INK);
        btnViewOrders.setToolTipText("Xem danh sách đơn hàng của ngày/tháng đang chọn (hoặc nháy đúp dòng)");
        btnViewOrders.addActionListener(e -> xemDonTheoKyDangChon());

        btnExportCsv = taoNutNho("Xuất CSV", BLUE, Color.WHITE);
        btnExportCsv.setToolTipText("Xuất bảng doanh thu đang hiển thị ra tệp CSV mở bằng Excel");
        btnExportCsv.addActionListener(e -> xuatCsv());

        pnlTools.add(chkHideZero);
        pnlTools.add(btnViewOrders);
        pnlTools.add(btnExportCsv);
        pnlDetailHeader.add(pnlTools, BorderLayout.EAST);
        pnlDetail.add(pnlDetailHeader, BorderLayout.NORTH);
    }

    private JButton taoNutNho(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setPreferredSize(new Dimension(88, 26));
        return btn;
    }

    private LocalDate parseNgay(String raw) {
        String s = raw == null ? "" : raw.trim();
        if (s.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(s, ISO_DATE_FMT);
        } catch (DateTimeParseException ignored) {
            try {
                return LocalDate.parse(s, VN_DATE_FMT);
            } catch (DateTimeParseException ex) {
                throw new IllegalArgumentException(
                    "Ngày \"" + s + "\" không hợp lệ. Nhập dạng yyyy-MM-dd hoặc dd/MM/yyyy."
                );
            }
        }
    }

    private void customFilter() {
        LocalDate from;
        LocalDate to;
        try {
            from = parseNgay(txtFrom.getText());
            to = parseNgay(txtTo.getText());
        } catch (IllegalArgumentException ex) {
            Ui.warn(this, ex.getMessage());
            return;
        }
        if (from != null && to != null && from.isAfter(to)) {
            Ui.warn(this, "Từ ngày không được sau Đến ngày.");
            return;
        }

        // Chuẩn hóa lại ô nhập về yyyy-MM-dd
        txtFrom.setText(from == null ? "" : from.toString());
        txtTo.setText(to == null ? "" : to.toString());

        int matched = timPresetKhop(from, to);
        adjusting = true;
        cboRange.setSelectedIndex(matched >= 0 ? matched : 3);
        adjusting = false;
        reload();
    }

    private int timPresetKhop(LocalDate from, LocalDate to) {
        LocalDate today = LocalDate.now();
        if (from == null && to == null) {
            return 2; // Tất cả
        }
        if (today.minusDays(6).equals(from) && today.equals(to)) {
            return 0; // 7 ngày gần nhất
        }
        if (today.minusDays(29).equals(from) && today.equals(to)) {
            return 1; // 30 ngày gần nhất
        }
        if (today.withDayOfMonth(1).equals(from) && today.equals(to)) {
            return 4; // Tháng này
        }
        LocalDate firstPrev = today.minusMonths(1).withDayOfMonth(1);
        LocalDate lastPrev = firstPrev.withDayOfMonth(firstPrev.lengthOfMonth());
        if (firstPrev.equals(from) && lastPrev.equals(to)) {
            return 5; // Tháng trước
        }
        if (today.withDayOfYear(1).equals(from) && today.equals(to)) {
            return 6; // Năm nay
        }
        return -1;
    }

    private void applyPreset() {
        LocalDate today = LocalDate.now();
        adjusting = true;
        switch (cboRange.getSelectedIndex()) {
            case 0: // 7 ngày gần nhất
                txtFrom.setText(today.minusDays(6).toString());
                txtTo.setText(today.toString());
                cboGroup.setSelectedIndex(0);
                break;
            case 1: // 30 ngày gần nhất
                txtFrom.setText(today.minusDays(29).toString());
                txtTo.setText(today.toString());
                cboGroup.setSelectedIndex(0);
                break;
            case 2: // Tất cả
                txtFrom.setText("");
                txtTo.setText("");
                break;
            case 4: // Tháng này
                txtFrom.setText(today.withDayOfMonth(1).toString());
                txtTo.setText(today.toString());
                cboGroup.setSelectedIndex(0);
                break;
            case 5: // Tháng trước
                LocalDate firstPrev = today.minusMonths(1).withDayOfMonth(1);
                txtFrom.setText(firstPrev.toString());
                txtTo.setText(firstPrev.withDayOfMonth(firstPrev.lengthOfMonth()).toString());
                cboGroup.setSelectedIndex(0);
                break;
            case 6: // Năm nay
                txtFrom.setText(today.withDayOfYear(1).toString());
                txtTo.setText(today.toString());
                cboGroup.setSelectedIndex(1);
                break;
            default:
                adjusting = false;
                return;
        }
        adjusting = false;
        reload();
    }

    private static class PeriodStats {
        long orders;
        long quantity;
        BigDecimal amount = BigDecimal.ZERO;

        void add(AdminData.Order o, long sold) {
            orders++;
            quantity += sold;
            amount = amount.add(o.total == null ? BigDecimal.ZERO : o.total);
        }

        BigDecimal average() {
            return orders == 0
                ? BigDecimal.ZERO
                : amount.divide(BigDecimal.valueOf(orders), 0, RoundingMode.HALF_UP);
        }
    }

    @Override
    public void reload() {
        try {
            SachDAO.load(data);
            QuanLyDAO.load(data);
        } catch (java.sql.SQLException ex) {
            Ui.warn(this, "Không tải được dữ liệu: " + ex.getMessage());
            return;
        }
        LocalDate from;
        LocalDate to;
        try {
            from = parseNgay(txtFrom.getText());
            to = parseNgay(txtTo.getText());
            if (from != null && to != null && from.isAfter(to)) {
                throw new IllegalArgumentException("Từ ngày không được sau Đến ngày.");
            }
        } catch (Exception e) {
            Ui.warn(this, e.getMessage());
            return;
        }

        List<AdminData.Order> rawOrders = data.completed(from, to);
        List<AdminData.Order> orders = new ArrayList<>();
        for (var o : rawOrders) {
            if (o != null && o.date != null) {
                orders.add(o);
            }
        }

        Map<Integer, Long> quantity = new HashMap<>();
        for (var l : data.orderLines) {
            quantity.merge(l.order(), (long) l.quantity(), Long::sum);
        }

        PeriodStats totals = new PeriodStats();
        Map<String, BigDecimal> payAmounts = new TreeMap<>();
        Map<String, Long> payCounts = new TreeMap<>();
        for (var o : orders) {
            BigDecimal amt = o.total == null ? BigDecimal.ZERO : o.total;
            totals.add(o, quantity.getOrDefault(o.id, 0L));
            String payment = (o.payment == null || o.payment.isBlank()) ? "Chưa xác định" : o.payment.trim();
            payAmounts.merge(payment, amt, BigDecimal::add);
            payCounts.merge(payment, 1L, Long::sum);
        }

        lblRevenue.setText(Ui.money(totals.amount) + " đ");
        lblCount.setText(String.valueOf(totals.orders));
        lblSold.setText(String.valueOf(totals.quantity));
        lblAverage.setText(Ui.money(totals.average()) + " đ");

        capNhatGhiChuKpi(from, to, orders, quantity, totals);

        boolean monthly = cboGroup.getSelectedIndex() == 1;
        LocalDate start = from != null ? from : orders.stream().map(o -> o.date).min(LocalDate::compareTo).orElse(null);
        LocalDate end = to != null ? to : orders.stream().map(o -> o.date).max(LocalDate::compareTo).orElse(null);
        boolean automatic = false;

        if (start != null && end != null && !start.isAfter(end)
                && ChronoUnit.DAYS.between(start, end) > 90 && !monthly) {
            monthly = true;
            automatic = true;
            adjusting = true;
            cboGroup.setSelectedIndex(1);
            adjusting = false;
        }

        TreeMap<LocalDate, PeriodStats> groups = new TreeMap<>();
        boolean tooWide = false;
        if (start != null && end != null && !start.isAfter(end)) {
            LocalDate cursor = monthly ? start.withDayOfMonth(1) : start;
            LocalDate last = monthly ? end.withDayOfMonth(1) : end;
            long steps = monthly ? ChronoUnit.MONTHS.between(cursor, last) : ChronoUnit.DAYS.between(cursor, last);
            if (steps <= 240) {
                while (!cursor.isAfter(last)) {
                    groups.put(cursor, new PeriodStats());
                    if (cursor.equals(last)) {
                        break;
                    }
                    cursor = monthly ? cursor.plusMonths(1) : cursor.plusDays(1);
                }
            } else {
                tooWide = true;
            }
        }
        for (var o : orders) {
            LocalDate key = monthly ? o.date.withDayOfMonth(1) : o.date;
            groups.computeIfAbsent(key, k -> new PeriodStats()).add(o, quantity.getOrDefault(o.id, 0L));
        }

        DateTimeFormatter tf = DateTimeFormatter.ofPattern(monthly ? "yyyy-MM" : "yyyy-MM-dd");
        DateTimeFormatter cf = DateTimeFormatter.ofPattern(monthly ? "MM/yyyy" : "dd/MM");
        List<String> chartLabels = new ArrayList<>();
        List<BigDecimal> chartValues = new ArrayList<>();
        List<Long> chartOrders = new ArrayList<>();
        List<Long> chartSold = new ArrayList<>();
        List<Object[]> rows = new ArrayList<>();
        boolean hideZero = chkHideZero != null && chkHideZero.isSelected();

        for (var entry : groups.entrySet()) {
            var k = entry.getKey();
            var st = entry.getValue();
            chartLabels.add(k.format(cf));
            chartValues.add(st.amount);
            chartOrders.add(st.orders);
            chartSold.add(st.quantity);

            if (!hideZero || st.orders > 0) {
                rows.add(new Object[]{k.format(tf), st.orders, st.quantity, st.amount, st.average()});
            }
        }

        currentOrders = orders;
        currentQuantities = quantity;
        currentMonthly = monthly;

        String[] cols = new String[]{
            monthly ? "Tháng đặt" : "Ngày đặt",
            "Đơn hoàn thành",
            "Sách đã bán",
            "Doanh thu (đ)",
            "TB/đơn (đ)"
        };
        Ui.rows(tblRevenue, cols, rows.toArray(Object[][]::new));
        dinhDangBang();

        String baseTitle = monthly ? "Chi tiết theo tháng" : "Chi tiết theo ngày";
        lblpnlDetail.setText(baseTitle + " (" + rows.size() + " dòng · " + Ui.money(totals.amount) + " đ)");

        trendChart.load(
            tooWide ? List.of() : chartLabels,
            tooWide ? List.of() : chartValues,
            tooWide ? List.of() : chartOrders,
            tooWide ? List.of() : chartSold
        );
        trendChart.emptyMessage = tooWide
            ? "Khoảng thời gian quá rộng. Hãy thu hẹp để xem biểu đồ."
            : "Không có dữ liệu trong khoảng đã chọn.";
        lblTrendNote.setText(
            "Đơn vị: " + trendChart.unit()
            + " • Theo " + (monthly ? "tháng" : "ngày") + " đặt"
            + (tooWide ? " • Bảng chỉ hiện tháng có đơn" : automatic ? " • Tự động gom theo tháng" : "")
            + " • Rê chuột xem chi tiết"
        );
        paymentChart.load(payAmounts, payCounts, totals.amount, totals.orders);
    }

    private void capNhatGhiChuKpi(LocalDate from, LocalDate to,
                                  List<AdminData.Order> orders,
                                  Map<Integer, Long> quantity,
                                  PeriodStats totals) {
        long activeDays = orders.stream().map(o -> o.date).distinct().count();
        if (from == null || to == null) {
            lblRevenueNote.setForeground(MUTED);
            lblRevenueNote.setText("Tổng tiền đơn hoàn thành");
            lblCountNote.setForeground(MUTED);
            lblCountNote.setText(activeDays + " ngày phát sinh đơn");
            lblSoldNote.setForeground(MUTED);
            double avgBooks = totals.orders == 0 ? 0 : (double) totals.quantity / totals.orders;
            lblSoldNote.setText("TB " + formatDecimal(avgBooks) + " cuốn/đơn");
            lblAverageNote.setForeground(MUTED);
            lblAverageNote.setText("Doanh thu / số đơn");
            return;
        }

        long spanDays = ChronoUnit.DAYS.between(from, to) + 1;
        LocalDate prevTo = from.minusDays(1);
        LocalDate prevFrom = prevTo.minusDays(spanDays - 1);

        PeriodStats prev = new PeriodStats();
        for (var o : data.completed(prevFrom, prevTo)) {
            if (o != null && o.date != null) {
                prev.add(o, quantity.getOrDefault(o.id, 0L));
            }
        }
        String suffix = " vs " + spanDays + " ngày trước";
        setDeltaNote(lblRevenueNote, totals.amount, prev.amount, suffix);
        setDeltaNote(lblCountNote, BigDecimal.valueOf(totals.orders), BigDecimal.valueOf(prev.orders),
                " (" + activeDays + " ngày có đơn)");
        setDeltaNote(lblSoldNote, BigDecimal.valueOf(totals.quantity), BigDecimal.valueOf(prev.quantity), suffix);
        setDeltaNote(lblAverageNote, totals.average(), prev.average(), suffix);
    }

    private void setDeltaNote(JLabel lbl, BigDecimal current, BigDecimal previous, String suffix) {
        if (previous.signum() == 0) {
            if (current.signum() == 0) {
                lbl.setForeground(MUTED);
                lbl.setText("= 0% · Kỳ trước không có đơn");
            } else {
                lbl.setForeground(GREEN);
                lbl.setText("▲ Mới phát sinh (kỳ trước: 0)");
            }
            return;
        }
        double pct = current.subtract(previous)
            .multiply(BigDecimal.valueOf(100))
            .divide(previous, 1, RoundingMode.HALF_UP)
            .doubleValue();
        if (pct > 0) {
            lbl.setForeground(GREEN);
            lbl.setText("▲ +" + formatDecimal(pct) + "%" + suffix);
        } else if (pct < 0) {
            lbl.setForeground(RED);
            lbl.setText("▼ " + formatDecimal(pct) + "%" + suffix);
        } else {
            lbl.setForeground(MUTED);
            lbl.setText("= 0%" + suffix);
        }
    }

    private void dinhDangBang() {
        if (tblRevenue.getColumnModel().getColumnCount() < 5) {
            return;
        }
        tblRevenue.getColumnModel().getColumn(0).setPreferredWidth(115);
        tblRevenue.getColumnModel().getColumn(1).setPreferredWidth(120);
        tblRevenue.getColumnModel().getColumn(2).setPreferredWidth(110);
        tblRevenue.getColumnModel().getColumn(3).setPreferredWidth(145);
        tblRevenue.getColumnModel().getColumn(4).setPreferredWidth(135);

        JTableHeader header = tblRevenue.getTableHeader();
        TableCellRenderer baseHeader = header.getDefaultRenderer();
        header.setDefaultRenderer((table, value, isSelected, hasFocus, row, column) -> {
            Component c = baseHeader.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            if (c instanceof JLabel lbl) {
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
                lbl.setHorizontalAlignment(column == 0 ? SwingConstants.LEFT
                        : (column <= 2 ? SwingConstants.CENTER : SwingConstants.RIGHT));
            }
            return c;
        });

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                Object orderObj = table.getValueAt(row, 1);
                long orderCount = (orderObj instanceof Number n) ? n.longValue() : 0L;
                boolean hasOrders = orderCount > 0;

                if (value instanceof BigDecimal bd) {
                    setText(Ui.money(bd));
                }

                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                setHorizontalAlignment(column == 0 ? SwingConstants.LEFT
                        : (column <= 2 ? SwingConstants.CENTER : SwingConstants.RIGHT));
                setFont(new Font("Segoe UI", (column == 3 && hasOrders) ? Font.BOLD : Font.PLAIN, 12));

                if (!isSelected) {
                    c.setBackground(hasOrders
                        ? (row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252))
                        : new Color(250, 251, 253));
                    if (!hasOrders) {
                        setForeground(new Color(148, 163, 184));
                    } else if (column == 3) {
                        setForeground(BLUE);
                    } else {
                        setForeground(INK);
                    }
                }
                return c;
            }
        };

        for (int i = 0; i < 5; i++) {
            tblRevenue.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }
    }

    private void xemDonTheoKyDangChon() {
        int viewRow = tblRevenue.getSelectedRow();
        if (viewRow < 0) {
            Ui.warn(this, "Vui lòng chọn một dòng ngày/tháng trên bảng để xem chi tiết đơn.");
            return;
        }
        String keyStr = String.valueOf(tblRevenue.getValueAt(viewRow, 0));
        List<AdminData.Order> matched = new ArrayList<>();
        BigDecimal sum = BigDecimal.ZERO;

        try {
            if (currentMonthly) {
                YearMonth ym = YearMonth.parse(keyStr);
                for (var o : currentOrders) {
                    if (YearMonth.from(o.date).equals(ym)) {
                        matched.add(o);
                        sum = sum.add(o.total == null ? BigDecimal.ZERO : o.total);
                    }
                }
            } else {
                LocalDate d = LocalDate.parse(keyStr);
                for (var o : currentOrders) {
                    if (d.equals(o.date)) {
                        matched.add(o);
                        sum = sum.add(o.total == null ? BigDecimal.ZERO : o.total);
                    }
                }
            }
        } catch (Exception ex) {
            Ui.warn(this, "Không đọc được mốc thời gian: " + keyStr);
            return;
        }

        if (matched.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Không có đơn hàng hoàn thành nào trong kỳ " + keyStr + ".",
                "Chi tiết đơn hàng",
                JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        Object[][] rows = matched.stream()
            .sorted((a, b) -> Integer.compare(b.id, a.id))
            .map(o -> {
                AdminData.Customer c = data.customers.get(o.customer);
                String tenKH = (c != null && c.name != null && !c.name.isBlank())
                    ? c.name : ("Khách #" + o.customer);
                String payment = (o.payment == null || o.payment.isBlank()) ? "Chưa xác định" : o.payment;
                return new Object[]{
                    o.id,
                    o.date.toString(),
                    tenKH,
                    payment,
                    currentQuantities.getOrDefault(o.id, 0L),
                    Ui.money(o.total == null ? BigDecimal.ZERO : o.total)
                };
            })
            .toArray(Object[][]::new);

        Ui.showRows(
            this,
            "Đơn hoàn thành kỳ " + keyStr + " (" + matched.size() + " đơn · Tổng: " + Ui.money(sum) + " đ)",
            new String[]{"Mã đơn", "Ngày đặt", "Khách hàng", "Thanh toán", "Số sách", "Tổng tiền (đ)"},
            rows
        );
    }

    private void xuatCsv() {
        int rowCount = tblRevenue.getRowCount();
        if (rowCount == 0) {
            Ui.warn(this, "Không có dữ liệu doanh thu để xuất CSV.");
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Lưu báo cáo doanh thu");
        chooser.setFileFilter(new FileNameExtensionFilter("Tệp CSV mở bằng Excel (*.csv)", "csv"));
        chooser.setSelectedFile(new File("bao_cao_doanh_thu_" + LocalDateTime.now().format(FILE_TIME_FMT) + ".csv"));

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getParentFile(), file.getName() + ".csv");
        }

        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            // Ghi BOM UTF-8 để Excel hiển thị đúng tiếng Việt có dấu
            bw.write('\uFEFF');
            bw.write((currentMonthly ? "Tháng đặt" : "Ngày đặt")
                    + ",Đơn hoàn thành,Sách đã bán,Doanh thu (đ),TB/đơn (đ)");
            bw.newLine();

            long sumOrders = 0;
            long sumQty = 0;
            BigDecimal sumAmount = BigDecimal.ZERO;

            for (int r = 0; r < rowCount; r++) {
                String key = String.valueOf(tblRevenue.getValueAt(r, 0));
                long orders = ((Number) tblRevenue.getValueAt(r, 1)).longValue();
                long qty = ((Number) tblRevenue.getValueAt(r, 2)).longValue();
                BigDecimal amount = (BigDecimal) tblRevenue.getValueAt(r, 3);
                BigDecimal avg = (BigDecimal) tblRevenue.getValueAt(r, 4);

                sumOrders += orders;
                sumQty += qty;
                sumAmount = sumAmount.add(amount);

                bw.write(csvEscape(key) + "," + orders + "," + qty + ","
                        + amount.toPlainString() + "," + avg.toPlainString());
                bw.newLine();
            }

            BigDecimal totalAvg = sumOrders == 0
                ? BigDecimal.ZERO
                : sumAmount.divide(BigDecimal.valueOf(sumOrders), 0, RoundingMode.HALF_UP);
            bw.write("TỔNG CỘNG," + sumOrders + "," + sumQty + ","
                    + sumAmount.toPlainString() + "," + totalAvg.toPlainString());
            bw.newLine();

            JOptionPane.showMessageDialog(
                this,
                "Đã xuất báo cáo doanh thu ra tệp:\n" + file.getAbsolutePath(),
                "Xuất CSV thành công",
                JOptionPane.INFORMATION_MESSAGE
            );
        } catch (Exception ex) {
            Ui.warn(this, "Không thể xuất tệp CSV: " + ex.getMessage());
        }
    }

    private String csvEscape(String value) {
        String s = value == null ? "" : value;
        if (s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("\r")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }

    private static String formatDecimal(double val) {
        DecimalFormatSymbols sym = new DecimalFormatSymbols(Locale.US);
        sym.setGroupingSeparator('.');
        sym.setDecimalSeparator(',');
        DecimalFormat df = new DecimalFormat("#,##0.#", sym);
        return df.format(val);
    }

    private static final class RevenueIcon implements Icon {
        private final int kind;

        RevenueIcon(int kind) {
            this.kind = kind;
        }

        @Override
        public int getIconWidth() {
            return 17;
        }

        @Override
        public int getIconHeight() {
            return 17;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D a = (Graphics2D) g.create();
            a.translate(x, y);
            a.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color bg;
            Color fg;
            switch (kind) {
                case 0:
                    bg = new Color(229, 238, 250);
                    fg = BLUE;
                    break;
                case 1:
                    bg = new Color(204, 251, 241);
                    fg = new Color(15, 118, 110);
                    break;
                case 2:
                    bg = new Color(237, 233, 254);
                    fg = new Color(109, 40, 217);
                    break;
                default:
                    bg = new Color(254, 243, 199);
                    fg = new Color(217, 119, 6);
                    break;
            }
            a.setColor(bg);
            a.fillRoundRect(0, 0, 17, 17, 5, 5);
            a.setColor(fg);
            a.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            switch (kind) {
                case 0:
                    a.drawRoundRect(3, 5, 11, 7, 2, 2);
                    a.drawOval(7, 7, 3, 3);
                    break;
                case 1:
                    a.drawRoundRect(3, 3, 11, 11, 2, 2);
                    a.drawLine(6, 8, 8, 10);
                    a.drawLine(8, 10, 12, 6);
                    break;
                case 2:
                    a.drawRoundRect(3, 4, 11, 10, 1, 1);
                    a.drawLine(7, 4, 7, 14);
                    a.drawLine(9, 7, 12, 7);
                    break;
                default:
                    a.drawLine(3, 13, 3, 4);
                    a.drawLine(3, 13, 14, 13);
                    a.drawLine(5, 11, 8, 7);
                    a.drawLine(8, 7, 10, 9);
                    a.drawLine(10, 9, 14, 4);
            }
            a.dispose();
        }
    }

    private static final class TrendChart extends JPanel {
        List<String> labels = List.of();
        List<BigDecimal> points = List.of();
        List<Long> orders = List.of();
        List<Long> sold = List.of();
        double divisor = 1000;
        boolean barMode = false;
        int hoverIndex = -1;
        int lastLeft = 46;
        final int rightPad = 18;
        String emptyMessage = "Không có dữ liệu trong khoảng đã chọn.";

        TrendChart() {
            setBackground(Color.WHITE);
            setToolTipText("");

            addMouseMotionListener(new MouseMotionAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    int idx = indexAt(e.getX());
                    if (idx != hoverIndex) {
                        hoverIndex = idx;
                        repaint();
                    }
                }
            });
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseExited(MouseEvent e) {
                    if (hoverIndex != -1) {
                        hoverIndex = -1;
                        repaint();
                    }
                }
            });
        }

        void setBarMode(boolean barMode) {
            this.barMode = barMode;
            repaint();
        }

        void load(List<String> l, List<BigDecimal> p, List<Long> o, List<Long> s) {
            labels = List.copyOf(l);
            points = List.copyOf(p);
            orders = List.copyOf(o);
            sold = List.copyOf(s);
            hoverIndex = -1;
            double peak = points.stream().mapToDouble(BigDecimal::doubleValue).max().orElse(0);
            if (peak >= 1e9) {
                divisor = 1e9;
            } else if (peak >= 1e6) {
                divisor = 1e6;
            } else if (peak >= 1e4 || peak == 0) {
                divisor = 1e3;
            } else {
                divisor = 1;
            }
            repaint();
        }

        String unit() {
            if (divisor == 1e9) return "tỷ đồng";
            if (divisor == 1e6) return "triệu đồng";
            if (divisor == 1e3) return "nghìn đồng";
            return "đồng";
        }

        int xAt(int i, int w) {
            int plotW = Math.max(1, w - lastLeft - rightPad);
            int n = points.size();
            if (barMode) {
                double slotW = (double) plotW / n;
                return lastLeft + (int) Math.round((i + 0.5) * slotW);
            }
            return lastLeft + (int) Math.round(plotW * (n == 1 ? 0.5 : i / (double) (n - 1)));
        }

        int indexAt(int mx) {
            int w = getWidth();
            int n = points.size();
            if (n == 0 || w < lastLeft + rightPad + 20 || mx < lastLeft - 8 || mx > w - rightPad + 8) {
                return -1;
            }
            int plotW = Math.max(1, w - lastLeft - rightPad);
            int idx;
            if (barMode) {
                idx = (int) Math.floor((mx - lastLeft) / ((double) plotW / n));
            } else if (n == 1) {
                idx = 0;
            } else {
                idx = (int) Math.round((mx - lastLeft) / (double) plotW * (n - 1));
            }
            return Math.max(0, Math.min(n - 1, idx));
        }

        @Override
        public String getToolTipText(MouseEvent e) {
            int i = indexAt(e.getX());
            if (i < 0) {
                return null;
            }
            String extra = (i < orders.size() && i < sold.size())
                ? " (" + orders.get(i) + " đơn · " + sold.get(i) + " sách)"
                : "";
            return labels.get(i) + ": " + Ui.money(points.get(i)) + " đ" + extra;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D a = (Graphics2D) g.create();
            a.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            a.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            a.setFont(SMALL);
            FontMetrics fm = a.getFontMetrics();

            int w = getWidth();
            int h = getHeight();
            int top = 18;
            int bottom = 24;
            int ph = h - top - bottom;
            if (w < 100 || ph < 30) {
                a.dispose();
                return;
            }
            if (points.isEmpty()) {
                a.setColor(MUTED);
                a.drawString(emptyMessage, Math.max(8, (w - fm.stringWidth(emptyMessage)) / 2), h / 2);
                a.dispose();
                return;
            }

            double peak = points.stream().mapToDouble(BigDecimal::doubleValue).max().orElse(0) / divisor;
            double step;
            if (peak <= 0) {
                step = 1;
            } else {
                double raw = Math.max(0.01, peak / 4.0);
                double base = Math.pow(10, Math.floor(Math.log10(raw)));
                double norm = raw / base;
                step = (norm <= 1 ? 1 : norm <= 2 ? 2 : norm <= 5 ? 5 : 10) * base;
            }
            double maximum = step * 4.0;

            String[] tickTexts = new String[5];
            int maxTickW = 0;
            for (int j = 0; j <= 4; j++) {
                tickTexts[j] = formatDecimal(j * step);
                maxTickW = Math.max(maxTickW, fm.stringWidth(tickTexts[j]));
            }
            lastLeft = Math.max(44, maxTickW + 12);
            int plotW = Math.max(10, w - lastLeft - rightPad);

            for (int j = 0; j <= 4; j++) {
                int y = top + ph - (int) Math.round(ph * j / 4.0);
                a.setColor(new Color(228, 234, 242));
                a.drawLine(lastLeft, y, w - rightPad, y);
                a.setColor(MUTED);
                a.drawString(tickTexts[j], lastLeft - 7 - fm.stringWidth(tickTexts[j]), y + 4);
            }

            int n = points.size();
            int[] xs = new int[n];
            int[] ys = new int[n];
            for (int i = 0; i < n; i++) {
                xs[i] = xAt(i, w);
                ys[i] = top + ph - (int) Math.round(ph * (points.get(i).doubleValue() / divisor) / maximum);
            }

            // Vạch gióng dọc khi rê chuột
            if (hoverIndex >= 0 && hoverIndex < n) {
                a.setColor(new Color(148, 163, 184, 150));
                a.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                        10f, new float[]{4f, 4f}, 0f));
                a.drawLine(xs[hoverIndex], top, xs[hoverIndex], top + ph);
                a.setStroke(new BasicStroke(1f));
            }

            if (barMode) {
                double slotW = (double) plotW / n;
                int barW = Math.max(6, Math.min(34, (int) (slotW * 0.56)));
                for (int i = 0; i < n; i++) {
                    int barH = Math.max(0, top + ph - ys[i]);
                    boolean active = (i == hoverIndex);
                    a.setColor(active ? new Color(29, 78, 216) : new Color(59, 130, 246));
                    if (barH > 0) {
                        a.fillRoundRect(xs[i] - barW / 2, ys[i], barW, barH, 4, 4);
                        if (barH > 4) {
                            a.fillRect(xs[i] - barW / 2, ys[i] + barH - 4, barW, 4);
                        }
                    }
                }
            } else {
                Path2D line = new Path2D.Double();
                Path2D area = new Path2D.Double();
                for (int i = 0; i < n; i++) {
                    if (i == 0) {
                        line.moveTo(xs[i], ys[i]);
                        area.moveTo(xs[i], top + ph);
                        area.lineTo(xs[i], ys[i]);
                    } else {
                        line.lineTo(xs[i], ys[i]);
                        area.lineTo(xs[i], ys[i]);
                    }
                }
                if (n > 1) {
                    area.lineTo(xs[n - 1], top + ph);
                    area.closePath();
                    a.setPaint(new GradientPaint(0, top, new Color(39, 91, 160, 48),
                            0, top + ph, new Color(39, 91, 160, 4)));
                    a.fill(area);

                    a.setColor(BLUE);
                    a.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    a.draw(line);
                }
                if (n <= 31) {
                    for (int i = 0; i < n; i++) {
                        int r = (i == hoverIndex) ? 5 : 3;
                        a.setColor(Color.WHITE);
                        a.fillOval(xs[i] - r - 1, ys[i] - r - 1, (r + 1) * 2, (r + 1) * 2);
                        a.setColor(i == hoverIndex ? new Color(29, 78, 216) : BLUE);
                        a.setStroke(new BasicStroke(i == hoverIndex ? 2f : 1.5f));
                        a.drawOval(xs[i] - r, ys[i] - r, r * 2, r * 2);
                    }
                }
            }

            // Nhãn giá trị nổi gọn trên điểm đang rê chuột
            if (hoverIndex >= 0 && hoverIndex < n) {
                String valText = Ui.money(points.get(hoverIndex)) + " đ";
                int tw = fm.stringWidth(valText) + 12;
                int tx = Math.max(lastLeft, Math.min(w - rightPad - tw, xs[hoverIndex] - tw / 2));
                int ty = Math.max(2, ys[hoverIndex] - 24);
                a.setColor(INK);
                a.fillRoundRect(tx, ty, tw, 17, 6, 6);
                a.setColor(Color.WHITE);
                a.drawString(valText, tx + 6, ty + 12);
            }

            // Nhãn trục X không đè nhau
            int stride = n <= 7 ? 1 : Math.max(1, (int) Math.ceil((n - 1) / 5.0));
            Set<Integer> ticks = new LinkedHashSet<>();
            for (int i = 0; i < n; i += stride) {
                ticks.add(i);
            }
            ticks.add(n - 1);
            for (int i : ticks) {
                String text = labels.get(i);
                int tw = fm.stringWidth(text);
                int px = Math.max(0, Math.min(w - tw, xs[i] - tw / 2));
                a.setColor(i == hoverIndex ? INK : MUTED);
                a.drawString(text, px, h - 6);
            }
            a.dispose();
        }
    }

    private static final class PaymentChart extends JPanel {
        private static final class PaymentEntry {
            final String name;
            final BigDecimal amount;
            final long count;

            PaymentEntry(String name, BigDecimal amount, long count) {
                this.name = name;
                this.amount = amount;
                this.count = count;
            }
        }

        private List<PaymentEntry> entries = List.of();
        private BigDecimal total = BigDecimal.ZERO;
        private long totalOrders = 0;
        private final Color[] colors = {
            BLUE,
            new Color(51, 148, 135),
            new Color(231, 168, 77),
            new Color(159, 173, 195)
        };

        PaymentChart() {
            setBackground(Color.WHITE);
            setToolTipText("");
        }

        void load(Map<String, BigDecimal> values, Map<String, Long> counts, BigDecimal sum, long totalOrders) {
            List<PaymentEntry> list = new ArrayList<>();
            for (var e : values.entrySet()) {
                list.add(new PaymentEntry(e.getKey(), e.getValue(), counts.getOrDefault(e.getKey(), 0L)));
            }
            list.sort((a, b) -> b.amount.compareTo(a.amount));
            if (list.size() > 4) {
                BigDecimal restAmt = BigDecimal.ZERO;
                long restCnt = 0;
                for (int i = 3; i < list.size(); i++) {
                    restAmt = restAmt.add(list.get(i).amount);
                    restCnt += list.get(i).count;
                }
                list = new ArrayList<>(list.subList(0, 3));
                list.add(new PaymentEntry("Khác", restAmt, restCnt));
            }
            this.entries = list;
            this.total = sum;
            this.totalOrders = totalOrders;
            repaint();
        }

        @Override
        public String getToolTipText(MouseEvent e) {
            if (entries.isEmpty()) {
                return null;
            }
            int h = getHeight();
            int reserveFooter = 24;
            int bodyH = Math.max(40, h - reserveFooter);
            int rh = Math.max(42, Math.min(58, bodyH / entries.size()));
            int start = Math.max(4, (bodyH - rh * entries.size()) / 2);
            int idx = (e.getY() - start) / rh;
            if (e.getY() < start || idx < 0 || idx >= entries.size()) {
                return null;
            }
            PaymentEntry item = entries.get(idx);
            double share = total.signum() == 0 ? 0 : item.amount.doubleValue() * 100.0 / total.doubleValue();
            BigDecimal avg = item.count == 0
                ? BigDecimal.ZERO
                : item.amount.divide(BigDecimal.valueOf(item.count), 0, RoundingMode.HALF_UP);
            return item.name + ": " + Ui.money(item.amount) + " đ (" + formatDecimal(share) + "%) · "
                    + item.count + " đơn · TB " + Ui.money(avg) + " đ/đơn";
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D a = (Graphics2D) g.create();
            a.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            a.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            if (entries.isEmpty()) {
                a.setColor(MUTED);
                a.setFont(SMALL);
                a.drawString("Không có dữ liệu.", 6, 20);
                a.dispose();
                return;
            }

            int w = getWidth();
            int h = getHeight();
            int reserveFooter = 24;
            int bodyH = Math.max(40, h - reserveFooter);
            int rh = Math.max(42, Math.min(58, bodyH / entries.size()));
            int start = Math.max(4, (bodyH - rh * entries.size()) / 2);

            for (int i = 0; i < entries.size(); i++) {
                PaymentEntry item = entries.get(i);
                int y = start + i * rh;
                double share = total.signum() == 0 ? 0 : item.amount.doubleValue() / total.doubleValue();

                a.setFont(new Font("Segoe UI", Font.BOLD, 12));
                FontMetrics fmBold = a.getFontMetrics();
                String pct = formatDecimal(share * 100.0) + "%";
                int pw = fmBold.stringWidth(pct);

                String name = item.name;
                int maxNameW = Math.max(10, w - pw - 20);
                if (fmBold.stringWidth(name) > maxNameW) {
                    while (name.length() > 1 && fmBold.stringWidth(name + "...") > maxNameW) {
                        name = name.substring(0, name.length() - 1);
                    }
                    name = name + "...";
                }

                a.setColor(INK);
                a.drawString(name, 4, y + 12);
                a.setColor(MUTED);
                a.drawString(pct, w - pw - 4, y + 12);

                int barW = Math.max(0, w - 8);
                a.setColor(new Color(233, 239, 246));
                a.fillRoundRect(4, y + 18, barW, 8, 4, 4);
                a.setColor(colors[i % colors.length]);
                a.fillRoundRect(4, y + 18,
                        (int) Math.round(barW * Math.max(0, Math.min(1, share))), 8, 4, 4);

                a.setColor(MUTED);
                a.setFont(SMALL);
                a.drawString(Ui.money(item.amount) + " đ · " + item.count + " đơn", 4, y + 39);
            }

            // Dòng tổng kết gọn ở cuối thẻ phương thức thanh toán
            if (h >= start + entries.size() * rh + 18) {
                a.setColor(BORDER_LIGHT);
                a.drawLine(4, h - 22, w - 4, h - 22);
                a.setFont(new Font("Segoe UI", Font.BOLD, 11));
                a.setColor(INK);
                a.drawString("Tổng: " + Ui.money(total) + " đ", 4, h - 7);
                String ordText = totalOrders + " đơn";
                a.setColor(MUTED);
                a.drawString(ordText, w - a.getFontMetrics().stringWidth(ordText) - 4, h - 7);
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
