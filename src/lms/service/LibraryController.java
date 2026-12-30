
package lms.service;

import lms.dao.ItemDAO;
import lms.dao.LoanDAO;
import lms.dao.MemberDAO;
import lms.exception.DataAccessException;
import lms.exception.ItemNotAvailableException;
import lms.model.*;

import java.util.List;

public class LibraryController {

    private final Library library;
    private final ItemDAO itemDAO;
    private final MemberDAO memberDAO;
    private final LoanDAO loanDAO;

    public LibraryController(
            Library library,
            ItemDAO itemDAO,
            MemberDAO memberDAO,
            LoanDAO loanDAO) {

        this.library = library;
        this.itemDAO = itemDAO;
        this.memberDAO = memberDAO;
        this.loanDAO = loanDAO;
    }

    public synchronized void loadFromDatabase() {

        for (LibraryItem item : itemDAO.findAll()) {
            library.addItem(item);
        }

        for (Member member : memberDAO.findAll()) {
            library.addMember(member);
        }

        for (LoanDAO.OpenLoan loan : loanDAO.findOpenLoans()) {
            try {
                library.borrowItem(
                        loan.itemId(), loan.memberId());
            } catch (ItemNotAvailableException | RuntimeException e) {
                throw new DataAccessException(
                        "Could not restore open loan for "
                                + loan.itemId(), e);
            }
        }
    }

    public synchronized void addItem(
            String type, String id,
            String title, String detail) {

        if (type == null || id == null
                || title == null || detail == null) {
            throw new IllegalArgumentException(
                    "Item details cannot be null");
        }

        id = id.trim();
        title = title.trim();
        detail = detail.trim();

        if (library.hasItem(id)) {
            throw new IllegalArgumentException(
                    "An item with id '" + id
                            + "' already exists");
        }

        LibraryItem item = switch (type) {

            case "Book" ->
                    new Book(id, title, detail);

            case "DVD" ->
                    new DVD(id, title,
                            parseNumber(detail, "Duration"));

            case "Magazine" ->
                    new Magazine(id, title,
                            parseNumber(detail, "Issue number"));

            default ->
                    throw new IllegalArgumentException(
                            "Unknown item type: " + type);
        };

        itemDAO.insert(item);
        library.addItem(item);
    }

    public synchronized void addMember(
            String type, String id, String name) {

        if (type == null || id == null || name == null) {
            throw new IllegalArgumentException(
                    "Member details cannot be null");
        }

        id = id.trim();
        name = name.trim();

        Member member = switch (
                type.trim().toUpperCase()) {

            case "STUDENT" -> new Student(id, name);
            case "STAFF" -> new Staff(id, name);

            default ->
                    throw new IllegalArgumentException(
                            "Unknown member type: " + type);
        };

        final String memberId = id;

        if (library.getMembers().stream()
                .anyMatch(m ->
                        m.getMemberId().equals(memberId))) {
            throw new IllegalArgumentException(
                    "Duplicate member ID: " + id);
        }

        memberDAO.insert(member);
        library.addMember(member);
    }

    private int parseNumber(String value, String field) {

        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    field + " must be a whole number", e);
        }
    }

    public synchronized void borrow(
            String itemId, String memberId)
            throws ItemNotAvailableException {

        library.borrowItem(itemId, memberId);

        try {
            loanDAO.recordLoan(itemId, memberId);
        } catch (DataAccessException e) {

            try {
                library.returnItem(itemId);
            } catch (ItemNotAvailableException rollbackFailure) {
                e.addSuppressed(rollbackFailure);
            }

            throw e;
        }
    }

    public synchronized void giveBack(String itemId)
            throws ItemNotAvailableException {

        LibraryItem item = library.findItem(itemId);
        Member oldBorrower = item.getBorrower();

        library.returnItem(itemId);

        try {
            loanDAO.recordReturn(itemId);
        } catch (DataAccessException e) {

            if (oldBorrower != null) {
                try {
                    library.borrowItem(
                            itemId,
                            oldBorrower.getMemberId());
                } catch (ItemNotAvailableException rollbackFailure) {
                    e.addSuppressed(rollbackFailure);
                }
            }

            throw e;
        }
    }

    public List<LoanDAO.HistoryRow> loanHistory() {
        return loanDAO.history();
    }

    public List<LibraryItem> getItems() {
        return library.getItems();
    }

    public List<Member> getMembers() {
        return library.getMembers();
    }

    public List<LibraryItem> search(String text) {
        return library.search(text);
    }

    public String loanReport() {

        StringBuilder report =
                new StringBuilder("Items currently on loan:\n");

        library.loansPerMember().forEach((name, count) ->
                report.append(name)
                        .append(": ")
                        .append(count)
                        .append("\n"));

        report.append("Available: ")
                .append(library.availableItems().size());

        report.append(
                "\n\nBorrowed book titles (A-Z):\n");

        List<String> titles =
                library.borrowedBookTitles();

        if (titles.isEmpty()) {
            report.append("None");
        } else {
            titles.forEach(title ->
                    report.append("- ")
                            .append(title)
                            .append("\n"));
        }

        return report.toString();
    }

    public int countOverdue() {

        int days = Integer.getInteger(
                "lms.loan.days", 14);

        if (days < 0) {
            throw new IllegalArgumentException(
                    "Loan days cannot be negative");
        }

        return loanDAO.countOverdue(days);
    }
}
