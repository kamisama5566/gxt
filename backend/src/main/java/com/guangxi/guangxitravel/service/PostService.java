package com.guangxi.guangxitravel.service;

import com.guangxi.guangxitravel.entity.Post;
import com.guangxi.guangxitravel.entity.SearchLog;
import com.guangxi.guangxitravel.mapper.PostMapper;
import com.guangxi.guangxitravel.mapper.PostLikeMapper;
import com.guangxi.guangxitravel.mapper.PostFavoriteMapper;
import com.guangxi.guangxitravel.mapper.PostCommentMapper;
import com.guangxi.guangxitravel.mapper.SearchLogMapper;
import com.guangxi.guangxitravel.entity.PostLike;
import com.guangxi.guangxitravel.entity.PostFavorite;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class PostService {
    
    @Autowired
    private PostMapper postMapper;
    
    @Autowired
    private PostLikeMapper postLikeMapper;
    
    @Autowired
    private PostFavoriteMapper postFavoriteMapper;

    @Autowired
    private PostCommentMapper postCommentMapper;

    @Autowired
    private SearchLogMapper searchLogMapper;
    
    public List<Post> getAllPosts() {
        return postMapper.findAll(50);
    }
    
    public List<Post> getPosts(int page, int size, String tab, String keyword, String tag) {
        int offset = (page - 1) * size;
        return postMapper.findWithFilters(page, size, tab, keyword, tag, offset);
    }
    
    public List<Post> getPostsByUserId(Long userId) {
        return postMapper.findByUserId(userId);
    }
    
    public Post getPostById(Long id) {
        return postMapper.findById(id);
    }
    
    public Post createPost(Post post) {
        String videos = post.getVideos();
        post.setVideos(null);
        postMapper.insert(post);
        if (videos != null && !videos.isEmpty()) {
            try {
                postMapper.updateVideos(post.getId(), videos);
                post.setVideos(videos);
            } catch (Exception e) {
                System.err.println("视频字段保存失败（可能videos列尚未创建）: " + e.getMessage());
            }
        }
        return post;
    }
    
    @Transactional
    public boolean toggleLike(Long postId, Long userId) {
        PostLike existing = postLikeMapper.findByPostIdAndUserId(postId, userId);
        if (existing != null) {
            // 取消点赞
            postLikeMapper.deleteByPostIdAndUserId(postId, userId);
            postMapper.decrementLikeCount(postId);
            return false;
        } else {
            // 点赞
            PostLike like = new PostLike();
            like.setPostId(postId);
            like.setUserId(userId);
            postLikeMapper.insert(like);
            postMapper.incrementLikeCount(postId);
            return true;
        }
    }
    
    public boolean isLiked(Long postId, Long userId) {
        return postLikeMapper.findByPostIdAndUserId(postId, userId) != null;
    }
    
    @Transactional
    public void removeLike(Long postId, Long userId) {
        PostLike existing = postLikeMapper.findByPostIdAndUserId(postId, userId);
        if (existing != null) {
            postLikeMapper.deleteByPostIdAndUserId(postId, userId);
            postMapper.decrementLikeCount(postId);
        }
    }
    
    @Transactional
    public boolean toggleFavorite(Long postId, Long userId) {
        PostFavorite existing = postFavoriteMapper.findByPostIdAndUserId(postId, userId);
        if (existing != null) {
            // 取消收藏
            postFavoriteMapper.deleteByPostIdAndUserId(postId, userId);
            postMapper.decrementFavoriteCount(postId);
            return false;
        } else {
            // 收藏
            PostFavorite favorite = new PostFavorite();
            favorite.setPostId(postId);
            favorite.setUserId(userId);
            postFavoriteMapper.insert(favorite);
            postMapper.incrementFavoriteCount(postId);
            return true;
        }
    }
    
    public boolean isFavorited(Long postId, Long userId) {
        return postFavoriteMapper.findByPostIdAndUserId(postId, userId) != null;
    }
    
    @Transactional
    public void removeFavorite(Long postId, Long userId) {
        PostFavorite existing = postFavoriteMapper.findByPostIdAndUserId(postId, userId);
        if (existing != null) {
            postFavoriteMapper.deleteByPostIdAndUserId(postId, userId);
            postMapper.decrementFavoriteCount(postId);
        }
    }
    
    public List<PostFavorite> getUserFavorites(Long userId) {
        return postFavoriteMapper.findByUserId(userId);
    }
    
    public void hidePost(Long id) {
        postMapper.updateStatus(id, 1);
    }
    
    public void deletePost(Long id) {
        postMapper.deletePost(id);
    }

    /**
     * Real trending algorithm:
     *   score = base_score × velocity_boost
     *   base_score = Σ e^(-λ × hoursAgo)  per event, λ = ln(2)/24 (24h half-life)
     *   velocity_boost = 1 + 2 × √(recent_6h / recent_7d)
     * Cold-start fallback: when no search logs exist, derive from post spot names.
     */
    public List<Map<String, Object>> getHotSearches() {
        List<Map<String, Object>> results = new java.util.ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        List<Map<String, Object>> stats;
        try {
            stats = searchLogMapper.getTrendingStats(30);
        } catch (Exception e) {
            // search_log table may not exist yet — fall back to cold start
            return coldStartFromPosts();
        }

        if (stats == null || stats.isEmpty()) {
            return coldStartFromPosts();
        }

        // Compute time-decay scores in Java
        List<Map<String, Object>> scored = new java.util.ArrayList<>();
        for (Map<String, Object> row : stats) {
            String keyword = (String) row.get("keyword");
            long recent6h = toLong(row.get("recent_6h"));
            long recent7d = toLong(row.get("recent_7d"));
            long uniqueUsers = toLong(row.get("unique_users"));
            Object lastSearchObj = row.get("last_search");

            // Base score: count with unique-user boost
            double baseScore = recent7d * Math.log(2 + uniqueUsers);

            // Velocity boost: ratio of recent 6h to 7d, suppressed by sqrt
            double velocityRatio = (recent7d > 0) ? (double) recent6h / recent7d : 0;
            double velocityBoost = 1.0 + 2.0 * Math.sqrt(velocityRatio);

            // Recency decay: exponential decay on last search time
            double recencyDecay = 1.0;
            if (lastSearchObj != null) {
                LocalDateTime lastSearch = toLocalDateTime(lastSearchObj);
                double hoursAgo = Duration.between(lastSearch, now).toSeconds() / 3600.0;
                double lambda = Math.log(2) / 24.0; // half-life = 24h
                recencyDecay = Math.exp(-lambda * Math.max(0, hoursAgo));
            }

            double score = baseScore * velocityBoost * recencyDecay;

            Map<String, Object> item = new java.util.HashMap<>();
            item.put("keyword", keyword);
            item.put("score", Math.round(score * 100.0) / 100.0);
            item.put("count", recent7d);
            item.put("recent", recent6h);
            item.put("users", uniqueUsers);
            scored.add(item);
        }

        scored.sort((a, b) -> Double.compare((Double) b.get("score"), (Double) a.get("score")));

        for (int i = 0; i < Math.min(scored.size(), 10); i++) {
            Map<String, Object> item = scored.get(i);
            item.put("rank", i + 1);
            results.add(item);
        }

        return results;
    }

    private List<Map<String, Object>> coldStartFromPosts() {
        List<Map<String, Object>> results = new java.util.ArrayList<>();
        java.util.Map<String, Integer> keywordCount = new java.util.LinkedHashMap<>();

        List<Map<String, Object>> spotStats = postMapper.findHotSpotNames(10);
        for (Map<String, Object> row : spotStats) {
            String name = (String) row.get("spot_name");
            int cnt = toInt(row.get("cnt"));
            keywordCount.merge(name, cnt, Integer::sum);
        }

        List<Post> recentPosts = postMapper.findAll(50);
        String[] knownPlaces = {
            "涠洲岛", "银滩", "黄果树瀑布", "荔波小七孔", "西江千户苗寨", "梵净山",
            "青岩古镇", "天河潭", "亚木沟", "织金洞", "桂林漓江", "阳朔西街",
            "德天瀑布", "北海老街", "龙脊梯田", "遇龙河", "象鼻山", "青秀山",
            "两江四湖", "靖江王府", "独秀峰", "龙胜温泉", "八角寨", "猫儿山",
            "程阳八寨", "三江风雨桥", "黄姚古镇", "姑婆山", "大新明仕田园", "通灵大峡谷"
        };
        for (Post post : recentPosts) {
            if (post.getContent() != null) {
                for (String place : knownPlaces) {
                    if (post.getContent().contains(place)) {
                        keywordCount.merge(place, 1, Integer::sum);
                    }
                }
            }
        }

        java.util.List<Map.Entry<String, Integer>> sorted = new java.util.ArrayList<>(keywordCount.entrySet());
        sorted.sort((a, b) -> b.getValue().compareTo(a.getValue()));

        for (int i = 0; i < Math.min(sorted.size(), 10); i++) {
            Map<String, Object> item = new java.util.HashMap<>();
            item.put("keyword", sorted.get(i).getKey());
            item.put("count", sorted.get(i).getValue());
            item.put("rank", i + 1);
            item.put("score", (double) sorted.get(i).getValue());
            results.add(item);
        }

        return results;
    }

    public void logSearch(String keyword, Long userId) {
        if (keyword == null || keyword.trim().isEmpty()) return;
        try {
            SearchLog log = new SearchLog();
            log.setKeyword(keyword.trim());
            log.setUserId(userId);
            searchLogMapper.insert(log);
        } catch (Exception e) {
            System.err.println("[HotSearch] 搜索日志写入失败，search_log 表可能未创建: " + e.getMessage());
        }
    }

    private long toLong(Object obj) {
        if (obj == null) return 0;
        if (obj instanceof Long) return (Long) obj;
        if (obj instanceof Integer) return ((Integer) obj).longValue();
        return Long.parseLong(obj.toString());
    }

    private int toInt(Object obj) {
        if (obj == null) return 0;
        if (obj instanceof Integer) return (Integer) obj;
        if (obj instanceof Long) return ((Long) obj).intValue();
        return Integer.parseInt(obj.toString());
    }

    private LocalDateTime toLocalDateTime(Object obj) {
        if (obj == null) return null;
        if (obj instanceof LocalDateTime) return (LocalDateTime) obj;
        if (obj instanceof java.sql.Timestamp) return ((java.sql.Timestamp) obj).toLocalDateTime();
        return null;
    }

    public List<Post> getLikedPosts(Long userId) {
        List<Long> postIds = postLikeMapper.findPostIdsByUserId(userId);
        if (postIds.isEmpty()) return List.of();
        return postMapper.findByIds(postIds);
    }

    public List<Post> getCommentedPosts(Long userId) {
        List<Long> postIds = postCommentMapper.findPostIdsByUserId(userId);
        if (postIds.isEmpty()) return List.of();
        return postMapper.findByIds(postIds);
    }
}
