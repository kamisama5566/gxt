package com.guangxi.guangxitravel.mapper;

import com.guangxi.guangxitravel.entity.SearchLog;
import org.apache.ibatis.annotations.*;
import java.util.List;
import java.util.Map;

@Mapper
public interface SearchLogMapper {

    @Insert("INSERT INTO search_log(keyword, user_id, create_time) VALUES(#{keyword}, #{userId}, NOW(3))")
    int insert(SearchLog log);

    @Select("SELECT keyword, COUNT(*) as total, COUNT(DISTINCT user_id) as unique_users, " +
            "SUM(CASE WHEN create_time >= DATE_SUB(NOW(), INTERVAL 6 HOUR) THEN 1 ELSE 0 END) as recent_6h, " +
            "SUM(CASE WHEN create_time >= DATE_SUB(NOW(), INTERVAL 24 HOUR) THEN 1 ELSE 0 END) as recent_24h, " +
            "SUM(CASE WHEN create_time >= DATE_SUB(NOW(), INTERVAL 7 DAY) THEN 1 ELSE 0 END) as recent_7d, " +
            "MAX(create_time) as last_search " +
            "FROM search_log " +
            "WHERE create_time >= DATE_SUB(NOW(), INTERVAL 7 DAY) " +
            "GROUP BY keyword " +
            "ORDER BY recent_24h DESC " +
            "LIMIT #{limit}")
    List<Map<String, Object>> getTrendingStats(@Param("limit") int limit);

    @Select("SELECT keyword, create_time FROM search_log WHERE create_time >= DATE_SUB(NOW(), INTERVAL 7 DAY) ORDER BY create_time DESC LIMIT #{limit}")
    List<Map<String, Object>> getRecentSearches(@Param("limit") int limit);
}
