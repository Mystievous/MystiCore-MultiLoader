{ pkgs, lib, ... }:

{
  languages.java = {
    enable = true;
    jdk.package = pkgs.jdk25;
  };

  # ModDevGradle runs its NeoFormRuntime tool on a Java 21 toolchain (hardcoded in
  # NeoFormRuntimeTask), separate from the project's Java 25. Gradle can't download
  # one that runs on NixOS, so expose the nix JDK 21; ~/.gradle/gradle.properties
  # points toolchain detection at it via org.gradle.java.installations.fromEnv.
  env.JDK21_HOME = "${pkgs.jdk21}/lib/openjdk";

  # Libraries needed for GLFW/OpenGL (Minecraft client)
  env.LD_LIBRARY_PATH = lib.makeLibraryPath (
    with pkgs;
    [
      # OpenGL/Vulkan
      libGL
      libglvnd
      vulkan-loader

      # GLFW and X11
      glfw
      xorg.libX11
      xorg.libXcursor
      xorg.libXrandr
      xorg.libXi
      xorg.libXxf86vm
      xorg.libXext
      xorg.libXrender
      xorg.libXinerama

      # Audio (Minecraft uses OpenAL)
      openal
      libpulseaudio
      alsa-lib
      flite

      # Other dependencies
      udev
      libusb1
    ]
  );

  packages = with pkgs; [
    # Gradle is handled by the wrapper, but useful to have
    gradle
  ];
}
