#include <Arduino.h>

void setup() {
  Serial.begin(9600);
}

void loop() {
  static String barcode = "";
  static unsigned long lastReceived = 0;
  const unsigned long timeout = 1000;

  while (Serial.available() > 0) {
    char receivedChar = Serial.read();
    lastReceived = millis();

    if (receivedChar == '\r' || receivedChar == '\n') {
      Serial.println(barcode);
      barcode = "";
    } else {
      barcode += receivedChar;
    }
  }

  if (barcode.length() > 0 && millis() - lastReceived > timeout) {
    barcode = "";
  }
}
