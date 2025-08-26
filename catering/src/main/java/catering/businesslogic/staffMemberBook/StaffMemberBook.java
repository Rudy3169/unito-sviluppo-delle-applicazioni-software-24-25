package catering.businesslogic.staffMemberBook;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

import catering.businesslogic.staff.BaseStaffMember;
import catering.businesslogic.staff.StaffMember;
import catering.persistence.PersistenceException;
import catering.persistence.PersistenceManager;
import catering.persistence.ResultHandler;
import catering.util.LogManager;

public class StaffMemberBook {
    //singleton non serve perchè unica operazione è la select ogni volta che viene richiesta rubrica
    //tenere in locale un hashset di membri con contratto
    //metodo che fa la select da db ogni volta che si ha bisogno della rubrica

    private static final Logger LOGGER = LogManager.getLogger(StaffMemberBook.class);

    public static Set<StaffMember> getStaffMemberBook() {
        try{
            Set<StaffMember> staffMemberBook = new HashSet<>();
            String query = "SELECT sm* FROM StaffMembers sm JOIN Contracts c ON sm.id = c.staff_member_id";

            PersistenceManager.executeQuery(query, new ResultHandler() {
                @Override
                public void handle(ResultSet rs) throws SQLException {
                    int id = rs.getInt("id");
                    String name = rs.getString("name");
                    String phoneNumber = rs.getString("phone_number");
                    String email = rs.getString("email");
                    String address = rs.getString("address");
                    String taxIdCode = rs.getString("tax_id_code");
                    StaffMember staffMember = new BaseStaffMember(id, name, phoneNumber, email, address, taxIdCode);
                    staffMemberBook.add(staffMember);
                }
            });
            LOGGER.info("Selected staff member book");
            return staffMemberBook;
        } catch(Exception e) {
            LOGGER.log(Level.SEVERE, "Error selecting a staff member from DB", e);
            throw new PersistenceException("Could not retrieve staff member book", e);
        }
    }

}
