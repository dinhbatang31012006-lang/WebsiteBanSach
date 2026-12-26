import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

final class ChiTietSach {
    static JPanel noiDung(DieuHuong.Sach s) {
        JPanel body = new JPanel(new BorderLayout(25, 0));
        body.setName("chiTietSach");
        body.setBackground(Color.WHITE);
        body.setBorder(new EmptyBorder(25,27,25,27));
        JPanel text=new JPanel();
        text.setLayout(new BoxLayout(text,BoxLayout.Y_AXIS));
        text.setOpaque(false);
        text.setPreferredSize(new Dimension(388,173));
        text.add(Box.createVerticalGlue());
        text.add(paragraph("ten",s.ten(),20,Font.BOLD,DieuHuong.XANH));
        text.add(Box.createVerticalStrut(5));
        text.add(paragraph("tacGia",s.tacGia(),14,Font.PLAIN,new Color(0x5b605d)));
        text.add(Box.createVerticalStrut(17));
        text.add(paragraph("nhan","Mô tả",15,Font.BOLD,DieuHuong.XANH));
        text.add(Box.createVerticalStrut(5));
        text.add(paragraph("moTa",s.moTa(),15,Font.PLAIN,new Color(0x303d34)));
        text.add(Box.createVerticalGlue());
        body.add(text, BorderLayout.CENTER);
        return body;
    }
    private static JTextArea paragraph(String name,String value,int size,int style,Color color) {
        JTextArea area = new JTextArea(value);
        area.setName(name);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(false);
        area.setOpaque(false);
        area.setBorder(null);
        area.setMargin(new Insets(0,0,0,0));
        area.setFont(new Font(Font.SANS_SERIF,style,size));
        area.setForeground(color);
        area.setSize(386,800);
        area.setMaximumSize(new Dimension(388,area.getPreferredSize().height));
        return area;
    }
    static void mo(Component parent,DieuHuong.Sach sach) {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(parent),"Chi tiết",Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        dialog.setContentPane(noiDung(sach));
        dialog.getRootPane().registerKeyboardAction(e->dialog.dispose(),
              KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE,0),JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.setResizable(false);
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }
}
