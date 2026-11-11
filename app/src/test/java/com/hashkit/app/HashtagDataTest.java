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
}
