package com.example.radiopreset;

public class RadioStation {
    public enum ResolveType { KBS_JSON, PLAIN_TEXT }

    public final String id;
    public final String name;
    public final String apiUrl;
    public final ResolveType resolveType;

    public RadioStation(String id, String name, String apiUrl, ResolveType resolveType) {
        this.id = id;
        this.name = name;
        this.apiUrl = apiUrl;
        this.resolveType = resolveType;
    }
}
