package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.prgState.ProgramState;
import interpreter.model.adt.IList;
import interpreter.model.exp.IExp;
import interpreter.model.value.IValue;

import java.util.Optional;

public record PrintStmt(IExp exp) implements IStmt{

    @Override
    public Optional<ProgramState> execute(ProgramState programState) throws MyException {
        IList<IValue> out = programState.getOut();
        IValue value = exp.eval(programState.getSymTable(), programState.getHeap());

        out.add(value);

        System.out.println(">>> PRINT: " + value.toString());

        return Optional.empty();
    }
    public String toString() {
        return "print(" + exp.toString() + ")";
    }

}
