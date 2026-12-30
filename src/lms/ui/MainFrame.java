
package lms.ui;

import lms.exception.ItemNotAvailableException;
import lms.exception.MemberNotFoundException;
import lms.exception.DataAccessException;
import lms.dao.LoanDAO;
import lms.model.*;
import lms.service.LibraryController;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class MainFrame extends JFrame {

    private final LibraryController controller;
    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JTextField idField = new JTextField(12);
    private final JTextField titleField = new JTextField(12);
    private final JTextField detailField = new JTextField(12);
    private final JTextField searchField = new JTextField(18);

    private final JComboBox<String> typeBox =
            new JComboBox<>(
                    new String[]{"Book", "DVD", "Magazine"});

    private final JComboBox<String> memberBox =
            new JComboBox<>();

    private final JButton addButton =
            new JButton("Add Item");

    private final JButton borrowButton =
            new JButton("Borrow");

    private final JButton returnButton =
            new JButton("Return");

    private final JButton searchButton =
            new JButton("Search");

    private final JButton reportButton =
            new JButton("Loan Report");

    private final JButton newMemberButton =
            new JButton("New Member...");

    private final JButton historyButton =
            new JButton("Loan History");

    private final JButton importButton =
            new JButton("Import Sample Books");

    private final JLabel statusLabel =
            new JLabel(" Ready");

    private final JLabel overdueLabel =
            new JLabel("Overdue (>14 days): 0");

    private final JProgressBar progressBar =
            new JProgressBar(0, 100);

    public MainFrame(LibraryController controller) {

        super("Library Management System");
        this.controller = controller;

        String[] columns = {
                "ID", "Title", "Type", "Detail", "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(24);
        table.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        table.getColumnModel()
                .getColumn(1).setPreferredWidth(200);

        table.getColumnModel()
                .getColumn(3).setPreferredWidth(140);

        table.getColumnModel()
                .getColumn(4).setPreferredWidth(190);

        JPanel form = new JPanel(
                new GridLayout(0, 2, 6, 8));

        form.setBorder(
                BorderFactory.createTitledBorder("New item"));

        form.add(new JLabel("Type:"));
        form.add(typeBox);

        form.add(new JLabel("ID:"));
        form.add(idField);

        form.add(new JLabel("Title:"));
        form.add(titleField);

        form.add(new JLabel("Detail:"));
        form.add(detailField);

        form.add(new JLabel(""));
        form.add(addButton);

        JPanel westPanel =
                new JPanel(new BorderLayout());

        westPanel.add(form, BorderLayout.NORTH);

        JPanel libraryControls =
                new JPanel(new GridLayout(0, 1, 4, 6));

        libraryControls.setBorder(
                BorderFactory.createTitledBorder("Library"));

        libraryControls.add(newMemberButton);
        libraryControls.add(reportButton);
        libraryControls.add(historyButton);
        libraryControls.add(importButton);

        JPanel libraryHolder =
                new JPanel(new BorderLayout());

        libraryHolder.add(
                libraryControls, BorderLayout.NORTH);

        westPanel.add(
                libraryHolder, BorderLayout.CENTER);

        JLabel heading = new JLabel(
                "Library Management System",
                SwingConstants.CENTER);

        heading.setFont(
                heading.getFont().deriveFont(Font.BOLD, 20f));

        heading.setBorder(
                BorderFactory.createEmptyBorder(10, 0, 6, 0));

        JPanel searchPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER));

        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);

        JPanel topPanel = new JPanel(new BorderLayout());

        topPanel.add(heading, BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.SOUTH);

        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.RIGHT));

        buttons.add(new JLabel("Member:"));
        buttons.add(memberBox);
        buttons.add(borrowButton);
        buttons.add(returnButton);

        JPanel southPanel =
                new JPanel(new BorderLayout());

        JPanel statusPanel =
                new JPanel(new FlowLayout(
                        FlowLayout.LEFT, 7, 4));

        progressBar.setStringPainted(true);
        progressBar.setPreferredSize(
                new Dimension(145, 19));

        statusPanel.add(statusLabel);
        statusPanel.add(overdueLabel);
        statusPanel.add(progressBar);

        southPanel.add(statusPanel, BorderLayout.WEST);
        southPanel.add(buttons, BorderLayout.EAST);

        setLayout(new BorderLayout());

        add(topPanel, BorderLayout.NORTH);
        add(westPanel, BorderLayout.WEST);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(southPanel, BorderLayout.SOUTH);

        wireEvents();
        loadMembers();
        refreshTable();

        setSize(1100, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    private void wireEvents() {

        addButton.addActionListener(e -> onAdd());
        borrowButton.addActionListener(e -> onBorrow());
        returnButton.addActionListener(e -> onReturn());

        searchButton.addActionListener(e -> refreshTable());
        searchField.addActionListener(e -> refreshTable());

        reportButton.addActionListener(e ->
                JOptionPane.showMessageDialog(
                        this,
                        controller.loanReport(),
                        "Loan Report",
                        JOptionPane.INFORMATION_MESSAGE));

        newMemberButton.addActionListener(e -> onNewMember());
        historyButton.addActionListener(e -> onLoanHistory());
        importButton.addActionListener(e -> onImport());
    }

    private void onAdd() {

        try {

            String type =
                    (String) typeBox.getSelectedItem();

            String id = idField.getText().trim();
            String title = titleField.getText().trim();
            String detail = detailField.getText();

            controller.addItem(type, id, title, detail);

            idField.setText("");
            titleField.setText("");
            detailField.setText("");

            refreshTable();
            setStatus("Added " + title);

        } catch (IllegalArgumentException | DataAccessException ex) {
            showError("Cannot add item", ex.getMessage());
        }
    }

    private void onBorrow() {

        String itemId = selectedItemId();

        if (itemId == null) {
            return;
        }

        String selectedMember =
                (String) memberBox.getSelectedItem();

        if (selectedMember == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Select a member first.",
                    "No member selected",
                    JOptionPane.INFORMATION_MESSAGE);

            return;
        }

        String memberId =
                selectedMember.split(" - ", 2)[0];

        try {

            controller.borrow(itemId, memberId);

            setStatus(
                    itemId + " borrowed by " + memberId);

        } catch (ItemNotAvailableException ex) {

            showError("Cannot borrow", ex.getMessage());

        } catch (MemberNotFoundException ex) {

            showError("Unknown member", ex.getMessage());

        } catch (DataAccessException ex) {

            showError("Database error", ex.getMessage());

        } finally {

            refreshTable();
        }
    }

    private void onReturn() {

        String itemId = selectedItemId();

        if (itemId == null) {
            return;
        }

        try {

            controller.giveBack(itemId);
            setStatus(itemId + " returned");

        } catch (ItemNotAvailableException ex) {

            showError("Cannot return", ex.getMessage());

        } catch (DataAccessException ex) {

            showError("Database error", ex.getMessage());

        } finally {

            refreshTable();
        }
    }

    private void onNewMember() {

        JComboBox<String> type =
                new JComboBox<>(
                        new String[]{"STUDENT", "STAFF"});

        JTextField id = new JTextField(12);
        JTextField name = new JTextField(18);

        JPanel form = new JPanel(
                new GridLayout(0, 2, 6, 8));

        form.add(new JLabel("Type:"));
        form.add(type);

        form.add(new JLabel("Member ID:"));
        form.add(id);

        form.add(new JLabel("Name:"));
        form.add(name);

        int selected = JOptionPane.showConfirmDialog(
                this,
                form,
                "New Member",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (selected != JOptionPane.OK_OPTION) {
            return;
        }

        try {

            controller.addMember(
                    (String) type.getSelectedItem(),
                    id.getText(),
                    name.getText());

            loadMembers();

            setStatus(
                    "Member " + id.getText().trim() + " added");

        } catch (IllegalArgumentException | DataAccessException ex) {
            showError("Cannot add member", ex.getMessage());
        }
    }

    private void onLoanHistory() {

        try {

            String[] columns = {
                    "Borrowed at",
                    "Item",
                    "Member",
                    "Returned at"
            };

            DefaultTableModel model =
                    new DefaultTableModel(columns, 0) {

                        @Override
                        public boolean isCellEditable(
                                int row, int column) {
                            return false;
                        }
                    };

            for (LoanDAO.HistoryRow row :
                    controller.loanHistory()) {

                model.addRow(new Object[]{
                        row.borrowedAt(),
                        row.itemTitle(),
                        row.memberName(),
                        row.returnedAt() == null
                                ? "(on loan)"
                                : row.returnedAt()
                });
            }

            JTable historyTable = new JTable(model);
            historyTable.setRowHeight(24);

            JScrollPane scroll =
                    new JScrollPane(historyTable);

            scroll.setPreferredSize(
                    new Dimension(760, 240));

            JOptionPane.showMessageDialog(
                    this,
                    scroll,
                    "Loan History",
                    JOptionPane.INFORMATION_MESSAGE);

            setStatus("Loan history displayed");

        } catch (DataAccessException ex) {
            showError("Cannot load history", ex.getMessage());
        }
    }

    public void updateOverdue(int count) {

        int days = Integer.getInteger(
                "lms.loan.days", 14);

        overdueLabel.setText(
                "Overdue (>" + days + " days): " + count);
    }

    private void onImport() {

        importButton.setEnabled(false);
        progressBar.setValue(0);

        ImportWorker worker = new ImportWorker(
                controller,

                progressBar::setValue,

                count -> {
                    refreshTable();
                    importButton.setEnabled(true);

                    setStatus(
                            "Imported " + count + " book(s).");
                },

                error -> {
                    refreshTable();
                    importButton.setEnabled(true);

                    showError(
                            "Import failed",
                            error.getMessage() == null
                                    ? error.toString()
                                    : error.getMessage());
                }
        );

        worker.execute();
    }

    private String selectedItemId() {

        int row = table.getSelectedRow();

        if (row < 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "Select a row in the table first.",
                    "Nothing selected",
                    JOptionPane.INFORMATION_MESSAGE);

            return null;
        }

        return (String) tableModel.getValueAt(
                table.convertRowIndexToModel(row), 0);
    }

    private void showError(String title, String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                title,
                JOptionPane.WARNING_MESSAGE);

        setStatus(title + ": " + message);
    }

    private void setStatus(String message) {
        statusLabel.setText(" " + message);
    }

    private void loadMembers() {

        memberBox.removeAllItems();

        for (Member member : controller.getMembers()) {
            memberBox.addItem(
                    member.getMemberId()
                            + " - " + member.getName());
        }
    }

    private void refreshTable() {

        int selectedRow = table.getSelectedRow();

        String selectedId = selectedRow < 0
                ? null
                : (String) tableModel.getValueAt(
                table.convertRowIndexToModel(selectedRow), 0);

        tableModel.setRowCount(0);

        for (LibraryItem item :
                controller.search(searchField.getText())) {

            String status = "Available";

            if (item.isBorrowed()) {
                status = item.getBorrower() == null
                        ? "On loan"
                        : "On loan: "
                        + item.getBorrower().getName();
            }

            tableModel.addRow(new Object[]{
                    item.getId(),
                    item.getTitle(),
                    item.getClass().getSimpleName(),
                    detailOf(item),
                    status
            });
        }

        if (selectedId != null) {

            for (int i = 0; i < tableModel.getRowCount(); i++) {

                if (selectedId.equals(
                        tableModel.getValueAt(i, 0))) {

                    int row =
                            table.convertRowIndexToView(i);

                    if (row >= 0) {
                        table.setRowSelectionInterval(row, row);
                    }

                    break;
                }
            }
        }
    }

    private String detailOf(LibraryItem item) {

        if (item instanceof Book book) {
            return book.getAuthor();
        }

        if (item instanceof DVD dvd) {
            return dvd.getDurationMinutes() + " min";
        }

        if (item instanceof Magazine magazine) {
            return "Issue " + magazine.getIssueNumber();
        }

        return "";
    }
}
