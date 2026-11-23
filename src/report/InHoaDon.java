package report;
import java.awt.Dialog;
import java.awt.Window;
import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JDialog;
import dao.ChiTietHoaDonDAO;
import entity.ChiTietHoaDon;
import entity.HoaDon;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.swing.JRViewer;
public class InHoaDon {
    public static void xemHoaDon(String maHD, Window owner)
            throws Exception {
        ChiTietHoaDonDAO dao = new ChiTietHoaDonDAO();
        HoaDon hd = dao.timHoaDonTheoMa(maHD);
        if (hd == null) {
            throw new Exception(
                "Không tìm thấy hóa đơn: " + maHD
            );
        }
        // Xac dinh mau hoa don
        String tenMau;
        if (maHD.startsWith("HDBH")) {
            tenMau = "HoaDonBanHang.jrxml";
        } else if (maHD.startsWith("HDDV")) {
            tenMau = "HoaDonDichVu.jrxml";
        } else {
            throw new Exception(
                "Không xác định được loại hóa đơn: " + maHD
            );
        }
        // Lay danh sach chi tiet hoa don
        ArrayList<ChiTietHoaDon> danhSach =
                dao.layDanhSachChiTietHoaDon(maHD);
        JRBeanCollectionDataSource data =
                new JRBeanCollectionDataSource(danhSach);
        // Doc logo tu classpath
        URL logoURL = InHoaDon.class.getResource(
                "/logo/logo_pet_shop.png"
        );
        if (logoURL == null) {
            throw new Exception(
                "Không tìm thấy logo: /logo/logo_pet_shop.png"
            );
        }
        // Truyen tham so cho JasperReports
        Map<String, Object> params = new HashMap<>();
        params.put("hoaDon", hd);
        params.put("logo", logoURL);
        try (InputStream input =
                InHoaDon.class.getResourceAsStream(tenMau)) {
            if (input == null) {
                throw new Exception(
                    "Không tìm thấy mẫu hóa đơn: " + tenMau
                );
            }
            // Bien dich mau JRXML
            JasperReport report =
                    JasperCompileManager.compileReport(input);
            // Tao hoa don
            JasperPrint print =
                    JasperFillManager.fillReport(
                        report,
                        params,
                        data
                    );
            // Hien thi hoa don
            JRViewer viewer = new JRViewer(print);
            JDialog dialog = new JDialog(
                    owner,
                    "Xem trước hóa đơn - " + maHD,
                    Dialog.ModalityType.APPLICATION_MODAL
            );
            dialog.setDefaultCloseOperation(
                    JDialog.DISPOSE_ON_CLOSE
            );
            dialog.setContentPane(viewer);
            dialog.setSize(1050, 760);
            dialog.setLocationRelativeTo(owner);
            dialog.setVisible(true);
        }
    }
}
