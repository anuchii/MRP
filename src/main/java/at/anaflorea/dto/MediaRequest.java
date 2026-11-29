package at.anaflorea.dto;

import at.anaflorea.model.Genre;
import at.anaflorea.model.MediaType;

import java.util.Set;

public record MediaRequest(String title, String description, MediaType mediaType,
                           int releaseYear, Set<Genre> genres, int ageRestriction) {
}
