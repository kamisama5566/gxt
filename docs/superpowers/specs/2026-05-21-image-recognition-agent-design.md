# 景点图片识别智能体 — 设计文档

## 目标

让用户上传/拍摄景点照片，AI 自动识别景点名称并返回完整攻略，支持后续多轮追问。

## 技术方案

- **识图模型**: DashScope `qwen-vl-plus`（多模态，支持图片分析）
- **攻略生成**: 复用现有 `AIService.generateSpotStrategy()`
- **图片存储**: 复用现有 `FileUploadService` 上传至 Aliyun OSS
- **前端**: 在 `FloatingAiAssistant.vue` 中增加图片上传入口

## 后端设计

### AIService 新增方法

```java
public String identifySpot(String imageUrl, String contextPrompt)
```

- 调用 DashScope compatible API，model 设为 `qwen-vl-plus`
- 请求体 messages 中，user message 的 content 使用数组格式：
  ```json
  {
    "role": "user",
    "content": [
      {"type": "image_url", "image_url": {"url": "<ossUrl>"}},
      {"type": "text", "text": "识别这张图片中的旅游景点..."}
    ]
  }
  ```
- 提示词要求 AI 以 JSON 格式返回 `{spotName, cityName, description}`，方便解析后链式调用攻略生成

### AIController 新增端点

```
POST /api/ai/identify-spot
Content-Type: multipart/form-data
参数: image (file), contextPrompt (string, 可选)
```

处理流程：

1. 接收 MultipartFile
2. 调用 `FileUploadService` 上传图片到 OSS，获取 URL
3. 调用 `AIService.identifySpot(ossUrl, prompt)` 识别景点
4. 解析返回的 JSON，提取 spotName/cityName/description
5. 调用 `AIService.generateSpotStrategy(spotName, cityName, description)` 生成攻略
6. 返回 `{success, spotName, cityName, description, strategy, imageUrl}`
7. 异常兜底：返回友好错误提示

### 降级策略

- 识图失败 → "抱歉，无法识别这张图片中的景点，请尝试换一张清晰的照片"
- JSON 解析失败 → 将 AI 原始返回作为 description，用前端传的城市信息 fallback

## 前端设计

### FloatingAiAssistant.vue 改动

- 输入框旁新增 **图片上传按钮**（📷 图标）
- 支持三种上传方式：
  - 点击按钮选择本地文件（`<input type="file" accept="image/*">`)
  - 拖拽图片到聊天区域
  - 剪贴板粘贴图片（监听 paste 事件）
- 上传后消息气泡显示缩略图
- 发送时调用 `/api/ai/identify-spot`
- AI 回复 Markdown 渲染，包含攻略完整内容
- 用户可继续追问（复用现有 chat 端点）

### 消息格式

```json
{
  "role": "user",
  "content": "帮我看看这是哪个景点",
  "imageUrl": "https://oss-cn-beijing.aliyuncs.com/xxx.jpg"
}
```

消息气泡展示缩略图 + 文本，AI 回复展示结构化攻略。

## 文件清单

| 文件 | 改动类型 |
|------|----------|
| `AIService.java` | 新增 `identifySpot()` 方法 |
| `AIController.java` | 新增 `POST /api/ai/identify-spot` 端点 |
| `FloatingAiAssistant.vue` | 新增图片上传按钮、拖拽/粘贴支持、图片消息展示 |

## 注意事项

- qwen-vl-plus 支持通过 URL 传图，图片需在 OSS 上可公开访问
- 图片上传限制沿用现有多文件配置（单文件 max 10MB）
- 识图请求 timeout 设为 30s，比普通对话稍长
- 不新增 AI 缓存 — 图片识别结果不做缓存（相同图片可能性低）
