#include <Arduino.h>
#include <SoftwareSerial.h>

#define RX_PIN 2
#define TX_PIN 3


SoftwareSerial esp(RX_PIN, TX_PIN);

void sendATCommand(const String& command);
bool sendData(const String& data);

void setup() {
  Serial.begin(9600);

  Serial.println("Initializing ESP-01...");
  sendATCommand("AT");
  sendATCommand("AT+CWMODE=1"); // Set Wi-Fi mode to Station
  sendATCommand("AT+CWJAP=\"RAZERBLADE17\",\"NoAxh9852\""); // Connect to Wi-Fi
  sendATCommand("AT+CIPSTART=\"TCP\",\"10.140.69.182\",8080"); // Open TCP connection
  sendATCommand("AT+CWJAP?");
  sendATCommand("AT+CIPSTATUS"); 
  sendATCommand("AT+UART_DEF=9600,8,1,0,0");
  esp.begin(9600);
}

void loop() {
  static String barcode = "";
  static unsigned long lastReceived = 0;  
  const unsigned long timeout = 1000;

  while (Serial.available() > 0) {
    char receivedChar = Serial.read();
    lastReceived = millis();

    if (receivedChar == '\r' || receivedChar == '\n') {
      if (barcode.length() > 0) {
        Serial.println("Sending barcode: " + barcode);
        sendATCommand("AT+CIPSTATUS");
        if (!sendData(barcode)) {
          Serial.println("Failed to send barcode!");
        }
        barcode = "";
      }
    } else {
      barcode += receivedChar;
    }
  }

  if (barcode.length() > 0 && millis() - lastReceived > timeout) {
    barcode = "";
  }
}

void sendATCommand(const String& command) {
  esp.println(command);
  delay(1000);
  while (esp.available()) {
    Serial.write(esp.read()); // Print ESP-01 response to Serial Monitor
  }
}

bool sendData(const String& data) {
  String formattedData = data;

  // Step 1: Send AT+CIPSEND=<length>
  Serial.println("Sending CIPSEND command...");
  esp.println("AT+CIPSEND=" + String(formattedData.length()));
  
  // Step 2: Wait for ">" prompt
  unsigned long startTime = millis();
  while (millis() - startTime < 5000) { // Wait up to 5 seconds
    if (esp.available()) {
      String response = esp.readString();
      Serial.print("Response after CIPSEND: ");
      Serial.println(response);
      
      if (response.indexOf(">") != -1) {
        Serial.println("Ready to send data...");
        break; // Ready to send data
      } else if (response.indexOf("ERROR") != -1) {
        Serial.println("ESP-01 reported an error during CIPSEND.");
        return false;
      }
    }
  }

  // If we never see ">", abort
  if (millis() - startTime >= 5000) {
    Serial.println("Timeout waiting for '>' prompt.");
    return false;
  }

  // Step 3: Send the actual data
  Serial.println("Sending data: " + formattedData);
  esp.print(formattedData);

  // Step 4: Wait for "SEND OK"
  startTime = millis();
  while (millis() - startTime < 5000) { // Wait up to 5 seconds
    if (esp.available()) {
      String response = esp.readString();
      Serial.print("Response after sending data: ");
      Serial.println(response);

      if (response.indexOf("SEND OK") != -1) {
        Serial.println("Data sent successfully.");
        return true; // Success
      } else if (response.indexOf("ERROR") != -1) {
        Serial.println("ESP-01 reported an error after sending data.");
        return false;
      }
    }
  }

  Serial.println("Timeout waiting for SEND OK.");
  return false; // Timeout waiting for "SEND OK"
}

