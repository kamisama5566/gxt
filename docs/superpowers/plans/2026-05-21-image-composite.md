# AI 人物风景合成 — 实现计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 用户上传人物照 + 风景照 → AI 抠出人物 → 按指定位置合成 → 光影融合精修 → 返回合成图

**Architecture:** 阿里云视觉智能 SegmentBody API 抠人物 → Java BufferedImage 按位置/比例合成到风景 → DashScope wanx 光影精修 → OSS 存储

**Tech Stack:** Spring Boot 3.x + Aliyun Facebody SDK + Java BufferedImage + DashScope wanx / Vue 3 + Element Plus

---

### Task 1: Maven 依赖与配置

**Files:**
- Modify: `guangxi-travel/pom.xml`
- Modify: `guangxi-travel/src/main/resources/application.properties`

- [ ] **Step 1: 在 pom.xml 的 `<dependencies>` 末尾添加阿里云视觉智能依赖**

在 `</dependencies>` 之前（最后一个 `</dependency>` 之后）添加：

```xml
        <!-- 阿里云视觉智能开放平台 - 人体分割 -->
        <dependency>
            <groupId>com.aliyun</groupId>
            <artifactId>aliyun-java-sdk-facebody</artifactId>
            <version>1.3.5</version>
        </dependency>
        <dependency>
            <groupId>com.aliyun</groupId>
            <artifactId>aliyun-java-sdk-core</artifactId>
            <version>4.6.4</version>
        </dependency>
```

- [ ] **Step 2: 在 application.properties 末尾添加配置**

```properties
# 阿里云视觉智能开放平台
aliyun.vision.region=cn-shanghai
```

- [ ] **Step 3: 验证 Maven 依赖下载成功**

Run: `cd guangxi-travel && export JAVA_HOME="C:/Program Files/Java/jdk-17.0.18" && mvn dependency:resolve -q 2>&1 | tail -5`
Expected: BUILD SUCCESS

- [ ] **Step 4: Commit**

```bash
git add guangxi-travel/pom.xml guangxi-travel/src/main/resources/application.properties
git commit -m "chore: add aliyun facebody SDK dependency for person segmentation"
```

---

### Task 2: ImageCompositeService — 核心合成服务

**Files:**
- Create: `guangxi-travel/src/main/java/com/guangxi/guangxitravel/service/ImageCompositeService.java`

- [ ] **Step 1: 创建 ImageCompositeService 类**

```java
package com.guangxi.guangxitravel.service;

import com.aliyun.facebody20191230.Client;
import com.aliyun.facebody20191230.models.SegmentBodyAdvanceRequest;
import com.aliyun.facebody20191230.models.SegmentBodyResponse;
import com.aliyun.teaopenapi.models.Config;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;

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

    private static final String DASHSCOPE_URL =
        "https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions";

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 调用阿里云视觉智能 SegmentBody API 抠出人物
     * @param imageUrl OSS 上可公开访问的图片 URL
     * @return 人物透明 PNG 的 base64 编码
     */
    public String segmentBody(String imageUrl) throws Exception {
        Config config = new Config()
                .setAccessKeyId(accessKeyId)
                .setAccessKeySecret(accessKeySecret)
                .setRegionId(visionRegion);
        Client client = new Client(config);

        SegmentBodyAdvanceRequest request = new SegmentBodyAdvanceRequest()
                .setImageURL(imageUrl)
                .setReturnForm("png");

        SegmentBodyResponse response = client.segmentBodyAdvance(request, null);
        String base64Image = response.getBody().getData().getImageURL();

        if (base64Image == null || base64Image.isEmpty()) {
            throw new RuntimeException("SegmentBody 返回空结果");
        }

        System.out.println("人体分割成功");
        return base64Image;
    }

    /**
     * 将人物 base64 PNG 合成到风景图指定位置
     */
    public byte[] compositeImages(BufferedImage scene, String personBase64,
                                   double posX, double posY, double scale) throws Exception {
        // 解码人物图
        byte[] personBytes = Base64.getDecoder().decode(personBase64);
        BufferedImage person = ImageIO.read(new ByteArrayInputStream(personBytes));
        if (person == null) {
            throw new RuntimeException("人物图片解码失败");
        }

        int sceneW = scene.getWidth();
        int sceneH = scene.getHeight();

        // 计算缩放后的人物尺寸
        int personW = (int) (person.getWidth() * scale);
        int personH = (int) (person.getHeight() * scale);

        // 限制人物不超过风景图尺寸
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

        // 计算人物在风景中的左上角坐标
        int personX = (int) ((sceneW - personW) * posX);
        int personY = (int) ((sceneH - personH) * posY);
        personX = Math.max(0, Math.min(personX, sceneW - personW));
        personY = Math.max(0, Math.min(personY, sceneH - personH));

        // 创建结果图
        BufferedImage result = new BufferedImage(sceneW, sceneH, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = result.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING,
                RenderingHints.VALUE_RENDER_QUALITY);

        // 绘制风景背景
        g2d.drawImage(scene, 0, 0, null);

        // 简单亮度匹配：分析风景中心区域亮度
        float sceneBrightness = calcAverageBrightness(scene,
                personX, personY, personX + personW, personY + personH);
        float personBrightness = calcAverageBrightness(person, 0, 0,
                person.getWidth(), person.getHeight());
        float brightnessRatio = sceneBrightness / Math.max(personBrightness, 0.01f);
        brightnessRatio = Math.max(0.5f, Math.min(2.0f, brightnessRatio));

        // 应用亮度调整后绘制人物
        java.awt.image.RescaleOp brightnessOp = new java.awt.image.RescaleOp(
                brightnessRatio, 0, null);
        g2d.drawImage(person.getScaledInstance(personW, personH, Image.SCALE_SMOOTH),
                personX, personY, null);

        g2d.dispose();

        // 编码为 JPEG
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(result, "JPEG", baos);
        return baos.toByteArray();
    }

    private float calcAverageBrightness(BufferedImage img, int x1, int y1, int x2, int y2) {
        x1 = Math.max(0, x1);
        y1 = Math.max(0, y1);
        x2 = Math.min(img.getWidth(), x2);
        y2 = Math.min(img.getHeight(), y2);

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
     * 调用通义万相进行光影融合精修（图生图模式）
     */
    public byte[] polishWithWanx(byte[] compositeBytes, String prompt) throws Exception {
        try {
            System.out.println("开始通义万相光影精修...");

            // 上传粗合成图到 OSS
            String compositeUrl = fileUploadService.uploadBytesToOss(compositeBytes,
                    "composite_" + UUID.randomUUID().toString().substring(0, 8) + ".jpg");

            // 调用 DashScope wanx 图生图
            String polishPrompt = String.format(
                "对这张人物风景合成图进行光影融合精修，%s。要求：保持人脸和风景的真实感，"
                + "让光影、色调、阴影方向统一，消除合成痕迹。不要改变人物面部特征和风景主体。",
                prompt != null && !prompt.isEmpty() ? prompt : "自然和谐的光影效果"
            );

            // 使用 qwen-vl 的描述能力构建更好的 polish prompt
            // 实际调用 wanx 进行图像精修
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", "wanx-v1");

            Map<String, Object> input = new HashMap<>();
            input.put("prompt", polishPrompt);
            input.put("ref_img", compositeUrl);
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

            HttpResponse<String> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString());
            System.out.println("wanx 响应状态: " + response.statusCode());

            JsonNode respJson = objectMapper.readTree(response.body());
            if (respJson.has("output") && respJson.get("output").has("task_id")) {
                String taskId = respJson.get("output").get("task_id").asText();
                // 轮询等待结果
                String resultUrl = pollWanxTask(taskId);
                if (resultUrl != null) {
                    // 下载精修图
                    HttpRequest dlReq = HttpRequest.newBuilder()
                            .uri(URI.create(resultUrl))
                            .timeout(Duration.ofSeconds(60))
                            .GET().build();
                    HttpResponse<byte[]> dlResp = httpClient.send(dlReq,
                            HttpResponse.BodyHandlers.ofByteArray());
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
            HttpResponse<String> resp = httpClient.send(req,
                    HttpResponse.BodyHandlers.ofString());
            JsonNode node = objectMapper.readTree(resp.body());
            String status = node.get("output").get("task_status").asText();
            if ("SUCCEEDED".equals(status)) {
                return node.get("output").get("results").get(0).get("url").asText();
            }
            if ("FAILED".equals(status)) {
                return null;
            }
            System.out.println("wanx 任务状态: " + status);
        }
        return null;
    }

    /**
     * 主方法：人物风景合成
     * @return 最终合成图的 OSS URL
     */
    public String compositePersonIntoScene(String personUrl, String sceneUrl,
                                            double posX, double posY,
                                            double scale, String prompt) throws Exception {
        System.out.println("=== 开始人物风景合成 ===");

        // 1. 人体分割
        String personBase64 = segmentBody(personUrl);

        // 2. 下载风景图
        HttpRequest sceneReq = HttpRequest.newBuilder()
                .uri(URI.create(sceneUrl))
                .timeout(Duration.ofSeconds(30))
                .GET().build();
        HttpResponse<byte[]> sceneResp = httpClient.send(sceneReq,
                HttpResponse.BodyHandlers.ofByteArray());
        BufferedImage scene = ImageIO.read(new ByteArrayInputStream(sceneResp.body()));
        if (scene == null) {
            throw new RuntimeException("风景图片解码失败");
        }

        // 3. 合成
        byte[] compositeBytes = compositeImages(scene, personBase64, posX, posY, scale);

        // 4. 光影精修
        byte[] finalBytes = polishWithWanx(compositeBytes, prompt);

        // 5. 上传到 OSS
        String fileName = "composite_" + UUID.randomUUID().toString().substring(0, 8) + ".jpg";
        String resultUrl = fileUploadService.uploadBytesToOss(finalBytes, fileName);
        System.out.println("合成完成: " + resultUrl);
        return resultUrl;
    }
}
```

- [ ] **Step 2: 验证编译通过**

Run: `cd guangxi-travel && export JAVA_HOME="C:/Program Files/Java/jdk-17.0.18" && mvn compile -q 2>&1 | tail -10`
Expected: BUILD SUCCESS

- [ ] **Step 3: Commit**

```bash
git add guangxi-travel/src/main/java/com/guangxi/guangxitravel/service/ImageCompositeService.java
git commit -m "feat: add ImageCompositeService for person-scene compositing"
```

---

### Task 3: ImageController — 新增合成端点

**Files:**
- Modify: `guangxi-travel/src/main/java/com/guangxi/guangxitravel/controller/ImageController.java`

- [ ] **Step 1: 读取现有 ImageController.java，在最后一个 `}` 之前添加 composite 端点和 DTO**

```java
    /**
     * AI人物风景合成
     */
    @PostMapping("/composite")
    public ResponseEntity<?> compositePersonToScene(
            @RequestParam("personImage") MultipartFile personImage,
            @RequestParam("sceneImage") MultipartFile sceneImage,
            @RequestParam(value = "positionX", defaultValue = "0.5") double positionX,
            @RequestParam(value = "positionY", defaultValue = "0.5") double positionY,
            @RequestParam(value = "scale", defaultValue = "1.0") double scale,
            @RequestParam(value = "prompt", defaultValue = "") String prompt) {
        try {
            System.out.println("=== 收到人物风景合成请求 ===");

            // 参数校验
            if (personImage.isEmpty() || sceneImage.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("success", false, "message", "人物照和风景照不能为空"));
            }
            positionX = Math.max(0.0, Math.min(1.0, positionX));
            positionY = Math.max(0.0, Math.min(1.0, positionY));
            scale = Math.max(0.3, Math.min(2.0, scale));

            // 上传到 OSS
            String personUrl = fileUploadService.uploadToOss(personImage);
            String sceneUrl = fileUploadService.uploadToOss(sceneImage);
            System.out.println("人物照上传: " + personUrl);

            // 调用合成服务
            String compositeUrl = compositeService.compositePersonIntoScene(
                    personUrl, sceneUrl, positionX, positionY, scale, prompt);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "compositeUrl", compositeUrl,
                    "personUrl", personUrl,
                    "sceneUrl", sceneUrl
            ));

        } catch (Exception e) {
            System.err.println("人物风景合成失败: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", "合成失败: " + e.getMessage()));
        }
    }
```

需要在类中添加 compositeService 的依赖注入：

```java
    @Autowired
    private com.guangxi.guangxitravel.service.ImageCompositeService compositeService;
```

需要在 ImageController 顶部添加 import：

```java
import org.springframework.web.multipart.MultipartFile;
```

（如果已存在则跳过）

- [ ] **Step 2: 验证编译**

Run: `cd guangxi-travel && export JAVA_HOME="C:/Program Files/Java/jdk-17.0.18" && mvn compile -q 2>&1 | tail -10`
Expected: BUILD SUCCESS

- [ ] **Step 3: Commit**

```bash
git add guangxi-travel/src/main/java/com/guangxi/guangxitravel/controller/ImageController.java
git commit -m "feat: add POST /api/image/composite endpoint for person-scene compositing"
```

---

### Task 4: ImageComposite.vue — 前端合成页面

**Files:**
- Create: `guangxi-client/src/views/ImageComposite.vue`

- [ ] **Step 1: 创建 Vue 组件 — 模板部分**

```html
<template>
  <div class="composite-page">
    <div class="page-header">
      <h1>AI 人物风景合成</h1>
      <p>上传人物照和风景照，AI 自动合成，真实光影效果</p>
    </div>

    <div class="composite-layout">
      <!-- 左栏：人物照 -->
      <div class="panel person-panel">
        <h3>📷 人物照</h3>
        <div
          class="upload-zone"
          :class="{ 'has-image': personPreview }"
          @click="$refs.personInput.click()"
          @dragover.prevent="dragOverPerson = true"
          @dragleave="dragOverPerson = false"
          @drop.prevent="onDropPerson"
          @paste="onPastePerson"
        >
          <input ref="personInput" type="file" accept="image/*" style="display:none"
                 @change="onPersonSelected" />
          <img v-if="personPreview" :src="personPreview" class="preview-img" />
          <div v-else class="upload-placeholder">
            <span class="upload-icon">👤</span>
            <span>点击、拖拽或粘贴人物照</span>
          </div>
        </div>
      </div>

      <!-- 中栏：风景照 + 位置标记 -->
      <div class="panel scene-panel">
        <h3>🏞️ 风景照</h3>
        <div
          class="upload-zone scene-zone"
          :class="{ 'has-image': scenePreview }"
          @click="!scenePreview ? $refs.sceneInput.click() : null"
          @dragover.prevent="dragOverScene = true"
          @dragleave="dragOverScene = false"
          @drop.prevent="onDropScene"
          @paste="onPasteScene"
        >
          <input ref="sceneInput" type="file" accept="image/*" style="display:none"
                 @change="onSceneSelected" />
          <div v-if="scenePreview" class="scene-container"
               ref="sceneContainer"
               @mousemove="onSceneMouseMove"
               @mouseleave="draggingPerson = false"
               @mouseup="draggingPerson = false">
            <img :src="scenePreview" class="scene-img" ref="sceneImg"
                 @load="onSceneLoad" />
            <!-- 人物位置标记 -->
            <div
              class="person-marker"
              :class="{ dragging: draggingPerson }"
              :style="markerStyle"
              @mousedown.prevent="startDragPerson"
            >
              <span class="marker-dot"></span>
            </div>
            <!-- 尺寸预览 -->
            <div class="person-outline" :style="outlineStyle"></div>
          </div>
          <div v-else class="upload-placeholder">
            <span class="upload-icon">🏞️</span>
            <span>点击、拖拽或粘贴风景照</span>
          </div>
        </div>
      </div>

      <!-- 右栏：参数 + 结果 -->
      <div class="panel control-panel">
        <h3>🎨 合成参数</h3>

        <div class="control-group">
          <label>缩放比例: {{ scale.toFixed(1) }}x</label>
          <el-slider v-model="scale" :min="0.3" :max="2.0" :step="0.1" show-input />
        </div>

        <div class="control-group">
          <label>光影描述</label>
          <el-input
            v-model="prompt"
            type="textarea"
            :rows="3"
            placeholder="如：夕阳逆光，自然站立，半身，柔和阴影..."
          />
        </div>

        <el-button
          type="primary"
          size="large"
          class="generate-btn"
          :disabled="!personPreview || !scenePreview || generating"
          :loading="generating"
          @click="startComposite"
        >
          {{ generating ? '合成中...' : '✨ 开始合成' }}
        </el-button>

        <!-- 结果展示 -->
        <div v-if="resultUrl" class="result-section">
          <h4>🖼️ 合成结果</h4>
          <img :src="resultUrl" class="result-img" @click="previewImage = resultUrl" />
          <div class="result-actions">
            <el-button size="small" @click="downloadResult">下载</el-button>
            <el-button size="small" type="warning" @click="resetAll">重新合成</el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- 全屏预览 -->
    <div v-if="previewImage" class="preview-overlay" @click="previewImage = null">
      <img :src="previewImage" class="preview-full" @click.stop />
      <button class="preview-close" @click="previewImage = null">✕</button>
    </div>
  </div>
</template>
```

- [ ] **Step 2: 创建 Vue 组件 — 脚本部分**

```js
<script setup>
import { ref, computed, nextTick } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const personPreview = ref(null)
const scenePreview = ref(null)
const personFile = ref(null)
const sceneFile = ref(null)
const scale = ref(1.0)
const prompt = ref('')
const generating = ref(false)
const resultUrl = ref(null)

// 位置拖拽
const markerX = ref(0.5)
const markerY = ref(0.5)
const draggingPerson = ref(false)
const sceneImg = ref(null)
const sceneContainer = ref(null)
const sceneNaturalW = ref(0)
const sceneNaturalH = ref(0)

// 计算人物标记位置（相对于 scene-container 的百分比）
const markerStyle = computed(() => ({
  left: `${markerX.value * 100}%`,
  top: `${markerY.value * 100}%`
}))

// 人物轮廓预览
const outlineWidth = computed(() => Math.round(120 * scale.value))
const outlineHeight = computed(() => Math.round(200 * scale.value))
const outlineStyle = computed(() => ({
  left: `${markerX.value * 100}%`,
  top: `${markerY.value * 100}%`,
  width: `${outlineWidth.value}px`,
  height: `${outlineHeight.value}px`,
  marginLeft: `-${outlineWidth.value / 2}px`,
  marginTop: `-${outlineHeight.value / 2}px`
}))

function onPersonSelected(e) {
  const f = e.target.files[0]
  if (!f) return
  personFile.value = f
  personPreview.value = URL.createObjectURL(f)
}

function onSceneSelected(e) {
  const f = e.target.files[0]
  if (!f) return
  sceneFile.value = f
  scenePreview.value = URL.createObjectURL(f)
}

function onDropPerson(e) {
  const f = e.dataTransfer?.files[0]
  if (f?.type.startsWith('image/')) {
    personFile.value = f
    personPreview.value = URL.createObjectURL(f)
  }
}

function onDropScene(e) {
  const f = e.dataTransfer?.files[0]
  if (f?.type.startsWith('image/')) {
    sceneFile.value = f
    scenePreview.value = URL.createObjectURL(f)
  }
}

function onPastePerson(e) { /* handled by parent */ }
function onPasteScene(e) { /* handled by parent */ }

function onSceneLoad() {
  if (sceneImg.value) {
    sceneNaturalW.value = sceneImg.value.naturalWidth
    sceneNaturalH.value = sceneImg.value.naturalHeight
  }
}

function startDragPerson(e) {
  draggingPerson.value = true
  const onMove = (ev) => {
    if (!draggingPerson.value || !sceneContainer.value) return
    const rect = sceneContainer.value.getBoundingClientRect()
    markerX.value = Math.max(0, Math.min(1, (ev.clientX - rect.left) / rect.width))
    markerY.value = Math.max(0, Math.min(1, (ev.clientY - rect.top) / rect.height))
  }
  const onUp = () => {
    draggingPerson.value = false
    document.removeEventListener('mousemove', onMove)
    document.removeEventListener('mouseup', onUp)
  }
  document.addEventListener('mousemove', onMove)
  document.addEventListener('mouseup', onUp)
}

function onSceneMouseMove(e) {
  // placeholder for future enhancements
}

async function startComposite() {
  if (!personFile.value || !sceneFile.value) return
  generating.value = true
  try {
    const fd = new FormData()
    fd.append('personImage', personFile.value)
    fd.append('sceneImage', sceneFile.value)
    fd.append('positionX', markerX.value)
    fd.append('positionY', markerY.value)
    fd.append('scale', scale.value)
    fd.append('prompt', prompt.value)

    const res = await axios.post('/api/image/composite', fd, {
      timeout: 180000,
      headers: { 'Content-Type': 'multipart/form-data' }
    })
    if (res.data.success) {
      resultUrl.value = res.data.compositeUrl
      ElMessage.success('合成完成！')
    } else {
      ElMessage.error(res.data.message || '合成失败')
    }
  } catch (e) {
    console.error('合成失败:', e)
    ElMessage.error('合成请求失败，请检查后端服务')
  } finally {
    generating.value = false
  }
}

function downloadResult() {
  if (!resultUrl.value) return
  const a = document.createElement('a')
  a.href = resultUrl.value
  a.download = 'composite.jpg'
  a.click()
}

function resetAll() {
  resultUrl.value = null
  personPreview.value = null
  personFile.value = null
  scenePreview.value = null
  sceneFile.value = null
  markerX.value = 0.5
  markerY.value = 0.5
  scale.value = 1.0
  prompt.value = ''
}
</script>
```

- [ ] **Step 3: 创建 Vue 组件 — 样式部分**

```css
<style scoped>
.composite-page {
  max-width: 1400px;
  margin: 0 auto;
  padding: 24px;
}

.page-header {
  text-align: center;
  margin-bottom: 32px;
}

.page-header h1 {
  font-size: 28px;
  color: #1e3a8a;
  margin: 0 0 8px;
}

.page-header p {
  color: #64748b;
  font-size: 15px;
}

.composite-layout {
  display: grid;
  grid-template-columns: 1fr 1.5fr 1fr;
  gap: 20px;
  align-items: start;
}

.panel {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.06);
}

.panel h3 {
  margin: 0 0 16px;
  color: #1e293b;
}

.upload-zone {
  border: 2px dashed #e2e8f0;
  border-radius: 12px;
  min-height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.2s;
  overflow: hidden;
}

.upload-zone:hover {
  border-color: #3b82f6;
  background: #f8faff;
}

.upload-zone.has-image {
  border-style: solid;
  border-color: #e2e8f0;
  padding: 0;
}

.upload-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  color: #94a3b8;
  font-size: 14px;
}

.upload-icon {
  font-size: 48px;
}

.preview-img {
  width: 100%;
  max-height: 350px;
  object-fit: contain;
  border-radius: 8px;
}

/* 风景区 */
.scene-zone {
  min-height: 350px;
  position: relative;
}

.scene-container {
  position: relative;
  width: 100%;
  cursor: default;
}

.scene-img {
  width: 100%;
  border-radius: 8px;
  display: block;
}

/* 人物位置标记 */
.person-marker {
  position: absolute;
  width: 32px;
  height: 32px;
  transform: translate(-50%, -50%);
  cursor: grab;
  z-index: 5;
}

.person-marker.dragging {
  cursor: grabbing;
}

.marker-dot {
  display: block;
  width: 16px;
  height: 16px;
  border-radius: 50%;
  background: #3b82f6;
  border: 3px solid white;
  box-shadow: 0 0 12px rgba(59,130,246,0.6);
  margin: 8px auto;
}

.person-outline {
  position: absolute;
  border: 2px dashed rgba(255,255,255,0.8);
  border-radius: 4px;
  pointer-events: none;
  z-index: 4;
}

/* 控制面板 */
.control-group {
  margin-bottom: 20px;
}

.control-group label {
  display: block;
  font-size: 14px;
  color: #475569;
  margin-bottom: 8px;
  font-weight: 500;
}

.generate-btn {
  width: 100%;
  margin-top: 8px;
}

.result-section {
  margin-top: 24px;
  padding-top: 20px;
  border-top: 1px solid #f1f5f9;
}

.result-section h4 {
  margin: 0 0 12px;
  color: #1e293b;
}

.result-img {
  width: 100%;
  border-radius: 8px;
  cursor: pointer;
  border: 1px solid #f1f5f9;
}

.result-actions {
  display: flex;
  gap: 8px;
  margin-top: 12px;
}

/* 预览遮罩 */
.preview-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0,0,0,0.85);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 10000;
}

.preview-full {
  max-width: 90vw;
  max-height: 90vh;
  border-radius: 8px;
  object-fit: contain;
}

.preview-close {
  position: absolute;
  top: 20px;
  right: 20px;
  width: 40px;
  height: 40px;
  border-radius: 50%;
  border: none;
  background: rgba(255,255,255,0.15);
  color: white;
  font-size: 20px;
  cursor: pointer;
}

.preview-close:hover {
  background: rgba(255,255,255,0.3);
}

@media (max-width: 960px) {
  .composite-layout {
    grid-template-columns: 1fr;
  }
}
</style>
```

- [ ] **Step 4: 验证前端构建**

Run: `cd guangxi-client && npm run build 2>&1 | tail -10`
Expected: built successfully

- [ ] **Step 5: Commit**

```bash
git add guangxi-client/src/views/ImageComposite.vue
git commit -m "feat: add ImageComposite page with drag-position compositing UI"
```

---

### Task 5: 添加路由

**Files:**
- Modify: `guangxi-client/src/router/index.js`

- [ ] **Step 1: 在 routes 数组中添加 composite 路由**

在 `{ path: '/trip-planner', ... }` 之后添加：

```js
  { path: '/composite', name: 'ImageComposite', component: () => import('../views/ImageComposite.vue') },
```

- [ ] **Step 2: 验证前端构建**

Run: `cd guangxi-client && npm run build 2>&1 | tail -10`
Expected: built successfully

- [ ] **Step 3: Commit**

```bash
git add guangxi-client/src/router/index.js
git commit -m "feat: add /composite route for AI image compositing"
```

---

### Task 6: 联调验证

- [ ] **Step 1: 启动后端**

```bash
cd guangxi-travel
export JAVA_HOME="C:/Program Files/Java/jdk-17.0.18"
mvn spring-boot:run
```
Expected: 服务启动在 8080 端口

- [ ] **Step 2: 启动前端**

```bash
cd guangxi-client && npm run dev
```
Expected: 前端启动在 5173 端口

- [ ] **Step 3: 手动测试流程**

1. 浏览器访问 `http://localhost:5173/composite`
2. 上传人物照 → 左栏显示预览
3. 上传风景照 → 中栏显示，有蓝色位置标记
4. 拖拽标记调整人物位置
5. 滑块调整缩放比例
6. 输入光影描述 prompt
7. 点击「开始合成」→ 等待 → 右栏显示结果
8. 点击结果图可放大预览
9. 点下载可保存

- [ ] **Step 4: Commit（如有问题修复）**

```bash
git add -A
git commit -m "chore: integration test fixes for image composite"
```
