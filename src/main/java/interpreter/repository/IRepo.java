package interpreter.repository;

import interpreter.exceptions.MyException;
import interpreter.model.prgState.ProgramState;
import interpreter.model.stmt.IStmt;

import java.util.List;

public interface IRepo {

    ProgramState getProgramState(int id);
    List<ProgramState> getProgramList();
    void setProgramList(List<ProgramState> prgList);

    public void loadProgram(IStmt program);
    public void updateState(ProgramState programState);
    public void logProgramStateExec(ProgramState programState) throws MyException;
    public void logToConsole();
    List<List<ProgramState>> getSavedProgramStates();
}
