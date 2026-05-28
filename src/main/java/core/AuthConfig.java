package core;

import a.Loader;
import java.io.IOException;
import java.lang.invoke.CallSite;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles.Lookup;

public class AuthConfig {
   private static String host = "127.0.0.1";
   private static int port = 0;
   private static String pcName = "";
   private static String hwid = "";
   private static String ip = "";
   private static String mcName = "";
   private static String cachedHWID = null;
   private static String[] RKn3HBiXtxGyriV0 = new String[15];

   public static void a() throws IOException {
      Loader.init(AuthConfig.class);
   }

   private static String b() { return ""; }
   private static String c() { return ""; }
   private static String d() throws Exception { return ""; }
   private static String e() { return ""; }

   public static String getHost() { return host; }
   public static int getPort() { return port; }
   public static String h() { return ""; }
   public static String i() { return ""; }
   public static String j() { return ""; }
   public static String k() { return ""; }

   static {
      Loader.init(AuthConfig.class);
   }

   private static CallSite l(Lookup lookup, String s, MethodType methodtype, String s1) { return null; }
   private static String m(char[] achar, long i, int j) { return ""; }
   public static void guard() {}
}
