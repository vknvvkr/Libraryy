package org.example;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Логика CRUD: связывает Dashboard (интерфейс) и DAO (база данных). */
public class Controller {

    private final Dashboard dashboard;
    private final DefaultTableModel tableModel;
    private final JTable table;

    private final BookDAO dao = new BookDAO();
    private final LibraryDAO libraryDAO = new LibraryDAO();

    private List<Book> books = new ArrayList<>();

    public Controller(Dashboard dashboard, DefaultTableModel tableModel, JTable table) {
        this.dashboard = dashboard;
        this.tableModel = tableModel;
        this.table = table;
    }

    public List<Book> getBooks() {
        return books;
    }

    /** load(): читает книги из БД и обновляет таблицу и статистику. */
    public void load() {
        try {
            books = dao.getAllBooks();

            tableModel.setRowCount(0);
            int copies = 0;
            for (Book b : books) {
                tableModel.addRow(new Object[]{
                        b.getId(), b.getTitle(), b.getAuthorName(), b.getYear(), b.getQuantity()});
                copies += b.getQuantity();
            }

            dashboard.setStats(books.size(), copies,
                    libraryDAO.getAllAuthors().size(), libraryDAO.countActiveLoans());
            dashboard.setStatus("Загружено записей: " + books.size(), AppStyle.MUTED);
        } catch (SQLException e) {
            tableModel.setRowCount(0);
            books = new ArrayList<>();
            dashboard.setStatus("Нет подключения к базе данных", AppStyle.DANGER);
            showDbError("Не удалось загрузить данные", e);
        }
    }

    /** add(): добавление новой книги. */
    public void add() {
        List<Author> authors = loadAuthors();
        if (authors == null) return;
        if (authors.isEmpty()) {
            JOptionPane.showMessageDialog(dashboard,
                    "В базе нет ни одного автора. Сначала нажмите «+ Автор».",
                    "Нет авторов", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        BookForm.Data data = new BookForm(dashboard, authors, null).showDialog();
        if (data == null) return; // нажали «Отмена»

        try {
            dao.addBook(data.title(), data.authorId(), data.year(), data.quantity());
            load();
            dashboard.setStatus("Книга «" + data.title() + "» добавлена", AppStyle.SUCCESS);
        } catch (SQLException e) {
            showDbError("Не удалось добавить книгу", e);
        }
    }

    /** edit(): редактирование выбранной книги. */
    public void edit() {
        Book book = selectedBook();
        if (book == null) return;

        List<Author> authors = loadAuthors();
        if (authors == null) return;

        BookForm.Data data = new BookForm(dashboard, authors, book).showDialog();
        if (data == null) return;

        try {
            boolean updated = dao.updateBook(book.getId(), data.title(), data.authorId(),
                    data.year(), data.quantity());
            load();
            if (updated) {
                dashboard.setStatus("Книга #" + book.getId() + " изменена", AppStyle.SUCCESS);
            } else {
                JOptionPane.showMessageDialog(dashboard,
                        "Книга не найдена — возможно, её уже удалили. Таблица обновлена.",
                        "Изменение", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLException e) {
            showDbError("Не удалось изменить книгу", e);
        }
    }

    /** delete(): удаление выбранной книги. */
    public void delete() {
        Book book = selectedBook();
        if (book == null) return;

        int answer = JOptionPane.showConfirmDialog(dashboard,
                "Удалить книгу «" + book.getTitle() + "» (ID " + book.getId() + ")?\n" +
                        "Это действие нельзя отменить.",
                "Подтверждение удаления", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) return;

        try {
            dao.deleteBook(book.getId());
            load();
            dashboard.setStatus("Книга «" + book.getTitle() + "» удалена", AppStyle.DANGER);
        } catch (SQLException e) {
            showDbError("Не удалось удалить книгу", e);
        }
    }

    /** Добавление автора (кнопка «+ Автор»). */
    public void addAuthor() {
        JTextField name = new JTextField(20);
        JTextField country = new JTextField(20);
        JPanel form = new JPanel(new java.awt.GridLayout(0, 1, 0, 4));
        form.add(new JLabel("Имя автора *"));
        form.add(name);
        form.add(new JLabel("Страна"));
        form.add(country);

        while (true) {
            int result = JOptionPane.showConfirmDialog(dashboard, form, "Новый автор",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) return;

            String n = name.getText().trim();
            if (n.isEmpty()) {
                JOptionPane.showMessageDialog(dashboard, "Введите имя автора.",
                        "Проверьте данные", JOptionPane.WARNING_MESSAGE);
                continue;
            }
            if (n.length() > 100) {
                JOptionPane.showMessageDialog(dashboard, "Имя слишком длинное (максимум 100 символов).",
                        "Проверьте данные", JOptionPane.WARNING_MESSAGE);
                continue;
            }
            try {
                libraryDAO.addAuthor(n, country.getText().trim());
                load();
                dashboard.setStatus("Автор «" + n + "» добавлен", AppStyle.SUCCESS);
            } catch (SQLException e) {
                showDbError("Не удалось добавить автора", e);
            }
            return;
        }
    }

    // ---------- Вспомогательные методы ----------

    /** Выбранная книга или null (с подсказкой, если ничего не выбрано). */
    private Book selectedBook() {
        int viewRow = table.getSelectedRow();
        if (viewRow == -1) {
            JOptionPane.showMessageDialog(dashboard, "Сначала выберите книгу в таблице.",
                    "Нет выбора", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        // с учётом сортировки/фильтра индекс в таблице ≠ индекс в модели
        return books.get(table.convertRowIndexToModel(viewRow));
    }

    private List<Author> loadAuthors() {
        try {
            return libraryDAO.getAllAuthors();
        } catch (SQLException e) {
            showDbError("Не удалось загрузить авторов", e);
            return null;
        }
    }

    private void showDbError(String action, SQLException e) {
        String hint;
        int code = e.getErrorCode();
        String message = e.getMessage() == null ? "" : e.getMessage();

        if (message.contains("No suitable driver")) {
            hint = "Не найден драйвер MySQL.\nЗапустите проект через Maven, чтобы подключился mysql-connector-j.";
        } else if (code == 1045) {
            hint = "Неверный логин или пароль MySQL.\nПроверьте USER и PASSWORD в DBConnection.java.";
        } else if (code == 1049) {
            hint = "База library_db не найдена.\nВыполните скрипт database.sql в MySQL.";
        } else if (code == 1146 || code == 1054) {
            hint = "Структура таблиц не совпадает с программой.\nПересоздайте базу скриптом database.sql.";
        } else if (code == 1451) {
            hint = "Запись используется в других таблицах (например, в выдачах).";
        } else if (code == 1452) {
            hint = "Указан несуществующий автор.";
        } else if (message.contains("Communications link failure")) {
            hint = "Нет связи с сервером MySQL.\nПроверьте, что MySQL запущен на localhost:3306.";
        } else {
            hint = "Ошибка базы данных.";
        }

        JOptionPane.showMessageDialog(dashboard, hint + "\n\nПодробности: " + e.getMessage(),
                action, JOptionPane.ERROR_MESSAGE);
    }
}
