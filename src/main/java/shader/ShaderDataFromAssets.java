package shader;

public class ShaderDataFromAssets extends ShaderData {
   private final String name;
   private final byte[] jsonBytes;
   private final byte[] fshBytes;
   private final byte[] vshBytes;

   public ShaderDataFromAssets(String name, byte[] jsonBytes, byte[] fshBytes, byte[] vshBytes) {
      this.name = name;
      this.jsonBytes = jsonBytes != null ? jsonBytes : new byte[0];
      this.fshBytes = fshBytes != null ? fshBytes : new byte[0];
      this.vshBytes = vshBytes != null ? vshBytes : new byte[0];
   }

   @Override
   public String getName() {
      return name;
   }

   @Override
   public byte[] getJsonBytes() {
      return jsonBytes;
   }

   @Override
   public byte[] getFshBytes() {
      return fshBytes;
   }

   @Override
   public byte[] getVshBytes() {
      return vshBytes;
   }
}
