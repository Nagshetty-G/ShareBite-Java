package com.sharebite.dao;

import com.sharebite.exception.DatabaseException;
import com.sharebite.model.DeliveryTask;
import com.sharebite.model.GeoLocation;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC DAO for DeliveryTask with multi-table JOINs and atomic task acceptance.
 */
public class TaskDao implements CrudDao<DeliveryTask, Integer> {

    private static final String JOIN_SELECT = """
            SELECT dt.*, fd.food_name, fd.quantity_servings, fd.pickup_address,
                   fd.latitude, fd.longitude, COALESCE(rp.address, 'Receiver Address') AS drop_address,
                   rp.latitude AS drop_lat, rp.longitude AS drop_lng,
                   dl.current_lat AS rider_lat, dl.current_lng AS rider_lng
            FROM delivery_tasks dt
            JOIN food_donations fd ON dt.donation_id = fd.id
            LEFT JOIN receiver_profiles rp ON fd.claimed_by_receiver_id = rp.user_id
            LEFT JOIN delivery_profiles dl ON dt.delivery_person_id = dl.user_id
            """;

    @Override
    public DeliveryTask save(DeliveryTask task) {
        String sql = "INSERT INTO delivery_tasks (donation_id, status) VALUES (?, ?)";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, task.getDonationId());
            ps.setString(2, task.getStatus());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) task.setId(keys.getInt(1));
            }
            return task;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to save delivery task", e);
        }
    }

    public List<DeliveryTask> findOpenTasks() {
        String sql = JOIN_SELECT + " WHERE dt.status = 'OPEN' ORDER BY dt.id DESC";
        return queryList(sql, ps -> {});
    }

    public List<DeliveryTask> findByDeliveryPerson(int deliveryPersonId) {
        String sql = JOIN_SELECT + " WHERE dt.delivery_person_id = ? ORDER BY dt.id DESC";
        return queryList(sql, ps -> ps.setInt(1, deliveryPersonId));
    }

    public boolean acceptTask(int taskId, int deliveryPersonId) {
        String updateTask = "UPDATE delivery_tasks SET delivery_person_id = ?, status = 'ASSIGNED', assigned_at = NOW() WHERE id = ? AND status = 'OPEN'";
        String updateDonation = "UPDATE food_donations fd JOIN delivery_tasks dt ON fd.id = dt.donation_id SET fd.status = 'ASSIGNED' WHERE dt.id = ?";
        try (Connection conn = DBConnection.getInstance().getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps1 = conn.prepareStatement(updateTask);
                 PreparedStatement ps2 = conn.prepareStatement(updateDonation)) {
                ps1.setInt(1, deliveryPersonId);
                ps1.setInt(2, taskId);
                int updated = ps1.executeUpdate();
                if (updated == 0) {
                    conn.rollback();
                    return false;
                }
                ps2.setInt(1, taskId);
                ps2.executeUpdate();
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error accepting delivery task", e);
        }
    }

    public boolean advanceTaskStatus(int taskId, String newStatus) {
        String timeCol = "PICKED_UP".equals(newStatus) ? "picked_up_at" : "delivered_at";
        String updateTask = "UPDATE delivery_tasks SET status = ?, " + timeCol + " = NOW() WHERE id = ?";
        String updateDonation = "UPDATE food_donations fd JOIN delivery_tasks dt ON fd.id = dt.donation_id SET fd.status = ? WHERE dt.id = ?";
        try (Connection conn = DBConnection.getInstance().getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps1 = conn.prepareStatement(updateTask);
                 PreparedStatement ps2 = conn.prepareStatement(updateDonation)) {
                ps1.setString(1, newStatus);
                ps1.setInt(2, taskId);
                int rows = ps1.executeUpdate();

                ps2.setString(1, newStatus);
                ps2.setInt(2, taskId);
                ps2.executeUpdate();
                conn.commit();
                return rows > 0;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error advancing delivery task status", e);
        }
    }

    @Override
    public Optional<DeliveryTask> findById(Integer id) {
        String sql = JOIN_SELECT + " WHERE dt.id = ?";
        List<DeliveryTask> list = queryList(sql, ps -> ps.setInt(1, id));
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    @Override
    public List<DeliveryTask> findAll() {
        return queryList(JOIN_SELECT + " ORDER BY dt.id DESC", ps -> {});
    }

    @Override
    public boolean update(DeliveryTask entity) {
        return advanceTaskStatus(entity.getId(), entity.getStatus());
    }

    @Override
    public boolean delete(Integer id) {
        String sql = "DELETE FROM delivery_tasks WHERE id = ?";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error deleting task", e);
        }
    }

    @FunctionalInterface
    private interface Binder {
        void bind(PreparedStatement ps) throws SQLException;
    }

    private List<DeliveryTask> queryList(String sql, Binder binder) {
        List<DeliveryTask> list = new ArrayList<>();
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            binder.bind(ps);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DeliveryTask t = new DeliveryTask();
                    t.setId(rs.getInt("id"));
                    t.setDonationId(rs.getInt("donation_id"));
                    int dpId = rs.getInt("delivery_person_id");
                    t.setDeliveryPersonId(rs.wasNull() ? null : dpId);
                    t.setStatus(rs.getString("status"));
                    t.setFoodName(rs.getString("food_name"));
                    t.setQuantityServings(rs.getInt("quantity_servings"));
                    t.setPickupAddress(rs.getString("pickup_address"));
                    t.setDropAddress(rs.getString("drop_address"));
                    t.setPickupLocation(new GeoLocation(rs.getDouble("latitude"), rs.getDouble("longitude")));
                    double dLat = rs.getDouble("drop_lat");
                    if (!rs.wasNull()) {
                        t.setDropLocation(new GeoLocation(dLat, rs.getDouble("drop_lng")));
                    } else {
                        t.setDropLocation(new GeoLocation(12.9784, 77.6408));
                    }
                    double rLat = rs.getDouble("rider_lat");
                    if (!rs.wasNull()) {
                        t.setRiderLat(rLat);
                        t.setRiderLng(rs.getDouble("rider_lng"));
                    }
                    list.add(t);
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Error querying delivery tasks", e);
        }
    }
}
