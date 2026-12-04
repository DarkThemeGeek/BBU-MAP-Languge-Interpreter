package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.prgState.ProgramState;

import java.util.Optional;

public record CompStmt(IStmt first, IStmt second)implements  IStmt {
    @Override
    public Optional<ProgramState> execute(ProgramState state) throws MyException {
        state.getExeStack().push(second);
        state.getExeStack().push(first);
        return Optional.empty();
    }

    @Override public String toString() { return "(" + first + "; " + second + ")"; }
}
