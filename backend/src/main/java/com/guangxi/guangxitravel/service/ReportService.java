package com.guangxi.guangxitravel.service;

import com.guangxi.guangxitravel.entity.Report;
import com.guangxi.guangxitravel.mapper.ReportMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ReportService {
    
    @Autowired
    private ReportMapper reportMapper;
    
    public List<Report> getAllReports() {
        return reportMapper.findAll();
    }
    
    public List<Report> getPendingReports() {
        return reportMapper.findPending();
    }
    
    public Report getReportById(Long id) {
        return reportMapper.findById(id);
    }
    
    public Report createReport(Report report) {
        reportMapper.insert(report);
        return report;
    }
    
    public void handleReport(Long id, Integer status, String handleResult, Long handleUserId) {
        reportMapper.updateStatus(id, status, handleResult, handleUserId);
    }
    
    public void deleteReport(Long id) {
        reportMapper.deleteById(id);
    }
}
