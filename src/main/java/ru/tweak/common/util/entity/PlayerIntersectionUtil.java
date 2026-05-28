package ru.tweak.common.util.entity;

import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;

public final class PlayerIntersectionUtil {
   private PlayerIntersectionUtil() {
   }

   public static boolean nullCheck() {
      MinecraftClient mc = MinecraftClient.getInstance();
      return mc.player == null || mc.world == null;
   }

   public static Stream<Entity> streamEntities() {
      MinecraftClient mc = MinecraftClient.getInstance();
      if (mc.world == null) {
         return Stream.empty();
      }

      return StreamSupport.stream(mc.world.getEntities().spliterator(), false);
   }
}
