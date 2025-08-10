-- =====================================================
-- DATABASE VERIFICATION SCRIPT
-- Run this to confirm everything is working
-- =====================================================

USE bethecoach_db;

-- Check if database exists and is accessible
SELECT 'Database connection successful!' as status;

-- Verify all tables exist
SELECT 'Tables created:' as info, COUNT(*) as count 
FROM information_schema.tables 
WHERE table_schema = 'bethecoach_db';

-- Verify data was inserted correctly
SELECT 'Teams:' as table_name, COUNT(*) as count FROM teams;
SELECT 'Players:' as table_name, COUNT(*) as count FROM players;
SELECT 'Vote Packages:' as table_name, COUNT(*) as count FROM vote_packages;
SELECT 'Promo Codes:' as table_name, COUNT(*) as count FROM promo_codes;
SELECT 'Quiz Questions:' as table_name, COUNT(*) as count FROM quiz_questions;

-- Show team details
SELECT 
    t.name as team_name,
    t.short_name,
    COUNT(p.id) as player_count,
    COUNT(CASE WHEN p.position = 'GK' THEN 1 END) as goalkeepers,
    COUNT(CASE WHEN p.position = 'DF' THEN 1 END) as defenders,
    COUNT(CASE WHEN p.position = 'MF' THEN 1 END) as midfielders,
    COUNT(CASE WHEN p.position = 'FW' THEN 1 END) as forwards
FROM teams t
LEFT JOIN players p ON t.id = p.team_id AND p.is_active = TRUE
GROUP BY t.id, t.name, t.short_name;

-- Show vote package details
SELECT 
    name,
    CONCAT('$', price_usd, ' / Tshs ', price_tsh) as price,
    complete_lineup_votes,
    daily_votes_after_complete,
    daily_vote_duration_days
FROM vote_packages
ORDER BY price_usd;

-- Show sample players
SELECT 
    p.first_name,
    p.last_name,
    p.position,
    p.nationality,
    t.name as team_name,
    p.jersey_number
FROM players p
JOIN teams t ON p.team_id = t.id
WHERE p.is_active = TRUE
ORDER BY t.name, p.position, p.jersey_number
LIMIT 10;

SELECT 'Database verification completed successfully!' as final_status; 