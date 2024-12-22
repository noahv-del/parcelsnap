# Package Pick-Up Management System

## Overview
The **Package Pick-Up Management System** is designed to modernize the process of managing package collections at local businesses. By integrating hardware such as Arduino for barcode scanning, this system automates package logging, real-time tracking, and notifications, reducing manual workload and errors while improving overall efficiency.

This project is developed by Team 20, consisting of Filip, Nand, Ryan, Noah, and Gagan, who collaboratively aim to deliver an innovative and practical solution to enhance the package pick-up process.

## Features
- **Package Management**: Easy logging of packages using a barcode scanner, assignment to customer profiles, and marking as picked up.
- **Data Analysis**: Detailed insights into delivery times, company performance, and prediction of busy hours.
- **Reports**: Generate transaction and performance reports for better management and decision-making.

## Technology Stack
- **Backend**: Spring Framework (Java)
- **Frontend**: HTML, CSS, JavaScript (with Thymeleaf for templates)
- **Database**: PostgreSQL
- **Hardware Integration**: Arduino for barcode scanning
- **Other Tools**: REST APIs for data exchange

## Installation and Setup
1. **Clone the Repository**:
   ```bash
   git clone https://gitlab.com/kdg-ti/integration-2.1/24-25/team-20/dev/parcelsnap.git
   cd parcelsnap

2. **Backend Setup**
- Ensure Java 21 or later is installed.
- Import the project into your IDE (e.g., IntelliJ, Eclipse).
- Set up your database and update the `application.properties` file with the appropriate database URL, username, and password.

3. **Arduino Integration**
- Connect the Arduino board to your computer and attach the barcode scanner to the board.
- Upload the Arduino sketch located in the `BarcodeScanner` directory to the Arduino board using the Arduino IDE.
- Ensure that the Arduino is configured to communicate.

4. **Build and Run**
- Run the following commands to build the project and start the application:
  ```bash
  ./gradlew bootRun
