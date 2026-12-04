package edu.neu.csye6300.command;

import edu.neu.csye6300.user.User;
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
