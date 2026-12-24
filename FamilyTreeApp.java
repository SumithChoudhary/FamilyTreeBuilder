
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

public class FamilyTreeApp extends JFrame {

    private final FamilyTree tree = new FamilyTree();

    private final Color NAVY = new Color(20, 36, 58);
    private final Color BLUE = new Color(49, 105, 177);
    private final Color BG = new Color(242, 245, 249);
    private final Color WHITE = Color.WHITE;
    private final Color TEXT = new Color(35, 51, 72);
    private final Color MUTED = new Color(117, 132, 151);

    private final TreePanel treePanel = new TreePanel();
    private JScrollPane treeScroll;

    private JTextArea output;

    private JLabel memberCountLabel;
    private JLabel generationCountLabel;
    private JLabel rootNameLabel;
    private JLabel statusLabel;

    private JLabel selectedNameLabel;
    private JLabel selectedIdLabel;
    private JLabel selectedGenerationLabel;
    private JLabel selectedParentLabel;
    private JLabel selectedChildrenLabel;

    private JLabel zoomLabel;

    private FamilyMember selectedMember;

    public FamilyTreeApp() {

        setTitle("Family Tree Builder | Premium Dashboard");
        setSize(1450, 900);
        setMinimumSize(new Dimension(1050, 700));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        getContentPane().setBackground(BG);
        setLayout(new BorderLayout());

        add(createSidebar(), BorderLayout.WEST);
        add(createMainArea(), BorderLayout.CENTER);

        refreshDashboard();

        setVisible(true);
    }

    // ================= SIDEBAR =================

    private JPanel createSidebar() {

        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(NAVY);
        sidebar.setPreferredSize(new Dimension(245, 0));
        sidebar.setBorder(new EmptyBorder(25, 16, 20, 16));

        JLabel logo = new JLabel("FAMILY TREE");
        logo.setForeground(WHITE);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 23));

        JLabel subtitle = new JLabel("BUILDER DASHBOARD");
        subtitle.setForeground(new Color(155, 178, 205));
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 10));

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(subtitle);
        sidebar.add(Box.createVerticalStrut(35));

        addSidebarLabel(sidebar, "FAMILY MANAGEMENT");

        addNavButton(sidebar, "Create / Replace Root", this::createRoot);
        addNavButton(sidebar, "Add Family Member", this::addChild);
        addNavButton(sidebar, "Edit Member", this::editMember);
        addNavButton(sidebar, "Save Family Tree", this::saveTree);
        addNavButton(sidebar, "Load Family Tree", this::loadTree);
        addNavButton(sidebar, "Search by ID", this::searchById);
        addNavButton(sidebar, "Search by Name", this::searchByName);

        sidebar.add(Box.createVerticalStrut(22));

        addSidebarLabel(sidebar, "FAMILY EXPLORER");

        addNavButton(sidebar, "Direct Children", this::showChildren);
        addNavButton(sidebar, "All Descendants", this::showDescendants);
        addNavButton(sidebar, "Generation Level", this::showGeneration);
        addNavButton(sidebar, "Preorder Traversal", this::showPreorder);
        addNavButton(sidebar, "Level Order", this::showLevelOrder);

        sidebar.add(Box.createVerticalGlue());

        JButton clearButton = new JButton("Clear Entire Tree");
        styleButton(clearButton, new Color(174, 65, 73), WHITE);
        clearButton.setMaximumSize(new Dimension(220, 42));
        clearButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        clearButton.addActionListener(e -> clearTree());

        sidebar.add(clearButton);
        sidebar.add(Box.createVerticalStrut(20));

        JLabel footer = new JLabel("Family Tree Builder | v3.0");
        footer.setForeground(new Color(140, 158, 180));
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        sidebar.add(footer);

        return sidebar;
    }

    private void addSidebarLabel(JPanel panel, String text) {

        JLabel label = new JLabel(text);
        label.setForeground(new Color(117, 151, 188));
        label.setFont(new Font("Segoe UI", Font.BOLD, 10));
        label.setBorder(new EmptyBorder(0, 4, 10, 0));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(label);
    }

    private void addNavButton(
            JPanel panel,
            String text,
            Runnable action) {

        JButton button = new JButton(text);

        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(42, 65, 92));
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(11, 12, 11, 8));
        button.setMaximumSize(new Dimension(220, 43));
        button.setPreferredSize(new Dimension(220, 43));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addActionListener(e -> action.run());

        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(65, 105, 150));
            }

            public void mouseExited(MouseEvent e) {
                button.setBackground(new Color(42, 65, 92));
            }
        });

        panel.add(button);
        panel.add(Box.createVerticalStrut(5));
    }

    private void styleButton(
            JButton button,
            Color background,
            Color foreground) {

        button.setBackground(background);
        button.setForeground(foreground);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBorder(new EmptyBorder(10, 14, 10, 14));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    // ================= MAIN DASHBOARD =================

    private JPanel createMainArea() {

        JPanel main = new JPanel(new BorderLayout(18, 18));
        main.setBackground(BG);
        main.setBorder(new EmptyBorder(22, 24, 20, 24));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setOpaque(false);

        JLabel title = new JLabel("Family Dashboard");
        title.setFont(new Font("Segoe UI", Font.BOLD, 27));
        title.setForeground(TEXT);

        JLabel description = new JLabel(
                "Manage and explore your family's relationships."
        );
        description.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        description.setForeground(MUTED);

        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(5));
        titlePanel.add(description);

        statusLabel = new JLabel("● Ready");
        statusLabel.setForeground(new Color(39, 145, 104));
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));

        top.add(titlePanel, BorderLayout.WEST);
        top.add(statusLabel, BorderLayout.EAST);

        JPanel header = new JPanel(new BorderLayout(10, 18));
        header.setOpaque(false);
        header.add(top, BorderLayout.NORTH);
        header.add(createStatsPanel(), BorderLayout.CENTER);

        main.add(header, BorderLayout.NORTH);
        main.add(createWorkspace(), BorderLayout.CENTER);

        return main;
    }

    private JPanel createStatsPanel() {

        JPanel panel = new JPanel(new GridLayout(1, 3, 14, 0));
        panel.setOpaque(false);

        memberCountLabel = new JLabel("0");
        generationCountLabel = new JLabel("0");
        rootNameLabel = new JLabel("Not created");

        panel.add(createStatCard(
                "TOTAL MEMBERS",
                memberCountLabel,
                "People in your family tree",
                new Color(49, 105, 177)
        ));

        panel.add(createStatCard(
                "GENERATIONS",
                generationCountLabel,
                "Family depth",
                new Color(38, 145, 118)
        ));

        panel.add(createStatCard(
                "ROOT MEMBER",
                rootNameLabel,
                "Starting family member",
                new Color(146, 105, 190)
        ));

        return panel;
    }

    private JPanel createStatCard(
            String heading,
            JLabel value,
            String description,
            Color accent) {

        JPanel card = new JPanel(new BorderLayout(5, 7));
        card.setBackground(WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
                new EmptyBorder(14, 16, 14, 16)
        ));

        JLabel title = new JLabel(heading);
        title.setFont(new Font("Segoe UI", Font.BOLD, 10));
        title.setForeground(MUTED);

        value.setFont(new Font("Segoe UI", Font.BOLD, 25));
        value.setForeground(TEXT);

        JLabel info = new JLabel(description);
        info.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        info.setForeground(MUTED);

        card.add(title, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        card.add(info, BorderLayout.SOUTH);

        return card;
    }

    // ================= WORKSPACE =================

    private JPanel createWorkspace() {

        JPanel workspace = new JPanel(new BorderLayout(14, 14));
        workspace.setOpaque(false);
        workspace.setBorder(new EmptyBorder(15, 0, 0, 0));

        JPanel treeCard = new JPanel(new BorderLayout(0, 10));
        treeCard.setBackground(WHITE);
        treeCard.setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel treeHeader = new JPanel(new BorderLayout());
        treeHeader.setOpaque(false);

        JPanel heading = new JPanel();
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.setOpaque(false);

        JLabel treeTitle = new JLabel("Family Relationship Map");
        treeTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
        treeTitle.setForeground(TEXT);

        JLabel treeSubtitle = new JLabel(
                "Select a member to view details"
        );
        treeSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        treeSubtitle.setForeground(MUTED);

        heading.add(treeTitle);
        heading.add(Box.createVerticalStrut(4));
        heading.add(treeSubtitle);

        // ZOOM CONTROLS

        JPanel zoomControls = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 6, 0)
        );
        zoomControls.setOpaque(false);

        JButton zoomOutButton = new JButton("−");
        JButton zoomInButton = new JButton("+");
        JButton fitButton = new JButton("Fit to Screen");
        zoomLabel = new JLabel("100%");

        styleButton(zoomOutButton, new Color(235, 241, 248), BLUE);
        styleButton(zoomInButton, new Color(235, 241, 248), BLUE);
        styleButton(fitButton, BLUE, WHITE);

        zoomOutButton.setFont(new Font("Segoe UI", Font.BOLD, 18));
        zoomInButton.setFont(new Font("Segoe UI", Font.BOLD, 18));

        zoomLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        zoomLabel.setForeground(TEXT);

        zoomOutButton.addActionListener(e -> treePanel.zoomOut());
        zoomInButton.addActionListener(e -> treePanel.zoomIn());
        fitButton.addActionListener(e -> treePanel.fitToScreen());

        zoomControls.add(zoomOutButton);
        zoomControls.add(zoomLabel);
        zoomControls.add(zoomInButton);
        zoomControls.add(fitButton);

        treeHeader.add(heading, BorderLayout.WEST);
        treeHeader.add(zoomControls, BorderLayout.EAST);

        treeCard.add(treeHeader, BorderLayout.NORTH);

        treePanel.setBackground(new Color(250, 252, 255));

        treeScroll = new JScrollPane(treePanel);
        treeScroll.setBorder(BorderFactory.createLineBorder(
                new Color(229, 235, 243)
        ));

        treeScroll.getViewport().setBackground(
                new Color(250, 252, 255)
        );

        treeCard.add(treeScroll, BorderLayout.CENTER);

        JPanel rightPanel = createDetailsPanel();
        rightPanel.setPreferredSize(new Dimension(250, 0));

        JSplitPane split = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                treeCard,
                rightPanel
        );

        split.setResizeWeight(0.78);
        split.setDividerSize(7);
        split.setBorder(null);
        split.setContinuousLayout(true);

        JPanel bottom = createOutputPanel();

        JPanel lowerWorkspace = new JPanel(new BorderLayout(0, 10));
        lowerWorkspace.setOpaque(false);
        lowerWorkspace.add(split, BorderLayout.CENTER);
        lowerWorkspace.add(bottom, BorderLayout.SOUTH);

        workspace.add(lowerWorkspace, BorderLayout.CENTER);

        return workspace;
    }

    // ================= MEMBER DETAILS =================

    private JPanel createDetailsPanel() {

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(WHITE);
        panel.setBorder(new EmptyBorder(18, 17, 18, 17));

        JLabel title = new JLabel("Member Details");
        title.setFont(new Font("Segoe UI", Font.BOLD, 17));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel("Selected family member");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subtitle.setForeground(MUTED);

        panel.add(title);
        panel.add(Box.createVerticalStrut(4));
        panel.add(subtitle);
        panel.add(Box.createVerticalStrut(22));

        selectedNameLabel = new JLabel("No selection");
        selectedNameLabel.setFont(
                new Font("Segoe UI", Font.BOLD, 21)
        );
        selectedNameLabel.setForeground(BLUE);

        panel.add(selectedNameLabel);
        panel.add(Box.createVerticalStrut(18));

        selectedIdLabel = addDetail(panel, "MEMBER ID", "--");
        selectedGenerationLabel = addDetail(panel, "GENERATION", "--");
        selectedParentLabel = addDetail(panel, "PARENT", "--");
        selectedChildrenLabel = addDetail(panel, "DIRECT CHILDREN", "--");

        panel.add(Box.createVerticalGlue());

        JButton editButton = new JButton("Edit Selected Member");
        styleButton(editButton, BLUE, WHITE);
        editButton.setAlignmentX(Component.LEFT_ALIGNMENT);

        editButton.addActionListener(e -> {
            if (selectedMember != null) {
                editMemberById(selectedMember.getMemberId());
            } else {
                showMessage("Select a family member first.");
            }
        });

        panel.add(editButton);

        return panel;
    }

    private JLabel addDetail(
            JPanel panel,
            String heading,
            String initialValue) {

        JLabel title = new JLabel(heading);
        title.setFont(new Font("Segoe UI", Font.BOLD, 10));
        title.setForeground(MUTED);

        JLabel value = new JLabel(initialValue);
        value.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        value.setForeground(TEXT);

        panel.add(title);
        panel.add(Box.createVerticalStrut(5));
        panel.add(value);
        panel.add(Box.createVerticalStrut(17));

        return value;
    }

    private void selectMember(FamilyMember member) {

        selectedMember = member;

        if (member == null) {
            selectedNameLabel.setText("No selection");
            selectedIdLabel.setText("--");
            selectedGenerationLabel.setText("--");
            selectedParentLabel.setText("--");
            selectedChildrenLabel.setText("--");
        } else {
            selectedNameLabel.setText(member.getName());

            selectedIdLabel.setText(
                    String.valueOf(member.getMemberId())
            );

            selectedGenerationLabel.setText(
                    String.valueOf(
                            tree.getGeneration(member.getMemberId())
                    )
            );

            selectedParentLabel.setText(
                    member.getParent() == null
                            ? "Root member"
                            : member.getParent().getName()
            );

            selectedChildrenLabel.setText(
                    String.valueOf(member.getChildren().size())
            );
        }

        treePanel.repaint();
    }

    // ================= OUTPUT =================

    private JPanel createOutputPanel() {

        JPanel panel = new JPanel(new BorderLayout(0, 7));
        panel.setBackground(WHITE);
        panel.setBorder(new EmptyBorder(10, 14, 10, 14));

        JLabel title = new JLabel("ACTIVITY & RESULTS");
        title.setFont(new Font("Segoe UI", Font.BOLD, 10));
        title.setForeground(MUTED);

        output = new JTextArea();
        output.setEditable(false);
        output.setFont(new Font("Consolas", Font.PLAIN, 12));
        output.setForeground(TEXT);
        output.setBackground(new Color(249, 251, 253));
        output.setRows(4);
        output.setLineWrap(true);
        output.setWrapStyleWord(true);
        output.setBorder(new EmptyBorder(8, 8, 8, 8));

        panel.add(title, BorderLayout.NORTH);
        panel.add(new JScrollPane(output), BorderLayout.CENTER);

        return panel;
    }

    // ================= TREE OPERATIONS =================

    private void createRoot() {

        String idInput = JOptionPane.showInputDialog(
                this, "Enter root member ID:"
        );

        if (idInput == null) return;

        String name = JOptionPane.showInputDialog(
                this, "Enter root member name:"
        );

        if (name == null || name.trim().isEmpty()) return;

        try {
            int id = Integer.parseInt(idInput.trim());

            if (!tree.isEmpty()) {
                int choice = JOptionPane.showConfirmDialog(
                        this,
                        "A family tree already exists.\n"
                        + "Creating a new root will replace it.\n"
                        + "Continue?",
                        "Replace Family Tree",
                        JOptionPane.YES_NO_OPTION
                );

                if (choice != JOptionPane.YES_OPTION) return;

                tree.clear();
            }

            tree.createRoot(id, name.trim());

            selectMember(tree.getRoot());
            refreshDashboard();
            treePanel.fitToScreen();

            showMessage("New family tree created successfully!");

        } catch (Exception e) {
            showMessage("Error: " + e.getMessage());
        }
    }

    private void addChild() {

        if (tree.isEmpty()) {
            showMessage("Create a root member first!");
            return;
        }

        try {
            String parentInput = JOptionPane.showInputDialog(
                    this, "Enter parent ID:"
            );

            if (parentInput == null) return;

            String idInput = JOptionPane.showInputDialog(
                    this, "Enter new member ID:"
            );

            if (idInput == null) return;

            String name = JOptionPane.showInputDialog(
                    this, "Enter member name:"
            );

            if (name == null || name.trim().isEmpty()) return;

            int parentId = Integer.parseInt(parentInput.trim());
            int id = Integer.parseInt(idInput.trim());

            tree.addMember(parentId, id, name.trim());

            refreshDashboard();

            showMessage(name.trim() + " added successfully!");

        } catch (Exception e) {
            showMessage("Error: " + e.getMessage());
        }
    }

    private void editMember() {

        try {
            String input = JOptionPane.showInputDialog(
                    this, "Enter member ID:"
            );

            if (input == null) return;

            editMemberById(Integer.parseInt(input.trim()));

        } catch (Exception e) {
            showMessage("Invalid ID!");
        }
    }

    private void editMemberById(int id) {

        FamilyMember member = tree.searchById(id);

        if (member == null) {
            showMessage("Member not found!");
            return;
        }

        String newName = JOptionPane.showInputDialog(
                this,
                "Enter new name:",
                member.getName()
        );

        if (newName == null || newName.trim().isEmpty()) return;

        tree.editMember(id, newName.trim());

        refreshDashboard();
        selectMember(member);

        showMessage("Member updated successfully!");
    }

    private void searchById() {

        try {
            String input = JOptionPane.showInputDialog(
                    this, "Enter member ID:"
            );

            if (input == null) return;

            int id = Integer.parseInt(input.trim());

            FamilyMember member = tree.searchById(id);

            if (member == null) {
                showMessage("Member not found!");
            } else {
                selectMember(member);
                showMessage("Found: " + member);
            }

        } catch (Exception e) {
            showMessage("Invalid ID!");
        }
    }

    private void searchByName() {

        String name = JOptionPane.showInputDialog(
                this, "Enter member name:"
        );

        if (name == null || name.trim().isEmpty()) return;

        List<FamilyMember> results =
                tree.searchByName(name.trim());

        if (results.isEmpty()) {
            showMessage("Member not found!");
        } else {
            StringBuilder result = new StringBuilder(
                    "SEARCH RESULTS\n\n"
            );

            for (FamilyMember member : results) {
                result.append(member).append("\n");
            }

            selectMember(results.get(0));
            showMessage(result.toString());
        }
    }

    private void showChildren() {

        try {
            String input = JOptionPane.showInputDialog(
                    this, "Enter member ID:"
            );

            if (input == null) return;

            int id = Integer.parseInt(input.trim());

            showMessage(
                    "DIRECT CHILDREN\n\n" + tree.getChildren(id)
            );

        } catch (Exception e) {
            showMessage("Error: " + e.getMessage());
        }
    }

    private void showDescendants() {

        try {
            String input = JOptionPane.showInputDialog(
                    this, "Enter member ID:"
            );

            if (input == null) return;

            int id = Integer.parseInt(input.trim());

            showMessage(
                    "ALL DESCENDANTS\n\n" + tree.getDescendants(id)
            );

        } catch (Exception e) {
            showMessage("Error: " + e.getMessage());
        }
    }

    private void showGeneration() {

        try {
            String input = JOptionPane.showInputDialog(
                    this, "Enter member ID:"
            );

            if (input == null) return;

            int id = Integer.parseInt(input.trim());

            showMessage(
                    "Generation Level: "
                    + tree.getGeneration(id)
            );

        } catch (Exception e) {
            showMessage("Error: " + e.getMessage());
        }
    }

    private void showPreorder() {
        showMessage("PREORDER TRAVERSAL\n\n" + tree.preorder());
    }

    private void showLevelOrder() {
        showMessage("LEVEL ORDER TRAVERSAL\n\n" + tree.levelOrder());
    }

    private void clearTree() {

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete the entire family tree?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {
            tree.clear();
            selectMember(null);
            refreshDashboard();
            treePanel.fitToScreen();

            showMessage("Family tree cleared successfully!");
        }
    }

    // ================= DASHBOARD REFRESH =================

    private void refreshDashboard() {

        memberCountLabel.setText(
                String.valueOf(tree.getMemberCount())
        );

        rootNameLabel.setText(
                tree.isEmpty()
                        ? "Not created"
                        : tree.getRoot().getName()
        );

        int maxGeneration = 0;

        for (FamilyMember member : tree.getAllMembers()) {
            maxGeneration = Math.max(
                    maxGeneration,
                    tree.getGeneration(member.getMemberId())
            );
        }

        generationCountLabel.setText(
                tree.isEmpty()
                        ? "0"
                        : String.valueOf(maxGeneration + 1)
        );

        treePanel.updatePreferredSize();
        treePanel.repaint();

        if (selectedMember != null) {
            FamilyMember updated = tree.searchById(
                    selectedMember.getMemberId()
            );

            selectMember(updated);
        }

        statusLabel.setText(
                tree.isEmpty()
                        ? "● No family tree"
                        : "● Family tree active"
        );
    }

    private void showMessage(String message) {
        output.setText(message);
    }

    // ================= TREE VISUALIZATION =================

    private class TreePanel extends JPanel {

        private final int horizontalGap = 185;
        private final int verticalGap = 135;

        private final int startX = 150;
        private final int startY = 110;

        private final int nodeWidth = 150;
        private final int nodeHeight = 68;

        private double zoom = 1.0;

        private final Map<FamilyMember, Point> positions =
                new HashMap<>();

        TreePanel() {

            setBackground(new Color(250, 252, 255));
            setPreferredSize(new Dimension(1200, 700));

            addMouseListener(new MouseAdapter() {

                @Override
                public void mouseClicked(MouseEvent e) {

                    // Convert screen coordinates to tree coordinates.
                    double logicalX = e.getX() / zoom;
                    double logicalY = e.getY() / zoom;

                    for (Map.Entry<FamilyMember, Point> entry
                            : positions.entrySet()) {

                        Point p = entry.getValue();

                        Rectangle bounds = new Rectangle(
                                p.x - nodeWidth / 2,
                                p.y - nodeHeight / 2,
                                nodeWidth,
                                nodeHeight
                        );

                        if (bounds.contains(
                                (int) logicalX,
                                (int) logicalY
                        )) {
                            selectMember(entry.getKey());
                            showMessage(
                                    "Selected member: " + entry.getKey()
                            );
                            return;
                        }
                    }

                    selectMember(null);
                }
            });
        }

        // ---------- ZOOM IN ----------

        void zoomIn() {

            zoom = Math.min(zoom + 0.15, 2.5);

            updatePreferredSize();

            updateZoomLabel();

            repaint();
        }

        // ---------- ZOOM OUT ----------

        void zoomOut() {

            zoom = Math.max(zoom - 0.15, 0.30);

            updatePreferredSize();

            updateZoomLabel();

            repaint();
        }

        // ---------- FIT TO SCREEN ----------

        void fitToScreen() {

            if (tree.isEmpty()) {
                zoom = 1.0;
                updatePreferredSize();
                updateZoomLabel();
                repaint();
                return;
            }

            int leaves = countLeaves(tree.getRoot());
            int depth = getMaxDepth(tree.getRoot(), 0);

            double logicalWidth = Math.max(
                    1100,
                    leaves * horizontalGap + 300
            );

            double logicalHeight = Math.max(
                    650,
                    (depth + 1) * verticalGap + 220
            );

            Dimension viewport = treeScroll
                    .getViewport()
                    .getExtentSize();

            double availableWidth = Math.max(
                    300,
                    viewport.width - 30
            );

            double availableHeight = Math.max(
                    250,
                    viewport.height - 30
            );

            double widthScale = availableWidth / logicalWidth;
            double heightScale = availableHeight / logicalHeight;

            zoom = Math.min(widthScale, heightScale);

            // Avoid excessively small or large zoom levels.
            zoom = Math.max(0.30, Math.min(zoom, 1.50));

            updatePreferredSize();

            updateZoomLabel();

            repaint();

            SwingUtilities.invokeLater(() -> {
                treeScroll.getViewport().setViewPosition(
                        new Point(0, 0)
                );
            });
        }

        private void updateZoomLabel() {

            zoomLabel.setText(
                    Math.round(zoom * 100) + "%"
            );
        }

        // ---------- SIZE CALCULATION ----------

        void updatePreferredSize() {

            int leaves = countLeaves(tree.getRoot());
            int depth = getMaxDepth(tree.getRoot(), 0);

            int logicalWidth = Math.max(
                    1100,
                    leaves * horizontalGap + 300
            );

            int logicalHeight = Math.max(
                    650,
                    (depth + 1) * verticalGap + 220
            );

            int width = (int) Math.ceil(logicalWidth * zoom);
            int height = (int) Math.ceil(logicalHeight * zoom);

            setPreferredSize(new Dimension(width, height));

            revalidate();
        }

        private int countLeaves(FamilyMember member) {

            if (member == null) return 0;

            if (member.getChildren().isEmpty()) return 1;

            int count = 0;

            for (FamilyMember child : member.getChildren()) {
                count += countLeaves(child);
            }

            return count;
        }

        private int getMaxDepth(
                FamilyMember member,
                int depth) {

            if (member == null) return depth;

            int max = depth;

            for (FamilyMember child : member.getChildren()) {
                max = Math.max(
                        max,
                        getMaxDepth(child, depth + 1)
                );
            }

            return max;
        }

        // ---------- DRAWING ----------

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            if (tree.isEmpty()) {

                g.setColor(MUTED);
                g.setFont(new Font("Segoe UI", Font.BOLD, 19));

                String message = "Your family tree starts here";

                FontMetrics fm = g.getFontMetrics();

                g.drawString(
                        message,
                        (getWidth() - fm.stringWidth(message)) / 2,
                        150
                );

                g.setFont(new Font("Segoe UI", Font.PLAIN, 13));

                String hint =
                        "Use 'Create / Replace Root' to add your first member.";

                fm = g.getFontMetrics();

                g.drawString(
                        hint,
                        (getWidth() - fm.stringWidth(hint)) / 2,
                        180
                );

                return;
            }

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            // Apply zoom to the entire tree.
            g2.scale(zoom, zoom);

            positions.clear();

            int[] leafCounter = {0};

            calculatePositions(
                    tree.getRoot(),
                    0,
                    leafCounter
            );

            drawConnections(g2, tree.getRoot());
            drawNodes(g2, tree.getRoot());

            g2.dispose();
        }

        private int calculatePositions(
                FamilyMember member,
                int depth,
                int[] leafCounter) {

            int x;

            if (member.getChildren().isEmpty()) {

                x = startX + leafCounter[0] * horizontalGap;

                leafCounter[0]++;

            } else {

                int firstX = -1;
                int lastX = -1;

                for (FamilyMember child : member.getChildren()) {

                    int childX = calculatePositions(
                            child,
                            depth + 1,
                            leafCounter
                    );

                    if (firstX == -1) firstX = childX;

                    lastX = childX;
                }

                x = (firstX + lastX) / 2;
            }

            int y = startY + depth * verticalGap;

            positions.put(member, new Point(x, y));

            return x;
        }

        private void drawConnections(
                Graphics2D g,
                FamilyMember member) {

            Point parent = positions.get(member);

            g.setColor(new Color(167, 181, 198));

            g.setStroke(new BasicStroke(
                    2.0f,
                    BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND
            ));

            for (FamilyMember child : member.getChildren()) {

                Point childPoint = positions.get(child);

                int middleY = (parent.y + childPoint.y) / 2;

                g.drawLine(
                        parent.x,
                        parent.y + nodeHeight / 2,
                        parent.x,
                        middleY
                );

                g.drawLine(
                        parent.x,
                        middleY,
                        childPoint.x,
                        middleY
                );

                g.drawLine(
                        childPoint.x,
                        middleY,
                        childPoint.x,
                        childPoint.y - nodeHeight / 2
                );

                drawConnections(g, child);
            }
        }

        private void drawNodes(
                Graphics2D g,
                FamilyMember member) {

            Point p = positions.get(member);

            int x = p.x - nodeWidth / 2;
            int y = p.y - nodeHeight / 2;

            boolean selected = member == selectedMember;
            boolean isRoot = member.getParent() == null;

            // Shadow
            g.setColor(new Color(25, 45, 70, 18));

            g.fillRoundRect(
                    x + 3,
                    y + 4,
                    nodeWidth,
                    nodeHeight,
                    20,
                    20
            );

            // Background
            Color background = selected
                    ? new Color(37, 91, 157)
                    : isRoot
                    ? new Color(39, 119, 116)
                    : WHITE;

            g.setColor(background);

            g.fillRoundRect(
                    x,
                    y,
                    nodeWidth,
                    nodeHeight,
                    18,
                    18
            );

            // Border
            g.setColor(
                    selected
                            ? new Color(34, 72, 125)
                            : new Color(220, 228, 238)
            );

            g.setStroke(new BasicStroke(1.3f));

            g.drawRoundRect(
                    x,
                    y,
                    nodeWidth,
                    nodeHeight,
                    18,
                    18
            );

            // Name
            g.setFont(new Font("Segoe UI", Font.BOLD, 14));

            g.setColor(
                    selected || isRoot ? WHITE : TEXT
            );

            String name = member.getName();

            FontMetrics fm = g.getFontMetrics();

            if (fm.stringWidth(name) > nodeWidth - 16) {

                while (!name.isEmpty()
                        && fm.stringWidth(name + "...") > nodeWidth - 16) {

                    name = name.substring(0, name.length() - 1);
                }

                name += "...";
            }

            fm = g.getFontMetrics();

            g.drawString(
                    name,
                    p.x - fm.stringWidth(name) / 2,
                    p.y - 5
            );

            // ID
            String id = "ID: " + member.getMemberId();

            g.setFont(new Font("Segoe UI", Font.PLAIN, 11));

            g.setColor(
                    selected || isRoot
                            ? new Color(222, 238, 250)
                            : MUTED
            );

            fm = g.getFontMetrics();

            g.drawString(
                    id,
                    p.x - fm.stringWidth(id) / 2,
                    p.y + 16
            );

            for (FamilyMember child : member.getChildren()) {
                drawNodes(g, child);
            }
        }
    }

private void saveTree() {

    if (tree.isEmpty()) {
        showMessage("There is no family tree to save!");
        return;
    }

    JFileChooser chooser = new JFileChooser();
    chooser.setDialogTitle("Save Family Tree");

    chooser.setSelectedFile(
        new File("MyFamilyTree.ftree")
    );

    chooser.setFileFilter(
        new FileNameExtensionFilter(
            "Family Tree Files (*.ftree)", "ftree"
        )
    );

    int choice = chooser.showSaveDialog(this);

    if (choice != JFileChooser.APPROVE_OPTION) {
        return;
    }

    File file = chooser.getSelectedFile();

    if (!file.getName().toLowerCase().endsWith(".ftree")) {
        file = new File(file.getAbsolutePath() + ".ftree");
    }

    try {

        if (file.exists()) {
            int overwrite = JOptionPane.showConfirmDialog(
                this,
                "This file already exists. Overwrite it?",
                "Confirm Overwrite",
                JOptionPane.YES_NO_OPTION
            );

            if (overwrite != JOptionPane.YES_OPTION) {
                return;
            }
        }

        List<String> lines = new ArrayList<>();

        lines.add("FAMILY_TREE_BUILDER_V1");

        for (FamilyMember member : tree.getAllMembers()) {

            int id = member.getMemberId();

            String parentId = member.getParent() == null
                    ? "ROOT"
                    : String.valueOf(
                        member.getParent().getMemberId()
                    );

            String encodedName = Base64.getEncoder()
                    .encodeToString(
                        member.getName().getBytes(StandardCharsets.UTF_8)
                    );

            lines.add(
                id + "\t" + parentId + "\t" + encodedName
            );
        }

        Files.write(
            file.toPath(),
            lines,
            StandardCharsets.UTF_8
        );

        showMessage(
            "FAMILY TREE SAVED SUCCESSFULLY!\n\n"
            + "File: " + file.getAbsolutePath()
            + "\nTotal members: " + tree.getMemberCount()
        );

        statusLabel.setText("● Family tree saved");

    } catch (Exception e) {

        showMessage(
            "Unable to save family tree:\n" + e.getMessage()
        );
    }
}

private void loadTree() {

    JFileChooser chooser = new JFileChooser();
    chooser.setDialogTitle("Load Family Tree");

    chooser.setFileFilter(
        new FileNameExtensionFilter(
            "Family Tree Files (*.ftree)", "ftree"
        )
    );

    int choice = chooser.showOpenDialog(this);

    if (choice != JFileChooser.APPROVE_OPTION) {
        return;
    }

    File file = chooser.getSelectedFile();

    try {

        List<String> lines = Files.readAllLines(
            file.toPath(),
            StandardCharsets.UTF_8
        );

        if (lines.isEmpty()
                || !lines.get(0).equals("FAMILY_TREE_BUILDER_V1")) {

            throw new IllegalArgumentException(
                "Invalid family tree file format!"
            );
        }

        List<String[]> pending = new ArrayList<>();
        Set<Integer> ids = new HashSet<>();

        String[] rootRecord = null;

        // Read and validate records.
        for (int i = 1; i < lines.size(); i++) {

            String line = lines.get(i).trim();

            if (line.isEmpty()) continue;

            String[] parts = line.split("\t", -1);

            if (parts.length != 3) {
                throw new IllegalArgumentException(
                    "Invalid data at line " + (i + 1)
                );
            }

            int id = Integer.parseInt(parts[0]);
            String parent = parts[1];

            String name = new String(
                Base64.getDecoder().decode(parts[2]),
                StandardCharsets.UTF_8
            );

            if (name.trim().isEmpty()) {
                throw new IllegalArgumentException(
                    "A member has an empty name."
                );
            }

            if (!ids.add(id)) {
                throw new IllegalArgumentException(
                    "Duplicate member ID: " + id
                );
            }

            String[] record = {
                String.valueOf(id),
                parent,
                name
            };

            if (parent.equals("ROOT")) {

                if (rootRecord != null) {
                    throw new IllegalArgumentException(
                        "Multiple root members found!"
                    );
                }

                rootRecord = record;

            } else {
                pending.add(record);
            }
        }

        if (rootRecord == null) {
            throw new IllegalArgumentException(
                "No root member found!"
            );
        }

        // Build a temporary tree first.
        // The existing tree remains untouched if loading fails.

        FamilyTree temporaryTree = new FamilyTree();

        temporaryTree.createRoot(
            Integer.parseInt(rootRecord[0]),
            rootRecord[2]
        );

        // Add members only after their parents exist.
        while (!pending.isEmpty()) {

            boolean progress = false;

            Iterator<String[]> iterator = pending.iterator();

            while (iterator.hasNext()) {

                String[] record = iterator.next();

                int id = Integer.parseInt(record[0]);
                int parentId = Integer.parseInt(record[1]);

                if (temporaryTree.searchById(parentId) != null) {

                    temporaryTree.addMember(
                        parentId,
                        id,
                        record[2]
                    );

                    iterator.remove();
                    progress = true;
                }
            }

            if (!progress) {
                throw new IllegalArgumentException(
                    "Invalid family relationships. "
                    + "A parent is missing or a cycle exists."
                );
            }
        }

        // Confirm before replacing current tree.
        if (!tree.isEmpty()) {

            int replace = JOptionPane.showConfirmDialog(
                this,
                "Loading will replace your current family tree.\n"
                + "Do you want to continue?",
                "Replace Existing Tree",
                JOptionPane.YES_NO_OPTION
            );

            if (replace != JOptionPane.YES_OPTION) {
                return;
            }
        }

        // Copy the validated temporary tree into the main tree.
        FamilyMember loadedRoot = temporaryTree.getRoot();

        tree.clear();

        tree.createRoot(
            loadedRoot.getMemberId(),
            loadedRoot.getName()
        );

        for (FamilyMember member : temporaryTree.getAllMembers()) {

            if (member.getParent() != null) {

                tree.addMember(
                    member.getParent().getMemberId(),
                    member.getMemberId(),
                    member.getName()
                );
            }
        }

        selectMember(tree.getRoot());

        refreshDashboard();

        treePanel.fitToScreen();

        showMessage(
            "FAMILY TREE LOADED SUCCESSFULLY!\n\n"
            + "File: " + file.getName()
            + "\nTotal members: " + tree.getMemberCount()
        );

        statusLabel.setText("● Family tree loaded");

    } catch (Exception e) {

        showMessage(
            "Unable to load family tree:\n"
            + e.getMessage()
        );
    }
}


    // ================= MAIN =================

    public static void main(String[] args) {

        try {
            UIManager.setLookAndFeel(
                    UIManager.getCrossPlatformLookAndFeelClassName()
            );
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(FamilyTreeApp::new);
    }
}
