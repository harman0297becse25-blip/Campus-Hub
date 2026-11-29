-- =====================================================================
--  Campus Hub - Helping Platform For Students
--  MySQL database script
--
--  HOW TO RUN:   mysql -u root -p < database/schema.sql
--
--  WARNING: This script deletes the old "campus_hub" database (if it
--  exists) and creates a fresh one, so running it again resets all data.
-- =====================================================================

DROP DATABASE IF EXISTS campus_hub;
CREATE DATABASE campus_hub;
USE campus_hub;

-- ---------------------------------------------------------------------
-- 1. users : student accounts (password is stored as a salted hash)
-- ---------------------------------------------------------------------
CREATE TABLE users (
    user_id       INT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(100) NOT NULL,
    email         VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ---------------------------------------------------------------------
-- 2. activities : Campus Feed posts
-- ---------------------------------------------------------------------
CREATE TABLE activities (
    activity_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id     INT NOT NULL,
    message     VARCHAR(500) NOT NULL,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- ---------------------------------------------------------------------
-- 3. items : Buy & Sell listings
-- ---------------------------------------------------------------------
CREATE TABLE items (
    item_id     INT AUTO_INCREMENT PRIMARY KEY,
    seller_id   INT NOT NULL,
    name        VARCHAR(100) NOT NULL,
    description VARCHAR(255) NOT NULL,
    price       DECIMAL(10,2) NOT NULL,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (seller_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- ---------------------------------------------------------------------
-- 4. skills : Skill Exchange listings (OFFER = I can teach,
--             LEARN = I want to learn)
-- ---------------------------------------------------------------------
CREATE TABLE skills (
    skill_id    INT AUTO_INCREMENT PRIMARY KEY,
    user_id     INT NOT NULL,
    skill_name  VARCHAR(100) NOT NULL,
    description VARCHAR(255) NOT NULL,
    type        ENUM('OFFER', 'LEARN') NOT NULL,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- ---------------------------------------------------------------------
-- 5. events : college events
-- ---------------------------------------------------------------------
CREATE TABLE events (
    event_id    INT AUTO_INCREMENT PRIMARY KEY,
    title       VARCHAR(150) NOT NULL,
    description VARCHAR(255) NOT NULL,
    event_date  DATE NOT NULL,
    venue       VARCHAR(100) NOT NULL
);

-- ---------------------------------------------------------------------
-- 6. event_registrations : which student registered for which event.
--    UNIQUE (event_id, user_id) stops duplicate registrations.
-- ---------------------------------------------------------------------
CREATE TABLE event_registrations (
    registration_id INT AUTO_INCREMENT PRIMARY KEY,
    event_id        INT NOT NULL,
    user_id         INT NOT NULL,
    registered_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (event_id) REFERENCES events(event_id) ON DELETE CASCADE,
    FOREIGN KEY (user_id)  REFERENCES users(user_id)   ON DELETE CASCADE,
    UNIQUE (event_id, user_id)
);

-- ---------------------------------------------------------------------
-- 7. notices : Notice Board
-- ---------------------------------------------------------------------
CREATE TABLE notices (
    notice_id   INT AUTO_INCREMENT PRIMARY KEY,
    title       VARCHAR(150) NOT NULL,
    category    VARCHAR(50)  NOT NULL,
    description VARCHAR(500) NOT NULL,
    notice_date DATE NOT NULL
);

-- =====================================================================
--  SAMPLE DATA (dates are relative to today, so events are always upcoming)
-- =====================================================================
INSERT INTO events (title, description, event_date, venue) VALUES
('Tech Fest 2026',        'Coding contest, robotics demo and project exhibition.',      DATE_ADD(CURDATE(), INTERVAL 7 DAY),  'Main Auditorium'),
('Annual Sports Meet',    'Track and field events, cricket and football matches.',      DATE_ADD(CURDATE(), INTERVAL 14 DAY), 'College Ground'),
('Cultural Night',        'Music, dance and drama performances by students.',           DATE_ADD(CURDATE(), INTERVAL 21 DAY), 'Open Air Theatre'),
('Career Guidance Talk',  'Industry experts share tips on placements and interviews.',  DATE_ADD(CURDATE(), INTERVAL 10 DAY), 'Seminar Hall'),
('Java Workshop',         'Hands-on beginner workshop on Java, JDBC and MySQL.',        DATE_ADD(CURDATE(), INTERVAL 5 DAY),  'Computer Lab 2');

INSERT INTO notices (title, category, description, notice_date) VALUES
('Mid-Semester Exam Schedule', 'Exams',     'Mid-semester exams will start next month. The detailed timetable is available at the examination office.', DATE_SUB(CURDATE(), INTERVAL 2 DAY)),
('Exam Form Last Date',        'Exams',     'The last date to submit the exam form is this Friday. Late forms will not be accepted.',                    DATE_SUB(CURDATE(), INTERVAL 5 DAY)),
('Campus Placement Drive',     'Placements','A leading IT company will visit the campus for a placement drive. Final-year students should register.',     DATE_SUB(CURDATE(), INTERVAL 1 DAY)),
('Resume Workshop',            'Placements','A resume writing workshop will be held in the placement cell for all final-year students.',                  DATE_SUB(CURDATE(), INTERVAL 6 DAY)),
('Library Timing Change',      'General',   'From Monday, the library will remain open from 8:00 AM to 8:00 PM on all working days.',                    DATE_SUB(CURDATE(), INTERVAL 3 DAY)),
('Scholarship Applications',   'Academic',  'Applications for merit scholarships are now open. Submit the form at the administration office.',          DATE_SUB(CURDATE(), INTERVAL 4 DAY)),
('Hostel Room Inspection',     'Hostel',    'Room inspection will be held in all hostel blocks this weekend. Please keep your rooms clean.',             DATE_SUB(CURDATE(), INTERVAL 7 DAY));
