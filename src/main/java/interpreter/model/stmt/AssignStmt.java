package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.prgState.ProgramState;
import interpreter.exceptions.InvalidTypeException;
import interpreter.exceptions.VariableNotDefinedException;
import interpreter.model.exp.IExp;
import interpreter.model.value.IValue;

import java.util.Optional;

public record AssignStmt(String varName, IExp exp) implements IStmt {
        @Override
        public Optional<ProgramState> execute(ProgramState state)  throws MyException {

            var symTable = state.getSymTable();

            if (!symTable.containsKey(varName))
                throw new VariableNotDefinedException("variable " + varName + " was not declared");

            IValue val = exp.eval(symTable,state.getHeap() );

            if (!val.getType().equals(symTable.get(varName).getType()))
                throw new InvalidTypeException("declared type of variable " + varName
                        + " and type of the assigned expression do not match");
            symTable.add(varName, val);
            return Optional.empty();

        }
        @Override public String toString() { return varName + " = " + exp; }

    }
