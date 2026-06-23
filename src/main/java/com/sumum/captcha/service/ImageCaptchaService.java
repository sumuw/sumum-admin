package com.sumum.captcha.service;

import com.sumum.captcha.config.CaptchaConfig;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.Random;
import java.util.concurrent.TimeUnit;

/**
 * 图形验证码服务
 *
 * @author sumum
 */
@Service
public class ImageCaptchaService {

    private static final String CAPTCHA_PREFIX = "captcha:image:";

    @Autowired
    private CaptchaConfig captchaConfig;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    /**
     * 生成图形验证码
     *
     * @return CaptchaResult
     */
    public CaptchaResult generate() {
        CaptchaConfig.Image config = captchaConfig.getImage();

        // 生成验证码
        String code;
        String expression;
        if ("math".equals(config.getType())) {
            // 数学计算类型
            int[] nums = generateMathProblem();
            code = String.valueOf(nums[2]);
            expression = nums[0] + " + " + nums[1] + " = ?";
        } else {
            // 字符类型
            code = generateRandomCode(config.getLength());
            expression = code;
        }

        // 生成唯一key
        String key = generateKey();

        // 存储到Redis
        redisTemplate.opsForValue().set(
            CAPTCHA_PREFIX + key,
            code.toLowerCase(),
            config.getExpireSeconds(),
            TimeUnit.SECONDS
        );

        // 生成图片
        String imageBase64 = generateImage(expression, config.getWidth(), config.getHeight());

        CaptchaResult result = new CaptchaResult();
        result.setKey(key);
        result.setImage(imageBase64);
        return result;
    }

    /**
     * 验证验证码
     *
     * @param key  验证码key
     * @param code 用户输入的验证码
     * @return 是否验证成功
     */
    public boolean verify(String key, String code) {
        if (key == null || code == null) {
            return false;
        }

        String cacheCode = redisTemplate.opsForValue().get(CAPTCHA_PREFIX + key);
        // 验证成功后删除
        redisTemplate.delete(CAPTCHA_PREFIX + key);

        return code.toLowerCase().equals(cacheCode);
    }

    /**
     * 生成随机验证码
     */
    private String generateRandomCode(int length) {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789";
        StringBuilder sb = new StringBuilder();
        Random random = new Random();
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }

    /**
     * 生成数学问题 [num1, num2, answer]
     */
    private int[] generateMathProblem() {
        Random random = new Random();
        int num1 = random.nextInt(50) + 1;
        int num2 = random.nextInt(50) + 1;
        return new int[]{num1, num2, num1 + num2};
    }

    /**
     * 生成唯一key
     */
    private String generateKey() {
        return System.currentTimeMillis() + String.format("%04d", new Random().nextInt(10000));
    }

    /**
     * 生成验证码图片Base64
     */
    private String generateImage(String text, int width, int height) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();

        // 设置背景
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, width, height);

        // 设置字体
        g.setFont(new Font("Arial", Font.BOLD, 24));
        g.setColor(new Color(33, 33, 33));

        // 绘制文字
        Random random = new Random();
        int x = 10;
        for (int i = 0; i < text.length(); i++) {
            g.setColor(getRandomColor());
            g.drawString(String.valueOf(text.charAt(i)), x + i * 22, 28);
        }

        // 绘制干扰线
        for (int i = 0; i < 5; i++) {
            g.setColor(getRandomColor());
            int x1 = random.nextInt(width);
            int y1 = random.nextInt(height);
            int x2 = random.nextInt(width);
            int y2 = random.nextInt(height);
            g.drawLine(x1, y1, x2, y2);
        }

        // 绘制干扰点
        for (int i = 0; i < 30; i++) {
            g.setColor(getRandomColor());
            int x1 = random.nextInt(width);
            int y1 = random.nextInt(height);
            g.fillOval(x1, y1, 3, 3);
        }

        g.dispose();

        // 转换为Base64
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", baos);
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(baos.toByteArray());
        } catch (IOException e) {
            throw new RuntimeException("生成验证码图片失败", e);
        }
    }

    /**
     * 获取随机颜色
     */
    private Color getRandomColor() {
        Random random = new Random();
        return new Color(random.nextInt(200), random.nextInt(200), random.nextInt(200));
    }

    /**
     * 验证码结果
     */
    @Data
    public static class CaptchaResult {
        /** 验证码key */
        private String key;
        /** 验证码图片Base64 */
        private String image;
    }
}
