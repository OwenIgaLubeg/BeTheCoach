# Be the Champion Coach - Database Features Summary

## Overview
This document outlines how the database schema supports all the features described in the project requirements for the "Be the Champion Coach" web application.

## Core Features Supported

### 1. User Registration & Authentication
- **Table**: `users`
- **Features**:
  - Email and phone number registration
  - Email and phone verification with codes
  - Password hashing for security
  - User roles (USER, ADMIN, MODERATOR)
  - Account status tracking

### 2. Team Management
- **Table**: `teams`
- **Features**:
  - Simba SC and Yanga Africans FC support
  - Team logos and branding
  - Short names for display

### 3. Player Management
- **Table**: `players`
- **Features**:
  - Complete player roster for both teams
  - Jersey numbers, positions (GK, DF, MF, FW)
  - Nationality tracking
  - Captain and vice-captain designation
  - Active/inactive status

### 4. Voting System

#### 4.1 Daily Voting (Free)
- **Tables**: `user_daily_votes`, `votes`
- **Features**:
  - One vote per position per day
  - 11-day voting cycle for complete lineup
  - Position-based voting limits

#### 4.2 Promo Code Voting
- **Tables**: `promo_codes`, `user_promo_code_usage`, `votes`
- **Features**:
  - 3 complete lineup votes per promo code
  - Promo code expiration and usage limits
  - Campaign promotional item integration

#### 4.3 Package Voting
- **Tables**: `vote_packages`, `user_vote_packages`, `votes`
- **Features**:
  - **SILVER**: 10 complete lineups + 2 weeks daily voting (1 vote/day)
  - **GOLD**: 25 complete lineups + 3 weeks daily voting (3 votes/day)
  - **PLATINUM**: Unlimited lineups + 5 substitutes + Stadium entry

### 5. Payment System
- **Table**: `payment_transactions`
- **Features**:
  - Multiple payment methods (Visa, Mastercard, Tigo Money, Airtel Money)
  - USD and TZS pricing
  - Transaction status tracking
  - Payment gateway integration

### 6. Live Match Features
- **Tables**: `live_substitutions`, `live_substitution_votes`
- **Features**:
  - Real-time substitution voting (PLATINUM only)
  - Vote in/out functionality
  - Halftime processing
  - Live match updates

### 7. Stadium Ticket System
- **Table**: `stadium_tickets`
- **Features**:
  - Online ticket purchasing
  - Seat assignment
  - Entry validation
  - PLATINUM package includes free entry

### 8. Coaching Staff Selection
- **Tables**: `coaching_staff_candidates`, `coaching_staff_votes`
- **Features**:
  - Fan voting for coaching staff
  - Head coach and assistant coach positions
  - Selection based on vote counts
  - "Champion Coach of Dar es Salaam" crowning

### 9. Quiz System
- **Tables**: `quiz_questions`, `quiz_answers`
- **Features**:
  - Football knowledge quizzes
  - Multiple difficulty levels
  - Point system
  - User progress tracking

### 10. Notification System
- **Table**: `user_notifications`
- **Features**:
  - Vote reminders
  - Promo code notifications
  - Package purchase confirmations
  - Match updates
  - Coaching selection announcements

## Package Details

### SILVER Package ($1 / Tshs 3,800)
- 10 complete lineup votes
- 2 weeks of daily voting (1 vote/day)
- No substitution voting
- No stadium entry

### GOLD Package ($5 / Tshs 19,000)
- 25 complete lineup votes
- 3 weeks of daily voting (3 votes/day)
- No substitution voting
- No stadium entry

### PLATINUM Package ($10 / Tshs 38,000)
- Unlimited complete lineup votes
- 5 substitute votes during match
- Free stadium entry
- Live substitution voting access

## Database Relationships

### Core Relationships
- Users can vote for multiple players
- Players belong to one team
- Votes are linked to users, players, and teams
- Packages are purchased by users
- Promo codes are used by users

### Voting Flow
1. **Daily Voting**: User → Position → Player (1 per day)
2. **Package Voting**: User → Package → Complete Lineup
3. **Promo Code Voting**: User → Promo Code → Complete Lineup
4. **Live Voting**: User → Substitution → Vote In/Out

## Data Integrity Features

### Constraints
- Unique jersey numbers per team
- Unique email and phone per user
- Foreign key relationships
- Check constraints for valid data

### Triggers
- Automatic vote count updates
- Promo code usage tracking
- User statistics updates

### Indexes
- Performance optimization for common queries
- User activity tracking
- Vote counting efficiency

## Sample Data Included

### Teams
- Simba Sports Club (SIMBA SC)
- Young Africans Sports Club (YANGA AFRICANS FC)

### Players
- Complete roster for both teams
- All positions covered (GK, DF, MF, FW)
- Captain and vice-captain designations
- Nationality information

### Vote Packages
- All three packages with correct pricing
- Feature descriptions
- Usage limits

### Promo Codes
- Sample promotional codes
- Usage limits and expiration dates

### Quiz Questions
- Football knowledge questions
- Multiple difficulty levels
- Point values assigned

## Usage Instructions

### For Development
1. Run the complete schema script
2. Verify all tables are created
3. Check sample data insertion
4. Test relationships and constraints

### For Production
1. Backup existing data (if any)
2. Run schema updates carefully
3. Verify data integrity
4. Test all functionality

## Security Features

### Data Protection
- Password hashing
- Email/phone verification
- Session management
- Role-based access control

### Transaction Security
- Payment gateway integration
- Transaction status tracking
- Audit trails

## Performance Optimizations

### Indexes
- User activity queries
- Vote counting
- Team statistics
- Player rankings

### Views
- Common query patterns
- Statistical summaries
- User activity reports

### Stored Procedures
- Complex operations
- Data consistency
- Performance optimization

## Future Enhancements

### Potential Additions
- Match statistics tracking
- Player performance metrics
- Fan engagement analytics
- Social media integration
- Push notifications
- Mobile app support

## Support and Maintenance

### Monitoring
- Database performance
- User activity patterns
- Vote distribution
- System health

### Backup Strategy
- Regular data backups
- Schema version control
- Disaster recovery plans

---

This database schema provides a solid foundation for the "Be the Champion Coach" application, supporting all the features described in the project requirements while maintaining data integrity, performance, and scalability. 