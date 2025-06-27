package catering.businesslogic.vacation;

import java.util.ArrayList;

public class VacationManager implements VacationFactory{

    private Vacation currentVacation;

    private ArrayList<VacationEventReceiver> eventReceivers;

    public Vacation createVacation(Vacation vacation) {
        notifyVacationCreated(vacation);
        return null;
    }

    public Vacation getVacation() { // se viene preso dal DB ok, se restituisce oggetto allora metodo va dentro Vacation
        return null;
    } 

    public Vacation modifyVacation(Vacation vacation) { // vedere se farlo per ogni singolo attributo
        return null;
    } 

    public void deleteVacation(Vacation vacation) {
        notifyVacationDeleted(vacation);
    }

    public void addEventReceiver(VacationEventReceiver receiver) {
        eventReceivers.add(receiver);
    }

    public void removeEventReceiver(VacationEventReceiver receiver) {
        eventReceivers.remove(receiver);
    }

    private void notifyVacationCreated(Vacation vacation) {
        for (VacationEventReceiver receiver : eventReceivers) {
            receiver.updateVacationCreated(vacation);
        }
    }

    private void notifyVacationDeleted(Vacation vacation) {
        for (VacationEventReceiver receiver : eventReceivers) {
            receiver.updateVacationDeleted(vacation);
        }
    }

}
