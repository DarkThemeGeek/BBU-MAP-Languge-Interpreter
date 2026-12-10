package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StmtException;
import interpreter.model.adt.IHeap;
import interpreter.model.adt.IStack;
import interpreter.model.prgState.ProgramState;
import interpreter.model.stmt.IStmt;
import interpreter.repository.IRepo;
import interpreter.repository.Repo;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.*;
import java.util.stream.Collectors;

import static interpreter.controller.GarbageCollector.getAddrFromSymTable;
import static interpreter.controller.GarbageCollector.safeGarbageCollector;

public class Controller {
    private final IRepo repo;
    private boolean displayFlag;
    private ExecutorService executor;
    public final IRepo getRepo() {
        return repo;
    }

    public boolean isDisplayFlag() {
        return displayFlag;
    }

    public void setDisplayFlag(boolean displayFlag) {
        this.displayFlag = displayFlag;
    }

    public Controller(boolean displayFlag) {
        repo = new Repo(new ArrayList<>(), "");
        this.displayFlag = displayFlag;
    }

    public Controller(Repo repo, boolean displayFlag) {
        this.repo = repo;
        this.displayFlag = displayFlag;
    }

//    /** Executes one step of the first program in the repository. */
//    public ProgramState oneStep() throws MyException {
//        List<ProgramState> programs = repo.getProgramList();
//        if (programs == null || programs.isEmpty())
//            throw new StmtException("program state stack is empty");
//        return step(programs.get(0));
//    }

    private ProgramState step(ProgramState state) throws MyException {
        IStack<IStmt> stack = state.getExeStack();
        if (stack.isEmpty()) throw new StmtException("program state stack is empty");

        IStmt crtStmt = stack.pop();
        Optional<ProgramState> forked = crtStmt.execute(state);
        if (forked.isPresent()) {
            List<ProgramState> programs = new ArrayList<>(repo.getProgramList());
            programs.add(forked.get());
            repo.setProgramList(programs);
        }
        state.getHeap().setContent(GarbageCollector.safeGarbageCollector(
                getAddrFromSymTable(state.getSymTable().toMap().values()),
                state.getHeap().getContent()));
        return state;
    }

    public void allStep() throws MyException, InterruptedException {

        executor = Executors.newFixedThreadPool(2);
        try {
            List<ProgramState> prgList = removeCompletedPrg(repo.getProgramList());
            while (!prgList.isEmpty()) {
                collectGarbage(prgList); // section 2.7
                oneStepForAllPrg(prgList);
                prgList = removeCompletedPrg(repo.getProgramList());
            }
        } finally {
            executor.shutdownNow(); // also after an error
        }
    }
    void oneStepForAllPrg(List<ProgramState> prgList) throws MyException, InterruptedException {
        if (displayFlag) {
            for (ProgramState prg : prgList) repo.logProgramStateExec(prg); // before the step
        }
        List<Callable<Optional<ProgramState>>> callList = prgList.stream()
                .map(p -> (Callable<Optional<ProgramState>>) p::oneStep)
                .toList();
        List<ProgramState> newPrgList = new ArrayList<>();
        for (Future<Optional<ProgramState>> future : executor.invokeAll(callList)) {
            try {
                future.get().ifPresent(newPrgList::add); // a new thread?
            } catch (ExecutionException e) { // a statement failed
                if (e.getCause() instanceof MyException me) throw me;
                throw new MyException("unexpected error: " + e.getCause());
            }
        }
        prgList.addAll(newPrgList); // the new threads
        if (displayFlag) {
            for (ProgramState prg : prgList) repo.logProgramStateExec(prg); // after the step
        }
        repo.setProgramList(prgList);
    }

    List<ProgramState> removeCompletedPrg(List<ProgramState> inPrgList) {
        return inPrgList.stream()
                .filter(ProgramState::isNotCompleted)
                .collect(Collectors.toList()); // a mutable list
    }

    private void collectGarbage(List<ProgramState> prgList) {
        Set<Integer> roots = getAddrFromSymTable(prgList.stream()
                .flatMap(p -> p.getSymTable().toMap().values().stream())
                .toList()); // the values of ALL SymTables
        IHeap heap = prgList.getFirst().getHeap(); // shared by all threads
        heap.setContent(safeGarbageCollector(roots, heap.getContent()));
    }

    public void LoadProgram(IStmt program) {
        repo.loadProgram(program);
    }
}
