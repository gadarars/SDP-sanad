package com.sanad.view;

import com.sanad.controller.SocialMediaController;
import com.sanad.model.social.SocialPost;
import javafx.scene.control.Label;

import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAccessor;
import java.util.List;

/**
 * VIEW: list of posts made on social media (read only, so it has no form). Posts are made from the Events screen.
 */
public class SocialPostView extends CrudView<SocialPost> {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final SocialMediaController controller = new SocialMediaController();

    public SocialPostView() {
        super("Social media posts", "Post");
        table.setPlaceholder(new Label("Nothing posted yet. Announce an event from the Events screen."));
        table.getColumns().addAll(ViewUtil.<SocialPost>idCol(), ViewUtil.<SocialPost>col("Platform", "platform"),
                ViewUtil.<SocialPost>col("Post id", "postId"), ViewUtil.<SocialPost>col("Event", "eventName"),
                ViewUtil.<SocialPost>col("Text", "content"),
                ViewUtil.<SocialPost>col("Posted at", "postedAt", t -> TIME.format((TemporalAccessor) t)));
    }

    @Override
    protected List<SocialPost> load() {
        return controller.getAll();
    }

    @Override
    protected void fill(SocialPost p) {
    }

    @Override
    protected void clearForm() {
    }

    @Override
    protected void add() {
    }

    @Override
    protected void update(SocialPost p) {
    }

    @Override
    protected void delete(SocialPost p) {
    }

    @Override
    protected String describe(SocialPost p) {
        return "the " + p.getPlatform() + " post";
    }
}
