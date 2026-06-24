package com.guangxi.guangxitravel.controller;



import com.guangxi.guangxitravel.entity.Favorite;
import com.guangxi.guangxitravel.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {
    
    @Autowired
    private FavoriteService favoriteService;
    
    @GetMapping("/user/{userId}")
    public List<Favorite> getFavorites(@PathVariable Long userId) {
        return favoriteService.getFavoritesByUserId(userId);
    }
    
    @GetMapping("/check")
    public ResponseEntity<?> checkFavorite(@RequestParam Long userId, @RequestParam Long spotId) {
        boolean favorited = favoriteService.isFavorited(userId, spotId);
        return ResponseEntity.ok(Map.of("favorited", favorited));
    }
    
    @PostMapping
    public ResponseEntity<?> addFavorite(@RequestBody Map<String, Long> params) {
        try {
            Long userId = params.get("userId");
            Long spotId = params.get("spotId");
            favoriteService.addFavorite(userId, spotId);
            return ResponseEntity.ok(Map.of("message", "收藏成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @DeleteMapping
    public ResponseEntity<?> removeFavorite(@RequestParam Long userId, @RequestParam Long spotId) {
        try {
            favoriteService.removeFavorite(userId, spotId);
            return ResponseEntity.ok(Map.of("message", "取消收藏成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
