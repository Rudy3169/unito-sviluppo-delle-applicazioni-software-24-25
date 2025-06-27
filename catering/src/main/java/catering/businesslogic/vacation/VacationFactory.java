package catering.businesslogic.vacation;

public interface VacationFactory {

    public Vacation createVacation(Vacation vacation);

    public Vacation getVacation(); // se viene preso dal DB ok, se restituisce oggetto allora metodo va dentro Vacation

    public Vacation modifyVacation(Vacation vacation); // vedere se farlo per ogni singolo attributo

    public void deleteVacation(Vacation vacation);

}
