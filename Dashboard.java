package org.example;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class Dashboard extends JFrame {

    private static final String[] COLUMNS = {"ID", "Название", "Автор", "Год", "Количество"};

    private final DefaultTableModel tableModel = new DefaultTableModel(COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false; 
        }

        @Override
        public Class<?> getColumnClass(int column) {
            return (column == 0 || column >= 3) ? Integer.class : String.class;
        }
    };

    private final JTable table = new JTable(tableModel);
    private final TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);
    private final JTextField searchField = new JTextField(22);

    private final JLabel totalBooksValue = new JLabel("—");
    private final JLabel totalCopiesValue = new JLabel("—");
    private final JLabel authorsValue = new JLabel("—");
    private final JLabel loansValue = new JLabel("—");
    private final JLabel statusLabel = new JLabel(" ");

    private final Controller controller = new Controller(this, tableModel, table);

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel pages = new JPanel(cardLayout);

    public Dashboard() {
        super("Библиотека — управление книгами");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1150, 700);
        setMinimumSize(new Dimension(900, 560));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(AppStyle.BACKGROUND);
        root.add(buildSidebar(), BorderLayout.WEST);

        pages.setOpaque(false);
        pages.setBorder(BorderFactory.createEmptyBorder(20, 24, 12, 24));
        pages.add(buildBooksPage(), "books");
        pages.add(new ComponentsPanel(), "components");
        root.add(pages, BorderLayout.CENTER);

        setContentPane(root);

        SwingUtilities.invokeLater(controller::load);
    }


    private JPanel buildSidebar() {
        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBackground(AppStyle.SIDEBAR);
        side.setPreferredSize(new Dimension(210, 0));
        side.setBorder(BorderFactory.createEmptyBorder(24, 18, 24, 18));

        side.add(AppStyle.label("Library", AppStyle.font(Font.BOLD, 20f), Color.WHITE));
        side.add(Box.createVerticalStrut(4));
        side.add(AppStyle.label("Book DAO · MySQL", AppStyle.FONT_SMALL, AppStyle.SIDEBAR_TEXT));
        side.add(Box.createVerticalStrut(28));

        JButton booksBtn = menuButton("Книги");
        JButton componentsBtn = menuButton("Компоненты");
        booksBtn.addActionListener(e -> cardLayout.show(pages, "books"));
        componentsBtn.addActionListener(e -> cardLayout.show(pages, "components"));
        side.add(booksBtn);
        side.add(Box.createVerticalStrut(8));
        side.add(componentsBtn);
        side.add(Box.createVerticalGlue());

        JButton about = menuButton("О приложении");
        about.addActionListener(e -> JOptionPane.showMessageDialog(this,
                """
                Библиотека — CRUD-приложение на Java Swing + MySQL.

                • Add — добавить книгу
                • Edit — изменить выбранную книгу (или двойной клик)
                • Delete — удалить выбранную книгу
                • Refresh — заново загрузить данные из БД
                • Поиск — по названию и автору
                • Компоненты — страница с компонентами Swing
                """,
                "О приложении", JOptionPane.INFORMATION_MESSAGE));
        side.add(about);
        return side;
    }

    private JButton menuButton(String text) {
        JButton button = AppStyle.button(text, new Color(0x334155));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        return button;
    }

    private JPanel buildBooksPage() {
        JPanel page = new JPanel(new BorderLayout(0, AppStyle.GAP));
        page.setOpaque(false);
        page.add(buildHeader(), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, AppStyle.GAP));
        center.setOpaque(false);
        center.add(buildStats(), BorderLayout.NORTH);
        center.add(buildTablePanel(), BorderLayout.CENTER);
        page.add(center, BorderLayout.CENTER);

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        bar.setOpaque(false);
        statusLabel.setFont(AppStyle.FONT_SMALL);
        statusLabel.setForeground(AppStyle.MUTED);
        bar.add(statusLabel);
        page.add(bar, BorderLayout.SOUTH);
        return page;
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        header.add(AppStyle.label("Каталог книг", AppStyle.FONT_TITLE, AppStyle.TEXT));
        header.add(Box.createVerticalStrut(2));
        header.add(AppStyle.label("Добавляйте, изменяйте и удаляйте книги библиотеки",
                AppStyle.FONT, AppStyle.MUTED));
        return header;
    }

    private JPanel buildStats() {
        JPanel stats = new JPanel(new GridLayout(1, 4, AppStyle.GAP, 0));
        stats.setOpaque(false);
        stats.add(statCard("Всего книг", totalBooksValue, AppStyle.PRIMARY));
        stats.add(statCard("Экземпляров", totalCopiesValue, AppStyle.SUCCESS));
        stats.add(statCard("Авторов", authorsValue, AppStyle.WARNING));
        stats.add(statCard("На руках", loansValue, AppStyle.DANGER));
        return stats;
    }

    private JPanel statCard(String caption, JLabel value, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        AppStyle.styleCard(card);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
                AppStyle.cardBorder()));

        value.setFont(AppStyle.font(Font.BOLD, 22f));
        value.setForeground(AppStyle.TEXT);

        card.add(AppStyle.label(caption, AppStyle.FONT_SMALL, AppStyle.MUTED), BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, AppStyle.GAP));
        AppStyle.styleCard(panel);

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);

        AppStyle.styleTextField(searchField);
        searchField.setPreferredSize(new Dimension(240, 32));
        searchField.setToolTipText("Фильтр по названию и автору");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { applyFilter(); }
            public void removeUpdate(DocumentEvent e) { applyFilter(); }
            public void changedUpdate(DocumentEvent e) { applyFilter(); }
        });

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        searchPanel.setOpaque(false);
        searchPanel.add(AppStyle.label("Поиск:", AppStyle.FONT, AppStyle.MUTED));
        searchPanel.add(searchField);

        JButton add = AppStyle.button("Add", AppStyle.SUCCESS);
        JButton edit = AppStyle.button("Edit", AppStyle.PRIMARY);
        JButton delete = AppStyle.button("Delete", AppStyle.DANGER);
        JButton refresh = AppStyle.button("Refresh", AppStyle.MUTED);
        JButton addAuthor = AppStyle.button("+ Автор", AppStyle.WARNING);

        add.addActionListener(e -> controller.add());
        edit.addActionListener(e -> controller.edit());
        delete.addActionListener(e -> controller.delete());
        refresh.addActionListener(e -> controller.load());
        addAuthor.addActionListener(e -> controller.addAuthor());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(addAuthor);
        buttons.add(add);
        buttons.add(edit);
        buttons.add(delete);
        buttons.add(refresh);

        toolbar.add(searchPanel, BorderLayout.WEST);
        toolbar.add(buttons, BorderLayout.EAST);
        panel.add(toolbar, BorderLayout.NORTH);

        table.setRowSorter(sorter);
        AppStyle.styleTable(table);

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        for (int col : new int[]{0, 3, 4}) {
            table.getColumnModel().getColumn(col).setCellRenderer(center);
        }
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(0).setMaxWidth(80);
        table.getColumnModel().getColumn(1).setPreferredWidth(320);
        table.getColumnModel().getColumn(2).setPreferredWidth(220);
        table.getColumnModel().getColumn(3).setPreferredWidth(80);
        table.getColumnModel().getColumn(4).setPreferredWidth(100);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() != -1) {
                    controller.edit();
                }
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        AppStyle.styleScrollPane(scroll);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }


    public void setStats(int books, int copies, int authors, int loans) {
        totalBooksValue.setText(String.valueOf(books));
        totalCopiesValue.setText(String.valueOf(copies));
        authorsValue.setText(String.valueOf(authors));
        loansValue.setText(String.valueOf(loans));
    }

    public void setStatus(String text, Color color) {
        statusLabel.setText(text);
        statusLabel.setForeground(color);
    }

    
    private void applyFilter() {
        String text = searchField.getText().trim();
        if (text.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?iu)" + java.util.regex.Pattern.quote(text), 1, 2));
        }
        setStatus("Показано: " + table.getRowCount() + " из " + controller.getBooks().size(), AppStyle.MUTED);
    }
}
