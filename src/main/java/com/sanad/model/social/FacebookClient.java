package com.sanad.model.social;

import java.util.concurrent.atomic.AtomicLong;

/**
 * ADAPTER PATTERN (Adaptee): a simulated Facebook client with its own API, which the app cannot change.
 * There is no real Facebook account, so a post is only given an id.
 */
public class FacebookClient {
    private final AtomicLong lastPostId = new AtomicLong(System.currentTimeMillis());

    /** Publishes {@code message} on the page and returns the new post's number on that page. */
    public long createPagePost(String pageId, String message) {
        if (message == null || message.isBlank()) throw new IllegalArgumentException("Facebook posts cannot be empty");
        return lastPostId.incrementAndGet();
    }
}
