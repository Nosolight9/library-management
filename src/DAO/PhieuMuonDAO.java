package DAO;

import database.DBConnection;
import model.PhieuMuon;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// DAO của bảng PhieuMuon
public class PhieuMuonDAO {

    // Câu SELECT dùng chung, kèm số sách chưa trả
    private static final String SELECT_PHIEU =
            "SELECT pm.MaPhieuMuon, pm.MaDocGia, pm.NgayMuon, pm.HanTra, pm.TrangThai, " +
            "(SELECT COUNT(*) FROM ChiTietPhieuMuon ct WHERE ct.MaPhieuMuon = pm.MaPhieuMuon AND ct.NgayTra IS NULL) AS SoSachChuaTra, " +
            "(SELECT COUNT(*) FROM ChiTietPhieuMuon ct WHERE ct.MaPhieuMuon = pm.MaPhieuMuon) AS TongChiTiet " +
            "FROM PhieuMuon pm ";

    // Đổi 1 dòng kết quả thành PhieuMuon, tự tính trạng thái
    private PhieuMuon mapResultSetToPhieuMuon(ResultSet rs) throws SQLException {
        int maPhieuMuon = rs.getInt("MaPhieuMuon");
        int maDocGia = rs.getInt("MaDocGia");
        LocalDate ngayMuon = rs.getDate("NgayMuon").toLocalDate();
        LocalDate hanTra = rs.getDate("HanTra").toLocalDate();

        boolean conSachChuaTra = rs.getInt("TongChiTiet") == 0 || rs.getInt("SoSachChuaTra") > 0;

        return new PhieuMuon(maPhieuMuon, maDocGia, ngayMuon, hanTra, conSachChuaTra);
    }

    // Lấy tất cả phiếu mượn
    public List<PhieuMuon> getAll() throws SQLException {
        List<PhieuMuon> danhSach = new ArrayList<>();
        String sql = SELECT_PHIEU;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                danhSach.add(mapResultSetToPhieuMuon(rs));
            }
        }
        return danhSach;
    }

    // Lấy phiếu theo mã
    public PhieuMuon getById(int maPhieuMuon) throws SQLException {
        String sql = SELECT_PHIEU + "WHERE pm.MaPhieuMuon = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, maPhieuMuon);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToPhieuMuon(rs);
                }
            }
        }
        return null;
    }

    // Thêm phiếu, trả về mã phiếu mới (-1 nếu lỗi)
    public int insert(PhieuMuon phieuMuon) throws SQLException {
        String sql = "INSERT INTO PhieuMuon (MaDocGia, NgayMuon, HanTra, TrangThai) VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, phieuMuon.getMaDocGia());
            ps.setDate(2, Date.valueOf(phieuMuon.getNgayMuon()));
            ps.setDate(3, Date.valueOf(phieuMuon.getHanTra()));
            ps.setString(4, phieuMuon.getTrangThai());

            int affectedRows = ps.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        return generatedKeys.getInt(1);
                    }
                }
            }
        }
        return -1;
    }

    // Sửa phiếu
    public boolean update(PhieuMuon phieuMuon) throws SQLException {
        String sql = "UPDATE PhieuMuon SET MaDocGia = ?, NgayMuon = ?, HanTra = ?, TrangThai = ? WHERE MaPhieuMuon = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, phieuMuon.getMaDocGia());
            ps.setDate(2, Date.valueOf(phieuMuon.getNgayMuon()));
            ps.setDate(3, Date.valueOf(phieuMuon.getHanTra()));
            ps.setString(4, phieuMuon.getTrangThai());
            ps.setInt(5, phieuMuon.getMaPhieuMuon());
            return ps.executeUpdate() > 0;
        }
    }
    // Xóa phiếu (lỗi nếu còn chi tiết)
    public boolean delete(int maPhieuMuon) throws SQLException {
        String sql = "DELETE FROM PhieuMuon WHERE MaPhieuMuon = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maPhieuMuon);

            return ps.executeUpdate() > 0;
        }
    }

    // Lấy các phiếu của 1 độc giả
    public List<model.PhieuMuon> getByDocGia(int maDocGia) throws SQLException {
        List<model.PhieuMuon> danhSach = new ArrayList<>();
        String sql = SELECT_PHIEU + "WHERE pm.MaDocGia = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maDocGia);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    danhSach.add(mapResultSetToPhieuMuon(rs));
                }
            }
        }
        return danhSach;
    }
    // Cập nhật cột TrangThai
    public boolean updateTrangThai(int maPhieuMuon, String trangThaiMoi) throws SQLException {
        String sql = "UPDATE PhieuMuon SET TrangThai = ? WHERE MaPhieuMuon = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, trangThaiMoi);
            ps.setInt(2, maPhieuMuon);
            return ps.executeUpdate() > 0;
        }
    }
}
