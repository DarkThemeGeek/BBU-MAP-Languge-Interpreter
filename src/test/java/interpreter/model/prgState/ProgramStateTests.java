package interpreter.model.prgState;

import interpreter.exceptions.FileException;
import interpreter.exceptions.MyException;
import interpreter.exceptions.StmtException;
import interpreter.model.exp.ValueExp;
import interpreter.model.stmt.IStmt;
import interpreter.model.stmt.OpenRFileStmt;
import interpreter.model.stmt.PrintStmt;
import interpreter.model.value.StringValue;
import interpreter.view.Example;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ProgramStateTests {
    @TempDir
    Path tempDir;

    private Path writeFile(String name, String content) throws MyException {
        try {
            Path file = tempDir.resolve(name);
            Files.writeString(file, content);
            return file;
        } catch (IOException e) {
            throw new FileException("could not create test file: " + e.getMessage());
        }
    }

    private void assertSectionsInOrder(String log) {
        int exeStack = log.indexOf("ExeStack:");
        int symTable = log.indexOf("SymTable:");
        int out = log.indexOf("Out:");
        int fileTable = log.indexOf("FileTable:");
        int heap = log.indexOf("Heap:");

        assertTrue(exeStack >= 0, "missing ExeStack section");
        assertTrue(symTable > exeStack, "SymTable must come after ExeStack");
        assertTrue(out > symTable, "Out must come after SymTable");
        assertTrue(fileTable > out, "FileTable must come after Out");
        assertTrue(heap > fileTable, "Heap must come after FileTable");
    }

    @Test
    void testToLogStringContainsFourSectionsInOrder() {
        ProgramState state = ProgramState.of(Example.ex1);
        assertSectionsInOrder(state.toLogString());
    }

    @Test
    void testToLogStringSectionsInOrderAfterExecution() throws MyException {
        ProgramState state = ProgramState.of(Example.ex1);
        IStmt stmt = state.getExeStack().pop();
        stmt.execute(state);
        assertSectionsInOrder(state.toLogString());
    }

    @Test
    void testToLogStringListsOpenFilesInFileTable() throws MyException {
        Path file = writeFile("input.txt", "42\n");
        ProgramState state = new ProgramState(1, new PrintStmt(new ValueExp(new StringValue(""))));
        new OpenRFileStmt(new ValueExp(new StringValue(file.toString()))).execute(state);

        String log = state.toLogString();
        assertSectionsInOrder(log);
        int fileTable = log.indexOf("FileTable:");
        assertTrue(log.substring(fileTable).contains(file.toString()));
    }

    @Test
    void testOfPutsProgramOnExecutionStack() {
        ProgramState state = ProgramState.of(Example.ex1);
        assertEquals(1, state.getExeStack().size());
        assertTrue(state.getSymTable().isEmpty());
        assertTrue(state.getOut().isEmpty());
        assertTrue(state.getFileTable().isEmpty());
        assertTrue(state.getHeap().getContent().isEmpty());
    }

    @Test
    void testProgramStateIdsAreDistinct() {
        ProgramState s1 = ProgramState.of(Example.ex1);
        ProgramState s2 = ProgramState.of(Example.ex2);
        ProgramState s3 = ProgramState.of(Example.ex3);

        assertNotEquals(s1.getId(), s2.getId());
        assertNotEquals(s1.getId(), s3.getId());
        assertNotEquals(s2.getId(), s3.getId());
    }

    @Test
    void testIsNotCompleted() throws MyException {
        ProgramState state = ProgramState.of(Example.ex1);
        assertTrue(state.isNotCompleted());

        while (state.isNotCompleted())
            state.oneStep();

        assertFalse(state.isNotCompleted());
    }

    @Test
    void testOneStepOnEmptyStackThrows() throws MyException {
        ProgramState state = ProgramState.of(Example.ex1);
        while (state.isNotCompleted())
            state.oneStep();

        assertThrows(StmtException.class, state::oneStep);
    }
}
