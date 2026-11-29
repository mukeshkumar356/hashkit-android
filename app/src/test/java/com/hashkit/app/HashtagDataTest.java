package com.hashkit.app;

import org.junit.Test;
import static org.junit.Assert.*;

public class HashtagDataTest {

    @Test
    public void sanitizeKeyword_stripsLeadingHash() {
        assertEquals("travel", HashtagData.sanitizeKeyword("#travel"));
        assertEquals("travel", HashtagData.sanitizeKeyword("##Travel"));
    }

    @Test
    public void sanitizeKeyword_removesSpacesAndPunctuation() {
        assertEquals("newyorkcity", HashtagData.sanitizeKeyword("  New York, City! "));
        assertEquals("my_tag2", HashtagData.sanitizeKeyword("my_tag-2"));
    }

    @Test
    public void sanitizeKeyword_emptyWhenNothingUsable() {
        assertEquals("", HashtagData.sanitizeKeyword("#"));
        assertEquals("", HashtagData.sanitizeKeyword(" !? "));
        assertEquals("", HashtagData.sanitizeKeyword(null));
    }

    @Test
    public void getHashtags_symbolOnlyKeywordFallsBackToLifestyle() {
        String[] tags = HashtagData.getHashtags("!!!");
        for (String t : tags) assertTrue(t.length() > 1);
    }

    @Test
    public void getHashtags_nonAsciiKeywordIsKeptInTags() {
        String[] tags = HashtagData.getHashtags("\u0939\u093f\u0902\u0926\u0940");
        assertEquals("#\u0939\u093f\u0902\u0926\u0940", tags[0]);
    }

    @Test
    public void sanitizeKeyword_keepsDevanagariCombiningMarks() {
        assertEquals("\u0939\u093f\u0902\u0926\u0940", HashtagData.sanitizeKeyword("#\u0939\u093f\u0902\u0926\u0940"));
    }
}
