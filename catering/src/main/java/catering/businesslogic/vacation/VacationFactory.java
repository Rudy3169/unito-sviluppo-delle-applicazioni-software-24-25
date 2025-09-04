package catering.businesslogic.vacation;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import catering.businesslogic.UseCaseLogicException;
import catering.service.StaffContractVacationService.ApprovalType;

public interface VacationFactory {

    public int createVacation(LocalDate vacationStartDate, LocalDate vacationEndDate, int idContract) throws UseCaseLogicException;

    public Vacation selectVacation(int idVacation) throws UseCaseLogicException; 

    public HashSet<Integer> selectIdVacationsByIdContract(int idVacation) throws UseCaseLogicException;

    public void modifyVacationStartDate(int idVacation, LocalDate vacationStartDate) throws UseCaseLogicException;

    public void modifyVacationEndDate(int idVacation, LocalDate vacationEndDate) throws UseCaseLogicException;

    public void approvalVacation(int idVacation, ApprovalType ApprovalType) throws UseCaseLogicException;

    public boolean hasVacations(int idContract) throws UseCaseLogicException;

    public void deleteVacation(int idVacation) throws UseCaseLogicException;

}
