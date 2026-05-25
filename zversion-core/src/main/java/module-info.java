@SuppressWarnings({"requires-transitive-automatic"}) //
module net.eonz.zversion.core {
  requires java.base;
  requires java.desktop;
  requires transitive org.semver4j;
  requires transitive net.eonz.functional.either;
  requires transitive jakarta.inject;

  exports net.eonz.zversion;
  exports net.eonz.zversion.io;
  exports net.eonz.zversion.actions;
  exports net.eonz.zversion.copy;
  exports net.eonz.zversion.decompiler;
  exports net.eonz.zversion.decompiler.util;
  exports net.eonz.zversion.layout;

  uses net.eonz.zversion.Plugin;
}
