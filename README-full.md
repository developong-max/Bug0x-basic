# Bug0x

Bug0x is a desktop application that checks your code, explains each error in plain language, and proposes corrections. It works without the internet. It is built for learners and for anyone who wants quick, clear feedback on their code.

Bug0x comes in two editions: **Basic** (no AI) and **Premium** (adds a local AI model). Bug0x currently supports **Java**. Python, VB.NET and C# are planned and shown as "Coming soon" in the app.

Copyright 2026 Developong Services (Enoch Opong), Accra, Ghana. Licensed under the Apache License 2.0.

## Basic and Premium

| | Basic | Premium |
|---|:---:|:---:|
| Check (F5) with the JDK compiler | Yes | Yes |
| Plain-language error messages | Yes | Yes |
| Quick fix (built-in rules) | Yes | Yes |
| Open and Save `.java` files | Yes | Yes |
| AI fix (local AI model) | No | Yes |
| Explain (local AI model) | No | Yes |
| One-click AI setup | No | Yes |
| Offline all-in-one installer with AI | No | Yes |
| Source file | `src/Bug0xBasic.java` | `src/Bug0xPremium.java` |

Basic contains no AI code at all and never contacts the network.

## What Bug0x does (Premium shows everything)

| Feature | What it does | Needs internet | Needs AI |
|---|---|---|---|
| Check (F5) | Compiles your code with the compiler built into the JDK and lists every error with its line number | No | No |
| Plain-language messages | Rewrites common compiler errors in simple words | No | No |
| Quick fix | Repairs common mistakes with built-in rules: missing semicolons and brackets, missing closing braces, missing imports, wrong capital letters, and variables used before they have a value | No | No |
| AI fix (Premium) | Asks a local AI model to correct the file, recompiles the answer, and shows it for your approval | No, after setup | Yes |
| Explain (Premium) | Gives a beginner-friendly explanation of the errors, or a logic review if the code compiles | No, after setup | Yes |
| Open and Save | Works with `.java` files | No | No |

Nothing in your editor changes until you press **Apply this fix**. Your code never leaves your computer.

## Requirements

- Windows 10 or 11 (64-bit).
- To run from the built app: nothing else. Java is bundled.
- Basic needs no extra RAM or disk space. Premium AI features are optional and need the resources below.
- To build the app yourself: a JDK, version 17 or newer (for example from adoptium.net).
- For Premium AI features: about 4 GB of free RAM or more, and about 2 GB of disk space for the model.

## Option A: Install the ready-made app

1. Open the **Releases** page of this repository and download `Bug0x-Basic-windows.zip` or `Bug0x-Premium-windows.zip`.
2. Right-click the zip file, choose **Extract All**, and open the extracted folder.
3. Double-click `Bug0x-Basic.exe` or `Bug0x-Premium.exe`. If Windows SmartScreen appears, choose **More info**, then **Run anyway**. This message appears because the app is not yet code-signed.

## Option B: Build the app yourself

1. Install a JDK 17 or newer. Choose the Windows `.msi` installer and, on the Custom Setup screen, enable **Add to PATH** and **Set JAVA_HOME variable**.
2. Open a new Command Prompt and confirm that `javac -version` and `jpackage --version` both print a version number.
3. Download this repository (green **Code** button, then **Download ZIP**) and extract it.
4. Open Command Prompt in the project folder and run `build-app.bat basic` or `build-app.bat premium`. When it says "Done", open `dist\Bug0x-Basic\Bug0x-Basic.exe` or `dist\Bug0x-Premium\Bug0x-Premium.exe`.
5. For an installer with Start menu and desktop shortcuts, install WiX Toolset 3 and run `build-installer.bat basic` or `build-installer.bat premium`.

To run without building, run `run-Bug0x.bat basic` or `run-Bug0x.bat premium` (or `java src/Bug0xPremium.java`).

## Setting up the AI (Premium only, optional)

Check and Quick fix work without any of this. Basic has no AI features. Choose one of the three ways below.

### Way 1: One-click setup inside Bug0x (needs internet once)

1. Open Bug0x Premium and choose **Java**.
2. Choose a model for your computer in the **Model** box: `qwen2.5-coder:1.5b` for 4 to 8 GB of RAM, or `qwen2.5-coder:7b` for 16 GB or more.
3. Click **Set up AI**. Bug0x downloads and installs Ollama, then downloads the model. Watch the progress in the bar at the bottom of the window.
4. When the bottom right shows **AI: ready**, AI fix and Explain are available. They then work with the internet off.

### Way 2: Manual setup

1. Download Ollama from ollama.com and run the installer.
2. Open Command Prompt and run `ollama pull qwen2.5-coder:1.5b`.
3. Open Bug0x Premium. The bottom right should show **AI: ready**.

### Way 3: Fully offline, all-in-one installer

Build one Premium installer that contains the app, Ollama and a model, so that the target computer needs no internet.

1. Run `build-app.bat premium`.
2. Install Inno Setup 6 from jrsoftware.org.
3. Create the folder `installer\payload` and copy `OllamaSetup.exe` into it.
4. On a computer with internet, run `ollama pull qwen2.5-coder:1.5b`. Copy the folder `C:\Users\<your name>\.ollama\models` into `installer\payload\models`. Keep only the models you want to ship.
5. Open `installer\Bug0x-Premium-offline.iss` in Inno Setup and choose **Build**, then **Compile**. The installer `Bug0x-Premium-Setup-Offline.exe` appears in `installer-output`.

This installer is large because it includes the model. See `THIRD_PARTY.md` before you redistribute Ollama or a model.

## Using Bug0x

1. Choose a language on the first screen.
2. Type, paste, or **Open** your code. Press **Check (F5)**.
3. Click a problem in the list to jump to its line and read the explanation.
4. Press **Quick fix** for rule-based repairs, or (Premium) **AI fix** for a model-generated correction.
5. Review the **Proposed fix** tab. It shows whether the fix compiles and which lines changed. Press **Apply this fix** to accept it.

## Limits to be aware of

- The compiler stops at the first kind of error it meets, so press Check again after each fix.
- Check finds compile errors only. It does not find logic mistakes unless you use Explain.
- AI fixes are suggestions. A fix can compile and still be wrong, so always review it.
- Bug0x works on one file at a time.

## Troubleshooting

| Message | Meaning and fix |
|---|---|
| `'javac' is not recognized` | The JDK is not installed or not on PATH. Install a JDK and open a new Command Prompt |
| `.java` file opens in another program | Open `Bug0x-Basic.exe` or `Bug0x-Premium.exe` (or `run-Bug0x.bat`), not the source file |
| AI: offline | Ollama is not running. Start it from the Start menu, then reopen Bug0x |
| AI: Ollama is running, model not installed | The Model box does not match `ollama list`. Correct the name |
| AI is very slow or fails | The model is too large for your RAM. Use a smaller model |

## Publishing a release (for maintainers)

1. Push this repository to GitHub.
2. On your computer run `git tag v1.0.0` and `git push origin v1.0.0`.
3. The workflow in `.github/workflows/release.yml` builds the app on GitHub and attaches `Bug0x-Basic-windows.zip` and `Bug0x-Premium-windows.zip` to a new Release.

## License and legal notices

- Licensed under the **Apache License, Version 2.0**. See `LICENSE`. Required notices are in `NOTICE`.
- Copyright 2026 Developong Services (Enoch Opong), Accra, Ghana. All rights not expressly granted by the license are reserved.
- The names "Bug0x" and "Developong Services" are not licensed for use as trademarks, except to describe the origin of the work.
- **No warranty.** Bug0x is provided "as is". The author is not liable for any loss or damage arising from its use, including from changes proposed by the quick fix rules or by an AI model. Always keep a backup of your code.
- Third-party components and models are under their own licenses. See `THIRD_PARTY.md`.

## Project layout

```
src/Bug0xBasic.java        Basic edition (no AI)
src/Bug0xPremium.java      Premium edition (adds local AI)
build-app.bat              Builds a Windows app: build-app.bat basic | premium
build-installer.bat        Builds an .exe installer (needs WiX 3)
run-Bug0x.bat              Runs from source without building
installer/                 Inno Setup script for the offline Premium installer
.github/workflows/         CI check and automatic release builds
```

The two editions are separate single-file programs. If you fix a bug in the shared parts (checking, quick fix, file handling), make the same change in both files.

## About the author

Bug0x is developed by Enoch Opong, trading as Developong Services, a student at Wisconsin International School, Accra, Ghana.

Questions, bug reports and suggestions are welcome through the **Issues** tab of this repository.
