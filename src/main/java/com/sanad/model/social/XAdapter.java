package com.sanad.model.social;

/**
 * ADAPTER PATTERN (Adapter): lets the app post through XClient as a SocialMediaPublisher.
 */
public class XAdapter implements SocialMediaPublisher {
    private final XClient x;

    public XAdapter(XClient x) {
        this.x = x;
    }

    @Override
    public String getPlatform() {
        return "X";
    }

    /** Turns X's status-code reply into a post id, or into an exception when X refused the post. */
    @Override
    public String publish(String text) {
        XClient.Response response = x.createTweet(text);
        if (response.statusCode() != XClient.CREATED) throw new IllegalStateException(response.error());
        return response.tweetId();
    }
}
