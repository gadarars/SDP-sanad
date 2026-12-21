package com.sanad.model.social;

/**
 * ADAPTER PATTERN (Adapter): lets the app post through FacebookClient as a SocialMediaPublisher.
 */
public class FacebookAdapter implements SocialMediaPublisher {
    private static final String PAGE_ID = "sanad";

    private final FacebookClient facebook;

    public FacebookAdapter(FacebookClient facebook) {
        this.facebook = facebook;
    }

    @Override
    public String getPlatform() {
        return "Facebook";
    }

    /** Facebook needs the page to post on, and its post ids are written page_number. */
    @Override
    public String publish(String text) {
        return PAGE_ID + "_" + facebook.createPagePost(PAGE_ID, text);
    }
}
