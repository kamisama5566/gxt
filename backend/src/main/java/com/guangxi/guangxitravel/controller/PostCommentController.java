package com.guangxi.guangxitravel.controller;

import com.guangxi.guangxitravel.entity.PostComment;
import com.guangxi.guangxitravel.service.PostCommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/post-comments")
@CrossOrigin(origins = "*")
public class PostCommentController {
    
    @Autowired
    private PostCommentService postCommentService;
    
    @GetMapping("/post/{postId}")
    public List<PostComment> getCommentsByPost(@PathVariable Long postId) {
        return postCommentService.getCommentsByPostId(postId);
    }
    
    @GetMapping("/pending")
    public List<PostComment> getPendingComments() {
        return postCommentService.getPendingComments();
    }
    
    @PostMapping
    public ResponseEntity<?> addComment(@RequestBody PostComment comment) {
        try {
            PostComment newComment = postCommentService.addComment(comment);
            return ResponseEntity.ok(newComment);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @PutMapping("/{id}/audit")
    public ResponseEntity<?> auditComment(@PathVariable Long id, @RequestParam Integer status) {
        try {
            postCommentService.auditComment(id, status);
            return ResponseEntity.ok(Map.of("message", "审核成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteComment(@PathVariable Long id) {
        try {
            postCommentService.deleteComment(id);
            return ResponseEntity.ok(Map.of("message", "删除成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
