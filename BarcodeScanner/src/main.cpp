#include <Arduino.h>
#include <SoftwareSerial.h>
#include <WiFiEsp.h>
#include <WiFiEspClient.h>

// Emulate Serial1 on pins 2/3 if not present
#ifndef HAVE_HWSERIAL1
#include "SoftwareSerial.h"
SoftwareSerial espSerial(3, 2); // RX, TX for ESP module
#endif

// Define pins for the barcode scanner
#define BARCODE_RX_PIN 4
#define BARCODE_TX_PIN 5

// Create a SoftwareSerial object for the barcode scanner
SoftwareSerial barcodeSerial(BARCODE_RX _PIN, BARCODE_TX_PIN);

char ssid[] = "KdG-iDev";            // your network SSID (name)
char pass[] = "pw";               // your network password
int status = WL_IDLE_STATUS;             // the Wifi radio's status

WiFiEspClient client;

void setup() {
  // initialize serial for debugging
  Serial.begin(9600);
  // initialize serial for ESP module
  espSerial.begin(9600);
  // initialize serial for barcode scanner
  barcodeSerial.begin(9600);
  // initialize ESP module
  // WiFi.init(&espSerial);
  Serial.println("SIMULATED: Initializing ESP Module");
  Serial.println("SIMULATED: ESP Module Initialized");

  // // check for the presence of the shield
  // if (WiFi.status() == WL_NO_SHIELD) {
  //   Serial.println("WiFi shield not present");
  //   while (true); // don't continue
  // }

  // // attempt to connect to WiFi network
  // while (status != WL_CONNECTED) {
    Serial.print("SIMULATED: Attempting to connect to WPA SSID: ");
    Serial.println(ssid);
  //   status = WiFi.begin(ssid, pass);
  //   // delay(10000);
  // }

  Serial.println("SIMULATED: Connected to WiFi");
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

  while (barcodeSerial.available() > 0) {
    char receivedChar = barcodeSerial.read();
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