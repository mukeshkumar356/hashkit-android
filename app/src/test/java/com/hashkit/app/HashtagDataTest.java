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

    @Test
    public void getHashtags_prefixMatchesCategory() {
        assertArrayEquals(HashtagData.getHashtags("food"), HashtagData.getHashtags("Foodie"));
        assertArrayEquals(HashtagData.getHashtags("travel"), HashtagData.getHashtags("#travel"));
        assertArrayEquals(HashtagData.getHashtags("fitness"), HashtagData.getHashtags("fit"));
    }

    @Test
    public void getHashtags_doesNotMatchCategoryInsideUnrelatedWord() {
        // "startup", "party" and "heart" contain "art" but are not art keywords.
        String[] art = HashtagData.getHashtags("art");
        for (String kw : new String[]{"startup", "party", "heart"}) {
            String[] tags = HashtagData.getHashtags(kw);
            assertFalse(kw, java.util.Arrays.equals(art, tags));
            assertEquals("#" + kw, tags[0]);
        }
    }

    @Test
    public void labelToCategory_matchesTreeAndArtAsWholeWordsOnly() {
        assertEquals("travel", HashtagData.labelToCategory("Street"));
        assertEquals("tech", HashtagData.labelToCategory("Smartphone"));
        assertEquals("nature", HashtagData.labelToCategory("Tree"));
        assertEquals("nature", HashtagData.labelToCategory("Palm tree"));
        assertEquals("art", HashtagData.labelToCategory("Art"));
        assertEquals("art", HashtagData.labelToCategory("Modern art"));
    }

    @Test
    public void labelToCategory_isIndependentOfDefaultLocale() {
        // In a Turkish locale "I".toLowerCase() is a dotless i, which broke keyword matching.
        java.util.Locale old = java.util.Locale.getDefault();
        try {
            java.util.Locale.setDefault(new java.util.Locale("tr", "TR"));
            assertEquals("art", HashtagData.labelToCategory("ILLUSTRATION"));
            assertEquals("fitness", HashtagData.labelToCategory("FITNESS"));
        } finally {
            java.util.Locale.setDefault(old);
        }
    }
}
