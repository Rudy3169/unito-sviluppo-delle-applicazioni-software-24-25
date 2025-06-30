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

    public void addRole(Role role) {
        staffMember.addRole(role);
    }

    public void removeRole(Role role) {
        staffMember.removeRole(role);
    }

    public boolean hasRole(Role role) {
        return staffMember.hasRole(role);
    }


}
