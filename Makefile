# Nangor Blast - wrapper di atas Gradle wrapper.
# Pemakaian: make [build|run|gui|test|jar|clean]

ifeq ($(OS),Windows_NT)
    GRADLEW := gradlew.bat
else
    GRADLEW := ./gradlew
endif

JAR := build/libs/nangor-blast-0.1.0-all.jar

.PHONY: all build run gui test jar clean

all: build

build:
	$(GRADLEW) build

jar:
	$(GRADLEW) fatJar

# Dijalankan dari fat jar agar Lanterna mendapat terminal asli.
run: jar
	java -jar $(JAR)

# versi GUI (Swing), pake jar yang sama
gui: jar
	java -cp $(JAR) com.nangorblast.GuiMain

test:
	$(GRADLEW) test

clean:
	$(GRADLEW) clean
