package interpreter.model.prgState;

import interpreter.model.adt.*;
import interpreter.model.stmt.IStmt;
import interpreter.model.value.IValue;
import interpreter.model.value.StringValue;

import java.io.BufferedReader;

public class ProgramState {
    private MyStack<IStmt> exeStack;
    private MyDictionary<String, IValue> symTable;
    private IList<IValue> out;
    private IDictionary<StringValue, BufferedReader> fileTable;
    private final int id; // new in A5
    private static int nextId = 1;

    private static synchronized int newId() { return nextId++; }
    public int getId() { return id; }


    private MyHeap heap;
    private final IStmt originalProgram;

    public ProgramState(MyDictionary<String, IValue> symTable, MyStack<IStmt> exeStack, IList<IValue> out, int id, IStmt originalProgram, MyDictionary<StringValue, BufferedReader> fileTable, MyHeap heap) {
        this.symTable = symTable;
        this.exeStack = exeStack;
        this.out = out;
        this.id = id;
        this.originalProgram = originalProgram;
        this.fileTable = fileTable;
        this.heap = heap;
        exeStack.push(originalProgram);

    }

    public String toLogString() {
        var sb = new StringBuilder();
        sb.append("ExeStack:\n");
        exeStack.toList().forEach(s -> sb.append(s).append('\n'));
        sb.append("SymTable:\n");
        symTable.toMap().forEach((k, v) ->
                sb.append(k).append(" --> ").append(v).append('\n'));
        sb.append("Out:\n");
        out.toList().forEach(v -> sb.append(v).append('\n'));
        sb.append("FileTable:\n");
        fileTable.toMap().keySet().forEach(f -> sb.append(f.val()).append('\n'));
        sb.append("Heap:\n");
        heap.getContent().forEach((k, v) -> sb.append(k).append(" --> ").append(v).append('\n'));
        return sb.toString();
    }

    //Constructor
    public static ProgramState of(IStmt programEntry) {
        return new ProgramState( programEntry);
    }

    public ProgramState( IStmt programEntry) {
        this.id = newId();
        this.originalProgram = programEntry;
        this.exeStack = new MyStack<>();
        this.symTable = new MyDictionary<>();
        this.fileTable = new MyDictionary<>();
        this.heap = new MyHeap();
        this.out = new MyList<>();
        exeStack.push   (originalProgram);

    }

    public IStack<IStmt> getExeStack() {
        return exeStack;
    }

    ;

    public MyDictionary<String, IValue> getSymTable() {
        return symTable;
    }

    public IList<IValue> getOut() {
        return out;
    }

    public MyHeap getHeap() {return heap;}

    @Override
    public String toString() {
        return "-------Execution Stack-------: \n" + exeStack.toString() +
                "\n-------Symbol Table-----:\n" + symTable.toString() +
                "\n--------Output--------: \n" + out.toString() +
                "\n--------Heap----------: \n" + heap.toString();

    }

    public IDictionary<StringValue, BufferedReader> getFileTable() {
        return fileTable;
    }

}

