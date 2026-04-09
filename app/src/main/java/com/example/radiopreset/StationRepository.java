package com.example.radiopreset;

import java.util.HashMap;
import java.util.Map;

public class StationRepository {

    private static final Map<String, RadioStation> MAP = new HashMap<>();

    static {
        // KBS 1FM(클래식 FM) - 수도권 채널코드 24 :contentReference[oaicite:4]{index=4}
        MAP.put("kbs_1fm", new RadioStation(
                "kbs_1fm",
                "KBS 1FM",
                "https://cfpwwwapi.kbs.co.kr/api/v1/landing/live/channel_code/24",
                RadioStation.ResolveType.KBS_JSON
        ));

        // MBC FM4U - channel=mfm :contentReference[oaicite:5]{index=5}
        MAP.put("mbc_fm4u", new RadioStation(
                "mbc_fm4u",
                "MBC FM4U",
                "https://sminiplay.imbc.com/aacplay.ashx?agent=webapp&channel=mfm",
                RadioStation.ResolveType.PLAIN_TEXT
        ));

        // SBS Power FM - powerpc/powerfm :contentReference[oaicite:6]{index=6}
        MAP.put("sbs_power", new RadioStation(
                "sbs_power",
                "SBS Power FM",
                "https://apis.sbs.co.kr/play-api/1.0/livestream/powerpc/powerfm?protocol=hls&ssl=Y",
                RadioStation.ResolveType.PLAIN_TEXT
        ));
    }

    public static RadioStation get(String stationId) {
        return MAP.get(stationId);
    }
}
