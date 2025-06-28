package catering.service;

import catering.businesslogic.contract.ContractContext;
import catering.businesslogic.contract.ContractManager;
import catering.businesslogic.staff.StaffManager;

public class StaffContractService {

    private StaffManager staffManager;

    private ContractManager contractManager;

    public void createAndAddContract() {
        // gestire errori tipo transazioni
        ContractContext contract = contractManager.createContract(null);
        staffManager.addContract(contract);
    }

    public void deleteAndRemoveContract() {
        // gestire errori tipo transazioni
        contractManager.deleteContract(null);
        staffManager.removeContract();
    }

}
