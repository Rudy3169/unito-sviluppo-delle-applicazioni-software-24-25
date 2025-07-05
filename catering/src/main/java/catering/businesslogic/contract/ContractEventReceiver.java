package catering.businesslogic.contract;

public interface ContractEventReceiver {

    public void updateContractCreated(ContractContext contract);

    public void updateContractUpgraded(int idContract);

    public void updateContractDeleted(int idContract);

    public ContractContext findContractById(int idContract);

    public String findContractTypeById(int idContract);

}
