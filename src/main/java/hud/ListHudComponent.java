package hud;

import org.joml.Matrix4f;

public abstract class ListHudComponent<T extends ListEntry<?>> extends HudComponent {
   protected final ListEntryManager<T> entryManager;
   protected final float rowHeight;
   protected final float minContentHeight;

   public ListHudComponent(float x, float y, String displayName, String configKey, float rowHeight, float minContentHeight) {
      super(x, y, displayName, configKey, true);
      this.rowHeight = rowHeight;
      this.minContentHeight = minContentHeight;
      this.entryManager = new ListEntryManager<>(rowHeight, 5.0F);
   }

   @Override
   protected float calculateContentHeight() {
      if (this.hidden) {
         this.b();
      } else {
         this.a();
      }
      this.entryManager.c();
      return Math.max(this.minContentHeight, this.entryManager.d(this.minContentHeight, 0.0F));
   }

   protected abstract void a();

   protected void b() {
      this.a();
   }

   @Override
   protected void renderContent(Matrix4f matrix4f, float contentX, float contentY, float alpha) {
      float y = contentY;
      boolean drewAny = false;
      for (T entry : this.entryManager.e()) {
         if (entry == null || entry.d().g() <= 0.001F) {
            continue;
         }
         this.d(matrix4f, this.x, y, entry, this.rowHeight, alpha);
         y += this.rowHeight + 5.0F;
         drewAny = true;
      }
      if (!drewAny) {
         this.drawTextWithFallback(matrix4f, this.Cj, "No active entries", contentX, contentY + 2.0F, 8.5F, KY, alpha);
      }
   }

   protected abstract void d(Matrix4f matrix4f, float x, float y, T entry, float rowHeight, float alpha);
}
