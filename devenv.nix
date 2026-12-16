{ pkgs, lib, ... }:

{
  languages.java = {
    enable = true;
    jdk.package = pkgs.jdk25;
  };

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
