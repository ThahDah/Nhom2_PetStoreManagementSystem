package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.border.TitledBorder;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
import org.jfree.data.category.DefaultCategoryDataset;

import com.formdev.flatlaf.ui.FlatLineBorder;
import dao.ThongKeTheoTuanDAO;

@SuppressWarnings("serial")
public class PanelThongKeTuanGUI extends JPanel {
    
    // --- khai bao bien phan 1: tong quan
    private JLabel tq_DoanhThu, tq_ChiPhi, tq_LoiNhuan, tq_KhachHang, tq_HoaDon;
    private ChartPanel chartLineTongQuan;
    private JTextArea txtDeXuatTongQuan;
    
    // --- khai bao bien phan 2: san pham
    private JLabel sp_DoanhThu, sp_ChiPhi, sp_LoiNhuan, sp_KhachHang, sp_HoaDon, sp_SanPham;
    private ChartPanel chartLineSanPham;
    private JTextArea txtDeXuatSanPham;

    // --- khai bao bien phan 3: dich vu
    private JLabel dv_DoanhThu, dv_KhachHang, dv_HoaDon, dv_DichVu;
    private ChartPanel chartBarDichVu; 
    private JTextArea txtDeXuatDichVu;
    
    private ThongKeTheoTuanDAO tkDao;
    private static final Color COLOR_DOANH_THU = new Color(0, 100, 255);    // xanh duong
    private static final Color COLOR_CHI_PHI   = new Color(255, 140, 0);  // cam
    private static final Color COLOR_LOI_NHUAN = new Color(0, 150, 0); 	//xanh la
    
    public PanelThongKeTuanGUI() {
        tkDao = new ThongKeTheoTuanDAO(); 
        setLayout(new BorderLayout(0, 10));
        setBackground(Color.WHITE);

        // --- Phan tieu de
        JLabel lblHeader = new JLabel("Thống kê Kinh Doanh: Tuần này", JLabel.CENTER);
        lblHeader.setFont(new Font("Arial", Font.BOLD, 22));
        lblHeader.setOpaque(true);
        lblHeader.setBackground(new Color(189, 215, 238));
        lblHeader.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        add(lblHeader, BorderLayout.NORTH);

        // =========================================================
        // CONTAINER CHINH CHUA MOI NOI DUNG TRONG THANH CUON
        // =========================================================
        JPanel pnlMainContent = new JPanel();
        pnlMainContent.setLayout(new BoxLayout(pnlMainContent, BoxLayout.Y_AXIS));
        pnlMainContent.setBackground(Color.WHITE);
        pnlMainContent.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        Color mauKH = new Color(100, 0, 100);
        Color mauKhac = new Color(50, 50, 50);
        // --- 1. KHOI TAO VA THEM SECTION TONG QUAN
        initTongQuanComponents();
        JPanel pnlSectionTongQuan = createThongKeSection(
            "1. THỐNG KÊ TỔNG QUAN", 
            new JLabel[]{tq_DoanhThu, tq_ChiPhi, tq_LoiNhuan, tq_KhachHang, tq_HoaDon}, 
            new String[]{"Tổng doanh thu", "Tổng chi phí", "Lợi nhuận", "Khách hàng", "Tổng hóa đơn"}, 
            new Color[]{COLOR_DOANH_THU, COLOR_CHI_PHI, COLOR_LOI_NHUAN, mauKH, mauKhac},
            chartLineTongQuan, txtDeXuatTongQuan
        );

        // --- 2. KHOI TAO VA THEM SECTION SAN PHAM
        initSanPhamComponents();
        JPanel pnlSectionSanPham = createThongKeSection(
            "2. THỐNG KÊ HOẠT ĐỘNG BÁN SẢN PHẨM", 
            new JLabel[]{sp_DoanhThu, sp_ChiPhi, sp_LoiNhuan, sp_KhachHang, sp_HoaDon, sp_SanPham}, 
            new String[]{"Doanh thu SP", "Chi phí SP", "Lợi nhuận SP", "KH mua SP", "Hóa đơn SP", "Số SP bán ra"}, 
            new Color[]{COLOR_DOANH_THU, COLOR_CHI_PHI, COLOR_LOI_NHUAN, mauKH, mauKhac, mauKhac},
            chartLineSanPham, txtDeXuatSanPham 
        );

        // --- 3. KHOI TAO VA THEM SECTION DICH VU
        initDichVuComponents();
        JPanel pnlSectionDichVu = createThongKeSection(
            "3. THỐNG KÊ HOẠT ĐỘNG DỊCH VỤ", 
            new JLabel[]{dv_DoanhThu, dv_KhachHang, dv_HoaDon, dv_DichVu}, // Truyền 4 Label
            new String[]{"Doanh thu DV", "KH dùng DV", "Hóa đơn DV", "Số lượt DV"}, // Truyền 4 Title
            new Color[]{COLOR_DOANH_THU, mauKH, mauKhac, mauKhac},
            chartBarDichVu, txtDeXuatDichVu 
        );

        // Them 3 section vao man hinh chinh
        pnlMainContent.add(pnlSectionTongQuan);
        pnlMainContent.add(Box.createVerticalStrut(20)); // Khoang giua phan 1 va 2
        pnlMainContent.add(pnlSectionSanPham);
        pnlMainContent.add(Box.createVerticalStrut(20));
        pnlMainContent.add(pnlSectionDichVu);

        // Boc man hinh chinh trong thanh cuon
        JScrollPane mainScrollPane = new JScrollPane(pnlMainContent);
        mainScrollPane.getVerticalScrollBar().setUnitIncrement(16);
        mainScrollPane.setBorder(null);
        add(mainScrollPane, BorderLayout.CENTER);
    }

    // ====================================================================
    // HAM TAO MOT KHOI (SECTION) CHUAN DE DUNG CHUNG CHO 3 PHAN
    // ====================================================================
    private JPanel createThongKeSection(String titleStr, JLabel[] kpis, String[] kpiTitles, Color[] titleColors, ChartPanel chart, JTextArea txtDeXuat) {
        JPanel pnlSection = new JPanel();
        pnlSection.setLayout(new BoxLayout(pnlSection, BoxLayout.Y_AXIS));
        pnlSection.setBackground(Color.WHITE);
        
        // Vien va tieu de cho tung SECTION
        pnlSection.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(150, 150, 150), 1), titleStr,
            TitledBorder.LEFT, TitledBorder.TOP, new Font("Arial", Font.BOLD, 18), new Color(0, 102, 204)
        ));

        // --- Khoi KPI Card
        int soCot = kpis.length;
        JPanel pnlCards = new JPanel(new GridLayout(1, soCot, 15, 15));
        pnlCards.setBackground(Color.WHITE);
        pnlCards.setPreferredSize(new Dimension(0, 90));
        pnlCards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        
        Color nenChanh = new Color(239, 227, 202);
        Color[] colors = {
            COLOR_DOANH_THU,
            COLOR_CHI_PHI,      
            COLOR_LOI_NHUAN,   
            new Color(100, 0, 100),
            new Color(50, 50, 50),    
            new Color(50, 50, 50)      
        };
        
        for (int i = 0; i < soCot; i++) {
            pnlCards.add(createCard(kpiTitles[i], kpis[i], titleColors[i], nenChanh));
        }

        // --- KHOI BIEU DO VA DE XUAT
        JPanel pnlMiddle = new JPanel(new BorderLayout(15, 0));
        pnlMiddle.setBackground(Color.WHITE);
        
        JPanel pnlDeXuat = new JPanel(new BorderLayout());
        pnlDeXuat.setBorder(BorderFactory.createTitledBorder("Nhận xét và Đề xuất"));
        pnlDeXuat.setBackground(Color.WHITE);
        
        JScrollPane scrollDeXuat = new JScrollPane(txtDeXuat);
        boGocComponent(scrollDeXuat, 15);
        pnlDeXuat.add(scrollDeXuat);

        // Neu co bieu do: Trai bieu do - Phai de xuat
        if (chart != null) {
            pnlMiddle.setPreferredSize(new Dimension(0, 350));
            pnlMiddle.setMaximumSize(new Dimension(Integer.MAX_VALUE, 350));
            
            pnlMiddle.add(chart, BorderLayout.CENTER);
            pnlDeXuat.setPreferredSize(new Dimension(350, 0)); 
            pnlMiddle.add(pnlDeXuat, BorderLayout.EAST);
        } 
        // Neu khong co bieu do: gian toan bo theo chieu ngang
        else {
            pnlMiddle.setPreferredSize(new Dimension(0, 120)); 
            pnlMiddle.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
            pnlMiddle.add(pnlDeXuat, BorderLayout.CENTER);
        }

        // Ghep cac thanh phan vao SECTION
        pnlSection.add(Box.createVerticalStrut(10));
        pnlSection.add(pnlCards);
        pnlSection.add(Box.createVerticalStrut(15));
        pnlSection.add(pnlMiddle);
        pnlSection.add(Box.createVerticalStrut(10));

        return pnlSection;
    }

    // ====================================================================
    // CAC HAM KHOI TAO BIEN CHO TUNG PHAN
    // ====================================================================
    private void initTongQuanComponents() {
        tq_DoanhThu = createLabelValue(); 
        tq_ChiPhi = createLabelValue();
        tq_LoiNhuan = createLabelValue(); 
        tq_KhachHang = createLabelValue();
        tq_HoaDon = createLabelValue(); 
        chartLineTongQuan = createLineChartPanel("Xu hướng Doanh thu, Chi phí, Lợi nhuận (Tổng)");
        txtDeXuatTongQuan = createTextArea();
    }

    private void initSanPhamComponents() {
        sp_DoanhThu = createLabelValue(); 
        sp_ChiPhi = createLabelValue();
        sp_LoiNhuan = createLabelValue(); 
        sp_KhachHang = createLabelValue();
        sp_HoaDon = createLabelValue(); 
        sp_SanPham = createLabelValue();
        chartLineSanPham = createLineChartPanel("Xu hướng Doanh thu, Chi phí, Lợi nhuận (Sản Phẩm)");
        txtDeXuatSanPham = createTextArea();
    }

    private void initDichVuComponents() {
        dv_DoanhThu = createLabelValue(); 
        dv_KhachHang = createLabelValue(); 
        dv_HoaDon = createLabelValue(); 
        dv_DichVu = createLabelValue();
        
        chartBarDichVu = createBarChartPanel("Top 5 Dịch Vụ Có Doanh Thu Cao Nhất");
        txtDeXuatDichVu = createTextArea();
    }

    // ====================================================================
    // CAC HAM TAO UI, can chinh cac thanh phan
    // ====================================================================
    private JLabel createLabelValue() {
        JLabel lbl = new JLabel("0", JLabel.CENTER);
        lbl.setFont(new Font("Arial", Font.BOLD, 18));
        return lbl;
    }

    private JTextArea createTextArea() {
        JTextArea txt = new JTextArea("Đang tải dữ liệu...");
        txt.setEditable(false);
        txt.setLineWrap(true); 
        txt.setWrapStyleWord(true);
        txt.setFont(new Font("Arial", Font.ITALIC, 14));
        return txt;
    }

    private JPanel createCard(String title, JLabel lblValue, Color titleColor, Color bgColor) {
        JPanel p = new JPanel(new GridLayout(2, 1));
        p.setBackground(bgColor);
        boGocComponent(p, 15);
        p.setBorder(new FlatLineBorder(new Insets(5, 5, 5, 5), new Color(200, 200, 200), 1, 15));
        
        JLabel lblT = new JLabel(title, JLabel.CENTER);
        lblT.setForeground(titleColor); 
        lblT.setFont(new Font("Arial", Font.BOLD, 14));
        
        p.add(lblT);
        p.add(lblValue); 
        return p;
    }

    private void boGocComponent(JComponent comp, int doCong) {
        comp.setBorder(new FlatLineBorder(new Insets(5, 10, 5, 10), new Color(200, 200, 200), 1, 15));
    }

    // ====================================================================
    // BIEU DO DUONG
    // ====================================================================
    private ChartPanel createLineChartPanel(String title) {
        JFreeChart chart = ChartFactory.createLineChart(title, "Ngày", "Số tiền (VNĐ)", new DefaultCategoryDataset());
        chart.getLegend().setFrame(org.jfree.chart.block.BlockBorder.NONE);
        //khu rang cua
        chart.setAntiAlias(true);
        chart.setTextAntiAlias(true);
        chart.getTitle().setFont(new Font("Arial", Font.BOLD, 16)); //font tieu de

        CategoryPlot plot = chart.getCategoryPlot();
        LineAndShapeRenderer renderer = new LineAndShapeRenderer();
        
        // lam day duong line
        java.awt.Stroke stroke = new java.awt.BasicStroke(2.5f); 
        renderer.setSeriesStroke(0, stroke);
        renderer.setSeriesStroke(1, stroke);
        renderer.setSeriesStroke(2, stroke);
        
        renderer.setSeriesShapesVisible(0, true);
        renderer.setSeriesShapesVisible(1, true);
        renderer.setSeriesShapesVisible(2, true);
    
        renderer.setSeriesPaint(0, COLOR_DOANH_THU); // Doanh thu
        renderer.setSeriesPaint(1, COLOR_CHI_PHI);   // Chi phi
        renderer.setSeriesPaint(2, COLOR_LOI_NHUAN); // Loi nhuan
        plot.setRenderer(renderer);
        
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlineVisible(false); // bo vien
        plot.setRangeGridlinePaint(new Color(220, 220, 220)); // luoi mau nhat
        
        // font truc
        plot.getDomainAxis().setTickLabelFont(new Font("Arial", Font.PLAIN, 11));
        plot.getRangeAxis().setTickLabelFont(new Font("Arial", Font.PLAIN, 11));
        ((NumberAxis) plot.getRangeAxis()).setNumberFormatOverride(new DecimalFormat("#,###"));
        
        ChartPanel cp = new ChartPanel(chart);
        // tat scale anh
        cp.setMaximumDrawWidth(4000); 
        cp.setMaximumDrawHeight(4000);
        cp.setMinimumDrawWidth(10);
        cp.setMinimumDrawHeight(10);
        
        return cp;
    }

    // ====================================================================
    // HAM DO DU LIEU LEN DASHBOARD
    // ====================================================================
    public void updateDashboard(LocalDate start, LocalDate end) {
        txtDeXuatTongQuan.setText("Đang tải dữ liệu tổng quan...");
        txtDeXuatSanPham.setText("Đang tải dữ liệu sản phẩm...");
        txtDeXuatDichVu.setText("Đang tải dữ liệu dịch vụ...");
        
        javax.swing.SwingWorker<Void, Void> worker = new javax.swing.SwingWorker<Void, Void>() {
        		double dtTQ = 0, cpTQ = 0, lnTQ = 0; 
            int khTQ = 0, hdTQ = 0;
            
            double dtSP = 0, cpSP = 0, lnSP = 0;
            int khSP = 0, hdSP = 0, slSP = 0;
            
            double dtDV = 0;
            int khDV = 0, hdDV = 0, slDV = 0;
            
            Map<String, Double> mapTopDV;
            Map<LocalDate, Double> mapDoanhThuTQ, mapChiPhiTQ, mapLoiNhuanTQ;
            Map<LocalDate, Double> mapDoanhThuSP, mapChiPhiSP, mapLoiNhuanSP;
            String deXuatTQ, deXuatSP, deXuatDV;

            @Override
            protected Void doInBackground() throws Exception {
                dtTQ = tkDao.getTongDoanhThuTQ(start, end);
                cpTQ = tkDao.getTongChiPhiTQ(start, end);
                lnTQ = tkDao.getLoiNhuanTQ(start, end);
                khTQ = tkDao.getSoLuongKhachHangTQ(start, end);
                hdTQ = tkDao.getTongHoaDonTQ(start, end);
                
                mapDoanhThuTQ = tkDao.getDoanhThuTheoNgayChartTQ(start, end);
                mapChiPhiTQ = tkDao.getChiPhiTheoNgayChartTQ(start, end);
                mapLoiNhuanTQ = tkDao.getLoiNhuanTheoNgayChartTQ(start, end);
                
                //lay data sp
                dtSP = tkDao.getTongDoanhThuSP(start, end);
                cpSP = tkDao.getTongChiPhiSP(start, end); 
                lnSP = tkDao.getLoiNhuanSP(start, end);
                khSP = tkDao.getKhachHangMuaSP(start, end);
                hdSP = tkDao.getHoaDonSP(start, end);
                slSP = tkDao.getSoSpBanRa(start, end);
                
                mapDoanhThuSP = tkDao.getDoanhThuTheoNgayChartSP(start, end);
                mapChiPhiSP   = tkDao.getChiPhiTheoNgayChartSP(start, end);
                mapLoiNhuanSP = tkDao.getLoiNhuanTheoNgayChartSP(start, end);
                
                // lay data dv
                dtDV = tkDao.getTongDoanhThuDV(start, end);
                khDV = tkDao.getKhachHangDungDV(start, end);
                hdDV = tkDao.getHoaDonDV(start, end);
                slDV = tkDao.getSoLuotDV(start, end);
                mapTopDV = tkDao.getDoanhThuTop5DichVu(start, end);

                //lay de xuat tu dao
                deXuatTQ = tkDao.taoDeXuatTQ(start, end);
                deXuatSP = tkDao.taoDeXuatSP(start, end);
                deXuatDV = tkDao.taoDeXuatDV(start, end);
                
                return null;
            }

            @Override
            protected void done() {
                try {
                    DecimalFormat df = new DecimalFormat("#,### đ");
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM");
                    
                    // ================== CẬP NHẬT UI TỔNG QUAN ==================
                    tq_DoanhThu.setText(df.format(dtTQ));
                    tq_ChiPhi.setText(df.format(cpTQ));
                    tq_LoiNhuan.setText(df.format(lnTQ));
                    tq_KhachHang.setText(khTQ + " khách");
                    tq_HoaDon.setText(hdTQ + " đơn");
                    tq_LoiNhuan.setForeground(lnTQ >= 0 ? COLOR_LOI_NHUAN : Color.RED);
                    
                    if (lnTQ > 0) txtDeXuatTongQuan.setText("Doanh thu tốt, đạt lợi nhuận " + df.format(lnTQ) + ".");
                    else if (lnTQ < 0) txtDeXuatTongQuan.setText("Lợi nhuận đang âm (" + df.format(lnTQ) + "), cần rà soát lại chi phí.");
                    else txtDeXuatTongQuan.setText("Chưa có giao dịch trong tuần này.");

                    DefaultCategoryDataset lineTqData = new DefaultCategoryDataset();
                    for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {
                        String ds = date.format(formatter); 
                        lineTqData.addValue(mapDoanhThuTQ.getOrDefault(date, 0.0), "Doanh thu", ds);
                        lineTqData.addValue(mapChiPhiTQ.getOrDefault(date, 0.0), "Chi phí", ds);
                        lineTqData.addValue(mapLoiNhuanTQ.getOrDefault(date, 0.0), "Lợi nhuận", ds);
                    }
                    chartLineTongQuan.getChart().getCategoryPlot().setDataset(lineTqData);

                    // ================== CẬP NHẬT UI SẢN PHẨM ==================
                    sp_DoanhThu.setText(df.format(dtSP)); 
                    sp_ChiPhi.setText(df.format(cpSP)); 
                    sp_LoiNhuan.setText(df.format(lnSP));
                    
                    // Gắn dữ liệu cho 3 thẻ
                    sp_KhachHang.setText(khSP + " khách");
                    sp_HoaDon.setText(hdSP + " đơn");
                    sp_SanPham.setText(slSP + " SP");
                    
                    sp_LoiNhuan.setForeground(lnSP >= 0 ? COLOR_LOI_NHUAN : Color.RED);
                    txtDeXuatSanPham.setText("Đề xuất mảng sản phẩm: " + (dtSP > 0 ? "Tiếp tục đẩy mạnh bán hàng." : "Chưa có lượt mua."));

                    DefaultCategoryDataset lineSpData = new DefaultCategoryDataset();
                    for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {
                        String ds = date.format(formatter); 
                        lineSpData.addValue(mapDoanhThuSP.getOrDefault(date, 0.0), "Doanh thu SP", ds);
                        lineSpData.addValue(mapChiPhiSP.getOrDefault(date, 0.0), "Chi phí SP", ds);
                        lineSpData.addValue(mapLoiNhuanSP.getOrDefault(date, 0.0), "Lợi nhuận SP", ds);
                    }
                    chartLineSanPham.getChart().getCategoryPlot().setDataset(lineSpData);

                    // ================== CẬP NHẬT UI DỊCH VỤ ==================
                    dv_DoanhThu.setText(df.format(dtDV)); 
                    dv_KhachHang.setText(khDV + " khách");
                    dv_HoaDon.setText(hdDV + " đơn");
                    dv_DichVu.setText(slDV + " lượt");
                    

                    // ================== CẬP NHẬT 3 Ô ĐỀ XUẤT ==================
                    txtDeXuatTongQuan.setText(deXuatTQ);
                    txtDeXuatTongQuan.setCaretPosition(0);

                    txtDeXuatSanPham.setText(deXuatSP);
                    txtDeXuatSanPham.setCaretPosition(0);

                    txtDeXuatDichVu.setText(deXuatDV);
                    txtDeXuatDichVu.setCaretPosition(0);
                 
                    // gan data vao barchar top 5
                    DefaultCategoryDataset barDvData = new DefaultCategoryDataset();
                    for (Map.Entry<String, Double> entry : mapTopDV.entrySet()) {
                        barDvData.addValue(entry.getValue(), "Doanh thu", entry.getKey());
                    }
                    chartBarDichVu.getChart().getCategoryPlot().setDataset(barDvData);
                    
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        };
        worker.execute();
    }
    
    // BIỂU ĐỒ CỘT (Dùng cho Top 5 Dịch Vụ)
    // ====================================================================
    private ChartPanel createBarChartPanel(String title) {
        JFreeChart chart = ChartFactory.createBarChart(
            title, "", "Doanh thu (VNĐ)", new DefaultCategoryDataset(), 
            org.jfree.chart.plot.PlotOrientation.HORIZONTAL, false, true, false
        ); 
        	
        // khu rang cua
        chart.setAntiAlias(true);
        chart.setTextAntiAlias(true);
        chart.getTitle().setFont(new Font("Arial", Font.BOLD, 16));
        
        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlineVisible(false);
        plot.setRangeGridlinePaint(new Color(220, 220, 220));
        
        plot.getDomainAxis().setTickLabelFont(new Font("Arial", Font.BOLD, 12));
        plot.getRangeAxis().setTickLabelFont(new Font("Arial", Font.PLAIN, 11));
        
        org.jfree.chart.renderer.category.BarRenderer renderer = (org.jfree.chart.renderer.category.BarRenderer) plot.getRenderer();
        renderer.setSeriesPaint(0, COLOR_DOANH_THU);
        // bo goc cot
        renderer.setBarPainter(new org.jfree.chart.renderer.category.StandardBarPainter());
        
        ((NumberAxis) plot.getRangeAxis()).setNumberFormatOverride(new DecimalFormat("#,###"));
        
        ChartPanel cp = new ChartPanel(chart);
        // chong mo khi resize
        cp.setMaximumDrawWidth(4000); 
        cp.setMaximumDrawHeight(4000);
        cp.setMinimumDrawWidth(10);
        cp.setMinimumDrawHeight(10);
        
        return cp;
    }
}