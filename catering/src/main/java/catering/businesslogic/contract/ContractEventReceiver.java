package catering.businesslogic.contract;

public interface ContractEventReceiver {

    public void updateContractCreated(ContractContext contract);

    public void updateContractDeleted(ContractContext contract);

}
