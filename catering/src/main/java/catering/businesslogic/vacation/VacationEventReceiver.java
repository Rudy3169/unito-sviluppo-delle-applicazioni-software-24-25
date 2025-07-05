package catering.businesslogic.vacation;

public interface VacationEventReceiver {

    public void updateVacationCreated(Vacation vacation);

    public void updatePeriodChanged(Vacation vacation);

    public void updateStartDateChanged(Vacation vacation);

    public void updateEndDateChanged(Vacation vacation);

    public void updateVacationDeleted(int idVacation);

    public Vacation findVacationById(int idVacation);

}
