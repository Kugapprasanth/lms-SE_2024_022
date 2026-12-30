
package lms.service;

import lms.exception.ItemNotAvailableException;
import lms.model.*;
import java.util.List;

public class LibraryController {

    private final Library library;

    public LibraryController(Library library) {
        this.library = library;
    }

    public void addItem(String type, String id,
                        String title, String detail) {

        id = id.trim();
        title = title.trim();
        detail = detail.trim();

        if (library.hasItem(id)) {
            throw new IllegalArgumentException(
                    "An item with id '" + id
                            + "' already exists");
        }

        switch (type) {
            case "Book":
                library.addItem(
                        new Book(id, title, detail));
                break;

            case "DVD":
                library.addItem(
                        new DVD(id, title,
                                parseNumber(detail, "Duration")));
                break;

            case "Magazine":
                library.addItem(
                        new Magazine(id, title,
                                parseNumber(detail, "Issue number")));
                break;

            default:
                throw new IllegalArgumentException(
                        "Unknown item type: " + type);
        }
    }

    private int parseNumber(String value, String field) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    field + " must be a whole number");
        }
    }

    public void borrow(String itemId, String memberId)
            throws ItemNotAvailableException {
        library.borrowItem(itemId, memberId);
    }

    public void giveBack(String itemId)
            throws ItemNotAvailableException {
        library.returnItem(itemId);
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

        StringBuilder report = new StringBuilder(
                "Items currently on loan:\n");

        library.loansPerMember().forEach((name, count) ->
                report.append(name)
                        .append(": ")
                        .append(count)
                        .append("\n")
        );

        report.append("Available: ")
                .append(library.availableItems().size());

        report.append("\n\nBorrowed book titles (A-Z):\n");

        List<String> titles = library.borrowedBookTitles();

        if (titles.isEmpty()) {
            report.append("None");
        } else {
            titles.forEach(title ->
                    report.append("- ")
                            .append(title)
                            .append("\n")
            );
        }

        return report.toString();
    }
}
