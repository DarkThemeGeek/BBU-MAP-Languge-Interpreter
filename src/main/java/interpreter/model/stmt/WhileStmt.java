package interpreter.model.stmt;


import interpreter.exceptions.InvalidTypeException;
import interpreter.exceptions.MyException;
import interpreter.model.exp.IExp;
import interpreter.model.prgState.ProgramState;
import interpreter.model.value.BoolValue;

import java.util.Optional;

public record WhileStmt(IExp cond, IStmt body) implements IStmt { // S13
    @Override
    public Optional<ProgramState> execute(ProgramState state) throws MyException {

        if (!(cond.eval(state.getSymTable(), state.getHeap()) instanceof BoolValue(boolean val))) {
            throw new InvalidTypeException("expression does not return a boolean value\n");
        }
        // true: push this, then push body; false: do nothing
        if (val) {
            state.getExeStack().push(this);
            state.getExeStack().push(body);
        }

        return Optional.empty();
    }

    @Override
    public String toString() {
        return "(while (" + cond + ") " + body + ")";
    }
}