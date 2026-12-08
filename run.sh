#!/bin/bash
# Change PATH_TO_FX to the lib folder of your JavaFX SDK
PATH_TO_FX="$HOME/javafx-sdk-21/lib"

mkdir -p out
javac --module-path "$PATH_TO_FX" --add-modules javafx.controls -d out src/*.java
java --module-path "$PATH_TO_FX" --add-modules javafx.controls -cp out PKMSApp
