package com.vlad805.fmradio.online;

import org.junit.Test;
import java.net.URI;
import static org.junit.Assert.*;

public class StationsTest {
    @Test public void everyStationHasANameDescriptionAndHttpsStream() throws Exception {
        assertTrue(Stations.NAMES.length > 0);
        assertEquals(Stations.NAMES.length, Stations.DESCRIPTIONS.length);
        assertEquals(Stations.NAMES.length, Stations.URLS.length);
        for (int i = 0; i < Stations.NAMES.length; i++) {
            assertFalse(Stations.NAMES[i].isEmpty());
            assertFalse(Stations.DESCRIPTIONS[i].isEmpty());
            URI uri = new URI(Stations.URLS[i]);
            assertEquals("https", uri.getScheme());
            assertNotNull(uri.getHost());
        }
    }
}
