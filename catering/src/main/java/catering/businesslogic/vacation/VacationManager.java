package catering.businesslogic.vacation;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.logging.Logger;

import catering.businesslogic.CatERing;
import catering.businesslogic.UseCaseLogicException;
import catering.businesslogic.staff.StaffManager.StaffMemberRole;
import catering.businesslogic.staff.StaffMember;
import catering.service.Validation;
import catering.service.StaffContractVacationService.ApprovalType;
import catering.util.LogManager;

public class VacationManager implements VacationFactory {

    private static final Logger LOGGER = LogManager.getLogger(VacationManager.class);

    private Vacation currentVacation;

    private ArrayList<VacationEventReceiver> eventReceivers;

    private StaffMember user;

    private enum UpdatedField {
        START_DATE,
        END_DATE
    }

    public VacationManager() {
        eventReceivers = new ArrayList<>();
    }

    public void setUser() {
        user = CatERing.getInstance().getUserManager().getCurrentUser();
    }

    private boolean isOwner() {
        return user.whoIs().contains(StaffMemberRole.OWNER);
    }

    private boolean isOrganizer() {
        return user.whoIs().contains(StaffMemberRole.ORGANIZER);
    }

    public int createVacation(LocalDate vacationStartDate, LocalDate vacationEndDate, int idContract) throws UseCaseLogicException {
        if (!isOwner())
            throw new UseCaseLogicException("Access allowed only to owner");
        LOGGER.info("Creating new vacation with start date: " + vacationStartDate + " and end date: " + vacationEndDate);
        Validation.validateDates(vacationStartDate, vacationEndDate);
        currentVacation = new Vacation(vacationStartDate, vacationEndDate, idContract);
        notifyVacationCreated(currentVacation);
        return currentVacation.getId();     
    }

    public Vacation selectVacation(int idVacation) throws UseCaseLogicException { 
        if (!isOwner())
            throw new UseCaseLogicException("Access allowed only to owner");
        LOGGER.info("Selecting vacation (ID: " + idVacation + ")");
        if (eventReceivers.isEmpty())
            throw new IllegalStateException("No event receiver configured yet");
        VacationEventReceiver firstReceiver = eventReceivers.get(0);
        currentVacation = firstReceiver.findVacationById(idVacation);
        if (currentVacation == null)
            throw new UseCaseLogicException("No vacation found");
        return currentVacation;
    } 

    public HashSet<Integer> selectIdVacationsByIdContract(int idContract) throws UseCaseLogicException {
        if (!isOwner() && !isOrganizer())
            throw new UseCaseLogicException("Access allowed only to owner and organizer");
        LOGGER.info("Selecting ID vacations by (ID: " + idContract + ")");
        if (eventReceivers.isEmpty())
            throw new IllegalStateException("No event receiver configured yet");
        VacationEventReceiver firstReceiver = eventReceivers.get(0);
        return firstReceiver.findVacationsByContract(idContract);
    }
    
    public void modifyVacationStartDate(int idVacation, LocalDate vacationStartDate) throws UseCaseLogicException {
        modifyVacationDates(idVacation, vacationStartDate, UpdatedField.START_DATE);
    }

    public void modifyVacationEndDate(int idVacation, LocalDate vacationEndDate) throws UseCaseLogicException {
        modifyVacationDates(idVacation, vacationEndDate, UpdatedField.END_DATE);
    }

    private void modifyVacationDates(int idVacation, LocalDate newDate, UpdatedField updatedField) throws UseCaseLogicException {
        if (!isOwner())
            throw new UseCaseLogicException("Access allowed only to owner");
        currentVacation = selectVacation(idVacation);

        LocalDate currentStartDate = currentVacation.getVacationStartDate();
        LocalDate currentEndDate = currentVacation.getVacationEndDate();

        switch (updatedField) {
            case START_DATE -> {
                Validation.validateDates(newDate, currentEndDate);
                currentVacation.setVacationStartDate(newDate);
                LOGGER.info("Changing start date vacation");
            }
            case END_DATE -> {
                Validation.validateDates(currentStartDate, newDate);
                currentVacation.setVacationEndDate(newDate);
                LOGGER.info("Changing end date vacation");
            }
        }
        notifyVacationUpdated(currentVacation, updatedField);
    }

    public void approvalVacation(int idVacation, ApprovalType approvalType) throws UseCaseLogicException{ 
        if (!isOwner())
            throw new UseCaseLogicException("Access allowed only to owner");
        LOGGER.info("Setting approval vacation (ID: " + idVacation + ")"); 
        notifyVacationApproval(idVacation, approvalType);
    }

    public boolean hasVacations(int idContract) throws UseCaseLogicException {
        if (!isOwner() && !isOrganizer())
            throw new UseCaseLogicException("Access allowed only to owner and organizer");
        LOGGER.info("Checking existance vacation (ID_contract: " + idContract + ")"); 
        if (eventReceivers.isEmpty())
            throw new IllegalStateException("No event receiver configured yet");
        VacationEventReceiver firstReceiver = eventReceivers.get(0);
        return firstReceiver.hasVacations(idContract);
    }

    public void deleteVacation(int idVacation) throws UseCaseLogicException {
        if (!isOwner() && !isOrganizer())
            throw new UseCaseLogicException("Access allowed only to owner and organizer");
        LOGGER.info("Deleting vacation (ID: " + idVacation + ")"); 
        notifyVacationDeleted(idVacation);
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

    private void notifyVacationUpdated(Vacation vacation, UpdatedField updatedField) {
        for (VacationEventReceiver receiver : eventReceivers) {
            switch(updatedField) {
                case START_DATE -> receiver.updateStartDateChanged(vacation);
                case END_DATE -> receiver.updateEndDateChanged(vacation);
            }
        }
    }

    private void notifyVacationApproval(int idVacation, ApprovalType approvalType) {
        for (VacationEventReceiver receiver : eventReceivers) {
            receiver.updateVacationApproval(idVacation, approvalType);
        }
    }

    private void notifyVacationDeleted(int idVacation) {
        for (VacationEventReceiver receiver : eventReceivers) {
            receiver.updateVacationDeleted(idVacation);
        }
    }

}
