package catering.businesslogic.vacation;

import catering.service.ContractVacationService.ApprovalType;

public interface VacationEventReceiver {

    public void updateVacationCreated(Vacation vacation);

    public void updateStartDateChanged(Vacation vacation);

    public void updateEndDateChanged(Vacation vacation);

    public void updateVacationApproval(int idVacation, ApprovalType approvalType);

    public void updateVacationDeleted(int idVacation);

    public Vacation findVacationById(int idVacation);

    public boolean hasVacations(int idContract);

}
