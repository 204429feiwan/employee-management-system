package com.yzU.pojo;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Random;

/**
 * 验证码工具类（彩色美化版）
 * 特性：彩色字符、彩色干扰线、渐变背景、字符旋转、随机字体，视觉更美观
 */
public class CaptchaUtils {
    // 验证码字符集（排除易混淆字符）
    private static final String CHAR_SET = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ";
    // 验证码图片尺寸
    private static final int WIDTH = 100;  // 加宽，更美观
    private static final int HEIGHT = 40;  // 加高，更美观
    private static final Random RANDOM = new Random();
    // 可选字体（增加多样性）
    private static final String[] FONT_NAMES = {"微软雅黑", "宋体", "黑体", "楷体", "Arial"};

    /**
     * 生成指定长度的随机验证码
     */
    public static String generateCaptcha(int length) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(CHAR_SET.charAt(RANDOM.nextInt(CHAR_SET.length())));
        }
        return sb.toString();
    }

    /**
     * 生成彩色验证码图片（核心美化逻辑）
     */
    public static InputStream generateCaptchaImage(String captcha) {
        // 1. 创建带渐变背景的图片缓冲区
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = image.createGraphics();

        // 2. 绘制渐变背景（浅蓝→浅粉，更柔和）
        GradientPaint gradient = new GradientPaint(
                0, 0, new Color(240, 248, 255),
                WIDTH, HEIGHT, new Color(255, 248, 255)
        );
        g2d.setPaint(gradient);
        g2d.fillRect(0, 0, WIDTH, HEIGHT);

        // 3. 绘制彩色干扰线（5条，更灵动）
        for (int i = 0; i < 5; i++) {
            g2d.setColor(getRandomBrightColor()); // 亮色干扰线
            g2d.setStroke(new BasicStroke(1.5f)); // 线条粗细
            int x1 = RANDOM.nextInt(WIDTH);
            int y1 = RANDOM.nextInt(HEIGHT);
            int x2 = RANDOM.nextInt(WIDTH);
            int y2 = RANDOM.nextInt(HEIGHT);
            g2d.drawLine(x1, y1, x2, y2);
        }

        // 4. 绘制彩色字符（带旋转，更美观）
        int charWidth = WIDTH / captcha.length(); // 字符均分宽度
        for (int i = 0; i < captcha.length(); i++) {
            // 随机字体（加粗+不同样式）
            Font font = new Font(
                    FONT_NAMES[RANDOM.nextInt(FONT_NAMES.length)],
                    Font.BOLD + (RANDOM.nextBoolean() ? Font.ITALIC : 0),
                    22 + RANDOM.nextInt(3) // 字号22-24
            );
            g2d.setFont(font);

            // 随机彩色字符（深色，醒目）
            g2d.setColor(getRandomDarkColor());

            // 字符旋转（-15°~15°，避免过度旋转）
            int rotateAngle = RANDOM.nextInt(30) - 15;
            g2d.rotate(Math.toRadians(rotateAngle),
                    10 + i * charWidth + charWidth/2, HEIGHT/2);

            // 绘制字符（垂直居中）
            g2d.drawString(
                    String.valueOf(captcha.charAt(i)),
                    10 + i * charWidth,
                    HEIGHT/2 + 8 // 垂直偏移，居中
            );

            // 恢复旋转角度
            g2d.rotate(-Math.toRadians(rotateAngle),
                    10 + i * charWidth + charWidth/2, HEIGHT/2);
        }

        // 5. 绘制噪点（增加纹理，更真实）
        for (int i = 0; i < 50; i++) {
            g2d.setColor(getRandomLightColor());
            int x = RANDOM.nextInt(WIDTH);
            int y = RANDOM.nextInt(HEIGHT);
            g2d.fillRect(x, y, 1, 1);
        }

        // 6. 绘制边框（浅灰色，精致）
        g2d.setColor(new Color(200, 200, 200));
        g2d.setStroke(new BasicStroke(1f));
        g2d.drawRect(0, 0, WIDTH-1, HEIGHT-1);

        // 7. 释放资源
        g2d.dispose();

        // 8. 转为InputStream返回
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            ImageIO.write(image, "PNG", bos);
            return new ByteArrayInputStream(bos.toByteArray());
        } catch (IOException e) {
            throw new RuntimeException("生成彩色验证码失败：" + e.getMessage());
        }
    }

    /**
     * 生成随机亮色（用于干扰线）
     */
    private static Color getRandomBrightColor() {
        return new Color(
                RANDOM.nextInt(80) + 80,  // R: 80-159
                RANDOM.nextInt(80) + 80,  // G: 80-159
                RANDOM.nextInt(80) + 80   // B: 80-159
        );
    }

    /**
     * 生成随机深色（用于字符，醒目）
     */
    private static Color getRandomDarkColor() {
        return new Color(
                RANDOM.nextInt(50) + 20,   // R: 20-69
                RANDOM.nextInt(50) + 20,   // G: 20-69
                RANDOM.nextInt(100) + 50   // B: 50-149（偏蓝/紫，更美观）
        );
    }

    /**
     * 生成随机浅灰色（用于噪点）
     */
    private static Color getRandomLightColor() {
        return new Color(
                RANDOM.nextInt(50) + 200,  // R: 200-249
                RANDOM.nextInt(50) + 200,  // G: 200-249
                RANDOM.nextInt(50) + 200   // B: 200-249
        );
    }
}