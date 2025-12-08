# Lost in Vegas 2: Electric Boogaloo

A JavaFX project featuring a two-player Blackjack game and a two-player Card Matching game.  
Runs through a main menu with simple button navigation.

Built with **Java 21**, **JavaFX**, and **Maven**.

---

## Requirements (when running from source)

| Software | Version | Purpose |
|---------|---------|---------|
| JDK | 21 | Required to compile and run Java |
| Maven | *optional* | Used to download JavaFX runtime and build the project |
| IntelliJ IDEA | *recommended* | Maven is included automatically |

> If running in IntelliJ, a separate Maven installation is not required.

---

## Option A — Run Using Maven (Recommended)

### IntelliJ Instructions
1. Install JDK 21
2. Open the project folder (where `pom.xml` is located)
3. IntelliJ will automatically import the Maven project
4. Run via: **Run → Run ‘Main.main()’**  
   (or right-click `Main.java` → **Run**)

### Command Line Instructions (if Maven installed)
From the project root:

```bash
mvn clean javafx:run
```

## Option B - Run Packaged Runtime
 A pre-packaged java executable file has been prepared.
 To run: open `target/image/bin` and run `LIV2EB.bat`
