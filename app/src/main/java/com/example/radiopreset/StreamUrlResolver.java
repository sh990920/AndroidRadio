package com.example.radiopreset;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class StreamUrlResolver {

    private final OkHttpClient client = new OkHttpClient();

    /**
     * @return 실제 재생 가능한 스트림 URL (대부분 .m3u8 + 토큰 포함)
     */
    public String resolve(RadioStation station) throws IOException {
        Request req = new Request.Builder()
                .url(station.apiUrl)
                .header("User-Agent", "RadioPreset/1.0")
                .build();

        try (Response res = client.newCall(req).execute()) {
            if (!res.isSuccessful()) {
                throw new IOException("HTTP " + res.code() + " for " + station.apiUrl);
            }
            String body = (res.body() != null) ? res.body().string().trim() : "";
            if (body.isEmpty()) throw new IOException("Empty response for " + station.apiUrl);

            if (station.resolveType == RadioStation.ResolveType.PLAIN_TEXT) {
                // MBC/SBS: 응답 본문이 URL 한 줄로 내려옴 :contentReference[oaicite:7]{index=7}
                return body;
            }

            // KBS: JSON의 channel_item[0].service_url :contentReference[oaicite:8]{index=8}
            JSONObject root = new JSONObject(body);
            JSONArray arr = root.getJSONArray("channel_item");
            JSONObject first = arr.getJSONObject(0);
            return first.getString("service_url").trim();
        } catch (IOException e) {
            throw e;
        } catch (Exception e) {
            throw new IOException("Parse error for " + station.apiUrl + " : " + e.getMessage(), e);
        }
    }
}
