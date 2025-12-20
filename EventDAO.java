package com.securitysystem.dao;

import com.securitysystem.main.DatabaseConnection;
import com.securitysystem.models.Event;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EventDAO {
    
    // Add new event
    public boolean addEvent(Event event) {
        String sql = "INSERT INTO events (ReferenceID, Description, Status, Remarks) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setInt(1, event.getReferenceId());
            pstmt.setString(2, event.getDescription());
            pstmt.setString(3, event.getStatus() != null ? event.getStatus() : "Pending");
            pstmt.setString(4, event.getRemarks());
            
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                // Get the generated ID
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    event.setEventId(rs.getInt(1));
                }
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("Error adding event: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
    
    // Get event by ID
    public Event getEventById(int eventId) {
        String sql = "SELECT * FROM events WHERE EventID = ?";
        Event event = null;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, eventId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                event = mapResultSetToEvent(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting event by ID: " + e.getMessage());
            e.printStackTrace();
        }
        
        return event;
    }
    
    // Get all events
    public List<Event> getAllEvents() {
        List<Event> events = new ArrayList<>();
        String sql = "SELECT * FROM events ORDER BY Date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                events.add(mapResultSetToEvent(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting all events: " + e.getMessage());
            e.printStackTrace();
        }
        
        return events;
    }
    
    // Get events by status
    public List<Event> getEventsByStatus(String status) {
        List<Event> events = new ArrayList<>();
        String sql = "SELECT * FROM events WHERE Status = ? ORDER BY Date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, status);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                events.add(mapResultSetToEvent(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting events by status: " + e.getMessage());
            e.printStackTrace();
        }
        
        return events;
    }
    
    // Get events by reference ID
    public List<Event> getEventsByReferenceId(int referenceId) {
        List<Event> events = new ArrayList<>();
        String sql = "SELECT * FROM events WHERE ReferenceID = ? ORDER BY Date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, referenceId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                events.add(mapResultSetToEvent(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting events by reference ID: " + e.getMessage());
            e.printStackTrace();
        }
        
        return events;
    }
    
    // Get pending events
    public List<Event> getPendingEvents() {
        return getEventsByStatus("Pending");
    }
    
    // Get events in progress
    public List<Event> getEventsInProgress() {
        return getEventsByStatus("In Progress");
    }
    
    // Get resolved events
    public List<Event> getResolvedEvents() {
        return getEventsByStatus("Resolved");
    }
    
    // Update event status
    public boolean updateEventStatus(int eventId, String status, String remarks) {
        String sql = "UPDATE events SET Status = ?, Remarks = ? WHERE EventID = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, status);
            pstmt.setString(2, remarks != null ? remarks : "");
            pstmt.setInt(3, eventId);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating event status: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    // Update event to "In Progress"
    public boolean markEventInProgress(int eventId, String remarks) {
        return updateEventStatus(eventId, "In Progress", remarks);
    }
    
    // Update event to "Resolved"
    public boolean markEventResolved(int eventId, String remarks) {
        return updateEventStatus(eventId, "Resolved", remarks);
    }
    
    // Delete event
    public boolean deleteEvent(int eventId) {
        String sql = "DELETE FROM events WHERE EventID = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, eventId);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error deleting event: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    // Get event statistics
    public int[] getEventStatistics() {
        int[] stats = new int[4]; // [total, pending, inProgress, resolved]
        String sql = "SELECT Status, COUNT(*) as count FROM events GROUP BY Status";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                String status = rs.getString("Status");
                int count = rs.getInt("count");
                
                stats[0] += count; // Total
                
                if (status != null) {
                    switch (status.toUpperCase()) {
                        case "PENDING": stats[1] += count; break;
                        case "IN PROGRESS": stats[2] += count; break;
                        case "RESOLVED": stats[3] += count; break;
                    }
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting event statistics: " + e.getMessage());
            e.printStackTrace();
        }
        
        return stats;
    }
    
    // Get count of pending events
    public int getPendingEventsCount() {
        String sql = "SELECT COUNT(*) as count FROM events WHERE Status = 'Pending'";
        int count = 0;
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                count = rs.getInt("count");
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting pending events count: " + e.getMessage());
            e.printStackTrace();
        }
        
        return count;
    }
    
    // Get recent events
    public List<Event> getRecentEvents(int limit) {
        List<Event> events = new ArrayList<>();
        String sql = "SELECT * FROM events ORDER BY Date DESC LIMIT ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, limit);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                events.add(mapResultSetToEvent(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting recent events: " + e.getMessage());
            e.printStackTrace();
        }
        
        return events;
    }
    
    // Get events within date range
    public List<Event> getEventsByDateRange(java.util.Date startDate, java.util.Date endDate) {
        List<Event> events = new ArrayList<>();
        String sql = "SELECT * FROM events WHERE Date >= ? AND Date <= ? ORDER BY Date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setTimestamp(1, new Timestamp(startDate.getTime()));
            pstmt.setTimestamp(2, new Timestamp(endDate.getTime()));
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                events.add(mapResultSetToEvent(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting events by date range: " + e.getMessage());
            e.printStackTrace();
        }
        
        return events;
    }
    
    // Map ResultSet to Event object
    private Event mapResultSetToEvent(ResultSet rs) throws SQLException {
        Event event = new Event();
        
        // Map only the columns that exist in your database
        event.setEventId(rs.getInt("EventID"));
        event.setReferenceId(rs.getInt("ReferenceID"));
        event.setDescription(rs.getString("Description"));
        
        // The date field - column name is "Date" in database
        Timestamp date = rs.getTimestamp("Date");
        event.setDate(date);
        
        event.setStatus(rs.getString("Status"));
        event.setRemarks(rs.getString("Remarks"));
        
        return event;
    }
    
    // Search events by description
    public List<Event> searchEventsByDescription(String searchText) {
        List<Event> events = new ArrayList<>();
        String sql = "SELECT * FROM events WHERE Description LIKE ? ORDER BY Date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, "%" + searchText + "%");
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                events.add(mapResultSetToEvent(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error searching events: " + e.getMessage());
            e.printStackTrace();
        }
        
        return events;
    }
}