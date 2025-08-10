-- Create database
CREATE DATABASE IF NOT EXISTS first_database;

-- Switch to the database
USE first_database;

-- Drop existing tables
SET FOREIGN_KEY_CHECKS = 0;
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
SET FOREIGN_KEY_CHECKS = 1;

-- Create Teams table
CREATE TABLE teams (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    short_name VARCHAR(10) NOT NULL,
    logo_url VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Create Players table
CREATE TABLE players (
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Create Users table
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    avatar_url VARCHAR(255),
    total_votes INT DEFAULT 0,
    quiz_points INT DEFAULT 0,
    role VARCHAR(20) DEFAULT 'USER',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Create Vote Packages table
CREATE TABLE vote_packages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    votes INT NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Create User Votes table
CREATE TABLE user_votes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    package_id BIGINT,
    votes_remaining INT NOT NULL,
    purchase_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (package_id) REFERENCES vote_packages(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Create Quiz Questions table
CREATE TABLE quiz_questions (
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Create Quiz Answers table
CREATE TABLE quiz_answers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    question_id BIGINT,
    selected_answer TEXT NOT NULL,
    is_correct BOOLEAN,
    points_earned INT DEFAULT 0,
    answered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (question_id) REFERENCES quiz_questions(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Create Matchday Teams table
CREATE TABLE matchday_teams (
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Create Matchday Players table
CREATE TABLE matchday_players (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    matchday_team_id BIGINT,
    player_id BIGINT,
    vote_count INT DEFAULT 0,
    is_starting BOOLEAN DEFAULT FALSE,
    position_in_formation VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (matchday_team_id) REFERENCES matchday_teams(id),
    FOREIGN KEY (player_id) REFERENCES players(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Create Player Votes table
CREATE TABLE player_votes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    matchday_player_id BIGINT,
    votes INT NOT NULL,
    voted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (matchday_player_id) REFERENCES matchday_players(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Create User Notifications table
CREATE TABLE user_notifications (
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
