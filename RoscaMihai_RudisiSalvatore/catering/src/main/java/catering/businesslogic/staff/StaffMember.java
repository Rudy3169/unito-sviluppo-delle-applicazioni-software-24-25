package catering.businesslogic.staff;

import java.util.Set;

import catering.businesslogic.staff.StaffManager.StaffMemberRole;

public interface StaffMember {

    public Set<StaffMemberRole> whoIs();

    public int getId();

}
