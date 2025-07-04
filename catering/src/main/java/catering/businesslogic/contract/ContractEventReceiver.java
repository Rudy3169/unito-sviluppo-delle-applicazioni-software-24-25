package catering.businesslogic.contract;

public interface ContractEventReceiver {

    public void updateContractCreated(ContractContext contract);

    public void updateOccasionalCreated();

    public void updatePermanentCreated();

    public void updateContractDeleted(ContractContext contract);

    public void updateOccasionalDeleted();

    public void updatePermanentDeleted();

    public ContractContext findContractById(int id);

    public Occasional findOccasionalById(int id);

    public Permanent findPermanentById(int id);

    public Permanent findPermanentByVacation(int id);

    public void updateVacationAdded(int id);

}
