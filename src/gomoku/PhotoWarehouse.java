package gomoku;
import java.io.File;
import javax.swing.*;

/**
 * 图片资源管理器
 * 统一管理爱音角色的表情图片
 */
public class PhotoWarehouse {
    private static ImageIcon[] photos;

    private static String getImagePath(String filename) {
        String userDir = System.getProperty("user.dir");
        String[] possiblePaths = {
            userDir + File.separator + "src" + File.separator + "images" + File.separator + filename,
            userDir + File.separator + "images" + File.separator + filename,
            "src" + File.separator + "images" + File.separator + filename,
            "images" + File.separator + filename
        };

        for (String path : possiblePaths) {
            File file = new File(path);
            if (file.exists()) {
                return path;
            }
        }

        System.err.println("未找到图片: " + filename);
        return possiblePaths[0];
    }

    public static ImageIcon[] init(){
        photos = new ImageIcon[7];
        // 0: 普通形态
        photos[0] = new ImageIcon(getImagePath("common.png"));
        // 1: 悠闲形态 (GIF动画)
        photos[1] = new ImageIcon(getImagePath("leisure.gif"));
        // 2: 邪恶微笑 (GIF动画)
        photos[2] = new ImageIcon(getImagePath("badsmile.gif"));
        // 3: 悲伤/哭泣 (GIF动画)
        photos[3] = new ImageIcon(getImagePath("cry.gif"));
        // 4: 疑惑 (GIF动画)
        photos[4] = new ImageIcon(getImagePath("confusion.gif"));
        // 5: 哭哭 (GIF动画，同cry)
        photos[5] = new ImageIcon(getImagePath("cry.gif"));
        // 6: 不满 (GIF动画)
        photos[6] = new ImageIcon(getImagePath("dissatisfaction.gif"));

        return photos;
    }
}
