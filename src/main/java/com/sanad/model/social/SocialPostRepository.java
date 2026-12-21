package com.sanad.model.social;

import org.jdbi.v3.sqlobject.config.RegisterConstructorMapper;
import org.jdbi.v3.sqlobject.customizer.BindBean;
import org.jdbi.v3.sqlobject.statement.SqlQuery;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;

import java.util.List;

/** MODEL: database access for social media posts. */
@RegisterConstructorMapper(SocialPost.class)
public interface SocialPostRepository {

    @SqlUpdate("INSERT INTO social_posts(event_id, platform, content, post_id) VALUES(:eventId, :platform, :content, :postId)")
    void add(@BindBean SocialPost p);

    @SqlQuery("SELECT p.id, p.event_id, e.name AS event_name, p.platform, p.content, p.post_id, p.posted_at "
            + "FROM social_posts p LEFT JOIN events e ON e.id = p.event_id ORDER BY p.posted_at DESC, p.id DESC")
    List<SocialPost> findAll();
}
