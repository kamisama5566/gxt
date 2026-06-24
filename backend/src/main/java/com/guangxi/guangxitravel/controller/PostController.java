package com.guangxi.guangxitravel.controller;

import com.guangxi.guangxitravel.entity.Post;
import com.guangxi.guangxitravel.entity.PostComment;
import com.guangxi.guangxitravel.entity.PostFavorite;
import com.guangxi.guangxitravel.service.PostService;
import com.guangxi.guangxitravel.service.PostCommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/posts")
@CrossOrigin(origins = "*")
public class PostController {
    
    @Autowired
    private PostService postService;
    
    @Autowired
    private PostCommentService postCommentService;
    
    @GetMapping
    public List<Post> getAllPosts(
            @RequestParam(required = false, defaultValue = "1") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            @RequestParam(required = false, defaultValue = "hot") String tab,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String tag) {
        return postService.getPosts(page, size, tab, keyword, tag);
    }
    
    @GetMapping("/user/{userId}")
    public List<Post> getPostsByUser(@PathVariable Long userId) {
        return postService.getPostsByUserId(userId);
    }
    
    @GetMapping("/{id}")
    public Post getPostById(@PathVariable Long id) {
        return postService.getPostById(id);
    }
    
    @PostMapping
    public ResponseEntity<?> createPost(@RequestBody Post post) {
        try {
            Post newPost = postService.createPost(post);
            return ResponseEntity.ok(newPost);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @PostMapping("/{id}/like")
    public ResponseEntity<?> toggleLike(@PathVariable Long id, @RequestParam Long userId) {
        try {
            boolean liked = postService.toggleLike(id, userId);
            Map<String, Object> result = new HashMap<>();
            result.put("liked", liked);
            result.put("message", liked ? "点赞成功" : "取消点赞成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @DeleteMapping("/{id}/like")
    public ResponseEntity<?> removeLike(@PathVariable Long id, @RequestParam Long userId) {
        try {
            postService.removeLike(id, userId);
            return ResponseEntity.ok(Map.of("message", "取消点赞成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @GetMapping("/{id}/like/status")
    public ResponseEntity<?> getLikeStatus(@PathVariable Long id, @RequestParam Long userId) {
        try {
            boolean liked = postService.isLiked(id, userId);
            return ResponseEntity.ok(Map.of("liked", liked));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @PostMapping("/{id}/favorite")
    public ResponseEntity<?> toggleFavorite(@PathVariable Long id, @RequestParam Long userId) {
        try {
            boolean favorited = postService.toggleFavorite(id, userId);
            Map<String, Object> result = new HashMap<>();
            result.put("favorited", favorited);
            result.put("message", favorited ? "收藏成功" : "取消收藏成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @DeleteMapping("/{id}/favorite")
    public ResponseEntity<?> removeFavorite(@PathVariable Long id, @RequestParam Long userId) {
        try {
            postService.removeFavorite(id, userId);
            return ResponseEntity.ok(Map.of("message", "取消收藏成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @GetMapping("/{id}/favorite/status")
    public ResponseEntity<?> getFavoriteStatus(@PathVariable Long id, @RequestParam Long userId) {
        try {
            boolean favorited = postService.isFavorited(id, userId);
            return ResponseEntity.ok(Map.of("favorited", favorited));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @GetMapping("/user/{userId}/favorites")
    public List<PostFavorite> getUserFavorites(@PathVariable Long userId) {
        return postService.getUserFavorites(userId);
    }

    @GetMapping("/liked/{userId}")
    public List<Post> getLikedPosts(@PathVariable Long userId) {
        return postService.getLikedPosts(userId);
    }

    @GetMapping("/commented/{userId}")
    public List<Post> getCommentedPosts(@PathVariable Long userId) {
        return postService.getCommentedPosts(userId);
    }
    
    @PutMapping("/{id}/hide")
    public ResponseEntity<?> hidePost(@PathVariable Long id) {
        try {
            postService.hidePost(id);
            return ResponseEntity.ok(Map.of("message", "隐藏成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @GetMapping("/{id}/comments")
    public List<PostComment> getPostComments(@PathVariable Long id) {
        return postCommentService.getCommentsByPostId(id);
    }
    
    @PostMapping("/{id}/comments")
    public ResponseEntity<?> addPostComment(@PathVariable Long id, @RequestBody PostComment comment) {
        try {
            comment.setPostId(id);
            PostComment newComment = postCommentService.addComment(comment);
            return ResponseEntity.ok(newComment);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePost(@PathVariable Long id) {
        try {
            postService.deletePost(id);
            return ResponseEntity.ok(Map.of("message", "删除成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/hot-searches")
    public List<Map<String, Object>> getHotSearches() {
        return postService.getHotSearches();
    }

    @PostMapping("/search-log")
    public ResponseEntity<?> logSearch(@RequestBody Map<String, Object> body) {
        String keyword = (String) body.get("keyword");
        Object userIdObj = body.get("userId");
        Long userId = null;
        if (userIdObj != null) {
            userId = userIdObj instanceof Integer ? ((Integer) userIdObj).longValue() : (Long) userIdObj;
        }
        postService.logSearch(keyword, userId);
        return ResponseEntity.ok(Map.of("ok", true));
    }
}
