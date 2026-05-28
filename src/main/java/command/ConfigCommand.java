package command;

import core.LocalConfigStore;
import java.nio.file.Path;
import java.util.List;
import moscow.rockstar.systems.config.ConfigResetter;
import util.ChatUtil;

public class ConfigCommand extends Command {
   public ConfigCommand() {
      super(".cfg", ".config");
      this.b("list", "load", "code", "loadcode", "save", "delete", "del", "create", "reset");
   }

   @Override
   protected String getDescription() {
      return "Configs";
   }

   @Override
   protected void executeCommand(String action, String[] args) {
      try {
         switch (action) {
            case "list", "ls" -> listConfigs();
            case "load", "l" -> {
               if (!requireName(args, ".cfg load <name>")) return;
               Path path = LocalConfigStore.getConfigPath(args[2]);
               if (LocalConfigStore.applySnapshot(LocalConfigStore.loadSnapshot(path))) {
                  ChatUtil.sendSuccess("Loaded config: " + LocalConfigStore.fileName(path));
               } else {
                  ChatUtil.sendError("Load failed");
               }
            }
            case "code", "loadcode" -> {
               if (!requireName(args, ".cfg code <code>")) return;
               if (LocalConfigStore.applySnapshot(LocalConfigStore.loadSnapshotByCode(args[2]))) {
                  ChatUtil.sendSuccess("Loaded config code: " + args[2]);
               } else {
                  ChatUtil.sendError("Load failed");
               }
            }
            case "save", "s", "create", "c" -> {
               if (!requireName(args, ".cfg save <name>")) return;
               Path path = LocalConfigStore.saveConfig(args[2]);
               ChatUtil.sendSuccess("Saved config: " + LocalConfigStore.fileName(path));
            }
            case "delete", "del", "d" -> {
               if (!requireName(args, ".cfg delete <name>")) return;
               Path path = LocalConfigStore.getConfigPath(args[2]);
               LocalConfigStore.deleteConfig(path);
               ChatUtil.sendSuccess("Deleted config: " + args[2]);
            }
            case "reset" -> {
               ConfigResetter.resetCurrentConfig();
               ChatUtil.sendSuccess("Config reset");
            }
            default -> showUsage();
         }
      } catch (Throwable throwable) {
         ChatUtil.sendError("Config command failed: " + (throwable.getMessage() == null ? "unknown" : throwable.getMessage()));
      }
   }

   private boolean requireName(String[] args, String usage) {
      if (args.length < 3) {
         ChatUtil.sendUsage(usage);
         return false;
      }
      return true;
   }

   private void listConfigs() {
      List<Path> configs = LocalConfigStore.listConfigs();
      if (configs.isEmpty()) {
         ChatUtil.sendWarning("No configs yet");
         return;
      }
      ChatUtil.sendHeader("Configs");
      for (Path path : configs) {
         ChatUtil.sendMessage("- " + LocalConfigStore.fileName(path));
      }
   }

   @Override
   protected void showUsage() {
      ChatUtil.sendMessage(".cfg list");
      ChatUtil.sendMessage(".cfg save <name>");
      ChatUtil.sendMessage(".cfg load <name>");
      ChatUtil.sendMessage(".cfg code <code>");
      ChatUtil.sendMessage(".cfg delete <name>");
      ChatUtil.sendMessage(".cfg reset");
   }
}
