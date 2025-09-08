package catering.businesslogic.vacation;

import java.util.HashSet;

import catering.service.StaffContractVacationService.ApprovalType;

public interface VacationEventReceiver {

    public void updateVacationCreated(Vacation vacation);

    public void updateStartDateChanged(Vacation vacation);

    public void updateEndDateChanged(Vacation vacation);

    public void updateVacationApproval(int idVacation, ApprovalType approvalType);

    public void updateVacationDeleted(int idVacation);

    public Vacation findVacationById(int idVacation);

    public boolean hasVacations(int idContract);

    public HashSet<Integer> findVacationsByContract(int idContract);

}
