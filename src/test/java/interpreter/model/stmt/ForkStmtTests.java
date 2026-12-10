package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.exp.ValueExp;
import interpreter.model.prgState.ProgramState;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ForkStmtTests {
    @Test
    void testForkCreatesChildWithCopiedSymTable() throws MyException {
        ProgramState parent = new ProgramState(1, new PrintStmt(new ValueExp(new IntValue(0))));
        parent.getSymTable().add("v", new IntValue(10));

        Optional<ProgramState> result = new ForkStmt(new PrintStmt(new ValueExp(new IntValue(1)))).execute(parent);

        assertTrue(result.isPresent());
        ProgramState child = result.get();
        assertNotSame(parent, child);
        assertNotEquals(parent.getId(), child.getId());
        assertEquals(10, ((IntValue) child.getSymTable().get("v")).val());

        child.getSymTable().add("onlyInChild", new IntValue(2));
        child.getSymTable().add("v", new IntValue(99));
        assertFalse(parent.getSymTable().containsKey("onlyInChild"));
        assertEquals(10, ((IntValue) parent.getSymTable().get("v")).val());
    }

    @Test
    void testForkSharesOutHeapAndFileTable() throws MyException {
        ProgramState parent = new ProgramState(1, new PrintStmt(new ValueExp(new IntValue(0))));
        parent.getHeap().allocate(new IntValue(7));

        ProgramState child = new ForkStmt(new PrintStmt(new ValueExp(new IntValue(1))))
                .execute(parent).orElseThrow();

        assertSame(parent.getOut(), child.getOut());
        assertSame(parent.getHeap(), child.getHeap());
        assertSame(parent.getFileTable(), child.getFileTable());
    }

    @Test
    void testChildStackContainsOnlyForkedStatement() throws MyException {
        ProgramState parent = new ProgramState(1, new PrintStmt(new ValueExp(new IntValue(0))));
        IStmt body = new PrintStmt(new ValueExp(new IntValue(1)));

        ProgramState child = new ForkStmt(body).execute(parent).orElseThrow();

        assertEquals(1, child.getExeStack().size());
        assertSame(body, child.getExeStack().pop());
    }

    @Test
    void testToString() {
        ForkStmt stmt = new ForkStmt(new PrintStmt(new ValueExp(new IntValue(1))));
        assertEquals("fork(print(1))", stmt.toString());
    }
}
