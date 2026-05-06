import java.sql.*;
import java.util.Vector;

public class ApplicationDAO {

    // 🔴 APPLY
    public void apply(int studentId, int internshipId) throws Exception {

        Connection con = DBConnection.getConnection();

        String query = "INSERT INTO applications(student_id, internship_id, status) VALUES (?, ?, 'APPLIED')";
        PreparedStatement ps = con.prepareStatement(query);

        ps.setInt(1, studentId);
        ps.setInt(2, internshipId);

        ps.executeUpdate();
    }

    // 🔴 CHECK ALREADY APPLIED
    public boolean alreadyApplied(int studentId, int internshipId) throws Exception {

        Connection con = DBConnection.getConnection();

        String query = "SELECT * FROM applications WHERE student_id=? AND internship_id=?";
        PreparedStatement ps = con.prepareStatement(query);

        ps.setInt(1, studentId);
        ps.setInt(2, internshipId);

        ResultSet rs = ps.executeQuery();

        return rs.next();
    }

    // 🔴 ELIGIBILITY CHECK
    public boolean isEligible(int studentId, int internshipId) throws Exception {

        Connection con = DBConnection.getConnection();

        // get student data
        PreparedStatement ps1 = con.prepareStatement(
            "SELECT cgpa, skill, experience FROM students WHERE id=?"
        );
        ps1.setInt(1, studentId);
        ResultSet s = ps1.executeQuery();
        s.next();

        double cgpa = s.getDouble("cgpa");
        String studentSkills = s.getString("skill");
        int exp = s.getInt("experience");

        // get internship data
        PreparedStatement ps2 = con.prepareStatement(
            "SELECT min_cgpa, required_skill, min_experience FROM internships WHERE id=?"
        );
        ps2.setInt(1, internshipId);
        ResultSet i = ps2.executeQuery();
        i.next();

        double reqCgpa = i.getDouble("min_cgpa");
        String reqSkills = i.getString("required_skill");
        int reqExp = i.getInt("min_experience");

        // check cgpa & exp
        if (cgpa < reqCgpa || exp < reqExp) return false;

        // 🔥 STRICT SKILL MATCH (ALL REQUIRED)
        String[] studentArr = studentSkills.toLowerCase().split(",");
        String[] reqArr = reqSkills.toLowerCase().split(",");

        for (String req : reqArr) {
            boolean found = false;

            for (String sSkill : studentArr) {
                if (sSkill.trim().equals(req.trim())) {
                    found = true;
                    break;
                }
            }

            if (!found) return false; // missing required skill
        }

        return true;
    }

    // 🔴 STUDENT APPLICATION STATUS (FIXED)
    public Vector<Vector<Object>> getStudentApplications(String email) throws Exception {

        Connection con = DBConnection.getConnection();

        String query =
            "SELECT i.company, i.role, " +
            "CASE " +
            "WHEN i.status='WITHDRAWN' THEN 'WITHDRAWN' " +
            "ELSE a.status END AS final_status " +
            "FROM applications a " +
            "JOIN students s ON a.student_id = s.id " +
            "JOIN internships i ON a.internship_id = i.id " +
            "WHERE s.email=?";

        PreparedStatement ps = con.prepareStatement(query);
        ps.setString(1, email);

        ResultSet rs = ps.executeQuery();

        Vector<Vector<Object>> data = new Vector<>();

        while (rs.next()) {
            Vector<Object> row = new Vector<>();
            row.add(rs.getString("company"));
            row.add(rs.getString("role"));
            row.add(rs.getString("final_status")); // 🔥 FIX HERE
            data.add(row);
        }

        return data;
    }

    // 🔴 WITHDRAW APPLICATION (STUDENT)
    public void withdrawApplication(String email, String company, String role) throws Exception {

        Connection con = DBConnection.getConnection();

        String query =
            "DELETE a FROM applications a " +
            "JOIN students s ON a.student_id=s.id " +
            "JOIN internships i ON a.internship_id=i.id " +
            "WHERE s.email=? AND i.company=? AND i.role=?";

        PreparedStatement ps = con.prepareStatement(query);

        ps.setString(1, email);
        ps.setString(2, company);
        ps.setString(3, role);

        ps.executeUpdate();
    }

    // 🔴 ADMIN VIEW ALL APPLICATIONS (SUPER ADMIN)
    public Vector<Vector<Object>> getApplications() throws Exception {

        Connection con = DBConnection.getConnection();

        String query =
            "SELECT s.name, s.email, i.company, i.role, " +
            "CASE WHEN i.status='WITHDRAWN' THEN 'WITHDRAWN' ELSE a.status END AS final_status " +
            "FROM applications a " +
            "JOIN students s ON a.student_id=s.id " +
            "JOIN internships i ON a.internship_id=i.id";

        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery(query);

        Vector<Vector<Object>> data = new Vector<>();

        while (rs.next()) {
            Vector<Object> row = new Vector<>();
            row.add(rs.getString("name"));
            row.add(rs.getString("email"));
            row.add(rs.getString("company"));
            row.add(rs.getString("role"));
            row.add(rs.getString("final_status"));
            data.add(row);
        }

        return data;
    }

    // 🔴 COMPANY ADMIN VIEW
    public Vector<Vector<Object>> getApplicationsByCompany(String adminEmail) throws Exception {

        Connection con = DBConnection.getConnection();

        String query =
            "SELECT s.name, s.email, i.company, i.role, " +
            "CASE WHEN i.status='WITHDRAWN' THEN 'WITHDRAWN' ELSE a.status END AS final_status " +
            "FROM applications a " +
            "JOIN students s ON a.student_id=s.id " +
            "JOIN internships i ON a.internship_id=i.id " +
            "WHERE i.company_admin_email=?";

        PreparedStatement ps = con.prepareStatement(query);
        ps.setString(1, adminEmail);

        ResultSet rs = ps.executeQuery();

        Vector<Vector<Object>> data = new Vector<>();

        while (rs.next()) {
            Vector<Object> row = new Vector<>();
            row.add(rs.getString("name"));
            row.add(rs.getString("email"));
            row.add(rs.getString("company"));
            row.add(rs.getString("role"));
            row.add(rs.getString("final_status"));
            data.add(row);
        }

        return data;
    }

    // 🔴 UPDATE STATUS
    public void updateStatus(String email, String company, String role, String status) throws Exception {

        Connection con = DBConnection.getConnection();

        String query =
            "UPDATE applications a " +
            "JOIN students s ON a.student_id=s.id " +
            "JOIN internships i ON a.internship_id=i.id " +
            "SET a.status=? " +
            "WHERE s.email=? AND i.company=? AND i.role=?";

        PreparedStatement ps = con.prepareStatement(query);

        ps.setString(1, status);
        ps.setString(2, email);
        ps.setString(3, company);
        ps.setString(4, role);

        ps.executeUpdate();
    }
}