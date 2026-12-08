package at.anaflorea.model;

import lombok.experimental.SuperBuilder;

@SuperBuilder
public final class Movie extends MediaEntry {


    @Override
    protected AgeRatingSystem getAgeRatingSystem() {
        return AgeRatingSystem.FSK;
    }

    @Override
    public MediaType getMediaType() {
        return MediaType.MOVIE;
    }
}
