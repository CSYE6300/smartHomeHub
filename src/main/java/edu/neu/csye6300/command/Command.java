package edu.neu.csye6300.command;

public interface Command {
    void execute();
    void undo();
    String getDescription();
}
