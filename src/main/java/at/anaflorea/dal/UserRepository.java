package at.anaflorea.dal;

import at.anaflorea.model.Genre;
import at.anaflorea.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import java.util.UUID;

public class UserRepository {
    private final Database database;

    public UserRepository(Database database) {
        this.database = database;
    }

    public void save(User user) {
        String sql = "INSERT INTO users (id, username, password_hash) VALUES (?, ?, ?)";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setObject(1, user.getId());
            statement.setString(2, user.getUsername());
            statement.setString(3, user.getPasswordHash());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("User konnte nicht gespeichert werden", e);
        }
    }

    public Optional<User> findByUsername(String username) {
        String sql = "SELECT id, username, password_hash, email, favorite_genre FROM users WHERE username = ?";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(mapUser(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException("User konnte nicht geladen werden", e);
        }
    }

    private User mapUser(ResultSet rs) throws SQLException {
        User user = User.builder()
                .id(rs.getObject("id", UUID.class))
                .username(rs.getString("username"))
                .passwordHash(rs.getString("password_hash"))
                .build();
        user.setEmail(rs.getString("email"));
        String genre = rs.getString("favorite_genre");
        user.setFavoriteGenre(genre == null ? null : Genre.valueOf(genre));
        return user;
    }
}