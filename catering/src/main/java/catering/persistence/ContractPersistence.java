package catering.persistence;

import catering.businesslogic.contract.ContractContext;
import catering.businesslogic.contract.ContractEventReceiver;
import catering.businesslogic.contract.ContractType;
import catering.businesslogic.contract.Occasional;
import catering.businesslogic.contract.Permanent;

public class ContractPersistence implements ContractEventReceiver{

    public void updateContractCreated(ContractContext contract) {

    }

    public void updateOccasionalCreated() {

    }

    public void updatePermanentCreated() {

    }

    public void updateContractDeleted(ContractContext contract) {
        
    }

    public void updateOccasionalDeleted() {
        
    }

    public void updatePermanentDeleted() {
        
    }

    public ContractContext findContractById(int id) {
        return null;
    }

    public Occasional findOccasionalById(int id) {
        return null;
    }

    public Permanent findPermanentById(int id) {
        return null;
    }

    public Permanent findPermanentByVacation(int id) {
        return null;
    }

    public void updateVacationAdded(int id) { 

    }

}
