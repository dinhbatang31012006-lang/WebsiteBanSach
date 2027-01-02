package BUS;

import DAO.SachDAO;
import DTO.SachDTO;
import java.sql.SQLException;
import java.util.List;

public class SachBUS {

    private final SachDAO sachDAO = new SachDAO();

    public List<SachDTO> layDanhSachSach()
            throws SQLException {

        return sachDAO.layDanhSachSach();
    }

    public boolean kiemTraSoLuong(SachDTO sach, int soLuong) {

        return soLuong > 0
                && soLuong <= sach.getSoLuongTon();
    }
}