package common;

import java.awt.Color;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import java.io.File;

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
    
    public FlatSVGIcon taoIconTuFile(String duongDan, int size, Color mau) {
        FlatSVGIcon icon = new FlatSVGIcon(new File(duongDan)).derive(size, size);
        if (mau != null) {
            icon.setColorFilter(new FlatSVGIcon.ColorFilter(c -> mau));
        }
        return icon;
    }
}