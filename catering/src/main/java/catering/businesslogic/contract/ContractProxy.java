package catering.businesslogic.contract;

import catering.businesslogic.user.User;
import catering.businesslogic.vacation.Vacation;

public class ContractProxy implements ContractFactory{

    private User user;

    private ContractManager contractManager;

    public ContractContext createContract(ContractContext contract) {
        // controlli
        return contractManager.createContract(contract);
    }

    public ContractContext getContract() { // se viene preso dal DB ok, se restituisce oggetto allora metodo va dentro Contract
        // controlli
        return contractManager.getContract();
    }

    public void modifyContract(ContractContext contract) { // vedere se farlo per ogni singolo attributo
        // controlli
        contractManager.modifyContract(contract);
    }

    public void deleteContract(ContractContext contract) {
        // controlli
        contractManager.deleteContract(contract);
    }

    public void addVacation(Vacation vacation) {
        // controlli
        contractManager.addVacation(vacation);
    }

    public void removeVacation() {
        // controlli
        contractManager.removeVacation();
    }

    public void upgradeToPermanent(ContractContext contract) {
        // controlli
        contractManager.upgradeToPermanent(contract);
    }

    public void downgradeToOccasional(ContractContext contract) {
        // controlli
        contractManager.downgradeToOccasional(contract);
    }

}
