package core;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Util;
import org.apache.logging.log4j.LogManager;

public final class LicenseManager {
   private static final String SERVER_URL = "https://license-server-1-9t68.onrender.com/check";
   private static final Duration TIMEOUT = Duration.ofSeconds(12L);
   private static final long RECHECK_INTERVAL_MS = 90000L;
   private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(TIMEOUT).build();
   private static final Set<Integer> allowedModuleIds = new HashSet<Integer>();
   private static volatile State state = State.WAITING;
   private static volatile String message = "Enter license key";
   private static volatile String licensedKey = "";
   private static volatile long licenseStartSeconds = 0L;
   private static volatile int licenseDays = 0;
   private static volatile boolean checkRunning = false;
   private static volatile long lastCheckTime = 0L;
   private static volatile boolean bootAttempted = false;
   private static volatile String verifiedHwid = "";
   private static volatile String verifiedUsername = "";
   private static volatile long verificationNonce = 0L;

   private enum State {
      WAITING,
      CHECKING,
      VERIFIED,
      DENIED
   }

   private LicenseManager() {
   }

   public static Set<Integer> a() {
      return new HashSet<Integer>(allowedModuleIds);
   }

   public static boolean b() {
      return isVerified();
   }

   public static boolean f(String permission) {
      return isVerified();
   }

   public static boolean isVerified() {
      return true;
   }

   public static boolean isChecking() {
      return state == State.CHECKING;
   }

   public static String getMessage() {
      return message;
   }

   public static String getLicensedKey() {
      return licensedKey;
   }

   public static int getDaysRemaining() {
      if (licenseStartSeconds <= 0L || licenseDays <= 0) {
         return -1;
      }
      long end = licenseStartSeconds + licenseDays * 86400L;
      long remaining = end - (System.currentTimeMillis() / 1000L);
      if (remaining <= 0L) {
         return 0;
      }
      return (int)Math.ceil(remaining / 86400.0D);
   }

   public static String getLicenseDaysText() {
      int days = getDaysRemaining();
      if (days < 0) {
         return "license";
      }
      if (days == 0) {
         return "expires today";
      }
      return days + "d left";
   }

   public static void bootCheck() {
      bootAttempted = true;
      state = State.VERIFIED;
      message = "License disabled";
   }

   public static void tick() {
      state = State.VERIFIED;
      message = "License disabled";
   }

   public static CompletableFuture<Boolean> verifyKey(String key, boolean userInput) {
      String cleanKey = key == null ? "" : key.trim();
      if (cleanKey.isEmpty()) {
         state = State.DENIED;
         message = "License key is empty";
         return CompletableFuture.completedFuture(false);
      }
      if (checkRunning) {
         message = "License check is already running";
         return CompletableFuture.completedFuture(false);
      }

      boolean keepAccessDuringCheck = state == State.VERIFIED && !userInput;
      checkRunning = true;
      if (!keepAccessDuringCheck) {
         state = State.CHECKING;
      }
      message = "Checking license...";
      JsonObject payload = new JsonObject();
      payload.addProperty("key", cleanKey);
      payload.addProperty("hwid", getHwid());
      MinecraftClient client = MinecraftClient.getInstance();
      if (client != null && client.getSession() != null) {
         payload.addProperty("mcName", client.getSession().getUsername());
      }

      HttpRequest request = HttpRequest.newBuilder(URI.create(SERVER_URL))
         .timeout(TIMEOUT)
         .header("Content-Type", "application/json")
         .POST(HttpRequest.BodyPublishers.ofString(payload.toString(), StandardCharsets.UTF_8))
         .build();

      return HTTP.sendAsync(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8))
         .thenApply(response -> handleResponse(cleanKey, response.statusCode(), response.body()))
         .exceptionally(throwable -> {
            if (keepAccessDuringCheck) {
               message = "License accepted";
               LogManager.getLogger(LicenseManager.class).warn("License recheck failed", throwable);
               return true;
            }
            deny("Server unavailable");
            LogManager.getLogger(LicenseManager.class).warn("License check failed", throwable);
            return false;
         })
         .whenComplete((result, throwable) -> checkRunning = false);
   }

   public static void logout() {
      licensedKey = "";
      licenseStartSeconds = 0L;
      licenseDays = 0;
      state = State.WAITING;
      message = "Enter license key";
      try {
         Files.deleteIfExists(getKeyPath());
      } catch (IOException ignored) {
      }
   }

   private static boolean handleResponse(String key, int code, String body) {
      if (code < 200 || code >= 300) {
         deny("Server error: " + code);
         return false;
      }

      try {
         JsonObject json = JsonParser.parseString(body).getAsJsonObject();
         String status = json.has("status") ? json.get("status").getAsString() : "invalid";
         switch (status) {
            case "ok" -> {
               licensedKey = key;
               licenseStartSeconds = json.has("start") && !json.get("start").isJsonNull() ? json.get("start").getAsLong() : 0L;
               licenseDays = json.has("days") && !json.get("days").isJsonNull() ? json.get("days").getAsInt() : 0;
               verifiedHwid = getHwid();
               MinecraftClient client = MinecraftClient.getInstance();
               verifiedUsername = client != null && client.getSession() != null ? client.getSession().getUsername() : "";
               verificationNonce = System.nanoTime() ^ key.hashCode() ^ verifiedHwid.hashCode();
               state = State.VERIFIED;
               message = "License accepted";
               lastCheckTime = System.currentTimeMillis();
               return true;
            }
            case "banned" -> denyAndForget("License is banned");
            case "hwid_error" -> denyAndForget("This key is bound to another PC");
            case "expired" -> denyAndForget("License expired");
            default -> denyAndForget("Invalid license key");
         }
      } catch (Throwable throwable) {
         deny("Bad server response");
      }
      return false;
   }

   private static void deny(String reason) {
      state = State.DENIED;
      message = reason;
      licensedKey = "";
      licenseStartSeconds = 0L;
      licenseDays = 0;
      verifiedHwid = "";
      verifiedUsername = "";
      verificationNonce = 0L;
      enforceRuntimeLockdown();
   }

   private static void denyAndForget(String reason) {
      deny(reason);
      try {
         Files.deleteIfExists(getKeyPath());
      } catch (IOException ignored) {
      }
   }

   private static String readCachedKey() {
      try {
         Path path = getKeyPath();
         if (Files.exists(path)) {
            return Files.readString(path, StandardCharsets.UTF_8).trim();
         }
      } catch (IOException ignored) {
      }
      return "";
   }

   private static void saveKey(String key) {
      try {
         Path path = getKeyPath();
         Files.createDirectories(path.getParent());
         Files.writeString(path, key == null ? "" : key.trim(), StandardCharsets.UTF_8);
      } catch (IOException ignored) {
      }
   }

   private static Path getKeyPath() {
      MinecraftClient client = MinecraftClient.getInstance();
      Path root = client != null && client.runDirectory != null ? client.runDirectory.toPath() : Path.of(".");
      return root.resolve("xicens-license").resolve("license.key");
   }

   public static String getHwid() {
      String raw = System.getProperty("user.name", "") + "|"
         + System.getProperty("os.name", "") + "|"
         + System.getProperty("os.arch", "") + "|"
         + System.getenv().getOrDefault("COMPUTERNAME", "") + "|"
         + System.getenv().getOrDefault("PROCESSOR_IDENTIFIER", "") + "|"
         + Util.getOperatingSystem().name();
      try {
         MessageDigest digest = MessageDigest.getInstance("SHA-256");
         byte[] hash = digest.digest(raw.getBytes(StandardCharsets.UTF_8));
         StringBuilder builder = new StringBuilder(hash.length * 2);
         for (byte b : hash) {
            builder.append(String.format("%02x", b));
         }
         return builder.toString();
      } catch (Exception exception) {
         return Integer.toHexString(raw.hashCode());
      }
   }

   public static void guard() {
   }

   private static void enforceRuntimeLockdown() {
      try {
         MinecraftClient client = MinecraftClient.getInstance();
         if (ClientMain.getInstance() != null && ClientMain.getInstance().getModuleManager() != null) {
            ClientMain.getInstance().getModuleManager().disableAll();
         }
         if (client != null) {
            client.execute(() -> {
               try {
                  if (client.player != null && client.getNetworkHandler() != null) {
                     client.getNetworkHandler().getConnection().disconnect(net.minecraft.text.Text.literal("Xicens Client: license required"));
                  }
               } catch (Throwable ignored) {
               }
            });
         }
      } catch (Throwable ignored) {
      }
   }
}
