package catering.businesslogic.staff;

import java.util.Set;

import catering.businesslogic.staff.StaffManager.StaffMemberRole;

public interface StaffMember {

    // TODO: tutti i metodi comuni tra organizzatore, cuoco, chef e personale servizio (anche set in teoria, verifica)

    public Set<StaffMemberRole> whoIs();

}
