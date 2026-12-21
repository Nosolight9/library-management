package DAO;

import database.DBConnection;

import model.ChiTietPhieuMuon;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// DAO của bảng ChiTietPhieuMuon
public class ChiTietPhieuMuonDAO {

    // Đổi 1 dòng kết quả thành đối tượng
    private ChiTietPhieuMuon mapResultSetToChiTiet(ResultSet rs) throws SQLException {
        int maPhieuMuon = rs.getInt("MaPhieuMuon");
        int maSach = rs.getInt("MaSach");
        int soLuong = rs.getInt("SoLuong");

        Date sqlNgayTra = rs.getDate("NgayTra");
        LocalDate ngayTra = (sqlNgayTra != null) ? sqlNgayTra.toLocalDate() : null;

        String ghiChu = rs.getString("GhiChu");

        return new ChiTietPhieuMuon(maPhieuMuon, maSach, soLuong, ngayTra, ghiChu);
    }

    // Lấy tất cả chi tiết
    public List<ChiTietPhieuMuon> getAll() throws SQLException {
        List<ChiTietPhieuMuon> danhSach = new ArrayList<>();
        String sql = "SELECT MaPhieuMuon, MaSach, SoLuong, NgayTra, GhiChu FROM ChiTietPhieuMuon";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                danhSach.add(mapResultSetToChiTiet(rs));
            }
        }
        return danhSach;
    }

    // Lấy 1 chi tiết theo mã phiếu và mã sách
    public ChiTietPhieuMuon getById(int maPhieuMuon, int maSach) throws SQLException {
        String sql = "SELECT MaPhieuMuon, MaSach, SoLuong, NgayTra, GhiChu FROM ChiTietPhieuMuon WHERE MaPhieuMuon = ? AND MaSach = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, maPhieuMuon);
            ps.setInt(2, maSach);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToChiTiet(rs);
                }
            }
        }
        return null;
    }

    // Lấy các chi tiết của 1 phiếu
    public List<ChiTietPhieuMuon> getByMaPhieuMuon(int maPhieuMuon) throws SQLException {
        List<ChiTietPhieuMuon> danhSach = new ArrayList<>();
        String sql = "SELECT MaPhieuMuon, MaSach, SoLuong, NgayTra, GhiChu FROM ChiTietPhieuMuon WHERE MaPhieuMuon = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, maPhieuMuon);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    danhSach.add(mapResultSetToChiTiet(rs));
                }
            }
        }
        return danhSach;
    }

    // Thêm chi tiết (không đổi kho)
    public boolean insert(ChiTietPhieuMuon ct) throws SQLException {
        String sql = "INSERT INTO ChiTietPhieuMuon (MaPhieuMuon, MaSach, SoLuong, NgayTra, GhiChu) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, ct.getMaPhieuMuon());
            ps.setInt(2, ct.getMaSach());
            ps.setInt(3, ct.getSoLuong());

            if (ct.getNgayTra() != null) {
                ps.setDate(4, Date.valueOf(ct.getNgayTra()));
            } else {
                ps.setNull(4, Types.DATE);
            }

            if (ct.getGhiChu() != null) {
                ps.setString(5, ct.getGhiChu());
            } else {
                ps.setNull(5, Types.NVARCHAR);
            }

            return ps.executeUpdate() > 0;
        }
    }

    // Sửa chi tiết
    public boolean update(ChiTietPhieuMuon ct) throws SQLException {
        String sql = "UPDATE ChiTietPhieuMuon SET SoLuong = ?, NgayTra = ?, GhiChu = ? WHERE MaPhieuMuon = ? AND MaSach = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, ct.getSoLuong());

            if (ct.getNgayTra() != null) {
                ps.setDate(2, Date.valueOf(ct.getNgayTra()));
            } else {
                ps.setNull(2, Types.DATE);
            }

            if (ct.getGhiChu() != null) {
                ps.setString(3, ct.getGhiChu());
            } else {
                ps.setNull(3, Types.NVARCHAR);
            }

            ps.setInt(4, ct.getMaPhieuMuon());
            ps.setInt(5, ct.getMaSach());

            return ps.executeUpdate() > 0;
        }
    }

    // Xóa 1 chi tiết
    public boolean delete(int maPhieuMuon, int maSach) throws SQLException {
        String sql = "DELETE FROM ChiTietPhieuMuon WHERE MaPhieuMuon = ? AND MaSach = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, maPhieuMuon);
            ps.setInt(2, maSach);

            return ps.executeUpdate() > 0;
        }
    }

    // Xóa mọi chi tiết của 1 phiếu
    public boolean deleteByMaPhieuMuon(int maPhieuMuon) throws SQLException {
        String sql = "DELETE FROM ChiTietPhieuMuon WHERE MaPhieuMuon = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, maPhieuMuon);

            return ps.executeUpdate() > 0;
        }
    }

    // Câu SQL cộng lại kho cho sách chưa trả
    private static final String HOAN_KHO_SQL =
            "UPDATE s SET s.SoLuong = s.SoLuong + ct.SoLuong " +
            "FROM Sach s JOIN ChiTietPhieuMuon ct ON s.MaSach = ct.MaSach " +
            "WHERE ct.MaPhieuMuon = ? AND ct.NgayTra IS NULL";

    // Một nhóm lệnh chạy chung 1 kết nối
    private interface Buoc {
        void chay(Connection conn) throws SQLException;
    }

    // Chạy trong transaction, lỗi thì hoàn tác
    private void chayTrongTransaction(Buoc buoc) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                buoc.chay(conn);
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // Chạy lệnh SQL chỉ có tham số int
    private int chayLenh(Connection conn, String sql, int... thamSo) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < thamSo.length; i++) {
                ps.setInt(i + 1, thamSo[i]);
            }
            return ps.executeUpdate();
        }
    }

    // Cộng/trừ kho, trừ quá số còn lại thì trả false
    private boolean capNhatKho(Connection conn, int maSach, int thayDoi) throws SQLException {
        String sql = "UPDATE Sach SET SoLuong = SoLuong + ? WHERE MaSach = ? AND SoLuong + ? >= 0";
        return chayLenh(conn, sql, thayDoi, maSach, thayDoi) > 0;
    }

    // Thêm sách vào phiếu và trừ kho
    public void themSachVaoPhieu(ChiTietPhieuMuon ct) throws SQLException {
        chayTrongTransaction(conn -> {
            if (!capNhatKho(conn, ct.getMaSach(), -ct.getSoLuong())) {
                throw new IllegalStateException("Không đủ sách trong kho để mượn.");
            }
            String sql = "INSERT INTO ChiTietPhieuMuon (MaPhieuMuon, MaSach, SoLuong, NgayTra, GhiChu) VALUES (?, ?, ?, NULL, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, ct.getMaPhieuMuon());
                ps.setInt(2, ct.getMaSach());
                ps.setInt(3, ct.getSoLuong());
                ps.setString(4, ct.getGhiChu());
                ps.executeUpdate();
            }
        });
    }

    // Ghi ngày trả và cộng lại kho
    public void traSach(ChiTietPhieuMuon ct) throws SQLException {
        chayTrongTransaction(conn -> {
            String sql = "UPDATE ChiTietPhieuMuon SET NgayTra = ? WHERE MaPhieuMuon = ? AND MaSach = ? AND NgayTra IS NULL";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setDate(1, Date.valueOf(ct.getNgayTra()));
                ps.setInt(2, ct.getMaPhieuMuon());
                ps.setInt(3, ct.getMaSach());
                if (ps.executeUpdate() == 0) {
                    throw new IllegalStateException("Sách này đã được trả trước đó.");
                }
            }
            capNhatKho(conn, ct.getMaSach(), ct.getSoLuong());
        });
    }

    // Xóa sách khỏi phiếu, hoàn kho nếu chưa trả
    public void xoaSachKhoiPhieu(int maPhieuMuon, int maSach) throws SQLException {
        chayTrongTransaction(conn -> {
            chayLenh(conn, HOAN_KHO_SQL + " AND ct.MaSach = ?", maPhieuMuon, maSach);
            chayLenh(conn, "DELETE FROM ChiTietPhieuMuon WHERE MaPhieuMuon = ? AND MaSach = ?", maPhieuMuon, maSach);
        });
    }

    // Xóa cả phiếu và hoàn kho
    public void xoaPhieuVaHoanKho(int maPhieuMuon) throws SQLException {
        chayTrongTransaction(conn -> {
            chayLenh(conn, HOAN_KHO_SQL, maPhieuMuon);
            chayLenh(conn, "DELETE FROM ChiTietPhieuMuon WHERE MaPhieuMuon = ?", maPhieuMuon);
            chayLenh(conn, "DELETE FROM PhieuMuon WHERE MaPhieuMuon = ?", maPhieuMuon);
        });
    }
}
