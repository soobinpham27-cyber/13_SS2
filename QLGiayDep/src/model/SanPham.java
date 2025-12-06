package model;

public class SanPham {
    private String maSP;
    private String tenSP;
    private String loai;
    private double giaBan;
    private int soLuongTon;
    private String maNCC;

    public SanPham() {}

    public SanPham(String maSP, String tenSP, String loai, double giaBan, int soLuongTon, String maNCC) {
        this.maSP = maSP;
        this.tenSP = tenSP;
        this.loai = loai;
        this.giaBan = giaBan;
        this.soLuongTon = soLuongTon;
        this.maNCC = maNCC;
    }

    // Getter & Setter
    public String getMaSP() { return maSP; }
    public void setMaSP(String maSP) { this.maSP = maSP; }

    public String getTenSP() { return tenSP; }
    public void setTenSP(String tenSP) { this.tenSP = tenSP; }

    public String getLoai() { return loai; }
    public void setLoai(String loai) { this.loai = loai; }

    public double getGiaBan() { return giaBan; }
    public void setGiaBan(double giaBan) { this.giaBan = giaBan; }

    public int getSoLuongTon() { return soLuongTon; }
    public void setSoLuongTon(int soLuongTon) { this.soLuongTon = soLuongTon; }

    public String getMaNCC() { return maNCC; }
    public void setMaNCC(String maNCC) { this.maNCC = maNCC; }

    @Override
    public String toString() {
        return "SanPham{" +
                "maSP='" + maSP + '\'' +
                ", tenSP='" + tenSP + '\'' +
                ", giaBan=" + giaBan +
                ", soLuongTon=" + soLuongTon +
                '}';
    }
}