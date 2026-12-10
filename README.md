# MiniJava to 8086 Assembly Transpiler

A single-pass Java-to-8086 assembly transpiler and Windows launcher pipeline that translates a constrained subset of Java programs into Intel 8086 assembly (`.asm`) ready for inspection, assembly, and emulation in **EMU8086**.

---

## Table of Contents

1. [Project Overview](#project-overview)
2. [Repository Structure](#repository-structure)
3. [Step-by-Step Guide: How to Run](#step-by-step-guide-how-to-run)
4. [How the Transpiler Works](#how-the-transpiler-works)
5. [Basic User Manual & Java Input Guidelines](#basic-user-manual--java-input-guidelines)
6. [Detailed Documentation (`Tutorials & Details/`)](#detailed-documentation-tutorials--details)
7. [Troubleshooting & Tips](#troubleshooting--tips)

---

## Project Overview

**MiniJava to 8086 Assembly Transpiler** converts restricted MiniJava source code into 8086 assembly code without requiring a full heavyweight compiler toolchain on the target machine. Instead of lowering Java through bytecode or an external IR, the transpiler parses Java source directly in a single pass and emits structured `.asm` output into `asm_output/`, optionally launching **EMU8086** and triggering emulation automatically.

### What This Project Helps You Do
- **Write simplified Java logic** and transpile it into 8086 assembly instructions.
- **Test and inspect generated assembly** using the provided sample inputs and expected outputs.
- **Automate the edit → transpile → open in EMU8086 → emulate loop** using `compile_to_8086.bat`.
- **Learn both the high-level workflow and internal mechanics** through structured guides in `Tutorials & Details/`.

---

## Repository Structure

Inside the root project directory, the files and folders are organized as follows:

- `MiniJavaTo8086.java` — The core 54-method single-pass Java-to-8086 assembly transpiler.
- `JavaTo8086Runner.java` — Entry-point runner invoked by the batch script to read a `.java` input file, run the transpiler, and write the resulting `.asm` file.
- `compile_to_8086.bat` — Windows batch script that locates/compiles the Java classes, runs the transpiler, manages the saved EMU8086 path, opens the generated `.asm` file in EMU8086, and triggers emulation.
- `asm_output/` — Destination folder where generated `.asm` files are written (`<InputFileName>.asm`).
- `Sample inputs/` — Sample `.java` programs you can use to test transpilation.
- `expected outputs/` — Reference outputs to compare against your generated results.
- `Tutorials & Details/` — In-depth `.docx` guides covering implementation details, functions, step-by-step learning, Java coding rules, and string building.

---

## Step-by-Step Guide: How to Run

Previously, users had details on how to write input Java programs, while the end-to-end execution workflow wasn't laid out in one place. Follow the steps below to run a `.java` program from start to finish, including first-time EMU8086 setup and `.cfg` path handling.

### Prerequisites
1. **Java Runtime / JDK:** `java` (and ideally `javac`) installed on your Windows PC. The batch script checks `PATH` first and also scans common installation directories (`Program Files`, `Eclipse Adoptium`, `Microsoft`, `Zulu`, `Program Files (x86)`). If `javac` is not in `PATH` and precompiled `.class` files are present, it can fall back to existing `.class` files.
2. **EMU8086:** Installed on your Windows PC (`emu8086.exe`).
3. **Project files intact:** Keep `compile_to_8086.bat`, `JavaTo8086Runner.java`, and `MiniJavaTo8086.java` in the same folder.

### Method A: Drag and Drop a `.java` File (Fastest)
1. Locate your target `.java` file (for example, one from `Sample inputs/` or your own test file).
2. Drag and drop the `.java` file directly onto `compile_to_8086.bat`.
3. Wait while the console window:
   - Ensures `asm_output\` exists.
   - Compiles `MiniJavaTo8086.java` and `JavaTo8086Runner.java` (or uses existing `.class` files if `javac` is unavailable).
   - Runs `JavaTo8086Runner` to generate `asm_output\<YourFileName>.asm`.
4. **EMU8086 lookup & setup:**
   - If `emu8086_path.cfg` already exists and points to a valid `emu8086.exe`, the script uses it automatically.
   - Otherwise, it checks default EMU8086 paths (`C:\emu8086\emu8086.exe`, `C:\Program Files (x86)\emu8086\emu8086.exe`, `C:\Program Files\emu8086\emu8086.exe`).
   - If `emu8086.exe` is still not found—or if `emu8086_path.cfg` points to a wrong/missing location—the script prompts you to enter the EMU8086 folder path (or path to `emu8086.exe`) and keeps asking again until a valid `emu8086.exe` is found. Once valid, it saves the folder path to `emu8086_path.cfg` so you do not have to enter it every time.
5. Once `emu8086.exe` is resolved, the script opens `asm_output\<YourFileName>.asm` in EMU8086 and triggers emulation automatically.

### Method B: Double-Click `compile_to_8086.bat` and Enter the Path
1. Double-click `compile_to_8086.bat` in File Explorer.
2. When prompted with `Enter path to .java file:`, type or paste the path to your `.java` file (with or without quotes) and press **Enter** (for example, `C:\Projects\MiniJavaTo8086\Sample inputs\Example.java`). If the file path does not exist, it notifies you and prompts again.
3. Wait while `asm_output\` is prepared, the Java classes are compiled/checked, and `asm_output\<YourFileName>.asm` is generated.
4. **EMU8086 lookup & setup:**
   - The script checks `emu8086_path.cfg` first, then standard default installation folders.
   - If `emu8086.exe` is not found or `emu8086_path.cfg` contains an invalid/moved path, it prints a message and prompts you for the EMU8086 location again until a valid path is entered, then saves that path to `emu8086_path.cfg` for future runs.
5. The generated `.asm` file opens in EMU8086 and emulation is triggered automatically.

### Method C: Run from Command Prompt (`cmd.exe`)
Method C runs `compile_to_8086.bat` directly inside an open Command Prompt window instead of double-clicking or dragging and dropping. This keeps the console window open on screen so you can inspect compilation, transpilation, path prompts, or error messages clearly.

1. Open **Command Prompt** (`cmd.exe`) and navigate to your project folder:
   ```bat
   cd /d "C:\Projects\MiniJavaTo8086"