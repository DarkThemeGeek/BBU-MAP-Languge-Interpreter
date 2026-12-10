package interpreter.repository;

import interpreter.exceptions.MyException;
import interpreter.exceptions.RepoException;
import interpreter.model.prgState.ProgramState;
import interpreter.view.Example;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RepoTests {
    @TempDir
    Path tempDir;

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
    void testLogProgramStateExecWritesFourSectionsInOrder() throws MyException {
        Path logFile = tempDir.resolve("log.txt");
        ProgramState state = ProgramState.of(Example.ex1);
        Repo repo = new Repo(List.of(state), logFile.toString());

        repo.logProgramStateExec(state);

        assertTrue(Files.exists(logFile));
        String log;
        try {
            log = Files.readString(logFile);
        } catch (IOException e) {
            throw new RepoException("could not read test log file: " + e.getMessage());
        }
        assertSectionsInOrder(log);
    }

    @Test
    void testLogProgramStateExecAppends() throws MyException {
        Path logFile = tempDir.resolve("log.txt");
        ProgramState state = ProgramState.of(Example.ex1);
        Repo repo = new Repo(List.of(state), logFile.toString());

        repo.logProgramStateExec(state);
        repo.logProgramStateExec(state);

        String log;
        try {
            log = Files.readString(logFile);
        } catch (IOException e) {
            throw new RepoException("could not read test log file: " + e.getMessage());
        }
        assertEquals(2, countOccurrences(log, "ExeStack:"));
        assertEquals(2, countOccurrences(log, "FileTable:"));
    }

    @Test
    void testLogProgramStateExecToInvalidPathThrowsRepoException() {
        Path invalidPath = tempDir.resolve("missing-dir").resolve("log.txt");
        Repo repo = new Repo(List.of(ProgramState.of(Example.ex1)), invalidPath.toString());

        assertThrows(RepoException.class, () -> repo.logProgramStateExec(ProgramState.of(Example.ex1)));
    }

    @Test
    void testGetProgramStateReturnsCurrentState() {
        ProgramState state = ProgramState.of(Example.ex1);
        Repo repo = new Repo(List.of(state), tempDir.resolve("log.txt").toString());
        assertSame(state, repo.getProgramState(state.getId()));
    }

    @Test
    void testLoadProgramReplacesCurrentState() {
        Repo repo = new Repo(List.of(ProgramState.of(Example.ex1)), tempDir.resolve("log.txt").toString());
        repo.loadProgram(Example.ex5);

        ProgramState state = repo.getProgramList().get(0);
        assertNotNull(state);
        assertEquals(Example.ex5.toString(), state.getExeStack().toList().get(0).toString());
    }

    private int countOccurrences(String text, String token) {
        int count = 0;
        int index = 0;
        while ((index = text.indexOf(token, index)) != -1) {
            count++;
            index += token.length();
        }
        return count;
    }
}
