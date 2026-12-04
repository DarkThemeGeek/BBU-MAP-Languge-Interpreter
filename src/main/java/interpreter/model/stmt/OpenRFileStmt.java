package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StmtException;
import interpreter.model.exp.IExp;
import interpreter.model.prgState.ProgramState;
import interpreter.model.value.StringValue;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Optional;

public record OpenRFileStmt(IExp exp) implements IStmt { // S8
    @Override
    public Optional<ProgramState> execute(ProgramState state) throws MyException {
        if (!(exp.eval(state.getSymTable(),state.getHeap() ) instanceof StringValue fileName))
            throw new StmtException("openRFile: " + exp + " is not a string");
        var fileTable = state.getFileTable();
        if (fileTable.containsKey(fileName))
            throw new StmtException("openRFile: " + fileName + " is already open");
        try {
            // no try-with-resources: the file must stay open until closeRFile
            var reader = new BufferedReader(new FileReader(fileName.val()));
            fileTable.add(fileName, reader);
        } catch (IOException e) {
            throw new StmtException("openRFile: cannot open " + fileName + ": " + e.getMessage());
        }
        return Optional.empty();
    }
    @Override public String toString() { return "openRFile(" + exp + ")"; }
}
