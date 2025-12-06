package model;

import java.util.Date;

public class DonHang {
    private String maDH;
    private Date ngayLap;
    private String maKH;
    private String maNV;
    private double tongTien;
    private String trangThai;

    public DonHang() {}

    public DonHang(String maDH, Date ngayLap, String maKH, String maNV, double tongTien, String trangThai) {
        this.maDH = maDH;
        this.ngayLap = ngayLap;
        this.maKH = maKH;
        this.maNV = maNV;
        this.tongTien = tongTien;
        this.trangThai = trangThai;
    }

    public String getMaDH() { return maDH; }
    public void setMaDH(String maDH) { this.maDH = maDH; }

    public Date getNgayLap() { return ngayLap; }
    public void setNgayLap(Date ngayLap) { this.ngayLap = ngayLap; }

    public String getMaKH() { return maKH; }
    public void setMaKH(String maKH) { this.maKH = maKH; }

    public String getMaNV() { return maNV; }
    public void setMaNV(String maNV) { this.maNV = maNV; }

    public double getTongTien() { return tongTien; }
    public void setTongTien(double tongTien) { this.tongTien = tongTien; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }
}