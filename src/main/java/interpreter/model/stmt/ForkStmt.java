package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.adt.MyStack;
import interpreter.model.prgState.ProgramState;

import java.util.Optional;

public record ForkStmt(IStmt stmt) implements IStmt { // S14
    @Override
    public Optional<ProgramState> execute(ProgramState state) throws MyException {
        ProgramState child = new ProgramState(
                state.getSymTable().copy(),
                new MyStack<>(),
                 // a copy: not shared
                state.getOut(), // shared
                stmt,
                state.getFileTable(), // shared
                state.getHeap() // shared
                ); // the program of the child
        return Optional.of(child);
    }
    @Override public String toString() { return "fork(" + stmt + ")"; }
}
