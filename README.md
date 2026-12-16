# CMS — Conference Management System

A desktop application for organising academic conferences end to end: creating a conference, building the programme committee, collecting paper submissions, running the peer-review process and handing the accepted papers over to an editor.

Developed by a team of four students for the *Software Engineering* course (a.y. 2024/25), University of Palermo. The analysis and design documents (RAD, SDD, ODD, in Italian) are in [`docs/`](docs).

## Features

Every user registers once and can then take part in many conferences with a different role in each one.

| Role | What they can do |
| --- | --- |
| **Author** | Submit papers (with topics) before the deadline, follow their submissions, read the reviews, enter a *role code* to join a conference with another role |
| **Chair** | Create and edit a conference and its deadlines, see participants and submitted papers, invite chairs, reviewers and editors, assign papers to reviewers, read the reviews and, after the final review, forward accepted papers to the editor |
| **Reviewer** (programme committee member) | Choose their topics, accept or refuse review requests, bid on papers assigned by broadcast, write reviews with score and confidential comments, delegate a paper to a sub-reviewer |
| **Sub-reviewer** | Review the papers delegated by a reviewer |
| **Editor** | Check the accepted papers forwarded by the chair |

Also available to everyone: registration, login, password change and password recovery.

Papers can be assigned to reviewers in several ways: manual proposals by the chair, matching on topics, or a **broadcast** where reviewers bid on the papers they want (the chair accepts or refuses the offers).

## Architecture

A classic layered design, with all layers running in the same desktop process:

```
JavaFX views (FXML)  →  Controllers  →  Services  →  DAOs (JDBC)  →  SQLite (app.db)
```

```
src
├── Main.java        JavaFX entry point
├── views            FXML screens (40)
├── controllers      one controller per screen
├── services         application logic (submission, assignment, reviews, …)
├── data/dao         JDBC data access, one DAO per entity
├── models           entities (User, Conferenza, Articolo, Revisione, Offerta, …)
└── utils            DatabaseManager, SceneManager, SessionManager
```

The SQLite database (`app.db`) and the `uploads/` folder for submitted papers are created automatically in the working directory on first launch; the schema is set up by `DatabaseManager` (users, roles, conferences, topics, papers, assignments, bids, reviews, sub-reviews and final versions).

## Tech stack

Java · JavaFX · FXML · SQLite via JDBC (`sqlite-jdbc` 3.49.1)

## Getting started

### Prerequisites

- JDK 21 or newer
- The [JavaFX SDK](https://gluonhq.com/products/javafx/) (matching your JDK)
- `lib/sqlite-jdbc-3.49.1.0.jar` (already in the repository)

### Build and run

Run these commands from the project root (the database file `app.db` is created there). Replace `/path/to/javafx-sdk` with your JavaFX SDK folder:

```bash
FX=/path/to/javafx-sdk/lib
CP=lib/sqlite-jdbc-3.49.1.0.jar

# compile
mkdir -p bin
javac --module-path $FX --add-modules javafx.controls,javafx.fxml \
      -cp $CP -d bin $(find src -name "*.java")
cp -r src/views bin/

# run
java --module-path $FX --add-modules javafx.controls,javafx.fxml \
     -cp bin:$CP Main
```

On Windows use `;` instead of `:` in the classpath.

## Documentation

| Document | Content |
| --- | --- |
| [`docs/RAD.docx`](docs/RAD.docx) | Requirements analysis: actors, functional and non-functional requirements, use cases, class and sequence diagrams, mock-ups |
| [`docs/SDD.docx`](docs/SDD.docx) | System design: architecture, subsystem decomposition, persistent data model |
| [`docs/ODD.docx`](docs/ODD.docx) | Object design: packages, interfaces, design guidelines |

## Known limitations

- Passwords are currently stored as entered, without hashing, although the design documents require it.
- Password recovery only checks that the email exists; no email is actually sent.
- The automatic deadline notifications (in-app and by email) described in the requirements are not implemented.

## License

Released under the [MIT License](LICENSE).
