# 🎬 Movie Booking System

A comprehensive Java-based project for managing movie bookings, featuring both **desktop and mobile applications**. This project was developed as part of a Mobile App Development course, demonstrating Java programming skills across multiple platforms.

## 📱 **Project Overview**

- **Desktop Version**: Java Swing-based GUI application (Current)
- **Mobile Version**: Android application (In Development - Course Project)
- **Shared Backend**: SQLite database with cross-platform compatibility
- **Course**: Mobile App Development using Java

### 🖥️ **Desktop Application**
A fully functional desktop application built with Java Swing, providing an intuitive graphical user interface for movie management and booking. The system supports both admin and customer roles with comprehensive capabilities.

### 📱 **Mobile Application** 
An Android application currently under development as part of the Mobile App Development course. The mobile version will share the same database and business logic, providing a seamless cross-platform experience.

## ✨ Features

### 🔐 Authentication System
- **User Registration & Login**: Secure user authentication with role-based access control
- **Role Management**: Separate interfaces for Admin and Customer users
- **Session Management**: Secure login/logout functionality

### 👨‍💼 Admin Dashboard
- **Movie Management**: Add, delete, and manage movie information
- **Movie Details**: Store title, genre, description, and poster images
- **Slot Management**: Create and manage movie screening slots with dates and times
- **Database Administration**: Full control over movie catalog and scheduling

### 🎟️ Customer Dashboard
- **Movie Browsing**: View available movies with posters and details
- **Slot Selection**: Browse available screening times for selected movies
- **Interactive Seat Selection**: Visual seat map with real-time availability
- **Booking Management**: Reserve seats and complete transactions

### 🪑 Seat Selection System
- **Interactive Seat Map**: 5x6 grid layout (A1-F6) with visual representation
- **Dynamic Pricing**: Different seat prices based on row location
- **Real-time Availability**: Shows booked vs. available seats
- **Booking Confirmation**: Secure seat reservation with confirmation

### 🗄️ Database Features
- **SQLite Database**: Lightweight, file-based database system
- **Auto-schema Creation**: Automatic table initialization on first run
- **Data Persistence**: Reliable storage of users, movies, slots, and bookings
- **Foreign Key Relationships**: Proper data integrity constraints

## 🛠️ Technology Stack

### **Desktop Version**
- **Language**: Java 8+
- **GUI Framework**: Java Swing
- **Database**: SQLite with JDBC driver
- **Architecture**: Desktop Application (JFrame-based)
- **Build**: Compiled Java classes

### **Mobile Version (Course Project)**
- **Language**: Java (Android)
- **Framework**: Android SDK
- **Database**: SQLite (Native Android support)
- **Architecture**: Mobile Application (Activity-based)
- **Development**: Android Studio

## 📋 Prerequisites

- **Java Runtime Environment (JRE)**: Version 8 or higher
- **Java Development Kit (JDK)**: For development and compilation
- **SQLite JDBC Driver**: Included in the project (`sqlite-jdbc-3.49.1.0.jar`)

## 🚀 Installation & Setup

### **Desktop Version**

#### 1. Clone/Download the Project
```bash
git clone <repository-url>
cd Movie_Booking_System
```

#### 2. Compile the Java Source Files
```bash
javac -cp ".;sqlite-jdbc-3.49.1.0.jar" src/*.java
```

#### 3. Run the Application
```bash
java -cp ".;src;sqlite-jdbc-3.49.1.0.jar" Main
```

### **Mobile Version (Course Project)**
- **Development Environment**: Android Studio
- **Target Platform**: Android 5.0+ (API 21+)
- **Database**: Shared SQLite database (compatible with desktop version)
- **Status**: In Development

## 📁 Project Structure

```
Movie_Booking_System/
├── src/                          # Source code directory
│   ├── Main.java                # Application entry point
│   ├── Login.java               # User authentication interface
│   ├── Register.java            # User registration interface
│   ├── AdminDashboard.java      # Admin management interface
│   ├── CustomerDashboard.java   # Customer booking interface
│   ├── SeatSelection.java       # Seat selection and booking
│   └── DatabaseConnection.java  # Database connectivity
├── movie_posters/               # Movie poster images
├── movie_booking.db             # SQLite database file
├── sqlite-jdbc-3.49.1.0.jar    # SQLite JDBC driver
└── README.md                    # This file
```

## 🎯 Usage Guide

### For New Users
1. **Launch the application** - Run `Main.java`
2. **Register an account** - Click "Register" on the login screen
3. **Login** - Use your credentials to access the system
4. **Browse movies** - View available movies in the customer dashboard
5. **Select slots** - Choose preferred screening times
6. **Book seats** - Select and confirm your seat choices

### For Administrators
1. **Login with admin credentials** - Use admin username/password
2. **Manage movies** - Add new movies with posters and details
3. **Create slots** - Set up screening schedules
4. **Monitor bookings** - View and manage customer reservations

## 🗄️ Database Schema

### Tables
- **users**: User accounts and authentication
- **movies**: Movie information and metadata
- **slots**: Screening schedules and availability
- **bookings**: Customer reservations and seat assignments

### Key Fields
- **users**: id, username, password, role
- **movies**: id, title, genre, description, image_path
- **slots**: id, movie_id, date, time
- **bookings**: id, user_id, slot_id, seats, total_price

## 🔧 Configuration

### Database Connection
- **Database File**: `movie_booking.db` (auto-created)
- **Connection String**: `jdbc:sqlite:movie_booking.db`
- **Driver**: SQLite JDBC 3.49.1.0

### Application Settings
- **Window Size**: Fixed dimensions for consistent UI
- **Look and Feel**: Native system styling
- **Font**: Segoe UI for modern appearance

## 🎨 UI Features

- **Responsive Design**: Clean, modern interface
- **Color Coding**: Intuitive visual feedback
- **Interactive Elements**: Hover effects and tooltips
- **Grid Layouts**: Organized information display
- **Scroll Support**: Handle large movie catalogs

## 🚨 Troubleshooting

### Common Issues
1. **ClassNotFoundException**: Ensure JDBC driver is in classpath
2. **Database Connection Error**: Check file permissions for database creation
3. **UI Rendering Issues**: Verify Java version compatibility
4. **Image Loading Problems**: Check poster file paths and formats

### Solutions
- Verify Java installation: `java -version`
- Check classpath includes all required JARs
- Ensure write permissions in project directory
- Validate image file formats (JPG, PNG supported)

## 🔒 Security Features

- **Password Protection**: Secure user authentication
- **Role-based Access**: Admin vs. Customer permissions
- **Session Management**: Secure login/logout
- **Input Validation**: Data sanitization and validation

## 🚀 Future Enhancements

### **In Progress (Course Project)**
- **Mobile Application**: Android app with shared database
- **Cross-Platform Sync**: Real-time data synchronization
- **Mobile-Optimized UI**: Touch-friendly interface design

### **Planned Features**
- **Online Booking**: Web-based interface
- **Payment Integration**: Credit card and digital wallet support
- **Email Notifications**: Booking confirmations and reminders
- **Advanced Analytics**: Booking trends and reporting
- **Cross-Platform Support**: iOS application development

## 👥 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Test thoroughly
5. Submit a pull request

## 📄 License

This project is open source and available under the [MIT License](LICENSE).

## 🤝 Support

For support and questions:
- Create an issue in the repository
- Contact the development team
- Check the troubleshooting section above

---

## 🎓 **Course Information**

**Project**: Movie Booking System  
**Course**: Mobile App Development using Java  
**Platforms**: Desktop (Java Swing) + Mobile (Android)  
**Database**: Shared SQLite backend  

**Developed with ❤️ using Java Swing, SQLite, and Android SDK**

*Last updated: December 2024* 