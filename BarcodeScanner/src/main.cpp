#include <Arduino.h>
#include <SoftwareSerial.h>

const int rxPin = 2; // Arduino RX (Scanner TX)
const int txPin = 4                                 ; // Arduino TX (Scanner RX)

SoftwareSerial barcodeScanner(rxPin, txPin);

void setup() {
    Serial.begin(9600);
    barcodeScanner.begin(9600); // Ensure this matches scanner's baud rate
    Serial.println("Initializing Barcode Scanner...");
}

void loop() {
    if (barcodeScanner.available()) {
        Serial.println("Data received:");
        while (barcodeScanner.available()) {
            char c = barcodeScanner.read();
            Serial.print(c); // Print each character
        }
        Serial.println(); // Print newline after barcode
    } else {
        Serial.println("No data from scanner.");
    }
    delay(500); // Adjust delay as necessary
}
