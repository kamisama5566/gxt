package com.guangxi.guangxitravel.controller;


import com.guangxi.guangxitravel.entity.Comment;
import com.guangxi.guangxitravel.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/comments")
public class CommentController {
    
    @Autowired
    private CommentService commentService;
    
    @GetMapping("/spot/{spotId}")
    public List<Comment> getCommentsBySpot(@PathVariable Long spotId) {
        return commentService.getCommentsBySpotId(spotId);
    }
    
    @GetMapping("/user/{userId}")
    public List<Comment> getCommentsByUser(@PathVariable Long userId) {
        return commentService.getCommentsByUserId(userId);
    }
    
    @GetMapping("/all")
    public List<Comment> getAllComments() {
        return commentService.getAllComments();
    }
    
    @PostMapping
    public ResponseEntity<?> addComment(@RequestBody Comment comment) {
        try {
            Comment newComment = commentService.addComment(comment);
            return ResponseEntity.ok(newComment);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @PutMapping("/{id}/audit")
    public ResponseEntity<?> auditComment(@PathVariable Long id, @RequestParam Integer status) {
        try {
            commentService.auditComment(id, status);
            return ResponseEntity.ok(Map.of("message", "审核成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteComment(@PathVariable Long id) {
        try {
            commentService.deleteComment(id);
            return ResponseEntity.ok(Map.of("message", "删除成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
