package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.Border;

import dao.NhanVienDAO;
import dao.TaiKhoanDAO;
import entity.NhanVien;
import entity.TaiKhoan;

public class ThongTinTaiKhoanGUI extends JDialog implements ActionListener {

    private JTextField tfTenTK;
    private JPasswordField pfMatKhau;
    private JCheckBox chkHienMK;
    private JTextField tfMaNV;
    private JTextField tfTenNV;
    private JTextField tfTrangThai;

    private JButton btnDangXuat;
    private JButton btnThoat;
    private MainGUI main;

    // Truyền MainGUI và mã NV (hoặc tên tài khoản) đang đăng nhập vào
    public ThongTinTaiKhoanGUI(MainGUI main, boolean modal, String maNV) {
        super(main, modal);
        this.main = main;

        // Lấy dữ liệu từ DAO
        TaiKhoanDAO tkDAO = new TaiKhoanDAO();
        NhanVienDAO nvDAO = new NhanVienDAO();

        TaiKhoan tk = null;
        NhanVien nv = null;
        try {
            tk = tkDAO.timTaiKhoanTheoMaNV(maNV);
            nv = nvDAO.timTheoMa(maNV);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        // Thiết lập Dialog
        setTitle("Thông Tin Tài Khoản");
        setSize(500, 380);
        setLocationRelativeTo(main);
        setResizable(false);

        // Tiêu đề
        JPanel pnlNorth = new JPanel();
        pnlNorth.setBorder(BorderFactory.createEmptyBorder(15, 0, 10, 0));
        JLabel lblTitle = new JLabel("THÔNG TIN TÀI KHOẢN");
        lblTitle.setForeground(new Color(230, 126, 34)); // Màu cam tông LAND
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        pnlNorth.add(lblTitle);

        // Form thông tin
        Dimension sizeLbl = new Dimension(130, 28);
        Box boxInfo = Box.createVerticalBox();
        Box boxMargin = Box.createHorizontalBox();

        // 1. Tên tài khoản
        Box boxTenTK = Box.createHorizontalBox();
        JLabel lblTenTK = new JLabel("Tên tài khoản:");
        lblTenTK.setPreferredSize(sizeLbl);
        tfTenTK = new JTextField(tk != null ? tk.getTenTK() : "");
        setupReadOnlyField(tfTenTK);
        boxTenTK.add(lblTenTK);
        boxTenTK.add(tfTenTK);

        // 2. Mật khẩu + Checkbox hiện mật khẩu
        Box boxMatKhau = Box.createHorizontalBox();
        JLabel lblMatKhau = new JLabel("Mật khẩu:");
        lblMatKhau.setPreferredSize(sizeLbl);
        pfMatKhau = new JPasswordField(tk != null ? tk.getMatKhau() : "");
        pfMatKhau.setEditable(false);
        pfMatKhau.setFocusable(false);
        
        chkHienMK = new JCheckBox("Hiện");
        chkHienMK.setFocusPainted(false);
        chkHienMK.addActionListener(this);
        
        boxMatKhau.add(lblMatKhau);
        boxMatKhau.add(pfMatKhau);
        boxMatKhau.add(Box.createHorizontalStrut(5));
        boxMatKhau.add(chkHienMK);

        // 3. Mã nhân viên
        Box boxMaNV = Box.createHorizontalBox();
        JLabel lblMaNV = new JLabel("Mã nhân viên:");
        lblMaNV.setPreferredSize(sizeLbl);
        tfMaNV = new JTextField(nv != null ? nv.getMaNV() : "");
        setupReadOnlyField(tfMaNV);
        boxMaNV.add(lblMaNV);
        boxMaNV.add(tfMaNV);

        // 4. Tên nhân viên
        Box boxTenNV = Box.createHorizontalBox();
        JLabel lblTenNV = new JLabel("Tên nhân viên:");
        lblTenNV.setPreferredSize(sizeLbl);
        tfTenNV = new JTextField(nv != null ? nv.getTenNV() : "");
        setupReadOnlyField(tfTenNV);
        boxTenNV.add(lblTenNV);
        boxTenNV.add(tfTenNV);

        // 5. Trạng thái
        Box boxTrangThai = Box.createHorizontalBox();
        JLabel lblTrangThai = new JLabel("Trạng thái:");
        lblTrangThai.setPreferredSize(sizeLbl);
        // Nếu getTrangThai() là boolean thì đổi thành: nv.isTrangThai() ? "Còn làm" : "Nghỉ làm"
        tfTrangThai = new JTextField(nv != null ? String.valueOf(nv.getTrangThaiNV()) : "");
        setupReadOnlyField(tfTrangThai);
        boxTrangThai.add(lblTrangThai);
        boxTrangThai.add(tfTrangThai);

        // Gom các dòng vào boxInfo
        boxInfo.add(boxTenTK);
        boxInfo.add(Box.createVerticalStrut(12));
        boxInfo.add(boxMatKhau);
        boxInfo.add(Box.createVerticalStrut(12));
        boxInfo.add(boxMaNV);
        boxInfo.add(Box.createVerticalStrut(12));
        boxInfo.add(boxTenNV);
        boxInfo.add(Box.createVerticalStrut(12));
        boxInfo.add(boxTrangThai);

        boxMargin.add(Box.createHorizontalStrut(30));
        boxMargin.add(boxInfo);
        boxMargin.add(Box.createHorizontalStrut(30));

        // Nút chức năng
        Border sizeBtn = BorderFactory.createEmptyBorder(6, 25, 6, 25);
        Border border = BorderFactory.createLineBorder(new Color(96, 123, 139));

        Box boxSouth = Box.createHorizontalBox();
        boxSouth.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        btnDangXuat = new JButton("Đăng xuất");
        btnDangXuat.setFocusPainted(false);
        btnDangXuat.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnDangXuat.setBorder(BorderFactory.createCompoundBorder(border, sizeBtn));

        btnThoat = new JButton("Thoát");
        btnThoat.setFocusPainted(false);
        btnThoat.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnThoat.setBorder(BorderFactory.createCompoundBorder(border, sizeBtn));

        boxSouth.add(Box.createGlue());
        boxSouth.add(btnDangXuat);
        boxSouth.add(Box.createHorizontalStrut(30));
        boxSouth.add(btnThoat);
        boxSouth.add(Box.createGlue());

        add(pnlNorth, BorderLayout.NORTH);
        add(boxMargin, BorderLayout.CENTER);
        add(boxSouth, BorderLayout.SOUTH);

        btnDangXuat.addActionListener(this);
        btnThoat.addActionListener(this);
    }

    private void setupReadOnlyField(JTextField tf) {
        tf.setEditable(false);
        tf.setFocusable(false);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object o = e.getSource();
        if (o.equals(chkHienMK)) {
            if (chkHienMK.isSelected()) {
                pfMatKhau.setEchoChar((char) 0); // hien mat khau
            } else {
                pfMatKhau.setEchoChar('•'); // an thanh dau cham
            }
        } else if (o.equals(btnDangXuat)) {
            dispose(); // dong dialog
            main.dangXuat();
        } else if (o.equals(btnThoat)) {
            dispose();
        }
    }
}