
package lms;

import lms.dao.Database;
import lms.dao.ItemDAO;
import lms.dao.LoanDAO;
import lms.dao.MemberDAO;
import lms.exception.DataAccessException;
import lms.model.Book;
import lms.model.Student;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class DaoDemo {

    public static void main(String[] args) throws IOException {

        Path demoFile = Files.createTempFile(
                "lms-dao-demo-", ".db");

        demoFile.toFile().deleteOnExit();

        System.setProperty(
                "lms.db.url",
                "jdbc:sqlite:" + demoFile
        );

        Database.init();

        ItemDAO itemDAO = new ItemDAO();
        MemberDAO memberDAO = new MemberDAO();
        LoanDAO loanDAO = new LoanDAO();

        itemDAO.insert(
                new Book(
                        "B100",
                        "Head First Java",
                        "Kathy Sierra"
                )
        );

        itemDAO.insert(
                new Book(
                        "B101",
                        "Foreign Key Test",
                        "Demo Author"
                )
        );

        memberDAO.insert(
                new Student("M100", "Amal Fernando")
        );

        System.out.println(
                "--- items: " + itemDAO.findAll().size());

        System.out.println(
                "--- members: " + memberDAO.findAll().size());

        loanDAO.recordLoan("B100", "M100");

        System.out.println(
                "--- open loans after borrow: "
                        + loanDAO.findOpenLoans().size());

        loanDAO.recordReturn("B100");

        System.out.println(
                "--- open loans after return: "
                        + loanDAO.findOpenLoans().size());

        System.out.println("--- history (JOIN) ---");

        for (LoanDAO.HistoryRow row : loanDAO.history()) {

            System.out.printf(
                    "%s | %s | %s | %s%n",
                    row.borrowedAt(),
                    row.itemTitle(),
                    row.memberName(),
                    row.returnedAt() == null
                            ? "(on loan)"
                            : row.returnedAt()
            );
        }

        System.out.println(
                "--- foreign key check: unknown member ---");

        try {

            loanDAO.recordLoan("B101", "M404");

            System.out.println(
                    "Unexpected: invalid loan accepted!");

        } catch (DataAccessException e) {

            System.out.println(
                    "Rejected: " + e.getMessage());
        }
    }
}
