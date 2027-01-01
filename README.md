# DW3 Recompiled: PS2 to PC Save Converter
A tool that converts PS2 Dynasty Warriors 3: Xtreme Legends save files to work with [Dynasty Warriors 3: XBE Recomp by XthemastaX](https://github.com/XthemastaX/DW3-XBE-Recomp).

> [!NOTE]
> As of right now, only the USA version of Dynasty Warriors 3: Xtreme Legends is supported by this tool. Support
> for the base game and other regions is planned.

> [Bug Warning]
> There is currently a bug where Xtreme Musou slots are flagged as Original. This will be resolved in the next update.

## What You'll Need
- **Java JDK** is required to run this program. You can download it [here]([https://www.java.com/en/download/manual.jsp](https://www.oracle.com/java/technologies/downloads/)).
- **A Dynasty Warriors 3/Xtreme Legends save** in the form of an EMS `.psu` file. If it's in a different format,
  you can use an external tool like [mymc](http://www.csclub.uwaterloo.ca:11068/mymc/) to convert it or export it if
  you're using a PCSX2 `.ps2` memory card.
- **A Dynasty Warriors 3: Recompiled save** in the form of `DW3X.DAT` which can be found in
  `DW3_PC_Port\hdd\E\UDATA\4b4f0003\E127F5D9887D`.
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

You will be prompted to open each file individually. To ensure the safety of your files, it's recommended to put all 2 (3 for XL) 
save files in an isolated folder, convert your PS2 save, then copy the `DW3X.DAT` and `xl_items.bin` files back into the recomp 
folder.

[Tutorial Video on YouTube](https://youtu.be/1lL0wtbvKJ4)

## Additional info
More features may be added to the backlog.

### Currently working conversions
- Playable officer stats, currently equipped items and weapons, merit, rank, and Musou mode progress.
- Unlocked weapons and items for both base game and Xtreme Legends.
- Unlocked characters.
- Unlocked Dynasty Tactics costumes for Lu Bu and Sun Shang Xiang (for Xtreme Legends).
- Stage unlocks for base game and Xtreme Legends.
- Musou mode save slots 1, 2, and 3 (replaces slots 1, 2, and 3 in the Recomp, please use a clean file).
- Bodyguard names, stats, and equipment.

### Currently in progress/planned
- Currently set game settings.
- Challenge mode and stage ranking records.
- Unlocked FMV movies in the movie viewer.
- Support for the base game and other regions.

### Out of scope
- Interim save data - too long and formatted too differently from the Xbox version (at least to my knowledge). If you have interim
  save data on your PS2 save, either complete the battle or abandon it.
- Unlocked endings - it's a feature unique to the Xbox version of the game. 

## Credits
- [XthemastaX](https://github.com/XthemastaX) for valuable information on the Recomp save file structure.
