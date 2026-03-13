#!/bin/bash
cd LibTestGame/src/
javac -d ../../out/production/TestGame/ \
	-cp ".:../../out/production/GameLib/" \
	game/main/Main.java
