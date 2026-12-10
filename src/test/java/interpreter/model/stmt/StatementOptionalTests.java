package interpreter.model.stmt;

import interpreter.exceptions.FileException;
import interpreter.exceptions.MyException;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VariableExp;
import interpreter.model.prgState.ProgramState;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import interpreter.model.value.StringValue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/** The A2-A4 statements (all except fork) return Optional.empty(). */
class StatementOptionalTests {
    @TempDir
    Path tempDir;

    private ProgramState newState() {
        return new ProgramState(1, new PrintStmt(new ValueExp(new IntValue(0))));
    }

    private Path writeFile(String name, String content) throws MyException {
        try {
            Path file = tempDir.resolve(name);
            Files.writeString(file, content);
            return file;
        } catch (IOException e) {
            throw new FileException("could not create test file: " + e.getMessage());
        }
    }

    @Test
    void a2StatementsReturnEmpty() throws MyException {
        ProgramState state = newState();

        assertTrue(new VariableDeclarationStmt("v", new IntType()).execute(state).isEmpty());
        assertTrue(new AssignStmt("v", new ValueExp(new IntValue(5))).execute(state).isEmpty());
        assertTrue(new PrintStmt(new VariableExp("v")).execute(state).isEmpty());
    }

    @Test
    void a2CompoundAndNoOpReturnEmpty() throws MyException {
        ProgramState state = newState();

        assertTrue(new CompStmt(new VariableDeclarationStmt("v", new IntType()),
                new PrintStmt(new ValueExp(new IntValue(1)))).execute(state).isEmpty());
        assertTrue(new NoOperationStmt(new PrintStmt(new ValueExp(new IntValue(0))))
                .execute(state).isEmpty());
    }

    @Test
    void a3IfReturnsEmpty() throws MyException {
        ProgramState state = newState();

        assertTrue(new IfStmt(new ValueExp(new interpreter.model.value.BoolValue(true)),
                new PrintStmt(new ValueExp(new IntValue(1))),
                new PrintStmt(new ValueExp(new IntValue(2)))).execute(state).isEmpty());
    }

    @Test
    void a4HeapStatementsReturnEmpty() throws MyException {
        ProgramState state = newState();
        state.getSymTable().add("a", new RefValue(0, new IntType()));

        assertTrue(new NewStmt("a", new ValueExp(new IntValue(20))).execute(state).isEmpty());
        assertTrue(new WriteHeapStmt("a", new ValueExp(new IntValue(30))).execute(state).isEmpty());
    }

    @Test
    void a4WhileReturnsEmpty() throws MyException {
        ProgramState state = newState();

        assertTrue(new WhileStmt(new ValueExp(new interpreter.model.value.BoolValue(false)),
                new PrintStmt(new ValueExp(new IntValue(1)))).execute(state).isEmpty());
    }

    @Test
    void a4FileStatementsReturnEmpty() throws MyException {
        Path file = writeFile("in.txt", "42\n");
        ProgramState state = newState();
        state.getSymTable().add("varf", new StringValue(file.toString()));
        assertTrue(new VariableDeclarationStmt("varc", new IntType()).execute(state).isEmpty());

        assertTrue(new OpenRFileStmt(new VariableExp("varf")).execute(state).isEmpty());
        assertTrue(new ReadFileStmt(new VariableExp("varf"), "varc").execute(state).isEmpty());
        assertTrue(new CloseRFileStmt(new VariableExp("varf")).execute(state).isEmpty());
    }
}
