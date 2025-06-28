package catering.businesslogic.contract;

import catering.businesslogic.vacation.Vacation;

public interface ContractFactory {

    public ContractContext createContract(ContractContext contract);

    public ContractContext getContract(); // se viene preso dal DB ok, se restituisce oggetto allora metodo va dentro Contract

    public void modifyContract(ContractContext contract); // vedere se farlo per ogni singolo attributo

    public void deleteContract(ContractContext contract);

    public void addVacation(Vacation vacation);

    public void removeVacation();

    public void upgradeToPermanent(ContractContext contract);

    public void downgradeToOccasional(ContractContext contract); 

}
