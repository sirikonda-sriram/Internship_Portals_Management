import java.sql.*;

public class UserDAO {

    // 🔴 LOGIN (returns role)
    public String login(String email, String password) throws Exception {

        Connection con = DBConnection.getConnection();

        String query = "SELECT role FROM users WHERE email=? AND password=?";
        PreparedStatement ps = con.prepareStatement(query);

        ps.setString(1, email);
        ps.setString(2, password);

        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            return rs.getString("role");
        }

        return null;
    }

    // 🔴 SIGNUP
    public boolean signup(String name, String email, String password) throws Exception {

        Connection con = DBConnection.getConnection();

        String check = "SELECT * FROM users WHERE email=?";
        PreparedStatement ps1 = con.prepareStatement(check);
        ps1.setString(1, email);

        ResultSet rs = ps1.executeQuery();

        if (rs.next()) {
            return false; // already exists
        }

        String query = "INSERT INTO users(name, email, password, role) VALUES (?, ?, ?, 'student')";
        PreparedStatement ps = con.prepareStatement(query);

        ps.setString(1, name);
        ps.setString(2, email);
        ps.setString(3, password);

        ps.executeUpdate();

        return true;
    }

    // 🔴 GET ROLE (for admin routing)
    public String getRole(String email) throws Exception {

        Connection con = DBConnection.getConnection();

        String query = "SELECT role FROM users WHERE email=?";
        PreparedStatement ps = con.prepareStatement(query);

        ps.setString(1, email);

        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            return rs.getString("role");
        }

        return null;
    }

    // 🔴 GET COMPANY (for company admin)
    public String getCompany(String email) throws Exception {

        Connection con = DBConnection.getConnection();

        String query = "SELECT company FROM users WHERE email=?";
        PreparedStatement ps = con.prepareStatement(query);

        ps.setString(1, email);

        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            return rs.getString("company");
        }

        return null;
    }
    public boolean signupAdmin(String name, String email, String password, String company) throws Exception {

        Connection con = DBConnection.getConnection();

        String check = "SELECT * FROM users WHERE email=?";
        PreparedStatement ps1 = con.prepareStatement(check);
        ps1.setString(1, email);

        ResultSet rs = ps1.executeQuery();

        if (rs.next()) {
            return false;
        }

        String query = "INSERT INTO users(name, email, password, role, company) VALUES (?, ?, ?, 'company_admin', ?)";
        PreparedStatement ps = con.prepareStatement(query);

        ps.setString(1, name);
        ps.setString(2, email);
        ps.setString(3, password);
        ps.setString(4, company);

        ps.executeUpdate();

        return true;
    }
}