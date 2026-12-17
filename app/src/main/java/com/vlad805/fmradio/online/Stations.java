package com.vlad805.fmradio.online;

import java.util.Arrays;
import java.util.List;

/** A starter selection, sourced from Radio Browser's public directory (December 2026). */
public final class Stations {
    private Stations() {}
    public static final class Station {
        public final String name, countryCode, url, uuid;
        public final boolean quran;
        public Station(String name, String countryCode, String url, String uuid, boolean quran) {
            this.name = name; this.countryCode = countryCode; this.url = url; this.uuid = uuid; this.quran = quran;
        }
    }
    public static final String[] CODES = {"IQ", "SA", "EG", "JO", "LB", "PS", "SY", "AE", "KW", "QA", "BH", "OM", "YE", "DZ", "MA", "TN", "LY", "SD", "MR", "SO", "DJ", "KM"};
    public static final String[] COUNTRIES = {"Iraq · العراق", "Saudi Arabia · السعودية", "Egypt · مصر", "Jordan · الأردن", "Lebanon · لبنان", "Palestine · فلسطين", "Syria · سوريا", "UAE · الإمارات", "Kuwait · الكويت", "Qatar · قطر", "Bahrain · البحرين", "Oman · عُمان", "Yemen · اليمن", "Algeria · الجزائر", "Morocco · المغرب", "Tunisia · تونس", "Libya · ليبيا", "Sudan · السودان", "Mauritania · موريتانيا", "Somalia · الصومال", "Djibouti · جيبوتي", "Comoros · جزر القمر"};
    public static String countryName(String code) {
        for (int i = 0; i < CODES.length; i++) if (CODES[i].equals(code)) return COUNTRIES[i];
        return code;
    }
    public static boolean isArabCountry(String code) {
        for (String c : CODES) if (c.equals(code)) return true;
        return false;
    }
    private static Station s(String n, String c, String u, String id, boolean q) { return new Station(n, c, u, id, q); }
    public static final List<Station> STARTER = Arrays.asList(
        s("Sumer FM · سومر", "IQ", "https://l3.itworkscdn.net/itwaudio/9012/stream", "bc1e8eb3-a94e-48d7-892a-e790a1599b60", false),
        s("إذاعة البلاد · Al-Bilad", "IQ", "https://streamer.radio.co/sb38bf6e66/listen", "a29b614a-6dd1-4e98-a7f7-a70eb21f82fb", false),
        s("دار السلام · Darusalam Radio", "IQ", "https://streams.radio.co/s0975ec186/listen", "448ba0a5-0c40-4f53-adc6-9d7f8b6e5f6a", false),
        s("السراج · Alseraj Radio Islam", "IQ", "https://eu4.fastcast4u.com/proxy/aabdul00?mp=/1", "894f73d0-647d-461b-845c-95d8e14a1e32", false),
        s("راديو شناشيل", "IQ", "https://stream-152.zeno.fm/a33ka0d94p8uv", "27db183f-6aaa-421d-885f-786b172c5b9c", false),
        s("المستقبل FM", "IQ", "https://edge.mixlr.com/channel/vnvcj", "cd5a924a-29a6-4114-84ef-8effa816cfa7", false),
        s("مشاري العفاسي", "EG", "https://qurango.net/radio/mishary_alafasi", "0b14ae20-92b3-4db7-834f-ee6ba39ad080", true),
        s("مصطفى إسماعيل", "EG", "https://qurango.net/radio/mustafa_ismail", "0155ec12-7308-468a-88dc-fcbd440e01da", true),
        s("ياسر الدوسري", "EG", "https://qurango.net/radio/yasser_aldosari", "5e1c31e7-7541-439a-9081-6f78508bb637", true),
        s("عبدالباسط عبدالصمد", "KW", "https://radio.mp3islam.com/listen/abdulbasit/radio.mp3", "0d468016-910f-497f-b75e-26aed21086e9", true),
        s("عبدالرحمن السديس", "KW", "https://radio.mp3islam.com/listen/sudais/radio.mp3", "77c8094d-6822-4221-be7b-1d54ab477d78", true),
        s("سعود الشريم", "KW", "https://radio.mp3islam.com/listen/alshuraim/radio.mp3", "10f95a01-1066-471b-89c5-f9092e73a373", true),
        s("محمد صديق المنشاوي", "KW", "https://radio.mp3islam.com/listen/minshawi/radio.mp3", "0a97035a-bd76-46da-acbb-894f0876da1f", true),
        s("القرآن الكريم من الشارقة", "AE", "https://l3.itworkscdn.net/smcquranlive/quranradiolive/icecast.audio", "7cca8bd6-a173-4fca-9a74-ca1e15a631e5", true),
        s("ألف ألف FM", "SA", "https://alifalifjobs.com/radio/8000/AlifAlifLive.mp3", "f483fc26-d6c7-4d16-8b81-03e4e8683643", false),
        s("Watar FM · وتر", "JO", "https://securestreams2.autopo.st:1243/live", "80342280-d3f9-4d61-8443-d3e415e89fb4", false),
        s("صوت لبنان", "LB", "https://l3.itworkscdn.net/itwaudio/9054/stream", "368ef657-f8b5-47ce-b578-337e401cc744", false),
        s("راديو لبنان الحر", "LB", "https://edge.mixlr.com/channel/qtqeb", "6b77cd64-68ef-4984-91ec-9b7e77a26eda", false),
        s("غزة راديو", "PS", "https://c2.radioboss.fm:8961/stream", "4f2ced8c-d2f3-4592-b0e8-33f781690378", false),
        s("راديو الغد طرب", "PS", "https://sawtelghad.org:7007/;", "f27afa46-8650-4a88-a632-6f46e61427b2", false),
        s("إذاعة صنعاء", "YE", "https://dc5.serverse.com/proxy/pbmhbvxs/stream", "ad7f5a16-d660-4587-ba38-871e89419e2a", false),
        s("هنا عدن FM", "YE", "https://c30.radioboss.fm:18267/stream", "c12d8e4d-8b61-41a3-9699-5fdba4554aad", false),
        s("أصوات FM", "MA", "https://broadcast.ice.infomaniak.ch/aswat-high.mp3", "125ec344-a2a1-4e36-8f66-77401f457d20", false),
        s("إذاعة الزيتونة", "TN", "https://radio.radiotunisienne.tn/radiozaitouna", "a6c8c797-e8b5-4a82-b5eb-756062a17c90", true),
        s("راديو فن", "TN", "https://stream.zeno.fm/76e9f1gsduhvv", "d706e494-cd28-46ad-ac79-ca49aa0f1a9f", false),
        s("البهجة · الجزائر", "DZ", "https://webradio3.tda.dz:8001/ElBahdja_64K.mp3", "05fb8b90-3826-4719-b309-0ea5112a4921", false),
        s("إعمار FM", "SY", "https://stream-149.zeno.fm/4luag56o066uv", "261a7a31-985c-4561-9bc3-fa3b35d3a3ab", false)
    );
}
