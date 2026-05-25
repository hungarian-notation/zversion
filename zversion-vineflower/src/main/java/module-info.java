module net.eonz.zversion.vineflower {
  requires net.eonz.zversion.core;
  requires org.jetbrains.java.decompiler;

  provides net.eonz.zversion.Plugin with
      net.eonz.zversion.vineflower.VineflowerPlugin;

  uses org.jetbrains.java.decompiler.api.plugin.Plugin;
}
