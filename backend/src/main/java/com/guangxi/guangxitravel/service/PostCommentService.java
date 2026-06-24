package com.guangxi.guangxitravel.service;

import com.guangxi.guangxitravel.entity.PostComment;
import com.guangxi.guangxitravel.mapper.PostCommentMapper;
import com.guangxi.guangxitravel.mapper.PostMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class PostCommentService {
    
    @Autowired
    private PostCommentMapper postCommentMapper;
    
    @Autowired
    private PostMapper postMapper;
    
    public List<PostComment> getCommentsByPostId(Long postId) {
        return postCommentMapper.findByPostId(postId);
    }
    
    public List<PostComment> getPendingComments() {
        return postCommentMapper.findPending();
    }
    
    @Transactional
    public PostComment addComment(PostComment comment) {
        postCommentMapper.insert(comment);
        postMapper.incrementCommentCount(comment.getPostId());
        return comment;
    }
    
    public void auditComment(Long id, Integer status) {
        postCommentMapper.updateStatus(id, status);
    }
    
    @Transactional
    public void deleteComment(Long id) {
        PostComment comment = postCommentMapper.findById(id);
        if (comment != null) {
            postMapper.decrementCommentCount(comment.getPostId());
        }
        postCommentMapper.deleteById(id);
    }
}
