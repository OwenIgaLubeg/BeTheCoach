# BE THE CHAMPION COACH - Kuna Bingwa Wa dar es salaam!

A comprehensive fantasy football web application where fans become coaches and influence team selections for the biggest match between Simba SC and Yanga Africans FC.

## 🏆 Project Overview

This platform allows football fans to:
- Vote for their preferred players in starting lineups
- Purchase vote packages for enhanced voting privileges
- Participate in live substitution voting during matches
- Submit promotional codes for special voting benefits
- Track voting statistics and rankings
- Experience real-time matchday features

## 🚀 Features Implemented

### 1. User Authentication & Registration System
- **Phone & Email Registration**: Users register with phone number and email
- **Verification System**: SMS and email verification codes
- **Secure Login**: Password-based authentication with Spring Security
- **User Profiles**: Complete user management with verification status

### 2. Team Management & Player Display
- **Team Selection**: Choose between Simba SC and Yanga Africans FC
- **Player Rosters**: Complete squad listings with positions and details
- **Team Comparison**: Side-by-side team analysis
- **Position-based Filtering**: View players by position (GK, DF, MF, FW)

### 3. Voting System
- **Daily Voting**: One vote per day for different positions
- **Complete Lineup Voting**: Vote for all 11 positions at once
- **Position-based Voting**: Vote for specific positions (GK, DF, MF, FW)
- **Vote Tracking**: Real-time vote counting and statistics
- **Vote History**: Track all user voting activities

### 4. Vote Packages & Purchase System
- **Silver Package**: $1 (Tshs 3,800) - 10 complete lineups + 2 weeks daily votes
- **Gold Package**: $5 (Tshs 19,000) - 25 complete lineups + 3 weeks daily votes  
- **Platinum Package**: $10 (Tshs 38,000) - Unlimited voting + live substitution + stadium entry
- **Payment Integration**: Support for Visa/Mastercard and Mobile Money
- **Package Management**: Track remaining votes and expiry dates

### 5. Promo Code System
- **Code Validation**: Verify promotional codes from campaign items
- **Special Benefits**: Unlock complete lineup voting (3 times per code)
- **Usage Tracking**: Monitor promo code usage and expiration
- **Code Management**: Admin interface for code creation and management

### 6. Matchday Management
- **Match Creation**: Set up matchday events and teams
- **Starting Lineup Management**: Finalize team selections
- **Live Match Features**: Real-time match updates and statistics
- **Lineup Display**: Show final starting lineups for both teams

### 7. Live Features & Real-time Voting
- **Live Substitution Voting**: Platinum users can vote for substitutions during matches
- **Real-time Updates**: WebSocket integration for live score updates
- **Vote Processing**: Real-time vote counting and result display
- **Match Statistics**: Live match statistics and analytics

## 🏗️ Technical Architecture

### Backend Stack
- **Spring Boot 3.x**: Main application framework
- **Spring Security**: Authentication and authorization
- **Spring Data JPA**: Database access layer
- **MySQL 8.0**: Primary database
- **WebSocket**: Real-time communication
- **Thymeleaf**: Server-side templating

### Database Schema
- **Users**: User accounts and authentication
- **Teams & Players**: Team and player data
- **Vote Packages**: Package definitions and pricing
- **User Vote Packages**: User package purchases and usage
- **Votes**: All voting transactions
- **Matchday Data**: Match and lineup information
- **Live Substitutions**: Real-time substitution voting

### Key Controllers
- `AuthController`: User registration and authentication
- `FanDashboardController`: Main fan dashboard functionality
- `TeamController`: Team and player management
- `VotePackageController`: Vote package purchasing and management
- `MatchdayManagementController`: Matchday and live features
- `VotingController`: Core voting functionality

## 📱 User Journey

### Step 1: Landing Page
- Bright banner: "BE THE CHAMPION COACH"
- Slogan: "Kuna Bingwa Wa dar es salaam!"
- "Get Started" button leads to registration

### Step 2: Registration & Login
- Register with phone number and email
- Receive verification codes via SMS/email
- Verify both phone and email
- Login and access Fan Dashboard

### Step 3: Fan Dashboard
- **Choose Team**: Select Simba SC or Yanga Africans FC
- **Vote for Starting 11**: Daily voting for positions
- **Submit Promo Code**: Enter campaign promotional codes
- **Buy Extra Votes**: Purchase vote packages
- **View Votes**: Check voting statistics
- **Live Match**: Access real-time features
- **Announcements**: Campaign updates and top fans

## 🎯 Core Features in Detail

### Voting System
- **Daily Limit**: One vote per day per position
- **Complete Lineups**: Vote for all 11 positions at once
- **Package Benefits**: Enhanced voting with purchased packages
- **Promo Codes**: Special voting privileges with valid codes

### Vote Packages
- **Silver**: 10 complete lineups + 2 weeks daily votes
- **Gold**: 25 complete lineups + 3 weeks daily votes
- **Platinum**: Unlimited voting + live substitution + stadium entry

### Live Features
- **Real-time Voting**: Live substitution voting during matches
- **Live Statistics**: Real-time vote counts and results
- **Match Updates**: Live match information and scores
- **Stadium Access**: Platinum package includes stadium entry

## 🗄️ Database Structure

### Core Tables
- `users`: User accounts and authentication
- `teams`: Team information (Simba SC, Yanga Africans FC)
- `players`: Player data with positions and team associations
- `vote_packages`: Package definitions (Silver, Gold, Platinum)
- `user_vote_packages`: User package purchases and usage
- `votes`: All voting transactions
- `matchday_teams`: Matchday team configurations
- `matchday_starting_lineups`: Final team lineups
- `live_substitutions`: Real-time substitution voting
- `promo_codes`: Promotional code management

## 🚀 Getting Started

### Prerequisites
- Java 17 or higher
- MySQL 8.0
- Maven 3.6+

### Installation
1. Clone the repository
2. Configure database connection in `application.properties`
3. Run database migrations
4. Start the application: `mvn spring-boot:run`
5. Access the application at `http://localhost:2127`

### Database Setup
```sql
-- Run the database setup script
source database_clean_aligned.sql
```

## 📊 Team Squads

### Simba SC Squad
- **Goalkeepers**: Ally Salim Juma, Ayoub Lakred, Aishi Manula, Hussein Abel Thomas
- **Defenders**: Karaboue Chamou, David Kameta, Abdulrazack Hamza, Shomari Kapombe, Mohammed Husseini (Captain)
- **Midfielders**: Awesu Ally Awesu, Fabrice Ngoma (vice-captain), Omary Abdallah Omary, Jean Charles Ahoua, Lionel Ateba, Débora Fernandes Mavambo
- **Forwards**: Joshua Mutale, Steven Mukwala, Edwin Balua, Denis Kibu

### Yanga Africans FC Squad
- **Goalkeepers**: Khomeny Abubakary, Djigui Diarra, Abuutwalib Mshery
- **Defenders**: Shedrak Boka, Bakari Mwamnyeto (captain), Ibrahim Hamad, Dickson Job (vice-captain), Israel Mwenda, Nickson Kibabage, Ibrahima Keita, Kibwana Shomari
- **Midfielders**: Aziz Andabwile, Maxi Nzengeli, Khalid Aucho, Duke Abuya, Jonas Mkude, Sheikhan Ibrahim, Clatous Chama, Salum Abubakar
- **Forwards**: Jonathan Ikangalombo, Denis Nkane, Clement Mzize, Prince Dube, Faridi Mussa

## 🎉 Champion Coach Selection

The platform will:
1. Track all voting activities
2. Identify top-performing fans
3. Select coaching staff from top voters
4. Announce the winning coaching team
5. Crown "THE CHAMPION COACH OF DAR ES SALAM"

## 🔧 Configuration

### Application Properties
- Server port: 2127
- Database: MySQL with connection pooling
- WebSocket: Real-time communication
- Security: JWT-based authentication
- File upload: Support for images and documents

### Environment Variables
- `DB_URL`: Database connection URL
- `DB_USERNAME`: Database username
- `DB_PASSWORD`: Database password
- `JWT_SECRET`: JWT signing secret

## 📈 Future Enhancements

- Mobile app development
- Advanced analytics dashboard
- Social media integration
- Multi-language support
- Enhanced payment gateways
- AI-powered player recommendations

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Submit a pull request

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 🆘 Support

For support and questions, please contact the development team or create an issue in the repository.

---

**BE THE CHAMPION COACH - Kuna Bingwa Wa dar es salaam!** 🏆⚽ 