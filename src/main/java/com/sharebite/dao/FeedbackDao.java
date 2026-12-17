package com.sharebite.dao;

import com.sharebite.exception.DatabaseException;
import com.sharebite.model.Feedback;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** JDBC DAO for post-delivery ratings and feedback. */
public class FeedbackDao implements CrudDao<Feedback, Integer> {

    @Override
    public Feedback save(Feedback f) {
        String sql = "INSERT INTO feedback (donation_id, from_user_id, rating, comment) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, f.getDonationId());
            ps.setInt(2, f.getFromUserId());
            ps.setInt(3, f.getRating());
            ps.setString(4, f.getComment());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) f.setId(keys.getInt(1));
            }
            return f;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to save feedback", e);
        }
    }

    @Override
    public Optional<Feedback> findById(Integer id) {
        String sql = "SELECT * FROM feedback WHERE id = ?";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error finding feedback", e);
        }
    }

    @Override
    public List<Feedback> findAll() {
        String sql = "SELECT * FROM feedback ORDER BY created_at DESC";
        List<Feedback> list = new ArrayList<>();
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Error listing feedback", e);
        }
    }

    @Override
    public boolean update(Feedback f) {
        String sql = "UPDATE feedback SET rating = ?, comment = ? WHERE id = ?";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, f.getRating());
            ps.setString(2, f.getComment());
            ps.setInt(3, f.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error updating feedback", e);
        }
    }

    @Override
    public boolean delete(Integer id) {
        String sql = "DELETE FROM feedback WHERE id = ?";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error deleting feedback", e);
        }
    }

    private Feedback mapRow(ResultSet rs) throws SQLException {
        Feedback f = new Feedback();
        f.setId(rs.getInt("id"));
        f.setDonationId(rs.getInt("donation_id"));
        f.setFromUserId(rs.getInt("from_user_id"));
        f.setRating(rs.getInt("rating"));
        f.setComment(rs.getString("comment"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) f.setCreatedAt(ts.toLocalDateTime());
        return f;
    }
}
