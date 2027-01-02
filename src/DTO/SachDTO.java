package DTO;

import java.math.BigDecimal;

public class SachDTO {

    private final int maSach;
    private final String tenSach;
    private final BigDecimal gia;
    private final int soLuongTon;
    private final String moTa;
    private final String hinhAnh;

    public SachDTO(int maSach, String tenSach, BigDecimal gia,
                   int soLuongTon, String moTa, String hinhAnh) {

        this.maSach = maSach;
        this.tenSach = tenSach;
        this.gia = gia;
        this.soLuongTon = soLuongTon;
        this.moTa = moTa;
        this.hinhAnh = hinhAnh;
    }

    public int getMaSach() {
        return maSach;
    }

    public String getTenSach() {
        return tenSach;
    }

    public BigDecimal getGia() {
        return gia;
    }

    public int getSoLuongTon() {
        return soLuongTon;
    }

    public String getMoTa() {
        return moTa;
    }

    public String getHinhAnh() {
        return hinhAnh;
    }
}