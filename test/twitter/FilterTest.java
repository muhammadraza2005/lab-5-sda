/* Copyright (c) 2007-2016 MIT 6.005 course staff.
 * Redistribution of original or derived work requires permission of course staff.
 */
package twitter;

import static org.junit.Assert.*;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import org.junit.Test;

public class FilterTest {

    /*
     * Testing strategy:
     * 
     * For writtenBy():
     *  - tweets by one user, multiple users
     *  - username case sensitivity
     * 
     * For inTimespan():
     *  - tweets all before, all after, and within timespan
     *  - boundary conditions (start and end time)
     * 
     * For containing():
     *  - single word match
     *  - multiple words
     *  - case-insensitive search
     *  - word not found
     */

    private static final Instant d1 = Instant.parse("2016-02-17T10:00:00Z");
    private static final Instant d2 = Instant.parse("2016-02-17T11:00:00Z");
    private static final Instant d3 = Instant.parse("2016-02-17T12:00:00Z");

    private static final Tweet tweet1 = new Tweet(1, "alyssa", "is it reasonable to talk about rivest so much?", d1);
    private static final Tweet tweet2 = new Tweet(2, "bbitdiddle", "rivest talk in 30 minutes #hype", d2);
    private static final Tweet tweet3 = new Tweet(3, "Alyssa", "talk about something else", d3);

    @Test(expected = AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // enable assertions with VM argument: -ea
    }

    // ---------- writtenBy() Tests ----------
    @Test
    public void testWrittenBySingleUserMultipleTweets() {
        List<Tweet> writtenBy = Filter.writtenBy(Arrays.asList(tweet1, tweet2, tweet3), "alyssa");
        assertEquals("expected 2 tweets by alyssa", 2, writtenBy.size());
        assertTrue("expected list to contain tweet1", writtenBy.contains(tweet1));
        assertTrue("expected list to contain tweet3", writtenBy.contains(tweet3));
    }

    @Test
    public void testWrittenByNoMatch() {
        List<Tweet> writtenBy = Filter.writtenBy(Arrays.asList(tweet1, tweet2, tweet3), "charlie");
        assertTrue("expected empty list", writtenBy.isEmpty());
    }

    // ---------- inTimespan() Tests ----------
    @Test
    public void testInTimespanIncludesBoundaries() {
        Instant start = Instant.parse("2016-02-17T10:00:00Z");
        Instant end = Instant.parse("2016-02-17T11:00:00Z");
        List<Tweet> inTimespan = Filter.inTimespan(Arrays.asList(tweet1, tweet2, tweet3), new Timespan(start, end));
        assertEquals("expected 2 tweets within timespan", 2, inTimespan.size());
        assertTrue(inTimespan.contains(tweet1));
        assertTrue(inTimespan.contains(tweet2));
    }

    @Test
    public void testInTimespanNoResults() {
        Instant start = Instant.parse("2016-02-17T07:00:00Z");
        Instant end = Instant.parse("2016-02-17T08:00:00Z");
        List<Tweet> inTimespan = Filter.inTimespan(Arrays.asList(tweet1, tweet2, tweet3), new Timespan(start, end));
        assertTrue("expected empty list", inTimespan.isEmpty());
    }

    // ---------- containing() Tests ----------
    @Test
    public void testContainingSingleWord() {
        List<Tweet> containing = Filter.containing(Arrays.asList(tweet1, tweet2, tweet3), Arrays.asList("talk"));
        assertEquals("expected 3 tweets containing 'talk'", 3, containing.size());
    }

    @Test
    public void testContainingCaseInsensitive() {
        List<Tweet> containing = Filter.containing(Arrays.asList(tweet1, tweet2), Arrays.asList("RIVEST"));
        assertEquals("expected 2 tweets containing 'rivest'", 2, containing.size());
    }

    @Test
    public void testContainingNoMatch() {
        List<Tweet> containing = Filter.containing(Arrays.asList(tweet1, tweet2), Arrays.asList("banana"));
        assertTrue("expected empty list when no words found", containing.isEmpty());
    }
}
