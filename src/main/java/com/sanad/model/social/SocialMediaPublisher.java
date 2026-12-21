package com.sanad.model.social;

/**
 * ADAPTER PATTERN (Target): the one interface the app uses to post to any social media platform.
 */
public interface SocialMediaPublisher {
    /** The platform's display name, e.g. "Facebook". */
    String getPlatform();

    /** Posts {@code text} and returns the platform's id for the new post; throws if the platform refuses it. */
    String publish(String text);
}
