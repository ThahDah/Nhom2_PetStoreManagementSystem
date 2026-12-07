package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;
import java.sql.Struct;
import java.util.ArrayList;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

import javax.imageio.ImageIO;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import common.Config;
import connectDB.ConnectDB;
import dao.NhanVienDAO;
import entity.NhanVien;
import entity.TrangThai;


//import dao.NhanVien_dao;

public class NhanVienGUI extends JPanel implements ActionListener, MouseListener{
/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private Map<String, ImageIcon> iconCache = new HashMap<>();
	private JButton btnPickAvatar;
	
	private JTextField txtMNV;
	private JTextField txtTenNV;
	private JTextField txtSDTNV;
	private JTextField txtEmail;
	
	private JButton btnThem;
	private JButton btnSua;
	private JButton btnXoa;
	private JButton btnLamMoi;
	
	private JTextField txtTimMaNV;
	private JTextField txtTimTenNV;
	private JTextField txtTimSDTNV;
	
	private DefaultTableModel model;
	private JTable table;

	private JButton btnTim;
	
	private NhanVienDAO nv_dao = new NhanVienDAO();
    private TableRowSorter<DefaultTableModel> rowSorter;


	private String duongDanAnh;

	private JLabel lblAvatar;

	private JComboBox<TrangThai> cbTrangThai;

	private AbstractButton btnPhatSinhMa;

	public NhanVienGUI() {
		
		setSize(1450, 800);
		setLayout(new BorderLayout());
		setVisible(true);

		Box b = Box.createVerticalBox();
		Box b1 = Box.createHorizontalBox();
		Box b2 = Box.createHorizontalBox();
		Box b3 = Box.createHorizontalBox();

		// Tieu de Noth
		JPanel notharea = new JPanel();
		JLabel lblNTitile = new JLabel("Nhân viên");
		lblNTitile.setFont(new Font("Arial", Font.BOLD, 30));
		lblNTitile.setForeground(new Color(232, 116, 59));
		notharea.add(lblNTitile);
		b1.add(notharea);
		b.add(b1);

		// Phan hinh anh ben trai
		Box bAva = Box.createVerticalBox();
		lblAvatar = new JLabel();
		Dimension size = new Dimension(150, 200);
		lblAvatar.setPreferredSize(size);
		lblAvatar.setMinimumSize(size);
		lblAvatar.setMaximumSize(size);
		lblAvatar.setBorder(BorderFactory.createLineBorder(Color.GRAY));
		lblAvatar.setAlignmentX(CENTER_ALIGNMENT);

		btnPickAvatar = new JButton("Chọn ảnh");
		btnPickAvatar.setAlignmentX(CENTER_ALIGNMENT);

		bAva.add(lblAvatar);
		bAva.add(Box.createVerticalStrut(10));
		bAva.add(btnPickAvatar);

		b2.add(Box.createHorizontalStrut(15));
		b2.add(bAva);
		b2.add(Box.createHorizontalStrut(15));
		
		
		// form ben phai
		JPanel form = new JPanel();
		// form, dung border
		form.setLayout(new BorderLayout(0, 20)); 
		form.setBorder(BorderFactory.createTitledBorder("Thông tin nhân viên:"));

		//chi tiet trong form
		JPanel pGridFirst = new JPanel(new GridLayout(6, 1, 0, 15));

		// Dòng 1
		JPanel pDong1 = new JPanel(new GridLayout(1, 4, 12, 0));
		pDong1.add(new JLabel("Mã nhân viên:"));
		pDong1.add(txtMNV = new JTextField(15));
		txtMNV.setEditable(false);
		pDong1.add(new JLabel("Tên nhân viên:"));
		pDong1.add(txtTenNV = new JTextField(15));

		// Dòng 2
		JPanel pDong2 = new JPanel(new GridLayout(1, 4, 15, 0));
		pDong2.add(new JLabel("Số điện thoại:"));
		pDong2.add(txtSDTNV = new JTextField(15));
		pDong2.add(new JLabel("Email:"));         
		pDong2.add(txtEmail = new JTextField(15));
		
		//Dòng 3
		JPanel pDong3 = new JPanel(new GridLayout(1, 4, 15, 0));
		pDong3.add(new JLabel("Trạng thái:"));
		entity.TrangThai[] trangThaiNhanVien = {
			    entity.TrangThai.CON_LAM,
			    entity.TrangThai.DA_NGHI
			};

		cbTrangThai = new JComboBox<entity.TrangThai>(trangThaiNhanVien);
		pDong3.add(cbTrangThai);
		pDong3.add(Box.createHorizontalStrut(50));


		pGridFirst.add(pDong1); 
		pGridFirst.add(pDong2); 
		pGridFirst.add(pDong3); 

		// nut bam la flowlayout
		JPanel pGridSecond = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 0)); 
		Dimension btnSize = new Dimension(120, 30); // thu nho nut

		btnPhatSinhMa = new JButton("Phát sinh mã"); btnPhatSinhMa.setPreferredSize(btnSize);
		btnThem = new JButton("Thêm"); btnThem.setPreferredSize(btnSize);
		btnSua = new JButton("Sửa"); btnSua.setPreferredSize(btnSize);
		btnXoa = new JButton("Xóa"); btnXoa.setPreferredSize(btnSize);
		btnLamMoi = new JButton("Làm mới"); btnLamMoi.setPreferredSize(btnSize);

		pGridSecond.add(btnPhatSinhMa);
		pGridSecond.add(btnThem);
		pGridSecond.add(btnSua);
		pGridSecond.add(btnXoa);
		pGridSecond.add(btnLamMoi);

		// them 2 khu vuc vao form
		form.add(pGridFirst, BorderLayout.CENTER); 
		form.add(pGridSecond, BorderLayout.SOUTH); 

		b2.add(form);
		b.add(b2);

		// Tim kiem
		JPanel pTim = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10)); //flow layout
		pTim.setBorder(BorderFactory.createTitledBorder("Tìm kiếm nhân viên"));
		
		pTim.add(new JLabel("Mã nhân viên:"));
		txtTimMaNV = new JTextField(10);
		pTim.add(txtTimMaNV);
		
		
		btnTim= new JButton("Tìm");
		pTim.add(btnTim);
		
		b3.add(pTim);
		b.add(b3);

		//Box noth
		this.add(b, BorderLayout.NORTH);

		// Phan center, table
		String[] tititleTable = {"Hình ảnh","Mã NV", "Tên NV", "SĐT", "Email", "Trang thai"};
		model = new DefaultTableModel(tititleTable, 0) {
		    @Override
		    public boolean isCellEditable(int row, int column) {
		        // khong cho sua truc tiep
		        return false;
		    }
		};

		table = new JTable(model);
		JScrollPane scrollPane = new JScrollPane(table);
		this.add(scrollPane, BorderLayout.CENTER);
		
		//xu ly su kien
		rowSorter = new TableRowSorter<>(model);
        table.setRowSorter(rowSorter);
        
        //Them vao table
        table.getColumnModel().getColumn(0).setPreferredWidth(60);
		table.getColumnModel().getColumn(0).setMinWidth(60);
		table.getColumnModel().getColumn(0).setMaxWidth(60);
		
		//Hien thi hinh anh tren table
		// 1. Tăng chiều cao hàng để nhìn thấy ảnh 
		table.setRowHeight(60); 

		// 2. Thiết lập bộ vẽ (Renderer) cho cột số 0
		table.getColumnModel().getColumn(0).setCellRenderer(new DefaultTableCellRenderer() {
		    @Override
		    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
		            boolean hasFocus, int row, int column) {
		        
		        JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

		        label.setText("");
		        label.setHorizontalAlignment(JLabel.CENTER);

		        if (value != null && !value.toString().trim().isEmpty()) {
		            String key = value.toString();
		            ImageIcon icon = iconCache.get(key);
		            if (icon == null) {
		                icon = taoIconSacNet(docAnh(key), 50, 50);
		                if (icon != null) iconCache.put(key, icon);
		            }
		            if (icon != null) {
		                label.setIcon(icon);
		            } else {
		                label.setIcon(null);
		                label.setText("Lỗi ảnh");
		            }
		        } else {
		            label.setIcon(null);
		        }
		        return label;
		    }
		});

        // sk click, nut bam
        btnThem.addActionListener(this);
        btnSua.addActionListener(this);
        btnXoa.addActionListener(this);
        btnLamMoi.addActionListener(this);
        btnTim.addActionListener(this);
        btnPickAvatar.addActionListener(this); 
        btnPhatSinhMa.addActionListener(this);
        table.addMouseListener(this);

        // ket noi csdl
        try {
            ConnectDB.getInstance().connect();
            System.out.println("Kết nối cơ sở dữ liệu thành công!");
            DocDuLieuVaoTable();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Không thể kết nối tới Cơ sở dữ liệu!\n" + e.getMessage());
        }
}
	
	
	private void DocDuLieuVaoTable() {
	    model.setRowCount(0); 
	    ArrayList<NhanVien> listNV = nv_dao.getTableNhanVien();
	    for (NhanVien nv : listNV) {
	        model.addRow(new Object[] { 
	            nv.getHinhAnh(),
	            nv.getMaNV(), 
	            nv.getTenNV(),
	            nv.getSoDienThoai(),
	            nv.getEmail(),
	            nv.getTrangThaiNV()
	        });
	    }
	}
	
	private String phatSinhMaNV() {
		ArrayList<NhanVien> listNV = nv_dao.getTableNhanVien();
		if (listNV.isEmpty()) {
			return "NV1";
		}
		int max = 0;
		for (NhanVien nv : listNV) {
			String ma = nv.getMaNV();
			try {
				int so = Integer.parseInt(ma.substring(2)); // cat chu NV ra, lay so tinh toan
				if (so > max) {
					max = so;
				}
			} catch (Exception e) {
				// bo qua loi
			}
		}
		return String.format("NV%d", max + 1);
	}
	
	private boolean validData() {
		String ten = txtTenNV.getText().trim();
		String sdt = txtSDTNV.getText().trim();
		String email = txtEmail.getText().trim();

		if (ten.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Tên nhân viên không được để trống!");
			txtTenNV.requestFocus();
			return false;
		}
		if (!ten.matches("(?U)^\\p{Lu}[\\p{L}\\d]*(\\s\\p{Lu}[\\p{L}\\d]*)+$")) {
			JOptionPane.showMessageDialog(this, "Tên nhân viên phải viết hoa chữ cái đầu mỗi từ!");
			txtTenNV.requestFocus();
			txtTenNV.selectAll();
			return false;
		}

		if (sdt.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Số điện thoại không được để trống!");
			txtSDTNV.requestFocus();
			return false;
		}
		if (!sdt.matches("^0\\d{9}$")) {
			JOptionPane.showMessageDialog(this, "Số điện thoại phải bắt đầu bằng 0 và gồm 10 chữ số!");
			txtSDTNV.requestFocus();
			txtSDTNV.selectAll();
			return false;
		}

		if (!email.isEmpty() && !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
			JOptionPane.showMessageDialog(this, "Email không hợp lệ!");
			txtEmail.requestFocus();
			txtEmail.selectAll();
			return false;
		}

		return true;
	}
	
	private void locDuLieu() {
		try {
			ArrayList<RowFilter<Object, Object>> filters = new ArrayList<>();
			
			String maNV = txtTimMaNV.getText().trim();
			if (!maNV.isEmpty()) {
				filters.add(RowFilter.regexFilter("(?i)" + maNV, 1)); // Cột 1: Mã NV
			}

			

			if (filters.isEmpty()) {
				rowSorter.setRowFilter(null);
			} else {
				rowSorter.setRowFilter(RowFilter.andFilter(filters));
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	@Override
	public void actionPerformed(ActionEvent e) {
		Object o = e.getSource();

		//btn lam moi
		if (o.equals(btnLamMoi)) {
			txtMNV.setText(""); 
			txtMNV.setEditable(false);
			txtTenNV.setText("");
			txtSDTNV.setText("");
			txtEmail.setText("");
			duongDanAnh = null;
			lblAvatar.setIcon(null);
			cbTrangThai.setSelectedIndex(0);
			
			txtTimMaNV.setText("");
			
			
			if (rowSorter != null) {
			    rowSorter.setRowFilter(null); // bo bo loc
			}
			
			table.clearSelection();
			txtTenNV.requestFocus();
		} 
		
		else if (o.equals(btnPhatSinhMa)) {
		    txtMNV.setText(phatSinhMaNV());
		    txtTenNV.setText("");
			txtSDTNV.setText("");
			txtEmail.setText("");
			duongDanAnh = null;
			lblAvatar.setIcon(null);
			cbTrangThai.setSelectedIndex(0);
			
			txtTimMaNV.setText("");
		}
		
		else if (o.equals(btnPickAvatar)) {
//		    JFileChooser fileChooser = new JFileChooser();
//		    fileChooser.setDialogTitle("Chọn hình ảnh nhân viên");
//		    FileNameExtensionFilter filter = new FileNameExtensionFilter("Hình ảnh (JPG, PNG, GIF)", "jpg", "jpeg", "png", "gif");
//		    fileChooser.setFileFilter(filter);
//
//		    int result = fileChooser.showOpenDialog(this);
//		    if (result == JFileChooser.APPROVE_OPTION) {
//		        File selectedFile = fileChooser.getSelectedFile();
//		        try {
//		            File destFolder = new File("img/img_employees");
//		            if (!destFolder.exists()) {
//		                destFolder.mkdirs();
//		            }
//		            
//		            File destFile = new File(destFolder, selectedFile.getName());
//		            Files.copy(selectedFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
//
//		            duongDanAnh = "img/img_employees/" + selectedFile.getName();
//		            hienThiAnh(duongDanAnh);
//
//		        } catch (IOException ex) {
//		            ex.printStackTrace();
//		            JOptionPane.showMessageDialog(this, "Lỗi khi lưu file ảnh!");
//		        }
//		    }
			 JFileChooser fileChooser = new JFileChooser();
			    fileChooser.setDialogTitle("Chọn hình ảnh nhân viên");
			    FileNameExtensionFilter filter = new FileNameExtensionFilter("Hình ảnh (JPG, PNG, GIF)", "jpg", "jpeg", "png", "gif");
			    fileChooser.setFileFilter(filter);

			    int result = fileChooser.showOpenDialog(this);
			    if (result == JFileChooser.APPROVE_OPTION) {
			        File selectedFile = fileChooser.getSelectedFile();
			        try {
			            File destFile = new File(getThuMucAnh(), selectedFile.getName());
			            Files.copy(selectedFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

			            duongDanAnh = "img/img_employees/" + selectedFile.getName(); // vẫn lưu dạng này vào DB
			            hienThiAnh(duongDanAnh);

			            iconCache.clear(); // để bảng cập nhật nếu ghi đè ảnh cùng tên
			        } catch (IOException ex) {
			            ex.printStackTrace();
			            JOptionPane.showMessageDialog(this, "Lỗi khi lưu file ảnh!");
			        }
			    }
		}
		
		//btn them
		else if (o.equals(btnThem)) {
		    if (validData()) {
		        try {
		            // phat sinh Ma nhan vien
		            String ma = txtMNV.getText().trim().isEmpty() ? phatSinhMaNV() : txtMNV.getText().trim();
		            String ten = txtTenNV.getText().trim();
		            String sdt = txtSDTNV.getText().trim();
		            String email = txtEmail.getText().trim();
		            TrangThai trangThai = (TrangThai)cbTrangThai.getSelectedItem();

		            // lay anh dung
		            String hinhAnh = duongDanAnh != null ? duongDanAnh : "";

		            NhanVien nv = new NhanVien(ma, ten, sdt, email, trangThai, hinhAnh);


		            if (nv_dao.themNhanVien(nv)) {

		                model.addRow(new Object[]{
		                	    nv.getHinhAnh(), 
		                	    nv.getMaNV(), 
		                	    nv.getTenNV(),  
		                	    nv.getSoDienThoai(), 
		                	    nv.getEmail(), 
		                	    nv.getTrangThaiNV()
		                	});

		                JOptionPane.showMessageDialog(this, "Thêm nhân viên thành công!");
		                btnLamMoi.doClick();
		            }

		        } catch (Exception ex) {
		            JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage());
		        }
		    }
		}
		
		// btn sua
		else if (o.equals(btnSua)) {
		    int viewRow = table.getSelectedRow();
		    if (viewRow < 0) {
		        JOptionPane.showMessageDialog(this, "Vui lòng chọn nhân viên cần sửa!");
		        return;
		    }

		    if (validData()) {
		        int row = table.convertRowIndexToModel(viewRow);

		        try {
		            String ma = txtMNV.getText().trim();
		            String ten = txtTenNV.getText().trim();
		            String sdt = txtSDTNV.getText().trim();
		            String email = txtEmail.getText().trim();
		            TrangThai trangThai = (TrangThai)cbTrangThai.getSelectedItem();

		            // neu chon anh thi chon moi, khong thi chon cu
		            String hinhAnh = (duongDanAnh != null) 
		                    ? duongDanAnh 
		                    : (model.getValueAt(row, 0) != null ? model.getValueAt(row, 0).toString() : "");


		            NhanVien nv = new NhanVien(ma, ten, sdt, email, trangThai, hinhAnh);

		            if (nv_dao.suaNhanVien(nv)) {

		                model.setValueAt(hinhAnh, row, 0);
		                model.setValueAt(ma, row, 1);
		                model.setValueAt(ten, row, 2);
		                model.setValueAt(sdt, row, 3);
		                model.setValueAt(email, row, 4);
		                model.setValueAt(trangThai, row, 5);

		                JOptionPane.showMessageDialog(this, "Cập nhật thành công!");
		                btnLamMoi.doClick();
		            }

		        } catch (Exception ex) {
		            ex.printStackTrace();
		            JOptionPane.showMessageDialog(this, "Lỗi cập nhật: " + ex.getMessage());
		        }
		    }
		}
		
		//btn xoa
		else if (o.equals(btnXoa)) {
			int viewRow = table.getSelectedRow();
			if (viewRow < 0) {
				JOptionPane.showMessageDialog(this, "Vui lòng chọn nhân viên cần xóa!");
				return;
			}

			int row = table.convertRowIndexToModel(viewRow);
			String maNV = model.getValueAt(row, 1).toString();
			String tenNV = model.getValueAt(row, 2).toString();

			int confirm = JOptionPane.showConfirmDialog(this, 
				"Bạn có chắc muốn xóa nhân viên '" + tenNV + "'?", "Xác nhận", 
				JOptionPane.YES_NO_OPTION);

			if (confirm == JOptionPane.YES_OPTION) {
				try {
					if (nv_dao.xoaNhanVien(maNV)) {
						model.removeRow(row);
						JOptionPane.showMessageDialog(this, "Xóa thành công!");
						btnLamMoi.doClick();
					}
				} catch (Exception ex) {
					JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi xóa", JOptionPane.ERROR_MESSAGE);
				}
			}
		}
		
		// btn tim
		else if (o.equals(btnTim)) {
		    locDuLieu(); 
		}
	}
	
//	private File getThuMucAnh() {
//	    File base;
//	    try {
//	        base = new File(NhanVienGUI.class.getProtectionDomain()
//	                .getCodeSource().getLocation().toURI());
//	        // Nếu chạy từ JAR thì base là file .jar -> lấy thư mục cha
//	        // Nếu chạy từ IDE thì base là thư mục bin/classes -> lấy thư mục project
//	        base = base.isFile() ? base.getParentFile() : new File(System.getProperty("user.dir"));
//	    } catch (Exception e) {
//	        base = new File(System.getProperty("user.dir"));
//	    }
//	    File dir = new File(base, Config.THU_MUC_ANH);
//	    if (!dir.exists()) dir.mkdirs();
//	    return dir;
//	}
	private File getThuMucAnh() {
	    File dir = new File(System.getProperty("user.home"), "PetShopLAND/" + Config.THU_MUC_ANH);
	    if (!dir.exists()) dir.mkdirs();
	    return dir;
	}
	
//	private File layFileAnh(String path) {
//	    if (path == null || path.trim().isEmpty()) return null;
//	    path = path.trim().replace("\\", "/");
//	    if (path.startsWith("/")) path = path.substring(1);
//
//	    // Chỉ lấy tên file, vì DB lưu "img/img_employees/abc.jpg"
//	    String tenFile = path.substring(path.lastIndexOf('/') + 1);
//
//	    File f = new File(getThuMucAnh(), tenFile);
//	    if (f.exists()) return f;
//
//	    System.out.println("Không tìm thấy ảnh tại: " + f.getAbsolutePath());
//	    return null;
//	}
	
	
	

	private BufferedImage docAnh(String path) {
	    if (path == null || path.trim().isEmpty()) return null;

	    path = path.trim().replace("\\", "/");
	    String tenFile = path.substring(path.lastIndexOf('/') + 1);

	    try {
	        // Ưu tiên lấy trong JAR / classpath
	        URL url = NhanVienGUI.class.getResource(Config.RESOURCE_DIR + tenFile);
	        if (url != null) {
	            return ImageIO.read(url);
	        }

	        //Không có trong JAR thì tìm ngoài đĩa 
	        File f = new File(getThuMucAnh(), tenFile);
	        if (f.exists()) {
	            return ImageIO.read(f);
	        }
	    } catch (IOException e) {
	        e.printStackTrace();
	    }

	    System.out.println("Không tìm thấy ảnh: " + tenFile);
	    return null;
	}
	
//	private void hienThiAnh(String path) {
//		File fileAnh = layFileAnh(path);
//	    if (fileAnh != null) {
//	        ImageIcon icon = new ImageIcon(fileAnh.getAbsolutePath());
//	        Image scaledImg = icon.getImage().getScaledInstance(150, 200, Image.SCALE_SMOOTH);
//	        lblAvatar.setIcon(new ImageIcon(scaledImg));
//	    } else {
//	        lblAvatar.setIcon(null);
//	    }
//	}
	private void hienThiAnh(String path) {
	    BufferedImage img = docAnh(path);
	    if (img != null) {
	        lblAvatar.setIcon(new ImageIcon(img.getScaledInstance(150, 200, Image.SCALE_SMOOTH)));
	    } else {
	        lblAvatar.setIcon(null);
	    }
	}

	
//	private ImageIcon taoIconSacNet(File fileAnh, int maxW, int maxH) {
//	    try {
//	        BufferedImage original = ImageIO.read(fileAnh);
//	        if (original == null) return null;
//
//	        double scale = Math.min((double) maxW / original.getWidth(), (double) maxH / original.getHeight());
//	        int newW = (int) (original.getWidth() * scale);
//	        int newH = (int) (original.getHeight() * scale);
//
//	        BufferedImage resized = new BufferedImage(newW, newH, BufferedImage.TYPE_INT_ARGB);
//	        Graphics2D g2d = resized.createGraphics();
//	        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
//	        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
//	        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
//	        g2d.drawImage(original, 0, 0, newW, newH, null);
//	        g2d.dispose();
//
//	        return new ImageIcon(resized);
//	    } catch (Exception e) {
//	        return null;
//	    }
//	}
	private ImageIcon taoIconSacNet(BufferedImage original, int maxW, int maxH) {
	    if (original == null) return null;

	    double scale = Math.min((double) maxW / original.getWidth(), (double) maxH / original.getHeight());
	    int newW = (int) (original.getWidth() * scale);
	    int newH = (int) (original.getHeight() * scale);

	    BufferedImage resized = new BufferedImage(newW, newH, BufferedImage.TYPE_INT_ARGB);
	    Graphics2D g2d = resized.createGraphics();
	    g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
	    g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
	    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
	    g2d.drawImage(original, 0, 0, newW, newH, null);
	    g2d.dispose();
	    return new ImageIcon(resized);
	}

	@Override
	public void mouseClicked(MouseEvent e) {
		int viewRow = table.getSelectedRow();
	    if (viewRow >= 0) {
	        int row = table.convertRowIndexToModel(viewRow);

	        // 2. Cập nhật hình ảnh (Cột 0)
	        Object objAnh = model.getValueAt(row, 0);
	        duongDanAnh = (objAnh != null) ? objAnh.toString() : "";
	        hienThiAnh(duongDanAnh);

	        // 3. Đổ dữ liệu cơ bản lên TextField (Cột 1 -> Cột 4)
	        
	        txtMNV.setText(model.getValueAt(row, 1).toString());
	        txtTenNV.setText(model.getValueAt(row, 2).toString());
	        
	        
	        txtSDTNV.setText(model.getValueAt(row, 3).toString());
	        txtEmail.setText(model.getValueAt(row, 4).toString());

	        // 4. Đổ dữ liệu Enum lên ComboBox (Cột 5)
	        try {
	            Object objTrangThai = model.getValueAt(row, 5);
	            if (objTrangThai instanceof entity.TrangThai) {
	                cbTrangThai.setSelectedItem(objTrangThai);
	            } else if (objTrangThai != null) {
	                String trangThaiStr = objTrangThai.toString();
	                for (int i = 0; i < cbTrangThai.getItemCount(); i++) {
	                    entity.TrangThai item = cbTrangThai.getItemAt(i);
	                    if (item.name().equals(trangThaiStr) || item.toString().equals(trangThaiStr)) {
	                        cbTrangThai.setSelectedItem(item);
	                        break;
	                    }
	                }
	            }
	        } catch (Exception ex) {
	            // Tránh crash nếu dữ liệu Enum trong table bị trống
	        }

	        

	        // 7. Khóa Mã nhân viên 
	        txtMNV.setEditable(false);
	    }
	}

	@Override
	public void mousePressed(MouseEvent e) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void mouseReleased(MouseEvent e) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void mouseEntered(MouseEvent e) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void mouseExited(MouseEvent e) {
		// TODO Auto-generated method stub
		
	}

}