-- Every post made on a social media platform. A post stays listed when its event is deleted.
CREATE TABLE social_posts
(
    id        INT AUTO_INCREMENT PRIMARY KEY,
    event_id  INT          NULL,
    platform  VARCHAR(20)  NOT NULL,
    content   TEXT         NOT NULL,
    post_id   VARCHAR(100) NOT NULL,
    posted_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_social_posts_event FOREIGN KEY (event_id) REFERENCES events (id) ON DELETE SET NULL
);
