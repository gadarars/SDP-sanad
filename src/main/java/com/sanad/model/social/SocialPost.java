package com.sanad.model.social;

import java.time.LocalDateTime;

/**
 * MODEL: one post made on a social media platform.
 */
public class SocialPost {
    private int id;
    private Integer eventId;
    private String eventName;
    private String platform;
    private String content;
    private String postId;
    private LocalDateTime postedAt;

    public SocialPost(int id, Integer eventId, String eventName, String platform, String content, String postId,
                      LocalDateTime postedAt) {
        this.id = id;
        this.eventId = eventId;
        this.eventName = eventName;
        this.platform = platform;
        this.content = content;
        this.postId = postId;
        this.postedAt = postedAt;
    }

    public int getId() {
        return id;
    }

    public Integer getEventId() {
        return eventId;
    }

    public String getEventName() {
        return eventName;
    }

    public String getPlatform() {
        return platform;
    }

    public String getContent() {
        return content;
    }

    public String getPostId() {
        return postId;
    }

    public LocalDateTime getPostedAt() {
        return postedAt;
    }
}
