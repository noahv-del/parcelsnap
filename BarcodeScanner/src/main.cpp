#include <Arduino.h>
#include <SoftwareSerial.h>
#include <WiFiEsp.h>
#include <WiFiEspClient.h>

// Create a SoftwareSerial object for the ESP module
SoftwareSerial espSerial(2, 3); // RX, TX for ESP module

char ssid[] = "RYANSLAPTOP";       // your network SSID (name)
char pass[] = "ryan1234";             // your network password
int status = WL_IDLE_STATUS;    // WiFi radio's status

WiFiEspClient client;

void setup() {
  // Initialize hardware serial for barcode scanner (TX/RX on pins 0 and 1)
  Serial.begin(9600);

  // Initialize SoftwareSerial for ESP module
  espSerial.begin(9600);

  // Initialize ESP module
  WiFi.init(&espSerial);

  // Check for the presence of the WiFi shield
  if (WiFi.status() == WL_NO_SHIELD) {
    Serial.println("WiFi shield not present");
    while (true); // Don't continue if no shield
  }

  // Attempt to connect to WiFi network
  while (status != WL_CONNECTED) {
    Serial.print("Attempting to connect to WPA SSID: ");
    Serial.println(ssid);
    status = WiFi.begin(ssid, pass);
    delay(10000); // Wait for connection
  }

  Serial.println("Connected to WiFi");

  // Retrieve and print the MAC address
  uint8_t mac[6]; // Array to store the MAC address
  WiFi.macAddress(mac);

  Serial.print("MAC Address: ");
  for (int i = 0; i < 6; i++) {
    if (i > 0) {
      Serial.print(":");
    }
    Serial.print(mac[i], HEX); // Print each byte in hexadecimal
  }
  Serial.println();
}

void sendBarcode(const String& barcode) {
  String path = "/api/barcodes";
  String contentType = "application/json";
  String postData = "{\"barcode\":\"" + barcode + "\"}";

  Serial.println("Sending HTTP POST request...");

  if (client.connect("10.134.178.170", 80)) {
    client.println("POST " + path + " HTTP/1.1");
    client.println("Host: 10.134.178.170");
    client.println("Content-Type: " + contentType);
    client.println("Content-Length: " + postData.length());
    client.println();
    client.println(postData);

    // Wait for response
    while (client.connected()) {
      if (client.available()) {
        String line = client.readStringUntil('\n');
        Serial.println(line);
        if (line == "\r") {
          break;
        }
      }
    }

    // Read the response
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

void loop() {
  static String barcode = "";
  static unsigned long lastReceived = 0;
  const unsigned long timeout = 1000;

  // Use hardware Serial (pins 0 and 1) for barcode scanner communication
  while (Serial.available() > 0) {
    char receivedChar = Serial.read();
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
