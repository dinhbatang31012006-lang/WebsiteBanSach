package BUS;

import DAO.MaGiamGiaDAO;
import DTO.MaGiamGiaDTO;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.Locale;

public class MaGiamGiaBUS {

    private final MaGiamGiaDAO dao = new MaGiamGiaDAO();

    public MaGiamGiaDTO kiemTraMa(
            int maTaiKhoan, String maCode)
            throws SQLException {

        if (maCode == null || maCode.trim().isEmpty()) {
            return null;
        }

        maCode = maCode.trim().toUpperCase(Locale.ROOT);

        return dao.kiemTraMa(maTaiKhoan, maCode);
    }

    public BigDecimal tinhTienGiam(
            BigDecimal tamTinh, BigDecimal phanTram) {

        return tamTinh.multiply(phanTram)
                .movePointLeft(2)
                .setScale(0, RoundingMode.HALF_UP)
                .min(tamTinh);
    }
}