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

public class Repo implements IRepo{
    private List<List<ProgramState>> savedProgramStates;
    private List<ProgramState> currentProgramStates;
    private final String logFilePath;

    public Repo(List< ProgramState> programStates, String logFilePath) {
        currentProgramStates=programStates;
        this.logFilePath = logFilePath;
        savedProgramStates=new ArrayList<>();
    }
    public void updateState(ProgramState programState){
        savedProgramStates.get(programState.getId()).add(currentProgramStates.get(programState.getId()));
        currentProgramStates.set(programState.getId(),programState);
    }

    public ProgramState getProgramState(int id) {
        return currentProgramStates.get(id);
    }

    @Override
    public List<ProgramState> getProgramList() {
        return List.of();
    }

    @Override
    public void setProgramList(List<ProgramState> prgList) {

    }

    @Override
    public void loadProgram(IStmt program) {
        savedProgramStates=new ArrayList<>();
        //creating a program state
        currentProgramStates=List.of(new ProgramState(program));
    }
    @Override
    public void logProgramStateExec(ProgramState programState) throws MyException {
        try (var logFile = new PrintWriter(
                new BufferedWriter(new FileWriter(logFilePath, true)))) { // append
            logFile.println(getProgramState().toLogString());
        } catch (IOException e) {
            throw new RepoException("cannot write the log file " + logFilePath
                    + ": " + e.getMessage());
        }
    }

    @Override
    public void logToConsole() {
        IO.println(currentProgramState.toString());
    }

    public final List<ProgramState> getSavedProgramStates(List<ProgramState> savedProgramStates) {
        return savedProgramStates;
    }
}
