# DW3 Recompiled: PS2 to PC Save Converter
A tool that converts PS2 Dynasty Warriors 3: Xtreme Legends save files to work with [Dynasty Warriors 3: XBE Recomp by XthemastaX](https://github.com/XthemastaX/DW3-XBE-Recomp).

> [!NOTE]
> As of right now, only the USA version of Dynasty Warriors 3: Xtreme Legends is supported by this tool. Support
> for the base game and other regions is planned.

## What You'll Need
- **Java** is required to run this program. You can download it [here](https://www.java.com/en/download/manual.jsp).
- **A Dynasty Warriors 3/Xtreme Legends save** in the form of an EMS `.psu` file. If it's in a different format,
- you can use an external tool like [mymc](http://www.csclub.uwaterloo.ca:11068/mymc/) to convert it.
- **A Dynasty Warriors 3: Recompiled save** in the form of `DW3X.DAT` which can be found in
- `DW3_PC_Port\hdd\E\UDATA\4b4f0003\E127F5D9887D`.
- **`xl_items.bin`** from the root folder of the recomp (if using an Xtreme Legends save file).

> [!NOTE]
> This tool works by converting and transferring data between save files. Please use clean `DW3X.DAT` and `xl_items.bin`
> files (to make these, delete or make a backup of your original save files, open the game, and go to Options > Save/Load >
> Save).

## Usage
Either run `convert_save.bat` for converting a PS2 save file to a Recomp save file or `sign_save.bat` to re-sign a `DW3X.DAT`
file, or run the following commands in the root folder of the conversion tool:
- `java -jar DW3RecompSaveConverter.jar`        <-- For converting your PS2 save.
- `java -jar DW3RecompSaveConverter.jar -s`     <-- To re-sign a recomp save file.
