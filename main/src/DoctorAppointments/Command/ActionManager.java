package DoctorAppointments.Command;

import DoctorAppointments.Domain.Identifiable;

import java.util.Stack;

public class ActionManager<ID, T extends Identifiable<ID>> {
    private Stack<IAction<ID, T>> undoStack;
    private Stack<IAction<ID, T>> redoStack;

    public ActionManager() {
        this.undoStack = new Stack<>();
        this.redoStack = new Stack<>();
    }

    public void execute(IAction<ID, T> action) {
        action.executeRedo();
        undoStack.push(action);
        redoStack.clear();
    }

    public void undo() {
        if (undoStack.isEmpty()) {
            throw new RuntimeException("Nothing to undo");
        }
        IAction<ID, T> action = undoStack.pop();
        action.executeUndo();
        redoStack.push(action);
    }

    public void redo() {
        if (redoStack.isEmpty()) {
            throw new RuntimeException("Nothing to redo");
        }
        IAction<ID, T> action = redoStack.pop();
        action.executeRedo();
        undoStack.push(action);
    }

    public boolean checkUndo() {
        return !undoStack.isEmpty();
    }

    public boolean checkRedo() {
        return !redoStack.isEmpty();
    }
}
