package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Window;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import dao.KhachHangDAO;

public class LichSuGiaoDichDialogGUI extends JDialog {
    private DefaultTableModel modelHD, modelCT;
    private JTable tblHD, tblCT;
    private KhachHangDAO kh_dao;
    private DecimalFormat df = new DecimalFormat("#,### đ");
    private SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");

    public LichSuGiaoDichDialogGUI(Window parent, String maKH, String tenKH, String sdt, KhachHangDAO kh_dao) {
        super(parent, "Lịch sử giao dịch - " + tenKH, ModalityType.APPLICATION_MODAL);
        this.kh_dao = kh_dao;

        setSize(900, 600);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        // header
        JLabel lblThongTin = new JLabel();
        lblThongTin.setFont(new Font("Arial", Font.BOLD, 14));
        lblThongTin.setForeground(new Color(232, 116, 59));
        lblThongTin.setBorder(BorderFactory.createEmptyBorder(10, 15, 5, 15));
        add(lblThongTin, BorderLayout.NORTH);

        // danh sach hoa don
        String[] colHD = {"Mã HĐ", "Ngày lập", "Nhân viên", "PTTT", "Giảm giá", "Tổng tiền", "Trạng thái"};
        modelHD = new DefaultTableModel(colHD, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblHD = new JTable(modelHD);
        JScrollPane spHD = new JScrollPane(tblHD);
        spHD.setBorder(BorderFactory.createTitledBorder("Danh sách hóa đơn"));

        // chi tiet hoa don
        String[] colCT = {"Sản phẩm / Dịch vụ", "Loại", "Thú cưng", "Số lượng", "Đơn giá", "Thành tiền"};
        modelCT = new DefaultTableModel(colCT, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblCT = new JTable(modelCT);
        JScrollPane spCT = new JScrollPane(tblCT);
        spCT.setBorder(BorderFactory.createTitledBorder("Chi tiết hóa đơn đang chọn"));

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, spHD, spCT);
        splitPane.setDividerLocation(260);
        add(splitPane, BorderLayout.CENTER);

        // nap danh sach hoa don
        ArrayList<Object[]> dsHD = kh_dao.getLichSuHoaDonTheoKH(maKH);
        double tongChiTieu = 0;
        for (Object[] row : dsHD) {
            double tongTien = (double) row[5];
            tongChiTieu += tongTien;
            modelHD.addRow(new Object[] {
                row[0],
                row[1] != null ? sdf.format(row[1]) : "",
                row[2],
                row[3],
                df.format((double) row[4]),
                df.format(tongTien),
                row[6]
            });
        }
        lblThongTin.setText(String.format(
            "Khách hàng: %s (%s)  |  SĐT: %s  |  Tổng đơn: %d  |  Tổng chi tiêu: %s",
            tenKH, maKH, sdt, dsHD.size(), df.format(tongChiTieu)
        ));

        // su kien click chuot
        tblHD.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblHD.getSelectedRow() >= 0) {
                String maHD = modelHD.getValueAt(tblHD.getSelectedRow(), 0).toString();
                loadChiTiet(maHD);
            }
        });

        // tu dong chon hoa don moi nhat
        if (modelHD.getRowCount() > 0) {
            tblHD.setRowSelectionInterval(0, 0);
        }
    }

    private void loadChiTiet(String maHD) {
        modelCT.setRowCount(0);
        for (Object[] row : kh_dao.getChiTietHoaDon(maHD)) {
            modelCT.addRow(new Object[] {
                row[0],
                row[1],
                row[2],
                row[3],
                df.format((double) row[4]),
                df.format((double) row[5])
            });
        }
    }
}