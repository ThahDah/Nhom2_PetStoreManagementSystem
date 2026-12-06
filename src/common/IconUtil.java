package common;

import java.awt.Color;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import java.io.File;
import java.net.URL;

public class IconUtil {

    private int sizeMacDinh;

    // Size mặc định 20
    public IconUtil() {
        this(20);
    }

    // Tùy chọn size mặc định cho cả đối tượng
    public IconUtil(int sizeMacDinh) {
        this.sizeMacDinh = sizeMacDinh;
    }
    
    public FlatSVGIcon taoIconTuFile(String duongDan) {
        return taoIconTuFile(duongDan, sizeMacDinh, null);
    }
    
    public FlatSVGIcon taoIconTuFile(String duongDan, int size) {
        return taoIconTuFile(duongDan, size, null);
    }
    
//    public FlatSVGIcon taoIconTuFile(String duongDan, int size, Color mau) {
//        FlatSVGIcon icon = new FlatSVGIcon(new File(duongDan)).derive(size, size);
//        if (mau != null) {
//            icon.setColorFilter(new FlatSVGIcon.ColorFilter(c -> mau));
//        }
//        return icon;
//    }
    public FlatSVGIcon taoIconTuFile(String duongDan, int size, Color mau) {

        FlatSVGIcon icon = null;

        try {
            // 1. Thử đọc từ Resource (dùng khi chạy JAR)
            String resourcePath = duongDan.replace("\\", "/");

            if (resourcePath.startsWith("img/")) {
                resourcePath = resourcePath.substring(4);
            }

            if (!resourcePath.startsWith("/")) {
                resourcePath = "/" + resourcePath;
            }

            URL url = IconUtil.class.getResource(resourcePath);

            if (url != null) {
                icon = new FlatSVGIcon(url);
            }

            // 2. Nếu không tìm thấy Resource, đọc từ đường dẫn File
            if (icon == null) {
                File file = new File(duongDan);

                if (file.exists()) {
                    icon = new FlatSVGIcon(file);
                }
            }

            // 3. Không tìm thấy hình ảnh
            if (icon == null) {
                System.err.println("Không tìm thấy icon: " + duongDan);
                return null;
            }

            icon = icon.derive(size, size);

            if (mau != null) {
                icon.setColorFilter(
                    new FlatSVGIcon.ColorFilter(c -> mau)
                );
            }

            return icon;

        } catch (Exception e) {
            System.err.println("Lỗi đọc icon: " + duongDan);
            e.printStackTrace();
            return null;
        }
    }
}


