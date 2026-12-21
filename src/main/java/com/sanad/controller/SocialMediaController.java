package com.sanad.controller;

import com.sanad.auth.Session;
import com.sanad.db.DatabaseConnection;
import com.sanad.model.event.Event;
import com.sanad.model.event.EventRepository;
import com.sanad.model.event.EventState;
import com.sanad.model.social.FacebookAdapter;
import com.sanad.model.social.FacebookClient;
import com.sanad.model.social.SocialMediaPublisher;
import com.sanad.model.social.SocialPost;
import com.sanad.model.social.SocialPostRepository;
import com.sanad.model.social.XAdapter;
import com.sanad.model.social.XClient;

import java.util.ArrayList;
import java.util.List;

/**
 * CONTROLLER: posts event announcements to social media and lists what was posted.
 * ADAPTER PATTERN (Client): works only with SocialMediaPublisher, never with a platform's own client.
 */
public class SocialMediaController {

    private static final List<SocialMediaPublisher> PUBLISHERS =
            List.of(new FacebookAdapter(new FacebookClient()), new XAdapter(new XClient()));

    public List<SocialPost> getAll() { return repo().findAll(); }

    public List<String> getPlatforms() {
        return PUBLISHERS.stream().map(SocialMediaPublisher::getPlatform).toList();
    }

    /**
     * Posts the event's announcement to each picked platform. A platform that fails does not stop the others;
     * if any failed, the exception says which posts went out and why the others did not.
     */
    public String announce(Event event, List<String> platforms) {
        Session.getInstance().requireManager();
        if (event == null) throw new IllegalArgumentException("Pick the event to announce");
        if (platforms == null || platforms.isEmpty()) throw new IllegalArgumentException("Pick at least one platform");
        Event e = events().findById(event.getId()).orElseThrow(() -> new IllegalArgumentException("Event not found"));
        if (!e.getAllowedActions().contains(EventState.CANCEL))
            throw new IllegalStateException(e.getName() + " is " + e.getStatus().toLowerCase() + " and cannot be announced");

        String text = announcement(e);
        List<String> posted = new ArrayList<>(), failed = new ArrayList<>();
        for (SocialMediaPublisher publisher : PUBLISHERS) {
            if (!platforms.contains(publisher.getPlatform())) continue;
            String postId;
            try {
                postId = publisher.publish(text);
            } catch (RuntimeException ex) {
                failed.add(publisher.getPlatform() + " (" + ex.getMessage() + ")");
                continue;
            }
            repo().add(new SocialPost(0, e.getId(), e.getName(), publisher.getPlatform(), text, postId, null));
            posted.add(publisher.getPlatform());
        }
        String summary = posted.isEmpty() ? "Nothing was posted" : "Posted to " + String.join(", ", posted);
        if (failed.isEmpty()) return summary;
        throw new IllegalStateException(summary + ". Failed on " + String.join(", ", failed));
    }

    private static String announcement(Event e) {
        return "Join us for " + e.getName() + (e.getDate() == null ? "" : " on " + e.getDate())
                + (e.getLocation() == null || e.getLocation().isBlank() ? "" : " at " + e.getLocation()) + "!";
    }

    private static SocialPostRepository repo() {
        return DatabaseConnection.getInstance().getJdbi().onDemand(SocialPostRepository.class);
    }

    private static EventRepository events() {
        return DatabaseConnection.getInstance().getJdbi().onDemand(EventRepository.class);
    }
}
