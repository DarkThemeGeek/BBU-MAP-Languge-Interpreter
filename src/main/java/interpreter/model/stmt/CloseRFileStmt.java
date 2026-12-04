package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StmtException;
import interpreter.model.exp.IExp;
import interpreter.model.prgState.ProgramState;
import interpreter.model.value.StringValue;

import java.io.IOException;
import java.util.Optional;

public record CloseRFileStmt(IExp exp) implements IStmt{
    @Override
    public Optional<ProgramState> execute(ProgramState state) throws MyException {
        if (!(exp.eval(state.getSymTable(),state.getHeap() ) instanceof StringValue fileName))
            throw new StmtException("closeRFile: " + exp + " is not a string");
        var fileTable = state.getFileTable();
        if (!fileTable.containsKey(fileName))
            throw new StmtException("closeRFile: " + fileName + " is not open");
        try {
            // no try-with-resources: the file must stay open until closeRFile
            var fileReader=fileTable.get(fileName);
            fileReader.close();

        } catch (IOException e) {
            throw new StmtException("closeRFile: cannot close " + fileName + ": " + e.getMessage());
        }
        return Optional.empty();
    }
    @Override public String toString() { return "closeRFile(" + exp + ")"; }
}
