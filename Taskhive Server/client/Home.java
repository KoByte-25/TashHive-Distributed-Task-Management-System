package client;

import taskhive.Task;
import taskhive.TaskService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.Arrays;

public class Home extends JFrame {

    private JTable taskTable;
    private DefaultTableModel tableModel;
    private JPanel tasksContainer;

    public Home() {
        setTitle("TaskHive - Home");
        setSize(900, 600);   // same medium feel as login
        setMinimumSize(new Dimension(800, 500));
        setResizable(true);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initUI();
        loadTasks();

        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent evt) {
                    adjustGridColumns();
            }
        });

    }

    private void initUI() {
        // Container panel with background color (like Login)
        JPanel container = new JPanel(new BorderLayout(10, 10)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(new Color(30, 30, 60)); // light gray background
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        container.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Top panel (right-aligned)
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 10)); // right alignment, hgap=20, vgap=10
        topPanel.setOpaque(false); // let background show

        // Inner panel to stack username + buttons vertically
        JPanel userPanel = new JPanel();
        userPanel.setLayout(new BoxLayout(userPanel, BoxLayout.Y_AXIS));
        userPanel.setOpaque(false);

        // Username label on top
        JLabel usernameLabel = new JLabel(TaskClientContext.currentUser.username);
        usernameLabel.setFont(new Font("Arial", Font.BOLD, 14));
        usernameLabel.setForeground(Color.WHITE);
        usernameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        userPanel.add(usernameLabel);
        userPanel.add(Box.createVerticalStrut(10)); // spacing

        // Plus icon button
        JButton addTaskBtn = new JButton("+");
        addTaskBtn.setFont(new Font("Arial", Font.BOLD, 20));
        addTaskBtn.setPreferredSize(new Dimension(40, 40));
        addTaskBtn.setFocusPainted(false);
        addTaskBtn.setToolTipText("Create a new task");
        addTaskBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        userPanel.add(addTaskBtn);
        userPanel.add(Box.createVerticalStrut(5));

        // Logout button
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        userPanel.add(logoutBtn);

        // Add userPanel to the topPanel (right-aligned)
        topPanel.add(userPanel);

        // Add top panel to the container
        container.add(topPanel, BorderLayout.NORTH);

        // Center: Scrollable panel for task cards
        tasksContainer = new JPanel();
        tasksContainer.setLayout(new GridLayout(0, 3, 20, 20)); 
        tasksContainer.setOpaque(false);

        JScrollPane scrollPane = new JScrollPane(tasksContainer);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        container.add(scrollPane, BorderLayout.CENTER);              
        
        add(container);        

        addTaskBtn.addActionListener(e -> openCreateTaskDialog());
        logoutBtn.addActionListener(e -> logout());
    }    

    private void adjustGridColumns() {

        int columns;

        // Use card width to calculate columns dynamically
        int cardWidth = 280; // fixed card width
        int containerWidth = tasksContainer.getWidth();

        // Calculate how many columns can fit
        columns = Math.max(1, containerWidth / (cardWidth + 20)); // 20 = horizontal gap

        // Optional: cap max columns (e.g., 6)
        if (columns > 5) columns = 5;

        // Update layout
        tasksContainer.setLayout(new GridLayout(0, columns, 20, 20));
        tasksContainer.revalidate();
        tasksContainer.repaint();

    }

    // Load tasks from TaskService
    private void loadTasks() {
        try {
            tasksContainer.removeAll();

            Task[] tasks = TaskClientContext.taskService
                    .getAllTasks(TaskClientContext.currentUser.id);

            if (tasks.length == 0) {
                JLabel noTaskLabel = new JLabel(
                        "There are no tasks created yet. You can create one using the + button."
                );
                noTaskLabel.setFont(new Font("Arial", Font.PLAIN, 14));
                tasksContainer.add(noTaskLabel);
            } else {

                // Separate pending and completed
                java.util.List<Task> pending = new java.util.ArrayList<>();
                java.util.List<Task> completed = new java.util.ArrayList<>();

                for (Task t : tasks) {
                    if ("completed".equalsIgnoreCase(t.status)) {
                        completed.add(t);
                    } else {
                        pending.add(t);
                    }
                }

                // Pending first
                for (Task t : pending) {
                    addTaskCard(t, false, "Complete");
                }

                // Completed after
                for (Task t : completed) {
                    addTaskCard(t, true, "Completed");
                }
            }

            tasksContainer.revalidate();
            tasksContainer.repaint();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading tasks");
        }
    }


    private void addTaskCard(Task task, boolean isCompleted, String cbName) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout());
        card.setPreferredSize(new Dimension(280, 180));
        card.setMinimumSize(new Dimension(280, 180));
        card.setMaximumSize(new Dimension(280, 180));
        card.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));

        if (isCompleted) {
            card.setBackground(new Color(230, 230, 230)); // grey for completed
        } else {
            card.setBackground(Color.WHITE);
        }

        // ================= TOP PANEL =================
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);

        JLabel titleLabel = new JLabel(
            "<html><br><div style='width:220px'><b>" + task.title + "</b></div></html>"
        );        
        titleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        actionPanel.setOpaque(false);

        // Load icons from classpath (JAR safe)
        ImageIcon editIcon = new ImageIcon(
                Home.class.getResource("/client/icons/pencil.png"));

        ImageIcon deleteIcon = new ImageIcon(
                Home.class.getResource("/client/icons/bin.png"));

        // Optional resize (recommended)
        Image editImg = editIcon.getImage().getScaledInstance(18, 18, Image.SCALE_SMOOTH);
        Image deleteImg = deleteIcon.getImage().getScaledInstance(18, 18, Image.SCALE_SMOOTH);

        JButton editBtn = new JButton(new ImageIcon(editImg));
        JButton deleteBtn = new JButton(new ImageIcon(deleteImg));

        // Make button clean (no ugly borders)
        editBtn.setBorderPainted(false);
        editBtn.setContentAreaFilled(false);
        editBtn.setFocusPainted(false);

        deleteBtn.setBorderPainted(false);
        deleteBtn.setContentAreaFilled(false);
        deleteBtn.setFocusPainted(false);

        editBtn.setFocusPainted(false);
        deleteBtn.setFocusPainted(false);

        actionPanel.add(editBtn);
        actionPanel.add(deleteBtn);

        topPanel.add(titleLabel, BorderLayout.WEST);
        topPanel.add(actionPanel, BorderLayout.EAST);

        // ================= CENTER =================
        JTextArea descArea = new JTextArea(task.description);
        descArea.setWrapStyleWord(true);
        descArea.setLineWrap(true);
        descArea.setEditable(false);
        descArea.setOpaque(false);
        descArea.setFont(new Font("Arial", Font.PLAIN, 12));
        descArea.setBorder(null);

        // ================= BOTTOM =================
        JPanel bottomPanel = new JPanel();
        bottomPanel.setOpaque(false);

        JCheckBox checkBox = new JCheckBox(cbName);
        checkBox.setOpaque(false);
        checkBox.setSelected(isCompleted);

        bottomPanel.add(checkBox);

        // ================= ACTIONS =================

        // Checkbox -> change status
        checkBox.addActionListener(e -> {
            try {
                if (checkBox.isSelected()) {
                    task.status = "completed";
                } else {
                    task.status = "pending";
                }

                TaskClientContext.taskService.updateTask(task);
                loadTasks(); // reload UI

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error updating task");
            }
        });

        // Delete button
        deleteBtn.addActionListener(e -> {
            try {
                TaskClientContext.taskService.deleteTask(task.id);
                loadTasks();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        // Edit button (placeholder)
        editBtn.addActionListener(e -> showEditTaskForm(task));

        // ================= ADD TO CARD =================
        card.add(topPanel, BorderLayout.NORTH);
        card.add(descArea, BorderLayout.CENTER);
        card.add(bottomPanel, BorderLayout.SOUTH);

        tasksContainer.add(card);
    }

    private void openCreateTaskDialog() {

        JDialog dialog = new JDialog(this, "Fill Task Information", true);
        dialog.setSize(400, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Title
        JLabel titleLabel = new JLabel("Task Title");
        JTextField titleField = new JTextField();
        titleField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        // Description
        JLabel descLabel = new JLabel("Description");
        JTextArea descArea = new JTextArea(5, 20);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        JScrollPane descScroll = new JScrollPane(descArea);

        // Priority
        JLabel priorityLabel = new JLabel("Priority");
        String[] priorities = {"Very Important", "Major", "Minor"};
        JComboBox<String> priorityBox = new JComboBox<>(priorities);
        priorityBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        // Create Button
        JButton createBtn = new JButton("Create Task");

        formPanel.add(titleLabel);
        formPanel.add(titleField);
        formPanel.add(Box.createVerticalStrut(10));

        formPanel.add(descLabel);
        formPanel.add(descScroll);
        formPanel.add(Box.createVerticalStrut(10));

        formPanel.add(priorityLabel);
        formPanel.add(priorityBox);
        formPanel.add(Box.createVerticalStrut(20));

        formPanel.add(createBtn);

        dialog.add(formPanel, BorderLayout.CENTER);

        // Create action
        createBtn.addActionListener(ev -> {
            try {

                String title = titleField.getText().trim();
                String description = descArea.getText().trim();

                if (title.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Title cannot be empty.");
                    return;
                }

                int priority;
                switch (priorityBox.getSelectedIndex()) {
                    case 0: priority = 1; break; // Important
                    case 1: priority = 2; break; // Major
                    default: priority = 3; break; // Minor
                }

                Task task = new Task();
                task.id = 0; // auto-generated
                task.title = title;
                task.description = description;
                task.status = "pending";
                task.priority = priority;
                task.assignedUserId = TaskClientContext.currentUser.id;

                TaskClientContext.taskService.createTask(task.title, task.description, task.status, task.assignedUserId, task.priority);

                dialog.dispose();     // close popup
                loadTasks();          // refresh home

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(dialog, "Error creating task.");
            }
        });

        dialog.setVisible(true);
    }

    private void showEditTaskForm(Task task) {

        JDialog editDialog = new JDialog(this, "Edit Task Information", true);
        editDialog.setSize(400, 350);
        editDialog.setLocationRelativeTo(this);
        editDialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Title
        JTextField titleField = new JTextField(task.title, 20);
        formPanel.add(new JLabel("Title:"));
        formPanel.add(titleField);
        formPanel.add(Box.createVerticalStrut(10));

        // Description
        JTextArea descArea = new JTextArea(task.description, 5, 20);
        formPanel.add(new JLabel("Description:"));
        formPanel.add(new JScrollPane(descArea));
        formPanel.add(Box.createVerticalStrut(10));

        // Priority
        JComboBox<String> priorityBox = new JComboBox<>(new String[]{"Important", "Major", "Minor"});
        priorityBox.setSelectedIndex((int)task.priority - 1); // assuming 1=Important, 2=Major, 3=Minor
        formPanel.add(new JLabel("Priority:"));
        formPanel.add(priorityBox);
        formPanel.add(Box.createVerticalStrut(10));

        // Buttons
        JPanel buttonPanel = new JPanel();
        JButton confirmBtn = new JButton("Confirm");
        JButton cancelBtn = new JButton("Cancel");

        buttonPanel.add(confirmBtn);
        buttonPanel.add(cancelBtn);

        editDialog.add(formPanel, BorderLayout.CENTER);
        editDialog.add(buttonPanel, BorderLayout.SOUTH);

        // Confirm action
        confirmBtn.addActionListener(e -> {
            try {
                task.title = titleField.getText();
                task.description = descArea.getText();
                task.priority = priorityBox.getSelectedIndex() + 1; // back to int
                task.status = "pending"; // status goes back to pending after editing
                // status and user_id remain unchanged
                TaskClientContext.taskService.updateTask(task); // call CORBA update
                loadTasks(); // refresh Home page
                editDialog.dispose();
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(editDialog, "Error updating task");
            }
        });

        // Cancel action
        cancelBtn.addActionListener(e -> editDialog.dispose());

        editDialog.setVisible(true);
    }

    private void logout() {
        try {
            // Optional: notify server user logged out
            TaskClientContext.userService.logout((int)TaskClientContext.currentUser.id);

            // Clear current user in client
            TaskClientContext.currentUser = null;

            // Close home window
            this.dispose();

            // Open login page again
            new Login().setVisible(true);

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error logging out");
        }
    }

}
