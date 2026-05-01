package fyp_portal.ui;

import fyp_portal.database.Database;
import fyp_portal.util.DatabaseInitializer;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.io.File;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class PortalUI extends JFrame {
    private static final Color BG = new Color(243, 246, 251);
    private static final Color SURFACE = new Color(255, 255, 255);
    private static final Color PRIMARY = new Color(25, 94, 215);
    private static final Color PRIMARY_DARK = new Color(15, 70, 165);
    private static final Color ACCENT_TEXT = new Color(52, 73, 94);
    private static final Color LOGOUT_BG = new Color(178, 52, 63);
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 24);
    private static final Font SUBTITLE_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font LABEL_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font OUTPUT_FONT = new Font("Consolas", Font.PLAIN, 14);

    private final Database db = new Database();

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel root = new JPanel(cardLayout);

    private final JTextField userField = new JTextField(16);
    private final JPasswordField passField = new JPasswordField(16);

    private String currentUserId;
    private String currentRole;

    public PortalUI() {
        setTitle("Orthanc FYP Portal");
        setSize(1080, 700);
        setMinimumSize(new Dimension(960, 620));
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        root.setBackground(BG);

        root.add(buildLoginPanel(), "login");
        root.add(buildStudentPanel(), "student");
        root.add(buildSupervisorPanel(), "supervisor");
        root.add(buildCoordinatorPanel(), "coordinator");

        add(root);
        cardLayout.show(root, "login");
    }

    private Border cardBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 226, 235)),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)
        );
    }

    private JTextArea createOutputArea() {
        JTextArea output = new JTextArea();
        output.setEditable(false);
        output.setFont(OUTPUT_FONT);
        output.setBackground(new Color(250, 252, 255));
        output.setForeground(new Color(27, 42, 58));
        output.setMargin(new Insets(12, 12, 12, 12));
        output.setLineWrap(true);
        output.setWrapStyleWord(true);
        return output;
    }

    private JScrollPane createOutputScroll(JTextArea output) {
        JScrollPane scroll = new JScrollPane(output);
        scroll.setBorder(cardBorder());
        scroll.getViewport().setBackground(output.getBackground());
        return scroll;
    }

    private JPanel createActionRow() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        row.setOpaque(false);
        return row;
    }

    private JButton createActionButton(String text) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setFont(BUTTON_FONT);
        button.setForeground(new Color(20, 45, 82));
        button.setBackground(new Color(235, 243, 255));
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(true);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(20, 75, 170)),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private JButton createLogoutButton() {
        JButton button = createActionButton("logout");
        button.setForeground(new Color(120, 18, 30));
        button.setBackground(new Color(255, 236, 239));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(178, 52, 63)),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        return button;
    }

    private JPanel buildDashboardPanel(String titleText, JTextArea output, JPanel... rows) {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(BG);
        panel.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JPanel topCard = new JPanel(new BorderLayout(0, 10));
        topCard.setBackground(SURFACE);
        topCard.setBorder(cardBorder());

        JLabel title = new JLabel(titleText);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(31, 52, 83));

        JPanel actionsWrap = new JPanel();
        actionsWrap.setLayout(new BoxLayout(actionsWrap, BoxLayout.Y_AXIS));
        actionsWrap.setOpaque(false);

        for (int i = 0; i < rows.length; i++) {
            actionsWrap.add(rows[i]);
            if (i < rows.length - 1) {
                actionsWrap.add(Box.createVerticalStrut(4));
            }
        }

        topCard.add(title, BorderLayout.NORTH);
        topCard.add(actionsWrap, BorderLayout.CENTER);
        panel.add(topCard, BorderLayout.NORTH);
        panel.add(createOutputScroll(output), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BG);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(SURFACE);
        card.setBorder(cardBorder());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel title = new JLabel("Orthanc FYP Portal");
        title.setFont(TITLE_FONT);
        title.setForeground(new Color(31, 52, 83));

        JLabel subtitle = new JLabel("Sign in to continue");
        subtitle.setFont(SUBTITLE_FONT);
        subtitle.setForeground(ACCENT_TEXT);

        userField.setFont(LABEL_FONT);
        passField.setFont(LABEL_FONT);
        userField.setPreferredSize(new Dimension(220, 30));
        passField.setPreferredSize(new Dimension(220, 30));

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        card.add(title, gbc);

        gbc.gridy = 1;
        card.add(subtitle, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 2;
        JLabel userLabel = new JLabel("User ID");
        userLabel.setFont(LABEL_FONT);
        card.add(userLabel, gbc);

        gbc.gridx = 1;
        card.add(userField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(LABEL_FONT);
        card.add(passLabel, gbc);

        gbc.gridx = 1;
        card.add(passField, gbc);

        JButton loginButton = createActionButton("login");
        loginButton.setBackground(PRIMARY_DARK);
        loginButton.addActionListener(e -> doLogin());
        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.anchor = GridBagConstraints.EAST;
        card.add(loginButton, gbc);

        panel.add(card);

        return panel;
    }

    private JPanel buildStudentPanel() {
        JTextArea output = createOutputArea();

        JPanel row1 = createActionRow();
        JPanel row2 = createActionRow();
        JButton b1 = createActionButton("view announcements");
        JButton b2 = createActionButton("view deadlines");
        JButton b3 = createActionButton("post comment");
        JButton b4 = createActionButton("view discussion");
        JButton b5 = createActionButton("view project details");
        JButton b6 = createActionButton("view document feedback");
        JButton b7 = createActionButton("upload document");
        JButton b8 = createActionButton("form group");
        JButton b9 = createActionButton("search past fyps");
        JButton b10 = createActionButton("send supervision request");
        JButton logout = createLogoutButton();

        b1.addActionListener(e -> renderAnnouncements(output));
        b2.addActionListener(e -> renderStudentDeadlines(output));
        b3.addActionListener(e -> postStudentComment(output));
        b4.addActionListener(e -> renderStudentDiscussion(output));
        b5.addActionListener(e -> renderStudentProjectDetails(output));
        b6.addActionListener(e -> renderStudentDocumentFeedback(output));
        b7.addActionListener(e -> uploadStudentDocument(output));
        b8.addActionListener(e -> formStudentGroup(output));
        b9.addActionListener(e -> searchPastFYPs(output));
        b10.addActionListener(e -> sendSupervisionRequest(output));
        logout.addActionListener(e -> doLogout());

        row1.add(b1);
        row1.add(b2);
        row1.add(b3);
        row1.add(b4);
        row1.add(b5);
        row1.add(b6);
        row2.add(b7);
        row2.add(b8);
        row2.add(b9);
        row2.add(b10);
        row2.add(logout);

        return buildDashboardPanel("Student Dashboard", output, row1, row2);
    }

    private JPanel buildSupervisorPanel() {
        JTextArea output = createOutputArea();

        JPanel row1 = createActionRow();
        JPanel row2 = createActionRow();
        JButton b1 = createActionButton("track performance");
        JButton b2 = createActionButton("view group docs");
        JButton b3 = createActionButton("post group comment");
        JButton b4 = createActionButton("view group discussion");
        JButton b5 = createActionButton("post availability");
        JButton b6 = createActionButton("accept/reject request");
        JButton b7 = createActionButton("review document");
        JButton b8 = createActionButton("manage deadlines");
        JButton b9 = createActionButton("view pending requests");
        JButton logout = createLogoutButton();

        b1.addActionListener(e -> renderSupervisorPerformance(output));
        b2.addActionListener(e -> renderSupervisorGroupDocs(output));
        b3.addActionListener(e -> postSupervisorComment(output));
        b4.addActionListener(e -> renderSupervisorDiscussion(output));
        b5.addActionListener(e -> postSupervisorAvailability(output));
        b6.addActionListener(e -> acceptRejectSupervisionRequest(output));
        b7.addActionListener(e -> reviewDocument(output));
        b8.addActionListener(e -> manageDeadlines(output));
        b9.addActionListener(e -> renderPendingRequests(output));
        logout.addActionListener(e -> doLogout());

        row1.add(b1);
        row1.add(b2);
        row1.add(b3);
        row1.add(b4);
        row1.add(b5);
        row2.add(b6);
        row2.add(b7);
        row2.add(b8);
        row2.add(b9);
        row2.add(logout);

        return buildDashboardPanel("Supervisor Dashboard", output, row1, row2);
    }

    private JPanel buildCoordinatorPanel() {
        JTextArea output = createOutputArea();

        JPanel row1 = createActionRow();
        JPanel row2 = createActionRow();
        JButton b1 = createActionButton("list users");
        JButton b2 = createActionButton("create user");
        JButton b3 = createActionButton("reset password");
        JButton b4 = createActionButton("broadcast announcement");
        JButton b5 = createActionButton("announcement log");
        JButton b6 = createActionButton("all groups & projects");
        JButton b7 = createActionButton("supervisor availability");
        JButton logout = createLogoutButton();

        b1.addActionListener(e -> renderAllUsers(output));
        b2.addActionListener(e -> createUser(output));
        b3.addActionListener(e -> resetPassword(output));
        b4.addActionListener(e -> broadcastAnnouncement(output));
        b5.addActionListener(e -> renderAnnouncements(output));
        b6.addActionListener(e -> renderAllGroupsAndProjects(output));
        b7.addActionListener(e -> renderAllSupervisorsAvailability(output));
        logout.addActionListener(e -> doLogout());

        row1.add(b1);
        row1.add(b2);
        row1.add(b3);
        row1.add(b4);
        row1.add(b5);
        row2.add(b6);
        row2.add(b7);
        row2.add(logout);

        return buildDashboardPanel("Coordinator Dashboard", output, row1, row2);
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

    private Integer getOrCreateProjectForGroup(int groupId) {
        Integer pid = getProjectIdForGroup(groupId);
        if (pid != null) return pid;
        // No project yet — create a placeholder so comments work
        int newId = db.executeInsert(
                "INSERT INTO projects (title, group_id) VALUES (?, ?)",
                "FYP Project - Group " + groupId, groupId);
        return newId != -1 ? newId : null;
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

        Integer projectId = getOrCreateProjectForGroup(groupId);
        if (projectId == null) {
            out.setText("could not find or create a project for your group. contact your coordinator.\n");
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

        Integer projectId = getOrCreateProjectForGroup(groupId);
        if (projectId == null) {
            out.setText("could not find or create a project for your group. contact your coordinator.\n");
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

    private void renderStudentProjectDetails(JTextArea out) {
        Integer groupId = getStudentGroupId();
        if (groupId == null) {
            out.setText("no group assigned yet\n");
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("--- project details ---\n");
        sb.append("group id: ").append(groupId).append("\n");

        // Group members
        String memberSql = "SELECT user_id, name FROM users WHERE group_id = ? AND role = 'STUDENT'";
        List<Map<String, Object>> members = db.executeQuery(memberSql, groupId);
        if (!members.isEmpty()) {
            sb.append("members: ");
            for (int i = 0; i < members.size(); i++) {
                sb.append(members.get(i).get("name")).append(" (").append(members.get(i).get("user_id")).append(")");
                if (i < members.size() - 1) sb.append(", ");
            }
            sb.append("\n");
        }

        // Supervisor
        String supSql = "SELECT s.user_id, s.name FROM groups g LEFT JOIN users s ON g.supervisor_id = s.user_id WHERE g.group_id = ?";
        List<Map<String, Object>> supRows = db.executeQuery(supSql, groupId);
        if (!supRows.isEmpty() && supRows.get(0).get("user_id") != null) {
            sb.append("supervisor: ").append(supRows.get(0).get("name"))
                    .append(" (").append(supRows.get(0).get("user_id")).append(")\n");
        } else {
            sb.append("supervisor: not assigned\n");
        }

        // Project
        String sql = "SELECT p.project_id, p.title, p.deadline FROM projects p WHERE p.group_id = ? LIMIT 1";
        List<Map<String, Object>> rows = db.executeQuery(sql, groupId);

        if (rows.isEmpty()) {
            sb.append("project: not assigned yet\n");
        } else {
            Object deadline = rows.get(0).get("deadline");
            if (deadline == null) {
                String dSql = "SELECT due_date FROM deadlines WHERE group_id = ? ORDER BY due_date ASC LIMIT 1";
                List<Map<String, Object>> dRows = db.executeQuery(dSql, groupId);
                if (!dRows.isEmpty()) {
                    deadline = dRows.get(0).get("due_date");
                }
            }
            sb.append("project: ").append(rows.get(0).get("title")).append("\n");
            sb.append("deadline: ").append(deadline == null ? "none" : deadline).append("\n");
        }

        out.setText(sb.toString());
    }

    private void renderStudentDocumentFeedback(JTextArea out) {
        Integer groupId = getStudentGroupId();
        if (groupId == null) {
            out.setText("no group assigned yet\n");
            return;
        }

        // Support both old (project_id-based) and new (group_id-based) document rows
        String sql = "SELECT doc_id, " +
                "COALESCE(title, name, '(untitled)') AS doc_title, " +
                "upload_date, supervisor_feedback " +
                "FROM documents WHERE group_id = ? ORDER BY upload_date DESC";
        List<Map<String, Object>> rows = db.executeQuery(sql, groupId);

        StringBuilder sb = new StringBuilder();
        sb.append("--- document feedback ---\n");
        sb.append("group id: ").append(groupId).append("\n\n");
        if (rows.isEmpty()) {
            sb.append("no documents uploaded yet\n");
        } else {
            for (Map<String, Object> row : rows) {
                Object fb = row.get("supervisor_feedback");
                String feedback = (fb == null || String.valueOf(fb).trim().isEmpty()) ? "no feedback yet" : String.valueOf(fb);
                sb.append("doc ").append(row.get("doc_id")).append(" | ")
                        .append(row.get("doc_title")).append(" | ")
                        .append(row.get("upload_date")).append("\n");
                sb.append("feedback: ").append(feedback).append("\n\n");
            }
        }
        out.setText(sb.toString());
    }

    private void uploadStudentDocument(JTextArea out) {
        Integer groupId = getStudentGroupId();
        if (groupId == null) {
            out.setText("no group assigned yet\n");
            return;
        }

        String title = JOptionPane.showInputDialog(this, "document title");
        if (title == null) {
            return;
        }

        String t = title.trim();
        if (t.isEmpty()) {
            out.setText("title is required\n");
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("select document to upload");
        chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        int selected = chooser.showOpenDialog(this);
        if (selected != JFileChooser.APPROVE_OPTION) {
            out.setText("upload cancelled\n");
            return;
        }

        File selectedFile = chooser.getSelectedFile();
        if (selectedFile == null) {
            out.setText("no file selected\n");
            return;
        }

        String path = selectedFile.getAbsolutePath();
        if (t.isEmpty() || path.isEmpty()) {
            out.setText("title and file path are required\n");
            return;
        }

        if (!new File(path).exists()) {
            out.setText("file not found: " + path + "\n");
            return;
        }

        String sql = "INSERT INTO documents (group_id, title, file_path) VALUES (?, ?, ?)";
        int docId = db.executeInsert(sql, groupId, t, path);
        out.setText(docId != -1 ? "document uploaded. doc id: " + docId + "\n" : "failed to upload document\n");
    }

    private void formStudentGroup(JTextArea out) {
        String idsRaw = JOptionPane.showInputDialog(this, "enter teammate ids (comma separated)");
        if (idsRaw == null) {
            return;
        }

        Set<String> allIds = new LinkedHashSet<>();
        allIds.add(currentUserId);
        for (String id : idsRaw.split(",")) {
            String trimmed = id.trim();
            if (!trimmed.isEmpty()) {
                allIds.add(trimmed);
            }
        }

        for (String id : allIds) {
            String checkSql = "SELECT user_id FROM users WHERE user_id = ? AND role = 'STUDENT'";
            if (db.executeQuery(checkSql, id).isEmpty()) {
                out.setText("student not found: " + id + "\n");
                return;
            }
        }

        int groupId = db.executeInsert("INSERT INTO groups (supervisor_id) VALUES (NULL)");
        if (groupId == -1) {
            out.setText("failed to form group\n");
            return;
        }

        String updateSql = "UPDATE users SET group_id = ? WHERE user_id = ?";
        for (String id : allIds) {
            db.executeUpdate(updateSql, groupId, id);
        }
        out.setText("group formed successfully. group id: " + groupId + "\n");
    }

    private void searchPastFYPs(JTextArea out) {
        String keyword = JOptionPane.showInputDialog(this, "enter search keyword");
        if (keyword == null || keyword.trim().isEmpty()) {
            out.setText("search keyword is required\n");
            return;
        }

        String sql = "SELECT project_id, title, supervisor_id, group_id FROM projects WHERE title LIKE ? OR supervisor_id LIKE ? ORDER BY project_id DESC";
        List<Map<String, Object>> rows = db.executeQuery(sql, "%" + keyword.trim() + "%", "%" + keyword.trim() + "%");

        StringBuilder sb = new StringBuilder();
        sb.append("--- project search results ---\n");
        sb.append("keyword: ").append(keyword.trim()).append("\n\n");
        if (rows.isEmpty()) {
            sb.append("no matching projects found\n");
        } else {
            for (Map<String, Object> row : rows) {
                sb.append("project ").append(row.get("project_id")).append(" | ")
                        .append(row.get("title")).append(" | supervisor: ")
                        .append(row.get("supervisor_id")).append(" | group: ")
                        .append(row.get("group_id") == null ? "past/unassigned" : row.get("group_id"))
                        .append("\n");
            }
        }
        out.setText(sb.toString());
    }

    private void sendSupervisionRequest(JTextArea out) {
        Integer groupId = getStudentGroupId();
        if (groupId == null) {
            out.setText("no group assigned yet\n");
            return;
        }

        String supervisorId = JOptionPane.showInputDialog(this, "enter supervisor id");
        if (supervisorId == null || supervisorId.trim().isEmpty()) {
            out.setText("supervisor id is required\n");
            return;
        }

        String checkSql = "SELECT user_id FROM users WHERE user_id = ? AND role = 'SUPERVISOR'";
        if (db.executeQuery(checkSql, supervisorId.trim()).isEmpty()) {
            out.setText("supervisor not found\n");
            return;
        }

        String sql = "INSERT INTO supervisionrequests (group_id, supervisor_id, status) VALUES (?, ?, 'PENDING')";
        int reqId = db.executeInsert(sql, groupId, supervisorId.trim());
        out.setText(reqId != -1 ? "request sent. request id: " + reqId + "\n" : "failed to send request\n");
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

    private void postSupervisorAvailability(JTextArea out) {
        String slotsText = JOptionPane.showInputDialog(this, "enter max number of groups you can supervise");
        if (slotsText == null || slotsText.trim().isEmpty()) {
            return;
        }

        int slots;
        try {
            slots = Integer.parseInt(slotsText.trim());
        } catch (NumberFormatException e) {
            out.setText("invalid slot count\n");
            return;
        }

        if (slots < 0) {
            out.setText("slot count must be non-negative\n");
            return;
        }

        String sql = "INSERT INTO supervisor_availability (supervisor_id, max_slots, current_slots) VALUES (?, ?, 0) " +
                "ON DUPLICATE KEY UPDATE max_slots = VALUES(max_slots)";
        int rows = db.executeUpdate(sql, currentUserId, slots);
        out.setText(rows != -1 ? "availability updated\n" : "failed to update availability\n");
    }

    private void renderPendingRequests(JTextArea out) {
        String sql = "SELECT sr.req_id, sr.group_id, sr.status, GROUP_CONCAT(u.name SEPARATOR ', ') AS students " +
                "FROM supervisionrequests sr " +
                "JOIN users u ON sr.group_id = u.group_id AND u.role = 'STUDENT' " +
                "WHERE sr.supervisor_id = ? AND sr.status = 'PENDING' " +
                "GROUP BY sr.req_id, sr.group_id, sr.status " +
                "ORDER BY sr.req_id DESC";
        List<Map<String, Object>> rows = db.executeQuery(sql, currentUserId);

        StringBuilder sb = new StringBuilder();
        sb.append("--- pending supervision requests ---\n\n");
        if (rows.isEmpty()) {
            sb.append("no pending requests\n");
        } else {
            for (Map<String, Object> row : rows) {
                sb.append("request ").append(row.get("req_id"))
                        .append(" | group ").append(row.get("group_id"))
                        .append(" | students: ").append(row.get("students"))
                        .append("\n");
            }
        }
        out.setText(sb.toString());
    }

    private void acceptRejectSupervisionRequest(JTextArea out) {
        // First: fetch and show all pending requests for this supervisor
        String listSql = "SELECT sr.req_id, sr.group_id, GROUP_CONCAT(u.name ORDER BY u.user_id SEPARATOR ', ') AS students " +
                "FROM supervisionrequests sr " +
                "LEFT JOIN users u ON u.group_id = sr.group_id AND u.role = 'STUDENT' " +
                "WHERE sr.supervisor_id = ? AND sr.status = 'PENDING' " +
                "GROUP BY sr.req_id, sr.group_id ORDER BY sr.req_id DESC";
        List<Map<String, Object>> pending = db.executeQuery(listSql, currentUserId);

        if (pending.isEmpty()) {
            out.setText("no pending supervision requests\n");
            return;
        }

        StringBuilder sb = new StringBuilder("--- pending supervision requests ---\n\n");
        for (Map<String, Object> row : pending) {
            sb.append("request #").append(row.get("req_id"))
                    .append(" | group ").append(row.get("group_id"))
                    .append(" | students: ").append(row.get("students") == null ? "none" : row.get("students"))
                    .append("\n");
        }
        out.setText(sb.toString());

        // Build array of request IDs for the dropdown
        Object[] reqIds = pending.stream().map(r -> r.get("req_id")).toArray();
        Object chosenId = JOptionPane.showInputDialog(this,
                "select request id to act on:",
                "accept or reject request",
                JOptionPane.QUESTION_MESSAGE, null, reqIds, reqIds[0]);
        if (chosenId == null) return;

        int requestId = ((Number) chosenId).intValue();

        String[] options = {"ACCEPTED", "REJECTED"};
        int choice = JOptionPane.showOptionDialog(this,
                "decision for request #" + requestId + "?",
                "accept or reject",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                null, options, options[0]);
        if (choice == JOptionPane.CLOSED_OPTION) return;

        String normalized = options[choice];

        String reqSql = "SELECT group_id, supervisor_id FROM supervisionrequests WHERE req_id = ?";
        List<Map<String, Object>> reqRows = db.executeQuery(reqSql, requestId);
        if (reqRows.isEmpty()) {
            out.setText("request not found\n");
            return;
        }

        String supervisorId = String.valueOf(reqRows.get(0).get("supervisor_id"));
        if (!currentUserId.equalsIgnoreCase(supervisorId)) {
            out.setText("this request is not assigned to you\n");
            return;
        }

        int groupId = ((Number) reqRows.get(0).get("group_id")).intValue();

        if ("ACCEPTED".equals(normalized)) {
            String slotSql = "SELECT max_slots, current_slots FROM supervisor_availability WHERE supervisor_id = ?";
            List<Map<String, Object>> slotRows = db.executeQuery(slotSql, currentUserId);
            if (!slotRows.isEmpty()) {
                int maxSlots = ((Number) slotRows.get(0).get("max_slots")).intValue();
                int currentSlots = ((Number) slotRows.get(0).get("current_slots")).intValue();
                if (currentSlots >= maxSlots) {
                    out.setText("slot limit reached. cannot accept more groups\n");
                    return;
                }
                db.executeUpdate("UPDATE supervisor_availability SET current_slots = current_slots + 1 WHERE supervisor_id = ?", currentUserId);
            }
        }

        db.executeUpdate("UPDATE supervisionrequests SET status = ? WHERE req_id = ?", normalized, requestId);
        if ("ACCEPTED".equals(normalized)) {
            db.executeUpdate("UPDATE groups SET supervisor_id = ? WHERE group_id = ?", currentUserId, groupId);
            db.executeUpdate("UPDATE projects SET supervisor_id = ? WHERE group_id = ?", currentUserId, groupId);
        }
        out.setText(sb.toString() + "\nrequest #" + requestId + " marked as " + normalized + "\n");
    }

    private void reviewDocument(JTextArea out) {
        String docText = JOptionPane.showInputDialog(this, "enter document id");
        if (docText == null || docText.trim().isEmpty()) {
            return;
        }

        int docId;
        try {
            docId = Integer.parseInt(docText.trim());
        } catch (NumberFormatException e) {
            out.setText("invalid document id\n");
            return;
        }

        String feedback = JOptionPane.showInputDialog(this, "enter feedback");
        if (feedback == null || feedback.trim().isEmpty()) {
            out.setText("feedback cannot be empty\n");
            return;
        }

        int rows = db.executeUpdate("UPDATE documents SET supervisor_feedback = ? WHERE doc_id = ?", feedback.trim(), docId);
        out.setText(rows > 0 ? "feedback saved for document " + docId + "\n" : "document not found or feedback unchanged\n");
    }

    private void manageDeadlines(JTextArea out) {
        JTextField groupId = new JTextField();
        JTextField title = new JTextField();
        JTextField dueDate = new JTextField();

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("group id"));
        form.add(groupId);
        form.add(new JLabel("deadline title"));
        form.add(title);
        form.add(new JLabel("due date (YYYY-MM-DD)"));
        form.add(dueDate);

        int result = JOptionPane.showConfirmDialog(this, form, "manage deadlines", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String gid = groupId.getText().trim();
        String t = title.getText().trim();
        String dd = dueDate.getText().trim();
        if (gid.isEmpty() || t.isEmpty() || dd.isEmpty()) {
            out.setText("group id, title, and due date are required\n");
            return;
        }

        int rows = db.executeUpdate("INSERT INTO deadlines (supervisor_id, group_id, title, due_date) VALUES (?, ?, ?, ?)",
                currentUserId, gid, t, dd);
        out.setText(rows != -1 ? "deadline set successfully\n" : "failed to set deadline\n");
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

    private void renderAllGroupsAndProjects(JTextArea out) {
        String sql = "SELECT g.group_id, " +
                "(SELECT GROUP_CONCAT(u.user_id SEPARATOR ', ') FROM users u WHERE u.group_id = g.group_id AND u.role='STUDENT') AS members, " +
                "s.name AS supervisor_name, p.title AS project_title " +
                "FROM groups g " +
                "LEFT JOIN users s ON g.supervisor_id = s.user_id AND s.role = 'SUPERVISOR' " +
                "LEFT JOIN projects p ON g.group_id = p.group_id " +
                "ORDER BY g.group_id";
        List<Map<String, Object>> rows = db.executeQuery(sql);

        StringBuilder sb = new StringBuilder();
        sb.append("--- groups & projects ---\n\n");
        if (rows.isEmpty()) {
            sb.append("no groups found\n");
        } else {
            for (Map<String, Object> row : rows) {
                sb.append("group ").append(row.get("group_id")).append(" | members: ")
                        .append(row.get("members") == null ? "none" : row.get("members"))
                        .append(" | supervisor: ")
                        .append(row.get("supervisor_name") == null ? "none" : row.get("supervisor_name"))
                        .append(" | project: ")
                        .append(row.get("project_title") == null ? "none" : row.get("project_title"))
                        .append("\n");
            }
        }
        out.setText(sb.toString());
    }

    private void renderAllSupervisorsAvailability(JTextArea out) {
        String sql = "SELECT s.user_id, s.name, sa.max_slots, sa.current_slots " +
                "FROM users s " +
                "LEFT JOIN supervisor_availability sa ON s.user_id = sa.supervisor_id " +
                "WHERE s.role = 'SUPERVISOR' " +
                "ORDER BY s.user_id";
        List<Map<String, Object>> rows = db.executeQuery(sql);

        StringBuilder sb = new StringBuilder();
        sb.append("--- supervisor availability ---\n\n");
        if (rows.isEmpty()) {
            sb.append("no supervisors found\n");
        } else {
            for (Map<String, Object> row : rows) {
                Object maxSlots = row.get("max_slots");
                Object currentSlots = row.get("current_slots");
                sb.append(row.get("user_id")).append(" | ")
                        .append(row.get("name")).append(" | max slots: ")
                        .append(maxSlots == null ? "not set" : maxSlots)
                        .append(" | current slots: ")
                        .append(currentSlots == null ? "0" : currentSlots)
                        .append("\n");
            }
        }
        out.setText(sb.toString());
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
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Keep default look-and-feel if system theme is unavailable.
        }
        DatabaseInitializer.initialize();
        SwingUtilities.invokeLater(() -> new PortalUI().setVisible(true));
    }
}
