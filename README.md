# Library Management System

## Project Overview

This project is a desktop application for managing a library's catalogue, members, loans, and reservations. It combines a Java backend with a browser-style interface displayed in JavaFX.

## Features

- Add, search, and remove books, including textbooks, journals, and course reserves.
- Register members and set their borrowing limits.
- Check books out to members and record returns.
- Place and cancel holds on books that are currently on loan.
- Add library seats and reserve them for a selected time period.
- View an overview of the catalogue, members, active loans, and reservations.

## Team Members

| Team member | Main role | Assisting role |
| --- | --- | --- |
| Jathniel Olamide Alade | GUI | Core Logic |
| Filbert Don Jethro Reimmer | File handling | Testing and Documents |
| Carol Quashigah | Testing and Documents | File handling |
| Adwoa Gyamfua Okyere | Core Logic | GUI |

## Run the Application

### Requirements

- Java Development Kit (JDK) 25 or newer
- Apache Maven
- An internet connection for Maven to download the project dependencies on the first build

### macOS setup

If you use Homebrew, install a JDK and Maven with:

```bash
brew install --cask temurin@25
brew install maven
```

If you already have Java 25 or Maven installed, skip the corresponding install command. Homebrew is optional; you can install a JDK and Maven using another method.

### Windows setup

1. Install a JDK 25 or newer from [Eclipse Temurin](https://adoptium.net/temurin/releases/?version=25). Choose the JDK package for Windows and follow its installer.
2. Install Maven using [Apache Maven's installation guide](https://maven.apache.org/install.html). The guide includes Windows options such as Chocolatey and Scoop.
3. Open a new terminal (PowerShell or Command Prompt) so it picks up the installations.

### Linux setup

1. Install a JDK 25 or newer from [Eclipse Temurin](https://adoptium.net/temurin/releases/?version=25). Choose the JDK package for your Linux distribution and follow the installation instructions.
2. Install Maven using [Apache Maven's installation guide](https://maven.apache.org/install.html). It includes package-manager examples for common Linux distributions.
3. Open a new terminal so it picks up the installations.

On Windows and Linux, Maven can also be installed manually by downloading its archive and adding its `bin` folder to `PATH`; see the Apache guide for details.

Check that Java and Maven are available:

```bash
java -version
mvn -version
```

### Start the application

Open a terminal in the project folder (the folder containing `pom.xml`) and run:

```bash
mvn clean javafx:run
```

Maven downloads the JavaFX Web dependency from `pom.xml`; you do not need to install JavaFX separately. The first run may take longer while Maven downloads dependencies.
