package gui;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import common.DinhDang;
import dao.ChiTietHoaDonDAO;
import entity.ChiTietHoaDon;
import entity.HoaDon;
import dao.HoaDonDAO;
import java.net.URL;
import java.net.HttpURLConnection;
import java.net.URLEncoder;
import java.io.InputStream;
import java.io.StringReader;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.SwingWorker;
import org.apache.batik.transcoder.TranscoderInput;
import org.apache.batik.transcoder.TranscoderOutput;
import org.apache.batik.transcoder.image.PNGTranscoder;
public class ThanhToanGUI extends JDialog implements ActionListener {
    private JTextField txtTienKhachDua, txtTienThua;
    private JLabel lblTamTinh, lblGiamGia, lblTongTien;
    private JRadioButton radTienMat, radChuyenKhoan;
    private JPanel pnlNoiDungPhuongThuc;
    private CardLayout cardLayout;
    private JButton btnXacNhan;
    private DefaultTableModel tableModel;
    private double tongTien;
    private boolean laHoaDonBanHang;
    private String maHD;
    private HoaDonDAO hoaDonDAO = new HoaDonDAO();
    private JLabel lblQR;
    private JPanel pnlThanhToan;
    private boolean dangTaoQR = false;
    private boolean dongOwner;
    private boolean daThanhToan = false;
    public ThanhToanGUI(Window owner, String maHD) {
        this(owner, maHD, true);   
    }

    public ThanhToanGUI(Window owner, String maHD, boolean dongOwner) {
        super(owner, "Xác nhận thanh toán", Dialog.ModalityType.APPLICATION_MODAL);
        this.maHD = maHD;
        this.dongOwner = dongOwner;
        this.laHoaDonBanHang = maHD.startsWith("HDBH");
        setSize(950, 650);
        setLocationRelativeTo(owner);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);
        khoiTaoGiaoDien();
        taiDuLieu(maHD);
    }

    public boolean isDaThanhToan() {
        return daThanhToan;
    }
    // Ham khoi tao giao dien
    private void khoiTaoGiaoDien() {
        JPanel pnlChinh = new JPanel(new BorderLayout(10, 10));
        pnlChinh.setBackground(Color.WHITE);
        pnlChinh.setBorder(BorderFactory.createEmptyBorder(12, 15, 10, 15));
        JLabel lblTieuDe = new JLabel("Xác nhận thanh toán");
        lblTieuDe.setFont(new Font("Arial", Font.BOLD, 14));
        pnlChinh.add(lblTieuDe, BorderLayout.NORTH);
        // Bang chi tiet hoa don
        String[] col;
        if (laHoaDonBanHang) {
            col = new String[]{
                "STT", "Sản phẩm", "SL", "Đơn giá", "Thành tiền"
            };
        } else {
            col = new String[]{
                "STT", "Dịch vụ", "Tên thú cưng",
                "Giá tiêu chuẩn", "Phụ phí", "Thành tiền"
            };
        }
        tableModel = new DefaultTableModel(col, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(tableModel);
        table.setRowHeight(28);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        table.getTableHeader().setReorderingAllowed(false);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        JScrollPane scroll = new JScrollPane(
            table,
            JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
            JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
        );
        JPanel pnlBang = new JPanel(new BorderLayout(0, 7));
        pnlBang.setBackground(Color.WHITE);
        pnlBang.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(185, 185, 185)),
            BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));

        JLabel lblDanhSach = new JLabel(
            laHoaDonBanHang ? "Danh sách sản phẩm" : "Danh sách dịch vụ"
        );
        lblDanhSach.setFont(new Font("Arial", Font.BOLD, 13));

        pnlBang.add(lblDanhSach, BorderLayout.NORTH);
        pnlBang.add(scroll, BorderLayout.CENTER);
        // Tong tien
        JPanel pnlTongTien = new JPanel(new GridLayout(0, 1, 3, 8));
        pnlTongTien.setBackground(Color.WHITE);
        pnlTongTien.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(185, 185, 185)),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        JLabel lblTieuDeTong = new JLabel("Tổng tiền");
        lblTieuDeTong.setFont(new Font("Arial", Font.BOLD, 15));
        lblTamTinh = new JLabel("0");
        lblGiamGia = new JLabel("0");
        lblTongTien = new JLabel("0");
        pnlTongTien.add(lblTieuDeTong);
        // Tam tinh
        JPanel pnlTamTinh = new JPanel(new BorderLayout());
        pnlTamTinh.setBackground(Color.WHITE);
        JLabel lblTenTamTinh = new JLabel("Tạm tính:");
        lblTenTamTinh.setFont(new Font("Arial", Font.PLAIN, 12));
        lblTamTinh.setFont(new Font("Arial", Font.PLAIN, 12));
        pnlTamTinh.add(lblTenTamTinh, BorderLayout.WEST);
        pnlTamTinh.add(lblTamTinh, BorderLayout.EAST);
        pnlTongTien.add(pnlTamTinh);
        // Giam gia
        JPanel pnlGiamGia = new JPanel(new BorderLayout());
        pnlGiamGia.setBackground(Color.WHITE);
        JLabel lblTenGiamGia = new JLabel("Giảm giá:");
        lblTenGiamGia.setFont(new Font("Arial", Font.PLAIN, 12));
        lblGiamGia.setFont(new Font("Arial", Font.PLAIN, 12));
        pnlGiamGia.add(lblTenGiamGia, BorderLayout.WEST);
        pnlGiamGia.add(lblGiamGia, BorderLayout.EAST);
        pnlTongTien.add(pnlGiamGia);
        // Tong tien can thanh toan
        JPanel pnlTong = new JPanel(new BorderLayout(10, 0));
        pnlTong.setBackground(new Color(225, 225, 225));
        pnlTong.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JLabel lblNhanTong = new JLabel("Tổng thanh toán");
        lblNhanTong.setFont(new Font("Arial", Font.BOLD, 15));
        lblTongTien.setFont(new Font("Arial", Font.BOLD, 15));
        lblTongTien.setHorizontalAlignment(SwingConstants.RIGHT);
        pnlTong.add(lblNhanTong, BorderLayout.WEST);
        pnlTong.add(lblTongTien, BorderLayout.EAST);
        pnlTongTien.add(pnlTong);
        JPanel pnlThongTin = new JPanel(new BorderLayout(10, 0));
        pnlThongTin.setBackground(Color.WHITE);
        pnlTongTien.setPreferredSize(new Dimension(230, 0));
        pnlThongTin.add(pnlBang, BorderLayout.CENTER);
        pnlThongTin.add(pnlTongTien, BorderLayout.EAST);
        // Phuong thuc thanh toan
        pnlThanhToan = new JPanel(new BorderLayout(0, 10));
        pnlThanhToan.setBackground(Color.WHITE);
        pnlThanhToan.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(185, 185, 185)),
            BorderFactory.createEmptyBorder(10, 25, 10, 25)
        ));
        JLabel lblPhuongThuc = new JLabel("Phương thức thanh toán");
        lblPhuongThuc.setFont(new Font("Arial", Font.BOLD, 14));
        radTienMat = new JRadioButton("Tiền mặt", true);
        radChuyenKhoan = new JRadioButton("Chuyển khoản/QR");
        radTienMat.setFont(new Font("Arial", Font.BOLD, 13));
        radChuyenKhoan.setFont(new Font("Arial", Font.BOLD, 13));
        radTienMat.setBackground(Color.WHITE);
        radChuyenKhoan.setBackground(Color.WHITE);
        radTienMat.setFocusPainted(false);
        radChuyenKhoan.setFocusPainted(false);
        ButtonGroup group = new ButtonGroup();
        group.add(radTienMat);
        group.add(radChuyenKhoan);
        JPanel pnlLuaChon = new JPanel(new GridLayout(1, 2, 35, 0));
        pnlLuaChon.setBackground(Color.WHITE);
        pnlLuaChon.add(radTienMat);
        pnlLuaChon.add(radChuyenKhoan);
        // Noi dung thanh toan
        cardLayout = new CardLayout();
        pnlNoiDungPhuongThuc = new JPanel(cardLayout);
        pnlNoiDungPhuongThuc.setBackground(Color.WHITE);
        JPanel pnlHaiO = new JPanel(new GridLayout(1, 2, 30, 0));
        pnlHaiO.setBackground(Color.WHITE);

        txtTienKhachDua = new JTextField();
        txtTienKhachDua.setFont(new Font("Arial", Font.BOLD, 16));
        txtTienKhachDua.setHorizontalAlignment(SwingConstants.RIGHT);
        txtTienKhachDua.setPreferredSize(new Dimension(0, 34));

        txtTienThua = new JTextField("0");
        txtTienThua.setFont(new Font("Arial", Font.BOLD, 16));
        txtTienThua.setHorizontalAlignment(SwingConstants.RIGHT);
        txtTienThua.setEditable(false);
        txtTienThua.setBackground(new Color(220, 220, 220));
        txtTienThua.setPreferredSize(new Dimension(0, 34));

        // O tien nhan
        JPanel pnlTienNhan = new JPanel(new BorderLayout(0, 5));
        pnlTienNhan.setBackground(Color.WHITE);
        JLabel lblTienNhan = new JLabel("Tiền nhận");
        lblTienNhan.setFont(new Font("Arial", Font.BOLD, 13));
        pnlTienNhan.add(lblTienNhan, BorderLayout.NORTH);
        pnlTienNhan.add(txtTienKhachDua, BorderLayout.CENTER);

        // O tien thua
        JPanel pnlTienThua = new JPanel(new BorderLayout(0, 5));
        pnlTienThua.setBackground(Color.WHITE);
        JLabel lblTienThua = new JLabel("Tiền thừa");
        lblTienThua.setFont(new Font("Arial", Font.BOLD, 13));
        pnlTienThua.add(lblTienThua, BorderLayout.NORTH);
        pnlTienThua.add(txtTienThua, BorderLayout.CENTER);

        pnlHaiO.add(pnlTienNhan);
        pnlHaiO.add(pnlTienThua);

        // Hang nut menh gia tien
        JPanel pnlMenhGia = new JPanel(new GridLayout(1, 0, 6, 0));
        pnlMenhGia.setBackground(Color.WHITE);
        pnlMenhGia.setPreferredSize(new Dimension(0, 34));

        long[] menhGia = {
            10000, 20000, 50000, 100000, 200000, 500000
        };

        for (long mg : menhGia) {
            String nhan = String.format("%,d", mg).replace(',', '.');
            JButton btnMenhGia = new JButton(nhan);
            btnMenhGia.setFont(new Font("Arial", Font.BOLD, 12));
            btnMenhGia.setFocusPainted(false);
            btnMenhGia.addActionListener(e -> congTienNhan(mg));
            pnlMenhGia.add(btnMenhGia);
        }

        JButton btnXoa = new JButton("Xóa");
        btnXoa.setFont(new Font("Arial", Font.BOLD, 12));
        btnXoa.setBackground(new Color(220, 80, 80));
        btnXoa.setForeground(Color.WHITE);
        btnXoa.setFocusPainted(false);
        btnXoa.setBorderPainted(false);
        btnXoa.addActionListener(e -> txtTienKhachDua.setText(""));
        pnlMenhGia.add(btnXoa);

        JPanel pnlTienMat = new JPanel(new BorderLayout());
        pnlTienMat.setBackground(Color.WHITE);
        JPanel pnlNhapTien = new JPanel(new BorderLayout(0, 20));
        pnlNhapTien.setBackground(Color.WHITE);
        pnlNhapTien.add(pnlHaiO, BorderLayout.NORTH);
        pnlNhapTien.add(pnlMenhGia, BorderLayout.SOUTH); 
        pnlTienMat.add(pnlNhapTien, BorderLayout.NORTH);
        JPanel pnlChuyenKhoan = new JPanel(new BorderLayout());
        pnlChuyenKhoan.setBackground(Color.WHITE);
        lblQR = new JLabel("", SwingConstants.CENTER);
        pnlChuyenKhoan.add(lblQR, BorderLayout.CENTER);
        pnlNoiDungPhuongThuc.add(pnlTienMat, "TIEN_MAT");
        pnlNoiDungPhuongThuc.add(pnlChuyenKhoan, "CHUYEN_KHOAN");
        JPanel pnlLuaChonNoiDung = new JPanel(new BorderLayout(0, 10));
        pnlLuaChonNoiDung.setBackground(Color.WHITE);
        pnlLuaChonNoiDung.add(pnlLuaChon, BorderLayout.NORTH);
        pnlLuaChonNoiDung.add(pnlNoiDungPhuongThuc, BorderLayout.CENTER);
        pnlThanhToan.add(lblPhuongThuc, BorderLayout.NORTH);
        pnlThanhToan.add(pnlLuaChonNoiDung, BorderLayout.CENTER);
        pnlThanhToan.setPreferredSize(new Dimension(700, 280));
        JPanel pnlTrungTam = new JPanel(new BorderLayout(0, 10));
        pnlTrungTam.setBackground(Color.WHITE);
        pnlTrungTam.add(pnlThongTin, BorderLayout.CENTER);
        pnlTrungTam.add(pnlThanhToan, BorderLayout.SOUTH);
        pnlChinh.add(pnlTrungTam, BorderLayout.CENTER);
        // Nut xac nhan thanh toan
        btnXacNhan = new JButton("Xác nhận thanh toán");
        btnXacNhan.setFont(new Font("Arial", Font.BOLD, 12));
        btnXacNhan.setPreferredSize(new Dimension(180, 32));
        btnXacNhan.setBackground(new Color(46, 190, 95));
        btnXacNhan.setForeground(Color.WHITE);
        btnXacNhan.setFocusPainted(false);
        btnXacNhan.setBorderPainted(false);
        JPanel pnlNut = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        pnlNut.setBackground(Color.WHITE);
        pnlNut.add(btnXacNhan);
        pnlChinh.add(pnlNut, BorderLayout.SOUTH);
        setContentPane(pnlChinh);
        // Gan su kien
        radTienMat.addActionListener(this);
        radChuyenKhoan.addActionListener(this);
        txtTienKhachDua.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                tinhTienThua();
            }
            @Override
            public void removeUpdate(DocumentEvent e) {
                tinhTienThua();
            }
            @Override
            public void changedUpdate(DocumentEvent e) {
                tinhTienThua();
            }
        });
        btnXacNhan.addActionListener(this);
    }
    private Insets Insets(int i, int j, int k, int l) {
		// TODO Auto-generated method stub
		return null;
	}
	// Tai du lieu cua hoa don
    private void taiDuLieu(String maHD) {
        try {
            ChiTietHoaDonDAO dao = new ChiTietHoaDonDAO();
            HoaDon hd = dao.timHoaDonTheoMa(maHD);
            if (hd == null) {
                JOptionPane.showMessageDialog(this,
                    "Không tìm thấy hóa đơn: " + maHD);
                dispose();
                return;
            }
            ArrayList<ChiTietHoaDon> danhSach =
                    dao.layDanhSachChiTietHoaDon(maHD);
            double tamTinh = 0;
            int stt = 1;
            for (ChiTietHoaDon ct : danhSach) {
                if (laHoaDonBanHang) {
                    if (ct.getSanPham() == null) {
                        continue;
                    }
                    tableModel.addRow(new Object[]{
                        stt++,
                        ct.getSanPham().getTenSP(),
                        ct.getSoLuong(),
                        DinhDang.TIEN.format(ct.getDonGia()),
                        DinhDang.TIEN.format(ct.getThanhTien())
                    });
                } else {
                    if (ct.getDichVu() == null) {
                        continue;
                    }
                    String tenThuCung = ct.getThuCung() == null
                            ? "Chưa có dữ liệu"
                            : ct.getThuCung().getTenThuCung();
                    double giaTieuChuan =
                            ct.getDichVu().getGiaTieuChuan();
                    double phuPhi = Math.max(
                        0, ct.getDonGia() - giaTieuChuan
                    );
                    tableModel.addRow(new Object[]{
                        stt++,
                        ct.getDichVu().getTenDV(),
                        tenThuCung,
                        DinhDang.TIEN.format(giaTieuChuan),
                        DinhDang.TIEN.format(phuPhi),
                        DinhDang.TIEN.format(ct.getThanhTien())
                    });
                }
                tamTinh += ct.getThanhTien();
            }
            // Hien thi thong tin thanh toan
            tongTien = hd.getTongTien();
            lblTamTinh.setText(DinhDang.TIEN.format(tamTinh));
            lblGiamGia.setText(DinhDang.TIEN.format(hd.getGiamGia()));
            lblTongTien.setText(DinhDang.TIEN.format(tongTien));
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Lỗi tải dữ liệu hóa đơn: " + e.getMessage());
            dispose();
        }
    }
    // Ham doi phuong thuc thanh toan
    private void doiPhuongThuc() {
        if (radTienMat.isSelected()) {
        	pnlThanhToan.setPreferredSize(new Dimension(700, 280));
            cardLayout.show(pnlNoiDungPhuongThuc, "TIEN_MAT");
            btnXacNhan.setEnabled(true);
        } else {
        	pnlThanhToan.setPreferredSize(new Dimension(700, 350));
            cardLayout.show(pnlNoiDungPhuongThuc, "CHUYEN_KHOAN");
            btnXacNhan.setEnabled(lblQR.getIcon() != null);
            taoMaQR();
        }
        revalidate();
        setLocationRelativeTo(getOwner());
    }
  // Ham tao ma QR thanh toan 
    private void taoMaQR() {
        if (lblQR.getIcon() != null || dangTaoQR) {
            return;
        }
        if (tongTien <= 0) {
            lblQR.setText("Số tiền không hợp lệ!");
            return;
        }
        dangTaoQR = true;
        lblQR.setText("Đang tạo mã QR...");
        new SwingWorker<ImageIcon, Void>() {
            @Override
            protected ImageIcon doInBackground() throws Exception {
                String url = "https://img.vietqr.io/image/"
                        + "MB-8423012006-compact2.png"
                        + "?amount=" + (long) Math.ceil(tongTien)
                        + "&addInfo=" + URLEncoder.encode(
                            "Thanh toan " + maHD, "UTF-8")
                        + "&accountName=LE+HOAI+NAM";
                HttpURLConnection conn =
                    (HttpURLConnection) new URL(url).openConnection();
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);
                try (InputStream in = conn.getInputStream()) {
                    // Neu VietQR tra ve anh PNG
                    if (!conn.getContentType().contains("svg")) {
                        return new ImageIcon(ImageIO.read(in));
                    }
                    // Doc va chuan hoa SVG
                    String svg = new String(
                        in.readAllBytes(), StandardCharsets.UTF_8);
                    svg = svg.replaceAll("\\s+href\\s*=", " xlink:href=");
                    if (!svg.contains("xmlns:xlink=")) {
                        svg = svg.replaceFirst("<svg\\b",
                            "<svg xmlns:xlink=\"http://www.w3.org/1999/xlink\"");
                    }
                    // Chuyen SVG thanh PNG
                    PNGTranscoder batik = new PNGTranscoder();
                    batik.addTranscodingHint(PNGTranscoder.KEY_WIDTH, 240f);
                    ByteArrayOutputStream out = new ByteArrayOutputStream();
                    batik.transcode(
                        new TranscoderInput(new StringReader(svg)),
                        new TranscoderOutput(out)
                    );
                    return new ImageIcon(out.toByteArray());
                } finally {
                    conn.disconnect();
                }
            }

            @Override
            protected void done() {
                dangTaoQR = false;
                try {
                    lblQR.setIcon(get());
                    lblQR.setText("");
                } catch (Exception e) {
                    e.printStackTrace();
                    lblQR.setText("Lỗi tạo mã QR!");
                }

                btnXacNhan.setEnabled(
                    radTienMat.isSelected() || lblQR.getIcon() != null);
            }
        }.execute();
    }
    // Ham tinh tien thua
    private void tinhTienThua() {
        try {
            String text = txtTienKhachDua.getText().trim();
            if (text.isEmpty()) {
                txtTienThua.setText("0");
                return;
            }
            long tienKhachDua = Long.parseLong(text);
            long tienThua = tienKhachDua - (long) Math.ceil(tongTien);
            if (tienThua >= 0) {
                txtTienThua.setText(DinhDang.TIEN.format(tienThua));
            } else {
                txtTienThua.setText(
                    "Thiếu " + DinhDang.TIEN.format(-tienThua)
                );
            }
        } catch (NumberFormatException e) {
            txtTienThua.setText("0");
        }
    }
    // Xac nhan thanh toan
    private void xacNhanThanhToan() {
        if (radTienMat.isSelected()) {
            try {
                String text = txtTienKhachDua.getText().trim();
                if (text.isEmpty()) {
                    JOptionPane.showMessageDialog(this,
                        "Vui lòng nhập số tiền khách đưa.");
                    txtTienKhachDua.requestFocus();
                    return;
                }
                long tienKhachDua = Long.parseLong(text);
                if (tienKhachDua < Math.ceil(tongTien)) {
                    JOptionPane.showMessageDialog(this,
                        "Số tiền khách đưa chưa đủ!");
                    return;
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                    "Số tiền không hợp lệ. Chỉ nhập chữ số.");
                return;
            }
        }
        // Cap nhat trang thai thanh toan
        String phuongThuc = radTienMat.isSelected()
                ? "TIEN_MAT"
                : "CHUYEN_KHOAN";

        boolean thanhCong = hoaDonDAO.capNhatTrangThaiThanhToan(maHD, phuongThuc);
        if (thanhCong) {
        	daThanhToan = true;
            JOptionPane.showMessageDialog(this, "Thanh toán thành công!");
            // Lay cua so man chi tiet hoa don de thanh toan thanh cong se dong luon man thanh toan va man cthd
            Window owner = getOwner();
            // Dong man thanh toan
            dispose();
            // Dong man chi tiet hoa don
            if (dongOwner && owner != null) {   // chỉ đóng owner khi được yêu cầu
                owner.dispose();
            }

        } else {
            JOptionPane.showMessageDialog(this, "Cập nhật thanh toán thất bại!");
        }
    }
 
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == radTienMat || e.getSource() == radChuyenKhoan) {
            doiPhuongThuc();
        }
        if (e.getSource() == btnXacNhan) {
            xacNhanThanhToan();
        }
    }
    private void congTienNhan(long soTien) {
        long hienTai = 0;
        try {
            String text = txtTienKhachDua.getText().trim();
            if (!text.isEmpty()) {
                hienTai = Long.parseLong(text);
            }
        } catch (NumberFormatException ex) {
            hienTai = 0;
        }
        txtTienKhachDua.setText(String.valueOf(hienTai + soTien));
    }
}
