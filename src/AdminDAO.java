import java.sql.*;

public class AdminDAO {

    public int getCount(String table) throws Exception {

        Connection con = DBConnection.getConnection();

        String query = "SELECT COUNT(*) FROM " + table;

        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery(query);

        if (rs.next()) {
            return rs.getInt(1);
        }

        return 0;
    }

    // Special count for users by role
    public int getUserCountByRole(String role) throws Exception {

        Connection con = DBConnection.getConnection();

        String query = "SELECT COUNT(*) FROM users WHERE role=?";
        PreparedStatement ps = con.prepareStatement(query);

        ps.setString(1, role);

        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            return rs.getInt(1);
        }

        return 0;
    }
}