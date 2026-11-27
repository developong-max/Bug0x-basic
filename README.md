# Bug0x

Bug0x is a desktop application that checks your code, explains each error in plain language, and fixes common mistakes. It works without the internet and your code never leaves your computer. It is built for learners and for anyone who wants quick, clear feedback on their code.

Bug0x currently supports **Java**. Python, VB.NET and C# are planned and shown as "Coming soon" in the app.

Copyright 2026 Developong Services (Enoch Opong), Accra, Ghana. Licensed under the Apache License 2.0.

## What Bug0x Basic does

| Feature | What it does |
|---|---|
| Check (F5) | Compiles your code with the compiler built into the JDK and lists every error with its line number |
| Plain-language messages | Rewrites common compiler errors in simple words |
| Quick fix | Repairs common mistakes with built-in rules: missing semicolons and brackets, missing closing braces, missing imports, wrong capital letters, and variables used before they have a value |
| Open and Save | Works with `.java` files |

Nothing in your editor changes until you press **Apply this fix**.

## Requirements

- Windows 10 or 11 (64-bit).
- To run the built app: nothing else. Java is bundled.
- To build it yourself: a JDK, version 17 or newer (for example from adoptium.net).

## Option A: Install the ready-made app

1. Open the **Releases** page of this repository and download `Bug0x-Basic-windows.zip`.
2. Right-click the zip file, choose **Extract All**, and open the extracted folder.
3. Double-click `Bug0x-Basic.exe`. If Windows SmartScreen appears, choose **More info**, then **Run anyway**. This message appears because the app is not yet code-signed.

## Option B: Build the app yourself

1. Install a JDK 17 or newer. Choose the Windows `.msi` installer and, on the Custom Setup screen, enable **Add to PATH** and **Set JAVA_HOME variable**.
2. Open a new Command Prompt and confirm that `javac -version` and `jpackage --version` both print a version number.
3. Download this repository (green **Code** button, then **Download ZIP**) and extract it.
4. Open Command Prompt in the extracted folder and run `build-app.bat basic`. When it says "Done", open `dist\Bug0x-Basic\Bug0x-Basic.exe`.
5. For an installer with Start menu and desktop shortcuts, install WiX Toolset 3 and run `build-installer.bat basic`.

To run without building, run `run-Bug0x.bat basic` (or `java src/Bug0xBasic.java`).

## Using Bug0x

1. Choose a language on the first screen.
2. Type, paste, or **Open** your code. Press **Check (F5)**.
3. Click a problem in the list to jump to its line and read the explanation.
4. Press **Quick fix** for rule-based repairs.
5. Review the **Proposed fix** tab. It shows whether the fix compiles and which lines changed. Press **Apply this fix** to accept it.

## Limits to be aware of

- The compiler stops at the first kind of error it meets, so press Check again after each fix.
- Check finds compile errors only. It does not find logic mistakes.
- A fix can compile and still be wrong, so always review it.
- Bug0x works on one file at a time.

## Troubleshooting

| Message | Meaning and fix |
|---|---|
| `'javac' is not recognized` | The JDK is not installed or not on PATH. Install a JDK and open a new Command Prompt |
| `'build-app.bat' is not recognized` | Command Prompt is open in the wrong folder. Open it inside the Bug0x folder |
| `.java` file opens in another program | Open `Bug0x-Basic.exe` (or `run-Bug0x.bat`), not the source file |

## Publishing a release (for maintainers)

1. Push this repository to GitHub.
2. Run `git tag v1.0.0` and `git push origin v1.0.0`.
3. The workflow in `.github/workflows/release.yml` builds the app on GitHub and attaches `Bug0x-Basic-windows.zip` to a new Release.

## License and legal notices

- Licensed under the **Apache License, Version 2.0**. See `LICENSE`. Required notices are in `NOTICE`.
- Copyright 2026 Developong Services (Enoch Opong), Accra, Ghana. All rights not expressly granted by the license are reserved.
- The names "Bug0x" and "Developong Services" are not licensed for use as trademarks, except to describe the origin of the work.
- **No warranty.** Bug0x is provided "as is". The author is not liable for any loss or damage arising from its use, including from changes proposed by the quick fix rules. Always keep a backup of your code.
- Third-party components are under their own licenses. See `THIRD_PARTY.md`.

## About the author

Bug0x is developed by Enoch Opong, trading as Developong Services, a student at Wisconsin International School, Accra, Ghana.

Questions, bug reports and suggestions are welcome through the **Issues** tab of this repository.
