package DAO;
import database.DBConnection;
import model.DocGia;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// DAO của bảng DocGia
public class DocGiaDAO {

    // Đổi 1 dòng kết quả thành đối tượng DocGia
    private DocGia mapResultSetToDocGia(ResultSet rs) throws SQLException {
        int maDocGia = rs.getInt("MaDocGia");
        String hoTen = rs.getString("HoTen");

        Date sqlNgaySinh = rs.getDate("NgaySinh");
        LocalDate ngaySinh = (sqlNgaySinh != null) ? sqlNgaySinh.toLocalDate() : null;

        String gioiTinh = rs.getString("GioiTinh");
        String diaChi = rs.getString("DiaChi");
        String soDienThoai = rs.getString("SoDienThoai");
        String email = rs.getString("Email");

        Date sqlNgayDangKy = rs.getDate("NgayDangKy");
        LocalDate ngayDangKy = (sqlNgayDangKy != null) ? sqlNgayDangKy.toLocalDate() : null;

        return new DocGia(maDocGia, hoTen, ngaySinh, gioiTinh, diaChi, soDienThoai, email, ngayDangKy);
    }

    // Lấy tất cả độc giả
    public List<DocGia> getAll() throws SQLException {
        List<DocGia> danhSach = new ArrayList<>();
        String sql = "SELECT MaDocGia, HoTen, NgaySinh, GioiTinh, DiaChi, SoDienThoai, Email, NgayDangKy FROM DocGia";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                danhSach.add(mapResultSetToDocGia(rs));
            }
        }
        return danhSach;
    }

    // Lấy độc giả theo mã
    public DocGia getById(int maDocGia) throws SQLException {
        String sql = "SELECT MaDocGia, HoTen, NgaySinh, GioiTinh, DiaChi, SoDienThoai, Email, NgayDangKy FROM DocGia WHERE MaDocGia = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, maDocGia);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToDocGia(rs);
                }
            }
        }
        return null;
    }

    // Thêm độc giả
    public boolean insert(DocGia docGia) throws SQLException {
        String sql = "INSERT INTO DocGia (HoTen, NgaySinh, GioiTinh, DiaChi, SoDienThoai, Email, NgayDangKy) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, docGia.getTenDocGia());
            ps.setDate(2, docGia.getNgaySinh() != null ? Date.valueOf(docGia.getNgaySinh()) : null);
            ps.setString(3, docGia.getGioiTinh());
            ps.setString(4, docGia.getDiaChi());
            ps.setString(5, docGia.getSoDienThoai());
            ps.setString(6, docGia.getEmail());
            ps.setDate(7, Date.valueOf(docGia.getNgayDangKy()));

            return ps.executeUpdate() > 0;
        }
    }

    // Sửa độc giả
    public boolean update(DocGia docGia) throws SQLException {
        String sql = "UPDATE DocGia SET HoTen = ?, NgaySinh = ?, GioiTinh = ?, DiaChi = ?, SoDienThoai = ?, Email = ? WHERE MaDocGia = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, docGia.getTenDocGia());
            ps.setDate(2, docGia.getNgaySinh() != null ? Date.valueOf(docGia.getNgaySinh()) : null);
            ps.setString(3, docGia.getGioiTinh());
            ps.setString(4, docGia.getDiaChi());
            ps.setString(5, docGia.getSoDienThoai());
            ps.setString(6, docGia.getEmail());
            ps.setInt(7, docGia.getMaDocGia());

            return ps.executeUpdate() > 0;
        }
    }

    // Xóa độc giả
    public boolean delete(int maDocGia) throws SQLException {
        String sql = "DELETE FROM DocGia WHERE MaDocGia = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, maDocGia);

            return ps.executeUpdate() > 0;
        }
    }

    // Tìm độc giả theo tên
    public List<DocGia> searchByName(String hoTen) throws SQLException {
        if (hoTen == null) {
            throw new IllegalArgumentException("Tên độc giả tìm kiếm không được để trống.");
        }

        List<DocGia> danhSach = new ArrayList<>();
        String sql = "SELECT MaDocGia, HoTen, NgaySinh, GioiTinh, DiaChi, SoDienThoai, Email, NgayDangKy FROM DocGia WHERE HoTen LIKE ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + hoTen.trim() + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    danhSach.add(mapResultSetToDocGia(rs));
                }
            }
        }
        return danhSach;
    }
}
