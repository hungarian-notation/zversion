module net.eonz.zversion.app {
  requires java.management;
  requires net.eonz.zversion.core;
  requires net.eonz.functional.either;
  requires jakarta.inject;
  requires info.picocli;
  requires com.google.guice;
  requires ch.qos.logback.classic;
  requires ch.qos.logback.core;
  requires org.slf4j;

  opens net.eonz.zversion.app;
  opens net.eonz.zversion.app.cdi;
  opens net.eonz.zversion.app.decompiler;

  uses net.eonz.zversion.Plugin;
}
