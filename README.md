# Campus Hub - Helping Platform For Students

Campus Hub is a **console (terminal) based Java application** that gives students one place for
campus activities. There is no website and no GUI: you use numbered menus in the terminal.
All data is stored permanently in a **MySQL** database.

## Features (5 modules)

| Module | What a student can do |
|---|---|
| **Campus Feed** | Post messages and read recent posts with the poster's name |
| **Buy & Sell** | List items (name, description, price), view, search, delete own listings; seller name is shown |
| **Skill Exchange** | Offer a skill (OFFER) or request one (LEARN), view offers / requests, search |
| **Events** | View upcoming events, register, view own registrations. Duplicate registration is blocked |
| **Notice Board** | Read notices grouped by category, filter by category, search; date and description shown |

Plus **registration and login** (email + password). Passwords are saved as **salted PBKDF2 hashes**, never as plain text.

## Technologies

Java 17 | MySQL | JDBC (MySQL Connector/J) | Apache Maven | VS Code

## Project structure

```
CampusHub-Java/
├── pom.xml                      Maven configuration
├── README.md                    This file
├── .gitignore
├── database/
│   └── schema.sql               Creates the database, 7 tables and sample data
└── src/main/
    ├── java/com/campushub/
    │   ├── Main.java            Starts the program, welcome menu and main menu
    │   ├── database/DatabaseConnection.java   Connects Java to MySQL (JDBC)
    │   ├── auth/AuthService.java              Registration, login, password hashing
    │   ├── models/User.java                   Stores the logged-in student's data
    │   ├── modules/
    │   │   ├── CampusFeed.java
    │   │   ├── BuySell.java
    │   │   ├── SkillExchange.java
    │   │   ├── Events.java
    │   │   └── NoticeBoard.java
    │   └── utils/
    │       ├── InputHelper.java     Reads and checks keyboard input
    │       └── DisplayHelper.java   Titles, lines and date formatting
    └── resources/
        └── db.properties.example    Template for your database settings
```

## Database: `campus_hub`

| Table | Purpose |
|---|---|
| `users` | Student accounts (email is UNIQUE, password stored as hash) |
| `activities` | Campus Feed posts (FK -> users) |
| `items` | Buy & Sell listings (FK seller -> users) |
| `skills` | Skill Exchange listings, `type` is OFFER or LEARN (FK -> users) |
| `events` | College events (sample data included) |
| `event_registrations` | Who registered for which event. `UNIQUE (event_id, user_id)` prevents duplicates |
| `notices` | Notice Board (sample data included) |

## Setup and run (step by step)

### 1. Install the tools (one time)
- **JDK 17 or newer**: check with `java -version`
- **Apache Maven**: check with `mvn -v`
- **MySQL Server**: check with `mysql --version`
- **VS Code** with the "Extension Pack for Java"

### 2. Create the database
Open a terminal **inside the CampusHub-Java folder** and run:

```
mysql -u root -p
```

Type your MySQL password. When you see the `mysql>` prompt, type:

```
source database/schema.sql;
exit
```

This creates the database `campus_hub`, all tables and the sample events and notices.
(Running it again deletes the database and creates it fresh.)
*Alternative:* open `database/schema.sql` in MySQL Workbench and click the lightning button.

### 3. Create your own `db.properties` file
The real password must never be saved in the project files. So you create your own settings file:

1. Go to `src/main/resources/`.
2. Make a copy of `db.properties.example` and name the copy **`db.properties`**
   - Windows terminal: `copy src\main\resources\db.properties.example src\main\resources\db.properties`
   - Mac / Linux terminal: `cp src/main/resources/db.properties.example src/main/resources/db.properties`
3. Open `db.properties` and replace `YOUR_MYSQL_PASSWORD` with your real MySQL password:

```
db.url=jdbc:mysql://localhost:3306/campus_hub
db.username=root
db.password=my_real_password
```

Do not put quotes around the password. `db.properties` is listed in `.gitignore`, so it will not be uploaded to GitHub.

### 4. Run the project
In the terminal (inside the CampusHub-Java folder):

```
mvn -q compile exec:java
```

The first run downloads the MySQL driver, so it needs internet and may take a minute.
The welcome menu then appears. Register a student, log in, and use the modules.

## How the program works (for viva)

1. `Main` starts and checks the database connection.
2. The student registers or logs in (`AuthService`).
3. After login, the main menu opens one of five module classes.
4. A module reads input with `InputHelper`, builds a SQL query with `PreparedStatement`,
   and `DatabaseConnection` sends it to MySQL through JDBC.
5. MySQL returns the data and the module prints it in the terminal.

**Key points to explain**
- `PreparedStatement` with `?` placeholders protects against SQL injection.
- `try-with-resources` closes connections automatically.
- Passwords: random salt + PBKDF2 (65,536 rounds) - the real password is never stored.
- Duplicate event registration is prevented twice: a check in Java **and** a `UNIQUE` key in the database.
- A student can delete only their own listings (`WHERE item_id = ? AND seller_id = ?`).
- Each module is a separate class, so the code is modular and easy to extend.

## Troubleshooting

| Problem | Solution |
|---|---|
| `db.properties was not found` | Do step 3 (copy the example file and name it `db.properties`) |
| `Access denied for user 'root'` | The password in `db.properties` is wrong |
| `Communications link failure` / connection refused | MySQL is not running. Start the MySQL service |
| `Unknown database 'campus_hub'` | Do step 2 (run `schema.sql`) |
| `Public Key Retrieval is not allowed` | Change `db.url` to `jdbc:mysql://localhost:3306/campus_hub?allowPublicKeyRetrieval=true&useSSL=false` |
| `mvn` is not recognized | Maven is not installed or not added to PATH. Restart the terminal after installing |
| `release version 17 not supported` | Your JDK is older than 17. Install JDK 17 or newer |
| Changed `db.properties` but nothing changes | Run `mvn -q compile exec:java` again |
