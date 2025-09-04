package catering.businesslogic.staff;

import java.util.HashSet;
import java.util.Set;

import catering.businesslogic.staff.StaffManager.StaffMemberRole;

public class BaseStaffMember implements StaffMember {

    private int id;

    private String name;

    private String phoneNumber;

    private String email;

    private String address;

    private String taxIdCode;

    private final Set<StaffMemberRole> roles;

    public BaseStaffMember(String name, String phoneNumber, String email, String address, String taxIdCode) {
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.address = address;
        this.taxIdCode = taxIdCode;
        roles = new HashSet<>();
    }

    public BaseStaffMember(int id, String name, String phoneNumber, String email, String address, String taxIdCode) {
        this.id = id;
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.address = address;
        this.taxIdCode = taxIdCode;
        roles = new HashSet<>();
    }

    public BaseStaffMember() {
        this.roles = null;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getTaxIdCode() {
        return taxIdCode;
    }

    public void setTaxIdCode(String taxIdCode) {
        this.taxIdCode = taxIdCode;
    }

    public Set<StaffMemberRole> whoIs() {
        return roles;
    }

    public String toString() {
        return "BaseStaffMember{" +
            "id=" + id +
            ", name='" + name + '\'' +
            ", phoneNumber='" + phoneNumber + '\'' +
            ", email='" + email + '\'' +
            ", address='" + address + '\'' +
            ", taxIdCode='" + taxIdCode + '\'' +
            ", roles=" + (roles != null ? roles : "[]") +
            '}';
    }

    /*public void displayInfo() {
        String info = "I am " + getName();
        if (address != null && taxIdCode != null)
            info = info + ", my profile is complete";
        info = info + ", my profile isn't complete";
    }*/

    /*
    public boolean hasRole(Role role) {
        return false;
    }
        
    hascontract
    */

}
