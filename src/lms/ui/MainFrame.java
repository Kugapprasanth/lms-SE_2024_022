
package lms.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

import lms.model.Book;
import lms.model.DVD;
import lms.model.LibraryItem;
import lms.model.Magazine;
import lms.service.Library;

public class MainFrame extends JFrame {

    private final Library library;
    private final DefaultTableModel tableModel;

    public MainFrame(Library library) {

        this.library = library;


        setTitle("Library Management System");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLayout(new BorderLayout(8, 8));


        JLabel heading = new JLabel(
                "Library Management System",
                SwingConstants.CENTER
        );

        heading.setFont(
                new Font("SansSerif", Font.BOLD, 20)
        );

        heading.setBorder(
                BorderFactory.createEmptyBorder(10, 0, 8, 0)
        );

        add(heading, BorderLayout.NORTH);


        String[] columns = {
                "ID",
                "Title",
                "Type",
                "Detail",
                "Status"
        };

        tableModel = new DefaultTableModel(columns, 0);

        JTable itemTable = new JTable(tableModel);

        itemTable.setFillsViewportHeight(true);

        JScrollPane scrollPane = new JScrollPane(itemTable);

        add(scrollPane, BorderLayout.CENTER);

        JPanel formPanel = new JPanel(
                new GridLayout(0, 2, 6, 8)
        );
        formPanel.setBorder(
                BorderFactory.createTitledBorder("New item")
        );

        JComboBox<String> typeComboBox =
                new JComboBox<>(
                        new String[]{
                                "Book",
                                "DVD",
                                "Magazine"
                        }
                );

        JTextField idField = new JTextField();
        JTextField titleField = new JTextField();
        JTextField detailField = new JTextField();

        JButton addItemButton = new JButton("Add Item");

        formPanel.add(new JLabel("Type:"));
        formPanel.add(typeComboBox);

        formPanel.add(new JLabel("ID:"));
        formPanel.add(idField);

        formPanel.add(new JLabel("Title:"));
        formPanel.add(titleField);

        formPanel.add(new JLabel("Detail:"));
        formPanel.add(detailField);

        formPanel.add(new JLabel(""));
        formPanel.add(addItemButton);


        JPanel formWrapper = new JPanel(
                new BorderLayout()
        );

        formWrapper.setPreferredSize(
                new Dimension(250, 0)
        );

        formWrapper.add(formPanel, BorderLayout.NORTH);

        add(formWrapper, BorderLayout.WEST);
        JPanel southPanel = new JPanel(
                new BorderLayout()
        );

        JLabel statusLabel = new JLabel(" Ready");

        southPanel.add(statusLabel, BorderLayout.WEST);

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        JButton borrowButton = new JButton("Borrow");
        JButton returnButton = new JButton("Return");

        buttonPanel.add(borrowButton);
        buttonPanel.add(returnButton);

        southPanel.add(buttonPanel, BorderLayout.EAST);

        add(southPanel, BorderLayout.SOUTH);


        refreshTable();

        setSize(820, 460);

        setLocationRelativeTo(null);
    }


    public void refreshTable() {

        tableModel.setRowCount(0);

        for (LibraryItem item : library.getItems()) {

            String type;
            String detail;

            if (item instanceof Book book) {

                type = "Book";
                detail = book.getAuthor();

            } else if (item instanceof DVD dvd) {

                type = "DVD";
                detail = dvd.getDurationMinutes() + " min";

            } else if (item instanceof Magazine magazine) {

                type = "Magazine";
                detail = "Issue " + magazine.getIssueNumber();

            } else {

                type = item.getClass().getSimpleName();
                detail = "";
            }

            String status = item.isBorrowed()
                    ? "Borrowed"
                    : "Available";

            tableModel.addRow(new Object[]{
                    item.getId(),
                    item.getTitle(),
                    type,
                    detail,
                    status
            });
        }
    }
}
