package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;

import common.IconUtil;


public class TroGiupGUI extends JPanel {
	
	private static final String DUONG_DAN_PDF = "src/docs/huong_dan_su_dung.pdf";
	private static final String SDT_HOTLINE = "0123 456 789";
	private static final String EMAIL_HO_TRO = "hotro@land.vn";
	private static final String GIO_LAM_VIEC = "8:00 - 21:00, Thứ 2 - Chủ nhật";
	private JButton btnMoPDF;

	// Tên chức năng + mô tả ngắn
	private static final String[][] DANH_SACH_CHUC_NANG = {
		{"Bán hàng", "Tạo hóa đơn, chọn sản phẩm/dịch vụ, áp dụng điểm tích lũy và thanh toán."},
		{"Sản phẩm", "Thêm, sửa, xóa, tìm kiếm sản phẩm và theo dõi số lượng tồn kho."},
		{"Hóa đơn", "Tra cứu, xem chi tiết và in lại các hóa đơn đã lập."},
		{"Khách hàng", "Quản lý thông tin khách hàng và điểm tích lũy của khách hàng."},
		{"Thống kê", "Xem báo cáo doanh thu, sản phẩm bán chạy theo tuần/tháng/năm."},
		{"Dịch vụ", "Quản lý các dịch vụ chăm sóc thú cưng (spa, tiêm phòng, trông giữ...)."},
		{"Thú cưng", "Quản lý hồ sơ thú cưng của khách hàng."},
		{"Lịch hẹn", "Tạo lịch, xem và cập nhật trạng thái các lịch hẹn dịch vụ."},
		{"Nhân viên", "Quản lý nhân viên (chỉ dành cho quản lý)."}
	};

	public TroGiupGUI() {
		setLayout(new BorderLayout());
		setBackground(Color.WHITE);
		setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

		// ===== Tiêu đề =====
		JPanel pnlTitle = new JPanel();
		pnlTitle.setOpaque(false);
		pnlTitle.setLayout(new BoxLayoutHelper(pnlTitle).getLayout());

		JLabel lblTitle = new JLabel("TRỢ GIÚP");
		lblTitle.setFont(new Font("Arial", Font.BOLD, 26));
		lblTitle.setForeground(new Color(34, 139, 34));
		lblTitle.setAlignmentX(LEFT_ALIGNMENT);

		JLabel lblSub = new JLabel("Hướng dẫn sử dụng phần mềm quản lý cửa hàng thú cưng LAND");
		lblSub.setFont(new Font("Arial", Font.ITALIC, 14));
		lblSub.setForeground(Color.GRAY);
		lblSub.setAlignmentX(LEFT_ALIGNMENT);

		pnlTitle.add(lblTitle);
		pnlTitle.add(Box.createVerticalStrut(5));
		pnlTitle.add(lblSub);
		pnlTitle.add(Box.createVerticalStrut(15));
		add(pnlTitle, BorderLayout.NORTH);

		// ===== Danh sách chức năng =====
		JPanel pnlList = new JPanel(new GridLayout(0, 1, 0, 10));
		pnlList.setBackground(Color.WHITE);

		for (String[] cn : DANH_SACH_CHUC_NANG) {
			pnlList.add(taoDongChucNang(cn[0], cn[1]));
		}

		JPanel pnlWrap = new JPanel(new BorderLayout());
		pnlWrap.setBackground(Color.WHITE);
		pnlWrap.add(pnlList, BorderLayout.NORTH);

		JScrollPane scroll = new JScrollPane(pnlWrap);
		scroll.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
		scroll.getVerticalScrollBar().setUnitIncrement(16);
		add(scroll, BorderLayout.CENTER);

		// ===== Liên hệ + Nút mở PDF =====
		JPanel pnlBottom = new JPanel(new BorderLayout(0, 15));
		pnlBottom.setOpaque(false);
		pnlBottom.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));

		pnlBottom.add(taoPanelLienHe(), BorderLayout.NORTH);

		JPanel pnlNut = new JPanel(new FlowLayout(FlowLayout.CENTER));
		pnlNut.setOpaque(false);

		btnMoPDF = new JButton("Mở tài liệu hướng dẫn (PDF)");
		btnMoPDF.setFont(new Font("Arial", Font.BOLD, 15));
		btnMoPDF.setBackground(new Color(173, 255, 47));
		btnMoPDF.setFocusPainted(false);
		btnMoPDF.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		btnMoPDF.setPreferredSize(new Dimension(300, 42));
		btnMoPDF.addActionListener(e -> moFilePDF());

		pnlNut.add(btnMoPDF);
		pnlBottom.add(pnlNut, BorderLayout.CENTER);
		add(pnlBottom, BorderLayout.SOUTH);
	}

	private JPanel taoDongChucNang(String ten, String moTa) {
		JPanel row = new JPanel(new BorderLayout(15, 0));
		row.setBackground(Color.WHITE);
		row.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

		JLabel lblTen = new JLabel(ten, SwingConstants.LEFT);
		lblTen.setFont(new Font("Arial", Font.BOLD, 15));
		lblTen.setPreferredSize(new Dimension(130, 25));

		JLabel lblMoTa = new JLabel(moTa);
		lblMoTa.setFont(new Font("Arial", Font.PLAIN, 14));

		row.add(lblTen, BorderLayout.WEST);
		row.add(lblMoTa, BorderLayout.CENTER);
		return row;
	}

	// Mở file PDF bằng trình đọc PDF mặc định của hệ điều hành
//	private void moFilePDF() {
//		File file = new File(DUONG_DAN_PDF);
//
//		if (!file.exists()) {
//			JOptionPane.showMessageDialog(this,
//					"Không tìm thấy file hướng dẫn:\n" + file.getAbsolutePath(),
//					"Lỗi", JOptionPane.ERROR_MESSAGE);
//			return;
//		}
//
//		if (!Desktop.isDesktopSupported() || !Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
//			JOptionPane.showMessageDialog(this,
//					"Hệ điều hành không hỗ trợ mở file tự động.\nVui lòng mở thủ công tại:\n" + file.getAbsolutePath(),
//					"Thông báo", JOptionPane.WARNING_MESSAGE);
//			return;
//		}
//
//		try {
//			Desktop.getDesktop().open(file);
//		} catch (IOException ex) {
//			JOptionPane.showMessageDialog(this,
//					"Không thể mở file PDF: " + ex.getMessage(),
//					"Lỗi", JOptionPane.ERROR_MESSAGE);
//		}
//	}
	private void moFilePDF() {
	    try (InputStream in = getClass().getResourceAsStream("/docs/huong_dan_su_dung.pdf")) {
	        if (in == null) {
	            JOptionPane.showMessageDialog(this, "Không tìm thấy file hướng dẫn trong ứng dụng.",
	                    "Lỗi", JOptionPane.ERROR_MESSAGE);
	            return;
	        }
	        File tmp = File.createTempFile("huong_dan_", ".pdf");
	        tmp.deleteOnExit();
	        Files.copy(in, tmp.toPath(), StandardCopyOption.REPLACE_EXISTING);

	        if (!Desktop.isDesktopSupported() || !Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
	            JOptionPane.showMessageDialog(this,
	                    "Hệ điều hành không hỗ trợ mở file tự động.\nFile nằm tại:\n" + tmp.getAbsolutePath(),
	                    "Thông báo", JOptionPane.WARNING_MESSAGE);
	            return;
	        }
	        Desktop.getDesktop().open(tmp);
	    } catch (IOException ex) {
	        JOptionPane.showMessageDialog(this, "Không thể mở file PDF: " + ex.getMessage(),
	                "Lỗi", JOptionPane.ERROR_MESSAGE);
	    }
	}

	// Tiện ích nhỏ để tạo BoxLayout dọc
	private static class BoxLayoutHelper {
		private final BoxLayout layout;
		BoxLayoutHelper(JPanel p) {
			layout = new BoxLayout(p, BoxLayout.Y_AXIS);
		}
		BoxLayout getLayout() { return layout; }
	}
	private JPanel taoPanelLienHe() {
		JPanel pnl = new JPanel(new GridLayout(0, 1, 0, 6));
		pnl.setBackground(new Color(245, 255, 240));
		pnl.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(new Color(34, 139, 34)),
				BorderFactory.createEmptyBorder(10, 15, 10, 15)));

		JLabel lblTieuDe = new JLabel("LIÊN HỆ HỖ TRỢ");
		lblTieuDe.setFont(new Font("Arial", Font.BOLD, 15));
		lblTieuDe.setForeground(new Color(34, 139, 34));
		pnl.add(lblTieuDe);

		pnl.add(taoDongLienHe("Hotline:", SDT_HOTLINE, true));
		pnl.add(taoDongLienHe("Email:", EMAIL_HO_TRO, true));
		return pnl;
	}

	private JPanel taoDongLienHe(String nhan, String giaTri, boolean coNutSaoChep) {
		JPanel row = new JPanel(new BorderLayout(10, 0));
		row.setOpaque(false);

		JLabel lblNhan = new JLabel(nhan);
		lblNhan.setFont(new Font("Arial", Font.BOLD, 14));
		lblNhan.setPreferredSize(new Dimension(110, 28));

		// Giá trị + nút sao chép xếp sát nhau, căn trái
		JPanel pnlGiaTri = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
		pnlGiaTri.setOpaque(false);

		JLabel lblGiaTri = new JLabel(giaTri);
		lblGiaTri.setFont(new Font("Arial", Font.PLAIN, 14));
		pnlGiaTri.add(lblGiaTri);

		if (coNutSaoChep) {
			JButton btnCopy = new JButton("");
			IconUtil icon = new IconUtil();
			btnCopy.setIcon(icon.taoIconTuFile("img/icon/icon_copy.svg"));
			btnCopy.setMargin(new Insets(2, 8, 2, 8));
			btnCopy.setFocusPainted(false);

			btnCopy.setContentAreaFilled(false); 
			btnCopy.setBorderPainted(false);   
			btnCopy.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
			btnCopy.addActionListener(e -> {
				Toolkit.getDefaultToolkit().getSystemClipboard()
						.setContents(new StringSelection(giaTri.replace(" ", "")), null);
				JOptionPane.showMessageDialog(this, "Đã sao chép số điện thoại: " + giaTri);
			});
			pnlGiaTri.add(btnCopy);
		}

		row.add(lblNhan, BorderLayout.WEST);
		row.add(pnlGiaTri, BorderLayout.CENTER);
		return row;
	}
}