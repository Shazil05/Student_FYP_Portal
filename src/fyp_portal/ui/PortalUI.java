package fyp_portal.ui;

import fyp_portal.database.Database;
import fyp_portal.util.DatabaseInitializer;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class PortalUI extends JFrame {
    private final Database db = new Database();

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel root = new JPanel(cardLayout);

    private final JTextField userField = new JTextField(16);
    private final JPasswordField passField = new JPasswordField(16);

    private String currentUserId;
    private String currentRole;

    public PortalUI() {
        setTitle("orthanc fyp portal - ui");
        setSize(1080, 700);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        root.add(buildLoginPanel(), "login");
        root.add(buildStudentPanel(), "student");
        root.add(buildSupervisorPanel(), "supervisor");
        root.add(buildCoordinatorPanel(), "coordinator");

        add(root);
        cardLayout.show(root, "login");
    }

    private JPanel buildLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel title = new JLabel("orthanc fyp portal");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(title, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        panel.add(new JLabel("user id"), gbc);

        gbc.gridx = 1;
        panel.add(userField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("password"), gbc);

        gbc.gridx = 1;
        panel.add(passField, gbc);

        JButton loginButton = new JButton("login");
        loginButton.addActionListener(e -> doLogin());
        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.anchor = GridBagConstraints.EAST;
        panel.add(loginButton, gbc);

        return panel;
    }

    private JPanel buildStudentPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JTextArea output = new JTextArea();
        output.setEditable(false);
        output.setFont(new Font("Consolas", Font.PLAIN, 14));
        JScrollPane scroll = new JScrollPane(output);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton b1 = new JButton("view announcements");
        JButton b2 = new JButton("view deadlines");
        JButton b3 = new JButton("post comment");
        JButton b4 = new JButton("view discussion");
        JButton logout = new JButton("logout");

        b1.addActionListener(e -> renderAnnouncements(output));
        b2.addActionListener(e -> renderStudentDeadlines(output));
        b3.addActionListener(e -> postStudentComment(output));
        b4.addActionListener(e -> renderStudentDiscussion(output));
        logout.addActionListener(e -> doLogout());

        top.add(new JLabel("student dashboard"));
        top.add(b1);
        top.add(b2);
        top.add(b3);
        top.add(b4);
        top.add(logout);

        panel.add(top, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildSupervisorPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JTextArea output = new JTextArea();
        output.setEditable(false);
        output.setFont(new Font("Consolas", Font.PLAIN, 14));
        JScrollPane scroll = new JScrollPane(output);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton b1 = new JButton("track performance");
        JButton b2 = new JButton("view group docs");
        JButton b3 = new JButton("post group comment");
        JButton b4 = new JButton("view group discussion");
        JButton logout = new JButton("logout");

        b1.addActionListener(e -> renderSupervisorPerformance(output));
        b2.addActionListener(e -> renderSupervisorGroupDocs(output));
        b3.addActionListener(e -> postSupervisorComment(output));
        b4.addActionListener(e -> renderSupervisorDiscussion(output));
        logout.addActionListener(e -> doLogout());

        top.add(new JLabel("supervisor dashboard"));
        top.add(b1);
        top.add(b2);
        top.add(b3);
        top.add(b4);
        top.add(logout);

        panel.add(top, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildCoordinatorPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JTextArea output = new JTextArea();
        output.setEditable(false);
        output.setFont(new Font("Consolas", Font.PLAIN, 14));
        JScrollPane scroll = new JScrollPane(output);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton b1 = new JButton("list users");
        JButton b2 = new JButton("create user");
        JButton b3 = new JButton("reset password");
        JButton b4 = new JButton("broadcast announcement");
        JButton b5 = new JButton("announcement log");
        JButton logout = new JButton("logout");

        b1.addActionListener(e -> renderAllUsers(output));
        b2.addActionListener(e -> createUser(output));
        b3.addActionListener(e -> resetPassword(output));
        b4.addActionListener(e -> broadcastAnnouncement(output));
        b5.addActionListener(e -> renderAnnouncements(output));
        logout.addActionListener(e -> doLogout());

        top.add(new JLabel("coordinator dashboard"));
        top.add(b1);
        top.add(b2);
        top.add(b3);
        top.add(b4);
        top.add(b5);
        top.add(logout);

        panel.add(top, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private void doLogin() {
        String userId = userField.getText().trim();
        String password = new String(passField.getPassword());

        if (userId.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "enter user id and password");
            return;
        }

        String sql = "SELECT user_id, password, role FROM users WHERE user_id = ?";
        List<Map<String, Object>> rows = db.executeQuery(sql, userId);
        if (rows.isEmpty()) {
            JOptionPane.showMessageDialog(this, "user not found");
            return;
        }

        String stored = String.valueOf(rows.get(0).get("password"));
        if (!password.equals(stored)) {
            JOptionPane.showMessageDialog(this, "invalid id or password");
            return;
        }

        currentUserId = String.valueOf(rows.get(0).get("user_id"));
        currentRole = String.valueOf(rows.get(0).get("role")).toUpperCase();

        switch (currentRole) {
            case "STUDENT":
                cardLayout.show(root, "student");
                break;
            case "SUPERVISOR":
                cardLayout.show(root, "supervisor");
                break;
            case "COORDINATOR":
                cardLayout.show(root, "coordinator");
                break;
            default:
                JOptionPane.showMessageDialog(this, "unknown role");
        }
    }

    private void doLogout() {
        currentUserId = null;
        currentRole = null;
        userField.setText("");
        passField.setText("");
        cardLayout.show(root, "login");
    }

    private Integer getStudentGroupId() {
        String sql = "SELECT group_id FROM users WHERE user_id = ?";
        List<Map<String, Object>> rows = db.executeQuery(sql, currentUserId);
        if (rows.isEmpty() || rows.get(0).get("group_id") == null) {
            return null;
        }
        Object gid = rows.get(0).get("group_id");
        if (gid instanceof Number) {
            return ((Number) gid).intValue();
        }
        return null;
    }

    private Integer getProjectIdForGroup(int groupId) {
        String sql = "SELECT project_id FROM projects WHERE group_id = ? LIMIT 1";
        List<Map<String, Object>> rows = db.executeQuery(sql, groupId);
        if (rows.isEmpty() || rows.get(0).get("project_id") == null) {
            return null;
        }
        Object pid = rows.get(0).get("project_id");
        if (pid instanceof Number) {
            return ((Number) pid).intValue();
        }
        return null;
    }

    private boolean isSupervisorAssigned(int groupId) {
        String sql = "SELECT group_id FROM groups WHERE group_id = ? AND supervisor_id = ?";
        List<Map<String, Object>> rows = db.executeQuery(sql, groupId, currentUserId);
        return !rows.isEmpty();
    }

    private void renderAnnouncements(JTextArea out) {
        StringBuilder sb = new StringBuilder();
        sb.append("--- announcements ---\n\n");

        boolean hasAnnId = hasColumn("announcements", "ann_id");
        boolean hasAnnouncementId = hasColumn("announcements", "announcement_id");
        boolean hasPostedBy = hasColumn("announcements", "posted_by");
        boolean hasCoordinatorId = hasColumn("announcements", "coordinator_id");

        String idCol = hasAnnId ? "ann_id" : (hasAnnouncementId ? "announcement_id" : "NULL");
        String byCol = hasPostedBy ? "posted_by" : (hasCoordinatorId ? "coordinator_id" : "NULL");

        String sql = "SELECT " + idCol + " AS id, message, " + byCol + " AS posted_by, created_at " +
                "FROM announcements ORDER BY created_at DESC";
        List<Map<String, Object>> rows = db.executeQuery(sql);

        if (rows.isEmpty()) {
            sb.append("no announcements found\n");
        } else {
            for (Map<String, Object> row : rows) {
                sb.append("[#").append(row.get("id")).append("] ").append(row.get("message")).append("\n");
                sb.append("by: ").append(row.get("posted_by")).append(" | at: ").append(row.get("created_at")).append("\n\n");
            }
        }
        out.setText(sb.toString());
    }

    private void renderStudentDeadlines(JTextArea out) {
        Integer groupId = getStudentGroupId();
        if (groupId == null) {
            out.setText("no group assigned yet\n");
            return;
        }

        String sql = "SELECT title, due_date FROM deadlines WHERE group_id = ? ORDER BY due_date ASC";
        List<Map<String, Object>> rows = db.executeQuery(sql, groupId);

        StringBuilder sb = new StringBuilder();
        sb.append("--- deadlines ---\n");
        sb.append("group id: ").append(groupId).append("\n\n");
        if (rows.isEmpty()) {
            sb.append("no deadlines assigned yet\n");
        } else {
            for (Map<String, Object> row : rows) {
                sb.append("- ").append(row.get("title")).append(" | due: ").append(row.get("due_date")).append("\n");
            }
        }
        out.setText(sb.toString());
    }

    private void postStudentComment(JTextArea out) {
        Integer groupId = getStudentGroupId();
        if (groupId == null) {
            out.setText("no group assigned yet\n");
            return;
        }

        Integer projectId = getProjectIdForGroup(groupId);
        if (projectId == null) {
            out.setText("no project found for this group\n");
            return;
        }

        String comment = JOptionPane.showInputDialog(this, "enter comment");
        if (comment == null || comment.trim().isEmpty()) {
            out.setText("comment cannot be empty\n");
            return;
        }

        String sql = "INSERT INTO comments (project_id, user_id, comment_text) VALUES (?, ?, ?)";
        int id = db.executeInsert(sql, projectId, currentUserId, comment.trim());
        out.setText(id != -1 ? "comment posted\n" : "failed to post comment\n");
    }

    private void renderStudentDiscussion(JTextArea out) {
        Integer groupId = getStudentGroupId();
        if (groupId == null) {
            out.setText("no group assigned yet\n");
            return;
        }

        Integer projectId = getProjectIdForGroup(groupId);
        if (projectId == null) {
            out.setText("no project found for this group\n");
            return;
        }

        String sql = "SELECT c.created_at, u.name, c.comment_text " +
                "FROM comments c JOIN users u ON c.user_id = u.user_id " +
                "WHERE c.project_id = ? ORDER BY c.created_at ASC";
        List<Map<String, Object>> rows = db.executeQuery(sql, projectId);

        StringBuilder sb = new StringBuilder();
        sb.append("--- project discussion ---\n\n");
        if (rows.isEmpty()) {
            sb.append("no comments yet\n");
        } else {
            for (Map<String, Object> row : rows) {
                sb.append("[").append(row.get("created_at")).append("] ");
                sb.append(row.get("name")).append(": ");
                sb.append(row.get("comment_text")).append("\n");
            }
        }
        out.setText(sb.toString());
    }

    private Integer askGroupId() {
        String txt = JOptionPane.showInputDialog(this, "enter group id");
        if (txt == null || txt.trim().isEmpty()) {
            return null;
        }
        try {
            return Integer.parseInt(txt.trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "invalid group id");
            return null;
        }
    }

    private void renderSupervisorPerformance(JTextArea out) {
        Integer groupId = askGroupId();
        if (groupId == null) {
            return;
        }

        if (!isSupervisorAssigned(groupId)) {
            out.setText("you are not assigned to this group\n");
            return;
        }

        String metricsSql = "SELECT " +
                "(SELECT COUNT(*) FROM users WHERE group_id = ? AND role = 'STUDENT') AS member_count, " +
                "(SELECT COUNT(*) FROM documents WHERE group_id = ?) AS doc_count, " +
                "(SELECT COUNT(*) FROM documents WHERE group_id = ? AND supervisor_feedback IS NOT NULL AND supervisor_feedback <> '') AS feedback_count, " +
                "(SELECT COUNT(*) FROM deadlines WHERE group_id = ?) AS deadline_count";
        List<Map<String, Object>> mRows = db.executeQuery(metricsSql, groupId, groupId, groupId, groupId);

        String latestSql = "SELECT title, upload_date FROM documents WHERE group_id = ? ORDER BY upload_date DESC LIMIT 1";
        List<Map<String, Object>> lRows = db.executeQuery(latestSql, groupId);

        StringBuilder sb = new StringBuilder();
        sb.append("--- group performance snapshot ---\n");
        sb.append("group id: ").append(groupId).append("\n\n");
        if (!mRows.isEmpty()) {
            Map<String, Object> m = mRows.get(0);
            sb.append("members: ").append(m.get("member_count")).append("\n");
            sb.append("documents uploaded: ").append(m.get("doc_count")).append("\n");
            sb.append("documents reviewed: ").append(m.get("feedback_count")).append("\n");
            sb.append("deadlines assigned: ").append(m.get("deadline_count")).append("\n");
        }

        if (!lRows.isEmpty()) {
            sb.append("latest submission: ").append(lRows.get(0).get("title")).append(" at ")
                    .append(lRows.get(0).get("upload_date")).append("\n");
        } else {
            sb.append("latest submission: none\n");
        }
        out.setText(sb.toString());
    }

    private void renderSupervisorGroupDocs(JTextArea out) {
        Integer groupId = askGroupId();
        if (groupId == null) {
            return;
        }

        if (!isSupervisorAssigned(groupId)) {
            out.setText("you are not assigned to this group\n");
            return;
        }

        String sql = "SELECT doc_id, title, upload_date, supervisor_feedback FROM documents WHERE group_id = ? ORDER BY upload_date DESC";
        List<Map<String, Object>> rows = db.executeQuery(sql, groupId);

        StringBuilder sb = new StringBuilder();
        sb.append("--- group documents ---\n");
        sb.append("group id: ").append(groupId).append("\n\n");
        if (rows.isEmpty()) {
            sb.append("no documents found\n");
        } else {
            for (Map<String, Object> row : rows) {
                Object fb = row.get("supervisor_feedback");
                String feedback = (fb == null || String.valueOf(fb).trim().isEmpty()) ? "no feedback yet" : String.valueOf(fb);
                sb.append("doc ").append(row.get("doc_id")).append(" | ")
                        .append(row.get("title")).append(" | ")
                        .append(row.get("upload_date")).append(" | ")
                        .append(feedback).append("\n");
            }
        }
        out.setText(sb.toString());
    }

    private void postSupervisorComment(JTextArea out) {
        Integer groupId = askGroupId();
        if (groupId == null) {
            return;
        }

        if (!isSupervisorAssigned(groupId)) {
            out.setText("you are not assigned to this group\n");
            return;
        }

        Integer projectId = getProjectIdForGroup(groupId);
        if (projectId == null) {
            out.setText("no project found for this group\n");
            return;
        }

        String comment = JOptionPane.showInputDialog(this, "enter comment");
        if (comment == null || comment.trim().isEmpty()) {
            out.setText("comment cannot be empty\n");
            return;
        }

        String sql = "INSERT INTO comments (project_id, user_id, comment_text) VALUES (?, ?, ?)";
        int id = db.executeInsert(sql, projectId, currentUserId, comment.trim());
        out.setText(id != -1 ? "comment posted\n" : "failed to post comment\n");
    }

    private void renderSupervisorDiscussion(JTextArea out) {
        Integer groupId = askGroupId();
        if (groupId == null) {
            return;
        }

        if (!isSupervisorAssigned(groupId)) {
            out.setText("you are not assigned to this group\n");
            return;
        }

        Integer projectId = getProjectIdForGroup(groupId);
        if (projectId == null) {
            out.setText("no project found for this group\n");
            return;
        }

        String sql = "SELECT c.created_at, u.name, c.comment_text " +
                "FROM comments c JOIN users u ON c.user_id = u.user_id " +
                "WHERE c.project_id = ? ORDER BY c.created_at ASC";
        List<Map<String, Object>> rows = db.executeQuery(sql, projectId);

        StringBuilder sb = new StringBuilder();
        sb.append("--- project discussion ---\n");
        sb.append("group id: ").append(groupId).append("\n\n");
        if (rows.isEmpty()) {
            sb.append("no comments yet\n");
        } else {
            for (Map<String, Object> row : rows) {
                sb.append("[").append(row.get("created_at")).append("] ")
                        .append(row.get("name")).append(": ")
                        .append(row.get("comment_text")).append("\n");
            }
        }
        out.setText(sb.toString());
    }

    private void renderAllUsers(JTextArea out) {
        String sql = "SELECT user_id, name, role, email, group_id FROM users ORDER BY role, user_id";
        List<Map<String, Object>> rows = db.executeQuery(sql);

        StringBuilder sb = new StringBuilder();
        sb.append("--- all users ---\n\n");
        for (Map<String, Object> row : rows) {
            sb.append(row.get("user_id")).append(" | ")
                    .append(row.get("name")).append(" | ")
                    .append(row.get("role")).append(" | group: ")
                    .append(row.get("group_id") == null ? "-" : row.get("group_id"))
                    .append(" | ")
                    .append(row.get("email"))
                    .append("\n");
        }
        out.setText(sb.toString());
    }

    private void createUser(JTextArea out) {
        JTextField id = new JTextField();
        JPasswordField pass = new JPasswordField();
        JTextField name = new JTextField();
        JTextField email = new JTextField();
        JTextField role = new JTextField();

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("user id"));
        form.add(id);
        form.add(new JLabel("password"));
        form.add(pass);
        form.add(new JLabel("name"));
        form.add(name);
        form.add(new JLabel("email"));
        form.add(email);
        form.add(new JLabel("role"));
        form.add(role);

        int result = JOptionPane.showConfirmDialog(this, form, "create user", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String roleUpper = role.getText().trim().toUpperCase();
        if (!("STUDENT".equals(roleUpper) || "SUPERVISOR".equals(roleUpper) || "COORDINATOR".equals(roleUpper))) {
            out.setText("invalid role. allowed: STUDENT, SUPERVISOR, COORDINATOR\n");
            return;
        }

        String checkSql = "SELECT user_id FROM users WHERE user_id = ?";
        if (!db.executeQuery(checkSql, id.getText().trim()).isEmpty()) {
            out.setText("user id already exists\n");
            return;
        }

        String sql = "INSERT INTO users (user_id, password, name, email, role) VALUES (?, ?, ?, ?, ?)";
        int rows = db.executeUpdate(sql, id.getText().trim(), new String(pass.getPassword()), name.getText().trim(), email.getText().trim(), roleUpper);
        out.setText(rows > 0 ? "user created successfully\n" : "failed to create user\n");
    }

    private void resetPassword(JTextArea out) {
        String uid = JOptionPane.showInputDialog(this, "enter user id");
        if (uid == null || uid.trim().isEmpty()) {
            return;
        }
        String np = JOptionPane.showInputDialog(this, "enter new password");
        if (np == null || np.isEmpty()) {
            return;
        }

        String sql = "UPDATE users SET password = ? WHERE user_id = ?";
        int rows = db.executeUpdate(sql, np, uid.trim());
        out.setText(rows > 0 ? "password reset successful\n" : "user not found or password unchanged\n");
    }

    private void broadcastAnnouncement(JTextArea out) {
        String msg = JOptionPane.showInputDialog(this, "enter announcement text");
        if (msg == null || msg.trim().isEmpty()) {
            out.setText("announcement cannot be empty\n");
            return;
        }

        String byCol = hasColumn("announcements", "posted_by") ? "posted_by" : "coordinator_id";
        String sql = "INSERT INTO announcements (" + byCol + ", message) VALUES (?, ?)";
        int rows = db.executeUpdate(sql, currentUserId, msg.trim());
        out.setText(rows > 0 ? "announcement broadcast successfully\n" : "failed to broadcast announcement\n");
    }

    private boolean hasColumn(String tableName, String columnName) {
        String sql = "SELECT COUNT(*) AS c FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = ? AND column_name = ?";
        List<Map<String, Object>> rows = db.executeQuery(sql, tableName, columnName);
        if (rows.isEmpty()) {
            return false;
        }

        Object c = rows.get(0).get("c");
        if (c instanceof Number) {
            return ((Number) c).intValue() > 0;
        }
        return false;
    }

    public static void main(String[] args) {
        DatabaseInitializer.initialize();
        SwingUtilities.invokeLater(() -> new PortalUI().setVisible(true));
    }
}
