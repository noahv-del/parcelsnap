#include <Arduino.h>
#include <EEPROM.h>
#include <Base64.hpp>
#if defined(ARDUINO_UNOR4_WIFI)
#include <WiFiS3.h>
#elif defined(ARDUINO_PORTENTA_C33)
#include <WiFiC3.h>
#else
#error "Unsupported board for this sketch!"
#endif
#include "webpage.hpp"

// Add web server
WiFiServer server(80);
WiFiClient client;

// Credentials
String username = "";
String password = "";

// network SSID (name)
char ssid[] = "KdG-iDev";       
// network password
char pass[] = "RJPHrqFcsr6rUdHy";          
// WiFi radio's status
int status = WL_IDLE_STATUS;       

// EEPROM storage constants
const int EEPROM_SIZE = 8192;  // 8KB
const int USERNAME_MAX_LENGTH = 64;
const int PASSWORD_MAX_LENGTH = 64;
const int USERNAME_ADDR = 0;
const int PASSWORD_ADDR = USERNAME_MAX_LENGTH;
const int CREDENTIALS_FLAG_ADDR = USERNAME_MAX_LENGTH + PASSWORD_MAX_LENGTH;
const byte VALID_CREDENTIALS_FLAG = 0xAA;

// Function declarations
void printMacAddress(byte mac[]);
void loadCredentials();
void saveCredentials();
void sendBarcode(const String& barcode);
void handleWebInterface();
String urlDecode(const String& str);
int hexToInt(char c);

void printMacAddress(byte mac[]) {
  for (int i = 5; i >= 0; i--) {
    if (mac[i] < 16) {
      Serial.print("0");
    }
    Serial.print(mac[i], HEX);
    if (i > 0) {
      Serial.print(":");
    }
  }
  Serial.println();
}

void loadCredentials() {
    if(EEPROM.read(CREDENTIALS_FLAG_ADDR) != VALID_CREDENTIALS_FLAG) {
        return;
    }
    
    username = "";
    password = "";
    
    // Load username
    for(int i = 0; i < USERNAME_MAX_LENGTH; i++) {
        char c = EEPROM.read(USERNAME_ADDR + i);
        if(c == 0) break;
        username += c;
    }
    
    // Load password
    for(int i = 0; i < PASSWORD_MAX_LENGTH; i++) {
        char c = EEPROM.read(PASSWORD_ADDR + i);
        if(c == 0) break;
        password += c;
    }
    
    Serial.println("Loaded stored credentials");
    Serial.println("Username: " + username);
    Serial.println("Password length: " + String(password.length()));
}

void setup() {
  Serial.begin(9600);
  Serial1.begin(9600); // Initialize Serial1 for barcode scanner

  while (!Serial) {
    ; // wait for serial port to connect. Needed for native USB port only
  }

  if (WiFi.status() == WL_NO_MODULE) {
    Serial.println("Communication with WiFi module failed!");
    while (true);
  }

  String fv = WiFi.firmwareVersion();
  if (fv < WIFI_FIRMWARE_LATEST_VERSION) {
    Serial.println("Please upgrade the firmware");
  }

  while (status != WL_CONNECTED) {
    Serial.print("Attempting to connect to WPA SSID: ");
    Serial.println(ssid);
    status = WiFi.begin(ssid, pass);
    delay(10000);
  }

  Serial.println("Connected to WiFi");

  byte mac[6];
  WiFi.macAddress(mac);
  Serial.print("Your MAC Address is: ");
  printMacAddress(mac);

  server.begin();
  Serial.print("Web interface available at http://");
  Serial.println(WiFi.localIP());

  EEPROM.begin();
  loadCredentials();
}

void sendBarcode(const String& barcode) {
    String path = "/api/barcodes";
    String contentType = "application/json";
    String postData = "{\"barcode\":\"" + barcode + "\"}";

    if (client.connect("10.134.178.170", 80)) {
        // Create auth string and encode using the library
        String auth = username + ":" + password;
        
        // Calculate required base64 length
        unsigned int encodedLength = encode_base64_length(auth.length());
        unsigned char* encodedAuth = new unsigned char[encodedLength + 1];
        
        // Encode using library function
        encode_base64((const unsigned char*)auth.c_str(), auth.length(), encodedAuth);
        String encodedAuthStr = String((char*)encodedAuth);
        delete[] encodedAuth;

        // Debug logging
        Serial.println("Raw auth string: " + auth);
        Serial.println("Base64 encoded: " + encodedAuthStr);

        // Send request with headers
        client.println("POST " + path + " HTTP/1.1");
        client.println("Host: 10.134.178.170");
        client.println("Authorization: Basic " + encodedAuthStr);
        client.println("Content-Type: " + contentType);
        client.println("Content-Length: " + String(postData.length()));
        client.println("Connection: close");
        client.println();
        client.println(postData);

        // Read response
        while (client.connected()) {
            String line = client.readStringUntil('\n');
            Serial.println(line);
            if (line == "\r") break;
        }

        client.stop();
    }
}

void handleWebInterface() {
    WiFiClient webclient = server.available();
    if (webclient) {
        String currentLine = "";
        bool isPost = false;
        String postBody = "";
        
        while (webclient.connected()) {
            if (webclient.available()) {
                char c = webclient.read();
                
                // Store the HTTP method line
                if (currentLine.length() == 0) {
                    if (c == 'P') isPost = true;
                }
                
                if (c == '\n') {
                    if (currentLine.length() == 0) {
                        // Headers are complete
                        if (isPost) {
                            // Read the POST body
                            delay(10); // Give time for data to arrive
                            while(webclient.available()) {
                                postBody += (char)webclient.read();
                            }
                            
                            // Parse form data
                            if (postBody.indexOf("username=") != -1 && postBody.indexOf("password=") != -1) {
                                // Extract username
                                int userStart = postBody.indexOf("username=") + 9;
                                int userEnd = postBody.indexOf("&", userStart);
                                username = urlDecode(postBody.substring(userStart, userEnd));
                                
                                // Extract password
                                int passStart = postBody.indexOf("password=") + 9;
                                password = urlDecode(postBody.substring(passStart));
                                
                                // Debug output
                                Serial.println("Credentials updated:");
                                Serial.println("Username: " + username);
                                Serial.println("Password: " + password);

                                saveCredentials();
                                Serial.println("Credentials saved to EEPROM");
                            }
                            
                            // Send success response
                            webclient.println(successPage);
                        } else {
                            // Serve login page
                            webclient.println("HTTP/1.1 200 OK");
                            webclient.println("Content-Type: text/html");
                            webclient.println("Connection: close");
                            webclient.println();
                            webclient.println(loginPage);
                        }
                        break;
                    } else {
                        currentLine = "";
                    }
                } else if (c != '\r') {
                    currentLine += c;
                }
            }
        }
        
        webclient.stop();
    }
}

void loop() {
    handleWebInterface();
    
    static String barcode = "";
    static unsigned long lastReceived = 0;
    const unsigned long timeout = 1000;

    while (Serial1.available() > 0) {
        char receivedChar = Serial1.read();
        lastReceived = millis();

        if (receivedChar == '\r' || receivedChar == '\n') {
            if (barcode.length() > 0) {
                Serial.println("Sending barcode: " + barcode);
                sendBarcode(barcode);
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

void saveCredentials() {
    // Save validation flag
    EEPROM.write(CREDENTIALS_FLAG_ADDR, VALID_CREDENTIALS_FLAG);
    
    // Clear storage areas
    for(int i = 0; i < USERNAME_MAX_LENGTH; i++) {
        EEPROM.write(USERNAME_ADDR + i, 0);
    }
    for(int i = 0; i < PASSWORD_MAX_LENGTH; i++) {
        EEPROM.write(PASSWORD_ADDR + i, 0);
    }
    
    // Write new credentials
    for(unsigned int i = 0; i < username.length(); i++) {
        EEPROM.write(USERNAME_ADDR + i, username[i]);
    }
    for(unsigned int i = 0; i < password.length(); i++) {
        EEPROM.write(PASSWORD_ADDR + i, password[i]);
    }
    
    EEPROM.end(); // Required for UNO R4 WiFi
}

String urlDecode(const String& str) {
    String decoded = "";
    char c;
    for (int i = 0; i < str.length(); i++) {
        if (str[i] == '%') {
            if (i + 2 < str.length()) {
                c = (hexToInt(str[i + 1]) << 4) | hexToInt(str[i + 2]);
                decoded += c;
                i += 2;
            }
        } else if (str[i] == '+') {
            decoded += ' ';
        } else {
            decoded += str[i];
        }
    }
    return decoded;
}

int hexToInt(char c) {
    if (c >= '0' && c <= '9') return c - '0';
    if (c >= 'A' && c <= 'F') return c - 'A' + 10;
    if (c >= 'a' && c <= 'f') return c - 'a' + 10;
    return 0;
}