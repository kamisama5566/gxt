package com.guangxi.guangxitravel.service;



import com.guangxi.guangxitravel.entity.Comment;
import com.guangxi.guangxitravel.mapper.CommentMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CommentService {
    
    @Autowired
    private CommentMapper commentMapper;
    
    public List<Comment> getCommentsBySpotId(Long spotId) {
        return commentMapper.findBySpotId(spotId);
    }
    
    public List<Comment> getCommentsByUserId(Long userId) {
        return commentMapper.findByUserId(userId);
    }
    
    public List<Comment> getAllComments() {
        return commentMapper.findAll();
    }
    
    public Comment addComment(Comment comment) {
        comment.setStatus(0); // 默认待审核
        commentMapper.insert(comment);
        return comment;
    }
    
    public void auditComment(Long id, Integer status) {
        commentMapper.updateStatus(id, status);
    }
    
    public void deleteComment(Long id) {
        commentMapper.deleteById(id);
    }
}
