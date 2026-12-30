
package lms.service;

import lms.exception.ItemNotAvailableException;
import lms.exception.MemberNotFoundException;
import lms.model.Book;
import lms.model.DVD;
import lms.model.LibraryItem;
import lms.model.Loanable;
import lms.model.Member;
import lms.model.Reservable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class Library {

    private final Repository<LibraryItem> items =
            new Repository<>(LibraryItem::getId);

    private final Repository<Member> members =
            new Repository<>(Member::getMemberId);

    public synchronized void addItem(LibraryItem item) {
        items.add(item);
    }

    public synchronized void addItem(Book book) {
        items.add(book);
    }

    public synchronized void addItem(DVD dvd) {
        items.add(dvd);
    }

    public synchronized void addMember(Member member) {
        members.add(member);
    }

    public synchronized List<LibraryItem> getItems() {
        return items.findAll();
    }

    public synchronized List<Member> getMembers() {
        return members.findAll();
    }

    public synchronized void listItems() {
        for (LibraryItem item : items.findAll()) {
            System.out.println(item);
        }
    }

    public synchronized void listMembers() {
        for (Member member : members.findAll()) {
            System.out.println(member);
        }
    }

    public synchronized void printAllLateFees(int daysLate) {
        System.out.println(
                "--- Late fees if " + daysLate + " day(s) late ---");

        for (LibraryItem item : items.findAll()) {
            System.out.println(
                    item.getTitle() + ": "
                            + item.calculateLateFee(daysLate));
        }
    }

    public synchronized void streamIfPossible(LibraryItem item) {
        if (item instanceof DVD dvd) {
            System.out.println(
                    "Streaming \"" + dvd.getTitle() + "\" ("
                            + dvd.getDurationMinutes() + " min)...");
        } else {
            System.out.println(
                    item.getTitle()
                            + " cannot be streamed - it isn't a DVD.");
        }
    }

    public synchronized void lend(Loanable thing, Member member)
            throws ItemNotAvailableException {
        thing.loan(member);
    }

    public synchronized void reserveIfPossible(
            LibraryItem item, Member member) {
        if (item instanceof Reservable reservable) {
            reservable.reserve(member);
        } else {
            System.out.println(
                    item.getTitle() + " cannot be reserved.");
        }
    }

    public synchronized void printMembersByActivity() {
        List<Member> ranked =
                new ArrayList<>(members.findAll());

        Collections.sort(ranked);

        System.out.println(
                "--- Members ranked by activity ---");

        for (Member member : ranked) {
            System.out.println(
                    member.getName() + " ("
                            + member.getBorrowedCount()
                            + " borrowed)");
        }
    }

    public synchronized Member findMember(String memberId) {
        return members.findById(memberId)
                .orElseThrow(() ->
                        new MemberNotFoundException(memberId));
    }

    public synchronized LibraryItem findItem(String itemId)
            throws ItemNotAvailableException {
        return items.findById(itemId)
                .orElseThrow(() ->
                        new ItemNotAvailableException(
                                "No item with id '" + itemId + "'"));
    }

    public synchronized void borrowItem(
            String itemId, String memberId)
            throws ItemNotAvailableException {

        Member member = findMember(memberId);
        LibraryItem item = findItem(itemId);

        item.loan(member);
    }

    public synchronized void returnItem(String itemId)
            throws ItemNotAvailableException {

        LibraryItem item = findItem(itemId);
        item.returnItem();
    }

    public synchronized boolean hasItem(String id) {
        return items.exists(id);
    }

    public synchronized List<LibraryItem> search(String text) {

        String query = text == null
                ? ""
                : text.trim().toLowerCase(Locale.ROOT);

        return items.search(item ->
                item.getTitle()
                        .toLowerCase(Locale.ROOT)
                        .contains(query)

                        || item.getId()
                        .toLowerCase(Locale.ROOT)
                        .contains(query)

                        || (item instanceof Book book
                        && book.getAuthor()
                        .toLowerCase(Locale.ROOT)
                        .contains(query))
        );
    }

    public synchronized Map<String, Long> loansPerMember() {

        return items.findAll().stream()
                .filter(LibraryItem::isBorrowed)
                .filter(item -> item.getBorrower() != null)
                .collect(Collectors.groupingBy(
                        item -> item.getBorrower().getName(),
                        TreeMap::new,
                        Collectors.counting()));
    }

    public synchronized List<LibraryItem> availableItems() {

        return items.findAll().stream()
                .filter(item -> !item.isBorrowed())
                .sorted(Comparator.comparing(
                        LibraryItem::getTitle,
                        String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList());
    }

    public synchronized List<String> borrowedBookTitles() {

        return items.findAll().stream()
                .filter(LibraryItem::isBorrowed)
                .filter(item -> item instanceof Book)
                .map(LibraryItem::getTitle)
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .collect(Collectors.toList());
    }
}
