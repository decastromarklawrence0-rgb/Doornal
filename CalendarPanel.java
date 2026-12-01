
package com.mycompany.doornal;

import javax.swing.*;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.io.IOException;
import java.nio.file.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

public class CalendarPanel extends JPanel {

    private YearMonth currentMonth;
    private LocalDate selectedDate;

    private JLabel monthLabel;
    private JPanel datesPanel;

    private JLabel totalEntriesLabel;
    private JLabel mostFrequentLabel;
    private JLabel daysTrackedLabel;
    private JLabel streakLabel;

    private JPanel weeklyChartPanel;
    private JPanel recentEntriesPanel;
    private JLabel quoteLabel;

    private MoodDistributionPanel moodDistributionPanel;
    private JLabel previewDateLabel;
    private JLabel previewMoodLabel;
    private JLabel previewTextLabel;

    private Map<LocalDate, List<String>> moodEntries = new HashMap<>();

    private final Color BLUSH = new Color(0xFC, 0xE1, 0xDD);
    private final Color PEACH = new Color(0xFC, 0xD3, 0xBF);
    private final Color LAVENDER = new Color(0xD2, 0xC5, 0xF0);
    private final Color PERIWINKLE = new Color(0xC0, 0xB4, 0xEF);
    private final Color PURPLE = new Color(0x8E, 0x8A, 0xD9);
    private final Color MAUVE = new Color(0xC1, 0x89, 0xAF);
    private final Color DEEP_PLUM = new Color(0x29, 0x22, 0x3F);
    private final Color WHITE = new Color(255, 252, 252);

    private final Color CYAN = new Color(116, 235, 232);

    private final Color HAPPY_COLOR = new Color(255, 224, 145);
    private final Color SAD_COLOR = new Color(166, 205, 244);
    private final Color TIRED_COLOR = new Color(205, 205, 215);
    private final Color ENVY_COLOR = new Color(174, 218, 180);
    private final Color FEAR_COLOR = new Color(202, 184, 232);
    private final Color ANGRY_COLOR = new Color(244, 174, 177);

    // Six main emotions plus one category for custom emotions.
    private final String[] emotions = {
        "Happy", "Sad", "Tired", "Envy", "Fear", "Angry", "Others"
    };

    public CalendarPanel() {

        currentMonth = YearMonth.now();
        selectedDate = LocalDate.now();

        setLayout(new BorderLayout(14, 14));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        loadMoodEntries();
        createDashboard();
        updateCalendar();
        refreshDashboard();
    }

    private JPanel createDashboard() {

        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setOpaque(false);
        leftPanel.setPreferredSize(new Dimension(205, 0));

        leftPanel.add(createMonthlySummary());
        leftPanel.add(Box.createVerticalStrut(15));
        leftPanel.add(createEmotionLegend());

        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setOpaque(false);
        rightPanel.setPreferredSize(new Dimension(215, 0));

        rightPanel.add(createWeeklyOverview());
        rightPanel.add(Box.createVerticalStrut(15));
        rightPanel.add(createRecentEntries());

        JPanel centerPanel = createCalendarCard();
        JPanel bottomPanel = createReflectionCard();

        add(leftPanel, BorderLayout.WEST);
        add(centerPanel, BorderLayout.CENTER);
        add(rightPanel, BorderLayout.EAST);
        add(bottomPanel, BorderLayout.SOUTH);

        return this;
    }

    private JPanel createMonthlySummary() {

        GlassCard card = new GlassCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(205, 255));
        card.setMaximumSize(new Dimension(205, 255));

        totalEntriesLabel = createBigNumber("0");
        mostFrequentLabel = createInfoLabel("No entries yet");
        daysTrackedLabel = createInfoLabel("0 days");
        streakLabel = createInfoLabel("0 days");

        card.add(createTitle("Monthly Summary"));
        card.add(Box.createVerticalStrut(17));

        card.add(createSmallLabel("TOTAL ENTRIES"));
        card.add(totalEntriesLabel);
        card.add(Box.createVerticalStrut(12));

        card.add(createSmallLabel("MOST FREQUENT MOOD"));
        card.add(mostFrequentLabel);
        card.add(Box.createVerticalStrut(12));

        card.add(createSmallLabel("DAYS TRACKED"));
        card.add(daysTrackedLabel);
        card.add(Box.createVerticalStrut(12));

        card.add(createSmallLabel("CURRENT STREAK"));
        card.add(streakLabel);

        return card;
    }

    private JPanel createEmotionLegend() {

        GlassCard card = new GlassCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(215, 450));
        card.setMaximumSize(new Dimension(215, 450));

        card.add(createTitle("Emotion Legend"));
        card.add(Box.createVerticalStrut(15));

        addLegendItem(card, "Happy", HAPPY_COLOR);
        addLegendItem(card, "Sad", SAD_COLOR);
        addLegendItem(card, "Tired", TIRED_COLOR);
        addLegendItem(card, "Envy", ENVY_COLOR);
        addLegendItem(card, "Fear", FEAR_COLOR);
        addLegendItem(card, "Angry", ANGRY_COLOR);

        card.add(Box.createVerticalStrut(10));
        card.add(createTitle("Mood Distribution"));
        card.add(Box.createVerticalStrut(5));

        moodDistributionPanel = new MoodDistributionPanel();
        moodDistributionPanel.setPreferredSize(new Dimension(100, 80));
        moodDistributionPanel.setMaximumSize(new Dimension(170, 100));
        moodDistributionPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(moodDistributionPanel);

        return card;
    }

    private void addLegendItem(JPanel panel, String name, Color color) {

        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 9, 4));
        item.setOpaque(false);
        item.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel dot = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );
                g2.setColor(color);
                g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
                g2.setColor(new Color(255, 255, 255, 220));
                g2.drawOval(0, 0, getWidth() - 1, getHeight() - 1);
                g2.dispose();
            }
        };

        dot.setOpaque(false);
        dot.setPreferredSize(new Dimension(14, 14));

        JLabel label = new JLabel(name);
        label.setFont(new Font("Arial", Font.PLAIN, 13));
        label.setForeground(DEEP_PLUM);

        item.add(dot);
        item.add(label);
        panel.add(item);
    }

    private JPanel createWeeklyOverview() {

        GlassCard card = new GlassCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(215, 285));
        card.setMaximumSize(new Dimension(215, 285));

        card.add(createTitle("Weekly Overview"));
        card.add(Box.createVerticalStrut(5));
        card.add(createSmallLabel("THIS WEEK"));
        card.add(Box.createVerticalStrut(15));

        weeklyChartPanel = new JPanel();
        weeklyChartPanel.setLayout(new BoxLayout(weeklyChartPanel, BoxLayout.Y_AXIS));
        weeklyChartPanel.setOpaque(false);

        card.add(weeklyChartPanel);

        return card;
    }

    private JPanel createRecentEntries() {

        GlassCard card = new GlassCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(215, 220));
        card.setMaximumSize(new Dimension(215, 220));

        card.add(createTitle("Recent Entries"));
        card.add(Box.createVerticalStrut(12));

        recentEntriesPanel = new JPanel();
        recentEntriesPanel.setLayout(new BoxLayout(recentEntriesPanel, BoxLayout.Y_AXIS));
        recentEntriesPanel.setOpaque(false);

        card.add(recentEntriesPanel);

        return card;
    }

    private JPanel createCalendarCard() {

        GlassCard card = new GlassCard();
        card.setLayout(new BorderLayout(12, 12));

        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);

        JButton previousButton = new GlassArrowButton("‹");
        JButton nextButton = new GlassArrowButton("›");

        monthLabel = new JLabel("", SwingConstants.CENTER);
        monthLabel.setFont(new Font("Arial", Font.BOLD, 30));
        monthLabel.setForeground(DEEP_PLUM);

        previousButton.addActionListener(e -> {
            currentMonth = currentMonth.minusMonths(1);
            updateCalendar();
            refreshDashboard();
        });

        nextButton.addActionListener(e -> {
            currentMonth = currentMonth.plusMonths(1);
            updateCalendar();
            refreshDashboard();
        });

        header.add(previousButton, BorderLayout.WEST);
        header.add(monthLabel, BorderLayout.CENTER);
        header.add(nextButton, BorderLayout.EAST);

        JPanel calendarContent = new JPanel(new BorderLayout(0, 17));
        calendarContent.setOpaque(false);

        JPanel weekdays = new JPanel(new GridLayout(1, 7, 8, 8));
        weekdays.setOpaque(false);

        String[] weekdayNames = {
            "SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT"
        };

        for (String day : weekdayNames) {
            JLabel label = new JLabel(day, SwingConstants.CENTER);
            label.setFont(new Font("Arial", Font.BOLD, 12));
            label.setForeground(MAUVE);
            weekdays.add(label);
        }

        datesPanel = new JPanel(new GridLayout(6, 7, 9, 9));
        datesPanel.setOpaque(false);

        calendarContent.add(weekdays, BorderLayout.NORTH);
        calendarContent.add(datesPanel, BorderLayout.CENTER);

        card.add(header, BorderLayout.NORTH);
        card.add(calendarContent, BorderLayout.CENTER);
        card.add(createSelectedDatePreview(), BorderLayout.SOUTH);

        return card;
    }

    private JPanel createSelectedDatePreview() {

        JPanel preview = new JPanel(new BorderLayout(10, 3));
        preview.setOpaque(false);

        preview.setBorder(
                BorderFactory.createCompoundBorder(
                        new MatteBorder(1, 0, 0, 0,
                                new Color(255, 255, 255, 190)),
                        BorderFactory.createEmptyBorder(9, 5, 2, 5)
                )
        );

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

        previewDateLabel = new JLabel("Selected Date");
        previewDateLabel.setFont(new Font("Arial", Font.BOLD, 13));
        previewDateLabel.setForeground(DEEP_PLUM);

        previewMoodLabel = new JLabel("No mood selected");
        previewMoodLabel.setFont(new Font("Arial", Font.BOLD, 11));
        previewMoodLabel.setForeground(PURPLE);

        previewTextLabel = new JLabel(
                "Select a date to preview your journal."
        );
        previewTextLabel.setFont(new Font("Arial", Font.ITALIC, 11));
        previewTextLabel.setForeground(new Color(91, 76, 112));

        left.add(previewDateLabel);
        left.add(Box.createVerticalStrut(3));
        left.add(previewMoodLabel);

        preview.add(left, BorderLayout.WEST);
        preview.add(previewTextLabel, BorderLayout.CENTER);

        return preview;
    }

    private void updateSelectedDatePreview() {

        if (selectedDate == null || previewDateLabel == null
                || previewMoodLabel == null || previewTextLabel == null) {
            return;
        }

        previewDateLabel.setText(
                selectedDate.format(
                        DateTimeFormatter.ofPattern("MMMM dd, yyyy")
                )
        );

        List<String> selected = moodEntries.get(selectedDate);

        if (selected == null || selected.isEmpty()) {
            previewMoodLabel.setText("No mood selected");
            previewMoodLabel.setForeground(PURPLE);
        } else {
            previewMoodLabel.setText("Moods: " + String.join(", ", selected));
            previewMoodLabel.setForeground(
                    blendEmotionColors(selected).darker()
            );
        }

        String username = CurrentUser.username;

        if (username == null || username.trim().isEmpty()) {
            previewTextLabel.setText("No journal preview available.");
            return;
        }

        Path journalFile = Path.of(
                System.getProperty("user.home"),
                "Doornal",
                username,
                "Journals",
                selectedDate + ".txt"
        );

        try {
            if (Files.exists(journalFile)) {
                String content = Files.readString(journalFile).trim();
                content = content.replaceAll("\\s+", " ");

                if (content.isEmpty()) {
                    previewTextLabel.setText("Your journal is currently empty.");
                } else {
                    if (content.length() > 100) {
                        content = content.substring(0, 97) + "...";
                    }
                    previewTextLabel.setText(content);
                }
            } else {
                previewTextLabel.setText("No journal entry for this date yet.");
            }
        } catch (IOException e) {
            previewTextLabel.setText("Unable to load journal preview.");
        }
    }

    private JPanel createReflectionCard() {

        GlassCard card = new GlassCard();
        card.setLayout(new BorderLayout(12, 0));
        card.setPreferredSize(new Dimension(0, 75));

        JLabel icon = new JLabel("✦");
        icon.setFont(new Font("Arial", Font.BOLD, 25));
        icon.setForeground(PURPLE);

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);

        JLabel title = new JLabel("A LITTLE REMINDER");
        title.setFont(new Font("Arial", Font.BOLD, 11));
        title.setForeground(MAUVE);

        quoteLabel = new JLabel();
        quoteLabel.setFont(new Font("Arial", Font.ITALIC, 14));
        quoteLabel.setForeground(DEEP_PLUM);

        textPanel.add(title);
        textPanel.add(Box.createVerticalStrut(5));
        textPanel.add(quoteLabel);

        card.add(icon, BorderLayout.WEST);
        card.add(textPanel, BorderLayout.CENTER);

        return card;
    }

    // =========================================
    // MULTIPLE EMOTION DATA
    // =========================================

    private List<String> parseEmotions(String saved) {

        LinkedHashSet<String> result = new LinkedHashSet<>();

        if (saved == null || saved.trim().isEmpty()) {
            return new ArrayList<>();
        }

        for (String value : saved.split("\\|")) {
            String emotion = value.trim();

            if (!emotion.isEmpty()) {
                boolean duplicate = false;

                for (String existing : result) {
                    if (existing.equalsIgnoreCase(emotion)) {
                        duplicate = true;
                        break;
                    }
                }

                if (!duplicate) {
                    result.add(emotion);
                }
            }
        }

        return new ArrayList<>(result);
    }

    private void loadMoodEntries() {

        moodEntries.clear();

        String username = CurrentUser.username;

        if (username == null || username.trim().isEmpty()) {
            return;
        }

        Path folder = Path.of(
                System.getProperty("user.home"),
                "Doornal",
                username,
                "Journals"
        );

        if (!Files.exists(folder)) {
            return;
        }

        try (DirectoryStream<Path> stream =
                     Files.newDirectoryStream(folder, "*.emotion")) {

            for (Path file : stream) {
                String filename = file.getFileName().toString();
                String dateText = filename.substring(
                        0, filename.length() - ".emotion".length()
                );

                try {
                    LocalDate date = LocalDate.parse(dateText);
                    List<String> saved = parseEmotions(Files.readString(file));

                    if (!saved.isEmpty()) {
                        moodEntries.put(date, saved);
                    }
                } catch (Exception ignored) {
                    // Ignore invalid dates or unreadable emotion files.
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Convert every non-main/custom emotion into the Others category.
    private String getStatisticsCategory(String emotion) {

        if (emotion == null || emotion.trim().isEmpty()) {
            return "Others";
        }

        for (String mainEmotion : emotions) {
            if (!mainEmotion.equals("Others")
                    && mainEmotion.equalsIgnoreCase(emotion.trim())) {
                return mainEmotion;
            }
        }

        return "Others";
    }

    public void refreshDashboard() {

        loadMoodEntries();

        int totalEntries = 0;
        int daysTracked = 0;

        Map<String, Integer> counts = createEmptyCounts();

        for (Map.Entry<LocalDate, List<String>> entry : moodEntries.entrySet()) {

            if (YearMonth.from(entry.getKey()).equals(currentMonth)) {

                List<String> selected = entry.getValue();

                if (selected != null && !selected.isEmpty()) {
                    totalEntries++;
                    daysTracked++;

                    for (String emotion : selected) {
                        String category = getStatisticsCategory(emotion);
                        counts.put(
                                category,
                                counts.getOrDefault(category, 0) + 1
                        );
                    }
                }
            }
        }

        String mostFrequent = "No entries yet";
        int highest = 0;

        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            if (entry.getValue() > highest) {
                highest = entry.getValue();
                mostFrequent = entry.getKey();
            }
        }

        totalEntriesLabel.setText(String.valueOf(totalEntries));
        mostFrequentLabel.setText(mostFrequent);
        daysTrackedLabel.setText(daysTracked + " days");

        updateStreak();

        if (moodDistributionPanel != null) {
            moodDistributionPanel.setCounts(counts, sumCounts(counts));
        }

        updateWeeklyChart();
        updateRecentEntries();
        updateReflection();
        updateSelectedDatePreview();

        revalidate();
        repaint();
    }

    private Map<String, Integer> createEmptyCounts() {

        Map<String, Integer> counts = new LinkedHashMap<>();

        for (String emotion : emotions) {
            counts.put(emotion, 0);
        }

        return counts;
    }

    private int sumCounts(Map<String, Integer> counts) {

        int total = 0;

        for (int value : counts.values()) {
            total += value;
        }

        return total;
    }

    private void updateStreak() {

        if (streakLabel == null) {
            return;
        }

        int streak = calculateCurrentStreak();

        streakLabel.setText(
                streak + (streak == 1 ? " day" : " days")
        );
    }

    private int calculateCurrentStreak() {

        LocalDate date = LocalDate.now();

        if (!moodEntries.containsKey(date)) {
            date = date.minusDays(1);
        }

        int streak = 0;

        while (moodEntries.containsKey(date)) {
            streak++;
            date = date.minusDays(1);
        }

        return streak;
    }

    // =========================================
    // WEEKLY OVERVIEW
    // =========================================

    private void updateWeeklyChart() {

        weeklyChartPanel.removeAll();

        LocalDate monday = LocalDate.now().with(DayOfWeek.MONDAY);

        Map<String, Integer> counts = createEmptyCounts();

        for (int i = 0; i < 7; i++) {
            LocalDate date = monday.plusDays(i);
            List<String> selected = moodEntries.get(date);

            if (selected != null) {
                for (String emotion : selected) {
                    String category = getStatisticsCategory(emotion);
                    counts.put(
                            category,
                            counts.getOrDefault(category, 0) + 1
                    );
                }
            }
        }

        int maxCount = 0;

        for (int count : counts.values()) {
            maxCount = Math.max(maxCount, count);
        }

        final int chartMaxCount = maxCount;

        for (Map.Entry<String, Integer> entry : counts.entrySet()) {

            String emotion = entry.getKey();
            int count = entry.getValue();

            JPanel row = new JPanel(new BorderLayout(7, 0));
            row.setOpaque(false);
            row.setMaximumSize(new Dimension(190, 28));

            JLabel name = new JLabel(emotion);
            name.setFont(new Font("Arial", Font.PLAIN, 11));
            name.setForeground(DEEP_PLUM);

            JLabel number = new JLabel(String.valueOf(count));
            number.setFont(new Font("Arial", Font.BOLD, 11));
            number.setForeground(DEEP_PLUM);

            JPanel bar = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {

                    Graphics2D g2 = (Graphics2D) g.create();

                    g2.setRenderingHint(
                            RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON
                    );

                    int width = getWidth();
                    int height = getHeight();

                    g2.setColor(new Color(225, 218, 240, 180));
                    g2.fillRoundRect(0, 0, width, height, 12, 12);

                    if (count > 0 && chartMaxCount > 0) {

                        int fillWidth = Math.max(
                                5,
                                (int) (width * count / (double) chartMaxCount)
                        );

                        Color emotionColor = getEmotionColor(emotion);

                        g2.setPaint(new GradientPaint(
                                0, 0,
                                emotionColor.brighter(),
                                fillWidth, height,
                                emotionColor
                        ));

                        g2.fillRoundRect(
                                0, 0, fillWidth, height, 12, 12
                        );
                    }

                    g2.dispose();
                }
            };

            bar.setOpaque(false);
            bar.setPreferredSize(new Dimension(65, 9));

            JPanel middle = new JPanel(new BorderLayout());
            middle.setOpaque(false);
            middle.add(bar, BorderLayout.CENTER);

            row.add(name, BorderLayout.WEST);
            row.add(middle, BorderLayout.CENTER);
            row.add(number, BorderLayout.EAST);

            weeklyChartPanel.add(row);
            weeklyChartPanel.add(Box.createVerticalStrut(7));
        }

        weeklyChartPanel.revalidate();
        weeklyChartPanel.repaint();
    }

    // =========================================
    // RECENT JOURNAL ENTRIES
    // =========================================

    private void updateRecentEntries() {

        recentEntriesPanel.removeAll();

        List<LocalDate> dates = new ArrayList<>(moodEntries.keySet());
        dates.sort(Comparator.reverseOrder());

        int shown = 0;

        for (LocalDate date : dates) {

            if (shown >= 3) {
                break;
            }

            List<String> selected = moodEntries.get(date);
            String display = String.join(", ", selected);

            JButton entryButton = new GlassEntryButton(
                    date.format(DateTimeFormatter.ofPattern("MMM d")),
                    display,
                    blendEmotionColors(selected)
            );

            entryButton.addActionListener(e -> openJournal(date));
            entryButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
            entryButton.setAlignmentX(Component.LEFT_ALIGNMENT);

            recentEntriesPanel.add(entryButton);
            recentEntriesPanel.add(Box.createVerticalStrut(8));

            shown++;
        }

        if (shown == 0) {
            JLabel empty = new JLabel("No journal entries yet.");
            empty.setFont(new Font("Arial", Font.ITALIC, 11));
            empty.setForeground(MAUVE);
            recentEntriesPanel.add(empty);
        }

        recentEntriesPanel.revalidate();
        recentEntriesPanel.repaint();
    }

    private void updateReflection() {

        String[] quotes = {
            "Every day is a new page in your story.",
            "It's okay to feel more than one emotion.",
            "Small steps are still progress.",
            "Give yourself time to grow.",
            "Your feelings deserve to be heard.",
            "You are allowed to have a slow day.",
            "Every feeling is part of your journey."
        };

        int index = LocalDate.now().getDayOfYear() % quotes.length;
        quoteLabel.setText("\"" + quotes[index] + "\"");
    }

    private void openJournal(LocalDate date) {

        selectedDate = date;
        updateCalendar();
        updateSelectedDatePreview();

        JournalEditor editor = new JournalEditor(date);

        editor.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                loadMoodEntries();
                updateCalendar();
                refreshDashboard();
            }
        });

        editor.setVisible(true);
    }

    // =========================================
    // UPDATE CALENDAR
    // =========================================

    private void updateCalendar() {

        datesPanel.removeAll();

        monthLabel.setText(
                currentMonth.getMonth().getDisplayName(
                        java.time.format.TextStyle.FULL,
                        Locale.ENGLISH
                ) + " " + currentMonth.getYear()
        );

        LocalDate firstDay = currentMonth.atDay(1);
        int startingDay = firstDay.getDayOfWeek().getValue() % 7;
        int daysInMonth = currentMonth.lengthOfMonth();

        LocalDate today = LocalDate.now();

        for (int i = 0; i < startingDay; i++) {
            JPanel empty = new JPanel();
            empty.setOpaque(false);
            datesPanel.add(empty);
        }

        for (int day = 1; day <= daysInMonth; day++) {

            LocalDate date = currentMonth.atDay(day);
            RoundedDateButton button = new RoundedDateButton(String.valueOf(day));

            List<String> selected = moodEntries.get(date);

            Color dateColor = selected == null || selected.isEmpty()
                    ? new Color(255, 255, 255, 175)
                    : blendEmotionColors(selected);

            button.setBackground(dateColor);
            button.setHasMood(selected != null && !selected.isEmpty());
            button.setToday(date.equals(today));
            button.setSelectedDate(date.equals(selectedDate));

            button.setToolTipText(
                    selected == null || selected.isEmpty()
                    ? date.toString()
                    : date + " • " + String.join(", ", selected)
            );

            button.addActionListener(e -> openJournal(date));
            datesPanel.add(button);
        }

        while (datesPanel.getComponentCount() < 42) {
            JPanel empty = new JPanel();
            empty.setOpaque(false);
            datesPanel.add(empty);
        }

        datesPanel.revalidate();
        datesPanel.repaint();
    }

    // =========================================
    // EMOTION COLOR LOOKUP AND COLOR BLENDING
    // =========================================

    private Color getEmotionColor(String emotion) {

        if (emotion == null) {
            return new Color(255, 255, 255, 175);
        }

        switch (emotion.toLowerCase(Locale.ROOT)) {
            case "happy":
                return HAPPY_COLOR;
            case "sad":
                return SAD_COLOR;
            case "tired":
                return TIRED_COLOR;
            case "envy":
                return ENVY_COLOR;
            case "fear":
                return FEAR_COLOR;
            case "angry":
                return ANGRY_COLOR;
            case "others":
                return MAUVE;
            default:
                // Custom emotion names use the Others color.
                return MAUVE;
        }
    }

    private Color blendEmotionColors(List<String> selectedEmotions) {

        if (selectedEmotions == null || selectedEmotions.isEmpty()) {
            return new Color(255, 255, 255, 175);
        }

        int red = 0;
        int green = 0;
        int blue = 0;
        int validColors = 0;

        for (String emotion : selectedEmotions) {

            Color color = getEmotionColor(emotion);

            red += color.getRed();
            green += color.getGreen();
            blue += color.getBlue();

            validColors++;
        }

        if (validColors == 0) {
            return new Color(255, 255, 255, 175);
        }

        return new Color(
                red / validColors,
                green / validColors,
                blue / validColors
        );
    }

    private JLabel createTitle(String text) {

        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 16));
        label.setForeground(DEEP_PLUM);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        return label;
    }

    private JLabel createSmallLabel(String text) {

        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 9));
        label.setForeground(MAUVE);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        return label;
    }

    private JLabel createBigNumber(String text) {

        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 30));
        label.setForeground(PURPLE);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        return label;
    }

    private JLabel createInfoLabel(String text) {

        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 14));
        label.setForeground(DEEP_PLUM);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        return label;
    }

    // =========================================
    // MOOD DISTRIBUTION DONUT CHART
    // =========================================

    private class MoodDistributionPanel extends JPanel {

        private Map<String, Integer> counts = new LinkedHashMap<>();
        private int total = 0;

        public MoodDistributionPanel() {
            setOpaque(false);
        }

        public void setCounts(Map<String, Integer> newCounts, int newTotal) {
            counts = new LinkedHashMap<>(newCounts);
            total = newTotal;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            int size = Math.min(getHeight() - 8, getWidth() - 35);

            if (size <= 0) {
                g2.dispose();
                return;
            }

            int x = (getWidth() - size) / 2;
            int y = (getHeight() - size) / 2;

            double startAngle = 90;

            if (total == 0) {
                g2.setColor(new Color(225, 218, 240, 210));
                g2.fill(new Ellipse2D.Double(x, y, size, size));
            } else {
                for (Map.Entry<String, Integer> entry : counts.entrySet()) {

                    int count = entry.getValue();

                    if (count <= 0) {
                        continue;
                    }

                    double extent = count / (double) total * 360.0;

                    g2.setColor(getEmotionColor(entry.getKey()));
                    g2.fill(new Arc2D.Double(
                            x, y, size, size,
                            startAngle, -extent, Arc2D.PIE
                    ));

                    startAngle -= extent;
                }
            }

            int holeSize = (int) (size * 0.57);
            int holeX = x + (size - holeSize) / 2;
            int holeY = y + (size - holeSize) / 2;

            g2.setColor(new Color(255, 252, 252, 245));
            g2.fillOval(holeX, holeY, holeSize, holeSize);

            String totalText = String.valueOf(total);
            g2.setFont(new Font("Arial", Font.BOLD, 18));
            g2.setColor(DEEP_PLUM);

            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(
                    totalText,
                    getWidth() / 2 - fm.stringWidth(totalText) / 2,
                    getHeight() / 2 + 2
            );

            g2.setFont(new Font("Arial", Font.PLAIN, 9));
            g2.setColor(MAUVE);

            String subtitle = "moods";
            fm = g2.getFontMetrics();

            g2.drawString(
                    subtitle,
                    getWidth() / 2 - fm.stringWidth(subtitle) / 2,
                    getHeight() / 2 + 16
            );

            g2.dispose();
        }
    }

    // =========================================
    // GLASS CARD
    // =========================================

    private class GlassCard extends JPanel {

        public GlassCard() {
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(17, 15, 17, 15));
        }

        @Override
        protected void paintComponent(Graphics g) {

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            int width = getWidth();
            int height = getHeight();

            g2.setColor(new Color(55, 42, 86, 35));
            g2.fillRoundRect(3, 6, width - 7, height - 9, 30, 30);

            GradientPaint glass = new GradientPaint(
                    0, 0,
                    new Color(255, 255, 255, 205),
                    width, height,
                    new Color(230, 220, 246, 155)
            );

            g2.setPaint(glass);
            g2.fillRoundRect(0, 0, width - 6, height - 8, 29, 29);

            GradientPaint highlight = new GradientPaint(
                    0, 0,
                    new Color(255, 255, 255, 115),
                    0, height / 2,
                    new Color(255, 255, 255, 0)
            );

            g2.setPaint(highlight);
            g2.fillRoundRect(3, 3, width - 12, height / 2, 25, 25);

            g2.setColor(new Color(255, 255, 255, 220));
            g2.setStroke(new BasicStroke(1.7f));
            g2.drawRoundRect(1, 1, width - 8, height - 10, 29, 29);

            g2.setColor(new Color(194, 176, 239, 100));
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(4, 4, width - 14, height - 16, 25, 25);

            g2.dispose();
            super.paintComponent(g);
        }
    }

    // =========================================
    // GLASS ARROW BUTTON
    // =========================================

    private class GlassArrowButton extends JButton {

        private boolean hovering = false;
        private boolean pressed = false;

        public GlassArrowButton(String text) {

            super(text);

            setFont(new Font("Arial", Font.BOLD, 32));
            setForeground(PURPLE);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(49, 45));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovering = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovering = false;
                    pressed = false;
                    repaint();
                }

                @Override
                public void mousePressed(MouseEvent e) {
                    pressed = true;
                    repaint();
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    pressed = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            int w = getWidth();
            int h = getHeight();
            int inset = pressed ? 3 : 1;

            g2.setColor(new Color(69, 48, 100, 35));
            g2.fillRoundRect(inset + 1, inset + 3, w - 7, h - 7, 22, 22);

            g2.setPaint(new GradientPaint(
                    0, 0,
                    hovering ? new Color(255, 255, 255, 245)
                            : new Color(255, 255, 255, 205),
                    w, h,
                    hovering ? new Color(207, 194, 245, 230)
                            : new Color(229, 219, 247, 180)
            ));

            g2.fillRoundRect(inset, inset, w - 7, h - 8, 22, 22);

            g2.setColor(new Color(255, 255, 255, 220));
            g2.setStroke(new BasicStroke(1.6f));
            g2.drawRoundRect(inset, inset, w - 7, h - 8, 22, 22);

            g2.setFont(getFont());
            g2.setColor(PURPLE);

            FontMetrics fm = g2.getFontMetrics();
            String text = getText();

            int x = (w - fm.stringWidth(text)) / 2;
            int y = (h - fm.getHeight()) / 2 + fm.getAscent() - 2;

            g2.drawString(text, x, y);
            g2.dispose();
        }
    }

    // =========================================
    // GLASS RECENT ENTRY BUTTON
    // =========================================

    private class GlassEntryButton extends JButton {

        private final String dateText;
        private final String emotion;
        private final Color emotionColor;
        private boolean hovering = false;

        public GlassEntryButton(
                String dateText,
                String emotion,
                Color emotionColor) {

            this.dateText = dateText;
            this.emotion = emotion;
            this.emotionColor = emotionColor;

            setText("");
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(180, 48));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovering = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovering = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            int w = getWidth();
            int h = getHeight();

            g2.setColor(new Color(65, 45, 90, 25));
            g2.fillRoundRect(2, 4, w - 5, h - 6, 18, 18);

            g2.setPaint(new GradientPaint(
                    0, 0,
                    new Color(255, 255, 255, 225),
                    w, h,
                    new Color(226, 216, 244, 175)
            ));

            g2.fillRoundRect(0, 0, w - 5, h - 7, 18, 18);

            g2.setColor(emotionColor);
            g2.fillRoundRect(5, 9, 5, h - 25, 8, 8);

            g2.setColor(new Color(255, 255, 255, 220));
            g2.setStroke(new BasicStroke(1.3f));
            g2.drawRoundRect(1, 1, w - 7, h - 9, 18, 18);

            g2.setColor(DEEP_PLUM);
            g2.setFont(new Font("Arial", Font.BOLD, 12));
            g2.drawString(dateText, 17, 20);

            g2.setFont(new Font("Arial", Font.PLAIN, 10));
            g2.setColor(PURPLE);

            String display = emotion.length() > 27
                    ? emotion.substring(0, 24) + "..."
                    : emotion;

            g2.drawString(display, 17, 36);

            if (hovering) {
                g2.setColor(new Color(255, 255, 255, 75));
                g2.fillRoundRect(2, 2, w - 9, h / 2, 16, 16);
            }

            g2.dispose();
        }
    }

    // =========================================
    // ROUNDED GLASS DATE BUTTON
    // =========================================

    private class RoundedDateButton extends JButton {

        private boolean today;
        private boolean selectedDate;
        private boolean hovering = false;
        private boolean pressed = false;
        private boolean hasMood = false;

        private Color moodColor = new Color(255, 255, 255, 180);

        public RoundedDateButton(String text) {

            super(text);

            setFont(new Font("Arial", Font.BOLD, 17));
            setForeground(DEEP_PLUM);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovering = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovering = false;
                    pressed = false;
                    repaint();
                }

                @Override
                public void mousePressed(MouseEvent e) {
                    pressed = true;
                    repaint();
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    pressed = false;
                    repaint();
                }
            });
        }

        @Override
        public void setBackground(Color color) {
            super.setBackground(color);

            if (color != null) {
                moodColor = color;
            }
        }

        public void setToday(boolean value) {
            today = value;
        }

        public void setSelectedDate(boolean value) {
            selectedDate = value;
        }

        public void setHasMood(boolean value) {
            hasMood = value;
        }

        @Override
        protected void paintComponent(Graphics g) {

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            int width = getWidth();
            int height = getHeight();
            int inset = pressed ? 4 : 1;

            if (selectedDate) {
                g2.setColor(new Color(142, 138, 217, 65));
                g2.setStroke(new BasicStroke(6f));
                g2.drawRoundRect(1, 1, width - 5, height - 7, 21, 21);
            }

            g2.setColor(new Color(59, 43, 88, hovering ? 45 : 28));
            g2.fillRoundRect(
                    inset + 2, inset + 5,
                    width - 7, height - 10,
                    20, 20
            );

            if (selectedDate) {
                g2.setPaint(new GradientPaint(
                        0, 0,
                        new Color(173, 127, 255),
                        width, height,
                        new Color(115, 92, 220)
                ));
            } else {
                Color base = moodColor;

                if (hovering) {
                    base = new Color(
                            Math.min(255, base.getRed() + 18),
                            Math.min(255, base.getGreen() + 18),
                            Math.min(255, base.getBlue() + 18),
                            base.getAlpha()
                    );
                }

                g2.setPaint(new GradientPaint(
                        0, 0,
                        new Color(
                                Math.min(255, base.getRed() + 25),
                                Math.min(255, base.getGreen() + 25),
                                Math.min(255, base.getBlue() + 25),
                                235
                        ),
                        width, height,
                        new Color(
                                base.getRed(),
                                base.getGreen(),
                                base.getBlue(),
                                190
                        )
                ));
            }

            g2.fillRoundRect(
                    inset, inset,
                    width - 6, height - 10,
                    20, 20
            );

            g2.setPaint(new GradientPaint(
                    0, 0,
                    new Color(255, 255, 255, 135),
                    0, height / 2,
                    new Color(255, 255, 255, 0)
            ));

            g2.fillRoundRect(
                    inset + 2, inset + 2,
                    width - 10, height / 2,
                    17, 17
            );

            g2.setColor(new Color(255, 255, 255, 225));
            g2.setStroke(new BasicStroke(1.6f));
            g2.drawRoundRect(
                    inset, inset,
                    width - 6, height - 10,
                    20, 20
            );

            if (today && !selectedDate) {
                g2.setColor(CYAN);
                g2.setStroke(new BasicStroke(2.2f));
                g2.drawRoundRect(3, 3, width - 10, height - 14, 17, 17);
            }

            g2.setFont(getFont());
            g2.setColor(selectedDate ? Color.WHITE : DEEP_PLUM);

            FontMetrics fm = g2.getFontMetrics();
            String text = getText();

            int x = (width - fm.stringWidth(text)) / 2;
            int y = (height - fm.getHeight()) / 2 + fm.getAscent() - 3;

            g2.drawString(text, x, y);

            if (today) {
                g2.setColor(selectedDate ? Color.WHITE : PURPLE);
                g2.fillOval(width / 2 - 3, height - 18, 6, 6);
            }

            if (hasMood) {
                g2.setColor(selectedDate ? Color.WHITE : moodColor.darker());
                g2.fillOval(width / 2 - 2, height - 10, 5, 5);
            }

            g2.dispose();
        }
    }

    // =========================================
    // BACKGROUND
    // =========================================

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        int width = getWidth();
        int height = getHeight();

        GradientPaint gradient = new GradientPaint(
                0, 0,
                new Color(255, 239, 237),
                width, height,
                new Color(205, 194, 239)
        );

        g2.setPaint(gradient);
        g2.fillRect(0, 0, width, height);

        g2.setColor(new Color(255, 255, 255, 30));
        g2.fillOval(-100, -100, 350, 350);

        g2.setColor(new Color(174, 157, 231, 25));
        g2.fillOval(width - 300, height - 300, 400, 400);

        g2.dispose();
    }
}
