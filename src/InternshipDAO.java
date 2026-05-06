import java.sql.*;
import java.util.HashMap;
import java.util.Vector;

public class InternshipDAO {

    public HashMap<String, Integer> getInternships() throws Exception {

        Connection con = DBConnection.getConnection();
        Statement st = con.createStatement();

        ResultSet rs = st.executeQuery(
                "SELECT * FROM internships WHERE status='ACTIVE'"
        );

        HashMap<String, Integer> map = new HashMap<>();

        while (rs.next()) {
            map.put(rs.getString("company") + " - " + rs.getString("role"),
                    rs.getInt("id"));
        }

        return map;
    }

    public void addInternship(String company, String role,
                              double cgpa, String skill,
                              int exp, String adminEmail) throws Exception {

        Connection con = DBConnection.getConnection();

        PreparedStatement ps = con.prepareStatement(
                "INSERT INTO internships(company, role, min_cgpa, required_skill, min_experience, company_admin_email, status) " +
                        "VALUES (?, ?, ?, ?, ?, ?, 'ACTIVE')"
        );

        ps.setString(1, company);
        ps.setString(2, role);
        ps.setDouble(3, cgpa);
        ps.setString(4, skill);
        ps.setInt(5, exp);
        ps.setString(6, adminEmail);

        ps.executeUpdate();
    }

    public Vector<Vector<Object>> getAllInternshipsFull() throws Exception {

    Connection con = DBConnection.getConnection();
    Statement st = con.createStatement();

    ResultSet rs = st.executeQuery(
        "SELECT company, role, min_cgpa, required_skill, min_experience FROM internships"
    );

    Vector<Vector<Object>> data = new Vector<>();

    while (rs.next()) {
        Vector<Object> row = new Vector<>();
        row.add(rs.getString("company"));
        row.add(rs.getString("role"));
        row.add(rs.getDouble("min_cgpa"));
        row.add(rs.getString("required_skill"));
        row.add(rs.getInt("min_experience"));
        data.add(row);
    }

    return data;
}

    public Vector<Vector<Object>> getCompanyInternships(String email) throws Exception {

        Connection con = DBConnection.getConnection();

        PreparedStatement ps = con.prepareStatement(
                "SELECT company, role, min_cgpa, required_skill, min_experience, status " +
                        "FROM internships WHERE company_admin_email=?"
        );

        ps.setString(1, email);

        ResultSet rs = ps.executeQuery();

        Vector<Vector<Object>> data = new Vector<>();

        while (rs.next()) {
            Vector<Object> row = new Vector<>();
            row.add(rs.getString("company"));
            row.add(rs.getString("role"));
            row.add(rs.getDouble("min_cgpa"));
            row.add(rs.getString("required_skill"));
            row.add(rs.getInt("min_experience"));
            row.add(rs.getString("status"));
            data.add(row);
        }

        return data;
    }

    public HashMap<String, Integer> getEligibleInternships(int studentId) throws Exception {

    Connection con = DBConnection.getConnection();

    Statement st = con.createStatement();
    ResultSet rs = st.executeQuery("SELECT * FROM internships WHERE status='ACTIVE'");

    HashMap<String, Integer> map = new HashMap<>();

    ApplicationDAO appDAO = new ApplicationDAO();

    while (rs.next()) {

        int id = rs.getInt("id");

        // 🔴 CHECK USING JAVA LOGIC
        if (appDAO.isEligible(studentId, id)) {

            String text = rs.getString("company") + " - " + rs.getString("role");
            map.put(text, id);
        }
    }

    return map;
}

    public Vector<Vector<Object>> getEligibleInternshipsFull(int studentId) throws Exception {

    Connection con = DBConnection.getConnection();

    String query =
        "SELECT i.company, i.role, i.min_cgpa, i.required_skill, i.min_experience " +
        "FROM internships i, students s " +
        "WHERE s.id=? " +
        "AND s.cgpa >= i.min_cgpa " +
        "AND s.experience >= i.min_experience " +
        "AND LOWER(s.skill) LIKE CONCAT('%', LOWER(i.required_skill), '%')";

    PreparedStatement ps = con.prepareStatement(query);
    ps.setInt(1, studentId);

    ResultSet rs = ps.executeQuery();

    Vector<Vector<Object>> data = new Vector<>();

    while (rs.next()) {
        Vector<Object> row = new Vector<>();
        row.add(rs.getString("company"));
        row.add(rs.getString("role"));
        row.add(rs.getDouble("min_cgpa"));
        row.add(rs.getString("required_skill"));
        row.add(rs.getInt("min_experience"));
        data.add(row);
    }

    return data;
}
    public void withdrawInternship(String company, String role, String email) throws Exception {

        Connection con = DBConnection.getConnection();

        PreparedStatement ps = con.prepareStatement(
                "UPDATE internships SET status='WITHDRAWN' WHERE company=? AND role=? AND company_admin_email=?"
        );

        ps.setString(1, company);
        ps.setString(2, role);
        ps.setString(3, email);

        ps.executeUpdate();
    }
}