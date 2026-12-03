package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import connectDB.ConnectDB;
import entity.ChiTietLichHen;
import entity.DichVu;
import entity.LichHen;
import entity.ThuCung;
import entity.TrangThai;
import entity.Loai;

public class LichHenDAO {
	private static final int GHI_CHU_TOI_DA = 255;
	private static final DateTimeFormatter DINH_DANG_MA = DateTimeFormatter.ofPattern("ddMMyy");

	private final ChiTietLichHenDAO chiTietLichHenDAO = new ChiTietLichHenDAO();
	private final ThuCungDAO thuCungDAO = new ThuCungDAO();

	public List<LichHen> layTatCa() throws SQLException {
		List<LichHen> dsLichHen = new ArrayList<>();
		String sql = "SELECT maLH, thoiGianHen, ghiChu, trangThaiHen "
				+ "FROM LichHen "
				+ "ORDER BY thoiGianHen DESC, maLH DESC";
		Connection con = ConnectDB.getConnection();
		try (Statement stm = con.createStatement();
				ResultSet rs = stm.executeQuery(sql)) {
			while (rs.next()) {
				String maLH = rs.getString("maLH");
				LocalDate thoiGianHen = rs.getDate("thoiGianHen").toLocalDate();
				String ghiChu = rs.getString("ghiChu");
				TrangThai trangThaiHen = TrangThai.valueOf(rs.getString("trangThaiHen"));
				dsLichHen.add(new LichHen(
						maLH,
						thoiGianHen,
						ghiChu,
						trangThaiHen));
			}
		}
		return dsLichHen;
	}
	
	/**
	 * tim lich hen co dieu kien, loc tren SQL
	 * macDinh = true: chi lay lich hom nay + lich cu chua xu ly xong (cho den hen, da tiep nhan)
	 * macDinh = false: tim theo dieu kien da chon, khong gioi han trang thai neu trangThai = null
	 */
	public List<LichHen> timLichHen(String maLH, String tuKhoaKhach, LocalDate tuNgay, LocalDate denNgay,
			boolean theoNgayTao, TrangThai trangThai, boolean macDinh, int gioiHan) throws SQLException {
		List<Object> thamSo = new ArrayList<>();
		StringBuilder sql = new StringBuilder("SELECT TOP (" + gioiHan + ") lh.maLH, lh.thoiGianHen, lh.ghiChu, "
				+ "lh.trangThaiHen FROM LichHen lh WHERE 1 = 1");

		if (macDinh) {
			sql.append(" AND (lh.thoiGianHen = ? OR (lh.thoiGianHen < ? AND lh.trangThaiHen IN (?, ?)))");
			thamSo.add(Date.valueOf(LocalDate.now()));
			thamSo.add(Date.valueOf(LocalDate.now()));
			thamSo.add(TrangThai.CHO_DEN_HEN.name());
			thamSo.add(TrangThai.DA_TIEP_NHAN.name());
		}
		if (trangThai != null) {
			sql.append(" AND lh.trangThaiHen = ?");
			thamSo.add(trangThai.name());
		}
		if (maLH != null && !maLH.trim().isEmpty()) {
			sql.append(" AND lh.maLH LIKE ?");
			thamSo.add("%" + maLH.trim() + "%");
		}
		if (tuKhoaKhach != null && !tuKhoaKhach.trim().isEmpty()) {
			String mau = "%" + tuKhoaKhach.trim() + "%";
			sql.append(" AND EXISTS (SELECT 1 FROM ChiTietLichHen ct "
					+ "JOIN ThuCung t ON ct.maThuCung = t.maThuCung "
					+ "JOIN KhachHang k ON t.maKH = k.maKH "
					+ "WHERE ct.maLH = lh.maLH "
					+ "AND (k.maKH LIKE ? OR k.soDienThoai LIKE ? "
					+ "OR k.tenKH COLLATE Vietnamese_CI_AI LIKE ?))");
			thamSo.add(mau);
			thamSo.add(mau);
			thamSo.add(mau);
		}
		if (tuNgay != null && denNgay != null) {
			if (theoNgayTao) {
				// ngay tao nam trong ma: LH + ddMMyy + stt
				sql.append(" AND TRY_CONVERT(date, '20' + SUBSTRING(lh.maLH, 7, 2) + SUBSTRING(lh.maLH, 5, 2) "
						+ "+ SUBSTRING(lh.maLH, 3, 2), 112) BETWEEN ? AND ?");
			} else {
				sql.append(" AND lh.thoiGianHen BETWEEN ? AND ?");
			}
			thamSo.add(Date.valueOf(tuNgay));
			thamSo.add(Date.valueOf(denNgay));
		}
		sql.append(" ORDER BY lh.thoiGianHen DESC, lh.maLH DESC");

		List<LichHen> dsLichHen = new ArrayList<>();
		Connection con = ConnectDB.getConnection();
		try (PreparedStatement stm = con.prepareStatement(sql.toString())) {
			for (int i = 0; i < thamSo.size(); i++) {
				stm.setObject(i + 1, thamSo.get(i));
			}
			try (ResultSet rs = stm.executeQuery()) {
				while (rs.next()) {
					dsLichHen.add(new LichHen(rs.getString("maLH"), rs.getDate("thoiGianHen").toLocalDate(),
							rs.getString("ghiChu"), TrangThai.valueOf(rs.getString("trangThaiHen").trim())));
				}
			}
		}
		return dsLichHen;
	}
	

	/** maLH: "LH" + ddMMyy (ngay tao) + stt trong ngay (3 chu so) */
	public String phatSinhMaLichHen() throws SQLException {
		String tienTo = "LH" + LocalDate.now().format(DINH_DANG_MA);
		String sql = "SELECT MAX(maLH) "
				+ "FROM LichHen "
				+ "WHERE maLH LIKE ?";
		Connection con = ConnectDB.getConnection();
		try (PreparedStatement stm = con.prepareStatement(sql)) {
			stm.setString(1, tienTo + "%");
			try (ResultSet rs = stm.executeQuery()) {
				int soThuTu = 1;
				if (rs.next() && rs.getString(1) != null) {
					String maLonNhat = rs.getString(1);
					String phanSo = maLonNhat.substring(tienTo.length());
					soThuTu = Integer.parseInt(phanSo) + 1;
				}
				return tienTo + String.format("%03d", soThuTu);
			}
		}
	}

	/**
	 * kiem tra thu cung co duoc dat dich vu k:
	 * can nang hop le, dat truoc it nhat 1 ngay, k trung
	 */
	public void kiemTraDatLich(ThuCung thuCung, DichVu dichVu, LocalDate ngayHen)
			throws NghiepVuException, SQLException {
		Connection con = ConnectDB.getConnection();
		kiemTraDatLich(con, thuCung, dichVu, ngayHen);
	}

	/**
	 * dong gia duoc tinh lai bang tinhGiaChiTiet (phu phi chi tinh 1 lan cho moi thu cung)
	 * tt ban dau la "cho den hen"
	 */
	public void taoLichHen(LichHen lichHen, List<ChiTietLichHen> dsChiTiet) throws NghiepVuException, SQLException {
		if (dsChiTiet == null || dsChiTiet.isEmpty()) {
			throw new NghiepVuException("Lịch hẹn phải có ít nhất một thú cưng và dịch vụ");
		}
		String ghiChu = lichHen.getGhiChu();
		if (ghiChu != null && ghiChu.length() > GHI_CHU_TOI_DA) {
			throw new NghiepVuException("Ghi chú không được quá " + GHI_CHU_TOI_DA + " ký tự");
		}
		Connection con = ConnectDB.getConnection();
		try {
			con.setAutoCommit(false);
			HashSet<String> dsDaChon = new HashSet<>();
			for (ChiTietLichHen chiTiet : dsChiTiet) {
				String khoa = chiTiet.getThuCung().getMaThuCung() + "|" + chiTiet.getDichVu().getMaDV();
				if (!dsDaChon.add(khoa)) {
					throw new NghiepVuException("Thú cưng " + chiTiet.getThuCung().getTenThuCung()
							+ " bị chọn trùng dịch vụ " + chiTiet.getDichVu().getTenDV());
				}
				kiemTraDatLich(con, chiTiet.getThuCung(), chiTiet.getDichVu(), lichHen.getThoiGianHen());
			}
			lichHen.setTrangThaiHen(TrangThai.CHO_DEN_HEN);
			themLichHen(con, lichHen);
			tinhGiaChiTiet(dsChiTiet);
			for (ChiTietLichHen chiTiet : dsChiTiet) {
				chiTiet.setLichHen(lichHen);
				thuCungDAO.capNhatThongTin(con, chiTiet.getThuCung());
				chiTietLichHenDAO.them(con, chiTiet);
			}
			con.commit();
		} catch (NghiepVuException | SQLException | RuntimeException ex) {
			con.rollback();
			throw ex;
		} finally {
			con.setAutoCommit(true);
		}
	}

	/**
	 * tinh don gia cho tung don chi tiet
	 * phu phi (can nang + do hung du) chi tinh mot lan cho moi thu cung,o dong dich vu dau tien cua thu cung do
	 * cac dong sau chi tinh gia tieu chuan
	 */
	public void tinhGiaChiTiet(List<ChiTietLichHen> dsChiTiet) {
		HashSet<String> dsDaTinhPhuPhi = new HashSet<>();
		for (ChiTietLichHen chiTiet : dsChiTiet) {
			ThuCung thuCung = chiTiet.getThuCung();
			boolean dongDauCuaThuCung = dsDaTinhPhuPhi.add(thuCung.getMaThuCung());
			if (dongDauCuaThuCung) {
				chiTiet.setDonGia(chiTiet.tinhGiaDichVu(thuCung));
			} else {
				chiTiet.setDonGia(chiTiet.getDichVu().getGiaTieuChuan());
			}
		}
	}

	/** tong tien (gia du kien) cua cac dong chi tiet chua luu vao CSDL */
	public double tinhTongTien(List<ChiTietLichHen> dsChiTiet) {
		double tongTien = 0;
		for (ChiTietLichHen chiTiet : dsChiTiet) {
			tongTien += chiTiet.getDonGia();
		}
		return tongTien;
	}

	/** tong tien cua mot lich hen da luu */
	public double tinhTongTien(String maLH) throws SQLException {
		String sql = "SELECT SUM(donGia) "
				+ "FROM ChiTietLichHen "
				+ "WHERE maLH = ?";
		Connection con = ConnectDB.getConnection();
		try (PreparedStatement stm = con.prepareStatement(sql)) {
			stm.setString(1, maLH);
			try (ResultSet rs = stm.executeQuery()) {
				if (rs.next()) {
					return rs.getDouble(1);
				}
				return 0;
			}
		}
	}

	// ------------------------------------------------------------------ 

	private void kiemTraDatLich(Connection con, ThuCung thuCung, DichVu dichVu, LocalDate ngayHen)
			throws NghiepVuException, SQLException {
		if (thuCung.getCanNang() <= 0) {
			throw new NghiepVuException("Cân nặng phải lớn hơn 0");
		}
		if (!LocalDate.now().isBefore(ngayHen)) {
			throw new NghiepVuException("Phải đặt lịch trước ngày hẹn ít nhất 1 ngày");
		}
		String sql = "SELECT COUNT(*) "
				+ "FROM ChiTietLichHen ct "
				+ "JOIN LichHen lh ON ct.maLH = lh.maLH "
				+ "WHERE ct.maThuCung = ? "
				+ "AND ct.maDV = ? "
				+ "AND lh.thoiGianHen = ? "
				+ "AND lh.trangThaiHen <> ?";
		try (PreparedStatement stm = con.prepareStatement(sql)) {
			stm.setString(1, thuCung.getMaThuCung());
			stm.setString(2, dichVu.getMaDV());
			stm.setDate(3, Date.valueOf(ngayHen));
			stm.setString(4, TrangThai.DA_HUY.name());
			try (ResultSet rs = stm.executeQuery()) {
				if (rs.next() && rs.getInt(1) > 0) {
					throw new NghiepVuException("Trùng lịch hẹn! Thú cưng " + thuCung.getTenThuCung()
							+ " đã đặt dịch vụ " + dichVu.getTenDV() + " vào ngày này");
				}
			}
		}
	}

	private void themLichHen(Connection con, LichHen lichHen) throws SQLException {
		String sql = "INSERT INTO LichHen (maLH, thoiGianHen, ghiChu, trangThaiHen) "
				+ "VALUES (?, ?, ?, ?)";
		try (PreparedStatement stm = con.prepareStatement(sql)) {
			stm.setString(1, lichHen.getMaLH());
			stm.setDate(2, Date.valueOf(lichHen.getThoiGianHen()));
			stm.setString(3, lichHen.getGhiChu());
			stm.setString(4, lichHen.getTrangThaiHen().name());
			stm.executeUpdate();
		}
	}
	public List<ChiTietLichHen> layChiTietChoTheoKhachHang(String maKH) throws SQLException {
	    List<ChiTietLichHen> ds = new ArrayList<>();
	    String sql = "SELECT lh.maLH, lh.thoiGianHen, lh.ghiChu, lh.trangThaiHen, "
	            + "tc.maThuCung, tc.tenThuCung, tc.loai, tc.canNang, "
	            + "dv.maDV, dv.tenDV, dv.giaTieuChuan, ct.donGia "
	            + "FROM ChiTietLichHen ct "
	            + "JOIN LichHen lh ON ct.maLH = lh.maLH "
	            + "JOIN ThuCung tc ON ct.maThuCung = tc.maThuCung "
	            + "JOIN DichVu dv ON ct.maDV = dv.maDV "
	            + "WHERE tc.maKH = ? AND lh.trangThaiHen = ? "
	            + "ORDER BY lh.thoiGianHen, lh.maLH, tc.maThuCung";
	    Connection con = ConnectDB.getConnection();
	    try (PreparedStatement stm = con.prepareStatement(sql)) {
	        stm.setString(1, maKH);
	        stm.setString(2, TrangThai.CHO_DEN_HEN.name());
	        try (ResultSet rs = stm.executeQuery()) {
	            while (rs.next()) {
	                LichHen lh = new LichHen(rs.getString("maLH"),
	                        rs.getDate("thoiGianHen").toLocalDate(),
	                        rs.getString("ghiChu"),
	                        TrangThai.valueOf(rs.getString("trangThaiHen")));

	                ThuCung tc = new ThuCung();
	                tc.setMaThuCung(rs.getString("maThuCung"));
	                tc.setTenThuCung(rs.getString("tenThuCung"));
	                tc.setLoai(Loai.valueOf(rs.getString("loai")));
//	                tc.setCanNang(rs.getDouble("canNang"));
	                tc.setCanNang(Math.round(rs.getDouble("canNang") * 100.0) / 100.0);

	                DichVu dv = new DichVu(rs.getString("maDV"), rs.getString("tenDV"),
	                        rs.getDouble("giaTieuChuan"));

	                ChiTietLichHen ct = new ChiTietLichHen();
	                ct.setLichHen(lh);
	                ct.setThuCung(tc);
	                ct.setDichVu(dv);
	                ct.setDonGia(rs.getDouble("donGia"));
	                ds.add(ct);
	            }
	        }
	    }
	    return ds;
	}
	public void hoanThanhLichHen(String maLH) throws NghiepVuException, SQLException {
		String sql = "UPDATE LichHen "
				+ "SET trangThaiHen = ? "
				+ "WHERE maLH = ? "
				+ "AND trangThaiHen = ?";
		Connection con = ConnectDB.getConnection();
		try (PreparedStatement stm = con.prepareStatement(sql)) {
			stm.setString(1, TrangThai.HOAN_THANH.name());
			stm.setString(2, maLH);
			stm.setString(3, TrangThai.DA_TIEP_NHAN.name());
			int soDongSua = stm.executeUpdate();
			if (soDongSua == 0) {
				throw new NghiepVuException(
						"Không thể hoàn thành: lịch hẹn không tồn tại hoặc không ở trạng thái 'Đã tiếp nhận'");
			}
		}
	}
	
	public void huyLichHen(String maLH) throws NghiepVuException, SQLException {
		Connection con = ConnectDB.getConnection();
		String sqlKiemTra = "SELECT thoiGianHen, trangThaiHen "
				+ "FROM LichHen "
				+ "WHERE maLH = ?";
		try (PreparedStatement stm = con.prepareStatement(sqlKiemTra)) {
			stm.setString(1, maLH);
			try (ResultSet rs = stm.executeQuery()) {
				if (!rs.next()) {
					throw new NghiepVuException("Không tìm thấy lịch hẹn cần hủy");
				}
				TrangThai trangThai = TrangThai.valueOf(rs.getString("trangThaiHen").trim());
//				LocalDate ngayHen = rs.getDate("thoiGianHen").toLocalDate();
				if (trangThai == TrangThai.DA_HUY) {
					throw new NghiepVuException("Lịch hẹn này đã được hủy trước đó");
				}
				if (trangThai != TrangThai.CHO_DEN_HEN) {
					throw new NghiepVuException("Chỉ hủy được lịch hẹn đang chờ đến hẹn");
				}
//				if (ngayHen.isBefore(LocalDate.now().plusDays(1))) {
//					throw new NghiepVuException("Phải hủy lịch hẹn trước ngày hẹn ít nhất 1 ngày");
//				}
			}
		}

		String sqlHuy = "UPDATE LichHen "
				+ "SET trangThaiHen = ? "
				+ "WHERE maLH = ? AND trangThaiHen = ?";
		try (PreparedStatement stm = con.prepareStatement(sqlHuy)) {
			stm.setString(1, TrangThai.DA_HUY.name());
			stm.setString(2, maLH);
			stm.setString(3, TrangThai.CHO_DEN_HEN.name());
			if (stm.executeUpdate() == 0) {
				throw new NghiepVuException("Không thể hủy, lịch hẹn vừa bị thay đổi. Hãy làm mới và thử lại");
			}
		}
	}
}
