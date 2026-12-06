package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import connectDB.ConnectDB;
import entity.NhanVien;
import entity.TaiKhoan;
import entity.TrangThai;
import entity.VaiTroTK;

public class TaiKhoanDAO {
	private static final String SQL_OPEN_KEY = "OPEN SYMMETRIC KEY PetShopAESKey DECRYPTION BY PASSWORD = 'SecretKey123!'";
    private static final String SQL_CLOSE_KEY = "CLOSE SYMMETRIC KEY PetShopAESKey";
	/** dang nhap bang tenTaiKhoan + matKhau, thanh cong thi tra ve nhan vien tuong ung */
	public NhanVien dangNhap(String tenTaiKhoan, String matKhau) throws NghiepVuException, SQLException {
		String sqlOpenKey = "OPEN SYMMETRIC KEY PetShopAESKey DECRYPTION BY PASSWORD = 'SecretKey123!'";
		String sqlCloseKey = "CLOSE SYMMETRIC KEY PetShopAESKey";
		String sql = "SELECT CONVERT(VARCHAR(255), DECRYPTBYKEY(tk.matKhau)) AS matKhau, tk.trangThaiTK, "
				+ "nv.maNV, nv.tenNV, nv.soDienThoai, nv.email, nv.trangThaiNV, nv.hinhAnh "
				+ "FROM TaiKhoan tk "
				+ "JOIN NhanVien nv ON tk.maNV = nv.maNV "
				+ "WHERE tk.tenTaiKhoan = ?";
		Connection con = ConnectDB.getConnection();
		try(Statement stmKey = con.createStatement()){
			stmKey.execute(sqlOpenKey);
		
			try (PreparedStatement stm = con.prepareStatement(sql)) {
				stm.setString(1, tenTaiKhoan);
				try (ResultSet rs = stm.executeQuery()) {
					
					//Check tài khoản có tồn tại không? 
					if (!rs.next()) {
						throw new NghiepVuException("Sai tên tài khoản hoặc mật khẩu");
					}
					
					//Check matKhau
					String matKhauDB = rs.getString("matKhau");
					if(matKhauDB == null || !matKhauDB.equals(matKhau)) {
						throw new NghiepVuException("Sai tên tài khoản hoặc mật khẩu");
					}
					
					//Check trạng thái của tài khoản
					String trangThai = rs.getString("trangThaiTK");
					if(trangThai == null) {
						throw new NghiepVuException("Trạng thái tài khoản không hợp lệ");
					}
					if (!"HOAT_DONG".equals(trangThai.trim())) {
					    throw new NghiepVuException("Tài khoản đã bị khóa");
					}
					
					//Check nhân viên còn làm không
					String trangThaiNV = rs.getString("trangThaiNV");
					if(trangThaiNV == null) {
						throw new NghiepVuException("Trạng thái nhân viên không hợp lệ");
					}
					if ("DA_NGHI".equals(trangThaiNV.trim())) {
						throw new NghiepVuException("Nhân viên này đã nghỉ việc");
					}
					return new NhanVien(rs.getString("maNV").trim(), rs.getString("tenNV"),
							rs.getString("soDienThoai"), rs.getString("email"),
							TrangThai.valueOf(trangThaiNV), rs.getString("hinhAnh"));
				}
			}
			finally {
				stmKey.execute(sqlCloseKey);
			}
		}
	}
	
	public TaiKhoan timTaiKhoanTheoMaNV(String maNV) throws SQLException, NghiepVuException {
	    String sql = "SELECT tenTaiKhoan, CONVERT(VARCHAR(255), DECRYPTBYKEY(matKhau)) AS matKhau, "
	            + "vaiTroTK, trangThaiTK "
	            + "FROM TaiKhoan WHERE maNV = ?";
	    Connection con = ConnectDB.getConnection();
	    try (Statement stmKey = con.createStatement()) {
	        stmKey.execute(SQL_OPEN_KEY);
	        try (PreparedStatement stm = con.prepareStatement(sql)) {
	            stm.setString(1, maNV);
	            try (ResultSet rs = stm.executeQuery()) {
	                if (!rs.next()) {
	                    throw new NghiepVuException("Không tìm thấy tài khoản của nhân viên " + maNV);
	                }
	                String tenTK = rs.getString("tenTaiKhoan").trim();
	                String matKhau = rs.getString("matKhau");
	                String vaiTro = rs.getString("vaiTroTK").trim();
	                String trangThaiTK = rs.getString("trangThaiTK").trim();

	                TaiKhoan tk = new TaiKhoan();
	                tk.setTenTK(tenTK);
	                tk.setMatKhau(matKhau != null ? matKhau.trim() : "");
	                tk.setVaiTroTK(VaiTroTK.valueOf(vaiTro));
	                tk.setTrangThaiTK(TrangThai.valueOf(trangThaiTK));
	                return tk;
	            }
	        } finally {
	            stmKey.execute(SQL_CLOSE_KEY);
	        }
	    }
	}
}