
package com.mycompany.doornal;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashSet;
import java.util.Set;

public class JournalEditor extends JFrame {

    private JTextArea journalArea;
    private JLabel statusLabel;
    private JButton selectEmotionButton;
    private JPanel selectedEmotionColorsPanel;
    private JPanel entryEmotionNamesPanel;

    private LocalDate journalDate;
    private Path journalFile;
    private Path emotionFile;

    private final Set<String> selectedEmotions = new LinkedHashSet<>();

    private GradientPanel background;
    private GlassPanel headerCard;
    private GlassPanel journalCard;
    private GlassPanel emotionCard;
    private GlassPanel footerCard;

    private final String[] emotions = {
        "Happy", "Sad", "Tired", "Envy", "Fear", "Angry"
    };

    private final String[] emotionImages = {
        "happy.png", "sad.png", "tired.png",
        "envy.png", "fear.png", "angry.png"
    };

    // INDIVIDUAL EMOTION COLORS

    private final Color HAPPY_COLOR = new Color(255, 224, 145);
    private final Color SAD_COLOR = new Color(166, 205, 244);
    private final Color TIRED_COLOR = new Color(205, 205, 215);
    private final Color ENVY_COLOR = new Color(174, 218, 180);
    private final Color FEAR_COLOR = new Color(202, 184, 232);
    private final Color ANGRY_COLOR = new Color(244, 174, 177);
    private final Color OTHERS_COLOR = new Color(193, 137, 175);

    private Color bgStart = new Color(252, 225, 221);
    private Color bgEnd = new Color(192, 180, 239);

    private Color accent = new Color(142, 138, 217);
    private Color accent2 = new Color(193, 137, 175);

    private Color glassTop = new Color(255, 255, 255, 175);
    private Color glassBottom = new Color(255, 255, 255, 85);
    private Color glassBorder = new Color(255, 255, 255, 225);

    private final Color DEEP_PLUM = new Color(41, 34, 63);

    public JournalEditor(LocalDate date) {

        journalDate = date;

        setUndecorated(true);
        setSize(850, 650);
        setMinimumSize(new Dimension(750, 550));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setBackground(new Color(0, 0, 0, 0));

        setShape(new RoundRectangle2D.Double(
                0, 0, getWidth(), getHeight(), 35, 35
        ));

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                setShape(new RoundRectangle2D.Double(
                        0, 0, getWidth(), getHeight(), 35, 35
                ));
            }
        });

        Path journalFolder = Path.of(
                System.getProperty("user.home"),
                "Doornal",
                CurrentUser.username,
                "Journals"
        );

        journalFile = journalFolder.resolve(date + ".txt");
        emotionFile = journalFolder.resolve(date + ".emotion");

        background = new GradientPanel();
        background.setLayout(new BorderLayout(15, 15));
        background.setBorder(BorderFactory.createEmptyBorder(22, 25, 22, 25));

        setContentPane(background);

        // HEADER

        headerCard = new GlassPanel(new BorderLayout());
        headerCard.setBorder(BorderFactory.createEmptyBorder(17, 22, 17, 22));

        JLabel dateLabel = new JLabel(
                date.format(DateTimeFormatter.ofPattern("MMMM dd, yyyy"))
        );

        dateLabel.setFont(new Font("Arial", Font.BOLD, 25));
        dateLabel.setForeground(DEEP_PLUM);

        JLabel subtitle = new JLabel("Your personal space");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 12));
        subtitle.setForeground(DEEP_PLUM);

        JPanel headerText = new JPanel();
        headerText.setOpaque(false);
        headerText.setLayout(new BoxLayout(headerText, BoxLayout.Y_AXIS));

        headerText.add(dateLabel);
        headerText.add(Box.createVerticalStrut(4));
        headerText.add(subtitle);

        headerCard.add(headerText, BorderLayout.WEST);
        background.add(headerCard, BorderLayout.NORTH);

        // MAIN CONTENT

        JPanel content = new JPanel(new BorderLayout(15, 0));
        content.setOpaque(false);

        // JOURNAL CARD

        journalCard = new GlassPanel(new BorderLayout(10, 12));
        journalCard.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel journalTitle = new JLabel("My Journal");
        journalTitle.setFont(new Font("Arial", Font.BOLD, 19));
        journalTitle.setForeground(DEEP_PLUM);

        JLabel journalHint = new JLabel(
                "Write down your thoughts for today..."
        );

        journalHint.setFont(new Font("Arial", Font.PLAIN, 12));
        journalHint.setForeground(new Color(91, 76, 112));

        JPanel writingHeader = new JPanel();
        writingHeader.setOpaque(false);
        writingHeader.setLayout(new BoxLayout(writingHeader, BoxLayout.Y_AXIS));

        writingHeader.add(journalTitle);
        writingHeader.add(Box.createVerticalStrut(5));
        writingHeader.add(journalHint);
        writingHeader.add(Box.createVerticalStrut(10));

        // DISPLAY ALL SELECTED EMOTION NAMES

        entryEmotionNamesPanel = new JPanel(
                new GridLayout(0, 2, 7, 6)
        );

        entryEmotionNamesPanel.setOpaque(false);
        entryEmotionNamesPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        writingHeader.add(entryEmotionNamesPanel);

        journalCard.add(writingHeader, BorderLayout.NORTH);

        journalArea = new JTextArea();
        journalArea.setFont(new Font("Arial", Font.PLAIN, 16));
        journalArea.setForeground(DEEP_PLUM);
        journalArea.setCaretColor(accent);
        journalArea.setLineWrap(true);
        journalArea.setWrapStyleWord(true);
        journalArea.setOpaque(false);
        journalArea.setMargin(new Insets(15, 15, 15, 15));

        JScrollPane scrollPane = new JScrollPane(journalArea);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);

        scrollPane.setBorder(BorderFactory.createLineBorder(
                new Color(255, 255, 255, 180), 1
        ));

        journalCard.add(scrollPane, BorderLayout.CENTER);
        content.add(journalCard, BorderLayout.CENTER);

        // EMOTION CARD

        emotionCard = new GlassPanel(new BorderLayout(10, 15));
        emotionCard.setPreferredSize(new Dimension(205, 0));
        emotionCard.setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));

        JLabel emotionTitle = new JLabel("YOUR MOOD", SwingConstants.CENTER);
        emotionTitle.setFont(new Font("Arial", Font.BOLD, 15));
        emotionTitle.setForeground(DEEP_PLUM);

        JLabel emotionSubtitle = new JLabel(
                "Choose all that apply",
                SwingConstants.CENTER
        );

        emotionSubtitle.setFont(new Font("Arial", Font.PLAIN, 11));
        emotionSubtitle.setForeground(DEEP_PLUM);

        JPanel emotionHeading = new JPanel();
        emotionHeading.setOpaque(false);
        emotionHeading.setLayout(new BoxLayout(emotionHeading, BoxLayout.Y_AXIS));

        emotionTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        emotionSubtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        emotionHeading.add(emotionTitle);
        emotionHeading.add(Box.createVerticalStrut(5));
        emotionHeading.add(emotionSubtitle);

        emotionCard.add(emotionHeading, BorderLayout.NORTH);

        JPanel emotionCenter = new JPanel();
        emotionCenter.setOpaque(false);
        emotionCenter.setLayout(new BoxLayout(emotionCenter, BoxLayout.Y_AXIS));

        selectEmotionButton = new GlassButton("Select Emotions");
        selectEmotionButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        selectEmotionButton.addActionListener(e -> showEmotionPicker());

        // TWO-COLUMN DISPLAY FOR ALL SELECTED EMOTIONS

        selectedEmotionColorsPanel = new JPanel(
                new GridLayout(0, 2, 5, 7)
        );

        selectedEmotionColorsPanel.setOpaque(false);
        selectedEmotionColorsPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        selectedEmotionColorsPanel.setMaximumSize(
                new Dimension(175, 300)
        );

        emotionCenter.add(Box.createVerticalGlue());
        emotionCenter.add(selectEmotionButton);
        emotionCenter.add(Box.createVerticalStrut(15));
        emotionCenter.add(selectedEmotionColorsPanel);
        emotionCenter.add(Box.createVerticalGlue());

        emotionCard.add(emotionCenter, BorderLayout.CENTER);
        content.add(emotionCard, BorderLayout.EAST);

        background.add(content, BorderLayout.CENTER);

        // FOOTER

        footerCard = new GlassPanel(new BorderLayout());
        footerCard.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

        statusLabel = new JLabel("Saved");
        statusLabel.setForeground(DEEP_PLUM);
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        GlassButton saveButton = new GlassButton("Save");

        saveButton.addActionListener(e -> {
            if (saveEntry() && saveEmotion()) {
                statusLabel.setText("Saved successfully!");
                saveButton.setEnabled(false);

                Timer timer = new Timer(800, event -> dispose());
                timer.setRepeats(false);
                timer.start();
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Unable to save journal entry.",
                        "Save Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });

        footerCard.add(statusLabel, BorderLayout.WEST);
        footerCard.add(saveButton, BorderLayout.EAST);

        background.add(footerCard, BorderLayout.SOUTH);

        // LOAD EXISTING DATA

        loadEntry();
        loadEmotion();

        applyEmotionTheme();
        updateSelectedEmotion();

        // AUTOSAVE JOURNAL TEXT

        journalArea.getDocument().addDocumentListener(new DocumentListener() {

            private void autoSave() {
                if (saveEntry()) {
                    statusLabel.setText("Saved");
                } else {
                    statusLabel.setText("Unable to save");
                }
            }

            @Override
            public void insertUpdate(DocumentEvent e) {
                autoSave();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                autoSave();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                autoSave();
            }
        });

        // SAVE WHEN CLOSING

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                saveEntry();
                saveEmotion();
            }
        });
    }

    // =========================================
    // EMOTION PICKER
    // =========================================

    private void showEmotionPicker() {

        JDialog dialog = new JDialog(this, "Choose Your Emotions", true);
        dialog.setSize(340, 650);
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(this);

        GradientPanel dialogBackground = new GradientPanel();
        dialogBackground.setLayout(new BorderLayout());
        dialogBackground.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        GlassPanel pickerCard = new GlassPanel(new BorderLayout(10, 12));
        pickerCard.setBorder(BorderFactory.createEmptyBorder(16, 15, 16, 15));

        JLabel title = new JLabel(
                "How are you feeling?",
                SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 17));
        title.setForeground(DEEP_PLUM);

        JLabel instruction = new JLabel(
                "Tap to select or deselect emotions",
                SwingConstants.CENTER
        );

        instruction.setFont(new Font("Arial", Font.PLAIN, 11));
        instruction.setForeground(DEEP_PLUM);

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));

        heading.add(title);
        heading.add(Box.createVerticalStrut(5));
        heading.add(instruction);

        pickerCard.add(heading, BorderLayout.NORTH);

        JPanel choices = new JPanel();
        choices.setOpaque(false);
        choices.setLayout(new BoxLayout(choices, BoxLayout.Y_AXIS));

        for (int i = 0; i < emotions.length; i++) {

            final String emotion = emotions[i];

            GlassEmotionButton button = new GlassEmotionButton(emotion);
            button.setEmotionKey(emotion);
            button.setIcon(getEmotionIcon(emotionImages[i], 43, 43));

            updateEmotionButton(button, emotion);

            button.addActionListener(e -> {
                toggleEmotion(emotion);
                updateEmotionButton(button, emotion);
                updateSelectedEmotion();
                applyEmotionTheme();
                statusLabel.setText("Unsaved mood changes");
            });

            choices.add(button);
            choices.add(Box.createVerticalStrut(8));
        }

        addSelectedCustomEmotionButtons(choices);

        GlassEmotionButton othersButton =
                new GlassEmotionButton("+  Others");

        othersButton.setEmotionKey("Others");
        othersButton.setToolTipText("Enter your own emotion");

        othersButton.addActionListener(e ->
                addCustomEmotion(dialog, choices)
        );

        choices.add(othersButton);

        JScrollPane choicesScroll = new JScrollPane(choices);
        choicesScroll.setBorder(null);
        choicesScroll.setOpaque(false);
        choicesScroll.getViewport().setOpaque(false);
        choicesScroll.getVerticalScrollBar().setUnitIncrement(14);
        choicesScroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        pickerCard.add(choicesScroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        footer.setOpaque(false);

        GlassButton doneButton = new GlassButton("Done");
        GlassButton cancelButton = new GlassButton("Cancel");

        doneButton.addActionListener(e -> {
            applyEmotionTheme();
            updateSelectedEmotion();
            dialog.dispose();
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        footer.add(doneButton);
        footer.add(cancelButton);

        pickerCard.add(footer, BorderLayout.SOUTH);

        dialogBackground.add(pickerCard, BorderLayout.CENTER);
        dialog.setContentPane(dialogBackground);
        dialog.setVisible(true);
    }

    // =========================================
    // SHOW SELECTED CUSTOM EMOTIONS
    // =========================================

    private void addSelectedCustomEmotionButtons(JPanel choices) {

        for (String emotion : selectedEmotions) {

            if (isMainEmotion(emotion)) {
                continue;
            }

            GlassEmotionButton customButton =
                    createCustomEmotionButton(emotion);

            choices.add(customButton);
            choices.add(Box.createVerticalStrut(8));
        }
    }

    private GlassEmotionButton createCustomEmotionButton(
            String customEmotion) {

        GlassEmotionButton button =
                new GlassEmotionButton("✓  " + customEmotion);

        button.setEmotionKey(customEmotion);
        button.setSelectedEmotion(true);

        button.addActionListener(e -> {

            toggleEmotion(customEmotion);

            updateEmotionButton(button, customEmotion);
            updateSelectedEmotion();
            applyEmotionTheme();

            statusLabel.setText("Unsaved mood changes");

            if (findSelectedEmotion(customEmotion) == null) {

                Container parent = button.getParent();

                if (parent != null) {

                    int index = parent.getComponentZOrder(button);

                    parent.remove(button);

                    if (index >= 0 && index < parent.getComponentCount()) {
                        parent.remove(index);
                    }

                    parent.revalidate();
                    parent.repaint();
                }
            }
        });

        return button;
    }

    // =========================================
    // ADD CUSTOM EMOTION
    // =========================================

    private void addCustomEmotion(JDialog dialog, JPanel choices) {

        String input = JOptionPane.showInputDialog(
                dialog,
                "Enter your own emotion:",
                "Others",
                JOptionPane.PLAIN_MESSAGE
        );

        if (input == null) {
            return;
        }

        String customEmotion = sanitizeEmotion(input);

        if (customEmotion.isEmpty()) {
            JOptionPane.showMessageDialog(
                    dialog,
                    "Please enter an emotion.",
                    "Invalid Emotion",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (customEmotion.length() > 35) {
            customEmotion = customEmotion.substring(0, 35).trim();
        }

        if (isMainEmotion(customEmotion)) {
            JOptionPane.showMessageDialog(
                    dialog,
                    "This emotion is already available in the main choices.",
                    "Emotion Already Exists",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        if (findSelectedEmotion(customEmotion) != null) {
            JOptionPane.showMessageDialog(
                    dialog,
                    "This emotion is already selected.",
                    "Duplicate Emotion",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        selectedEmotions.add(customEmotion);

        GlassEmotionButton customButton =
                createCustomEmotionButton(customEmotion);

        int othersIndex = choices.getComponentCount() - 1;

        choices.add(customButton, othersIndex);
        choices.add(
                Box.createVerticalStrut(8),
                othersIndex + 1
        );

        choices.revalidate();
        choices.repaint();

        updateSelectedEmotion();
        applyEmotionTheme();

        statusLabel.setText("Unsaved mood changes");
    }

    // =========================================
    // CHECK MAIN EMOTIONS
    // =========================================

    private boolean isMainEmotion(String emotion) {

        if (emotion == null) {
            return false;
        }

        for (String mainEmotion : emotions) {

            if (mainEmotion.equalsIgnoreCase(emotion.trim())) {
                return true;
            }
        }

        return false;
    }

    // =========================================
    // TOGGLE EMOTIONS
    // =========================================

    private void toggleEmotion(String emotion) {

        String existing = findSelectedEmotion(emotion);

        if (existing != null) {
            selectedEmotions.remove(existing);
        } else {
            selectedEmotions.add(emotion);
        }
    }

    private String findSelectedEmotion(String emotion) {

        for (String selected : selectedEmotions) {

            if (selected.equalsIgnoreCase(emotion)) {
                return selected;
            }
        }

        return null;
    }

    private void updateEmotionButton(
            GlassEmotionButton button,
            String emotion) {

        boolean selected = findSelectedEmotion(emotion) != null;

        button.setText(
                (selected ? "✓  " : "     ") + emotion
        );

        button.setSelectedEmotion(selected);
    }

    // =========================================
    // INDIVIDUAL EMOTION COLORS
    // =========================================

    private Color getEmotionColor(String emotion) {

        if (emotion == null) {
            return OTHERS_COLOR;
        }

        switch (emotion.trim().toLowerCase()) {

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

            default:
                return OTHERS_COLOR;
        }
    }

    // =========================================
    // DARKER TEXT COLOR
    // =========================================

    private Color getEmotionTextColor(Color color) {

        return new Color(
                Math.max(0, (int) (color.getRed() * 0.55)),
                Math.max(0, (int) (color.getGreen() * 0.55)),
                Math.max(0, (int) (color.getBlue() * 0.55))
        );
    }

    // =========================================
    // APPLY SELECTED EMOTION THEME
    // =========================================

    private void applyEmotionTheme() {

        if (selectedEmotions.isEmpty()) {

            bgStart = new Color(252, 225, 221);
            bgEnd = new Color(192, 180, 239);

            accent = new Color(142, 138, 217);
            accent2 = new Color(193, 137, 175);

        } else {

            accent = getEmotionColor(
                    selectedEmotions.iterator().next()
            );

            accent2 = mixWithWhite(accent, 0.15f);
        }

        glassTop = new Color(255, 255, 255, 175);
        glassBottom = new Color(255, 255, 255, 85);
        glassBorder = new Color(255, 255, 255, 225);

        repaintAllCards();
    }

    private Color mixWithWhite(Color color, float amount) {

        int red = (int) (
                color.getRed() * (1 - amount) + 255 * amount
        );

        int green = (int) (
                color.getGreen() * (1 - amount) + 255 * amount
        );

        int blue = (int) (
                color.getBlue() * (1 - amount) + 255 * amount
        );

        return new Color(red, green, blue);
    }

    // =========================================
    // UPDATE ALL SELECTED EMOTION INDICATORS
    // =========================================

    private void updateSelectedEmotion() {

        if (selectedEmotionColorsPanel == null) {
            return;
        }

        selectedEmotionColorsPanel.removeAll();
        entryEmotionNamesPanel.removeAll();

        if (selectedEmotions.isEmpty()) {

            selectEmotionButton.setText("Select Emotions");
            selectEmotionButton.setIcon(null);

        } else {

            selectEmotionButton.setText("Change Emotions");
            selectEmotionButton.setIcon(null);

            for (String emotion : selectedEmotions) {

                Color emotionColor = getEmotionColor(emotion);

                // RIGHT SIDE: COLORED CIRCLE + EMOTION NAME

                EmotionColorChip chip = new EmotionColorChip(
                        emotion,
                        emotionColor
                );

                selectedEmotionColorsPanel.add(chip);

                // JOURNAL HEADER: INDIVIDUAL EMOTION COLORS

                JLabel emotionName = new JLabel("●  " + emotion);

                emotionName.setFont(
                        new Font("Arial", Font.BOLD, 11)
                );

                emotionName.setForeground(
                        getEmotionTextColor(emotionColor)
                );

                emotionName.setOpaque(false);
                emotionName.setBorder(
                        BorderFactory.createEmptyBorder(4, 5, 4, 5)
                );

                emotionName.setToolTipText(emotion);

                entryEmotionNamesPanel.add(emotionName);
            }
        }

        selectedEmotionColorsPanel.revalidate();
        selectedEmotionColorsPanel.repaint();

        entryEmotionNamesPanel.revalidate();
        entryEmotionNamesPanel.repaint();

        if (emotionCard != null) {
            emotionCard.revalidate();
            emotionCard.repaint();
        }

        if (journalCard != null) {
            journalCard.revalidate();
            journalCard.repaint();
        }
    }

    // =========================================
    // EMOTION COLOR CHIP
    // =========================================

    private class EmotionColorChip extends JPanel {

        public EmotionColorChip(String emotion, Color color) {

            setOpaque(false);
            setLayout(new FlowLayout(FlowLayout.LEFT, 3, 2));
            setBorder(BorderFactory.createEmptyBorder(2, 1, 2, 1));

            setPreferredSize(new Dimension(82, 25));
            setMinimumSize(new Dimension(65, 25));

            JPanel colorCircle = new JPanel() {

                @Override
                protected void paintComponent(Graphics g) {

                    super.paintComponent(g);

                    Graphics2D g2 = (Graphics2D) g.create();

                    g2.setRenderingHint(
                            RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON
                    );

                    g2.setColor(color);
                    g2.fillOval(1, 1, 12, 12);

                    g2.setColor(new Color(255, 255, 255, 230));
                    g2.setStroke(new BasicStroke(1f));
                    g2.drawOval(1, 1, 12, 12);

                    g2.dispose();
                }
            };

            colorCircle.setOpaque(false);
            colorCircle.setPreferredSize(new Dimension(14, 14));

            JLabel nameLabel = new JLabel(emotion);
            nameLabel.setFont(new Font("Arial", Font.BOLD, 9));
            nameLabel.setForeground(DEEP_PLUM);

            add(colorCircle);
            add(nameLabel);

            setToolTipText(emotion);
        }
    }

    private void repaintAllCards() {

        if (background != null) background.repaint();
        if (selectEmotionButton != null) selectEmotionButton.repaint();
        if (headerCard != null) headerCard.repaint();
        if (journalCard != null) journalCard.repaint();
        if (emotionCard != null) emotionCard.repaint();
        if (footerCard != null) footerCard.repaint();
    }

    // =========================================
    // IMAGE LOADER
    // =========================================

    private ImageIcon getEmotionIcon(
            String filename,
            int width,
            int height) {

        String imagePath = "/images/img/" + filename;
        java.net.URL imageURL = getClass().getResource(imagePath);

        if (imageURL == null) {
            System.out.println("EMOTION IMAGE NOT FOUND: " + imagePath);
            return null;
        }

        ImageIcon original = new ImageIcon(imageURL);

        Image scaledImage = original.getImage().getScaledInstance(
                width,
                height,
                Image.SCALE_SMOOTH
        );

        return new ImageIcon(scaledImage);
    }

    // =========================================
    // LOAD JOURNAL
    // =========================================

    private void loadEntry() {

        try {
            Files.createDirectories(journalFile.getParent());

            if (Files.exists(journalFile)) {
                journalArea.setText(Files.readString(journalFile));
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load journal entry.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // =========================================
    // SAVE JOURNAL
    // =========================================

    private boolean saveEntry() {

        try {
            Files.createDirectories(journalFile.getParent());
            Files.writeString(journalFile, journalArea.getText());
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // =========================================
    // LOAD EMOTIONS
    // =========================================

    private void loadEmotion() {

        try {
            if (Files.exists(emotionFile)) {

                String saved = Files.readString(emotionFile).trim();

                selectedEmotions.clear();

                if (!saved.isEmpty()) {

                    String[] values = saved.split("\\|");

                    for (String value : values) {

                        String emotion = sanitizeEmotion(value);

                        if (!emotion.isEmpty()
                                && findSelectedEmotion(emotion) == null) {

                            selectedEmotions.add(emotion);
                        }
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // =========================================
    // SAVE MULTIPLE EMOTIONS
    // =========================================

    private boolean saveEmotion() {

        try {
            Files.createDirectories(emotionFile.getParent());

            String saved = String.join("|", selectedEmotions);
            Files.writeString(emotionFile, saved);

            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // =========================================
    // SANITIZE CUSTOM EMOTION
    // =========================================

    private String sanitizeEmotion(String emotion) {

        if (emotion == null) {
            return "";
        }

        return emotion
                .replace("|", " ")
                .replace("\n", " ")
                .replace("\r", " ")
                .trim();
    }

    // =========================================
    // FULL WINDOW BACKGROUND
    // SATURATED MULTI-EMOTION GRADIENT
    // =========================================

    private class GradientPanel extends JPanel {

        public GradientPanel() {
            setOpaque(false);
        }

        private Color getSoftBackgroundColor(Color color) {
            return mixWithWhite(color, 0.18f);
        }

        private Color[] getBackgroundColors() {

            if (selectedEmotions.isEmpty()) {

                return new Color[] {
                    bgStart,
                    new Color(248, 225, 235),
                    bgEnd
                };
            }

            Color[] colors = new Color[selectedEmotions.size()];

            int index = 0;

            for (String emotion : selectedEmotions) {

                colors[index] = getSoftBackgroundColor(
                        getEmotionColor(emotion)
                );

                index++;
            }

            return colors;
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setRenderingHint(
                    RenderingHints.KEY_RENDERING,
                    RenderingHints.VALUE_RENDER_QUALITY
            );

            int w = getWidth();
            int h = getHeight();

            Shape roundedBackground = new RoundRectangle2D.Double(
                    0, 0, w, h, 35, 35
            );

            g2.clip(roundedBackground);

            Color[] colors = getBackgroundColors();

            if (colors.length == 1) {

                g2.setColor(colors[0]);
                g2.fillRect(0, 0, w, h);

            } else {

                float[] fractions = new float[colors.length];

                for (int i = 0; i < colors.length; i++) {
                    fractions[i] = (float) i / (colors.length - 1);
                }

                LinearGradientPaint multiEmotionGradient =
                        new LinearGradientPaint(
                                0, 0,
                                w, h,
                                fractions,
                                colors,
                                MultipleGradientPaint.CycleMethod.NO_CYCLE
                        );

                g2.setPaint(multiEmotionGradient);
                g2.fillRect(0, 0, w, h);
            }

            // LIGHT GLASS GLOW

            g2.setPaint(new GradientPaint(
                    0, 0,
                    new Color(255, 255, 255, 22),
                    w, h,
                    new Color(255, 255, 255, 0)
            ));

            g2.fillRect(0, 0, w, h);

            g2.setColor(new Color(255, 255, 255, 20));
            g2.fillOval(w - 260, 15, 300, 300);

            g2.setColor(new Color(255, 255, 255, 15));
            g2.fillOval(-120, h - 240, 330, 330);

            // WINDOW BORDER

            g2.setColor(new Color(255, 255, 255, 235));
            g2.setStroke(new BasicStroke(2.5f));

            g2.drawRoundRect(
                    1, 1,
                    w - 3,
                    h - 3,
                    35, 35
            );

            g2.setColor(new Color(255, 255, 255, 100));
            g2.setStroke(new BasicStroke(1f));

            g2.drawRoundRect(
                    5, 5,
                    w - 11,
                    h - 11,
                    30, 30
            );

            g2.dispose();
        }
    }

    // =========================================
    // ORIGINAL GLASS PANEL
    // =========================================

    private class GlassPanel extends JPanel {

        public GlassPanel(LayoutManager layout) {
            super(layout);
            setOpaque(false);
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

            g2.setColor(new Color(50, 40, 75, 35));
            g2.fillRoundRect(5, 9, w - 10, h - 13, 30, 30);

            GradientPaint glass = new GradientPaint(
                    0, 0, glassTop,
                    w, h, glassBottom
            );

            g2.setPaint(glass);
            g2.fillRoundRect(1, 1, w - 3, h - 4, 30, 30);

            g2.setColor(new Color(
                    accent.getRed(),
                    accent.getGreen(),
                    accent.getBlue(),
                    75
            ));

            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(1, 1, w - 3, h - 4, 30, 30);

            g2.setColor(glassBorder);
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(5, 5, w - 11, h - 12, 26, 26);

            g2.setColor(new Color(255, 255, 255, 65));
            g2.fillRoundRect(12, 5, Math.max(0, w - 24), 3, 10, 10);

            g2.dispose();

            super.paintComponent(g);
        }
    }

    // =========================================
    // GLOSSY BUTTON
    // =========================================

    private class GlassButton extends JButton {

        private boolean hover = false;

        public GlassButton(String text) {

            super(text);

            setFont(new Font("Arial", Font.BOLD, 13));
            setForeground(DEEP_PLUM);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setPreferredSize(new Dimension(155, 50));

            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {

                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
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

            g2.setColor(new Color(50, 40, 75, 35));
            g2.fillRoundRect(
                    4, 7,
                    getWidth() - 9,
                    getHeight() - 13,
                    30, 30
            );

            GradientPaint gradient = new GradientPaint(
                    0, 0,
                    hover ? accent2 : accent,
                    getWidth(), getHeight(),
                    hover ? accent : accent2
            );

            g2.setPaint(gradient);
            g2.fillRoundRect(
                    1, 1,
                    getWidth() - 4,
                    getHeight() - 7,
                    30, 30
            );

            g2.setColor(new Color(255, 255, 255, 220));
            g2.setStroke(new BasicStroke(1.5f));

            g2.drawRoundRect(
                    1, 1,
                    getWidth() - 4,
                    getHeight() - 7,
                    30, 30
            );

            g2.dispose();

            super.paintComponent(g);
        }
    }

    // =========================================
    // GLASS EMOTION CHOICES
    // =========================================

    private class GlassEmotionButton extends JButton {

        private boolean hover = false;
        private boolean selected = false;

        private String emotionKey = "";

        public GlassEmotionButton(String text) {

            super(text);

            setFont(new Font("Arial", Font.BOLD, 13));
            setForeground(DEEP_PLUM);

            setHorizontalAlignment(SwingConstants.LEFT);
            setHorizontalTextPosition(SwingConstants.RIGHT);
            setIconTextGap(14);

            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);

            setPreferredSize(new Dimension(240, 60));
            setMaximumSize(new Dimension(240, 60));
            setAlignmentX(Component.CENTER_ALIGNMENT);

            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {

                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
        }

        public void setEmotionKey(String emotionKey) {
            this.emotionKey = emotionKey;
            repaint();
        }

        public void setSelectedEmotion(boolean selected) {
            this.selected = selected;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            Color ownColor = getEmotionColor(emotionKey);

            g2.setColor(new Color(50, 40, 75, 30));
            g2.fillRoundRect(
                    3, 6,
                    getWidth() - 7,
                    getHeight() - 10,
                    23, 23
            );

            Color top = selected
                    ? mixWithWhite(ownColor, 0.48f)
                    : hover
                            ? new Color(255, 255, 255, 235)
                            : new Color(255, 255, 255, 190);

            Color bottom = selected
                    ? mixWithWhite(ownColor, 0.12f)
                    : hover
                            ? mixWithWhite(ownColor, 0.35f)
                            : mixWithWhite(ownColor, 0.72f);

            g2.setPaint(new GradientPaint(
                    0, 0, top,
                    getWidth(), getHeight(), bottom
            ));

            g2.fillRoundRect(
                    1, 1,
                    getWidth() - 4,
                    getHeight() - 7,
                    23, 23
            );

            g2.setColor(new Color(
                    ownColor.getRed(),
                    ownColor.getGreen(),
                    ownColor.getBlue(),
                    selected ? 230 : 150
            ));

            g2.setStroke(new BasicStroke(selected ? 2f : 1.3f));

            g2.drawRoundRect(
                    1, 1,
                    getWidth() - 4,
                    getHeight() - 7,
                    23, 23
            );

            g2.setColor(new Color(255, 255, 255, 100));

            g2.fillRoundRect(
                    10, 5,
                    getWidth() - 22,
                    3,
                    10, 10
            );

            g2.dispose();

            super.paintComponent(g);
        }
    }
}
