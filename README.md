# 🧠 Online Quiz System

A Java-based desktop quiz application that allows users to log in, take timed quizzes, and view their results. This project uses JavaFX/Swing for the GUI and MySQL for backend data storage.

## 🚀 Features

- 🔐 **User Login System** – Secure login using database credentials
- 🎲 **Randomized Questions** – Questions are randomized for each quiz session
- ⏲️ **Quiz Timer** – Countdown timer limits the duration of each quiz
- 📝 **Scoring Logic** – Automatic scoring based on selected answers
- 🗃️ **Results Storage** – All attempts are recorded in MySQL database
- 📊 **Result Display** – View score along with correct answers after submission

---

## 🛠️ Tech Stack

| Technology  | Description                      |
|-------------|----------------------------------|
| Java        | Core programming language        |
| JavaFX/Swing| GUI design and user interface    |
| MySQL       | Backend relational database      |
| JDBC        | Database connectivity            |

---

## 🧱 Database Schema Overview

1. **Users Table**
   - `id` (INT, PK)
   - `username` (VARCHAR)
   - `password` (VARCHAR)

2. **Quizzes Table**
   - `id` (INT, PK)
   - `title` (VARCHAR)

3. **Questions Table**
   - `id` (INT, PK)
   - `quiz_id` (FK to quizzes)
   - `question_text` (TEXT)
   - `option_a`, `option_b`, `option_c`, `option_d` (VARCHAR)
   - `correct_option` (CHAR)

4. **Results Table**
   - `id` (INT, PK)
   - `user_id` (FK to users)
   - `quiz_id` (FK to quizzes)
   - `score` (INT)
   - `timestamp` (DATETIME)

> 🧾 See `db_schema.sql` for full DDL.

---

## 📸 Screenshots

> 📷 Include screenshots here:
- Login Page
- Quiz Interface with Timer
- Result Display with Correct Answers

---

## 📋 How to Run the Project

1. Clone the repository:
   ```bash
   git clone https://github.com/yourusername/online-quiz-system.git
Import the project into your Java IDE (Eclipse, IntelliJ, or NetBeans).

Setup the MySQL database:

Run the script db_schema.sql in your MySQL workbench or CLI.

Update DBConnection.java with your local MySQL credentials.

Run the application from your IDE or using:

bash
Copy
Edit
java Main
