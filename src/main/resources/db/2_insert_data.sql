USE first_database;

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
