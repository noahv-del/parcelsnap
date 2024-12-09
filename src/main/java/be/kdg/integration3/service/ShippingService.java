package be.kdg.integration3.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

@Service
public class ShippingService {

    public ShippingService() {
    }

    public void fetchAndSaveShipment(String apiKey, String barcode) {
        try {
            // Construct URL
            String url = "https://api-eu.dhl.com/track/shipments?trackingNumber=" + barcode;

            // HTTP client and request
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("DHL-API-Key", apiKey)
                    .header("Accept", "application/json")
                    .GET()
                    .build();

            // Send request
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            // Check response status
            if (response.statusCode() == 200) {
                ObjectMapper mapper = new ObjectMapper();
                JsonNode rootNode = mapper.readTree(response.body());

                long shipmentId = Long.parseLong(rootNode.path("shipments").get(0).path("id").asText());
                saveToDB(barcode, shipmentId);
            } else {
                System.out.println("Error: " + response.statusCode());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void saveToDB(String barcode, long shipmentId) {
        String DB_URL = "jdbc:postgresql://10.134.178.170:5432/team20";
        String DB_USER = "dbuser";
        String DB_PASSWORD = "zQ14*z@Abhz%@S";

        try (Connection con = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            // id and barcode from barcode table
            String sql1 = "Select id, barcode FROM barcode WHERE barcode = ?";
            PreparedStatement ps = con.prepareStatement(sql1);
            ps.setString(1, barcode);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                long barcodeId = rs.getLong(1);
                String fullCode = rs.getString(2);

                String sql2 = "INSERT INTO shipments (id, barcode ,shipment_id) VALUES (?, ?, ?)";
                PreparedStatement statement = con.prepareStatement(sql2);
                statement.setLong(1, barcodeId);
                statement.setString(2, fullCode);
                statement.setLong(3, shipmentId);
                statement.executeUpdate();
                System.out.println("Successfully added data");
            } else {
                System.out.println("Code not found" + barcode);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

