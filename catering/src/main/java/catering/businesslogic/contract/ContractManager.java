package catering.businesslogic.contract;

import java.util.ArrayList;

import catering.businesslogic.vacation.Vacation;

public class ContractManager implements ContractFactory{

    private ArrayList<ContractEventReceiver> eventReceivers;

    // GESTIRE OCCASIONALI E PERMANENTI IN TUTTE LE OPERAZIONI

    public ContractContext createContract(ContractContext contract) {
        notifyContractCreated(contract);
        return null;
    }

    public ContractContext getContract() { // se viene preso dal DB ok, se restituisce oggetto allora metodo va dentro Contract
        return null;
    }

    public void modifyContract(ContractContext contract) { // vedere se farlo per ogni singolo attributo

    }

    public void deleteContract(ContractContext contract) {
        notifyContractDeleted(contract);
    }

    public void addVacation(Vacation vacation) { 
        
    } 

    public void removeVacation() { 

    }

    public void upgradeToPermanent(ContractContext contract) {
        
    }

    public void downgradeToOccasional(ContractContext contract) {

    }

    public void addEventReceiver(ContractEventReceiver receiver) {
        eventReceivers.add(receiver);
    }

    public void removeEventReceiver(ContractEventReceiver receiver) {
        eventReceivers.remove(receiver);
    }

    private void notifyContractCreated(ContractContext contract) {
        for (ContractEventReceiver receiver : eventReceivers) {
            receiver.updateContractCreated(contract);
        }
    }

    private void notifyContractDeleted(ContractContext contract) {
        for (ContractEventReceiver receiver : eventReceivers) {
            receiver.updateContractDeleted(contract);
        }
    }

}
