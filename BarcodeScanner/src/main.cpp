#include <Arduino.h>
#include <EEPROM.h>
#if defined(ARDUINO_UNOR4_WIFI)
#include <WiFiS3.h>
#elif defined(ARDUINO_PORTENTA_C33)
#include <WiFiC3.h>
#else
#error "Unsupported board for this sketch!"
#endif
#include "webpage.h"

// Add web server
WiFiServer server(80);
WiFiClient client;

// Credentials
String username = "";
String password = "";

// network SSID (name)
char ssid[] = "telenet-9701065";       
// network password
char pass[] = "d4WWjzze2vrb";          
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
String base64Encode(const String& input);
void sendBarcode(const String& barcode);
void handleWebInterface();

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

// helper function for Base64 encoding
String base64Encode(const String& input) {
  const char* CODES = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/=";
  String encoded = "";
  int i = 0;
  
  while (i < input.length()) {
    uint8_t b1 = i < input.length() ? (uint8_t)input.charAt(i++) : 0;
    uint8_t b2 = i < input.length() ? (uint8_t)input.charAt(i++) : 0;
    uint8_t b3 = i < input.length() ? (uint8_t)input.charAt(i++) : 0;
    
    uint8_t c1 = b1 >> 2;
    uint8_t c2 = ((b1 & 0x3) << 4) | (b2 >> 4);
    uint8_t c3 = ((b2 & 0xf) << 2) | (b3 >> 6);
    uint8_t c4 = b3 & 0x3f;
    
    encoded += CODES[c1];
    encoded += CODES[c2];
    encoded += (i > (input.length() + 1)) ? '=' : CODES[c3];
    encoded += (i > input.length()) ? '=' : CODES[c4];
  }
  return encoded;
}

void sendBarcode(const String& barcode) {
  String path = "/api/barcodes";
  String contentType = "application/json";
  String postData = "{\"barcode\":\"" + barcode + "\"}";

  Serial.println("\n--- Starting HTTP Request ---");
  Serial.println("POST Data: " + postData);

  if (client.connect("10.134.178.170", 80) | true) {
    // Prepare headers
    String headers = "POST " + path + " HTTP/1.1\r\n";
    headers += "Host: 10.134.178.170\r\n";
    headers += "Content-Type: " + contentType + "\r\n";
    
    // Add auth header if credentials exist
    if (username.length() > 0 && password.length() > 0) {
      String auth = username + ":" + password;
      String encodedAuth = base64Encode(auth);
      headers += "Authorization: Basic " + encodedAuth + "\r\n";
      Serial.println("Auth header added: Basic " + encodedAuth);
    } else {
      Serial.println("No credentials set - skipping auth header");
    }
    
    headers += "Content-Length: " + String(postData.length()) + "\r\n";
    headers += "\r\n";

    // Log full request
    Serial.println("Sending headers:");
    Serial.println(headers);

    // Send request
    client.print(headers);
    client.println(postData);

    while (client.connected()) {
      if (client.available()) {
        String line = client.readStringUntil('\n');
        Serial.println(line);
        if (line == "\r") {
          break;
        }
      }
    }

    String response = "";
    while (client.available()) {
      response += client.readStringUntil('\n');
    }

    Serial.print("Response: ");
    Serial.println(response);

    client.stop();
  } else {
    Serial.println("Connection failed");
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
                                username = postBody.substring(userStart, userEnd);
                                
                                // Extract password
                                int passStart = postBody.indexOf("password=") + 9;
                                password = postBody.substring(passStart);
                                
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