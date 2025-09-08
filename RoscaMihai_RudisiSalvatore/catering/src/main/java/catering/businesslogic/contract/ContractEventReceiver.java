package catering.businesslogic.contract;

public interface ContractEventReceiver {

    public void updateContractCreated(ContractContext contract);

    public void updateStartDateChanged(ContractContext contract);

    public void updateEndDateChanged(ContractContext contract);

    public void updateHourlyPayChanged(ContractContext contract);

    public void updateWorkingHoursChanged(ContractContext contract);

    public void updateBonusChanged(ContractContext contract);

    public void updateTotalVacationDaysChanged(ContractContext contract);

    public void updateContractUpgraded(ContractContext contract);

    public void updateContractDeleted(int idContract);

    public ContractContext findContractById(int idContract);

    public boolean hasContract(int idStaffMember);

}
