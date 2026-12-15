# This file is part of Tuner.
# Copyright (C) 2026 Philipp Bobek <philipp.bobek@mailbox.org>
#
# This program is free software: you can redistribute it and/or modify
# it under the terms of the GNU General Public License as published by
# the Free Software Foundation, either version 3 of the License, or
# (at your option) any later version.
#
# Tuner is distributed in the hope that it will be useful,
# but WITHOUT ANY WARRANTY; without even the implied warranty of
# MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
# GNU General Public License for more details.
#
# You should have received a copy of the GNU General Public License
# along with this program.  If not, see <http://www.gnu.org/licenses/>.

{
  description = "Reproducible build environment for Tuner (phone + Wear OS)";

  inputs = {
    nixpkgs.url = "github:NixOS/nixpkgs/nixos-unstable";
    flake-utils.url = "github:numtide/flake-utils";

    # The "stable" branch of android-nixpkgs doesn't carry the Android SDK Platform 37.2
    # package that this project's compileSdk/targetSdk needs yet, so this tracks "beta",
    # which does.
    android-nixpkgs = {
      url = "github:tadfisher/android-nixpkgs/beta";
      inputs.nixpkgs.follows = "nixpkgs";
    };
  };

  outputs =
    {
      self,
      nixpkgs,
      flake-utils,
      android-nixpkgs,
    }:
    flake-utils.lib.eachSystem [ "x86_64-linux" "aarch64-darwin" "x86_64-darwin" ] (
      system:
      let
        pkgs = import nixpkgs { inherit system; };

        androidSdk = android-nixpkgs.sdk.${system} (
          sdkPkgs: with sdkPkgs; [
            cmdline-tools-latest
            platform-tools
            build-tools-37-0-0
            # AGP also resolves this older version for some tasks (e.g. unit tests); since the
            # SDK this derivation produces is read-only, AGP can't auto-install it on demand.
            build-tools-36-0-0
            platforms-android-37-2
          ]
        );
        # The Java 11 toolchain that :app/:core/:wear compile against (see their
        # `java.toolchain.languageVersion`) is provided here too, so Gradle's toolchain
        # resolution never needs to download a JDK over the network.
        jdk11 = pkgs.temurin-bin-11;
        jdk21 = pkgs.temurin-bin-21;
      in
      {
        devShells.default = pkgs.mkShell {
          packages = [
            jdk21
            jdk11
            androidSdk
            pkgs.gradle
          ];

          # ANDROID_HOME / ANDROID_SDK_ROOT are already exported by androidSdk's setup hook.
          JAVA_HOME = jdk21.home;
          JAVA11_HOME = "${jdk11}";

          GRADLE_OPTS =
            # Extends (doesn't replace) Gradle's toolchain auto-detection, so the plain JDK 11
            # toolchain that :app/:core/:wear compile against resolves locally instead of over
            # the network. gradle/gradle-daemon-jvm.properties separately pins an exact
            # vendor-specific JDK for running the Gradle daemon itself, which Gradle still
            # downloads on demand the same way it does in CI.
            "-Dorg.gradle.java.installations.paths=${jdk11.home},${jdk21.home}"
            # AGP normally downloads its own aapt2 from Maven, which — unlike this flake's
            # nix-packaged build-tools — isn't patched to run on NixOS. Point it at the
            # already-working aapt2 from the SDK above instead (see
            # https://wiki.nixos.org/wiki/Android).
            + " -Dorg.gradle.project.android.aapt2FromMavenOverride=${androidSdk}/share/android-sdk/build-tools/37.0.0/aapt2";

          shellHook = ''
            export JAVA_HOME="${jdk21}"
            export JAVA11_HOME="${jdk11}"

            echo "Tuner dev shell: JDK 11 + JDK 21 (Temurin) + Android SDK (platform 37.2, build-tools 37.0.0)"
            echo "Build with the repo's own wrapper, which pins the exact Gradle version: ./gradlew assembleDebug"
          '';
        };
      }
    );
}
