package interpreter.repository;

import interpreter.exceptions.MyException;
import interpreter.exceptions.RepoException;
import interpreter.model.prgState.ProgramState;
import interpreter.model.stmt.IStmt;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

public class Repo implements IRepo {
    private List<List<ProgramState>> savedProgramStates;
    private List<ProgramState> currentProgramStates;
    private final String logFilePath;

    public Repo(List<ProgramState> programStates, String logFilePath) {
        currentProgramStates = programStates;
        this.logFilePath = logFilePath;
        savedProgramStates = new ArrayList<>();
    }

    @Override
    public void updateState(ProgramState programState) {
        int index = indexOf(programState.getId());
        while (savedProgramStates.size() <= index)
            savedProgramStates.add(new ArrayList<>());
        savedProgramStates.get(index).add(currentProgramStates.get(index));
        currentProgramStates.set(index, programState);
    }

    private int indexOf(int id) {
        for (int i = 0; i < currentProgramStates.size(); i++) {
            if (currentProgramStates.get(i).getId() == id) return i;
        }
        throw new IllegalArgumentException("No program state with id " + id);
    }

    @Override
    public ProgramState getProgramState(int id) {
        return currentProgramStates.get(indexOf(id));
    }

    @Override
    public List<ProgramState> getProgramList() {
        return currentProgramStates;
    }

    @Override
    public void setProgramList(List<ProgramState> prgList) {
        currentProgramStates = prgList;
    }

    @Override
    public void loadProgram(IStmt program) {
        savedProgramStates = new ArrayList<>();
        currentProgramStates = new ArrayList<>();
        currentProgramStates.add(new ProgramState(program));
    }

    @Override
    public void logProgramStateExec(ProgramState programState) throws MyException {
        try (var logFile = new PrintWriter(
                new BufferedWriter(new FileWriter(logFilePath, true)))) { // append
            logFile.println(programState.toLogString());
        } catch (IOException e) {
            throw new RepoException("cannot write the log file " + logFilePath
                    + ": " + e.getMessage());
        }
        logToConsole();
    }

    @Override
    public void logToConsole() {
        currentProgramStates.forEach(state->IO.println(state.toLogString()));
    }

    public final List<List<ProgramState>> getSavedProgramStates() {
        return savedProgramStates;
    }
}
