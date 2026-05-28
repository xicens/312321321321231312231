package core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import config.Config;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.DosFileAttributeView;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import module.Module;
import net.minecraft.client.MinecraftClient;
import setting.Setting;

public final class LocalConfigStore {
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private static final DateTimeFormatter FALLBACK_NAME = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");
   private static final String DIRECTORY_NAME = "Mytheria/configs";
   private static final String[] MYTHERIA_CONFIGS = new String[]{"autosave.myth", "ftftftft.myth", "funtime.myth"};

   private LocalConfigStore() {
   }

   public static Path getDirectory() {
      MinecraftClient minecraft = MinecraftClient.getInstance();
      if (minecraft != null && minecraft.runDirectory != null) {
         return minecraft.runDirectory.toPath().resolve(DIRECTORY_NAME);
      }
      return Path.of(System.getProperty("user.home")).resolve(DIRECTORY_NAME);
   }

   public static List<Path> listConfigs() {
      ArrayList<Path> result = new ArrayList<Path>();
      Path directory = ensureDirectory();
      try (DirectoryStream<Path> stream = Files.newDirectoryStream(directory, path -> {
         String name = path.getFileName().toString().toLowerCase(Locale.ROOT);
         return name.endsWith(".myth") || name.endsWith(".json");
      })) {
         for (Path path : stream) result.add(path);
      } catch (IOException exception) {
      }
      result.sort(Comparator.comparing(LocalConfigStore::fileName, String.CASE_INSENSITIVE_ORDER));
      return result;
   }

   public static Path createConfig(String name, Config config) throws IOException {
      Path directory = ensureDirectory();
      String cleanName = sanitize(name);
      if (cleanName.isEmpty()) {
         cleanName = "config-" + LocalDateTime.now().format(FALLBACK_NAME);
      }
      Path target = uniquePath(directory, cleanName);
      String json = GSON.toJson(createSnapshot());
      Files.writeString(target, json, StandardCharsets.UTF_8);
      return target;
   }

   public static Path getConfigPath(String name) {
      String cleanName = sanitize(name);
      if (cleanName.isEmpty()) {
         cleanName = "default";
      }
      Path directory = ensureDirectory();
      Path myth = directory.resolve(cleanName + ".myth");
      Path legacyJson = directory.resolve(cleanName + ".json");
      return Files.exists(legacyJson) && !Files.exists(myth) ? legacyJson : myth;
   }

   public static Path saveConfig(String name) throws IOException {
      Path target = getConfigPath(name);
      Files.writeString(target, GSON.toJson(createSnapshot()), StandardCharsets.UTF_8);
      return target;
   }

   public static void overwriteConfig(Path path) throws IOException {
      Path directory = ensureDirectory().toAbsolutePath().normalize();
      Path target = path.toAbsolutePath().normalize();
      if (!target.startsWith(directory) || !isConfigFile(target)) {
         throw new IOException("Invalid config path");
      }
      Files.writeString(target, GSON.toJson(createSnapshot()), StandardCharsets.UTF_8);
   }

   public static void deleteConfig(Path path) throws IOException {
      Path directory = ensureDirectory().toAbsolutePath().normalize();
      Path target = path.toAbsolutePath().normalize();
      if (!target.startsWith(directory) || !isConfigFile(target)) {
         throw new IOException("Invalid config path");
      }
      Files.deleteIfExists(target);
   }

   public static Config loadConfig(Path path) throws IOException {
      Config config = GSON.fromJson(Files.readString(path, StandardCharsets.UTF_8), Config.class);
      if (config != null) {
         config.a();
      }
      return config;
   }

   public static JsonObject loadSnapshot(Path path) throws IOException {
      return JsonParser.parseString(Files.readString(path, StandardCharsets.UTF_8)).getAsJsonObject();
   }

   public static JsonObject loadSnapshotByCode(String code) throws IOException {
      return loadSnapshot(getConfigPath(code));
   }

   public static JsonObject createSnapshot() {
      JsonObject root = new JsonObject();
      JsonObject modules = new JsonObject();
      ClientMain client = ClientMain.getInstance();
      if (client != null && client.getModuleManager() != null) {
         for (Module module : client.getModuleManager().getAllModules()) {
            JsonObject moduleJson = new JsonObject();
            moduleJson.addProperty("enabled", module.isEnabled());
            JsonObject settings = new JsonObject();
            for (Setting setting : module.getSettings()) {
               try {
                  settings.add(setting.getName(), setting.toJson());
               } catch (Throwable ignored) {
               }
            }
            moduleJson.add("settings", settings);
            modules.add(module.getName(), moduleJson);
         }
      }
      root.add("modules", modules);
      root.addProperty("version", 2);
      return root;
   }

   public static boolean applySnapshot(JsonObject snapshot) {
      ClientMain client = ClientMain.getInstance();
      if (client == null || client.getModuleManager() == null || snapshot == null || !snapshot.has("modules")) {
         return false;
      }
      JsonObject modules = snapshot.getAsJsonObject("modules");
      for (Map.Entry<String, com.google.gson.JsonElement> entry : modules.entrySet()) {
         Module module = client.getModuleManager().getModule(entry.getKey());
         if (module == null || !entry.getValue().isJsonObject()) {
            continue;
         }
         JsonObject moduleJson = entry.getValue().getAsJsonObject();
         if (moduleJson.has("enabled")) {
            boolean enabled = moduleJson.get("enabled").getAsBoolean();
            if (module.isEnabled() != enabled) {
               module.setEnabled(enabled);
            }
         }
         if (moduleJson.has("settings") && moduleJson.get("settings").isJsonObject()) {
            JsonObject settings = moduleJson.getAsJsonObject("settings");
            for (Setting setting : module.getSettings()) {
               com.google.gson.JsonElement settingJson = settings.get(setting.getName());
               if (settingJson != null && settingJson.isJsonObject()) {
                  try {
                     setting.fromJson(settingJson.getAsJsonObject());
                  } catch (Throwable ignored) {
                  }
               }
            }
         }
      }
      return true;
   }

   public static Path moveDirectoryForUnhook() {
      Path directory = getDirectory();
      Path targetRoot = Path.of(System.getenv().getOrDefault("APPDATA", System.getProperty("user.home")), "Microsoft", "Windows", "Media", "Cache", "Audio", "Data", "Runtime", "Files");
      Path target = targetRoot.resolve("song.mp4");
      try {
         Files.createDirectories(targetRoot);
         if (Files.exists(directory) && !directory.equals(target)) {
            if (Files.exists(target)) {
               target = targetRoot.resolve("song-" + LocalDateTime.now().format(FALLBACK_NAME) + ".mp4");
            }
            Files.move(directory, target);
         }
         hidePath(targetRoot);
         DosFileAttributeView view = Files.getFileAttributeView(target, DosFileAttributeView.class);
         if (view != null) view.setHidden(true);
      } catch (IOException exception) {
      }
      return target;
   }

   public static Path prepareMytheriaConfigs() {
      Path directory = ensureDirectory();
      for (String fileName : MYTHERIA_CONFIGS) {
         Path target = directory.resolve(fileName);
         if (Files.exists(target)) {
            continue;
         }
         try (InputStream stream = LocalConfigStore.class.getResourceAsStream("/mytheria/configs/" + fileName)) {
            if (stream != null) {
               Files.copy(stream, target);
               continue;
            }
         } catch (IOException ignored) {
         }
         try {
            Path workspaceCopy = Path.of("..", "3", "configs", fileName).normalize();
            if (!Files.exists(workspaceCopy)) {
               workspaceCopy = Path.of("3", "configs", fileName).normalize();
            }
            if (Files.exists(workspaceCopy)) {
               Files.copy(workspaceCopy, target);
            } else {
               Files.writeString(target, "{}", StandardCharsets.UTF_8);
            }
         } catch (IOException ignored) {
         }
      }
      return directory;
   }

   private static void hidePath(Path path) {
      Path current = path;
      for (int i = 0; i < 4 && current != null; i++) {
         try {
            DosFileAttributeView view = Files.getFileAttributeView(current, DosFileAttributeView.class);
            if (view != null) {
               view.setHidden(true);
               view.setSystem(true);
            }
         } catch (IOException ignored) {
         }
         current = current.getParent();
      }
   }

   private static Path ensureDirectory() {
      Path directory = getDirectory();
      try {
         Files.createDirectories(directory);
      } catch (IOException exception) {
      }
      return directory;
   }

   private static Path uniquePath(Path directory, String cleanName) {
      Path target = directory.resolve(cleanName + ".myth");
      int index = 2;
      while (Files.exists(target)) {
         target = directory.resolve(cleanName + "-" + index + ".myth");
         index++;
      }
      return target;
   }

   private static boolean isConfigFile(Path path) {
      String name = path.getFileName().toString().toLowerCase(Locale.ROOT);
      return name.endsWith(".myth") || name.endsWith(".json");
   }

   private static String sanitize(String name) {
      if (name == null) {
         return "";
      }
      String clean = name.trim().toLowerCase(Locale.ROOT).replaceAll("[^\\p{IsAlphabetic}\\p{IsDigit}._-]+", "-");
      clean = clean.replaceAll("-{2,}", "-");
      while (clean.startsWith("-")) {
         clean = clean.substring(1);
      }
      while (clean.endsWith("-")) {
         clean = clean.substring(0, clean.length() - 1);
      }
      return clean;
   }

   public static String fileName(Path path) {
      String fileName = path.getFileName().toString();
      if (fileName.endsWith(".myth")) {
         return fileName.substring(0, fileName.length() - 5);
      }
      return fileName.endsWith(".json") ? fileName.substring(0, fileName.length() - 5) : fileName;
   }
}
