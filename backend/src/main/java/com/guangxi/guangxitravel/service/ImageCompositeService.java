package com.guangxi.guangxitravel.service;

import com.aliyun.imageseg20191230.Client;
import com.aliyun.imageseg20191230.models.SegmentBodyRequest;
import com.aliyun.imageseg20191230.models.SegmentBodyResponse;
import com.aliyun.teaopenapi.models.Config;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.image.RescaleOp;
import java.io.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ImageCompositeService {

    @Value("${aliyun.oss.accessKeyId}")
    private String accessKeyId;

    @Value("${aliyun.oss.accessKeySecret}")
    private String accessKeySecret;

    @Value("${aliyun.vision.region:cn-shanghai}")
    private String visionRegion;

    @Value("${dashscope.api.key}")
    private String dashscopeApiKey;

    @Autowired
    private FileUploadService fileUploadService;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 调用阿里云视觉智能 SegmentBody API 抠出人物
     * SegmentBody 返回处理后的图片 URL，我们下载后转为 base64
     */
    public String segmentBody(String imageUrl) throws Exception {
        try {
            Config config = new Config()
                    .setAccessKeyId(accessKeyId)
                    .setAccessKeySecret(accessKeySecret);
            config.endpoint = "imageseg.cn-shanghai.aliyuncs.com";
            Client client = new Client(config);

            SegmentBodyRequest request = new SegmentBodyRequest()
                    .setImageURL(imageUrl);

            SegmentBodyResponse response = client.segmentBody(request);
            String resultUrl = null;
            if (response.getBody() != null && response.getBody().getData() != null) {
                resultUrl = response.getBody().getData().getImageURL();
            }

            if (resultUrl == null || resultUrl.isEmpty()) {
                throw new RuntimeException("SegmentBody 返回空结果");
            }

            // 下载抠图结果并转为 base64
            HttpRequest dlReq = HttpRequest.newBuilder()
                    .uri(URI.create(resultUrl))
                    .timeout(Duration.ofSeconds(30))
                    .GET().build();
            HttpResponse<byte[]> dlResp = httpClient.send(dlReq, HttpResponse.BodyHandlers.ofByteArray());
            String base64 = Base64.getEncoder().encodeToString(dlResp.body());
            System.out.println("人体分割成功");
            return base64;
        } catch (Exception e) {
            String msg = e.getMessage();
            if (msg != null && (msg.contains("not purchased") || msg.contains("403"))) {
                System.out.println("人体分割API未开通，降级使用原始图片: " + msg);
                // 下载原始图片作为降级方案
                HttpRequest dlReq = HttpRequest.newBuilder()
                        .uri(URI.create(imageUrl))
                        .timeout(Duration.ofSeconds(30))
                        .GET().build();
                HttpResponse<byte[]> dlResp = httpClient.send(dlReq, HttpResponse.BodyHandlers.ofByteArray());
                return Base64.getEncoder().encodeToString(dlResp.body());
            }
            throw e;
        }
    }

    /**
     * 将人物合成到风景图指定位置，含简单亮度匹配
     */
    public byte[] compositeImages(BufferedImage scene, String personBase64,
                                   double posX, double posY, double scale) throws Exception {
        byte[] personBytes = Base64.getDecoder().decode(personBase64);
        BufferedImage person = ImageIO.read(new ByteArrayInputStream(personBytes));
        if (person == null) throw new RuntimeException("人物图片解码失败");

        int sceneW = scene.getWidth();
        int sceneH = scene.getHeight();
        int personW = (int) (person.getWidth() * scale);
        int personH = (int) (person.getHeight() * scale);

        // Clamp to scene
        if (personW > sceneW) {
            double ratio = (double) sceneW / personW;
            personW = sceneW;
            personH = (int) (personH * ratio);
        }
        if (personH > sceneH) {
            double ratio = (double) sceneH / personH;
            personH = sceneH;
            personW = (int) (personW * ratio);
        }

        int personX = (int) ((sceneW - personW) * posX);
        int personY = (int) ((sceneH - personH) * posY);
        personX = Math.max(0, Math.min(personX, sceneW - personW));
        personY = Math.max(0, Math.min(personY, sceneH - personH));

        BufferedImage result = new BufferedImage(sceneW, sceneH, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = result.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        // Draw scene background
        g2d.drawImage(scene, 0, 0, null);

        // Brightness matching
        float sceneBrightness = calcAverageBrightness(scene, personX, personY, personX + personW, personY + personH);
        float personBrightness = calcAverageBrightness(person, 0, 0, person.getWidth(), person.getHeight());
        float brightnessRatio = sceneBrightness / Math.max(personBrightness, 0.01f);
        brightnessRatio = Math.max(0.5f, Math.min(2.0f, brightnessRatio));

        RescaleOp brightnessOp = new RescaleOp(brightnessRatio, 0, null);
        BufferedImage adjustedPerson = brightnessOp.filter(person, null);
        g2d.drawImage(adjustedPerson.getScaledInstance(personW, personH, Image.SCALE_SMOOTH),
                personX, personY, null);
        g2d.dispose();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(result, "JPEG", baos);
        return baos.toByteArray();
    }

    private float calcAverageBrightness(BufferedImage img, int x1, int y1, int x2, int y2) {
        x1 = Math.max(0, x1); y1 = Math.max(0, y1);
        x2 = Math.min(img.getWidth(), x2); y2 = Math.min(img.getHeight(), y2);
        long total = 0;
        int count = 0;
        for (int y = y1; y < y2; y += 3) {
            for (int x = x1; x < x2; x += 3) {
                int rgb = img.getRGB(x, y);
                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;
                total += (int) (0.299 * r + 0.587 * g + 0.114 * b);
                count++;
            }
        }
        return count > 0 ? (float) total / count : 128f;
    }

    /**
     * 调用通义万相进行光影融合精修（wanx 图生图）
     * Falls back to raw composite if wanx fails
     */
    public byte[] polishWithWanx(byte[] compositeBytes, String prompt) throws Exception {
        try {
            System.out.println("开始通义万相光影精修...");
            String compositeUrl = fileUploadService.uploadBytesToOss(compositeBytes,
                    "composite_raw_" + UUID.randomUUID().toString().substring(0, 8) + ".jpg");

            String polishPrompt = String.format(
                "对这张人物风景合成图进行光影融合精修，%s。要求：保持人脸和风景的真实感，"
                + "让光影、色调、阴影方向统一，消除合成痕迹。不要改变人物面部特征和风景主体。",
                prompt != null && !prompt.isEmpty() ? prompt : "自然和谐的光影效果");

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", "wanx2.1-t2i-turbo");
            Map<String, Object> input = new HashMap<>();
            input.put("prompt", polishPrompt);
            List<Map<String, String>> images = new ArrayList<>();
            Map<String, String> refImg = new HashMap<>();
            refImg.put("image_url", compositeUrl);
            images.add(refImg);
            input.put("images", images);
            requestBody.put("input", input);
            Map<String, Object> parameters = new HashMap<>();
            parameters.put("n", 1);
            parameters.put("size", "1024*1024");
            requestBody.put("parameters", parameters);

            String jsonBody = objectMapper.writeValueAsString(requestBody);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://dashscope.aliyuncs.com/api/v1/services/aigc/"
                            + "image-generation/image-synthesis"))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + dashscopeApiKey)
                    .header("X-DashScope-Async", "enable")
                    .timeout(Duration.ofSeconds(120))
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            System.out.println("wanx 响应状态: " + response.statusCode());

            JsonNode respJson = objectMapper.readTree(response.body());
            if (respJson.has("output") && respJson.get("output").has("task_id")) {
                String taskId = respJson.get("output").get("task_id").asText();
                String resultUrl = pollWanxTask(taskId);
                if (resultUrl != null) {
                    HttpRequest dlReq = HttpRequest.newBuilder()
                            .uri(URI.create(resultUrl))
                            .timeout(Duration.ofSeconds(60))
                            .GET().build();
                    HttpResponse<byte[]> dlResp = httpClient.send(dlReq, HttpResponse.BodyHandlers.ofByteArray());
                    System.out.println("光影精修完成");
                    return dlResp.body();
                }
            }
            System.out.println("光影精修失败，使用粗合成版本");
            return compositeBytes;
        } catch (Exception e) {
            System.err.println("光影精修异常: " + e.getMessage());
            return compositeBytes;
        }
    }

    private String pollWanxTask(String taskId) throws Exception {
        for (int i = 0; i < 20; i++) {
            Thread.sleep(2000);
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create("https://dashscope.aliyuncs.com/api/v1/tasks/" + taskId))
                    .header("Authorization", "Bearer " + dashscopeApiKey)
                    .timeout(Duration.ofSeconds(10))
                    .GET().build();
            HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
            JsonNode node = objectMapper.readTree(resp.body());
            String status = node.get("output").get("task_status").asText();
            if ("SUCCEEDED".equals(status)) {
                return node.get("output").get("results").get(0).get("url").asText();
            }
            if ("FAILED".equals(status)) return null;
            System.out.println("wanx 任务状态: " + status);
        }
        return null;
    }

    /**
     * 主方法：人物风景合成
     */
    public String compositePersonIntoScene(String personUrl, String sceneUrl,
                                            double posX, double posY,
                                            double scale, String prompt) throws Exception {
        System.out.println("=== 开始人物风景合成 ===");
        // 1. SegmentBody
        String personBase64 = segmentBody(personUrl);
        // 2. Download scene
        HttpRequest sceneReq = HttpRequest.newBuilder()
                .uri(URI.create(sceneUrl))
                .timeout(Duration.ofSeconds(30))
                .GET().build();
        HttpResponse<byte[]> sceneResp = httpClient.send(sceneReq, HttpResponse.BodyHandlers.ofByteArray());
        BufferedImage scene = ImageIO.read(new ByteArrayInputStream(sceneResp.body()));
        if (scene == null) throw new RuntimeException("风景图片解码失败");
        // 3. Composite
        byte[] compositeBytes = compositeImages(scene, personBase64, posX, posY, scale);
        // 4. Polish with wanx
        byte[] finalBytes = polishWithWanx(compositeBytes, prompt);
        // 5. Upload to OSS
        String fileName = "composite_" + UUID.randomUUID().toString().substring(0, 8) + ".jpg";
        String resultUrl = fileUploadService.uploadBytesToOss(finalBytes, fileName);
        System.out.println("合成完成: " + resultUrl);
        return resultUrl;
    }
}
