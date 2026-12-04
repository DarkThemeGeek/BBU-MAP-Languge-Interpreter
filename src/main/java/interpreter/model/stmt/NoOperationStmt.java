package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.prgState.ProgramState;

import java.util.Optional;

public record NoOperationStmt(IStmt stmt) implements IStmt {
    @Override
    public Optional<ProgramState> execute(ProgramState programStmt) throws MyException {
        return Optional.empty();
    }
    @Override public String toString() {
        return stmt.toString();
    }
}
