package at.anaflorea.dal;

import at.anaflorea.model.Game;
import at.anaflorea.model.Genre;
import at.anaflorea.model.MediaEntry;
import at.anaflorea.model.MediaType;
import at.anaflorea.model.Movie;
import at.anaflorea.model.Series;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public class MediaRepository {
    private static final String SELECT_MEDIA =
            "SELECT id, media_type, title, description, release_year, age_restriction, creator_id FROM media";

    private final Database database;

    public MediaRepository(Database database) {
        this.database = database;
    }

    public void save(MediaEntry entry) {
        String upsertMedia = """
                INSERT INTO media (id, media_type, title, description, release_year, age_restriction, creator_id)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT (id) DO UPDATE SET
                    media_type = EXCLUDED.media_type,
                    title = EXCLUDED.title,
                    description = EXCLUDED.description,
                    release_year = EXCLUDED.release_year,
                    age_restriction = EXCLUDED.age_restriction
                """;
        String deleteGenres = "DELETE FROM media_genres WHERE media_id = ?";
        String insertGenre = "INSERT INTO media_genres (media_id, genre) VALUES (?, ?)";

        try (Connection connection = database.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement media = connection.prepareStatement(upsertMedia);
                 PreparedStatement delete = connection.prepareStatement(deleteGenres);
                 PreparedStatement genre = connection.prepareStatement(insertGenre)) {

                media.setObject(1, entry.getId());
                media.setString(2, entry.getMediaType().name());
                media.setString(3, entry.getTitle());
                media.setString(4, entry.getDescription());
                media.setInt(5, entry.getReleaseYear());
                media.setInt(6, entry.getAgeRestriction());
                media.setObject(7, entry.getCreatorId());
                media.executeUpdate();

                delete.setObject(1, entry.getId());
                delete.executeUpdate();

                for (Genre g : entry.getGenres()) {
                    genre.setObject(1, entry.getId());
                    genre.setString(2, g.name());
                    genre.addBatch();
                }
                genre.executeBatch();

                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Media konnte nicht gespeichert werden", e);
        }
    }

    public List<MediaEntry> findAll() {
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_MEDIA);
             ResultSet rs = statement.executeQuery()) {
            List<MediaEntry> result = new ArrayList<>();
            while (rs.next()) {
                result.add(mapMedia(rs, connection));
            }
            return result;
        } catch (SQLException e) {
            throw new DataAccessException("Medien konnten nicht geladen werden", e);
        }
    }

    public Optional<MediaEntry> findById(UUID id) {
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_MEDIA + " WHERE id = ?")) {
            statement.setObject(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(mapMedia(rs, connection));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Media konnte nicht geladen werden", e);
        }
    }

    public void delete(UUID id) {
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM media WHERE id = ?")) {
            statement.setObject(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Media konnte nicht gelöscht werden", e);
        }
    }

    private MediaEntry mapMedia(ResultSet rs, Connection connection) throws SQLException {
        UUID id = rs.getObject("id", UUID.class);
        MediaEntry.MediaEntryBuilder<?, ?> builder = switch (MediaType.valueOf(rs.getString("media_type"))) {
            case MOVIE -> Movie.builder();
            case SERIES -> Series.builder();
            case GAME -> Game.builder();
        };
        return builder
                .id(id)
                .title(rs.getString("title"))
                .description(rs.getString("description"))
                .releaseYear(rs.getInt("release_year"))
                .ageRestriction(rs.getInt("age_restriction"))
                .creatorId(rs.getObject("creator_id", UUID.class))
                .genres(loadGenres(connection, id))
                .build();
    }

    private Set<Genre> loadGenres(Connection connection, UUID mediaId) throws SQLException {
        try (PreparedStatement statement =
                     connection.prepareStatement("SELECT genre FROM media_genres WHERE media_id = ?")) {
            statement.setObject(1, mediaId);
            try (ResultSet rs = statement.executeQuery()) {
                Set<Genre> genres = new HashSet<>();
                while (rs.next()) {
                    genres.add(Genre.valueOf(rs.getString("genre")));
                }
                return genres;
            }
        }
    }
}