package catering.businesslogic.vacation;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.logging.Logger;

import catering.businesslogic.UseCaseLogicException;
import catering.businesslogic.user.User;
import catering.util.LogManager;

public class VacationManager implements VacationFactory {

    // TODO: fare un metodo per validation user

    // TODO: passare alle notify solo attributi che servono

    private static final Logger LOGGER = LogManager.getLogger(VacationManager.class);

    // TODO: serve currentVacation?? forse serve sostituire tutti Vacation con currenVacation

    private Vacation currentVacation;

    private ArrayList<VacationEventReceiver> eventReceivers;

    public enum UpdateField {
        START_DATE,
        END_DATE,
        BOTH_DATES
    }

    // CONSTRUCTOR, SETTER AND GETTER

    public VacationManager() {
        eventReceivers = new ArrayList<>();
    }

    // CRUD METHODS

    public int createVacation(LocalDate vacationStartDate, LocalDate vacationEndDate, int idContract) throws UseCaseLogicException{
        LOGGER.info("Creating new vacation with start date " + vacationStartDate 
        + " and end date " + vacationEndDate);
        // TODO: get current user and check if is owner as the below example
        /*if (!user.isChef()) {
            throw new UseCaseLogicException("message");
        }*/
        validateVacationDates(vacationStartDate, vacationEndDate);
        currentVacation = new Vacation(vacationStartDate, vacationEndDate, idContract);
        notifyVacationCreated(currentVacation);
        return currentVacation.getId();     
    }

    // static??
    public Vacation selectVacation(int idVacation) throws UseCaseLogicException { 
        LOGGER.info("Selecting a vacation");
        // TODO: get current user and check if is owner as the below example
        /*if (!user.isChef()) {
            throw new UseCaseLogicException("message");
        }*/
        if (eventReceivers.isEmpty())
            throw new IllegalStateException("No event receiver configured yet");
        VacationEventReceiver firstReceiver = eventReceivers.get(0);
        return firstReceiver.findVacationById(idVacation);
    } 

    public int changeVacationPeriod(int idVacation, LocalDate vacationStartDate, LocalDate vacationEndDate) throws UseCaseLogicException {
        if(vacationStartDate != null && vacationEndDate != null)
            return changeDates(idVacation, vacationStartDate, vacationEndDate);
        else if(vacationStartDate != null)
            return changeStartDate(idVacation, vacationStartDate);
        else if(vacationEndDate != null)
            changeEndDate(idVacation, vacationEndDate);
        throw new UseCaseLogicException("Date inserite entrambe null");
    } 

    public int changeDates(int idVacation, LocalDate vacationStartDate, LocalDate vacationEndDate) throws UseCaseLogicException {
        validateVacationDates(vacationStartDate, vacationEndDate);
        LOGGER.info("Changing a vacation's period");
        // TODO: get current user and check if is owner as the below example
        /*if (!user.isChef()) {
            throw new UseCaseLogicException("message");
        }*/
        currentVacation = new Vacation(idVacation, vacationStartDate, vacationEndDate);
        notifyVacationUpdated(currentVacation, UpdateField.BOTH_DATES);
        return currentVacation.getVacationDays();
    }

    public int changeStartDate(int idVacation, LocalDate starDate) throws UseCaseLogicException{
        currentVacation = selectVacation(idVacation);
        LOGGER.info("Changing a vacation's start date");
        // TODO: get current user and check if is owner as the below example
        /*if (!user.isChef()) {
            throw new UseCaseLogicException("message");
        }*/
        LocalDate endDate = currentVacation.getVacationEndDate();
        validateVacationDates(starDate, endDate);
        currentVacation = new Vacation(idVacation, starDate, endDate);
        notifyVacationUpdated(currentVacation, UpdateField.START_DATE);
        return currentVacation.getVacationDays();
    }

    public int changeEndDate(int idVacation, LocalDate endDate) throws UseCaseLogicException{
        currentVacation = selectVacation(idVacation);
        LOGGER.info("Changing a vacation's end date");
        // TODO: get current user and check if is owner as the below example
        /*if (!user.isChef()) {
            throw new UseCaseLogicException("message");
        }*/
        LocalDate starDate = currentVacation.getVacationStartDate();
        validateVacationDates(starDate, endDate);
        currentVacation = new Vacation(idVacation, starDate, endDate);
        notifyVacationUpdated(currentVacation, UpdateField.END_DATE);
        return currentVacation.getVacationDays();
    }

    public void deleteVacation(int idVacation) throws UseCaseLogicException {
        LOGGER.info("Deleting a vacation"); 
        notifyVacationDeleted(idVacation);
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
        long daysBetween = ChronoUnit.DAYS.between(vacationStartDate, vacationEndDate) + 1;
        if((int) daysBetween < 1 || (int) daysBetween > 1) 
            throw new UseCaseLogicException("La durata delle vacanza non è valida");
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

    private void notifyVacationUpdated(Vacation vacation, UpdateField field) {
        for (VacationEventReceiver receiver : eventReceivers) {
            switch(field) {
                case START_DATE -> receiver.updateStartDateChanged(vacation);
                case END_DATE -> receiver.updateEndDateChanged(vacation);
                case BOTH_DATES -> receiver.updatePeriodChanged(vacation);
            }
        }
    }

    private void notifyVacationDeleted(int idVacation) {
        for (VacationEventReceiver receiver : eventReceivers) {
            receiver.updateVacationDeleted(idVacation);
        }
    }

}
