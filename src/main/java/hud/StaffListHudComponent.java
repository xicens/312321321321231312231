package hud;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.regex.Pattern;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.scoreboard.Team;
import net.minecraft.util.Formatting;
import net.minecraft.world.GameMode;
import org.joml.Matrix4f;

public class StaffListHudComponent extends ListHudComponent<StaffListEntry> {
   private static final Pattern NAME = Pattern.compile("^\\w{3,16}$");

   public StaffListHudComponent(float x, float y) {
      super(x, y, "Staff List", "StaffList", 21.0F, 32.0F);
      this.width = 220.0F;
   }

   @Override
   public boolean isAlwaysVisible() {
      return true;
   }

   @Override
   protected void b() {
      HashSet<String> preview = new HashSet<>();
      preview.add("AdminExample");
      this.entryManager.a(preview, key -> new StaffListEntry("SystemPlayer", "Admin", false, key));
   }

   @Override
   protected void a() {
      MinecraftClient client = MinecraftClient.getInstance();
      if (client.player == null || client.getNetworkHandler() == null || client.world == null) {
         return;
      }
      HashSet<String> names = new HashSet<>();
      HashMap<String, StaffState> states = new HashMap<>();
      List<String> online = new ArrayList<>();
      for (PlayerListEntry entry : client.getNetworkHandler().getPlayerList()) {
         String name = entry.getProfile().getName();
         if (NAME.matcher(name).matches()) {
            online.add(name);
         }
         Team team = entry.getScoreboardTeam();
         if (team == null) {
            continue;
         }
         String prefix = Formatting.strip(team.getPrefix().getString()).toLowerCase();
         if (!looksLikeStaff(prefix)) {
            continue;
         }
         names.add(name);
         states.put(name, new StaffState(name, normalizeRank(prefix), entry.getGameMode() == GameMode.SPECTATOR));
      }
      for (Team team : client.world.getScoreboard().getTeams()) {
         if (team.getPrefix().getString().isEmpty()) {
            continue;
         }
         String player = team.getPlayerList().toString().replace("[", "").replace("]", "");
         if (player.isEmpty() || online.contains(player)) {
            continue;
         }
         String prefix = Formatting.strip(team.getPrefix().getString()).toLowerCase();
         if (!looksLikeStaff(prefix)) {
            continue;
         }
         names.add(player);
         states.put(player, new StaffState(player, normalizeRank(prefix), true));
      }
      this.entryManager.a(names, key -> {
         StaffState state = states.get(key);
         return state == null ? null : new StaffListEntry(state.name, state.rank, state.vanished, key);
      });
   }

   private boolean looksLikeStaff(String prefix) {
      return prefix.contains("helper")
         || prefix.contains("moder")
         || prefix.contains("admin")
         || prefix.contains("owner")
         || prefix.contains("curator")
         || prefix.contains("support")
         || prefix.contains("staff")
         || prefix.contains("админ")
         || prefix.contains("модер")
         || prefix.contains("хелпер")
         || prefix.contains("куратор");
   }

   private String normalizeRank(String prefix) {
      if (prefix.contains("owner")) return "Owner";
      if (prefix.contains("admin") || prefix.contains("админ")) return "Admin";
      if (prefix.contains("moder") || prefix.contains("модер")) return "Moder";
      if (prefix.contains("helper") || prefix.contains("хелпер")) return "Helper";
      if (prefix.contains("curator") || prefix.contains("куратор")) return "Curator";
      if (prefix.contains("support")) return "Support";
      return "Staff";
   }

   @Override
   protected void d(Matrix4f matrix4f, float x, float y, StaffListEntry entry, float rowHeight, float alpha) {
      float rowX = x + 8.0F;
      float rowWidth = this.width - 16.0F;
      gui.GuiDdntRender.drawRoundRect(matrix4f, rowX, y, rowWidth, rowHeight, 6.0F, withAlpha(0xFF171F2A, 255));
      gui.GuiDdntRender.drawRoundRectBorder(matrix4f, rowX, y, rowWidth, rowHeight, 6.0F, withAlpha(0xFF2A3442, 255));
      int dot = entry.online ? withAlpha(0xFFE7AA4C, 220) : withAlpha(this.themeAccent(0xFF67B7FF), 210);
      gui.GuiDdntRender.drawRoundRect(matrix4f, rowX + 8.0F, y + 8.0F, 6.0F, 6.0F, 3.0F, dot);
      this.drawTextWithFallback(matrix4f, this.aja, entry.name, rowX + 20.0F, y + 5.0F, 9.0F, Bz, alpha);
      float rankWidth = this.Cj != null ? this.Cj.c(entry.displayName, 8.0F) : entry.displayName.length() * 4.0F;
      float pillWidth = Math.max(40.0F, rankWidth + 12.0F);
      float pillX = rowX + rowWidth - pillWidth - 8.0F;
      int pill = entry.online ? withAlpha(0xFF2E4023, 255) : withAlpha(0xFF212A36, 255);
      gui.GuiDdntRender.drawRoundRect(matrix4f, pillX, y + 4.0F, pillWidth, rowHeight - 8.0F, 5.0F, pill);
      gui.GuiDdntRender.drawRoundRectBorder(matrix4f, pillX, y + 4.0F, pillWidth, rowHeight - 8.0F, 5.0F, withAlpha(0xFF313C4B, 255));
      this.drawTextWithFallback(matrix4f, this.Cj, entry.displayName, pillX + (pillWidth - rankWidth) * 0.5F, y + 6.0F, 8.0F, entry.online ? new Color(255, 210, 120) : KY, alpha);
   }

   private record StaffState(String name, String rank, boolean vanished) {
   }
}
