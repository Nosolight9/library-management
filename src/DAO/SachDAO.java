package DAO;

import database.DBConnection;
import model.Sach;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// DAO của bảng Sach
public class SachDAO {

    // Đổi 1 dòng kết quả thành đối tượng Sach
    private Sach mapResultSetToSach(ResultSet rs) throws SQLException {
        int maSach = rs.getInt("MaSach");
        String tenSach = rs.getString("TenSach");
        String tacGia = rs.getString("TacGia");
        String nhaXuatBan = rs.getString("NhaXuatBan");
        int namXuatBan = rs.getInt("NamXuatBan");
        int soLuong = rs.getInt("SoLuong");
        int maTheLoai = rs.getInt("MaTheLoai");

        return new Sach(maSach, tenSach, tacGia, nhaXuatBan, namXuatBan, soLuong, maTheLoai);
    }

    // Lấy tất cả sách
    public List<Sach> getAll() throws SQLException {
        List<Sach> danhSach = new ArrayList<>();
        String sql = "SELECT MaSach, TenSach, TacGia, NhaXuatBan, NamXuatBan, SoLuong, MaTheLoai FROM Sach";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                danhSach.add(mapResultSetToSach(rs));
            }
        }
        return danhSach;
    }

    // Lấy sách theo mã
    public Sach getById(int maSach) throws SQLException {
        String sql = "SELECT MaSach, TenSach, TacGia, NhaXuatBan, NamXuatBan, SoLuong, MaTheLoai FROM Sach WHERE MaSach = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, maSach);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToSach(rs);
                }
            }
        }
        return null;
    }

    // Thêm sách
    public boolean insert(Sach sach) throws SQLException {
        String sql = "INSERT INTO Sach (TenSach, TacGia, NhaXuatBan, NamXuatBan, SoLuong, MaTheLoai) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, sach.getTenSach());
            ps.setString(2, sach.getTacGia());
            ps.setString(3, sach.getNhaXuatBan());
            ps.setInt(4, sach.getNamXuatBan());
            ps.setInt(5, sach.getSoLuong());
            ps.setInt(6, sach.getMaTheLoai());

            return ps.executeUpdate() > 0;
        }
    }

    // Sửa sách
    public boolean update(Sach sach) throws SQLException {
        String sql = "UPDATE Sach SET TenSach = ?, TacGia = ?, NhaXuatBan = ?, NamXuatBan = ?, SoLuong = ?, MaTheLoai = ? WHERE MaSach = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, sach.getTenSach());
            ps.setString(2, sach.getTacGia());
            ps.setString(3, sach.getNhaXuatBan());
            ps.setInt(4, sach.getNamXuatBan());
            ps.setInt(5, sach.getSoLuong());
            ps.setInt(6, sach.getMaTheLoai());
            ps.setInt(7, sach.getMaSach());

            return ps.executeUpdate() > 0;
        }
    }

    // Xóa sách
    public boolean delete(int maSach) throws SQLException {
        String sql = "DELETE FROM Sach WHERE MaSach = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, maSach);

            return ps.executeUpdate() > 0;
        }
    }

    // Tìm sách theo tên
    public List<Sach> searchByName(String tenSach) throws SQLException {
        if (tenSach == null) {
            throw new IllegalArgumentException("Tên sách tìm kiếm không được để trống.");
        }

        List<Sach> danhSach = new ArrayList<>();
        String sql = "SELECT MaSach, TenSach, TacGia, NhaXuatBan, NamXuatBan, SoLuong, MaTheLoai FROM Sach WHERE TenSach LIKE ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + tenSach.trim() + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    danhSach.add(mapResultSetToSach(rs));
                }
            }
        }
        return danhSach;
    }
}
