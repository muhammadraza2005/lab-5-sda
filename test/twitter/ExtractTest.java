package twitter;

import static org.junit.Assert.*;
import java.time.Instant;
import java.util.*;
import org.junit.Test;

public class ExtractTest {

    // Sample tweet times
    private static final Instant d1 = Instant.parse("2016-02-17T10:00:00Z");
    private static final Instant d2 = Instant.parse("2016-02-17T11:00:00Z");
    private static final Instant d3 = Instant.parse("2016-02-17T12:30:00Z");

    // Sample tweets
    private static final Tweet tweet1 = new Tweet(1, "alyssa", "is it reasonable to talk about rivest so much?", d1);
    private static final Tweet tweet2 = new Tweet(2, "bbitdiddle", "rivest talk in 30 minutes #hype", d2);
    private static final Tweet tweet3 = new Tweet(3, "mike", "@Alyssa let's meet at noon!", d3);
    private static final Tweet tweet4 = new Tweet(4, "dan", "contact me at dan@email.com @MIT", d3);

    /**
     * Ensures assertions are enabled.
     */
    @Test(expected = AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // should fail if assertions are enabled
    }

    /**
     * Test getTimespan() for two tweets with different times.
     */
    @Test
    public void testGetTimespanTwoTweets() {
        Timespan timespan = Extract.getTimespan(Arrays.asList(tweet1, tweet2));
        assertEquals("expected start", d1, timespan.getStart());
        assertEquals("expected end", d2, timespan.getEnd());
    }

    /**
     * Test getTimespan() for multiple tweets.
     */
    @Test
    public void testGetTimespanMultipleTweets() {
        Timespan timespan = Extract.getTimespan(Arrays.asList(tweet3, tweet1, tweet2));
        assertEquals("expected start", d1, timespan.getStart());
        assertEquals("expected end", d3, timespan.getEnd());
    }

    /**
     * Test getMentionedUsers() when there are no mentions.
     */
    @Test
    public void testGetMentionedUsersNoMention() {
        Set<String> mentionedUsers = Extract.getMentionedUsers(Arrays.asList(tweet1));
        assertTrue("expected empty set", mentionedUsers.isEmpty());
    }

    /**
     * Test getMentionedUsers() with one mention.
     */
    @Test
    public void testGetMentionedUsersOneMention() {
        Set<String> mentionedUsers = Extract.getMentionedUsers(Arrays.asList(tweet3));
        assertTrue("expected to contain alyssa", mentionedUsers.contains("alyssa"));
    }

    /**
     * Test getMentionedUsers() with invalid mentions (like email).
     */
    @Test
    public void testGetMentionedUsersInvalidEmail() {
        Set<String> mentionedUsers = Extract.getMentionedUsers(Arrays.asList(tweet4));
        assertTrue("should contain mit only", mentionedUsers.contains("mit"));
        assertEquals("only one valid mention", 1, mentionedUsers.size());
    }

    /**
     * Test case insensitivity of mentions.
     */
    @Test
    public void testGetMentionedUsersCaseInsensitive() {
        Tweet tweet5 = new Tweet(5, "john", "Hello @Raza and @raza", d2);
        Set<String> mentionedUsers = Extract.getMentionedUsers(Arrays.asList(tweet5));
        assertEquals("expected 1 mention ignoring case", 1, mentionedUsers.size());
        assertTrue("expected lowercase raza", mentionedUsers.contains("raza"));
    }
}
