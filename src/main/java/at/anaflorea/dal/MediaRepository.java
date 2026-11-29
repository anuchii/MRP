package at.anaflorea.dal;

import at.anaflorea.model.MediaEntry;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class MediaRepository {
    private final Map<UUID, MediaEntry> media = new ConcurrentHashMap<>();

    public void save(MediaEntry entry) {
        media.put(entry.getId(), entry);
    }

    public List<MediaEntry> findAll() {
        return List.copyOf(media.values());
    }

    public Optional<MediaEntry> findById(UUID id) {
        return Optional.ofNullable(media.get(id));
    }

    public void delete(UUID id) {
        media.remove(id);
    }
}