package model;

import java.time.LocalDate;

public class ChiTietPhieuMuon {
    private int maPhieuMuon;
    private int maSach;
    private int soLuong;
    private LocalDate ngayTra;
    private String ghiChu;


    public ChiTietPhieuMuon(int maPhieuMuon, int maSach, int soLuong, String ghiChu) {
        if (maPhieuMuon <= 0) {
            throw new IllegalArgumentException("Mã phiếu mượn phải lớn hơn 0.");
        }
        if (maSach <= 0) {
            throw new IllegalArgumentException("Mã sách phải lớn hơn 0.");
        }
        this.maPhieuMuon = maPhieuMuon;
        this.maSach = maSach;
        setSoLuong(soLuong);
        setNgayTra(null);
        setGhiChu(ghiChu);
    }

    public ChiTietPhieuMuon(int maPhieuMuon, int maSach, int soLuong,
                            LocalDate ngayTra, String ghiChu) {
        if (maPhieuMuon <= 0) {
            throw new IllegalArgumentException("Mã phiếu mượn phải lớn hơn 0.");
        }
        if (maSach <= 0) {
            throw new IllegalArgumentException("Mã sách phải lớn hơn 0.");
        }
        this.maPhieuMuon = maPhieuMuon;
        this.maSach = maSach;
        setSoLuong(soLuong);
        setNgayTra(ngayTra);
        setGhiChu(ghiChu);
    }

    // --- GETTERS ---
    public int getMaPhieuMuon() {
        return this.maPhieuMuon;
    }

    public int getMaSach() {
        return this.maSach;
    }

    public int getSoLuong() {
        return this.soLuong;
    }

    public LocalDate getNgayTra() {
        return this.ngayTra;
    }

    public String getGhiChu() {
        return this.ghiChu;
    }

    // --- SETTERS ---
    public void setSoLuong(int soLuong) {
        if (soLuong <= 0) {
            throw new IllegalArgumentException("Số lượng sách mượn phải lớn hơn 0.");
        }
        this.soLuong = soLuong;
    }

    public void setNgayTra(LocalDate ngayTra) {
        if (ngayTra != null && ngayTra.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Ngày trả không được lớn hơn ngày hiện tại (" + LocalDate.now() + ").");
        }
        this.ngayTra = ngayTra;
    }

    public void setGhiChu(String ghiChu) {
        if (ghiChu == null || ghiChu.isBlank()) {
            this.ghiChu = null;
            return;
        }
        String cleanNote = ghiChu.trim();
        if (cleanNote.length() > 255) {
            throw new IllegalArgumentException("Ghi chú không được vượt quá 255 ký tự.");
        }
        this.ghiChu = cleanNote;
    }

    /*---Phụ--- */
    public boolean isDaTra() {
        return this.ngayTra != null;
    }

    public void traSachHomNay() {
        if (isDaTra()) {
            throw new IllegalStateException("Sách này đã được trả trước đó vào ngày " + this.ngayTra + ".");
        }
        this.ngayTra = LocalDate.now();
    }
}
