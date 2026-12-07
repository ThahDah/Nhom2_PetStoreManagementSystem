package gui;
	
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.sql.SQLException;

import javax.swing.BorderFactory;
import javax.swing.Box;	
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.Border;
import java.awt.Cursor;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;



import common.IconUtil;
import connectDB.ConnectDB;
import custom_gui.PanelNhanVienInfo;
import dao.NghiepVuException;
import dao.TaiKhoanDAO;
import entity.NhanVien;
import entity.TaiKhoan;
import entity.VaiTroTK;

import java.util.ArrayList;
import javax.swing.SwingUtilities;
import common.Config;
import dao.SanPhamDAO;
import entity.SanPham;
	
	public class MainGUI extends JFrame implements ActionListener  {
		/**
		 * 
		 */
		private static final long serialVersionUID = 1L;
		private JPanel pnlTab;
		private JPanel pnlRight;
		private CardLayout cardLayout;
		private BanHangGUI banHang_UI;
		private SanPhamGUI sanPham_UI;
		private HoaDonGUI hoaDon_UI;
		private KhachHangGUI khachHang_UI;
		private ThongKeTaiChinhGUI thongKe_UI;
		private DichVuGUI dichVu_UI;
		private ThuCungGUI thuCung_UI;
//		private TaoLichHenGUI taoLichHen_UI;
		private LichHenGUI lichHen_UI;
		private NhanVienGUI nhanVien_UI;
		private TroGiupGUI troGiup_UI;
		
		private TaiKhoanDAO tk_dao;
		private NhanVien nhanVienDangNhap;
		
		private final String PANEL_BAN_HANG = "BanHang";
		private final String PANEL_SAN_PHAM = "SanPham";
		private final String PANEL_HOA_DON = "HoaDon";
		private final String PANEL_KHACH_HANG = "KhachHang";
		private final String PANEL_THONG_KE = "ThongKe";
		private final String PANEL_DICH_VU = "DichVu";
		private final String PANEL_THU_CUNG = "ThuCung";
//		private final String PANEL_TAO_LICH_HEN = "TaoLichHen";
		private final String PANEL_LICH_HEN = "LichHen";
		private final String PANEL_NHAN_VIEN = "NhanVien";
		private final String PANEL_TRO_GIUP = "TroGiup";
		private JButton btnBanHang;
		private JButton btnHoaDon;
		private JButton btnNhanVien;
		private JButton btnSanPham;
		private JButton btnKhachHang;
		private JButton btnThongKe;
		private JButton btnDichVu;
		private JButton btnThuCung;
//		private JButton btnTaoLichHen;
		private JButton btnLichHen;
		private JButton btnTroGiup;
		private JButton btnDangXuat;
		private JButton btnSelected = null;
//		private Object color;
		
		private IconUtil icon;
		public MainGUI(NhanVien nhanVienDangNhap) throws SQLException, NghiepVuException {
			this.nhanVienDangNhap = nhanVienDangNhap;
			
			try {
				ConnectDB.getInstance().connect();
				System.out.println("Connected!!!");
			} catch (Exception e) {
				e.printStackTrace();
			}
			
			icon = new IconUtil();
			
			tk_dao = new TaiKhoanDAO();
			TaiKhoan tk = tk_dao.timTaiKhoanTheoMaNV(nhanVienDangNhap.getMaNV());
			String vaiTro = tk.getVaiTroTK().getMoTa();
			setSize(1400,800);
			setDefaultCloseOperation(EXIT_ON_CLOSE);
			setLocationRelativeTo(null);
			
			//Tao border xam
			Border lineBorder = BorderFactory.createLineBorder(new Color(220, 220, 220), 1);
			
			//Custom lai cac thanh phan
			UIManager.put("Component.arc", 15);
			UIManager.put("TextComponent.arc", 15);
			UIManager.put("Button.arc", 15);
			
			//========HEADER========
			JPanel pnlTop = new JPanel(new BorderLayout());
			pnlTop.setBackground(Color.white);
			pnlTop.setBorder(BorderFactory.createCompoundBorder(
				    BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(225, 225, 225)),
				    BorderFactory.createEmptyBorder(8, 15, 8, 15)));
			
			Box boxTop = Box.createHorizontalBox();
			boxTop.setOpaque(false);
			
			//Logo cửa hàng và tên cửa hàng
			
			JLabel lblLogoCuaHang = new JLabel(icon.taoIconTuFile("img/logo/logo_pet_shop.svg", 40));
			
			Box boxTitle = Box.createVerticalBox();
			JLabel lblBrandName = new JLabel("LAND");
			lblBrandName.setFont(new Font("Segoe UI", Font.BOLD, 20));
			lblBrandName.setForeground(new Color(27, 94, 32));
			JLabel lblSlogan = new JLabel("Nơi thú cưng được yêu thương");
			lblSlogan.setFont(new Font("Arial",Font.ITALIC,13));
			lblSlogan.setForeground(Color.GRAY);
			boxTitle.add(lblBrandName);
			boxTitle.add(lblSlogan);
			
			boxTop.add(lblLogoCuaHang);
			boxTop.add(Box.createHorizontalStrut(10));
			boxTop.add(boxTitle);

			
			pnlTop.add(boxTop);
			PanelNhanVienInfo pnlInfo = new PanelNhanVienInfo(nhanVienDangNhap, vaiTro);
			pnlInfo.setCursor(new Cursor(Cursor.HAND_CURSOR));
			pnlInfo.setToolTipText("Xem thông tin tài khoản");
			pnlInfo.addMouseListener(new MouseAdapter() {
			    @Override
			    public void mousePressed(MouseEvent e) {
			        ThongTinTaiKhoanGUI dialog = new ThongTinTaiKhoanGUI(MainGUI.this, true, nhanVienDangNhap.getMaNV());
			        dialog.setVisible(true);
			    }
			});

			pnlTop.add(pnlInfo, BorderLayout.EAST);
			this.add(pnlTop, BorderLayout.NORTH);
			
			//========THANH MENU========
			JPanel pnlLeft = new JPanel();
			pnlLeft.setBackground(Color.WHITE);
			pnlLeft.setPreferredSize(new Dimension(150,0));
			pnlLeft.setLayout(new BoxLayout(pnlLeft, BoxLayout.Y_AXIS));
			pnlLeft.setBorder(lineBorder);
			
			pnlTab = new JPanel(new GridLayout(15,0,5,5));
			pnlTab.setOpaque(false);
			
			//Nút bán hàng
			btnBanHang = new JButton("Bán hàng");
			taoNutMenu(btnBanHang, "img/icon/icon_cart.svg");
			
			//Nút Sản phẩm
			btnSanPham = new JButton("Sản phẩm");
			taoNutMenu(btnSanPham, "img/icon/icon_product.svg");
			
			//Nút hóa đơn
			btnHoaDon = new JButton("Hóa đơn");
			taoNutMenu(btnHoaDon, "img/icon/icon_invoice.svg");
			
			//Nút Khách hàng
			btnKhachHang = new JButton("Khách hàng");
			taoNutMenu(btnKhachHang, "img/icon/icon_customer.svg");
			
			//Nút Thống kê
			btnThongKe = new JButton("Thông kê");
			taoNutMenu(btnThongKe, "img/icon/icon_statistical.svg");
			
			//Nút Dịch vụ
			btnDichVu = new JButton("Dịch vụ");
			taoNutMenu(btnDichVu,"img/icon/icon_service.svg");
			
			//Nút thú cưng	
			btnThuCung = new JButton("Thú cưng");
			taoNutMenu(btnThuCung, "img/icon/icon_pet.svg");
			
			//Nút tạo lịch hẹn
			btnLichHen = new JButton("Lịch hẹn");
			taoNutMenu(btnLichHen, "img/icon/icon_appointment.svg");
			
			//Nút nhân viên
			btnNhanVien = new JButton("Nhân viên");
			taoNutMenu(btnNhanVien, "img/icon/icon_employee.svg");
			
			//Nút Trợ giúp

			btnTroGiup = new JButton("Trợ giúp");
			taoNutMenu(btnTroGiup, "img/icon/icon_help.svg");
					
			btnDangXuat = new JButton("Đăng xuất");
			taoNutMenu(btnDangXuat, "img/icon/icon_exit.svg");
			btnDangXuat.setForeground(Color.red);
			
			pnlTab.add(btnBanHang);
			pnlTab.add(btnSanPham);
			pnlTab.add(btnHoaDon);
			pnlTab.add(btnKhachHang);
			pnlTab.add(btnThongKe);
			pnlTab.add(btnDichVu);
			pnlTab.add(btnThuCung);
			pnlTab.add(btnLichHen);
			pnlTab.add(btnNhanVien);
			pnlTab.add(Box.createVerticalStrut(40));
			pnlTab.add(btnTroGiup); 
			pnlTab.add(btnDangXuat);
			
			
			pnlLeft.add(pnlTab);
			this.add(pnlLeft, BorderLayout.WEST);
			
			//========MÀN HÌNH CHÍNH========
			pnlRight = new JPanel();
			pnlRight.setBorder(lineBorder);
			cardLayout = new CardLayout(); 
		    pnlRight.setLayout(cardLayout);
		    pnlRight.setBackground(Color.white);
		    
		    banHang_UI = new BanHangGUI(nhanVienDangNhap);
		    sanPham_UI = new SanPhamGUI();
		    hoaDon_UI= new HoaDonGUI();
		    khachHang_UI = new KhachHangGUI();
		    thongKe_UI = new ThongKeTaiChinhGUI();
		    dichVu_UI = new DichVuGUI();
		    thuCung_UI = new ThuCungGUI();
		    lichHen_UI = new LichHenGUI(nhanVienDangNhap);
		    nhanVien_UI = new NhanVienGUI();
		    troGiup_UI = new TroGiupGUI();   
		
		    pnlRight.add(banHang_UI, PANEL_BAN_HANG );
		    pnlRight.add(sanPham_UI, PANEL_SAN_PHAM );
		    pnlRight.add(hoaDon_UI, PANEL_HOA_DON );
		    pnlRight.add(khachHang_UI, PANEL_KHACH_HANG );
		    pnlRight.add(thongKe_UI, PANEL_THONG_KE );
		    pnlRight.add(dichVu_UI, PANEL_DICH_VU );
		    pnlRight.add(thuCung_UI, PANEL_THU_CUNG );
		    pnlRight.add(troGiup_UI, PANEL_TRO_GIUP ); 
		    pnlRight.add(lichHen_UI, PANEL_LICH_HEN );
		    pnlRight.add(nhanVien_UI, PANEL_NHAN_VIEN );
		    
			this.add(pnlRight);
			
			
			btnBanHang.addActionListener(this);
			btnSanPham.addActionListener(this);
			btnHoaDon.addActionListener(this);
			btnKhachHang.addActionListener(this);
			btnThongKe.addActionListener(this);
			btnDichVu.addActionListener(this);
			btnThuCung.addActionListener(this);
			btnLichHen.addActionListener(this);
			btnNhanVien.addActionListener(this);
			btnDangXuat.addActionListener(this);
			btnTroGiup.addActionListener(this);

			
			
			// ====== Gợi ý ======
			btnBanHang.setMnemonic(KeyEvent.VK_B);
			btnSanPham.setMnemonic(KeyEvent.VK_S);
			btnThongKe.setMnemonic(KeyEvent.VK_T);
			btnKhachHang.setMnemonic(KeyEvent.VK_K);
			btnNhanVien.setMnemonic(KeyEvent.VK_N);
			btnHoaDon.setMnemonic(KeyEvent.VK_H);
			btnLichHen.setMnemonic(KeyEvent.VK_L);
			btnThuCung.setMnemonic(KeyEvent.VK_C);
			btnDichVu.setMnemonic(KeyEvent.VK_D);
			btnTroGiup.setMnemonic(KeyEvent.VK_G);
			btnDangXuat.setMnemonic(KeyEvent.VK_X);
			
			btnBanHang.setToolTipText("Phím tắt: Alt + B");
			btnSanPham.setToolTipText("Phím tắt: Alt + S");
			btnThongKe.setToolTipText("Phím tắt: Alt + T");		
			btnKhachHang.setToolTipText("Phím tắt: Alt + K");		
			btnNhanVien.setToolTipText("Phím tắt: Alt + N");		
			btnLichHen.setToolTipText("Phím tắt: Alt + L");		
			btnThuCung.setToolTipText("Phím tắt: Alt + C");
			btnDichVu.setToolTipText("Phím tắt: Alt + D");		
			btnHoaDon.setToolTipText("Phím tắt: Alt + H");
			btnTroGiup.setToolTipText("Phím tắt: Alt + G");
			btnDangXuat.setToolTipText("Phím tắt: Alt + X");		
			
			updateButtonColor(btnBanHang);
			phanQuyen();
		}
		
		//Resize ảnh và chuyển định dạng thành ImageIcon để chèn vô JLabel và JButton
		public ImageIcon setImg(ImageIcon icon, int width, int height) {
			Image img = icon.getImage();
			Image edit = img.getScaledInstance(width, height, Image.SCALE_SMOOTH);
			ImageIcon editedImg = new ImageIcon(edit);
			return editedImg;
		}
		
		private void setBanHang() {
		    cardLayout.show(pnlRight, PANEL_BAN_HANG);
		}
		
		private void setSanPham() {
			sanPham_UI.lamMoiDuLieu();
		    cardLayout.show(pnlRight, PANEL_SAN_PHAM);
		}
		
		private void setHoaDon() {
		    hoaDon_UI.lamMoiDuLieu();
		    cardLayout.show(pnlRight, PANEL_HOA_DON);
		}
		
		private void setKhachHang() {
		    khachHang_UI.lamMoiDuLieu();
		    cardLayout.show(pnlRight, PANEL_KHACH_HANG);
		}
		
		private void setThongKe() {
		    cardLayout.show(pnlRight, PANEL_THONG_KE);
		}
		
		private void setDichVu() {
		    cardLayout.show(pnlRight, PANEL_DICH_VU);
		}
		
		private void setThuCung() {
		    cardLayout.show(pnlRight, PANEL_THU_CUNG);
		}
		
		
		private void setLichHen() {
		    cardLayout.show(pnlRight, PANEL_LICH_HEN);
		}
		
		private void setNhanVien() {
		    cardLayout.show(pnlRight, PANEL_NHAN_VIEN);
		}
		
		private void setTroGiup() {
		    cardLayout.show(pnlRight, PANEL_TRO_GIUP);
		}
		
		private void updateButtonColor(JButton clickedButton) {
		   
			//Reset màu
		    if (btnSelected != null) {
		    	btnSelected.setContentAreaFilled(false);
		    }
	
		    //Thiết lập màu cho nút vừa click
		    clickedButton.setContentAreaFilled(true);
		    clickedButton.setBackground(new Color(173, 255, 47)); 
		    
		    // Cập nhật nút hiện tại để reset
		    btnSelected = clickedButton;
		    
			}
		
		@Override
		public void actionPerformed(ActionEvent e) {
			Object o = e.getSource();
			
			if (o instanceof JButton && o != btnDangXuat) {
		        updateButtonColor((JButton) o);
		    }
			
			if(o == btnBanHang) {
				setBanHang();
				
			}
			else if(o == btnSanPham) {
				setSanPham();
			}
			else if(o == btnHoaDon) {
				setHoaDon();
			}
			else if(o == btnKhachHang) {
				setKhachHang();
			}
			else if(o == btnThongKe) {
				setThongKe();
			}
			else if(o == btnDichVu) {
				setDichVu();
			}
			else if(o == btnThuCung) {
				setThuCung();
			}
			else if(o == btnLichHen) {
				setLichHen();
			}
			else if(o == btnNhanVien) {
				setNhanVien();
			}
			else if(o == btnTroGiup) {
			    setTroGiup();
			}
			else if(o == btnDangXuat) {
				dangXuat();
			}
			
		}
		
		public void dangXuat() {
			new LoginGUI().setVisible(true);
			this.dispose();
		}
		
		public void phanQuyen() {
		    VaiTroTK vaiTro;
		    try {
		        vaiTro = new TaiKhoanDAO().timTaiKhoanTheoMaNV(nhanVienDangNhap.getMaNV()).getVaiTroTK();
		    } catch (SQLException | NghiepVuException ex) {
		        JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi phân quyền", JOptionPane.ERROR_MESSAGE);
		        dangXuat();
		        return;
		    }

		    if (vaiTro == VaiTroTK.BAN_HANG) {
		        xoaNut(btnLichHen, lichHen_UI);
		        xoaNut(btnDichVu, dichVu_UI);
		        xoaNut(btnNhanVien, nhanVien_UI);
		        xoaNut(btnThuCung, thuCung_UI);
		    } else if (vaiTro == VaiTroTK.CHAM_SOC) {
		        xoaNut(btnBanHang, banHang_UI);
		        xoaNut(btnNhanVien, nhanVien_UI);
		        xoaNut(btnSanPham, sanPham_UI);
		        xoaNut(btnHoaDon, hoaDon_UI);
		    }
		    
		    pnlTab.remove(btnTroGiup);
		    pnlTab.remove(btnDangXuat);
		    while (pnlTab.getComponentCount() < 11) {
		        pnlTab.add(new JLabel());
		    }
		    pnlTab.add(btnTroGiup);
		    pnlTab.add(btnDangXuat);

		    pnlTab.revalidate();
		    pnlTab.repaint();
		    
		    JButton macDinh = (vaiTro == VaiTroTK.CHAM_SOC) ? btnLichHen : btnBanHang;
		    macDinh.doClick();

		    if (vaiTro != VaiTroTK.CHAM_SOC) {      
		        SwingUtilities.invokeLater(this::kiemTraHangSapHet);
		    }
		}

		
		private void xoaNut(JButton btn, JPanel panel) {
		    pnlTab.remove(btn);
		    pnlRight.remove(panel);
		}
		private void taoNutMenu(JButton button, String iconPath) {

		  
		    button.setIcon(icon.taoIconTuFile(iconPath));

		 
		    button.setBorderPainted(false);
		    button.setFocusPainted(false);
		    button.setContentAreaFilled(false);
		    button.setOpaque(false);
		    button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		 
		    button.setHorizontalAlignment(SwingConstants.LEFT);
		    button.setIconTextGap(15);

		  
		    button.setBorder(BorderFactory.createEmptyBorder(5, 20, 5, 5));
		}
		
		private void kiemTraHangSapHet() {
		    ArrayList<SanPham> ds = new SanPhamDAO().getSanPhamSapHet(Config.NGUONG_SAP_HET);
		    if (ds.isEmpty()) return;

		    StringBuilder sb = new StringBuilder("Có " + ds.size() + " sản phẩm sắp hết hoặc đã hết hàng:\n\n");
		    int toiDa = Math.min(ds.size(), 8);          // chỉ liệt kê 8 sản phẩm đầu
		    for (int i = 0; i < toiDa; i++) {
		        SanPham sp = ds.get(i);
		        sb.append("• ").append(sp.getTenSP()).append(": ")
		          .append(sp.getSoLuongTon() == 0 ? "HẾT HÀNG" : "còn " + sp.getSoLuongTon())
		          .append("\n");
		    }
		    if (ds.size() > toiDa) sb.append("... và ").append(ds.size() - toiDa).append(" sản phẩm khác\n");
		    sb.append("\nBạn có muốn mở màn hình Sản phẩm để xem không?");

		    int chon = JOptionPane.showConfirmDialog(this, sb.toString(),
		            "Cảnh báo tồn kho", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
		    if (chon == JOptionPane.YES_OPTION) btnSanPham.doClick();
		}
	}
