package DTO;

import java.math.BigDecimal;

public class MaGiamGiaDTO {

    private final String maCode;
    private final BigDecimal phanTram;
    private final int soLuotConLai;

    public MaGiamGiaDTO(String maCode,
                       BigDecimal phanTram,
                       int soLuotConLai) {

        this.maCode = maCode;
        this.phanTram = phanTram;
        this.soLuotConLai = soLuotConLai;
    }

    public String getMaCode() {
        return maCode;
    }

    public BigDecimal getPhanTram() {
        return phanTram;
    }

    public int getSoLuotConLai() {
        return soLuotConLai;
    }
}