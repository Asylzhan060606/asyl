package com.example.labka.service;

import java.util.List;

public class HotelShowcaseContent {
    private final String overview;
    private final String atmosphere;
    private final List<String> highlights;
    private final List<String> gallery;

    public HotelShowcaseContent(String overview, String atmosphere, List<String> highlights, List<String> gallery) {
        this.overview = overview;
        this.atmosphere = atmosphere;
        this.highlights = highlights;
        this.gallery = gallery;
    }

    public String getOverview() {
        return overview;
    }

    public String getAtmosphere() {
        return atmosphere;
    }

    public List<String> getHighlights() {
        return highlights;
    }

    public List<String> getGallery() {
        return gallery;
    }
}
