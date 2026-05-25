Versioned decompilation and media archiver for Project Zomboid.

Given a path to a directory containing `projectzomboid.jar`, extracts the game version from the 
game's bytecode and creates a directory for each game version containing the jar file, it's 
decompilation, and any related lua/json/scripts in it's sibling `media` directory.

This utility is meant for use with `diff` or an equivalent to monitor changes between game versions
that might affect the functionality of a mod.

I recommend [WinMerge](https://winmerge.org/?lang=en) for Windows users.

# Usage

It is recommended to set a `ZOMBOID_HOME` environment variable if you intend to use this tool 
regularly. `ZOMBOID_HOME` should point to your Project Zomboid installation directory.

```
Usage: zversion [-fhV] [-b=CLASSES] [--logs=PATH] [[-i=PATH] [-o=PATH]] [[-I=PKG
                [,PKG...]]... [-E=PKG[,PKG...]]...]
  -f, --force                decompile all selected packages, overwriting
                               existing outputs
  -b, --batch-size=CLASSES   target number of classes to decompile at a time,
                               or 0 to disable batching
      --logs=PATH
  -h, --help                 Show this help message and exit.
  -V, --version              Print version information and exit.
Paths:
  -i, --input=PATH           specify either an installation directory or the
                               path to a specific projectzomboid.jar file
                             defaults to ZOMBOID_HOME if set
  -o, --output=PATH          zversion repository cache path (defaults to ~/.
                               zversion)
Filters:
  -I, --include=PKG[,PKG...] included packages
                             /org/example/* -> org.example
                             /org/example/** -> org.example and descendants
  -E, --exclude=PKG[,PKG...] excluded packages (see --include)
```

# Implementation Details

If you're interesting in contributing or you just want to know how this tool works, the following are some interesting pieces of the codebase that you might want to check out.

* [`net.eonz.zversion.app.Main`](./zversion-app/src/main/java/net/eonz/zversion/app/Main.java) is the CLI entry point.
* [`net.eonz.zversion.app.MainCommandImpl`](./zversion-app/src/main/java/net/eonz/zversion/app/MainCommandImpl.java) is the picocli command parser.
* [`net.eonz.zversion.app.cdi.*`](./zversion-app/src/main/java/net/eonz/zversion/app/cdi) defines the dependency injection logic that wires the CLI together.
* [`net.eonz.zversion.GameVersionParser`](./zversion-core/src/main/java/net/eonz/zversion/GameVersionParser.java) uses
the Java Class-File API to extract the version information from the game's zombie.Core class.
* [`net.eonz.zversion.actions.*`](./zversion-core/src/main/java/net/eonz/zversion/actions) contains the actual runtime logic.
