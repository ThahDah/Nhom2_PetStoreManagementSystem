package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridLayout;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.Box;
import javax.swing.BoxLayout;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;



import common.IconUtil;
import connectDB.ConnectDB;
import custom_gui.BackgroundPanel;
import dao.NghiepVuException;

import dao.TaiKhoanDAO;
import entity.NhanVien;

//import custom_gui.BackgroundPanel;




public class LoginGUI extends JFrame implements ActionListener{
	


/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	//	private JLabel lblForgetPassword;
	private JButton btnLogin;
	private JButton btnExit;
	
	private JTextField txtUserName;
	private JPasswordField txtPassword;

	public LoginGUI() {
		setSize(500,300);
		setLocationRelativeTo(null);
		setUndecorated(true);
		UIManager.put("Component.arc", 15);
		UIManager.put("TextComponent.arc", 15);
		UIManager.put("Button.arc", 15);
		
		
		BackgroundPanel pnlMain = new BackgroundPanel("/background/Background_Login.png") ;
		pnlMain.setLayout(new BorderLayout());
		add(pnlMain);
		
		JPanel pnlTitle = new JPanel();
		pnlTitle.setOpaque(false);
		pnlTitle.setLayout(new BoxLayout(pnlTitle, BoxLayout.Y_AXIS));
		pnlTitle.setBorder(new EmptyBorder(10, 0, 0, 0));

		// Logo
		IconUtil icon = new IconUtil();
		JLabel lblLogo = new JLabel(icon.taoIconTuFile("img/logo/logo_pet_shop.svg", 50));
		lblLogo.setAlignmentX(Component.CENTER_ALIGNMENT);

		// Tên cửa hàng
		JLabel lblTitle = new JLabel("LAND");
		lblTitle.setForeground(new Color(27, 94, 32));
		lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
		lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

		pnlTitle.add(lblLogo);
		pnlTitle.add(Box.createVerticalStrut(3));
		pnlTitle.add(lblTitle);

		pnlMain.add(pnlTitle, BorderLayout.NORTH);
		
		
		JPanel pnlCenter = new JPanel() {
		    @Override
		    protected void paintComponent(Graphics g) {
		        g.setColor(getBackground());
		        g.fillRect(0, 0, getWidth(), getHeight());
		        super.paintComponent(g);
		    }
		};
		pnlCenter.setOpaque(false);
		pnlCenter.setBackground(new Color(0, 0, 0, 100));
		pnlCenter.setLayout(new BorderLayout());
		pnlCenter.setBorder(new EmptyBorder(50, 50, 70, 50));
		
		//Form đăng nhập
//		Box boxForm = Box.createVerticalBox();
//		Dimension sizeTxTField = new Dimension(200,20);
//		
//		Box boxUserName = Box.createHorizontalBox();
//		JLabel lblUserName = new JLabel("Tên tài khoản:");
//		lblUserName.setForeground(Color.white);
//		txtUserName = new JTextField();
//		txtUserName.setBorder(null);
//		txtUserName.setMaximumSize(sizeTxTField);
//		boxUserName.add(lblUserName);
//		boxUserName.add(Box.createHorizontalStrut(10));
//		boxUserName.add(txtUserName);
//		
//		Box boxPassword = Box.createHorizontalBox();		
//		JLabel lblPassword = new JLabel("Mật khẩu:");
//		lblPassword.setForeground(Color.white);
//		txtPassword = new JPasswordField();
//		txtPassword.setBorder(null);
//		txtPassword.setMaximumSize(sizeTxTField);	
//		boxPassword.add(lblPassword);
//		boxPassword.add(Box.createHorizontalStrut(10));
//		boxPassword.add(txtPassword);
//		
////		Box boxForgetPassword = Box.createHorizontalBox();
////		lblForgetPassword = new JLabel("Quên mật khẩu?");
////		lblForgetPassword.setForeground(Color.white);
////		boxForgetPassword.setBorder(new EmptyBorder(0,180,0,0));
////		boxForgetPassword.add(lblForgetPassword);
//		
//		
//		
//		
//		boxForm.add(boxUserName);
//		boxForm.add(boxPassword);
//		boxForm.add(boxForgetPassword);
		JPanel pnlForm = new JPanel(new GridLayout(2, 2, 10, 15));
		pnlForm.setOpaque(false);
		
		JLabel lblUserName = new JLabel("Tên tài khoản:");
		lblUserName.setIcon(icon.taoIconTuFile("img/icon/icon_user.svg"));
		lblUserName.setForeground(Color.white);
		txtUserName = new JTextField();

		JLabel lblPassword = new JLabel("Mật khẩu:");
		lblPassword.setIcon(icon.taoIconTuFile("img/icon/icon_password.svg"));
		lblPassword.setForeground(Color.white);
		txtPassword = new JPasswordField();

		txtUserName.putClientProperty("JTextField.placeholderText", "Nhập tên tài khoản");
		txtUserName.putClientProperty("FlatLaf.style", "arc: 16; margin: 0,10,0,10");

		txtPassword.putClientProperty("JTextField.placeholderText", "Nhập mật khẩu");
		txtPassword.putClientProperty("FlatLaf.style", "arc: 16; margin: 0,10,0,10; showRevealButton: true");

		pnlForm.add(lblUserName);
		pnlForm.add(txtUserName);
		pnlForm.add(lblPassword);
		pnlForm.add(txtPassword);
		
		pnlCenter.add(pnlForm);
		pnlMain.add(pnlCenter, BorderLayout.CENTER);
		
		
		JPanel pnlFeature = new JPanel();
		pnlFeature.setOpaque(false);
		btnLogin = new JButton("Đăng nhập");
		btnExit = new JButton("Thoát");
		
		btnLogin.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		btnExit.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		
		pnlFeature.add(btnLogin);
		pnlFeature.add(btnExit);
		pnlMain.add(pnlFeature, BorderLayout.SOUTH);
		
//		txtUserName.setText("lan.nguyen"); //ghim tai khoan dang nhap
//		txtPassword.setText("123456");
		btnExit.addActionListener(this);
		btnLogin.addActionListener(this);
		txtPassword.addActionListener(this);
		txtUserName.addActionListener(this);
	}
		
	@Override
	public void actionPerformed(ActionEvent e) {
		Object o = e.getSource();

		if (o == btnExit) {
			System.exit(0);
		} 
		else if(o == txtUserName) {
			txtPassword.requestFocusInWindow();
		}
		else if (o == btnLogin || o == txtPassword) {
			String tenTaiKhoan = txtUserName.getText().trim();
			String matKhau = new String(txtPassword.getPassword());
			if (tenTaiKhoan.isEmpty() || matKhau.isEmpty()) {
				JOptionPane.showMessageDialog(this, "Vui lòng nhập tên tài khoản và mật khẩu");
				return;
			}
			try {
				ConnectDB.getInstance().connect();
				NhanVien nv = new TaiKhoanDAO().dangNhap(tenTaiKhoan, matKhau);
				new MainGUI(nv).setVisible(true);
				this.dispose();
			} catch (NghiepVuException ex) {
				JOptionPane.showMessageDialog(this, ex.getMessage(), "Thông báo", JOptionPane.WARNING_MESSAGE);
			} catch (Exception ex) {
				JOptionPane.showMessageDialog(this, "Lỗi đăng nhập: " + ex.getMessage(), "Lỗi",
						JOptionPane.ERROR_MESSAGE);
			}
		}
	}
	
}
