-- =====================================================
-- BE THE CHAMPION COACH - CLEAN ALIGNED DATABASE SCHEMA
-- Version: 5.0 - Aligned with Entity Models
-- =====================================================

-- Drop and recreate database to ensure clean state
DROP DATABASE IF EXISTS bethecoach_db;
CREATE DATABASE bethecoach_db;
USE bethecoach_db;

-- =====================================================
-- CORE TABLES (Aligned with Entity Models)
-- =====================================================

-- Teams table (aligned with Team.java)
CREATE TABLE teams (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    short_name VARCHAR(20) NOT NULL,
    logo_url VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_team_name (name),
    UNIQUE KEY uk_team_short_name (short_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Players table (aligned with Player.java)
CREATE TABLE players (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    team_id BIGINT NOT NULL,
    jersey_number INT NOT NULL,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    position ENUM('GK', 'DF', 'MF', 'FW') NOT NULL,
    nationality VARCHAR(50) NOT NULL,
    is_captain BOOLEAN DEFAULT FALSE,
    is_vice_captain BOOLEAN DEFAULT FALSE,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (team_id) REFERENCES teams(id) ON DELETE CASCADE,
    UNIQUE KEY uk_jersey_team (team_id, jersey_number),
    INDEX idx_team_position (team_id, position),
    INDEX idx_position (position),
    INDEX idx_nationality (nationality)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Users table (aligned with User.java)
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(100) NOT NULL,
    phone_number VARCHAR(20) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    first_name VARCHAR(50),
    last_name VARCHAR(50),
    avatar_url VARCHAR(255),
    is_email_verified BOOLEAN DEFAULT FALSE,
    is_phone_verified BOOLEAN DEFAULT FALSE,
    email_verification_code VARCHAR(10),
    phone_verification_code VARCHAR(10),
    verification_code_expires_at TIMESTAMP NULL,
    total_votes_cast INT DEFAULT 0,
    quiz_points INT DEFAULT 0,
    role ENUM('USER', 'ADMIN', 'MODERATOR') DEFAULT 'USER',
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_email (email),
    UNIQUE KEY uk_phone (phone_number),
    INDEX idx_email (email),
    INDEX idx_phone (phone_number),
    INDEX idx_role (role),
    INDEX idx_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Vote Packages table (aligned with VotePackage.java)
CREATE TABLE vote_packages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name ENUM('SILVER', 'GOLD', 'PLATINUM') NOT NULL,
    description TEXT,
    price_usd DECIMAL(10,2) NOT NULL,
    price_tsh DECIMAL(10,2) NOT NULL,
    complete_lineup_votes INT NOT NULL,
    daily_votes_after_complete INT NOT NULL,
    daily_vote_duration_days INT NOT NULL,
    allows_substitution_voting BOOLEAN DEFAULT FALSE,
    includes_stadium_entry BOOLEAN DEFAULT FALSE,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_package_name (name),
    INDEX idx_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- User Vote Packages (aligned with UserVotePackage.java)
CREATE TABLE user_vote_packages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    package_id BIGINT NOT NULL,
    complete_lineups_remaining INT NOT NULL,
    daily_votes_remaining INT NOT NULL,
    daily_vote_expiry_date DATE NULL,
    is_active BOOLEAN DEFAULT TRUE,
    purchased_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (package_id) REFERENCES vote_packages(id) ON DELETE CASCADE,
    INDEX idx_user_active (user_id, is_active),
    INDEX idx_expires (expires_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- User Daily Votes (aligned with UserDailyVote.java)
CREATE TABLE user_daily_votes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    team_id BIGINT NOT NULL,
    position ENUM('GK', 'DF', 'MF', 'FW') NOT NULL,
    vote_date DATE NOT NULL,
    votes_cast INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (team_id) REFERENCES teams(id) ON DELETE CASCADE,
    UNIQUE KEY uk_user_team_position_date (user_id, team_id, position, vote_date),
    INDEX idx_user_date (user_id, vote_date),
    INDEX idx_team_date (team_id, vote_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- User Team Preferences (aligned with UserTeamPreference.java)
CREATE TABLE user_team_preferences (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    team_id BIGINT NOT NULL,
    is_favorite BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (team_id) REFERENCES teams(id) ON DELETE CASCADE,
    UNIQUE KEY uk_user_team (user_id, team_id),
    INDEX idx_user_favorite (user_id, is_favorite)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Promo Codes table (aligned with PromoCode.java)
CREATE TABLE promo_codes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(20) NOT NULL,
    description TEXT,
    complete_lineup_votes INT NOT NULL DEFAULT 3,
    max_uses INT NULL,
    current_uses INT DEFAULT 0,
    is_active BOOLEAN DEFAULT TRUE,
    expires_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_code (code),
    INDEX idx_active_expires (is_active, expires_at),
    INDEX idx_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- User Promo Code Usage (aligned with UserPromoCodeUsage.java)
CREATE TABLE user_promo_code_usage (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    promo_code_id BIGINT NOT NULL,
    complete_lineups_remaining INT NOT NULL,
    is_used BOOLEAN DEFAULT FALSE,
    used_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (promo_code_id) REFERENCES promo_codes(id) ON DELETE CASCADE,
    UNIQUE KEY uk_user_promo (user_id, promo_code_id),
    INDEX idx_user_used (user_id, is_used)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Matchday Teams (aligned with MatchdayTeam.java)
CREATE TABLE matchday_teams (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    team_id BIGINT NOT NULL,
    match_date TIMESTAMP NOT NULL,
    voting_end_time TIMESTAMP NOT NULL,
    is_finalized BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (team_id) REFERENCES teams(id) ON DELETE CASCADE,
    INDEX idx_match_date (match_date),
    INDEX idx_voting_end (voting_end_time),
    INDEX idx_finalized (is_finalized)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Matchday Starting Lineups (aligned with MatchdayStartingLineup.java)
CREATE TABLE matchday_starting_lineups (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    matchday_team_id BIGINT NOT NULL,
    player_id BIGINT NOT NULL,
    position ENUM('GK', 'DF', 'MF', 'FW') NOT NULL,
    formation_position VARCHAR(10) NULL,
    vote_count INT DEFAULT 0,
    is_selected BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (matchday_team_id) REFERENCES matchday_teams(id) ON DELETE CASCADE,
    FOREIGN KEY (player_id) REFERENCES players(id) ON DELETE CASCADE,
    UNIQUE KEY uk_matchday_position (matchday_team_id, position),
    INDEX idx_matchday_team (matchday_team_id),
    INDEX idx_player (player_id),
    INDEX idx_selected (is_selected)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Matchday Substitutions (aligned with existing models)
CREATE TABLE matchday_substitutions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    matchday_team_id BIGINT NOT NULL,
    player_out_id BIGINT NOT NULL,
    player_in_id BIGINT NOT NULL,
    substitution_time INT NULL,
    vote_count_in INT DEFAULT 0,
    vote_count_out INT DEFAULT 0,
    is_executed BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (matchday_team_id) REFERENCES matchday_teams(id) ON DELETE CASCADE,
    FOREIGN KEY (player_out_id) REFERENCES players(id) ON DELETE CASCADE,
    FOREIGN KEY (player_in_id) REFERENCES players(id) ON DELETE CASCADE,
    INDEX idx_matchday_team (matchday_team_id),
    INDEX idx_executed (is_executed)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Live Substitutions (aligned with LiveSubstitution.java)
CREATE TABLE live_substitutions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    matchday_team_id BIGINT NOT NULL,
    player_out_id BIGINT NOT NULL,
    player_in_id BIGINT NOT NULL,
    substitution_time INT NULL,
    is_processed BOOLEAN DEFAULT FALSE,
    processed_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (matchday_team_id) REFERENCES matchday_teams(id) ON DELETE CASCADE,
    FOREIGN KEY (player_out_id) REFERENCES players(id) ON DELETE CASCADE,
    FOREIGN KEY (player_in_id) REFERENCES players(id) ON DELETE CASCADE,
    INDEX idx_matchday_team (matchday_team_id),
    INDEX idx_processed (is_processed)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Live Substitution Votes (aligned with LiveSubstitutionVote.java)
CREATE TABLE live_substitution_votes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    live_substitution_id BIGINT NOT NULL,
    vote_type ENUM('IN', 'OUT') NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (live_substitution_id) REFERENCES live_substitutions(id) ON DELETE CASCADE,
    UNIQUE KEY uk_user_substitution (user_id, live_substitution_id),
    INDEX idx_user (user_id),
    INDEX idx_substitution (live_substitution_id),
    INDEX idx_vote_type (vote_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Coaching Staff Candidates (aligned with CoachingStaffCandidate.java)
CREATE TABLE coaching_staff_candidates (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    team_id BIGINT NOT NULL,
    position ENUM('HEAD_COACH', 'ASSISTANT_COACH') NOT NULL,
    total_votes_cast INT DEFAULT 0,
    is_selected BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (team_id) REFERENCES teams(id) ON DELETE CASCADE,
    UNIQUE KEY uk_user_team_position (user_id, team_id, position),
    INDEX idx_team_position (team_id, position),
    INDEX idx_selected (is_selected),
    INDEX idx_votes_cast (total_votes_cast)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Coaching Staff Votes (aligned with existing models)
CREATE TABLE coaching_staff_votes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    candidate_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (candidate_id) REFERENCES coaching_staff_candidates(id) ON DELETE CASCADE,
    UNIQUE KEY uk_user_candidate (user_id, candidate_id),
    INDEX idx_user (user_id),
    INDEX idx_candidate (candidate_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Stadium Tickets (aligned with StadiumTicket.java)
CREATE TABLE stadium_tickets (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    ticket_number VARCHAR(20) NOT NULL,
    ticket_type ENUM('REGULAR', 'VIP', 'PLATINUM_PACKAGE') NOT NULL,
    seat_section VARCHAR(20) NULL,
    seat_number VARCHAR(10) NULL,
    is_used BOOLEAN DEFAULT FALSE,
    used_at TIMESTAMP NULL,
    expires_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE KEY uk_ticket_number (ticket_number),
    INDEX idx_user (user_id),
    INDEX idx_used (is_used),
    INDEX idx_expires (expires_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Payment Transactions (aligned with PaymentTransaction.java)
CREATE TABLE payment_transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    package_id BIGINT NULL,
    amount_usd DECIMAL(10,2) NULL,
    amount_tsh DECIMAL(10,2) NULL,
    payment_method ENUM('VISA', 'MASTERCARD', 'TIGO_MONEY', 'AIRTEL_MONEY') NOT NULL,
    transaction_id VARCHAR(100) NULL,
    status ENUM('PENDING', 'COMPLETED', 'FAILED', 'REFUNDED') NOT NULL,
    payment_gateway_response TEXT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (package_id) REFERENCES vote_packages(id) ON DELETE SET NULL,
    UNIQUE KEY uk_transaction_id (transaction_id),
    INDEX idx_user (user_id),
    INDEX idx_status (status),
    INDEX idx_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Quiz Questions (aligned with QuizQuestion.java)
CREATE TABLE quiz_questions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    question TEXT NOT NULL,
    correct_answer TEXT NOT NULL,
    option1 TEXT NOT NULL,
    option2 TEXT NOT NULL,
    option3 TEXT NOT NULL,
    option4 TEXT NOT NULL,
    points INT DEFAULT 10,
    difficulty ENUM('EASY', 'MEDIUM', 'HARD') DEFAULT 'MEDIUM',
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_active (is_active),
    INDEX idx_difficulty (difficulty)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Quiz Answers (aligned with QuizAttempt.java)
CREATE TABLE quiz_answers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    selected_answer TEXT NOT NULL,
    is_correct BOOLEAN NULL,
    points_earned INT DEFAULT 0,
    answered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (question_id) REFERENCES quiz_questions(id) ON DELETE CASCADE,
    UNIQUE KEY uk_user_question (user_id, question_id),
    INDEX idx_user (user_id),
    INDEX idx_question (question_id),
    INDEX idx_correct (is_correct)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- User Notifications (aligned with UserNotification.java)
CREATE TABLE user_notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    title VARCHAR(100) NOT NULL,
    message TEXT NOT NULL,
    type ENUM('VOTE_REMINDER', 'PROMO_CODE', 'PACKAGE_PURCHASE', 'MATCH_UPDATE', 'COACHING_SELECTION', 'GENERAL') NOT NULL,
    link VARCHAR(255) NULL,
    is_read BOOLEAN DEFAULT FALSE,
    icon_class VARCHAR(50) NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_read (user_id, is_read),
    INDEX idx_type (type),
    INDEX idx_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Votes table (aligned with Vote.java)
CREATE TABLE votes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    player_id BIGINT NOT NULL,
    team_id BIGINT NOT NULL,
    position ENUM('GK', 'DF', 'MF', 'FW') NOT NULL,
    vote_source ENUM('DAILY', 'PACKAGE', 'PROMO_CODE') NOT NULL,
    package_id BIGINT NULL,
    promo_code_id BIGINT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (player_id) REFERENCES players(id) ON DELETE CASCADE,
    FOREIGN KEY (team_id) REFERENCES teams(id) ON DELETE CASCADE,
    FOREIGN KEY (package_id) REFERENCES vote_packages(id) ON DELETE SET NULL,
    FOREIGN KEY (promo_code_id) REFERENCES promo_codes(id) ON DELETE SET NULL,
    INDEX idx_user (user_id),
    INDEX idx_player (player_id),
    INDEX idx_team (team_id),
    INDEX idx_position (position),
    INDEX idx_source (vote_source),
    INDEX idx_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =====================================================
-- SAMPLE DATA INSERTION (FIXED DUPLICATE ISSUES)
-- =====================================================

-- Insert Teams
INSERT INTO teams (name, short_name, logo_url) VALUES
('Simba Sports Club', 'SIMBA SC', '/images/teams/simba.png'),
('Young Africans Sports Club', 'YANGA AFRICANS FC', '/images/teams/yanga.png');

-- Insert Vote Packages
INSERT INTO vote_packages (name, description, price_usd, price_tsh, complete_lineup_votes, daily_votes_after_complete, daily_vote_duration_days, allows_substitution_voting, includes_stadium_entry) VALUES
('SILVER', 'Silver Package - 10 complete lineups + 2 weeks daily voting', 1.00, 3800.00, 10, 1, 14, FALSE, FALSE),
('GOLD', 'Gold Package - 25 complete lineups + 3 weeks daily voting (3 votes/day)', 5.00, 19000.00, 25, 3, 21, FALSE, FALSE),
('PLATINUM', 'Platinum Package - Unlimited lineups + 5 substitutes + Stadium entry', 10.00, 38000.00, 999999, 5, 999, TRUE, TRUE);

-- Insert Simba SC Players (FIXED: No duplicate jersey numbers)
INSERT INTO players (team_id, jersey_number, first_name, last_name, position, nationality, is_captain, is_vice_captain) VALUES
(1, 1, 'Ally', 'Salim Juma', 'GK', 'Tanzania', FALSE, FALSE),
(1, 2, 'Karaboue', 'Chamou', 'DF', 'Ivory Coast', FALSE, FALSE),
(1, 3, 'David', 'Kameta', 'DF', 'Tanzania', FALSE, FALSE),
(1, 4, 'Abdulrazack', 'Hamza', 'DF', 'Tanzania', FALSE, FALSE),
(1, 5, 'Awesu', 'Ally Awesu', 'MF', 'Tanzania', FALSE, FALSE),
(1, 6, 'Fabrice', 'Ngoma', 'MF', 'DR Congo', FALSE, TRUE),
(1, 7, 'Joshua', 'Mutale', 'FW', 'Zambia', FALSE, FALSE),
(1, 8, 'Omary', 'Abdallah Omary', 'MF', 'Tanzania', FALSE, FALSE),
(1, 9, 'Jean Charles', 'Ahoua', 'MF', 'Ivory Coast', FALSE, FALSE),
(1, 10, 'Steven', 'Mukwala', 'FW', 'Uganda', FALSE, FALSE),
(1, 11, 'Shomari', 'Kapombe', 'DF', 'Tanzania', FALSE, TRUE),
(1, 12, 'Lionel', 'Ateba', 'MF', 'Cameroon', FALSE, FALSE),
(1, 13, 'Mohammed', 'Husseini', 'DF', 'Tanzania', TRUE, FALSE),
(1, 14, 'Débora Fernandes', 'Mavambo', 'MF', 'Congo', FALSE, FALSE),
(1, 15, 'Mzamiru', 'Yassin', 'MF', 'Tanzania', FALSE, FALSE),
(1, 16, 'Che', 'Malone Jr', 'DF', 'Cameroon', FALSE, FALSE),
(1, 17, 'Yusuph', 'Kagoma', 'MF', 'Tanzania', FALSE, FALSE),
(1, 18, 'Ayoub', 'Lakred', 'GK', 'Morocco', FALSE, FALSE),
(1, 19, 'Salehe', 'Karabaka', 'MF', 'Tanzania', FALSE, FALSE),
(1, 20, 'Kelvin', 'Kijiri', 'DF', 'Tanzania', FALSE, FALSE),
(1, 21, 'Augustine', 'Okejepha', 'MF', 'Nigeria', FALSE, FALSE),
(1, 22, 'Aishi', 'Manula', 'GK', 'Tanzania', FALSE, FALSE),
(1, 23, 'Valentine', 'Nouma', 'DF', 'Burkina Faso', FALSE, FALSE),
(1, 24, 'Hussein Abel', 'Thomas', 'GK', 'Tanzania', FALSE, FALSE),
(1, 25, 'Ladaki', 'Chasambi', 'MF', 'Tanzania', FALSE, FALSE),
(1, 26, 'Edwin', 'Balua', 'FW', 'Tanzania', FALSE, FALSE),
(1, 27, 'Denis', 'Kibu', 'FW', 'Tanzania', FALSE, FALSE);

-- Insert Yanga SC Players (FIXED: No duplicate jersey numbers)
INSERT INTO players (team_id, jersey_number, first_name, last_name, position, nationality, is_captain, is_vice_captain) VALUES
(2, 1, 'Khomeny', 'Abubakary', 'GK', 'Tanzania', FALSE, FALSE),
(2, 2, 'Aziz', 'Andabwile', 'MF', 'Tanzania', FALSE, FALSE),
(2, 3, 'Bakari', 'Mwamnyeto', 'DF', 'Tanzania', TRUE, FALSE),
(2, 4, 'Ibrahim', 'Hamad', 'DF', 'Tanzania', FALSE, FALSE),
(2, 5, 'Dickson', 'Job', 'DF', 'Tanzania', FALSE, TRUE),
(2, 6, 'Israel', 'Mwenda', 'DF', 'Tanzania', FALSE, FALSE),
(2, 7, 'Maxi', 'Nzengeli', 'MF', 'DR Congo', FALSE, FALSE),
(2, 8, 'Khalid', 'Aucho', 'MF', 'Uganda', FALSE, FALSE),
(2, 9, 'Ibrahima', 'Keita', 'DF', 'Mauritania', FALSE, FALSE),
(2, 10, 'Jonathan', 'Ikangalombo', 'FW', 'DR Congo', FALSE, FALSE),
(2, 11, 'Duke', 'Abuya', 'MF', 'Kenya', FALSE, FALSE),
(2, 12, 'Jonas', 'Mkude', 'MF', 'Tanzania', FALSE, FALSE),
(2, 13, 'Denis', 'Nkane', 'FW', 'Tanzania', FALSE, FALSE),
(2, 14, 'Sheikhan', 'Ibrahim', 'MF', 'Tanzania', FALSE, FALSE),
(2, 15, 'Clement', 'Mzize', 'FW', 'Tanzania', FALSE, FALSE),
(2, 16, 'Prince', 'Dube', 'FW', 'Zimbabwe', FALSE, FALSE),
(2, 17, 'Faridi', 'Mussa', 'FW', 'Tanzania', FALSE, FALSE),
(2, 18, 'Kibwana', 'Shomari', 'DF', 'Tanzania', FALSE, FALSE),
(2, 19, 'Abuutwalib', 'Mshery', 'GK', 'Tanzania', FALSE, FALSE),
(2, 20, 'Clatous', 'Chama', 'MF', 'Zambia', FALSE, FALSE),
(2, 21, 'Salum', 'Abubakar', 'MF', 'Tanzania', FALSE, FALSE),
(2, 22, 'Djigui', 'Diarra', 'GK', 'Mali', FALSE, FALSE),
(2, 23, 'Shedrak', 'Boka', 'DF', 'DR Congo', FALSE, FALSE),
(2, 24, 'Nickson', 'Kibabage', 'DF', 'Tanzania', FALSE, FALSE);

-- Insert sample promo codes
INSERT INTO promo_codes (code, description, complete_lineup_votes, max_uses, expires_at) VALUES
('WELCOME2024', 'Welcome promo code for new users', 3, 1000, '2024-12-31 23:59:59'),
('SIMBAFAN', 'Special promo for Simba fans', 3, 500, '2024-12-31 23:59:59'),
('YANGAHERO', 'Special promo for Yanga fans', 3, 500, '2024-12-31 23:59:59'),
('CHAMPION2024', 'Champion coach promo', 3, 200, '2024-12-31 23:59:59');

-- Insert sample quiz questions
INSERT INTO quiz_questions (question, correct_answer, option1, option2, option3, option4, points, difficulty) VALUES
('Who is the current captain of Simba SC?', 'Mohammed Husseini', 'Fabrice Ngoma', 'Mohammed Husseini', 'Shomari Kapombe', 'Aishi Manula', 10, 'EASY'),
('Which player from Yanga SC wears jersey number 10?', 'Jonathan Ikangalombo', 'Khalid Aucho', 'Jonathan Ikangalombo', 'Prince Dube', 'Clatous Chama', 10, 'EASY'),
('How many foreign players does Simba SC have in their squad?', '8', '6', '7', '8', '9', 15, 'MEDIUM'),
('Which country has the most foreign players in Yanga SC?', 'DR Congo', 'Uganda', 'DR Congo', 'Burkina Faso', 'Zimbabwe', 15, 'MEDIUM'),
('Who are the vice-captains of Simba SC?', 'Fabrice Ngoma and Shomari Kapombe', 'Mohammed Husseini and Fabrice Ngoma', 'Fabrice Ngoma and Shomari Kapombe', 'Shomari Kapombe and Aishi Manula', 'None of the above', 20, 'HARD'),
('How many goalkeepers does Yanga SC have in their squad?', '3', '2', '3', '4', '5', 10, 'EASY'),
('Which player from Simba SC is from the Republic of the Congo?', 'Débora Fernandes Mavambo', 'Fabrice Ngoma', 'Lionel Ateba', 'Débora Fernandes Mavambo', 'Valentine Nouma', 15, 'MEDIUM'),
('Who is the captain of Yanga SC?', 'Bakari Mwamnyeto', 'Dickson Job', 'Bakari Mwamnyeto', 'Khalid Aucho', 'Jonas Mkude', 10, 'EASY'),
('How many Tanzanian players are in Simba SC squad?', '15', '13', '14', '15', '16', 20, 'HARD'),
('Which two countries have goalkeeper representatives in Simba SC?', 'Tanzania and Morocco', 'Tanzania and Morocco', 'Tanzania and Uganda', 'Morocco and Mali', 'Tanzania and Mali', 20, 'HARD');

-- =====================================================
-- VERIFICATION QUERIES
-- =====================================================

-- Verify teams were created
SELECT 'Teams created:' as info, COUNT(*) as count FROM teams;

-- Verify players were created
SELECT 'Players created:' as info, COUNT(*) as count FROM players;

-- Verify vote packages were created
SELECT 'Vote packages created:' as info, COUNT(*) as count FROM vote_packages;

-- Verify promo codes were created
SELECT 'Promo codes created:' as info, COUNT(*) as count FROM promo_codes;

-- Verify quiz questions were created
SELECT 'Quiz questions created:' as info, COUNT(*) as count FROM quiz_questions;

-- Show team player counts
SELECT 
    t.name as team_name,
    COUNT(p.id) as player_count,
    COUNT(CASE WHEN p.position = 'GK' THEN 1 END) as goalkeepers,
    COUNT(CASE WHEN p.position = 'DF' THEN 1 END) as defenders,
    COUNT(CASE WHEN p.position = 'MF' THEN 1 END) as midfielders,
    COUNT(CASE WHEN p.position = 'FW' THEN 1 END) as forwards
FROM teams t
LEFT JOIN players p ON t.id = p.team_id AND p.is_active = TRUE
GROUP BY t.id, t.name;

-- Show vote package details
SELECT 
    name,
    price_usd,
    price_tsh,
    complete_lineup_votes,
    daily_votes_after_complete,
    daily_vote_duration_days,
    allows_substitution_voting,
    includes_stadium_entry
FROM vote_packages
ORDER BY price_usd;

SELECT 'Database schema creation completed successfully!' as status; 