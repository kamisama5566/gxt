# 景点图片识别智能体 — 实现计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 用户上传景点照片 → AI 识别景点 → 返回完整攻略 → 支持多轮追问

**Architecture:** AIService 新增 `identifySpot()` 调用 DashScope qwen-vl-plus 多模态模型识图；AIController 新增 `/api/ai/identify-spot` 端点串联上传 OSS → 识图 → 攻略生成；FloatingAiAssistant.vue 增加图片上传入口（按钮/拖拽/粘贴），消息气泡展示缩略图

**Tech Stack:** Spring Boot 3.x + java.net.http.HttpClient / Vue 3 + Element Plus + marked / DashScope qwen-vl-plus / Aliyun OSS

---

### Task 1: AIService — 新增 `identifySpot()` 方法

**Files:**
- Modify: `guangxi-travel/src/main/java/com/guangxi/guangxitravel/service/AIService.java`

- [ ] **Step 1: 在 AIService 类末尾（最后一个 `}` 之前）添加 `identifySpot` 方法**

```java
    private static final String DEFAULT_IDENTIFY_PROMPT =
        "请识别这张图片中的旅游景点。如果你能确定具体景点，请以JSON格式返回：" +
        "{\"spotName\":\"景点名称\",\"cityName\":\"所在城市\",\"description\":\"50字以内的简要介绍\"}。" +
        "如果你不确定，请根据画面特征（山水、建筑风格、地貌等）推测最可能的广西景点。";

    /**
     * 识别图片中的旅游景点（多模态）
     */
    public String identifySpot(String imageUrl, String contextPrompt) {
        try {
            System.out.println("=== AI识图开始 ===");
            System.out.println("图片URL: " + imageUrl);

            // 构建 content 数组：[image_url, text]
            List<Map<String, Object>> content = new ArrayList<>();

            Map<String, Object> imagePart = new HashMap<>();
            imagePart.put("type", "image_url");
            Map<String, String> imageUrlObj = new HashMap<>();
            imageUrlObj.put("url", imageUrl);
            imagePart.put("image_url", imageUrlObj);
            content.add(imagePart);

            Map<String, Object> textPart = new HashMap<>();
            textPart.put("type", "text");
            textPart.put("text", contextPrompt != null && !contextPrompt.isEmpty()
                ? contextPrompt : DEFAULT_IDENTIFY_PROMPT);
            content.add(textPart);

            // 构建消息
            Map<String, Object> userMessage = new HashMap<>();
            userMessage.put("role", "user");
            userMessage.put("content", content);

            List<Map<String, Object>> messages = new ArrayList<>();
            messages.add(userMessage);

            // 构建请求体
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", "qwen-vl-plus");
            requestBody.put("messages", messages);

            String jsonBody = objectMapper.writeValueAsString(requestBody);
            System.out.println("识图请求体长度: " + jsonBody.length());

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(API_URL))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey)
                    .timeout(java.time.Duration.ofSeconds(30))
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            System.out.println("识图响应状态: " + response.statusCode());
            System.out.println("识图响应体: " + response.body());

            JsonNode jsonNode = objectMapper.readTree(response.body());

            if (jsonNode.has("choices")) {
                JsonNode choices = jsonNode.get("choices");
                if (choices != null && choices.size() > 0) {
                    String contentText = choices.get(0).get("message").get("content").asText();
                    System.out.println("AI识图成功");
                    return contentText;
                }
            }

            if (jsonNode.has("error")) {
                System.err.println("识图错误: " + jsonNode.get("error"));
            }

            return "抱歉，无法识别这张图片中的景点，请尝试换一张清晰的照片。";
        } catch (Exception e) {
            e.printStackTrace();
            return "AI识图服务暂时不可用，请稍后再试。";
        }
    }
```

- [ ] **Step 2: 验证编译通过**

Run: `cd guangxi-travel && mvn compile -q`
Expected: BUILD SUCCESS

- [ ] **Step 3: Commit**

```bash
git add guangxi-travel/src/main/java/com/guangxi/guangxitravel/service/AIService.java
git commit -m "feat: add identifySpot() method for multimodal image recognition"
```

---

### Task 2: AIController — 新增 `POST /api/ai/identify-spot` 端点

**Files:**
- Modify: `guangxi-travel/src/main/java/com/guangxi/guangxitravel/controller/AIController.java`

- [ ] **Step 1: 添加 FileUploadService 依赖注入**

在 `AIController` 类中，已有的 `@Autowired private AIService aiService;` 下方添加：

```java
    @Autowired
    private com.guangxi.guangxitravel.service.FileUploadService fileUploadService;
```

- [ ] **Step 2: 在类末尾（最后一个 `}` 之前）添加 `identifySpot` 端点和 JSON 解析辅助方法**

```java
    /**
     * 图片识别景点 + 自动生成攻略
     */
    @PostMapping("/identify-spot")
    public ResponseEntity<?> identifySpot(
            @RequestParam("image") MultipartFile image,
            @RequestParam(value = "contextPrompt", required = false) String contextPrompt) {
        try {
            System.out.println("=== 收到图片识别请求 ===");
            System.out.println("文件名: " + image.getOriginalFilename());
            System.out.println("文件大小: " + image.getSize());

            // 1. 上传到 OSS
            String imageUrl = fileUploadService.uploadToOss(image);
            System.out.println("OSS上传成功: " + imageUrl);

            // 2. 调用 AI 识图
            String aiResponse = aiService.identifySpot(imageUrl, contextPrompt);
            System.out.println("AI识图原始返回: " + aiResponse);

            // 3. 解析 AI 返回的 JSON
            String spotName;
            String cityName;
            String description;
            try {
                JsonNode json = extractJsonFromResponse(aiResponse);
                spotName = json.get("spotName").asText();
                cityName = json.get("cityName").asText();
                description = json.get("description").asText();
            } catch (Exception e) {
                System.out.println("JSON解析失败，使用兜底: " + e.getMessage());
                // 降级：用原始返回作为 description
                spotName = "未知景点";
                cityName = "广西";
                description = aiResponse;
            }

            // 4. 调用生成攻略
            String strategy = aiService.generateSpotStrategy(spotName, cityName, description);

            // 5. 返回完整结果
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("spotName", spotName);
            result.put("cityName", cityName);
            result.put("description", description);
            result.put("strategy", strategy);
            result.put("imageUrl", imageUrl);
            return ResponseEntity.ok(result);

        } catch (Exception e) {
            System.err.println("图片识别失败: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "图片识别失败: " + e.getMessage()));
        }
    }

    /**
     * 从 AI 返回中提取 JSON（兼容 markdown 代码块包裹）
     */
    private com.fasterxml.jackson.databind.JsonNode extractJsonFromResponse(String text)
            throws Exception {
        if (text == null || text.isEmpty()) {
            throw new RuntimeException("AI 返回为空");
        }
        // 处理 markdown 代码块包裹: ```json ... ```
        String json = text.trim();
        if (json.contains("```json")) {
            int start = json.indexOf("```json") + 7;
            int end = json.indexOf("```", start);
            if (end > start) {
                json = json.substring(start, end).trim();
            }
        } else if (json.contains("```")) {
            int start = json.indexOf("```") + 3;
            int end = json.indexOf("```", start);
            if (end > start) {
                json = json.substring(start, end).trim();
            }
        }
        // 尝试找到第一个 { 到最后一个 }
        int braceStart = json.indexOf('{');
        int braceEnd = json.lastIndexOf('}');
        if (braceStart >= 0 && braceEnd > braceStart) {
            json = json.substring(braceStart, braceEnd + 1);
        }
        return objectMapper.readTree(json);
    }
```

需要在 `AIController` 中补充 `ObjectMapper` 字段：

```java
    private final ObjectMapper objectMapper = new ObjectMapper();
```

加在已有的 `@Autowired private AIService aiService;` 下方。

- [ ] **Step 2: 验证编译通过**

Run: `cd guangxi-travel && mvn compile -q`
Expected: BUILD SUCCESS

- [ ] **Step 3: Commit**

```bash
git add guangxi-travel/src/main/java/com/guangxi/guangxitravel/controller/AIController.java
git commit -m "feat: add POST /api/ai/identify-spot endpoint for image recognition"
```

---

### Task 3: FloatingAiAssistant.vue — 添加图片上传功能

**Files:**
- Modify: `guangxi-client/src/components/FloatingAiAssistant.vue`

- [ ] **Step 1: 模板 — 在输入区（`panel-footer`）中添加图片上传按钮和隐藏 input**

找到 `<div class="panel-footer">` 区域，在 `chat-input` 之前添加隐藏文件 input 和上传按钮：

```html
        <div class="panel-footer">
          <input
            ref="fileInput"
            type="file"
            accept="image/*"
            style="display:none"
            @change="onFileSelected"
          />
          <button
            class="upload-btn"
            :disabled="loading"
            title="上传图片识别景点"
            @click="$refs.fileInput.click()"
          >
            <el-icon :size="18"><Camera /></el-icon>
          </button>
          <input
            v-model="inputText"
            class="chat-input"
            placeholder="输入问题..."
            :disabled="loading"
            @keydown.enter="sendMessage()"
          />
          <button
            class="send-btn"
            :disabled="!inputText.trim() || loading"
            @click="sendMessage()"
          >
            <el-icon :size="18"><Promotion /></el-icon>
          </button>
        </div>
```

- [ ] **Step 2: 模板 — 在 `chat-panel` 上添加 paste 事件监听**

修改 `<div v-if="isOpen" class="chat-panel">` 为：

```html
      <div v-if="isOpen" class="chat-panel" @paste="onPaste" @dragover.prevent @drop.prevent="onDrop">
```

- [ ] **Step 3: 模板 — 在 panel-body 开头添加拖拽遮罩提示**

在 `panel-body` 内部最上方添加：

```html
        <div class="panel-body" ref="msgContainer">
          <div v-if="dragOver" class="drop-overlay">
            <span class="drop-icon">📷</span>
            <span>松手上传图片识别景点</span>
          </div>
          <!-- 其余内容保持不变 -->
```

- [ ] **Step 4: 模板 — 修改消息气泡，支持显示图片**

找到 `msg-bubble` 区域（第 44-47 行），修改为：

```html
            <div class="msg-bubble">
              <img
                v-if="msg.imageUrl"
                :src="msg.imageUrl"
                class="msg-image"
                @click="previewImage = msg.imageUrl"
              />
              <div v-if="msg.role === 'assistant'" class="msg-text" v-html="renderMarkdown(msg.content)"></div>
              <div v-else class="msg-text">{{ msg.content }}</div>
            </div>
```

- [ ] **Step 5: 模板 — 在 panel 末尾添加图片预览遮罩**

在 `chat-panel` 的 `</div>` 之前（panel-footer 之后）添加：

```html
        <div v-if="previewImage" class="image-preview-overlay" @click="previewImage = null">
          <img :src="previewImage" class="preview-img" @click.stop />
          <button class="preview-close" @click="previewImage = null">
            <el-icon :size="24"><Close /></el-icon>
          </button>
        </div>
```

- [ ] **Step 6: 脚本 — 引入 Camera 图标、添加新的响应式变量**

修改 import 行：

```js
import { Delete, Close, Promotion, Camera } from '@element-plus/icons-vue'
```

在 `const loading = ref(false)` 下方添加新变量：

```js
const fileInput = ref(null)
const dragOver = ref(false)
const previewImage = ref(null)
const pendingImage = ref(null) // 待发送的图片 File
```

- [ ] **Step 7: 脚本 — 添加图片处理方法**

在 `watch(isOpen, ...)` 之前添加：

```js
// ---- 图片处理 ----
function onFileSelected(e) {
  const file = e.target.files[0]
  if (!file) return
  pendingImage.value = file
  sendImageMessage(file)
}

function onPaste(e) {
  const items = e.clipboardData?.items
  if (!items) return
  for (const item of items) {
    if (item.type.startsWith('image/')) {
      const file = item.getAsFile()
      pendingImage.value = file
      sendImageMessage(file)
      break
    }
  }
}

function onDrop(e) {
  dragOver.value = false
  const file = e.dataTransfer?.files[0]
  if (!file || !file.type.startsWith('image/')) return
  pendingImage.value = file
  sendImageMessage(file)
}

async function sendImageMessage(file) {
  if (loading.value) return

  // 生成本地预览
  const previewUrl = URL.createObjectURL(file)

  const userText = inputText.value.trim() || '帮我看看这是哪个景点'
  inputText.value = ''

  // 添加用户消息（带图片预览）
  messages.value.push({
    role: 'user',
    content: userText,
    imageUrl: previewUrl
  })
  await scrollToBottom()

  // 上传并识别
  loading.value = true
  try {
    const formData = new FormData()
    formData.append('image', file)
    if (userText !== '帮我看看这是哪个景点') {
      formData.append('contextPrompt', userText)
    }

    const res = await axios.post('/api/ai/identify-spot', formData, {
      timeout: 60000,
      headers: { 'Content-Type': 'multipart/form-data' }
    })

    if (res.data.success) {
      messages.value.push({
        role: 'assistant',
        content: `### 📍 ${res.data.spotName}\n\n**城市：**${res.data.cityName}\n\n${res.data.strategy}`
      })
    } else {
      messages.value.push({
        role: 'assistant',
        content: '抱歉，识别失败：' + (res.data.error || '未知错误')
      })
    }
  } catch (e) {
    console.error('图片识别失败:', e)
    messages.value.push({
      role: 'assistant',
      content: '图片识别请求失败，请检查后端服务。'
    })
  } finally {
    loading.value = false
    pendingImage.value = null
    // 重置 file input 以便重复选择同一文件
    if (fileInput.value) fileInput.value.value = ''
    await scrollToBottom()
  }
}

function clearChat() {
  messages.value = []
  inputText.value = ''
  pendingImage.value = null
}
```

- [ ] **Step 8: 脚本 — 用新 `clearChat` 替换原来的 `clearChat`**

删除原来的 `clearChat` 函数（当前约在 222-225 行）。上一步已包含新版本。

- [ ] **Step 9: 样式 — 添加新 UI 元素的样式**

在 `</style>` 之前添加：

```css
/* 上传按钮 */
.upload-btn {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  border: 1px solid #e2e8f0;
  background: white;
  color: #64748b;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
  flex-shrink: 0;
}

.upload-btn:hover:not(:disabled) {
  border-color: #3b82f6;
  color: #3b82f6;
  background: #eff6ff;
}

.upload-btn:disabled {
  opacity: 0.4;
  cursor: default;
}

/* 消息中的图片 */
.msg-image {
  max-width: 200px;
  max-height: 160px;
  border-radius: 8px;
  margin-bottom: 6px;
  cursor: pointer;
  object-fit: cover;
  border: 1px solid rgba(0,0,0,0.06);
}

/* 拖拽遮罩 */
.drop-overlay {
  position: absolute;
  inset: 0;
  background: rgba(59,130,246,0.92);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: white;
  font-size: 16px;
  font-weight: 500;
  z-index: 10;
  border-radius: 0 0 16px 16px;
}

.drop-icon {
  font-size: 48px;
}

/* 图片预览遮罩 */
.image-preview-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0,0,0,0.85);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 10000;
}

.preview-img {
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
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
}

.preview-close:hover {
  background: rgba(255,255,255,0.3);
}
```

- [ ] **Step 10: 样式 — panel-body 需要 `position: relative` 以支持遮罩定位**

找到 `.panel-body` 样式，确认或添加：

```css
  position: relative;
```

- [ ] **Step 11: 验证前端编译通过**

Run: `cd guangxi-client && npx vue-tsc --noEmit 2>&1 | head -20` (如果项目配置了 typecheck)
或者 Run: `cd guangxi-client && npm run build 2>&1 | tail -10`
Expected: 无编译错误

- [ ] **Step 12: Commit**

```bash
git add guangxi-client/src/components/FloatingAiAssistant.vue
git commit -m "feat: add image upload (button/drag/paste) to FloatingAiAssistant"
```

---

### Task 4: 联调验证

- [ ] **Step 1: 启动后端**

```bash
cd guangxi-travel && mvn spring-boot:run
```
Expected: 服务启动在 8080 端口

- [ ] **Step 2: 启动前端**

```bash
cd guangxi-client && npm run dev
```
Expected: 前端启动在 5173 端口

- [ ] **Step 3: 手动测试**

1. 打开浏览器访问前端
2. 点击浮动 AI 按钮打开聊天面板
3. 点击 📷 按钮，选择一张广西景点图片
4. 验证：图片出现在消息气泡中，AI 返回景点名称 + 攻略
5. 追问"附近有什么好吃的？"，验证多轮对话正常
6. 测试粘贴图片、拖拽图片

- [ ] **Step 4: Commit (如有修正)**

```bash
git add -A
git commit -m "chore: integration test fixes"
```
