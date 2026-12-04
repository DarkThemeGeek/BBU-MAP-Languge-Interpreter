package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.prgState.ProgramState;
import interpreter.exceptions.InvalidTypeException;
import interpreter.model.exp.IExp;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IValue;

import java.util.Optional;


public record IfStmt(IExp condition, IStmt stmt1, IStmt stmt2) implements  IStmt{


    @Override
    public Optional<ProgramState> execute(ProgramState programState)throws MyException {
        IValue value = condition.eval(programState.getSymTable(), programState.getHeap());
        if (!(value instanceof BoolValue(boolean booleanValue))) {
            throw new InvalidTypeException(condition.toString()+"Is not of type boolean");
        }
        if(booleanValue){
            stmt1.execute(programState);
        }
        else{
            stmt2.execute(programState);
        }

        return Optional.empty();
    }

    @Override
    public String toString() {
        return "if (" + condition.toString() + ") then " + stmt1.toString() + " else " + stmt2.toString();
    }
}
