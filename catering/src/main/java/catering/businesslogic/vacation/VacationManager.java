package catering.businesslogic.vacation;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.logging.Logger;

import catering.businesslogic.UseCaseLogicException;
import catering.util.LogManager;

public class VacationManager implements VacationFactory{

    // TODO: fare un metodo per validation user

    private static final Logger LOGGER = LogManager.getLogger(VacationManager.class);

    // TODO: serve currentVacation?? forse serve sostituire tutti Vacation con currenVacation

    private Vacation currentVacation;

    private ArrayList<VacationEventReceiver> eventReceivers;

    // CONSTRUCTOR, SETTER AND GETTER

    public VacationManager() {
        eventReceivers = new ArrayList<>();
    }

    // CRUD METHODS

    public int createVacation(LocalDate vacationStartDate, LocalDate vacationEndDate) throws UseCaseLogicException{
        LOGGER.info("Creating new vacation with start date " + vacationStartDate 
        + " and end date " + vacationEndDate);
        // TODO: get current user and check if is owner as the below example
        /*if (!user.isChef()) {
            throw new UseCaseLogicException("message");
        }*/
        validateVacationDates(vacationStartDate, vacationEndDate);
        currentVacation = new Vacation(vacationStartDate, vacationEndDate);
        validateVacationDuration(currentVacation);
        notifyVacationCreated(currentVacation);
        return currentVacation.getId();     
    }

    // static??
    public Vacation selectVacation(int id) throws UseCaseLogicException{ 
        LOGGER.info("Selecting a vacation");
        // TODO: get current user and check if is owner as the below example
        /*if (!user.isChef()) {
            throw new UseCaseLogicException("message");
        }*/
        if (eventReceivers.isEmpty())
            throw new IllegalStateException("No event receiver configured yet");
        VacationEventReceiver firstReceiver = eventReceivers.get(0);
        return firstReceiver.findVacationById(id);
    } 

    public int changeVacationPeriod(int id, LocalDate vacationStartDate, LocalDate vacationEndDate) throws UseCaseLogicException{
        if(vacationStartDate != null && vacationEndDate != null)
            return changeDates(id, vacationStartDate, vacationEndDate);
        else if(vacationStartDate != null)
            return changeStartDate(id, vacationStartDate);
        return changeEndDate(id, vacationEndDate);
    } 

    public int changeDates(int id, LocalDate vacationStartDate, LocalDate vacationEndDate) throws UseCaseLogicException {
        currentVacation = selectVacation(id);
        LOGGER.info("Changing a vacation's period");
        // TODO: get current user and check if is owner as the below example
        /*if (!user.isChef()) {
            throw new UseCaseLogicException("message");
        }*/
        validateVacationDates(vacationStartDate, vacationEndDate);
        Vacation tempVacation = new Vacation(vacationStartDate, vacationEndDate);
        validateVacationDuration(tempVacation);
        currentVacation = new Vacation(vacationStartDate, vacationEndDate);
        notifyPeriodChanged(currentVacation);
        return currentVacation.getVacationDays();
    }

    public int changeStartDate(int id, LocalDate starDate) throws UseCaseLogicException{
        currentVacation = selectVacation(id);
        LOGGER.info("Changing a vacation's start date");
        // TODO: get current user and check if is owner as the below example
        /*if (!user.isChef()) {
            throw new UseCaseLogicException("message");
        }*/
        validateVacationDates(starDate, currentVacation.getVacationEndDate());
        Vacation tempVacation = new Vacation(starDate, currentVacation.getVacationEndDate());
        validateVacationDuration(tempVacation);
        currentVacation.setVacationStartDate(starDate);
        currentVacation.setVacationDays(starDate, currentVacation.getVacationEndDate());
        notifyStartDateChanged(currentVacation);
        return currentVacation.getVacationDays();
    }

    public int changeEndDate(int id, LocalDate endDate) throws UseCaseLogicException{
        LOGGER.info("Changing a vacation's end date");
        // TODO: get current user and check if is owner as the below example
        /*if (!user.isChef()) {
            throw new UseCaseLogicException("message");
        }*/
        validateVacationDates(currentVacation.getVacationStartDate(), endDate);
        Vacation tempVacation = new Vacation(currentVacation.getVacationStartDate(), endDate);
        validateVacationDuration(tempVacation);
        currentVacation.setVacationEndDate(endDate);
        currentVacation.setVacationDays(currentVacation.getVacationStartDate(), endDate);
        notifyEndDateChanged(currentVacation);
        return currentVacation.getVacationDays();
    }

    public void deleteVacation(int id) throws UseCaseLogicException{
        currentVacation = selectVacation(id);
        LOGGER.info("Deleting a vacation");
        notifyVacationDeleted(currentVacation);
    }

    // LOGICA DI VALIDAZIONE

    public void validateVacationDates(LocalDate vacationStartDate, LocalDate vacationEndDate) throws UseCaseLogicException {
        if (vacationStartDate == null || vacationEndDate == null) {
            throw new UseCaseLogicException("Le date di inizio e fine vacanza non possono essere nulle.");
        }
        if (vacationStartDate.isBefore(LocalDate.now())) {
            throw new UseCaseLogicException("La data di inizio della vacanza non può essere nel passato.");
        }
        if (vacationEndDate.isBefore(vacationStartDate)) {
            throw new UseCaseLogicException("La data di fine della vacanza non può precedere la data di inizio.");
        }
    }

    public void validateVacationDuration(Vacation vacation) throws UseCaseLogicException {
        if (vacation.getVacationDays() < 1 && vacation.getVacationDays() > 30) {
            throw new UseCaseLogicException("La durata delle vacanza non è valida");
        }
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

    private void notifyPeriodChanged(Vacation vacation) {
        for (VacationEventReceiver receiver : eventReceivers) {
            receiver.updateEndDateChanged(vacation);
        }
    }

    private void notifyStartDateChanged(Vacation vacation) {
        for (VacationEventReceiver receiver : eventReceivers) {
            receiver.updateStartDateChanged(vacation);
        }
    }

    private void notifyEndDateChanged(Vacation vacation) {
        for (VacationEventReceiver receiver : eventReceivers) {
            receiver.updateEndDateChanged(vacation);
        }
    }

    private void notifyVacationDeleted(Vacation vacation) {
        for (VacationEventReceiver receiver : eventReceivers) {
            receiver.updateVacationDeleted(vacation);
        }
    }

}
