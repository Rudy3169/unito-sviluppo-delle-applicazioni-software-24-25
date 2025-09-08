package catering.businesslogic.staff;

import java.util.Set;

import catering.businesslogic.UseCaseLogicException;

public interface StaffFactory {

    public int createStaffMember(String name, String phoneNumber, String email) throws UseCaseLogicException;

    public int createStaffMember(String name, String phoneNumber, String email, String address, String taxIdCode) throws UseCaseLogicException;

    public void completeStaffMember(int idStaffMember, String address, String taxIdCode) throws UseCaseLogicException;

    public StaffMember selectStaffMember(int idStaffMember) throws UseCaseLogicException; 

    public Set<Integer> selectStaffMemberRoles(int idStaffMember) throws UseCaseLogicException;

    public void modifyStaffMemberName(int idStaffMember, String name) throws UseCaseLogicException;

    public void modifyStaffMemberPhoneNumber(int idStaffMember, String phoneNumber) throws UseCaseLogicException;

    public void modifyStaffMemberAddress(int idStaffMember, String address) throws UseCaseLogicException;

    public void modifyStaffMembertaxIdCode(int idStaffMember, String taxIdCode) throws UseCaseLogicException;

    public void deleteStaffMember(int idStaffMember) throws UseCaseLogicException;

    public void addStaffMemberRole(int idStaffMember, String role) throws UseCaseLogicException;

    public void removeStaffMemberRole(int idStaffMember, String role) throws UseCaseLogicException;

}
