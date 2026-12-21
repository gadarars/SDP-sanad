package com.sanad.model.social;

import java.util.concurrent.atomic.AtomicLong;

/**
 * ADAPTER PATTERN (Adaptee): a simulated X client with its own API, which the app cannot change.
 * It reports problems through status codes instead of exceptions. There is no real X account, so a post is only
 * given an id.
 */
public class XClient {
    public static final int CREATED = 201, FORBIDDEN = 403;
    private static final int MAX_LENGTH = 280;

    private final AtomicLong lastTweetId = new AtomicLong(System.currentTimeMillis() << 8);

    /** X's reply: the status code, plus the tweet id on success or the error on failure. */
    public record Response(int statusCode, String tweetId, String error) {
    }

    public Response createTweet(String status) {
        if (status == null || status.isBlank()) return new Response(FORBIDDEN, null, "Posts cannot be empty");
        if (status.length() > MAX_LENGTH)
            return new Response(FORBIDDEN, null, "Posts can be at most " + MAX_LENGTH + " characters");
        return new Response(CREATED, String.valueOf(lastTweetId.incrementAndGet()), null);
    }
}
