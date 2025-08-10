CREATE DATABASE IF NOT EXISTS first_database;
USE first_database;

-- Drop tables if they exist
DROP TABLE IF EXISTS quiz_answers;
DROP TABLE IF EXISTS quiz_questions;
DROP TABLE IF EXISTS vote_packages;
DROP TABLE IF EXISTS player_votes;
DROP TABLE IF EXISTS matchday_players;
DROP TABLE IF EXISTS matchday_teams;
DROP TABLE IF EXISTS user_notifications;
DROP TABLE IF EXISTS user_votes;
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS players;
DROP TABLE IF EXISTS teams;

-- Create Teams table
CREATE TABLE IF NOT EXISTS teams (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    short_name VARCHAR(10) NOT NULL,
    logo_url VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create Players table
CREATE TABLE IF NOT EXISTS players (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    team_id BIGINT,
    jersey_number INT NOT NULL,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    position VARCHAR(20) NOT NULL,
    nationality VARCHAR(50) NOT NULL,
    is_captain BOOLEAN DEFAULT FALSE,
    is_vice_captain BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (team_id) REFERENCES teams(id)
);

-- Create Users table
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    avatar_url VARCHAR(255),
    total_votes INT DEFAULT 0,
    quiz_points INT DEFAULT 0,
    role VARCHAR(20) DEFAULT 'USER',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create Vote Packages table
CREATE TABLE IF NOT EXISTS vote_packages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    votes INT NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create User Votes table
CREATE TABLE IF NOT EXISTS user_votes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    package_id BIGINT,
    votes_remaining INT NOT NULL,
    purchase_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (package_id) REFERENCES vote_packages(id)
);

-- Create Quiz Questions table
CREATE TABLE IF NOT EXISTS quiz_questions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    question TEXT NOT NULL,
    correct_answer TEXT NOT NULL,
    option1 TEXT NOT NULL,
    option2 TEXT NOT NULL,
    option3 TEXT NOT NULL,
    option4 TEXT NOT NULL,
    points INT DEFAULT 10,
    difficulty VARCHAR(20) DEFAULT 'MEDIUM',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create Quiz Answers table
CREATE TABLE IF NOT EXISTS quiz_answers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    question_id BIGINT,
    selected_answer TEXT NOT NULL,
    is_correct BOOLEAN,
    points_earned INT DEFAULT 0,
    answered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (question_id) REFERENCES quiz_questions(id)
);

-- Create Matchday Teams table
CREATE TABLE IF NOT EXISTS matchday_teams (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    team_id BIGINT,
    match_date TIMESTAMP NOT NULL,
    voting_end_time TIMESTAMP NOT NULL,
    head_coach_id BIGINT,
    assistant_coach_id BIGINT,
    is_finalized BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (team_id) REFERENCES teams(id),
    FOREIGN KEY (head_coach_id) REFERENCES users(id),
    FOREIGN KEY (assistant_coach_id) REFERENCES users(id)
);

-- Create Matchday Players table
CREATE TABLE IF NOT EXISTS matchday_players (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    matchday_team_id BIGINT,
    player_id BIGINT,
    vote_count INT DEFAULT 0,
    is_starting BOOLEAN DEFAULT FALSE,
    position_in_formation VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (matchday_team_id) REFERENCES matchday_teams(id),
    FOREIGN KEY (player_id) REFERENCES players(id)
);

-- Create Player Votes table
CREATE TABLE IF NOT EXISTS player_votes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    matchday_player_id BIGINT,
    votes INT NOT NULL,
    voted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (matchday_player_id) REFERENCES matchday_players(id)
);

-- Create User Notifications table
CREATE TABLE IF NOT EXISTS user_notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    title VARCHAR(100) NOT NULL,
    message TEXT NOT NULL,
    type VARCHAR(50) NOT NULL,
    link VARCHAR(255),
    is_read BOOLEAN DEFAULT FALSE,
    icon_class VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Insert sample data for teams
INSERT INTO teams (name, short_name, logo_url) VALUES
('Simba Sports Club', 'SIMBA', '/images/teams/simba.png'),
('Young Africans Sports Club', 'YANGA', '/images/teams/yanga.png');

-- Insert Simba SC players
INSERT INTO players (team_id, jersey_number, first_name, last_name, position, nationality, is_captain, is_vice_captain) VALUES
(1, 1, 'Ally', 'Salim Juma', 'GK', 'Tanzania', FALSE, FALSE),
(1, 2, 'Karaboue', 'Chamou', 'DF', 'Ivory Coast', FALSE, FALSE),
(1, 3, 'David', 'Kameta', 'DF', 'Tanzania', FALSE, FALSE),
(1, 14, 'Abdulrazack', 'Hamza', 'DF', 'Tanzania', FALSE, FALSE),
(1, 5, 'Awesu', 'Ally Awesu', 'MF', 'Tanzania', FALSE, FALSE),
(1, 6, 'Fabrice', 'Ngoma', 'MF', 'DR Congo', FALSE, TRUE),
(1, 7, 'Joshua', 'Mutale', 'FW', 'Zambia', FALSE, FALSE),
(1, 8, 'Omary', 'Abdallah Omary', 'MF', 'Tanzania', FALSE, FALSE),
(1, 10, 'Jean Charles', 'Ahoua', 'MF', 'Ivory Coast', FALSE, FALSE),
(1, 11, 'Steven', 'Mukwala', 'FW', 'Uganda', FALSE, FALSE),
(1, 12, 'Shomari', 'Kapombe', 'DF', 'Tanzania', FALSE, TRUE),
(1, 13, 'Lionel', 'Ateba', 'MF', 'Cameroon', FALSE, FALSE),
(1, 15, 'Mohammed', 'Husseini', 'DF', 'Tanzania', TRUE, FALSE),
(1, 17, 'Débora Fernandes', 'Mavambo', 'MF', 'Congo', FALSE, FALSE),
(1, 19, 'Mzamiru', 'Yassin', 'MF', 'Tanzania', FALSE, FALSE),
(1, 20, 'Che', 'Malone Jr', 'DF', 'Cameroon', FALSE, FALSE),
(1, 21, 'Yusuph', 'Kagoma', 'MF', 'Tanzania', FALSE, FALSE),
(1, 22, 'Ayoub', 'Lakred', 'GK', 'Morocco', FALSE, FALSE),
(1, 23, 'Salehe', 'Karabaka', 'MF', 'Tanzania', FALSE, FALSE),
(1, 24, 'Kelvin', 'Kijiri', 'DF', 'Tanzania', FALSE, FALSE),
(1, 25, 'Augustine', 'Okejepha', 'MF', 'Nigeria', FALSE, FALSE),
(1, 28, 'Aishi', 'Manula', 'GK', 'Tanzania', FALSE, FALSE),
(1, 29, 'Valentine', 'Nouma', 'DF', 'Burkina Faso', FALSE, FALSE),
(1, 30, 'Hussein Abel', 'Thomas', 'GK', 'Tanzania', FALSE, FALSE),
(1, 36, 'Ladaki', 'Chasambi', 'MF', 'Tanzania', FALSE, FALSE),
(1, 37, 'Edwin', 'Balua', 'FW', 'Tanzania', FALSE, FALSE),
(1, 38, 'Denis', 'Kibu', 'FW', 'Tanzania', FALSE, FALSE);

-- Insert Yanga SC players
INSERT INTO players (team_id, jersey_number, first_name, last_name, position, nationality, is_captain, is_vice_captain) VALUES
(2, 1, 'Khomeny', 'Abubakary', 'GK', 'Tanzania', FALSE, FALSE),
(2, 39, 'Djigui', 'Diarra', 'GK', 'Mali', FALSE, FALSE),
(2, 2, 'Aziz', 'Andabwile', 'MF', 'Tanzania', FALSE, FALSE),
(2, 23, 'Shedrak', 'Boka', 'DF', 'DR Congo', FALSE, FALSE),
(2, 3, 'Bakari', 'Mwamnyeto', 'DF', 'Tanzania', TRUE, FALSE),
(2, 4, 'Ibrahim', 'Hamad', 'DF', 'Tanzania', FALSE, FALSE),
(2, 5, 'Dickson', 'Job', 'DF', 'Tanzania', FALSE, TRUE),
(2, 60, 'Israel', 'Mwenda', 'DF', 'Tanzania', FALSE, FALSE),
(2, 30, 'Nickson', 'Kibabage', 'DF', 'Tanzania', FALSE, FALSE),
(2, 7, 'Maxi', 'Nzengeli', 'MF', 'DR Congo', FALSE, FALSE),
(2, 8, 'Khalid', 'Aucho', 'MF', 'Uganda', FALSE, FALSE),
(2, 10, 'Stephane', 'Aziz Ki', 'FW', 'Burkina Faso', FALSE, FALSE),
(2, 19, 'Jonathan', 'Ikangalombo', 'FW', 'DR Congo', FALSE, FALSE),
(2, 38, 'Duke', 'Abuya', 'MF', 'Kenya', FALSE, FALSE),
(2, 20, 'Jonas', 'Mkude', 'MF', 'Tanzania', FALSE, FALSE),
(2, 40, 'Denis', 'Nkane', 'FW', 'Tanzania', FALSE, FALSE),
(2, 22, 'Sheikhan', 'Ibrahim', 'MF', 'Tanzania', FALSE, FALSE),
(2, 24, 'Clement', 'Mzize', 'FW', 'Tanzania', FALSE, FALSE),
(2, 29, 'Prince', 'Dube', 'FW', 'Zimbabwe', FALSE, FALSE),
(2, 12, 'Faridi', 'Mussa', 'FW', 'Tanzania', FALSE, FALSE),
(2, 15, 'Kibwana', 'Shomari', 'DF', 'Tanzania', FALSE, FALSE),
(2, 16, 'Abuutwalib', 'Mshery', 'GK', 'Tanzania', FALSE, FALSE),
(2, 17, 'Clatous', 'Chama', 'MF', 'Zambia', FALSE, FALSE),
(2, 18, 'Salum', 'Abubakar', 'MF', 'Tanzania', FALSE, FALSE);

-- Insert sample quiz questions
INSERT INTO quiz_questions (question, correct_answer, option1, option2, option3, option4, points, difficulty) VALUES
('Who is the current captain of Simba SC?', 'Mohammed Husseini', 'Fabrice Ngoma', 'Mohammed Husseini', 'Shomari Kapombe', 'Aishi Manula', 10, 'EASY'),
('Which player from Yanga SC wears jersey number 10?', 'Stephane Aziz Ki', 'Khalid Aucho', 'Stephane Aziz Ki', 'Jonathan Ikangalombo', 'Prince Dube', 10, 'EASY'),
('How many foreign players does Simba SC have in their squad?', '8', '6', '7', '8', '9', 15, 'MEDIUM'),
('Which country has the most foreign players in Yanga SC?', 'DR Congo', 'Uganda', 'DR Congo', 'Burkina Faso', 'Zimbabwe', 15, 'MEDIUM'),
('Who are the vice-captains of Simba SC?', 'Fabrice Ngoma and Shomari Kapombe', 'Mohammed Husseini and Fabrice Ngoma', 'Fabrice Ngoma and Shomari Kapombe', 'Shomari Kapombe and Aishi Manula', 'None of the above', 20, 'HARD'),
('How many goalkeepers does Yanga SC have in their squad?', '3', '2', '3', '4', '5', 10, 'EASY'),
('Which player from Simba SC is from the Republic of the Congo?', 'Débora Fernandes Mavambo', 'Fabrice Ngoma', 'Lionel Ateba', 'Débora Fernandes Mavambo', 'Valentine Nouma', 15, 'MEDIUM'),
('Who is the captain of Yanga SC?', 'Bakari Mwamnyeto', 'Dickson Job', 'Bakari Mwamnyeto', 'Khalid Aucho', 'Jonas Mkude', 10, 'EASY'),
('How many Tanzanian players are in Simba SC squad?', '15', '13', '14', '15', '16', 20, 'HARD'),
('Which two countries have goalkeeper representatives in Simba SC?', 'Tanzania and Morocco', 'Tanzania and Morocco', 'Tanzania and Uganda', 'Morocco and Mali', 'Tanzania and Mali', 20, 'HARD');

-- Insert sample vote packages
INSERT INTO vote_packages (name, votes, price) VALUES
('Basic', 50, 4.99),
('Premium', 150, 9.99),
('Ultimate', 500, 24.99);
