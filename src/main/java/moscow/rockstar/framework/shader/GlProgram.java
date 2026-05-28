package moscow.rockstar.framework.shader;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import moscow.rockstar.mixin.accessors.ShaderProgramAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Defines;
import net.minecraft.client.gl.GlUniform;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.ShaderProgramKey;
import net.minecraft.client.gl.ShaderLoader.LoadException;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GlProgram {
   private static final Logger LOGGER = LoggerFactory.getLogger("XicensShaders");
   private static final List<GlProgram> PROGRAMS = new ArrayList<>();
   private static final List<Runnable> REGISTERED_PROGRAMS = new ArrayList<>();
   protected ShaderProgram backingProgram;
   protected ShaderProgramKey programKey;
   private boolean ready;

   public GlProgram(Identifier id, VertexFormat vertexFormat) {
      this.programKey = new ShaderProgramKey(id.withPrefixedPath("core/"), vertexFormat, Defines.EMPTY);
      PROGRAMS.add(this);
      REGISTERED_PROGRAMS.add(this::ensureReady);
   }

   public net.minecraft.client.render.RenderPhase.ShaderProgram renderPhaseProgram() {
      return new net.minecraft.client.render.RenderPhase.ShaderProgram(this.programKey);
   }

   public ShaderProgram use() {
      this.ensureReady();
      return RenderSystem.setShader(this.programKey);
   }

   protected void setup() {
   }

   public GlUniform findUniform(String name) {
      if (this.backingProgram == null) {
         this.ensureReady();
      }

      if (this.backingProgram == null) {
         return null;
      }

      return ((ShaderProgramAccessor)this.backingProgram).getUniformsByName().get(name);
   }

   public boolean isReady() {
      return this.ensureReady();
   }

   protected boolean ensureReady() {
      if (this.ready && this.backingProgram != null) {
         return true;
      }

      try {
         this.backingProgram = MinecraftClient.getInstance().getShaderLoader().getProgramToLoad(this.programKey);
         this.setup();
         this.ready = true;
         return true;
      } catch (LoadException | RuntimeException exception) {
         this.ready = false;
         LOGGER.warn("Shader {} is not ready yet", this.programKey, exception);
         return false;
      }
   }

   @Internal
   public static void loadAndSetupPrograms() {
      REGISTERED_PROGRAMS.forEach(Runnable::run);
   }

   public void invalidate() {
      this.ready = false;
      this.backingProgram = null;
   }

   public static void invalidateAll() {
      PROGRAMS.forEach(GlProgram::invalidate);
   }
}
