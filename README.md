# Barangay Incident Reporting System

A Java application that makes reporting community concerns fast and convenient. Residents can submit reports, complaints, and infrastructure issues online without having to visit the barangay hall, while barangay officials can manage, monitor, and resolve those reports from one organized PostgreSQL database.

---

## Table of Contents

- [About the Project](#about-the-project)
- [Target Audience](#target-audience)
- [Features](#features)
- [Tech Stack](#tech-stack)
- [Prerequisites](#prerequisites)
- [Installation and Setup](#installation-and-setup)
- [Running the Application](#running-the-application)
- [Preview](#preview)
- [Usage](#usage)
- [Troubleshooting](#troubleshooting)

---

## About the Project

Reporting a problem in the community often means going to the barangay hall in person, which takes time and makes it hard to follow up. The **Barangay Incident Reporting System** moves this process online:

- Residents report incidents, complaints, and infrastructure issues from their own device.
- Barangay officials receive every report in one place, verify it, and update its status as it is handled.
- All reports are stored in a **PostgreSQL** database, making them easier to search, track, and resolve.

---

## Target Audience

| User | What they can do |
|------|------------------|
| **Residents** | Easily submit incident reports and complaints, and track the status of their reported issues. |
| **Barangay Officials** | Review, verify, and manage incoming reports, assist residents, and update the status of community issues. |

---

## Features

**For Residents**
- Submit incident reports, complaints, and infrastructure issues
- Track the status of submitted reports (e.g., Pending, In Progress, Resolved)

**For Barangay Officials**
- View and review all incoming reports
- Verify and manage reports
- Update report statuses and assist residents
- Monitor community issues through an organized PostgreSQL database

---

## Tech Stack

| Component | Technology |
|-----------|------------|
| Language | Java (JDK 17 or newer) |
| UI | JavaFX |
| Build tool | Apache Maven |
| Database | PostgreSQL (accessed through the PostgreSQL JDBC driver) |

---

## Prerequisites

Install the following before setting up the project:

| Tool | Purpose | Download |
|------|---------|----------|
| **Java (JDK)** | Required to compile and run the application. JDK 17 or newer is recommended. | [Adoptium](https://adoptium.net/) or [Oracle JDK](https://www.oracle.com/java/technologies/downloads/) |
| **Apache Maven** | Builds the project and manages dependencies. | [maven.apache.org](https://maven.apache.org/download.cgi) |
| **PostgreSQL** | Database that stores all users and reports. | [postgresql.org](https://www.postgresql.org/download/) |
| **Visual Studio Code** | Code editor used to develop and run the project. | [code.visualstudio.com](https://code.visualstudio.com/) |

> **Note:** You do **not** need to install JavaFX or the PostgreSQL JDBC driver separately. Maven downloads both automatically as project dependencies.

**Recommended VS Code extension:** [Extension Pack for Java](https://marketplace.visualstudio.com/items?itemName=vscjava.vscode-java-pack) (language support, debugging, and Maven integration).

**Optional:** [pgAdmin](https://www.pgadmin.org/) (included with the PostgreSQL installer) for managing the database through a graphical interface.

---

## Installation and Setup

### 1. Install Java (JDK)

1. Download and install a JDK (version 17 or newer).
2. Set the `JAVA_HOME` environment variable to the JDK installation folder.
3. Verify the installation:

   ```bash
   java -version
   ```

### 2. Install Maven

1. Download the Maven binary archive and extract it to a folder of your choice.
2. Add Maven's `bin` folder to your system `PATH`.
3. Verify the installation:

   ```bash
   mvn -version
   ```

   The output should show both the Maven version and your Java version.

### 3. Install PostgreSQL

1. Download and run the PostgreSQL installer for your operating system.
2. During installation, set a password for the default `postgres` user and keep the default port (`5432`). Remember this password, as the application needs it to connect.
3. Verify the installation:

   ```bash
   psql --version
   ```

   If `psql` is not recognized, add PostgreSQL's `bin` folder (for example, `C:\Program Files\PostgreSQL\<version>\bin` on Windows) to your system `PATH`.

### 4. Install VS Code

1. Download and install Visual Studio Code.
2. Open VS Code, go to the **Extensions** tab, and install the **Extension Pack for Java**.

### 5. Get the Project

Clone the repository (or download it as a ZIP and extract it):

```bash
git clone https://github.com/<your-username>/barangay-incident-reporting-system.git
cd barangay-incident-reporting-system
```

### 6. Open the Project in VS Code

```bash
code .
```

Wait for VS Code to finish importing the Maven project. You can watch the progress in the bottom status bar.

### 7. Set Up the Database

1. Open a terminal and connect to PostgreSQL as the `postgres` user:

   ```bash
   psql -U postgres
   ```

2. Create the database for the application:

   ```sql
   CREATE DATABASE barangay_db;
   ```

3. Exit `psql`:

   ```sql
   \q
   ```

4. If the project includes a SQL schema file (for example, `schema.sql`), load it into the new database:

   ```bash
   psql -U postgres -d barangay_db -f schema.sql
   ```

   Alternatively, you can create the database and run the script using **pgAdmin**.

### 8. Configure the Database Connection

Update the project's database settings with your PostgreSQL details (host, port, database name, username, and password). A typical connection looks like this:

```
URL:      jdbc:postgresql://localhost:5432/barangay_db
Username: postgres
Password: <your-postgres-password>
```

> **Security tip:** Do not commit your real database password to GitHub. Keep credentials in a local configuration file that is listed in `.gitignore`.

### 9. Install Dependencies

Run this in the project folder (or in VS Code's integrated terminal):

```bash
mvn clean install
```

Maven will download all required dependencies, including JavaFX and the PostgreSQL JDBC driver.

---

## Running the Application

Make sure the PostgreSQL service is running, then from the project's root folder, run:

```bash
mvn javafx:run
```

You can also run the app from VS Code by opening the main class and clicking **Run** above the `main` method.

---

## Preview
<img width="1100" height="724" alt="Screenshot 2026-12-15 213109" src="https://github.com/user-attachments/assets/6dc2aea3-0ca9-45a0-85f9-3cc7baa0a3c1" />
<img width="1090" height="725" alt="Screenshot 2026-12-15 213122" src="https://github.com/user-attachments/assets/cfd5bd44-b25c-4bbb-a7ac-3742ce781108" />
<img width="1097" height="725" alt="Screenshot 2026-12-15 213135" src="https://github.com/user-attachments/assets/fc3372f9-e9be-4fa5-b25a-817127f1d063" />


---

## Usage

### Residents
1. Open the application and log in or register.
2. Choose to submit a new report, complaint, or infrastructure issue.
3. Fill in the details and submit.
4. Check the status of your report anytime from your reports list.

### Barangay Officials
1. Log in with an official account.
2. Review the list of incoming reports.
3. Verify each report and update its status as it is being handled.
4. Assist residents and resolve issues, keeping records organized in the PostgreSQL database.

---

## Troubleshooting

| Problem | Possible fix |
|---------|--------------|
| `'mvn' is not recognized as a command` | Maven's `bin` folder is not in your `PATH`. Add it and restart your terminal. |
| `'java' is not recognized as a command` | Install a JDK and set `JAVA_HOME` and `PATH`. |
| `'psql' is not recognized as a command` | PostgreSQL's `bin` folder is not in your `PATH`. Add it and restart your terminal. |
| Maven build fails with a Java version error | Make sure your JDK version matches the one in `pom.xml` (check `java -version`). |
| VS Code does not detect the project | Open the folder that contains `pom.xml` and run **Java: Clean Java Language Server Workspace** from the Command Palette. |
| `Connection refused` or `Connection to localhost:5432 refused` | PostgreSQL is not running. Start the PostgreSQL service and check that the host and port in your configuration are correct. |
| `password authentication failed for user "postgres"` | The username or password in your configuration does not match your PostgreSQL account. Update the credentials. |
| `database "barangay_db" does not exist` | Create the database first (see [Set Up the Database](#7-set-up-the-database)) or fix the database name in your connection URL. |
| `No suitable driver found for jdbc:postgresql` | The PostgreSQL JDBC driver is missing. Make sure it is listed in `pom.xml` and run `mvn clean install` again. |
