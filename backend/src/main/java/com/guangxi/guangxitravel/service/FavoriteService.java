package com.guangxi.guangxitravel.service;



import com.guangxi.guangxitravel.entity.Favorite;
import com.guangxi.guangxitravel.mapper.FavoriteMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class FavoriteService {
    
    @Autowired
    private FavoriteMapper favoriteMapper;
    
    public List<Favorite> getFavoritesByUserId(Long userId) {
        return favoriteMapper.findByUserId(userId);
    }
    
    public boolean isFavorited(Long userId, Long spotId) {
        return favoriteMapper.findByUserIdAndSpotId(userId, spotId) != null;
    }
    
    public void addFavorite(Long userId, Long spotId) {
        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setSpotId(spotId);
        favoriteMapper.insert(favorite);
    }
    
    public void removeFavorite(Long userId, Long spotId) {
        favoriteMapper.deleteByUserIdAndSpotId(userId, spotId);
    }
}
