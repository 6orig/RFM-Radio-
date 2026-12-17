package com.vlad805.fmradio.online;

/** Public internet streams; availability is controlled by the broadcasters. */
public final class Stations {
    private Stations() {}
    public static final String[] NAMES = {"Radio Paradise", "Groove Salad", "FIP", "BBC World Service"};
    public static final String[] DESCRIPTIONS = {"Eclectic mix · Listener supported", "Downtempo · SomaFM", "Eclectic music · Radio France", "News and stories · BBC"};
    public static final String[] URLS = {
            "https://stream.radioparadise.com/aac-320",
            "https://ice1.somafm.com/groovesalad-128-mp3",
            "https://icecast.radiofrance.fr/fip-midfi.mp3",
            "https://stream.live.vc.bbcmedia.co.uk/bbc_world_service"
    };
}
