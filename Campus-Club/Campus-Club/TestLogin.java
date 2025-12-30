import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class TestLogin {
    public static void main(String[] args) {
        try {
            // Create URL object
            URL url = new URL("http://localhost:8080/api/user/login");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            
            // Set request method to POST
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);
            
            // Create JSON data
            String jsonInputString = "{\"username\":\"testuser5\",\"password\":\"password123\"}";
            
            // Send request
            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = jsonInputString.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }
            
            // Get response code
            int responseCode = conn.getResponseCode();
            System.out.println("Response Code: " + responseCode);
            
            // Read response
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                StringBuilder response = new StringBuilder();
                String responseLine = null;
                while ((responseLine = br.readLine()) != null) {
                    response.append(responseLine.trim());
                }
                System.out.println("Response: " + response.toString());
            }
            
            conn.disconnect();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}