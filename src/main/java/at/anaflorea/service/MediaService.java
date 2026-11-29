package at.anaflorea.service;

import at.anaflorea.dal.MediaRepository;
import at.anaflorea.dto.MediaRequest;
import at.anaflorea.model.Game;
import at.anaflorea.model.MediaEntry;
import at.anaflorea.model.Movie;
import at.anaflorea.model.Series;
import at.anaflorea.model.User;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class MediaService {
    private final MediaRepository mediaRepository;

    public MediaService(MediaRepository mediaRepository) {
        this.mediaRepository = mediaRepository;
    }

    public Optional<MediaEntry> create(MediaRequest input, User user) {
        return saveIfValid(build(UUID.randomUUID(), input, user.getId()));
    }

    public List<MediaEntry> getAll() {
        return mediaRepository.findAll();
    }

    public Optional<MediaEntry> getById(UUID id) {
        return mediaRepository.findById(id);
    }

    public Optional<MediaEntry> update(MediaEntry existing, MediaRequest input) {
        return saveIfValid(build(existing.getId(), input, existing.getCreatorId()));
    }

    public void delete(MediaEntry media) {
        mediaRepository.delete(media.getId());
    }

    public boolean isCreator(MediaEntry media, User user) {
        return media.getCreatorId().equals(user.getId());
    }

    private Optional<MediaEntry> saveIfValid(MediaEntry media) {
        if (!media.hasValidAgeRestriction()) {
            return Optional.empty();
        }
        mediaRepository.save(media);
        return Optional.of(media);
    }

    private MediaEntry build(UUID id, MediaRequest input, UUID creatorId) {
        MediaEntry.MediaEntryBuilder<?, ?> builder = switch (input.mediaType()) {
            case MOVIE -> Movie.builder();
            case SERIES -> Series.builder();
            case GAME -> Game.builder();
        };
        return builder
                .id(id)
                .title(input.title())
                .description(input.description())
                .releaseYear(input.releaseYear())
                .genres(input.genres() == null ? new HashSet<>() : new HashSet<>(input.genres()))
                .ageRestriction(input.ageRestriction())
                .creatorId(creatorId)
                .build();
    }
}