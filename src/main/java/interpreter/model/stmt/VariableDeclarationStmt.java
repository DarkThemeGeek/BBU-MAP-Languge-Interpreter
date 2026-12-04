package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.prgState.ProgramState;
import interpreter.exceptions.VariableAlreadyDefinedException;
import interpreter.model.type.IType;

import java.util.Optional;

public record VariableDeclarationStmt(String variableName,IType type) implements IStmt {

    @Override
    public Optional<ProgramState> execute(ProgramState programState) throws MyException {
        if (programState.getSymTable().containsKey(variableName)) {
            throw new VariableAlreadyDefinedException(variableName+" already exists");
        }
        programState.getSymTable().add(variableName,type.defaultValue());
        return  Optional.empty();
    }
    public String toString(){
        return type.toString() + " " + variableName;
    }
}
