package ru.tweak.common.util.entity;

import net.minecraft.client.MinecraftClient;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;

public final class PlayerInventoryUtil {
   private PlayerInventoryUtil() {
   }

   public static void clickSlot(Slot slot, int button, SlotActionType actionType, boolean sync) {
      MinecraftClient mc = MinecraftClient.getInstance();
      if (mc.player == null || mc.interactionManager == null || slot == null || mc.player.currentScreenHandler == null) {
         return;
      }

      mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, slot.id, button, actionType, mc.player);
   }

   public static void closeScreen(boolean sync) {
      MinecraftClient mc = MinecraftClient.getInstance();
      if (mc.player != null) {
         mc.player.closeHandledScreen();
      }
   }
}
