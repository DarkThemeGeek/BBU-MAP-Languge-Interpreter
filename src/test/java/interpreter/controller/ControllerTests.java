package interpreter.controller;

import interpreter.exceptions.FileException;
import interpreter.exceptions.MyException;
import interpreter.exceptions.StmtException;
import interpreter.model.prgState.ProgramState;
import interpreter.model.value.IntValue;
import interpreter.view.Example;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ControllerTests {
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

    @Test
    void testRunExample1() throws MyException, InterruptedException {
        Controller controller = new Controller(false);

        controller.LoadProgram(Example.ex1);
        controller.allStep();

        ProgramState state = controller.getRepo().getProgramList().get(0);
        assertNotNull(state);

        assertFalse(state.getOut().isEmpty());
        assertEquals(2, ((IntValue) state.getOut().get(0)).val());
    }

    @Test
    void testRunExample2() throws MyException, InterruptedException {

        Controller controller = new Controller(false);

        controller.LoadProgram(Example.ex2);
        controller.allStep();

        ProgramState state = controller.getRepo().getProgramList().get(0);

        assertNotNull(state);
        assertFalse(state.getOut().isEmpty());
        assertEquals(18, ((IntValue) state.getOut().get(0)).val());
    }

    @Test
    void testRunExample3() throws MyException, InterruptedException {
        Controller controller = new Controller(false);

        controller.LoadProgram(Example.ex3);
        controller.allStep();

        ProgramState state = controller.getRepo().getProgramList().get(0);

        assertNotNull(state);
        assertFalse(state.getOut().isEmpty());
        assertEquals(2, ((IntValue) state.getOut().get(0)).val());
    }

    @Test
    void testRunExample4() throws MyException, InterruptedException {
        Path file = writeFile("test.in", "10\n20\n");
        Controller controller = new Controller(false);

        controller.LoadProgram(Example.fileExample(file.toString()));
        controller.allStep();

        ProgramState state = controller.getRepo().getProgramList().get(0);
        assertNotNull(state);
        assertEquals(2, state.getOut().size());
        assertEquals(10, ((IntValue) state.getOut().get(0)).val());
        assertEquals(20, ((IntValue) state.getOut().get(1)).val());
    }

    @Test
    void testRunExample4WithEmptyFile() throws MyException, InterruptedException {
        Path file = writeFile("empty.in", "");
        Controller controller = new Controller(false);

        controller.LoadProgram(Example.fileExample(file.toString()));
        controller.allStep();

        ProgramState state = controller.getRepo().getProgramList().get(0);
        assertNotNull(state);
        assertEquals(2, state.getOut().size());
        assertEquals(0, ((IntValue) state.getOut().get(0)).val());
        assertEquals(0, ((IntValue) state.getOut().get(1)).val());
    }

    @Test
    void testRunExample5() throws MyException, InterruptedException {
        Controller controller = new Controller(false);

        controller.LoadProgram(Example.ex5);
        controller.allStep();

        ProgramState state = controller.getRepo().getProgramList().get(0);
        assertNotNull(state);
        assertEquals(1, state.getOut().size());
        assertEquals(5, ((IntValue) state.getOut().get(0)).val());
    }

    @Test
    void testRunExample7() throws MyException, InterruptedException {
        Controller controller = new Controller(false);
        controller.LoadProgram(Example.ex7);
        controller.allStep();

        var out = controller.getRepo().getProgramList().get(0).getOut();
        assertEquals(2, out.size());
        assertEquals(20, ((IntValue) out.get(0)).val());
        assertEquals(25, ((IntValue) out.get(1)).val());
    }

    @Test
    void testRunExample8() throws MyException, InterruptedException {
        Controller controller = new Controller(false);
        controller.LoadProgram(Example.ex8);
        controller.allStep();

        var out = controller.getRepo().getProgramList().get(0).getOut();
        assertEquals(2, out.size());
        assertEquals(20, ((IntValue) out.get(0)).val());
        assertEquals(35, ((IntValue) out.get(1)).val());
    }

    @Test
    void testRunExample9() throws MyException, InterruptedException {
        Controller controller = new Controller(false);
        controller.LoadProgram(Example.ex9);
        controller.allStep();

        var out = controller.getRepo().getProgramList().get(0).getOut();
        assertEquals(1, out.size());
        assertEquals(20, ((IntValue) out.get(0)).val());
    }


    @Test
    void testRemoveCompletedPrgKeepsOnlyRunningStates() throws MyException {
        Controller controller = new Controller(false);
        ProgramState running = ProgramState.of(Example.ex1);
        ProgramState finished = ProgramState.of(Example.ex1);
        while (finished.isNotCompleted())
            finished.getExeStack().pop();

        List<ProgramState> result = controller.removeCompletedPrg(List.of(running, finished));

        assertEquals(1, result.size());
        assertSame(running, result.get(0));
        assertTrue(result.get(0).isNotCompleted());
    }

    @Test
    void testRunExample11() throws MyException, InterruptedException {
        Controller controller = new Controller(false);
        controller.LoadProgram(Example.ex11);
        controller.allStep();

        List<Integer> printed = controller.getRepo().getProgramList().get(0).getOut()
                .toList().stream().map(v -> ((IntValue) v).val()).toList();

        // section 1.4: parent prints 10 and 30, forked child prints 32 and 30
        assertEquals(4, printed.size());
        assertEquals(1, printed.stream().filter(v -> v == 10).count());
        assertEquals(1, printed.stream().filter(v -> v == 32).count());
        assertEquals(2, printed.stream().filter(v -> v == 30).count());
    }

    @Test
    void testControllerWithEmptyStackExceptionMessage() {
        StmtException ex = new StmtException("program state stack is empty");
        assertEquals("program state stack is empty", ex.getMessage());
    }
}
