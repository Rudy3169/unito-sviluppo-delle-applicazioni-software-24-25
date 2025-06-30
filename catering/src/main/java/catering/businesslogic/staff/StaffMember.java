package catering.businesslogic.staff;

public interface StaffMember {

    // tutti i metodi comuni tra organizzatore, cuoco, chef e personale servizio (anche set in teoria, verifica)

    public String getName();

    public boolean hasContract();

    public void addRole(Role role);

    public void removeRole(Role role);

    public boolean hasRole(Role role);

}
