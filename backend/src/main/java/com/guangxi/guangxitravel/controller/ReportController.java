package com.guangxi.guangxitravel.controller;

import com.guangxi.guangxitravel.entity.Report;
import com.guangxi.guangxitravel.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin(origins = "*")
public class ReportController {
    
    @Autowired
    private ReportService reportService;
    
    @GetMapping
    public List<Report> getAllReports() {
        return reportService.getAllReports();
    }
    
    @GetMapping("/pending")
    public List<Report> getPendingReports() {
        return reportService.getPendingReports();
    }
    
    @GetMapping("/{id}")
    public Report getReportById(@PathVariable Long id) {
        return reportService.getReportById(id);
    }
    
    @PostMapping
    public ResponseEntity<?> createReport(@RequestBody Report report) {
        try {
            Report newReport = reportService.createReport(report);
            return ResponseEntity.ok(newReport);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @PutMapping("/{id}/handle")
    public ResponseEntity<?> handleReport(@PathVariable Long id, 
                                          @RequestParam Integer status,
                                          @RequestParam String handleResult,
                                          @RequestParam Long handleUserId) {
        try {
            reportService.handleReport(id, status, handleResult, handleUserId);
            return ResponseEntity.ok(Map.of("message", "处理成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteReport(@PathVariable Long id) {
        try {
            reportService.deleteReport(id);
            return ResponseEntity.ok(Map.of("message", "删除成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
