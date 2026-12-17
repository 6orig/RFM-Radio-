package com.vlad805.fmradio.online;

import org.junit.Test;
import java.util.HashSet;
import java.util.Set;
import static org.junit.Assert.*;

public class StationsTest {
    @Test public void starterHasArabicCountriesAndQuran() {
        assertTrue(Stations.STARTER.size() >= 20);
        assertEquals(Stations.CODES.length, Stations.COUNTRIES.length);
        int iraq = 0, quran = 0;
        Set<String> urls = new HashSet<>();
        for (Stations.Station s : Stations.STARTER) {
            assertFalse(s.name.isEmpty()); assertTrue(Stations.isArabCountry(s.countryCode));
            assertTrue(RadioDirectory.safeStream(s.url)); assertTrue(urls.add(s.url));
            if (s.countryCode.equals("IQ")) iraq++;
            if (s.quran) quran++;
        }
        assertTrue(iraq >= 5); assertTrue(quran >= 4);
    }
    @Test public void rejectUnsafeUrls() {
        assertFalse(RadioDirectory.safeStream("http://example.com/stream"));
        assertFalse(RadioDirectory.safeStream("https://127.0.0.1/stream"));
        assertFalse(RadioDirectory.safeStream("file:///etc/passwd"));
        assertTrue(RadioDirectory.safeStream("https://example.com/stream"));
    }
}
