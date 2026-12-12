package DAO;

import database.DBConnection;

import model.ChiTietPhieuMuon;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ChiTietPhieuMuonDAO {

    /**
     * Hàm hỗ trợ chuyển đổi một dòng dữ liệu từ ResultSet thành đối tượng ChiTietPhieuMuon.
     * Sử dụng Constructor 2 (đọc từ DB) của lớp ChiTietPhieuMuon.
     */
    private ChiTietPhieuMuon mapResultSetToChiTiet(ResultSet rs) throws SQLException {
        int maPhieuMuon = rs.getInt("MaPhieuMuon");
        int maSach = rs.getInt("MaSach");
        int soLuong = rs.getInt("SoLuong");
        
        // Xử lý giá trị NULL cho cột NgayTra (Allow Nulls)
        Date sqlNgayTra = rs.getDate("NgayTra");
        LocalDate ngayTra = (sqlNgayTra != null) ? sqlNgayTra.toLocalDate() : null;
        
        String ghiChu = rs.getString("GhiChu"); // Cho phép Null

        return new ChiTietPhieuMuon(maPhieuMuon, maSach, soLuong, ngayTra, ghiChu);
    }

    /**
     * 1. Lấy toàn bộ danh sách chi tiết phiếu mượn.
     */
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

    /**
     * 2. Tìm một dòng chi tiết theo khóa chính kép (MaPhieuMuon và MaSach).
     */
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

    /**
     * 3. Lấy danh sách các sách thuộc về một Phiếu Mượn cụ thể (MaPhieuMuon).
     */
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

    /**
     * 4. Thêm mới một chi tiết phiếu mượn (truyền đủ MaPhieuMuon và MaSach).
     */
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

    /**
     * 5. Cập nhật thông tin chi tiết phiếu mượn (số lượng, ngày trả, ghi chú) dựa vào khóa chính kép.
     */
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

    /**
     * 6. Xóa một đầu sách khỏi phiếu mượn theo khóa chính kép (MaPhieuMuon, MaSach).
     */
    public boolean delete(int maPhieuMuon, int maSach) throws SQLException {
        String sql = "DELETE FROM ChiTietPhieuMuon WHERE MaPhieuMuon = ? AND MaSach = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, maPhieuMuon);
            ps.setInt(2, maSach);

            return ps.executeUpdate() > 0;
        }
    }

    /**
     * 7. Xóa toàn bộ chi tiết của một phiếu mượn (hữu ích khi cần xóa cả phiếu mượn).
     */
    public boolean deleteByMaPhieuMuon(int maPhieuMuon) throws SQLException {
        String sql = "DELETE FROM ChiTietPhieuMuon WHERE MaPhieuMuon = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, maPhieuMuon);

            return ps.executeUpdate() > 0;
        }
    }

    // ================== CÁC THAO TÁC CÓ CẬP NHẬT KHO SÁCH ==================
    // Mỗi thao tác chạy trong 1 transaction: có lỗi thì hoàn tác tất cả, không bị làm dở.

    // Câu SQL hoàn kho: cộng lại số lượng của các dòng CHƯA TRẢ vào bảng Sach
    private static final String HOAN_KHO_SQL =
            "UPDATE s SET s.SoLuong = s.SoLuong + ct.SoLuong " +
            "FROM Sach s JOIN ChiTietPhieuMuon ct ON s.MaSach = ct.MaSach " +
            "WHERE ct.MaPhieuMuon = ? AND ct.NgayTra IS NULL";

    /** Một nhóm câu lệnh chạy trên cùng 1 connection. */
    private interface Buoc {
        void chay(Connection conn) throws SQLException;
    }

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

    /** Chạy 1 câu INSERT/UPDATE/DELETE chỉ có tham số kiểu int, trả về số dòng bị ảnh hưởng. */
    private int chayLenh(Connection conn, String sql, int... thamSo) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < thamSo.length; i++) {
                ps.setInt(i + 1, thamSo[i]);
            }
            return ps.executeUpdate();
        }
    }

    /** Cộng (thayDoi > 0) hoặc trừ (thayDoi < 0) kho. Trừ quá số còn lại thì trả về false. */
    private boolean capNhatKho(Connection conn, int maSach, int thayDoi) throws SQLException {
        String sql = "UPDATE Sach SET SoLuong = SoLuong + ? WHERE MaSach = ? AND SoLuong + ? >= 0";
        return chayLenh(conn, sql, thayDoi, maSach, thayDoi) > 0;
    }

    /** Thêm sách vào phiếu và trừ kho. Không đủ sách thì không thêm gì cả. */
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
                ps.setString(4, ct.getGhiChu()); // null thì lưu NULL
                ps.executeUpdate();
            }
        });
    }

    /** Ghi ngày trả (lấy từ ct) và cộng lại kho. */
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

    /** Xóa 1 sách khỏi phiếu. Nếu sách chưa trả thì hoàn kho. */
    public void xoaSachKhoiPhieu(int maPhieuMuon, int maSach) throws SQLException {
        chayTrongTransaction(conn -> {
            chayLenh(conn, HOAN_KHO_SQL + " AND ct.MaSach = ?", maPhieuMuon, maSach);
            chayLenh(conn, "DELETE FROM ChiTietPhieuMuon WHERE MaPhieuMuon = ? AND MaSach = ?", maPhieuMuon, maSach);
        });
    }

    /** Xóa cả phiếu: hoàn kho các sách chưa trả, xóa chi tiết, rồi xóa phiếu. */
    public void xoaPhieuVaHoanKho(int maPhieuMuon) throws SQLException {
        chayTrongTransaction(conn -> {
            chayLenh(conn, HOAN_KHO_SQL, maPhieuMuon);
            chayLenh(conn, "DELETE FROM ChiTietPhieuMuon WHERE MaPhieuMuon = ?", maPhieuMuon);
            chayLenh(conn, "DELETE FROM PhieuMuon WHERE MaPhieuMuon = ?", maPhieuMuon);
        });
    }
}
