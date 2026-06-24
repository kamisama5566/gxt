# AI 人物风景合成 — 设计文档

## 目标

用户上传一张人物照 + 一张风景照，选择人物在风景中的位置，输入 Prompt 描述，AI 自动将人物合成到风景中，追求真实光影效果。

## 技术方案

- **人体分割**: 阿里云视觉智能开放平台 `SegmentBody` API（复用 OSS 的 AK/SK 鉴权）
- **合成处理**: 服务端 Java 将抠出的人物按位置/比例合成到风景图
- **光影精修**: DashScope 通义万相 `wanx-image-editing` 对合成结果进行光影融合
- **图片存储**: 复用现有 `FileUploadService` 上传至 Aliyun OSS

## 合成流程

```
1. 前端上传人物照 + 风景照 → OSS 获取 URL
2. 用户选择位置 (x%, y%) + 缩放比例 + Prompt 描述
3. 后端:
   a. 调用 SegmentBody API → 获取人物透明图 (PNG base64)
   b. 下载风景原图到内存
   c. 计算人物在风景中的坐标（根据 position x/y/scale）
   d. Java BufferedImage 将人物叠加到风景上
   e. 分析风景亮度分布，对人物做简单的亮度/色温匹配
   f. 调用通义万相 wanx-image-editing → 光影融合精修
   g. 上传合成结果到 OSS
4. 返回合成图 URL 给前端展示
```

## 后端设计

### 新增 Service: ImageCompositeService

```java
@Service
public class ImageCompositeService {
    // 人体分割
    byte[] segmentBody(String imageUrl);
    // 合成（含色温匹配）
    BufferedImage composite(BufferedImage scene, byte[] personPng, 
                            double posX, double posY, double scale);
    // 光影融合（通义万相）
    String polishWithWanx(String compositeUrl, String prompt);
    // 主方法
    String compositePersonIntoScene(String personUrl, String sceneUrl,
                                    CompositeRequest req);
}
```

### 新增 Controller: ImageCompositeController 或扩展 ImageController

```
POST /api/image/composite
Content-Type: multipart/form-data
参数:
  - personImage: MultipartFile (人物照)
  - sceneImage: MultipartFile (风景照)
  - positionX: double (0.0~1.0, 人物中心在风景中的 x 比例)
  - positionY: double (0.0~1.0, 人物中心在风景中的 y 比例)
  - scale: double (0.3~2.0, 人物缩放比例, 默认 1.0)
  - prompt: String (光影/合成描述, 如"夕阳逆光，自然站立，半身")
```

返回:
```json
{
  "success": true,
  "compositeUrl": "https://oss-cn-beijing.aliyuncs.com/...",
  "personUrl": "...",
  "sceneUrl": "..."
}
```

### 阿里云视觉智能 SDK

- Maven 依赖: `com.aliyun:aliyun-java-sdk-visionai`
- 鉴权: 复用 `application.properties` 中的 `aliyun.oss.accessKeyId` / `aliyun.oss.accessKeySecret`
- Region: 与 OSS 一致 (`cn-beijing`)

## 前端设计

### 新增页面: ImageComposite.vue

路由: `/composite`

页面布局 (三栏):
- **左栏**: 人物照上传区 (支持拖拽/粘贴/点击)
- **中栏**: 风景照上传区 + 人物位置标记 (可拖拽调整)
- **右栏**: Prompt 输入 + 生成按钮 + 结果展示

交互流程:
1. 上传人物照 → 左栏显示预览
2. 上传风景照 → 中栏显示预览，中心出现可拖拽的人物位置标记
3. 拖拽调整位置 + 滑块调整缩放比例
4. 输入 Prompt
5. 点击「生成」→ 显示进度动画 → 展示合成结果
6. 不满意可调整参数重试

## 降级策略

- SegmentBody 失败 → 返回错误提示，建议换一张人物清晰的照片
- 光影融合失败 → 返回 Java 合成的原始版本（无 AI 精修，但可用）
- 整体失败 → 返回友好错误提示

## 文件清单

| 文件 | 改动类型 |
|------|----------|
| `pom.xml` | 新增 `aliyun-java-sdk-visionai` 依赖 |
| `application.properties` | 新增 visionai 相关配置 |
| `ImageCompositeService.java` | 新建 — 合成核心逻辑 |
| `ImageController.java` | 新增 `POST /api/image/composite` 端点 |
| `ImageComposite.vue` | 新建 — 合成交互页面 |
| `router/index.js` | 添加 `/composite` 路由 |

## 注意事项

- 人物照建议上半身/全身清晰照，避免复杂背景
- 风景照建议高清宽幅，分辨率尽量 > 1024px
- SegmentBody API 免费额度 1000次/月
- 通义万相图像编辑有 QPS 限制，需控制并发
- 位置参数 x/y 使用百分比 (0.0~1.0)，前端转换为像素坐标后传给后端
