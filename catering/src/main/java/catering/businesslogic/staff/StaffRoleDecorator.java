package catering.businesslogic.staff;


// abstract per non permettere di essere istanziato
public abstract class StaffRoleDecorator implements StaffMember{

    private StaffMember staffMember;

    // sviluppa tutti i metodi interfaccia richiamando basestaffmember 
    // e aggiungendo a quello che lui aveva già fatto delle funzionalità

    public String getName() {
        return staffMember.getName();
    }

    public boolean hasContract() {
        return staffMember.hasContract();
    }


}
