package core;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public final class RemoteConfigStore {
   private static final String BASE_URL = "https://license-server-1-9t68.onrender.com";
   private static final Duration TIMEOUT = Duration.ofSeconds(12L);
   private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(TIMEOUT).build();

   private RemoteConfigStore() {
   }

   public static List<String> list() throws IOException {
      JsonObject response = post("/configs/list", basePayload());
      ArrayList<String> result = new ArrayList<String>();
      if (response.has("configs") && response.get("configs").isJsonArray()) {
      JsonArray array = response.getAsJsonArray("configs");
      for (int i = 0; i < array.size(); i++) {
         if (array.get(i).isJsonObject()) {
            JsonObject item = array.get(i).getAsJsonObject();
            result.add(item.has("name") ? item.get("name").getAsString() : item.toString());
         } else {
            result.add(array.get(i).getAsString());
         }
      }
      }
      return result;
   }

   public static void save(String name, JsonObject snapshot, boolean overwrite) throws IOException {
      JsonObject payload = basePayload();
      payload.addProperty("name", name);
      payload.addProperty("overwrite", overwrite);
      payload.add("data", snapshot);
      post("/configs/save", payload);
   }

   public static JsonObject load(String name) throws IOException {
      JsonObject payload = basePayload();
      payload.addProperty("name", name);
      JsonObject response = post("/configs/load", payload);
      if (!response.has("data") || !response.get("data").isJsonObject()) {
         throw new IOException("Config data is empty");
      }
      return response.getAsJsonObject("data");
   }

   public static JsonObject loadByCode(String code) throws IOException {
      JsonObject payload = basePayload();
      payload.addProperty("code", code);
      JsonObject response = post("/configs/code", payload);
      if (!response.has("data") || !response.get("data").isJsonObject()) {
         throw new IOException("Config data is empty");
      }
      return response.getAsJsonObject("data");
   }

   public static void delete(String name) throws IOException {
      JsonObject payload = basePayload();
      payload.addProperty("name", name);
      post("/configs/delete", payload);
   }

   private static JsonObject basePayload() throws IOException {
      if (!LicenseManager.isVerified() || LicenseManager.getLicensedKey().isBlank()) {
         throw new IOException("License is not verified");
      }
      JsonObject payload = new JsonObject();
      payload.addProperty("key", LicenseManager.getLicensedKey());
      payload.addProperty("hwid", LicenseManager.getHwid());
      return payload;
   }

   private static JsonObject post(String endpoint, JsonObject payload) throws IOException {
      try {
         HttpRequest request = HttpRequest.newBuilder(URI.create(BASE_URL + endpoint))
            .timeout(TIMEOUT)
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(payload.toString(), StandardCharsets.UTF_8))
            .build();
         HttpResponse<String> response = HTTP.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
         if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IOException("Server error: " + response.statusCode());
         }
         JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();
         String status = json.has("status") ? json.get("status").getAsString() : "error";
         if (!"ok".equals(status)) {
            throw new IOException(json.has("message") ? json.get("message").getAsString() : status);
         }
         return json;
      } catch (IOException exception) {
         throw exception;
      } catch (Exception exception) {
         throw new IOException(exception);
      }
   }
}
