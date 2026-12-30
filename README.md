
# Library Management System (LMS)

Java Object-Oriented Programming project developed for
SENG 12233 at the University of Kelaniya.

## Features

- Add Books, DVDs and Magazines
- Register Student and Staff members
- Borrow and Return library items
- Search by Title, ID and Author
- Loan Report and Loan History
- SQLite Database Persistence using JDBC
- Background Overdue Checker
- Import 10 Sample Books with Progress Bar
- Thread-safe Library operations

## Technologies

- Java 21
- Java Swing
- JDBC
- SQLite
- Maven
- Java Collections and Streams
- Multithreading and SwingWorker

## How to Run

Requirements:
- JDK 21
- Maven

Build:

```bash
mvn clean package
```

Run:

```bash
java -jar target/lms-1.0.jar
```

Overdue demo:

```bash
java -Dlms.loan.days=0 -jar target/lms-1.0.jar
```

## Architecture

MVC and DAO architecture:

- model: Book, DVD, Magazine, Member, Student, Staff
- service: Library, Repository, LibraryController, OverdueChecker
- dao: Database, ItemDAO, MemberDAO, LoanDAO
- ui: MainFrame, ImportWorker
- exception: Custom exceptions

## Threading

The Event Dispatch Thread updates Swing components.

SwingWorker performs the slow book import in the background.

OverdueChecker is a daemon thread that periodically checks
active loans.

## Screenshot

![LMS Final GUI](docs/week12-final-gui.png)

## Author

Name: [Your full name]
Index Number: [Your index number]
University: University of Kelaniya
