package com.guangxi.guangxitravel.service;



import com.guangxi.guangxitravel.entity.Announcement;
import com.guangxi.guangxitravel.mapper.AnnouncementMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class AnnouncementService {
    
    @Autowired
    private AnnouncementMapper announcementMapper;
    
    public List<Announcement> getPublishedAnnouncements() {
        return announcementMapper.findPublished();
    }
    
    public List<Announcement> getAllAnnouncements() {
        return announcementMapper.findAll();
    }
    
    public Announcement getAnnouncementById(Long id) {
        return announcementMapper.findById(id);
    }
    
    public Announcement createAnnouncement(Announcement announcement) {
        announcementMapper.insert(announcement);
        return announcement;
    }
    
    public Announcement updateAnnouncement(Announcement announcement) {
        announcementMapper.update(announcement);
        return announcement;
    }
    
    public void deleteAnnouncement(Long id) {
        announcementMapper.deleteById(id);
    }
}
