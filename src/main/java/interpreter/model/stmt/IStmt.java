package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.prgState.ProgramState;

import java.util.Optional;

public interface IStmt {
    Optional<ProgramState> execute(ProgramState programState) throws MyException, MyException;
    public String toString();
}
