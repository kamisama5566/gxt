package com.guangxi.guangxitravel.service;

import com.guangxi.guangxitravel.entity.*;
import com.guangxi.guangxitravel.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class NotificationService {

    @Autowired
    private AnnouncementMapper announcementMapper;

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private PostCommentMapper postCommentMapper;

    @Autowired
    private PostLikeMapper postLikeMapper;

    /**
     * 获取用户的通知列表（系统通知 + 互动消息）
     */
    public List<NotificationVO> getNotifications(Long userId) {
        List<NotificationVO> notifications = new ArrayList<>();

        // 1. 系统通知（公告）
        List<Announcement> announcements = announcementMapper.findPublished();
        for (Announcement a : announcements) {
            NotificationVO vo = new NotificationVO();
            vo.setId(a.getId());
            vo.setType("system");
            vo.setTitle(a.getTitle());
            vo.setContent(a.getContent());
            vo.setIcon(a.getType() != null && a.getType() == 1 ? "📢" : "📌");
            vo.setTime(a.getPublishTime());
            vo.setIsRead(false);
            vo.setLink("/announcements");
            notifications.add(vo);
        }

        // 2. 互动消息（评论和点赞）
        if (userId != null) {
            List<Post> myPosts = postMapper.findByUserId(userId);
            if (myPosts != null && !myPosts.isEmpty()) {
                List<Long> myPostIds = myPosts.stream().map(Post::getId).collect(Collectors.toList());

                // 2a. 我的帖子收到的新评论
                for (Long postId : myPostIds) {
                    List<PostComment> comments = postCommentMapper.findByPostId(postId);
                    if (comments != null) {
                        for (PostComment c : comments) {
                            if (!c.getUserId().equals(userId)) {
                                Post post = myPosts.stream().filter(p -> p.getId().equals(postId)).findFirst().orElse(null);
                                NotificationVO vo = new NotificationVO();
                                vo.setId(c.getId());
                                vo.setType("interactive");
                                vo.setTitle("新评论");
                                vo.setContent(c.getContent());
                                vo.setIcon("💬");
                                vo.setTriggerUser(c.getUsername());
                                vo.setTime(c.getCreateTime());
                                vo.setIsRead(false);
                                vo.setLink("/forum");
                                // 附加上去知道是哪个帖子
                                if (post != null && post.getContent() != null) {
                                    vo.setTitle("评论了你的帖子");
                                }
                                notifications.add(vo);
                            }
                        }
                    }
                }

                // 2b. 我的帖子收到的赞
                for (Long postId : myPostIds) {
                    List<PostLike> likes = postLikeMapper.findByPostId(postId);
                    if (likes != null) {
                        for (PostLike like : likes) {
                            if (!like.getUserId().equals(userId)) {
                                NotificationVO vo = new NotificationVO();
                                vo.setId(like.getId());
                                vo.setType("interactive");
                                vo.setTitle("赞了你的帖子");
                                vo.setContent("");
                                vo.setIcon("❤️");
                                vo.setTime(like.getCreateTime());
                                vo.setIsRead(false);
                                vo.setLink("/forum");
                                notifications.add(vo);
                            }
                        }
                    }
                }
            }
        }

        // 按时间倒序
        notifications.sort((a, b) -> {
            if (a.getTime() == null && b.getTime() == null) return 0;
            if (a.getTime() == null) return 1;
            if (b.getTime() == null) return -1;
            return b.getTime().compareTo(a.getTime());
        });

        return notifications;
    }

    /**
     * 获取未读通知数
     */
    public int getUnreadCount(Long userId) {
        // 简单实现：系统公告数 + 互动消息数
        List<Announcement> announcements = announcementMapper.findPublished();
        int count = announcements != null ? announcements.size() : 0;

        if (userId != null) {
            List<Post> myPosts = postMapper.findByUserId(userId);
            if (myPosts != null && !myPosts.isEmpty()) {
                for (Post post : myPosts) {
                    List<PostComment> comments = postCommentMapper.findByPostId(post.getId());
                    if (comments != null) {
                        count += (int) comments.stream().filter(c -> !c.getUserId().equals(userId)).count();
                    }
                    List<PostLike> likes = postLikeMapper.findByPostId(post.getId());
                    if (likes != null) {
                        count += (int) likes.stream().filter(l -> !l.getUserId().equals(userId)).count();
                    }
                }
            }
        }
        return count;
    }
}
