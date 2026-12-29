package admin;
import javax.swing.*;
import javax.swing.table.*;
import javax.swing.event.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.geom.*;
import java.awt.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.regex.Pattern;

final class Ui {
    private Ui(){}
    static final Color NAV=new Color(25,42,64), ACCENT=new Color(39,91,160);
    private static final Color BORDER=new Color(218,226,236), INK=new Color(30,46,65),
        MUTED=new Color(96,112,130), STRIPE=new Color(248,250,253);
    // Phan trang tri runtime: cac JButton va JPanel van la component Swing chuan.
    static void stylePage(Component c){
        if(c instanceof JButton b){
            boolean nav=b.getBackground().equals(NAV);
            b.setUI(new RoundedButtonUI(nav));
            b.setContentAreaFilled(false);b.setOpaque(false);b.setBorderPainted(false);
            b.setRolloverEnabled(true);b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            b.setBorder(BorderFactory.createEmptyBorder(4,10,4,10));
            if(!nav && !b.getBackground().equals(ACCENT)){
                b.setForeground(INK);b.setBackground(new Color(237,242,249));
            }
            return;
        }
        if(c instanceof JTextField f){
            f.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER,1,true),BorderFactory.createEmptyBorder(2,7,2,7)));
            f.setForeground(INK);return;
        }
        if(c instanceof JTextArea a){a.setBorder(BorderFactory.createEmptyBorder(4,6,4,6));a.setForeground(INK);return;}
        if(c instanceof JComboBox<?> b){b.setBorder(BorderFactory.createLineBorder(BORDER,1,true));b.setForeground(INK);return;}
        if(c instanceof JScrollPane sp){
            if(!(sp.getBorder() instanceof EmptyBorder)){sp.setBorder(BorderFactory.createLineBorder(BORDER,1,true));}
            sp.getViewport().setBackground(Color.WHITE);
        }
        if(c instanceof JPanel p && Color.WHITE.equals(p.getBackground()) && p.getBorder() instanceof EmptyBorder eb && eb.getBorderInsets().top>=10){
            p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER,1,true),eb));
        }
        if(c instanceof Container container && !(c instanceof JTable)){
            for(Component child:container.getComponents()){
                if(child instanceof JPanel || child instanceof JScrollPane || child instanceof JViewport ||
                        child instanceof JButton || child instanceof JTextField || child instanceof JTextArea || child instanceof JComboBox<?>)stylePage(child);
            }
        }
    }
    static void navButton(JButton b,int index){
        b.setUI(new RoundedButtonUI(true));b.setIcon(new MenuIcon(index));b.setIconTextGap(11);
        b.setHorizontalAlignment(SwingConstants.LEFT);b.setFont(new Font("Segoe UI",Font.BOLD,14));
        b.setBorder(BorderFactory.createEmptyBorder(5,12,5,8));
    }
    private static class RoundedButtonUI extends BasicButtonUI {
        private final boolean nav;
        RoundedButtonUI(boolean nav){this.nav=nav;}
        @Override public void paint(Graphics g,JComponent component){
            AbstractButton b=(AbstractButton)component;Graphics2D g2=(Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            Color bg=b.getBackground();
            if(b.getModel().isPressed())bg=bg.darker();
            else if(b.getModel().isRollover())bg=nav?new Color(49,72,101):bg.darker();
            if(!b.isEnabled())bg=new Color(230,235,242);
            g2.setColor(bg);g2.fillRoundRect(0,0,b.getWidth(),b.getHeight(),10,10);
            if(!nav && !b.getBackground().equals(ACCENT)){
                g2.setColor(BORDER);g2.drawRoundRect(0,0,b.getWidth()-1,b.getHeight()-1,10,10);
            }
            if(b.isFocusOwner()){
                g2.setColor(nav?new Color(180,207,245):new Color(100,155,225));
                g2.drawRoundRect(1,1,b.getWidth()-3,b.getHeight()-3,10,10);
            }
            g2.dispose();super.paint(g,b);
        }
    }
    private static class MenuIcon implements Icon {
        final int kind;MenuIcon(int kind){this.kind=kind;}
        public int getIconWidth(){return 18;}public int getIconHeight(){return 18;}
        public void paintIcon(Component c,Graphics g,int x,int y){
            Graphics2D a=(Graphics2D)g.create();a.translate(x,y);a.setColor(c.getForeground());
            a.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            a.setStroke(new BasicStroke(1.55f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
            switch(kind){
                case 0: for(int i=0;i<2;i++)for(int j=0;j<2;j++)a.drawRoundRect(1+i*9,1+j*9,6,6,1,1);break;
                case 1: a.drawRoundRect(2,1,14,16,2,2);a.drawLine(6,2,6,16);a.drawLine(8,6,13,6);a.drawLine(8,10,13,10);break;
                case 2: a.drawRoundRect(1,5,16,11,2,2);a.drawLine(2,5,2,2);a.drawLine(2,2,7,2);a.drawLine(7,2,10,5);break;
                case 3: a.drawRoundRect(3,3,12,14,2,2);a.drawRoundRect(6,1,6,4,1,1);a.drawLine(6,8,12,8);a.drawLine(6,12,12,12);break;
                case 4: a.drawOval(6,1,6,6);a.drawArc(3,8,12,10,0,180);a.drawLine(3,13,3,16);a.drawLine(15,13,15,16);break;
                case 5: a.drawLine(1,1,1,16);a.drawLine(1,16,17,16);a.drawRect(4,10,2,5);a.drawRect(8,6,2,9);a.drawRect(12,2,2,13);break;
                default: a.drawRoundRect(3,8,12,9,2,2);a.drawArc(5,1,8,13,0,180);a.drawLine(9,11,9,14);
            }a.dispose();
        }
    }
    private static class RowRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable table,Object value,boolean selected,boolean focus,int row,int col){
            Object shown=value instanceof BigDecimal b?Ui.money(b):value;
            super.getTableCellRendererComponent(table,shown,selected,focus,row,col);
            setBorder(BorderFactory.createEmptyBorder(0,9,0,9));setFont(table.getFont());
            setToolTipText(shown==null?null:shown.toString());
            setHorizontalAlignment(value instanceof Number?SwingConstants.RIGHT:SwingConstants.LEFT);
            setBackground(selected?new Color(221,233,250):row%2==0?Color.WHITE:STRIPE);
            setForeground(INK);
            if(value instanceof String status){
                Color tone=switch(status){
                    case "Hoàn thành","Hoạt động","Đang bán"->new Color(29,119,83);
                    case "Chờ xác nhận"->new Color(157,104,26);
                    case "Đang giao","Đã xác nhận"->ACCENT;
                    case "Đã hủy","Bị khóa","Ngừng bán"->new Color(161,73,73);
                    default->null;
                };
                if(tone!=null){setForeground(tone);setFont(table.getFont().deriveFont(Font.BOLD));}
            }
            return this;
        }
    }
    static void table(JTable t) {
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setGridColor(new Color(234,239,246));t.setBackground(Color.WHITE);t.setForeground(INK);
        t.setSelectionBackground(new Color(221,233,250));t.setSelectionForeground(INK);
        t.setShowVerticalLines(false);t.setIntercellSpacing(new Dimension(0,1));
        JTableHeader h=t.getTableHeader();h.setBackground(new Color(239,243,249));h.setForeground(INK);
        h.setFont(new Font("Segoe UI",Font.BOLD,13));h.setPreferredSize(new Dimension(0,34));
        TableCellRenderer base=h.getDefaultRenderer();
        h.setDefaultRenderer((table,value,selected,focus,row,col)->{
            Component c=base.getTableCellRendererComponent(table,value,selected,focus,row,col);
            c.setBackground(new Color(239,243,249));c.setForeground(INK);c.setFont(h.getFont());
            if(c instanceof JLabel label){label.setOpaque(true);label.setHorizontalAlignment(SwingConstants.LEFT);
                label.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0,0,1,0,BORDER),BorderFactory.createEmptyBorder(0,9,0,5)));}
            return c;
        });
        RowRenderer r=new RowRenderer();t.setDefaultRenderer(Object.class,r);t.setDefaultRenderer(Number.class,r);
        if(t.getParent() instanceof JViewport vp && vp.getParent() instanceof JScrollPane sp)sp.setColumnHeaderView(h);
        t.setAutoCreateRowSorter(true);t.setFillsViewportHeight(true);t.setRowHeight(31);
    }
    static void rows(JTable table,String[] cols,Object[][] values) {
        table.clearSelection();
        table.setModel(new DefaultTableModel(values,cols){
            @Override public boolean isCellEditable(int r,int c){return false;}
            @Override public Class<?> getColumnClass(int c){for(int r=0;r<getRowCount();r++){Object o=getValueAt(r,c);if(o!=null)return o.getClass();}return Object.class;}
        });
        table.setRowSorter(new TableRowSorter<>(table.getModel()));
        RowRenderer money = new RowRenderer();
        for(int i=0;i<cols.length;i++){
            if(cols[i].contains("(đ)"))table.getColumnModel().getColumn(i).setCellRenderer(money);
            if(cols[i].startsWith("Mã")){int w=cols[i].length()>3?86:60;table.getColumnModel().getColumn(i).setMinWidth(w-5);table.getColumnModel().getColumn(i).setPreferredWidth(w);table.getColumnModel().getColumn(i).setMaxWidth(w+10);}
            else if(cols[i].startsWith("Tồn")){int w=cols[i].length()>3?86:60;table.getColumnModel().getColumn(i).setMinWidth(w-5);table.getColumnModel().getColumn(i).setPreferredWidth(w);table.getColumnModel().getColumn(i).setMaxWidth(w+10);}
            else if(cols[i].equals("Thể loại")){table.getColumnModel().getColumn(i).setPreferredWidth(150);}
            else if(cols[i].equals("Trạng thái")){table.getColumnModel().getColumn(i).setPreferredWidth(115);}
            else if(cols[i].equals("Số sách")){table.getColumnModel().getColumn(i).setMaxWidth(100);}
            else if(cols[i].contains("Tên")||cols[i].contains("Khách")||cols[i].contains("Mô tả"))table.getColumnModel().getColumn(i).setPreferredWidth(170);
        }
    }
    static void search(JTextField field,JTable table){
        field.getDocument().addDocumentListener(new DocumentListener(){
            public void insertUpdate(DocumentEvent e){filter(field,table);}
            public void removeUpdate(DocumentEvent e){filter(field,table);}
            public void changedUpdate(DocumentEvent e){filter(field,table);}
        });
    }
    @SuppressWarnings("unchecked") static void filter(JTextField field,JTable table){
        if(table.getRowSorter() instanceof TableRowSorter<?> sorter){
            String q=field.getText().trim();
            ((TableRowSorter<TableModel>)sorter).setRowFilter(q.isEmpty()?null:RowFilter.regexFilter("(?iu)"+Pattern.quote(q)));
        }
    }
    static int selectedId(JTable table){int r=table.convertRowIndexToModel(table.getSelectedRow());return ((Number)table.getModel().getValueAt(r,0)).intValue();}
    static String money(BigDecimal v){NumberFormat n=NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN"));n.setMaximumFractionDigits(2);return n.format(v);}
    static String required(JTextField f,String label){String v=f.getText().trim();if(v.isEmpty())throw new IllegalArgumentException(label+" không được để trống.");return v;}
    static void warn(Component c,String message){JOptionPane.showMessageDialog(c,message,"Thông báo",JOptionPane.WARNING_MESSAGE);}
    static boolean confirm(Component c,String message){return JOptionPane.showConfirmDialog(c,message,"Xác nhận",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION;}
    static void showRows(Component parent,String title,String[] cols,Object[][] values){
        JTable t=new JTable();table(t);rows(t,cols,values);
        JScrollPane sp=new JScrollPane(t);sp.setPreferredSize(new Dimension(650,300));
        JOptionPane.showMessageDialog(parent,sp,title,JOptionPane.PLAIN_MESSAGE);
    }
}
