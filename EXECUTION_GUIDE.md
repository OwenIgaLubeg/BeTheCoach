# Database Schema Execution Guide

## Problem Analysis
The issues you encountered were:
1. **Script duplication** - The script was being repeated
2. **Syntax conflicts** - Some COMMENT clauses were causing issues
3. **Execution order** - The script wasn't executing cleanly

## Solution: Use the Clean Script

### Step 1: Prepare MySQL Workbench
1. Open MySQL Workbench
2. Connect to your MySQL server
3. Create a new query tab

### Step 2: Execute the Clean Script
1. Open the file `database_clean.sql`
2. Copy the entire content
3. Paste it into MySQL Workbench
4. Click the lightning bolt icon to execute

### Step 3: Alternative Step-by-Step Execution
If you still encounter issues, execute the script in sections:

#### Section 1: Database and Table Creation
```sql
-- Run this first
CREATE DATABASE IF NOT EXISTS bethecoach_db;
USE bethecoach_db;

-- Then run all the DROP TABLE statements
SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS live_substitution_votes;
-- ... (all other DROP statements)
SET FOREIGN_KEY_CHECKS = 1;

-- Then run all CREATE TABLE statements
CREATE TABLE teams (...);
CREATE TABLE players (...);
-- ... (all other CREATE TABLE statements)
```

#### Section 2: Data Insertion
```sql
-- Insert teams
INSERT INTO teams (name, short_name, logo_url) VALUES
('Simba Sports Club', 'SIMBA SC', '/images/teams/simba.png'),
('Young Africans Sports Club', 'YANGA AFRICANS FC', '/images/teams/yanga.png');

-- Insert vote packages
INSERT INTO vote_packages (...) VALUES (...);

-- Insert players
INSERT INTO players (...) VALUES (...);

-- Insert promo codes
INSERT INTO promo_codes (...) VALUES (...);

-- Insert quiz questions
INSERT INTO quiz_questions (...) VALUES (...);
```

#### Section 3: Verification
```sql
-- Run verification queries
SELECT 'Teams created:' as info, COUNT(*) as count FROM teams;
SELECT 'Players created:' as info, COUNT(*) as count FROM players;
-- ... (other verification queries)
```

## Key Differences in the Clean Script

1. **No COMMENT clauses** - Removed all COMMENT statements that were causing syntax issues
2. **No duplication** - Single, clean script without repetition
3. **Proper formatting** - Clean indentation and structure
4. **Simplified structure** - Removed complex features that might cause issues

## Expected Results

After successful execution, you should see:
- ✅ 2 teams created
- ✅ 3 vote packages created
- ✅ 50+ players created (25+ per team)
- ✅ 4 promo codes created
- ✅ 10 quiz questions created
- ✅ All 20+ tables created with proper relationships

## Troubleshooting

### If you get foreign key errors:
```sql
SET FOREIGN_KEY_CHECKS = 0;
-- Run your script
SET FOREIGN_KEY_CHECKS = 1;
```

### If you get syntax errors:
1. Check that you're using the `database_clean.sql` file
2. Make sure you're connected to the right MySQL server
3. Try executing in smaller sections

### If tables already exist:
The script includes DROP TABLE statements, so it will clean up existing tables before creating new ones.

## Verification Commands

After execution, run these to verify everything worked:

```sql
-- Check database
SHOW DATABASES;
USE bethecoach_db;

-- Check tables
SHOW TABLES;

-- Check data
SELECT COUNT(*) FROM teams;
SELECT COUNT(*) FROM players;
SELECT COUNT(*) FROM vote_packages;
SELECT COUNT(*) FROM promo_codes;
SELECT COUNT(*) FROM quiz_questions;
```

## Next Steps

1. **Update your application.properties** (already done)
2. **Test your Spring Boot application**
3. **Verify database connection**
4. **Start developing your features**

The clean script should execute without any warnings or errors in MySQL Workbench. 