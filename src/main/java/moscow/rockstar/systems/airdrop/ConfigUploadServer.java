package moscow.rockstar.systems.airdrop;

import fi.iki.elonen.NanoHTTPD;
import fi.iki.elonen.NanoHTTPD.IHTTPSession;
import fi.iki.elonen.NanoHTTPD.Method;
import fi.iki.elonen.NanoHTTPD.Response;
import fi.iki.elonen.NanoHTTPD.Response.Status;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;
import lombok.Generated;
import moscow.rockstar.Rockstar;
import moscow.rockstar.systems.config.ConfigFile;
import moscow.rockstar.systems.config.ConfigManager;
import moscow.rockstar.systems.file.FileManager;
import moscow.rockstar.utility.interfaces.IMinecraft;

public class ConfigUploadServer extends NanoHTTPD implements IMinecraft {
   private final File directory = new File(FileManager.DIRECTORY, "configs");
   private String name;
   private boolean render;

   public ConfigUploadServer() throws IOException {
      super(5656);
      if (!this.directory.exists() && !this.directory.mkdirs()) {
         throw new IOException("ÐÐµ ÑƒÐ´Ð°Ð»Ð¾ÑÑŒ ÑÐ¾Ð·Ð´Ð°Ñ‚ÑŒ Ð¿Ð°Ð¿ÐºÑƒ Ð´Ð»Ñ ÐºÐ¾Ð½Ñ„Ð¸Ð³Ð¾Ð²: " + this.directory);
      } else {
         this.start(5000, false);
         System.out.println("Ð¡ÐµÑ€Ð²ÐµÑ€ Ð·Ð°Ð¿ÑƒÑ‰ÐµÐ½ Ð½Ð° Ð¿Ð¾Ñ€Ñ‚Ñƒ 5656, ÐºÐ¾Ð½Ñ„Ð¸Ð³Ð¸ Ð² " + this.directory.getAbsolutePath());
      }
   }

   public Response serve(IHTTPSession session) {
      if (Method.POST.equals(session.getMethod())) {
         try {
            Map<String, String> files = new HashMap<>();
            session.parseBody(files);
            String tmpPath = files.get("file");
            if (tmpPath != null) {
               String originalName = (String)session.getParms().get("file");
               if (originalName == null || originalName.isEmpty()) {
                  originalName = "config.myth";
               }

               String configName = originalName.endsWith(".myth") || originalName.endsWith(".rock")
                     ? originalName.substring(0, originalName.length() - 5)
                     : originalName;
               this.name = configName + ".myth";
               this.render = true;
               File dest = new File(this.directory, configName + ".myth");
               Files.copy(Path.of(tmpPath), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
               System.out.println("ÐšÐ¾Ð½Ñ„Ð¸Ð³ Ð¿Ð¾Ð»ÑƒÑ‡ÐµÐ½, Ð¾Ð¶Ð¸Ð´Ð°ÐµÐ¼ Ð¿Ð¾ÑÐ²Ð»ÐµÐ½Ð¸Ñ " + dest.getName());
               long start = System.currentTimeMillis();

               while (!dest.exists() && System.currentTimeMillis() - start < 5000L) {
                  try {
                     Thread.sleep(50L);
                  } catch (InterruptedException var10) {
                     break;
                  }
               }

               if (!dest.exists()) {
                  return newFixedLengthResponse(Status.INTERNAL_ERROR, "text/plain", "Ð¤Ð°Ð¹Ð» Ð½Ðµ Ð¿Ð¾ÑÐ²Ð¸Ð»ÑÑ Ð² Ð¿Ð°Ð¿ÐºÐµ Ð¿Ð¾ÑÐ»Ðµ ÐºÐ¾Ð¿Ð¸Ñ€Ð¾Ð²Ð°Ð½Ð¸Ñ");
               }

               System.out.println("Ð¤Ð°Ð¹Ð» Ð¿Ð¾Ð´Ñ‚Ð²ÐµÑ€Ð¶Ð´Ñ‘Ð½, Ð»Ð¾Ð°Ð´Ð¸Ð¼ ÐºÐ¾Ð½Ñ„Ð¸Ð³ " + dest.getName());
               ConfigManager mgr = Rockstar.getInstance().getConfigManager();
               ConfigFile cfg = mgr.getConfig(configName);
               if (cfg == null) {
                  cfg = new ConfigFile(configName);
                  mgr.getConfigFiles().add(cfg);
               }

               cfg.load();
               return newFixedLengthResponse("ÐšÐ¾Ð½Ñ„Ð¸Ð³ ÑƒÑÐ¿ÐµÑˆÐ½Ð¾ Ð·Ð°Ð³Ñ€ÑƒÐ¶ÐµÐ½ Ð¸ Ð¿Ñ€Ð¸Ð¼ÐµÐ½Ñ‘Ð½");
            }
         } catch (Exception var11) {
            return newFixedLengthResponse("ÐžÑˆÐ¸Ð±ÐºÐ° Ð·Ð°Ð³Ñ€ÑƒÐ·ÐºÐ¸: " + var11.getMessage());
         }
      }

      this.render = false;
      String html = "<!DOCTYPE html> <html lang=\"ru\">\n<head>\n  <meta charset=\"UTF-8\">\n  <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n  <title>Ð—Ð°Ð³Ñ€ÑƒÐ·ÐºÐ° ÐºÐ¾Ð½Ñ„Ð¸Ð³Ð°</title>\n  <style>\n    body {\n      font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;\n      display: flex;\n      flex-direction: column;\n      align-items: center;\n      justify-content: center;\n      height: 100vh;\n      margin: 0;\n      padding: 20px;\n      background: #f2f2f2;\n    }\n\n    h1 {\n      font-size: 1.8em;\n      margin-bottom: 1em;\n      text-align: center;\n    }\n\n    form {\n      display: flex;\n      flex-direction: column;\n      gap: 15px;\n      width: 100%;\n      max-width: 400px;\n      background: #fff;\n      padding: 20px;\n      border-radius: 12px;\n      box-shadow: 0 4px 10px rgba(0,0,0,0.1);\n    }\n\n    input[type=\"file\"] {\n      font-size: 1.1em;\n    }\n\n    input[type=\"submit\"] {\n      padding: 12px;\n      font-size: 1.2em;\n      border: none;\n      border-radius: 8px;\n      background: #007aff;\n      color: white;\n      cursor: pointer;\n      transition: background 0.3s ease;\n    }\n\n    input[type=\"submit\"]:hover {\n      background: #005fcc;\n    }\n\n    @media (max-width: 400px) {\n      h1 {\n        font-size: 1.4em;\n      }\n      input[type=\"submit\"] {\n        font-size: 1em;\n        padding: 10px;\n      }\n    }\n  </style>\n</head>\n<body>\n  <h1>Ð—Ð°Ð³Ñ€ÑƒÐ·Ð¸Ñ‚ÑŒ ÐºÐ¾Ð½Ñ„Ð¸Ð³ Rockstar</h1>\n  <form method=\"POST\" enctype=\"multipart/form-data\">\n    <input type=\"file\" name=\"file\" accept=\".rock\" required />\n    <input type=\"submit\" value=\"ÐžÑ‚Ð¿Ñ€Ð°Ð²Ð¸Ñ‚ÑŒ Ð² ÐºÐ»Ð¸ÐµÐ½Ñ‚\" />\n  </form>\n</body> </html>";
      return newFixedLengthResponse(Status.OK, "text/html", html);
   }

   @Generated
   public String getName() {
      return this.name;
   }

   @Generated
   public boolean isRender() {
      return this.render;
   }
}
