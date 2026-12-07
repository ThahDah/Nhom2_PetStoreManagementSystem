package report;

import net.sf.jasperreports.engine.JasperCompileManager;

public class CompileHoaDon {

    public static void main(String[] args) {
        try {
            JasperCompileManager.compileReportToFile(
                "src/report/HoaDonBanHang.jrxml",
                "src/report/HoaDonBanHang.jasper"
            );

            JasperCompileManager.compileReportToFile(
                "src/report/HoaDonDichVu.jrxml",
                "src/report/HoaDonDichVu.jasper"
            );

            System.out.println("Bien dich hoa don thanh cong!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}