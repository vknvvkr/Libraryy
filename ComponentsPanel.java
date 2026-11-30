package org.example;

import javax.swing.*;
import java.awt.*;

/** Страница с компонентами Swing. Открывается из бокового меню. */
public class ComponentsPanel extends JPanel {

    private final JComboBox<String> genreBox =
            new JComboBox<>(new String[]{"Роман", "Поэма", "Наука", "История"});

    private final JCheckBox paperBox = new JCheckBox("Бумажная");
    private final JCheckBox ebookBox = new JCheckBox("Электронная");
    private final JCheckBox audioBox = new JCheckBox("Аудиокнига");

    private final JRadioButton hallRadio = new JRadioButton("Читальный зал", true);
    private final JRadioButton homeRadio = new JRadioButton("На дом");

    private final JSpinner countSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));
    private final JTextArea commentArea = new JTextArea(5, 30);
    private final JProgressBar progressBar = new JProgressBar(0, 100);

    private Timer timer;

    public ComponentsPanel() {
        setLayout(new BorderLayout(0, AppStyle.GAP));
        setOpaque(false);

        // Заголовок страницы
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        header.add(AppStyle.label("Компоненты Swing", AppStyle.FONT_TITLE, AppStyle.TEXT));
        header.add(AppStyle.label("Заполните форму и нажмите Submit", AppStyle.FONT, AppStyle.MUTED));
        add(header, BorderLayout.NORTH);

        // Вкладки
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Форма", buildFormTab());
        tabs.addTab("Прогресс", buildProgressTab());
        AppStyle.styleTabbedPane(tabs);
        add(tabs, BorderLayout.CENTER);

        // Кнопка Submit
        JButton submit = AppStyle.button("Submit", AppStyle.PRIMARY);
        submit.addActionListener(e -> onSubmit());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bottom.setOpaque(false);
        bottom.add(submit);
        add(bottom, BorderLayout.SOUTH);
    }

    private JPanel buildFormTab() {
        JPanel panel = new JPanel(new GridBagLayout());
        AppStyle.styleCard(panel);

        // стили компонентов
        AppStyle.styleComboBox(genreBox);
        AppStyle.styleCheckBox(paperBox);
        AppStyle.styleCheckBox(ebookBox);
        AppStyle.styleCheckBox(audioBox);
        AppStyle.styleRadioButton(hallRadio);
        AppStyle.styleRadioButton(homeRadio);
        AppStyle.styleSpinner(countSpinner);
        AppStyle.styleTextArea(commentArea);

        ButtonGroup group = new ButtonGroup(); // из радиокнопок можно выбрать одну
        group.add(hallRadio);
        group.add(homeRadio);

        JPanel checks = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        checks.setBackground(AppStyle.SURFACE);
        checks.add(paperBox);
        checks.add(ebookBox);
        checks.add(audioBox);

        JPanel radios = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        radios.setBackground(AppStyle.SURFACE);
        radios.add(hallRadio);
        radios.add(homeRadio);

        JScrollPane commentScroll = new JScrollPane(commentArea);
        AppStyle.styleScrollPane(commentScroll);

        addRow(panel, 0, "Жанр", genreBox);
        addRow(panel, 1, "Формат", checks);
        addRow(panel, 2, "Как выдать", radios);
        addRow(panel, 3, "Количество", countSpinner);
        addRow(panel, 4, "Комментарий", commentScroll);

        // пустая строка, чтобы форма прижималась кверху
        GridBagConstraints filler = new GridBagConstraints();
        filler.gridy = 5;
        filler.weighty = 1;
        panel.add(Box.createVerticalGlue(), filler);
        return panel;
    }

    private JPanel buildProgressTab() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
        AppStyle.styleCard(panel);

        AppStyle.styleProgressBar(progressBar);
        JButton start = AppStyle.button("Запустить", AppStyle.SUCCESS);
        start.addActionListener(e -> startProgress());

        panel.add(progressBar);
        panel.add(start);
        return panel;
    }

    private void addRow(JPanel panel, int row, String text, JComponent field) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row;
        c.anchor = GridBagConstraints.NORTHWEST;
        c.insets = new Insets(6, 0, 6, 16);

        c.gridx = 0;
        panel.add(AppStyle.label(text, AppStyle.FONT, AppStyle.MUTED), c);

        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(6, 0, 6, 0);
        panel.add(field, c);
    }

    /** Прогресс-бар заполняется от 0 до 100% с помощью таймера. */
    private void startProgress() {
        if (timer != null) timer.stop();
        progressBar.setValue(0);
        timer = new Timer(40, e -> {
            progressBar.setValue(progressBar.getValue() + 2);
            if (progressBar.getValue() >= 100) timer.stop();
        });
        timer.start();
    }

    /** Submit: собирает данные и показывает их в JOptionPane. */
    private void onSubmit() {
        String formats = "";
        if (paperBox.isSelected()) formats += "Бумажная ";
        if (ebookBox.isSelected()) formats += "Электронная ";
        if (audioBox.isSelected()) formats += "Аудиокнига ";
        if (formats.isEmpty()) formats = "не выбрано";

        String how = hallRadio.isSelected() ? "Читальный зал" : "На дом";

        String text = "Жанр: " + genreBox.getSelectedItem() + "\n"
                + "Формат: " + formats.trim() + "\n"
                + "Как выдать: " + how + "\n"
                + "Количество: " + countSpinner.getValue() + "\n"
                + "Комментарий: " + commentArea.getText().trim() + "\n"
                + "Прогресс: " + progressBar.getValue() + "%";

        JOptionPane.showMessageDialog(this, text, "Submit", JOptionPane.INFORMATION_MESSAGE);
    }
}
