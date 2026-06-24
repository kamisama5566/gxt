package com.guangxi.guangxitravel.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class NotificationVO {
    private Long id;
    private String type;       // "system" or "interactive"
    private String title;
    private String content;
    private String icon;       // emoji or avatar
    private String triggerUser; // who triggered the interaction
    private LocalDateTime time;
    private Boolean isRead;
    private String link;       // optional: where to navigate on click
}
