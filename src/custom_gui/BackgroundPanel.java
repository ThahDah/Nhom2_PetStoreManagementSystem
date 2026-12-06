//package custom_gui;
//
//import java.awt.Graphics;
//import java.awt.Image;
//import javax.swing.ImageIcon;
//import javax.swing.JPanel;
//
//public class BackgroundPanel extends JPanel {
//    private Image backgroundImage;
//
//    public BackgroundPanel(String fileName) {
//        this.backgroundImage = new ImageIcon(fileName).getImage();
//    }
//
//    @Override
//    protected void paintComponent(Graphics g) {
//        super.paintComponent(g);
//   
//        g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
//    }
//}

package custom_gui;

import java.awt.Graphics;
import java.awt.Image;
import java.io.IOException;
import java.net.URL;

import javax.imageio.ImageIO;
import javax.swing.JPanel;

public class BackgroundPanel extends JPanel {

    private Image backgroundImage;

    public BackgroundPanel(String duongDan) {
        try {
            URL url = getClass().getResource(duongDan);

            if (url == null) {
                throw new IllegalArgumentException(
                    "Không tìm thấy ảnh: " + duongDan
                );
            }

            backgroundImage = ImageIO.read(url);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (backgroundImage != null) {
            g.drawImage(
                backgroundImage,0,0,getWidth(),getHeight(),this
            );
        }
    }
}

