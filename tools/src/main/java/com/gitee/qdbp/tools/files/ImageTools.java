package com.gitee.qdbp.tools.files;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import net.coobird.thumbnailator.Thumbnails;
import net.coobird.thumbnailator.Thumbnails.Builder;
import net.coobird.thumbnailator.geometry.Positions;

/**
 * 图片工具
 *
 * @author zhaohuihua
 */
public class ImageTools {

    /**
     * 给图片增加边距
     *
     * @param image 图片
     * @param top 上边距
     * @param bottom 下边距
     * @param left 左边距
     * @param right 右边距
     * @return 新图片
     */
    public static BufferedImage paddingImage(BufferedImage image, int top, int bottom, int left, int right) {
        return paddingImage(image, Color.WHITE, top, bottom, left, right);
    }

    /**
     * 给图片增加边距
     *
     * @param image 图片
     * @param bgColor 填充边距的背景色
     * @param top 上边距
     * @param bottom 下边距
     * @param left 左边距
     * @param right 右边距
     * @return 新图片
     */
    public static BufferedImage paddingImage(BufferedImage image, Color bgColor,
            int top, int bottom, int left, int right) {
        int w = image.getWidth();
        int h = image.getHeight();
        int width = w + left + right;
        int height = h + top + bottom;
        BufferedImage background = new BufferedImage(width, height, BufferedImage.TYPE_3BYTE_BGR);
        // 背景默认是黑色的, 填充为指定颜色
        if (bgColor != null) {
            Graphics2D g = (Graphics2D) background.getGraphics();
            g.setBackground(bgColor);
            if (top > 0) {
                g.clearRect(0, 0, width, top);
            }
            if (bottom > 0) {
                g.clearRect(0, height - bottom, width, bottom);
            }
            if (left > 0) {
                g.clearRect(0, 0, left, height);
            }
            if (right > 0) {
                g.clearRect(width - right, 0, right, height);
            }
        }
        // 复制图片
        background.getGraphics().drawImage(image, left, top, w, h, null);
        return background;
    }

    /**
     * 纵向合并图片
     *
     * @param imageList 图片列表
     */
    public static BufferedImage mergeImage(List<BufferedImage> imageList) {
        return mergeImage(imageList, Color.WHITE, 0, 0, 0, 0);
    }

    /**
     * 纵向合并图片
     *
     * @param imageList 图片列表
     * @param top 上边距
     * @param bottom 下边距
     * @param left 左边距
     * @param right 右边距
     */
    public static BufferedImage mergeImage(List<BufferedImage> imageList, int top, int bottom, int left, int right) {
        return mergeImage(imageList, Color.WHITE, top, bottom, left, right);
    }

    /**
     * 纵向合并图片
     *
     * @param imageList 图片列表
     * @param bgColor 填充边距的背景色
     * @param top 上边距
     * @param bottom 下边距
     * @param left 左边距
     * @param right 右边距
     */
    public static BufferedImage mergeImage(List<BufferedImage> imageList, Color bgColor,
            int top, int bottom, int left, int right) {
        int maxHeight = top + bottom;
        int maxWidth = left + right;
        for (BufferedImage image : imageList) {
            maxHeight += image.getHeight();
            if (maxWidth < image.getWidth()) {
                maxWidth = image.getWidth();
            }
        }
        BufferedImage merged = new BufferedImage(maxWidth, maxHeight, BufferedImage.TYPE_3BYTE_BGR);
        if (bgColor != null) {
            Graphics2D g = (Graphics2D) merged.getGraphics();
            g.setBackground(bgColor);
            if (top > 0) {
                g.clearRect(0, 0, maxWidth, top);
            }
            if (bottom > 0) {
                g.clearRect(0, maxHeight - bottom, maxWidth, bottom);
            }
            if (left > 0) {
                g.clearRect(0, 0, left, maxHeight);
            }
            if (right > 0) {
                g.clearRect(maxWidth - right, 0, right, maxHeight);
            }
        }
        for (int i = 0; i < imageList.size(); i++) {
            int usedHeight = top;
            if (i > 0) {
                int currentImageIndex = i;
                while ((currentImageIndex - 1) >= 0) {
                    usedHeight += imageList.get(currentImageIndex - 1).getHeight();
                    currentImageIndex--;
                }
            }
            BufferedImage image = imageList.get(i);
            for (int h = 0; h < image.getHeight(); h++) {
                for (int w = 0; w < image.getWidth(); w++) {
                    merged.setRGB(w + left, h + usedHeight, image.getRGB(w, h));
                }
                Color bg = bgColor == null ? Color.WHITE : bgColor;
                for (int w = image.getWidth(); w < maxWidth; w++) {
                    merged.setRGB(w + left, h + usedHeight, bg.getRGB());
                }
            }
        }
        return merged;
    }

    /**
     * 删除多余的白边
     *
     * @param image 原图片
     * @return 修改后的图片
     */
    public static BufferedImage removeImagePadding(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();
        int maxX = width - 1;
        int maxY = height - 1;

        int rgb1 = image.getRGB(0, 0); // 左上角
        int rgb2 = image.getRGB(maxX, 0); // 右上角
        int rgb3 = image.getRGB(0, maxY); // 左下角
        int rgb4 = image.getRGB(maxX, maxY); // 右下角

        int leftX = getLeftPadding(image, rgb1);
        if (leftX < 0 && rgb1 != rgb3) {
            // 如果左上角的颜色不满足要求, 则取左下角的颜色重试
            leftX = getLeftPadding(image, rgb3);
        }
        int topY = getTopPadding(image, rgb1);
        if (topY < 0 && rgb1 != rgb2) {
            // 如果左上角的颜色不满足要求, 则取左上角的颜色重试
            topY = getLeftPadding(image, rgb2);
        }
        int rightX = getRightPadding(image, rgb4);
        if (rightX < 0 && rgb4 != rgb2) {
            // 如果右下角的颜色不满足要求, 则取左上角的颜色重试
            rightX = getLeftPadding(image, rgb2);
        }
        int bottomY = getBottomPadding(image, rgb4);
        if (bottomY < 0 && rgb4 != rgb3) {
            // 如果右下角的颜色不满足要求, 则取左下角的颜色重试
            bottomY = getLeftPadding(image, rgb3);
        }

        // 如果topY,leftX返回-1,说明上边或左边没有白边，此时坐标取0
        int x1 = Math.max(0, leftX);
        int y1 = Math.max(0, topY);

        // bottomY,rightX返回-1,说明下边或右边没有白边，此时坐标分别取图片的高度和宽度
        // 宽
        int x2 = rightX < 0 ? maxX : rightX;
        // 高
        int y2 = bottomY < 0 ? maxY : bottomY;

        // 如果四个边都没有白边, 就返回null
        if (x1 == 0 && y1 == 0 && x2 == width && y2 == height) {
            return image;
        }

        return image.getSubimage(x1, y1, x2 - x1, y2 - y1);
    }

    // 从上往下扫描，取上边最突出的点的Y坐标
    private static int getTopPadding(BufferedImage originImage, int baseRgb) {
        for (int y = 0; y < originImage.getHeight(); y++) {
            for (int x = 0; x < originImage.getWidth(); x++) {
                int rgb = originImage.getRGB(x, y);
                if (rgb != baseRgb) {
                    return y - 1;
                }
            }
        }
        return -1;
    }

    // 从左往右扫描，取左边最突出的点的X坐标
    private static int getLeftPadding(BufferedImage originImage, int baseRgb) {
        for (int x = 0; x < originImage.getWidth(); x++) {
            for (int y = 0; y < originImage.getHeight(); y++) {
                int rgb = originImage.getRGB(x, y);
                if (rgb != baseRgb) {
                    return x - 1;
                }
            }
        }
        return -1;
    }

    // 从下往上扫描，取下边最突出的点的Y坐标
    private static int getBottomPadding(BufferedImage originImage, int baseRgb) {
        for (int y = originImage.getHeight() - 1; y >= 0; y--) {
            for (int x = originImage.getWidth() - 1; x >= 0; x--) {
                int rgb = originImage.getRGB(x, y);
                if (rgb != baseRgb) {
                    return y + 1;
                }
            }
        }
        return -1;
    }

    // 从右往左扫描，取右边最突出的X坐标
    private static int getRightPadding(BufferedImage originImage, int baseRgb) {
        for (int x = originImage.getWidth() - 1; x >= 0; x--) {
            for (int y = originImage.getHeight() - 1; y >= 0; y--) {
                int rgb = originImage.getRGB(x, y);
                if (rgb != baseRgb) {
                    return x + 1;
                }
            }
        }
        return -1;
    }

    /**
     * 生成缩略图<br>
     * 截取图片的中间部分(不产生变形)<br>
     * 如3000x2000生成100x100的缩略图<br>
     * 先截取中间的2000x2000的部分, 再缩小为100x100
     *
     * @param width 宽度
     * @param height 高度
     * @throws IOException 处理失败
     */
    public static byte[] thumbnail(byte[] bytes, int width, int height) throws IOException {
        ByteArrayInputStream is = new ByteArrayInputStream(bytes);
        return thumbnail(is, width, height);
    }

    /**
     * 生成缩略图<br>
     * 截取图片的中间部分(不产生变形)<br>
     * 如3000x2000生成100x100的缩略图<br>
     * 先截取中间的2000x2000的部分, 再缩小为100x100
     *
     * @param width 宽度
     * @param height 高度
     * @throws IOException 处理失败
     */
    public static byte[] thumbnail(InputStream is, int width, int height) throws IOException {
        ByteArrayOutputStream os = new ByteArrayOutputStream();
        thumbnail(is, os, width, height);
        return os.toByteArray();
    }

    /**
     * 生成缩略图<br>
     * 截取图片的中间部分(不产生变形)<br>
     * 如3000x2000生成100x100的缩略图<br>
     * 先截取中间的2000x2000的部分, 再缩小为100x100
     *
     * @param width 缩放后的宽度, 0表示自动计算
     * @param height 缩放后的宽度, 0表示自动计算
     * @throws IOException 处理失败
     */
    public static void thumbnail(InputStream is, OutputStream os, int width, int height) throws IOException {
        ImageInputStream iis = ImageIO.createImageInputStream(is);
        Iterator<ImageReader> iterator = ImageIO.getImageReaders(iis);
        ImageReader reader = iterator.next();
        reader.setInput(iis, true);
        String imageType = reader.getFormatName();
        BufferedImage image = reader.read(0);

        int w = image.getWidth();
        int h = image.getHeight();

        if (width > 0 && height <= 0) {
            height = (int) (1.0 * h / w * width);
        } else if (width <= 0 && height > 0) {
            width = (int) (1.0 * w / h * height);
        } else if (width <= 0 && height <= 0) {
            width = w;
            height = h;
        }

        double wscale = 1.0 * width / w;
        double hscale = 1.0 * height / h;

        double scale = height / wscale > h ? hscale : wscale;

        int nw = (int) (width / scale);
        int nh = (int) (height / scale);

        Builder<?> builder = Thumbnails.of(image);
        builder.scale(scale);
        builder.sourceRegion(Positions.CENTER, nw, nh);

        builder.outputFormat(imageType).toOutputStream(os);
    }

    /**
     * 生成二维码
     *
     * @param content 内容
     * @param size 尺寸
     * @param os 输出流
     */
    public static void generateQrCode(String content, int size, OutputStream os) {
        generateQrCode(content, size, Math.max(5, size / 10), os);
    }

    /**
     * 生成二维码
     *
     * @param content 内容
     * @param size 尺寸
     * @param margin 边距
     * @param os 输出流
     */
    public static void generateQrCode(String content, int size, int margin, OutputStream os) {
        try {
            Hashtable<EncodeHintType, Object> hints = new Hashtable<>();
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
            hints.put(EncodeHintType.CHARACTER_SET, "UTF8");

            QRCodeWriter writer = new QRCodeWriter();

            // 生成二维码
            BitMatrix matrix = writer.encode(content, BarcodeFormat.QR_CODE, size, size, hints);

            // 重设白边大小
            if (margin >= 0) {
                matrix = updateBit(matrix, margin);
            }

            MatrixToImageWriter.writeToStream(matrix, "png", os);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 重设白边框宽度
     *
     * @param matrix BitMatrix
     * @param margin 边框宽度
     * @return 新的BitMatrix
     */
    private static BitMatrix updateBit(BitMatrix matrix, int margin) {
        int m = margin * 2;
        int[] rectangle = matrix.getEnclosingRectangle(); // 获取二维码图案的属性
        int w = rectangle[2] + m;
        int h = rectangle[3] + m;
        BitMatrix result = new BitMatrix(w, h); // 按照自定义边框生成新的BitMatrix
        result.clear();
        for (int i = margin; i < w - margin; i++) { // 循环，将二维码图案绘制到新的bitMatrix中
            for (int j = margin; j < h - margin; j++) {
                if (matrix.get(i - margin + rectangle[0], j - margin + rectangle[1])) {
                    result.set(i, j);
                }
            }
        }
        return result;
    }
}
