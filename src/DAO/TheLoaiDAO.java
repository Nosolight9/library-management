package DAO;

import database.DBConnection;
import model.TheLoai;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// DAO của bảng TheLoai
public class TheLoaiDAO {

    // Đổi 1 dòng kết quả thành đối tượng TheLoai
    private TheLoai mapResultSetToTheLoai(ResultSet rs) throws SQLException {
        int maTheLoai = rs.getInt("MaTheLoai");
        String tenTheLoai = rs.getString("TenTheLoai");
        String moTa = rs.getString("MoTa");

        return new TheLoai(maTheLoai, tenTheLoai, moTa);
    }

    // Lấy tất cả thể loại
    public List<TheLoai> getAll() throws SQLException {
        List<TheLoai> danhSach = new ArrayList<>();
        String sql = "SELECT MaTheLoai, TenTheLoai, MoTa FROM TheLoai";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                danhSach.add(mapResultSetToTheLoai(rs));
            }
        }
        return danhSach;
    }

    // Lấy thể loại theo mã
    public TheLoai getById(int maTheLoai) throws SQLException {
        String sql = "SELECT MaTheLoai, TenTheLoai, MoTa FROM TheLoai WHERE MaTheLoai = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, maTheLoai);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToTheLoai(rs);
                }
            }
        }
        return null;
    }

    // Thêm thể loại (mô tả rỗng thì lưu NULL)
    public boolean insert(TheLoai theLoai) throws SQLException {
        String sql = "INSERT INTO TheLoai (TenTheLoai, MoTa) VALUES (?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, theLoai.getTenTheLoai());

            if (theLoai.getMoTa() != null && !theLoai.getMoTa().trim().isEmpty()) {
                ps.setString(2, theLoai.getMoTa());
            } else {
                ps.setNull(2, Types.NVARCHAR);
            }

            return ps.executeUpdate() > 0;
        }
    }

    // Sửa thể loại
    public boolean update(TheLoai theLoai) throws SQLException {
        String sql = "UPDATE TheLoai SET TenTheLoai = ?, MoTa = ? WHERE MaTheLoai = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, theLoai.getTenTheLoai());

            if (theLoai.getMoTa() != null && !theLoai.getMoTa().trim().isEmpty()) {
                ps.setString(2, theLoai.getMoTa());
            } else {
                ps.setNull(2, Types.NVARCHAR);
            }

            ps.setInt(3, theLoai.getMaTheLoai());

            return ps.executeUpdate() > 0;
        }
    }

    // Xóa thể loại
    public boolean delete(int maTheLoai) throws SQLException {
        String sql = "DELETE FROM TheLoai WHERE MaTheLoai = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, maTheLoai);

            return ps.executeUpdate() > 0;
        }
    }

    // Tìm thể loại theo tên
    public List<TheLoai> searchByName(String tenTheLoai) throws SQLException {
        if (tenTheLoai == null) {
            throw new IllegalArgumentException("Tên thể loại tìm kiếm không được để trống.");
        }

        List<TheLoai> danhSach = new ArrayList<>();
        String sql = "SELECT MaTheLoai, TenTheLoai, MoTa FROM TheLoai WHERE TenTheLoai LIKE ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + tenTheLoai.trim() + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    danhSach.add(mapResultSetToTheLoai(rs));
                }
            }
        }
        return danhSach;
    }
}
