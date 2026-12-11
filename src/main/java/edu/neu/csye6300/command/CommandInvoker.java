package edu.neu.csye6300.command;

import edu.neu.csye6300.db.DatabaseManager;
import edu.neu.csye6300.user.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

public class CommandInvoker {
    private final Deque<Command> history = new ArrayDeque<>();

    public void execute(Command command, User user) {
        if (!user.isAdmin()) {
            System.out.println("[CommandInvoker] Access denied: " + user.getName() + " (GUEST) cannot execute " + command.getDescription());
            return;
        }
        System.out.println("[CommandInvoker] " + user.getName() + " executes: " + command.getDescription());
        command.execute();
        history.push(command);
        persistCommand(user.getId(), command.getDescription());
    }

    private void persistCommand(String userId, String action) {
        Connection conn = DatabaseManager.getInstance().getConnection();
        if (conn == null) return;
        String sql = "INSERT INTO command_history (user_id, action) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId);
            ps.setString(2, action);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[DB] persist command failed: " + e.getMessage());
        }
    }

    public void undoLast(User user) {
        if (!user.isAdmin()) {
            System.out.println("[CommandInvoker] Access denied: " + user.getName() + " (GUEST) cannot undo");
            return;
        }
        if (history.isEmpty()) {
            System.out.println("[CommandInvoker] Nothing to undo");
            return;
        }
        Command last = history.pop();
        System.out.println("[CommandInvoker] " + user.getName() + " undoes: " + last.getDescription());
        last.undo();
    }

    public void printHistory() {
        System.out.println("[CommandInvoker] Command history (" + history.size() + " commands):");
        history.forEach(c -> System.out.println("  - " + c.getDescription()));
    }

    public List<String> getHistory() {
        return history.stream().map(Command::getDescription).toList();
    }
}
