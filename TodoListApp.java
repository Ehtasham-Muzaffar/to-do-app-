import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.List;

public class TodoListApp extends JFrame {
    private static final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private static final Color SECONDARY_COLOR = new Color(52, 152, 219);
    private static final Color ACCENT_COLOR = new Color(46, 204, 113);
    private static final Color LIGHT_BG = new Color(236, 240, 241);
    private static final Color DARK_TEXT = new Color(44, 62, 80);
    
    private DefaultListModel<String> todoListModel;
    private JList<String> todoList;
    private JTextArea taskInputArea;
    private DatabaseManager dbManager;
    private TrayIcon trayIcon;
    private JLabel statsLabel;
    private JComboBox<String> categoryFilter;
    private String currentSearchQuery = "";
    private List<String> allTasksCache = new java.util.ArrayList<>();

    public TodoListApp() {
        dbManager = new DatabaseManager();
        
        setTitle("Todo Pro - Professional Task Management");
        setSize(850, 650);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);
        setIconImage(createAppIcon());
        setBackground(LIGHT_BG);
        
        // Initialize system tray
        initSystemTray();
        
        todoListModel = new DefaultListModel<>();
        loadTasksFromDatabase();
        
        todoList = new JList<>(todoListModel);
        todoList.setCellRenderer(new ModernTaskRenderer());
        todoList.setFixedCellHeight(-1);
        todoList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        todoList.setBackground(Color.WHITE);
        
        // Setup layout
        JPanel mainPanel = new JPanel(new BorderLayout(0, 0));
        mainPanel.setBackground(LIGHT_BG);
        
        mainPanel.add(createSidebar(), BorderLayout.WEST);
        mainPanel.add(createCenterPanel(), BorderLayout.CENTER);
        
        add(mainPanel);
        
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (SystemTray.isSupported()) {
                    setVisible(false);
                } else {
                    exitApp();
                }
            }
        });
    }
    
    private JPanel createCenterPanel() {
        JPanel center = new JPanel(new BorderLayout(0, 0));
        center.setBackground(LIGHT_BG);
        
        // Top header
        center.add(createHeaderPanel(), BorderLayout.NORTH);
        
        // Task list
        JScrollPane scrollPane = new JScrollPane(todoList);
        scrollPane.setBackground(Color.WHITE);
        scrollPane.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(189, 195, 199)));
        center.add(scrollPane, BorderLayout.CENTER);
        
        // Bottom input panel
        center.add(createInputPanel(), BorderLayout.SOUTH);
        
        return center;
    }
    
    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY_COLOR);
        header.setBorder(new EmptyBorder(15, 20, 15, 20));
        
        JLabel titleLabel = new JLabel("Todo Pro");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        header.add(titleLabel, BorderLayout.WEST);
        
        statsLabel = new JLabel("Tasks: 0");
        statsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statsLabel.setForeground(new Color(200, 220, 240));
        header.add(statsLabel, BorderLayout.EAST);
        
        return header;
    }
    
    private JPanel createInputPanel() {
        JPanel input = new JPanel(new BorderLayout(10, 10));
        input.setBackground(Color.WHITE);
        input.setBorder(new EmptyBorder(15, 20, 15, 20));
        
        JPanel textPanel = new JPanel(new BorderLayout());
        taskInputArea = new JTextArea(3, 0);
        taskInputArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        taskInputArea.setLineWrap(true);
        taskInputArea.setWrapStyleWord(true);
        taskInputArea.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 1));
        
        JScrollPane scrollPane = new JScrollPane(taskInputArea);
        scrollPane.setBorder(null);
        textPanel.add(scrollPane, BorderLayout.CENTER);
        input.add(textPanel, BorderLayout.CENTER);
        
        JPanel btnPanel = new JPanel(new GridLayout(1, 3, 8, 0));
        btnPanel.setOpaque(false);
        
        JButton addBtn = createStyledButton("Add Task", ACCENT_COLOR);
        addBtn.addActionListener(e -> addTask());
        btnPanel.add(addBtn);
        
        JButton toggleBtn = createStyledButton("Toggle Done", SECONDARY_COLOR);
        toggleBtn.addActionListener(e -> toggleTask());
        btnPanel.add(toggleBtn);
        
        JButton deleteBtn = createStyledButton("Delete", new Color(231, 76, 60));
        deleteBtn.addActionListener(e -> deleteTask());
        btnPanel.add(deleteBtn);
        
        input.add(btnPanel, BorderLayout.EAST);
        
        return input;
    }
    
    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(200, 0));
        sidebar.setBackground(PRIMARY_COLOR);
        sidebar.setBorder(new EmptyBorder(20, 15, 20, 15));
        
        // Logo section
        JLabel logoLabel = new JLabel("✓");
        logoLabel.setFont(new Font("Arial", Font.BOLD, 40));
        logoLabel.setForeground(ACCENT_COLOR);
        logoLabel.setAlignmentX(CENTER_ALIGNMENT);
        sidebar.add(logoLabel);
        sidebar.add(Box.createVerticalStrut(20));
        
        // Section title
        JLabel sectionTitle = new JLabel("Navigation");
        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        sectionTitle.setForeground(new Color(200, 220, 240));
        sidebar.add(sectionTitle);
        sidebar.add(Box.createVerticalStrut(10));
        
        // Category filter
        String[] categories = {"All Tasks", "Active", "Completed"};
        categoryFilter = new JComboBox<>(categories);
        categoryFilter.setMaximumSize(new Dimension(180, 30));
        categoryFilter.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        categoryFilter.setBackground(SECONDARY_COLOR);
        categoryFilter.setForeground(Color.WHITE);
        categoryFilter.addActionListener(e -> refreshTasks());
        sidebar.add(categoryFilter);
        sidebar.add(Box.createVerticalStrut(15));
        
        // Action buttons
        JButton showAllBtn = createSidebarButton("Show All");
        showAllBtn.addActionListener(e -> {
            categoryFilter.setSelectedIndex(0);
            currentSearchQuery = "";
            refreshTasks();
        });
        sidebar.add(showAllBtn);
        sidebar.add(Box.createVerticalStrut(8));
        
        JButton clearBtn = createSidebarButton("Clear All");
        clearBtn.addActionListener(e -> {
            int result = JOptionPane.showConfirmDialog(this, "Delete all tasks?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (result == JOptionPane.YES_OPTION) {
                dbManager.deleteAllTasks();
                refreshTasks();
            }
        });
        sidebar.add(clearBtn);
        sidebar.add(Box.createVerticalStrut(8));
        
        JButton searchBtn = createSidebarButton("Search");
        searchBtn.addActionListener(e -> searchTasks());
        sidebar.add(searchBtn);
        sidebar.add(Box.createVerticalStrut(15));
        
        // Statistics section
        JLabel statsSection = new JLabel("Statistics");
        statsSection.setFont(new Font("Segoe UI", Font.BOLD, 12));
        statsSection.setForeground(new Color(200, 220, 240));
        sidebar.add(statsSection);
        sidebar.add(Box.createVerticalStrut(10));
        
        JLabel totalLabel = new JLabel("Total: " + todoListModel.size());
        totalLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        totalLabel.setForeground(Color.WHITE);
        sidebar.add(totalLabel);
        sidebar.add(Box.createVerticalStrut(20));
        
        sidebar.add(Box.createVerticalGlue());
        
        // Exit button
        JButton exitBtn = createSidebarButton("Exit App");
        exitBtn.setBackground(new Color(231, 76, 60));
        exitBtn.addActionListener(e -> exitApp());
        sidebar.add(exitBtn);
        
        JLabel versionLabel = new JLabel("v2.0.0");
        versionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 9));
        versionLabel.setForeground(new Color(150, 170, 190));
        versionLabel.setAlignmentX(CENTER_ALIGNMENT);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(versionLabel);
        
        return sidebar;
    }
    
    private JButton createStyledButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
    
    private JButton createSidebarButton(String text) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(180, 30));
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        btn.setBackground(SECONDARY_COLOR);
        btn.setForeground(Color.WHITE);
        btn.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
    
    private void initSystemTray() {
        if (!SystemTray.isSupported()) return;
        
        SystemTray tray = SystemTray.getSystemTray();
        PopupMenu popup = new PopupMenu();
        
        MenuItem showItem = new MenuItem("Show");
        showItem.addActionListener(e -> {
            setVisible(true);
            setState(JFrame.NORMAL);
        });
        popup.add(showItem);
        
        MenuItem exitItem = new MenuItem("Exit");
        exitItem.addActionListener(e -> exitApp());
        popup.add(exitItem);
        
        trayIcon = new TrayIcon(createAppIcon(), "Todo Pro", popup);
        trayIcon.setImageAutoSize(true);
        trayIcon.addActionListener(e -> {
            setVisible(true);
            setState(JFrame.NORMAL);
        });
        
        try {
            tray.add(trayIcon);
        } catch (AWTException e) {
            e.printStackTrace();
        }
    }
    
    private Image createAppIcon() {
        BufferedImage image = new java.awt.image.BufferedImage(64, 64, java.awt.image.BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setColor(PRIMARY_COLOR);
        g.fillRect(0, 0, 64, 64);
        g.setColor(ACCENT_COLOR);
        g.setFont(new Font("Arial", Font.BOLD, 40));
        g.drawString("✓", 12, 50);
        g.dispose();
        return image;
    }
    
    private void addTask() {
        String task = taskInputArea.getText().trim();
        if (!task.isEmpty()) {
            dbManager.addTask(task);
            taskInputArea.setText("");
            refreshTasks();
        }
    }
    
    private void deleteTask() {
        int idx = todoList.getSelectedIndex();
        if (idx != -1) {
            dbManager.deleteTask(todoListModel.get(idx));
            refreshTasks();
        }
    }
    
    private void toggleTask() {
        int idx = todoList.getSelectedIndex();
        if (idx != -1) {
            dbManager.toggleTaskCompletion(todoListModel.get(idx));
            refreshTasks();
        }
    }
    
    private void searchTasks() {
        String query = JOptionPane.showInputDialog(this, "Search tasks:", currentSearchQuery);
        if (query != null) {
            currentSearchQuery = query;
            applyFilters();
        }
    }
    
    private void loadTasksFromDatabase() {
        allTasksCache = dbManager.getAllTasks();
        applyFilters();
    }
    
    private void applyFilters() {
        todoListModel.clear();
        String selectedCategory = categoryFilter != null ? (String) categoryFilter.getSelectedItem() : "All Tasks";
        
        for (String task : allTasksCache) {
            boolean completed = task.startsWith("[✓]");
            
            if ("Active".equals(selectedCategory) && completed) continue;
            if ("Completed".equals(selectedCategory) && !completed) continue;
            
            String taskText = task.replaceAll("^\\[.\\] ", "").toLowerCase();
            if (!currentSearchQuery.isEmpty() && !taskText.contains(currentSearchQuery.toLowerCase())) {
                continue;
            }
            
            todoListModel.addElement(task);
        }
        updateStats();
    }
    
    private void refreshTasks() {
        loadTasksFromDatabase();
    }
    
    private void updateStats() {
        if (statsLabel != null) {
            statsLabel.setText("Tasks: " + todoListModel.size());
        }
    }
    
    private void exitApp() {
        dbManager.close();
        System.exit(0);
    }

    private class ModernTaskRenderer extends JPanel implements ListCellRenderer<String> {
        private final JLabel taskLabel;
        private final JLabel timeLabel;

        ModernTaskRenderer() {
            setLayout(new BorderLayout(10, 5));
            setBorder(new EmptyBorder(12, 15, 12, 15));
            
            taskLabel = new JLabel();
            taskLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            add(taskLabel, BorderLayout.CENTER);
            
            timeLabel = new JLabel();
            timeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            timeLabel.setForeground(new Color(127, 140, 141));
            add(timeLabel, BorderLayout.EAST);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends String> list, String value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            boolean completed = value.startsWith("[✓]");
            String displayText = value.replaceAll("^\\[.\\] ", "");
            
            taskLabel.setText(displayText);
            if (completed) {
                taskLabel.setForeground(new Color(149, 165, 166));
                taskLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
            } else {
                taskLabel.setForeground(DARK_TEXT);
                taskLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            }
            
            timeLabel.setText(index + 1 + "/" + list.getModel().getSize());
            
            if (isSelected) {
                setBackground(SECONDARY_COLOR);
                taskLabel.setForeground(Color.WHITE);
                timeLabel.setForeground(new Color(200, 220, 240));
            } else {
                setBackground(index % 2 == 0 ? Color.WHITE : new Color(245, 247, 250));
                if (!completed) taskLabel.setForeground(DARK_TEXT);
            }
            
            setOpaque(true);
            return this;
        }
    }
}

