---
name: amap-skill
description: "高德地图 (Amap) Web API 和 JS SDK 集成指南。涵盖后端 AmapService/AmapController、前端地图渲染、酒店/美食 POI 搜索、地理编码、IP 定位、驾车路线规划。适用场景: 添加地图功能、搜索周边设施、酒店搜索、坐标转换、路线规划。关键词: amap, 高德, 地图, 酒店, 美食, 地理编码, geocode, POI, 定位, 路线, 坐标, map, nearby, hotel, food, location, driving route。"
---

# 高德地图 (Amap) 集成指南

本项目深度集成了高德地图 Web API 和 JS SDK，为广西旅游应用提供地图、搜索和定位能力。

## 架构概览

```
前端 (Vue 3)                        后端 (Spring Boot)
─────────────                       ──────────────────
index.html                          AmapController.java
  └─ AMap JS SDK v2.0                  ├─ GET /api/map/geocode         → AmapService.getCoordinate()
SpotDetail.vue                         ├─ GET /api/map/nearby/food     → AmapService.searchNearbyFood()
  └─ AMap.Map / AMap.Marker            ├─ GET /api/map/nearby/hotel    → AmapService.searchNearbyHotel()
  └─ 调用 /api/map/* 端点              └─ GET /api/map/ip-location     → 直接调用 Amap IP API

                                       HotelService.java
                                         ├─ searchWithAmap()            → AmapService.searchHotels()
                                         ├─ getRecommendedFromAmap()    → AmapService.searchHotels()
                                         └─ searchNearby()              → AmapService.searchHotelsNearby()

                                       HotelController.java
                                         ├─ GET /api/hotels             → HotelService.searchWithAmap()
                                         ├─ GET /api/hotels/recommended → HotelService.getRecommendedFromAmap()
                                         └─ GET /api/hotels/nearby      → HotelService.searchNearby()
```

## API 密钥

项目使用两套独立的 Amap API Key：

| 类型 | Key | 用途 | 配置位置 |
|------|-----|------|----------|
| 服务端 (Web API) | `65fc812773f9b39d33f5d529bae63cd9` | 后端地理编码、POI 搜索、IP 定位 | [application.properties](backend/src/main/resources/application.properties#L28) |
| 客户端 (JS SDK) | `3ef0aa98a2b094d1a1153f4b365b6fcb` | 前端地图渲染、Marker 展示 | [index.html](frontend/index.html#L15) |

**规范**: 服务端 key 仅在后端使用，通过 `@Value("${amap.api.key}")` 注入。客户端 key 嵌入前端 HTML 中（作为 JS SDK URL 参数）。新增功能时按此原则选择正确的 key。

## 后端: AmapService

位置: [AmapService.java](backend/src/main/java/com/guangxi/guangxitravel/service/AmapService.java)

### 已封装的 API 方法

| 方法 | Amap API | 用途 |
|------|----------|------|
| `getCoordinate(address, city)` | `geocode/geo` | 地址→经纬度 |
| `getAddress(lng, lat)` | `geocode/regeo` | 经纬度→地址 |
| `searchNearby(keywords, location, radius)` | `place/text` | POI 文本搜索（通用） |
| `searchNearbyFood(location, radius)` | `place/text` | 附近美食 (keywords: 美食\|餐厅\|小吃) |
| `searchNearbyHotel(location, radius)` | `place/text` | 附近酒店 (keywords: 酒店\|宾馆\|住宿\|民宿) |
| `searchHotels(keyword, city, page, size)` | `place/text` (extensions=all) | 城市酒店搜索，含评分/价格/图片 |
| `searchHotelsNearby(location, radius, size)` | `place/text` (extensions=all) | 附近酒店搜索，含完整信息并按距离排序 |
| `getDrivingRoute(origin, destination)` | `direction/driving` | 驾车路线规划 |

### 技术实现细节

- **HTTP 客户端**: 使用 Java 11 内置 `java.net.http.HttpClient`（非 Spring RestTemplate）
- **JSON 解析**: Jackson `ObjectMapper` + `JsonNode` 手動解析
- **编码**: `URLEncoder.encode(value, StandardCharsets.UTF_8)` — 中文参数必须编码
- **返回类型**: `Map<String, Object>` 动态结构，方便转成 Hotel entity
- **错误处理**: 所有方法 catch Exception，打印 stack trace 并返回 null/空列表（不抛出异常）

### 酒店 POI 解析 (parseHotelPoi)

`searchHotels` 和 `searchHotelsNearby` 共用 `parseHotelPoi(JsonNode)` 解析 logic：
- 从 `biz_ext.rating` 或 `biz_ext.star[0]` 提取星级评分 → `starRating`
- 从 `biz_ext.lowest_price[0]` 或 `biz_ext.cost[0]` 提取最低价 → `minPrice`
- 从 `photos[].url` 提取图片列表 → `images` (逗号分隔)
- 从 `type` 字段的文本推断星级（"五星"/"四星"）作为兜底
- 生成 `bookingUrl`: `https://uri.amap.com/detail?poiid={amapId}`

## 后端: AmapController

位置: [AmapController.java](backend/src/main/java/com/guangxi/guangxitravel/controller/AmapController.java)

| 端点 | 参数 | 说明 |
|------|------|------|
| `GET /api/map/geocode` | `address`, `city` | 地理编码，失败时返回城市默认坐标 |
| `GET /api/map/nearby/food` | `location`, `radius`(默认3000) | 周边美食搜索 |
| `GET /api/map/nearby/hotel` | `location`, `radius`(默认3000) | 周边酒店搜索 |
| `GET /api/map/ip-location` | 无 | 基于请求 IP 定位 |

### 城市默认坐标兜底

Geocode 失败时，使用预设的广西主要城市坐标作为 fallback：
```
桂林: 110.290389,25.274214
阳朔: 110.493442,24.775311
南宁: 108.366543,22.817002
柳州: 109.415532,24.314597
北海: 109.119254,21.473343
```

添加新城市时，需要在前端 SpotDetail.vue 和后端 AmapController 两处同步更新坐标映射。

## 后端: HotelService 集成

位置: [HotelService.java](backend/src/main/java/com/guangxi/guangxitravel/service/HotelService.java)

HotelService 依赖 AmapService 提供三类酒店搜索：

### `searchWithAmap(keyword, cityId, minStar, maxPrice)`
- 调用 `amapService.searchHotels()` 获取实时酒店数据
- 通过 `mapToHotel()` 将 Amap 结果转换为 Hotel entity
- 在内存中按星级评分和价格过滤
- description 字段由 keytag + address + tel 拼接

### `getRecommendedFromAmap()`
- 调用 `searchWithAmap("推荐|豪华|精品|度假", null, null, null)`
- 纯关键词匹配，无地理位置限制

### `searchNearby(lng, lat, radius)`
- 调用 `amapService.searchHotelsNearby()` 
- 距离信息写入 `facilities` 字段（格式: "距你1.2km" / "距你500m"）
- 按距离由近到远排序（在 AmapService 中已排序）

## 前端: Amap JS SDK

位置: [index.html](frontend/index.html)

### SDK 加载策略
- 使用 DNS Prefetch + Preconnect 减少 TLS 握手延迟
- 使用 Preload hint 提前加载 JS SDK
- 在 `<body>` 顶部以 script 标签同步加载，确保进入景点详情时 SDK 已就绪

### 地图渲染 (SpotDetail.vue)

位置: [SpotDetail.vue](frontend/src/views/SpotDetail.vue)

- 容器: `<div id="amap-container">`
- 初始化: `new AMap.Map('amap-container', { zoom: 15 })`
- Marker: `new AMap.Marker({ position: [lng, lat], title })`
- 数据获取: 调用后端 `/api/map/geocode` 获取坐标，然后 `/api/map/nearby/food` 和 `/api/map/nearby/hotel` 获取周边 POI
- 智能回退策略（3 层）: Amap POI → AI 推荐 → 本地 Mock 数据
- 前端也维护了城市坐标硬编码 fallback（与后端保持同步）

## 新增 Amap 功能的规范

当需要添加新的高德地图功能时，遵循以下模式：

1. **后端新增 API 调用** → 在 `AmapService.java` 添加方法
   - 定义 URL 常量为 `https://restapi.amap.com/v3/{path}`
   - 使用现有 `httpClient` 实例（复用连接池）
   - 中文参数必须 `URLEncoder.encode(value, UTF_8)`
   - 检查 `response.get("status") == "1"` 判断成功
   - 返回 `Map<String, Object>` 方便前端消费

2. **后端暴露 REST 端点** → 在 `AmapController.java` 或对应业务 Controller 添加
   - 使用 `@CrossOrigin(origins = "*")` 允许前端跨域
   - Controller 方法打印请求日志便于调试

3. **前端调用** → 通过 `axios` / `fetch` 请求后端端点
   - 与现有 Vue 组件模式保持一致

4. **前端地图操作** → 使用 AMap JS SDK v2.0 API
   - SDK 已在 index.html 中全局加载，无需 import
   - 直接使用 `AMap.Map`, `AMap.Marker`, `AMap.Geolocation` 等全局变量

## 高德 API 参考

| API | 基础 URL | 文档 |
|-----|----------|------|
| 地理编码 | `https://restapi.amap.com/v3/geocode/geo` | [官方文档](https://lbs.amap.com/api/webservice/guide/api/georegeo) |
| 逆地理编码 | `https://restapi.amap.com/v3/geocode/regeo` | 同上 |
| POI 搜索 | `https://restapi.amap.com/v3/place/text` | [官方文档](https://lbs.amap.com/api/webservice/guide/api/search) |
| IP 定位 | `https://restapi.amap.com/v3/ip` | [官方文档](https://lbs.amap.com/api/webservice/guide/api/ipconfig) |
| 驾车路径 | `https://restapi.amap.com/v3/direction/driving` | [官方文档](https://lbs.amap.com/api/webservice/guide/api/direction) |
| JS SDK v2.0 | `https://webapi.amap.com/maps?v=2.0` | [官方文档](https://lbs.amap.com/api/javascript-api-v2/summary) |

## 注意事项

- **不要在前端暴露服务端 API Key**。服务端 key 在 `application.properties` 中，通过 Spring 注入；前端 key 在 `index.html` 中，仅用于 JS SDK。
- **Amap API 返回的 status 字段是字符串 "1" 而非整数 1**。
- **POI 搜索的 `extensions=all` 参数** 返回评分、图片、价格等详细数据（用于酒店搜索），其他场景使用默认 `extensions=base`。
- **坐标格式**: Amap 使用 `longitude,latitude` 格式（经度在前）。
- **城市搜索需加 `citylimit=true`** 以限制在指定城市范围内。
