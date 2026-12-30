package dw3RecompSaveConverter;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.concurrent.TimeUnit;
import java.util.Arrays;
import java.util.HexFormat;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.File;
import java.awt.FileDialog;
import java.awt.Frame;




/**
 * Converts a PS2 save file for Dynasty Warriors 3 / Xtreme Legends to work with
 * Dynasty Warriors 3: XBE Recomp by XthemastaX.
 * 
 * @author GateCaptainDW4
 * @version 0.1
 * @since 0.1
 */
public class Main {
	private static final HexFormat HEX = HexFormat.of();
	private static final String DW3_KEY = "00000000000000000000000000000000";
	private static final long SIG_OFFSET = 0x1E21C;
	private static final long DATA_OFFSET = 0x0;

	/**
	 * Gathers all user input and runs all the conversion formulas.
	 * 
	 * @param args command-line arguments (only one possible argument)
	 */
	public static void main(String[] args) {
		Scanner in = new Scanner(System.in);
		FileDialog openPS2Dialog = new FileDialog((Frame) null, "Open your Dynasty Warriors 3: Xtreme Legends (PS2 .psu) save file", FileDialog.LOAD);
		FileDialog openRecompDialog = new FileDialog((Frame) null, "Open your Dynasty Warriors 3: Recompiled (Xbox .dat) save file", FileDialog.LOAD);
		FileDialog openRecompXLItemsDialog = new FileDialog((Frame) null, "Open your xl_items.bin file (found in the game's root folder)", FileDialog.LOAD);
		openPS2Dialog.setFile("*.psu");
		openPS2Dialog.setFilenameFilter((dir, name) -> name.toLowerCase().endsWith(".psu"));
		openRecompDialog.setFile("*.dat");
		openRecompDialog.setFilenameFilter((dir, name) -> name.toLowerCase().endsWith(".dat"));
		openRecompXLItemsDialog.setFile("*.bin");
		openRecompXLItemsDialog.setFilenameFilter((dir, name) -> name.toLowerCase().endsWith(".bin"));
		File savePathRecomp = null;
		File savePathRecompXL = null;
		File savePathPS2 = null;
		
		System.out.println("=====================================================================================");
		System.out.println("===Dynasty Warriors 3 Xtreme Legends --> Recompiled Save Converter by Gate Captain===");
		System.out.println("=====================================================================================");
		
		if (args.length > 0) {
			if (args[0].equals("-s")) {
				System.out.println("You are in signing mode, this will sign your recomp save file and do nothing else.");
				System.out.println("Please open your recomp save file (DW3X.DAT)");
				openRecompDialog.setVisible(true);
				if (openRecompDialog.getDirectory() != null && openRecompDialog.getFile() != null) {
					savePathRecomp = new File(openRecompDialog.getDirectory(), openRecompDialog.getFile());
					System.out.println("Recomp save file submitted, now signing...");
					signSave(savePathRecomp, true);
					msgClose("Program will now close.");
				}
				else {
					in.close();
					msgClose("You must submit a Recomp save file to sign it. Program will now close.");
				}
			}
		}
		
		System.out.println("BEFORE USING: You must supply your PS2 Xtreme Legends save file in the form of a .psu");
		System.out.println("file, and your Recompiled save file in the form of a .dat file (you can find it in");
		System.out.println("\"DW3_PC_Port/hdd/E/UDATA/4b4f0003/E127F5D9887D/DW3X.DAT\". DO NOT ATTEMPT TO USE A");
		System.out.println("SAVE FILE FROM THE ORIGINAL XBOX VERSION OF DYNASTY WARRIORS 3, AS THE SIGNATURE IS");
		System.out.println("WRITTEN DIFFERENTLY, IT WILL MAKE YOUR SAVE FILE UNUSABLE UNLESS YOU RE-SIGN IT.");
		System.out.println("Please make backups of your original save files to avoid grief in case your save file");
		System.out.println("is ruined.\n\n");
		
		
		//Create the scanner and file chooser objects
		
		
		//Open PS2 save file
		System.out.println("Waiting for user to open PS2 save file...");
		openPS2Dialog.setVisible(true);
		if (openPS2Dialog.getDirectory() != null && openPS2Dialog.getFile() != null) {
			savePathPS2 = new File(openPS2Dialog.getDirectory(), openPS2Dialog.getFile());
			System.out.println("PS2 save file submitted");
		}
		else {
			in.close();
			msgClose("You must submit a PS2 save file. Program will now close.");
		}
		
		//Open Recomp save file
		System.out.println("Waiting for user to open Recomp save file...");
		openRecompDialog.setVisible(true);
		if (openRecompDialog.getDirectory() != null && openRecompDialog.getFile() != null) {
			savePathRecomp = new File(openRecompDialog.getDirectory(), openRecompDialog.getFile());
			if (savePathRecomp.length() != 123440) {
				in.close();
				msgClose("This does not appear to be a valid Recomp save file. Program will now close.");
			}
			System.out.println("Recomp save file submitted");
		}
		else {
			in.close();
			msgClose("You must submit a Recomp save file. Program will now close.");
		}
		
		//Check for valid save file.
		byte[][] copyStatsDub = new byte[42][35];
		int i,j,k;
		final int offsetPS2Region = 0x40;
		final int offsetRecompStats = 0x1D388;
		final int offsetRecompCharUnlocks = 0x1E1D8;
		final int offsetRecompItemUnlocks = 0x1D94C;
		final int offsetRecompXLItemUnlocks = 0x00;
		final int offsetRecompWeapons = 0x1D980;
		final int offsetRecompXLWeapons = 0x5C7;
		final int offsetRecompStages = 0x1E1A0;
		final int offsetRecompXLStages = 0x88A;
		final int offsetRecompXLTactics = 0x882;
		final int offsetRecompMusouSlots = 0x12F90;
		final int offsetRecompXLBodyguards = 0x175;
		final int offsetRecompXLBGItems = 0x435;
		final int offsetRecompXLBGWeapons = 0x449;
		int offsetPS2Stats = 0;
		int lengthPS2Stats = 0;
		int offsetPS2CharUnlocks = 0;
		int lengthPS2CharUnlocks = 41;
		int offsetPS2ItemUnlocks = 0;
		int lengthPS2ItemUnlocks = 0;
		int offsetPS2Weapons = 0;
		int lengthPS2Weapons = 0;
		int offsetPS2Stages = 0;
		int lengthPS2Stages = 0;
		int offsetPS2MusouSlot1 = 0x0;
		int offsetPS2MusouSlot2 = 0x0;
		int offsetPS2MusouSlot3 = 0x0;
		boolean isXtremeLegends = false;
		int offsetXLTactics = 0;
		int lengthXLTactics = 0;
		int[] offsetsXLBodyguards = new int[0x4];
		int lengthXLBodyguards = 0;
		int offsetXLBGItems = 0;
		int lengthXLBGItems = 0;
		int offsetXLBGWeapons = 0;
		//int lengthXLBGWeapons = 0x14; (0x14 bytes per weapon)
		
		
		System.out.println("Checking save file region...");
		String copyRegion = readString(savePathPS2, offsetPS2Region, 0x14);
		System.out.println("Save file region: " + copyRegion);
		if (copyRegion == "NIL") {
			in.close();
			msgClose("Error: Failed to read save file region. Program will close now.");
		}
		else if (copyRegion.equals("BASLUS-20617XXXXXXXX")) {
			offsetPS2Stats = 0x1D8DE;
			lengthPS2Stats = 0x5BD;
			offsetPS2CharUnlocks = 0;
			lengthPS2CharUnlocks = 41;
			offsetPS2ItemUnlocks = 0x1DE79;
			lengthPS2ItemUnlocks = 0x50;
			offsetPS2Weapons = 0x1DEC9;
			lengthPS2Weapons = 0xD5C;
			offsetPS2Stages = 0x1F01D;
			lengthPS2Stages = 0x62;
			offsetPS2MusouSlot1 = 0x30051;
			offsetPS2MusouSlot2 = 0x301CB;
			offsetPS2MusouSlot3 = 0x30345;
			
			isXtremeLegends = true;
			offsetXLTactics = 0x1C156;
			lengthXLTactics = 0x8;
			offsetsXLBodyguards[0] = 0x1ED65;
			offsetsXLBodyguards[1] = 0x1EE13;
			offsetsXLBodyguards[2] = 0x1EEC1;
			offsetsXLBodyguards[3] = 0x1EF6F;
			lengthXLBodyguards = 0xAE;
			offsetXLBGItems = 0x1EC25;
			lengthXLBGItems = 0x14;
			offsetXLBGWeapons = 0x1EC39;
			
			System.out.println("Good save file found.");
		}
		
		else {
			in.close();
			msgClose("Error: Save file not supported, must be a valid Dynasty Warriors 3 save file. Program will close now.");
		}
		if (isXtremeLegends) {
			System.out.println("Xtreme Legends save file detected, please provide the Recomp's xl_items.bin file from the root of the game folder.");
			openRecompXLItemsDialog.setVisible(true);
			if (openRecompXLItemsDialog.getDirectory() != null && openRecompXLItemsDialog.getFile() != null) {
				savePathRecompXL = new File(openRecompXLItemsDialog.getDirectory(), openRecompXLItemsDialog.getFile());
				System.out.println("Recomp XL portion submitted.");
			}
		}
		
		/*
		 * 
		 * CONVERSION OF SAVE FILE BEGINS HERE.
		 * 
		 */
		
		
		//Copy character stats
		System.out.println("\nNow copying character stats...");
		
		byte[] copyStats = readAob(savePathPS2, offsetPS2Stats, lengthPS2Stats);
		if (copyStats == null) {
			in.close();
			msgClose("Error: Failed to read character stats. Program will close now.");
		}
		
		j = 0;
		
		for (i = 0; i < copyStats.length; i++) {
			if (i % 35 == 0 && i != 0) j++;
			copyStatsDub[j][i % 35] = copyStats[i];
		}
		
		for (i = 0; i < 41; i++) {
			byte[] bufferStats = new byte[0x18];
			for (j = 0; j < 0x18; j++) {
				bufferStats[j] = copyStatsDub[i][j];
				if (j >= 0x7 && j <= 0xB) {
					if (bufferStats[j] == (byte) 0x28) {
						bufferStats[j] = (byte) 0x19;
					}
				}
			}
			writeAob(savePathRecomp, (offsetRecompStats + i*0x24), bufferStats);
			
			
		}
		
		System.out.println("Character stats successfully copied.");
		
		//Copy character unlock data
		System.out.println("Now copying character unlock information...");
		byte[] copyCharUnlocks = new byte[41];
		if (!isXtremeLegends) {
			copyCharUnlocks = readAob(savePathPS2, offsetPS2CharUnlocks, lengthPS2CharUnlocks);
		}
		else {
			;
			for (i = 0; i < 41; i++) {
				copyCharUnlocks[i] = 1;
			}
		}
		
		writeAob(savePathRecomp, offsetRecompCharUnlocks, copyCharUnlocks);
		
		if (isXtremeLegends) {
			System.out.println("Unlocking Dynasty Tactics costumes (if unlocked on this save)...");
			byte[] copyTacticsUnlock = readAob(savePathPS2, offsetXLTactics, lengthXLTactics);
			byte[] convertedTacticsUnlock = {copyTacticsUnlock[0], copyTacticsUnlock[4]};
			writeAob(savePathRecompXL, offsetRecompXLTactics, convertedTacticsUnlock);
		}
		System.out.println("Character unlocks successfully copied.");
		
		//Copy item unlock info
		System.out.println("Now copying item unlocks");
		byte[] copyItemUnlocks = new byte[0x32];
		
		byte[] bufferItemUnlocks = readAob(savePathPS2, offsetPS2ItemUnlocks, lengthPS2ItemUnlocks);
		for (i = 0; i < 0x32; i++) {
			copyItemUnlocks[i] = bufferItemUnlocks[i];
			if (i % 2 == 0) {
				if (copyItemUnlocks[i] == 0x28) {
					copyItemUnlocks[i] = 0x19;
				}
			}
		}

		writeAob(savePathRecomp, offsetRecompItemUnlocks, copyItemUnlocks);
		
		if (isXtremeLegends) {
			byte[] copyXLItemUnlocks = new byte[0x20];
			for (i = 0; i < 0x20; i++) {
				copyXLItemUnlocks[i] = bufferItemUnlocks[i+0x30];
				if (i % 2 == 0) {
					if (copyXLItemUnlocks[i] == 0x28) {
						copyXLItemUnlocks[i] = 0x19;
					}
					else {
						copyXLItemUnlocks[i] = (byte)(copyXLItemUnlocks[i] + 0x2);
					}
				}
				writeAob(savePathRecompXL, offsetRecompXLItemUnlocks, copyXLItemUnlocks);
			}
		}
		
		System.out.println("Item unlocks successfully copied.");
		
		//Copy weapon unlocks + stats
		System.out.println("Copying weapon unlocks and stats.");
		int numWeapons = 0x82;
		if (isXtremeLegends) {
			numWeapons = 0xAB;
		}
		byte[] copyWeaponStats = readAob(savePathPS2, offsetPS2Weapons, lengthPS2Weapons);
		byte[][] bufferWeaponStats = new byte[numWeapons][0x10];
		for (i = 0; i < numWeapons; i++) {
			for (j = 0; j < 0x10; j++) {
				bufferWeaponStats[i][j] = copyWeaponStats[(i*0x14) + j];
				if (j == 0x0 || j == 0x2 || j == 0x4 || j == 0x6 || j == 0x8) {
					if (bufferWeaponStats[i][j] == 0x28) {
						bufferWeaponStats[i][j] = 0x19;
					}
					else if (bufferWeaponStats[i][j] > 0x18) {
						bufferWeaponStats[i][j] = (byte) (bufferWeaponStats[i][j] + 2);
					}
				}
				if (j == 0xF) {
					bufferWeaponStats[i][j] = (byte) (copyWeaponStats[(i*0x14) + 0x11] * 2);
				}
				if (i < 0x82) {
					if (j == 0xB) {
						if (bufferWeaponStats[i][j] == (byte) 0xAB) {
							bufferWeaponStats[i][j] = (byte) 0x82;
							
						}
					}
				}
				else {
					if (j == 0xA) {
						if (bufferWeaponStats[i][j] == (byte) 0x00) {
							bufferWeaponStats[i][j] = (byte) i;
						}
					}
				}
				//System.out.printf("%02X ", bufferWeaponStats[i][j]);
			}
			//System.out.println();
		}
		
		k = 0;
		byte[] convertedWeapons = new byte[0x820];
		for (i = 0; i < 0x82; i++) {
			for (j = 0; j < 0x10; j++) {
				convertedWeapons[k] = bufferWeaponStats[i][j];
				k++;
			}
		}
		
		writeAob(savePathRecomp, offsetRecompWeapons, convertedWeapons);
		
		k = 0;
		if (isXtremeLegends) {
			byte[] convertedXLWeapons = new byte[0x290];
			for (i = 0x82; i < 0xAB; i++) {
				for (j = 0; j < 0x10; j++) {
					convertedXLWeapons[k] = bufferWeaponStats[i][j];
					k++;
				}
			}
			writeAob(savePathRecompXL, offsetRecompXLWeapons, convertedXLWeapons);
		}
		
		System.out.println("Weapons successfully copied.");
		
		//Copy stage unlocks
		System.out.println("Copying stage unlock data...");
		byte[] copyStageUnlocks = readAob(savePathPS2, offsetPS2Stages, lengthPS2Stages);
		byte[] originalStages = new byte[0x38];
		for (i = 0; i < originalStages.length; i++) {
			originalStages[i] = copyStageUnlocks[i];
		}
		writeAob(savePathRecomp, offsetRecompStages, originalStages);
		
		if (isXtremeLegends) {
			byte[] xtremeStages = new byte[0x30];
			byte[] recompStages = new byte[0x6];
			for (i = 0; i < 0x2A; i++) {
				xtremeStages[i] = copyStageUnlocks[i+0x38];
			}
			for (i = 0; i < recompStages.length; i++) {
				for (j = 0; j < 0x8; j++) {
					recompStages[i] = (byte) (recompStages[i] + (xtremeStages[i*8 + j] * (int)Math.pow(2,j)));
				}
				//System.out.printf("%02X, ", recompStages[i]);
				writeAob(savePathRecompXL, offsetRecompXLStages, recompStages);
			}
			
		}
		
		System.out.println("Unlocked stages successfully copied.");
		
		//Copy Musou save slots
		System.out.println("Copying Musou Mode save slots...");
		MusouSaveSlot slot1 = new MusouSaveSlot(savePathPS2, offsetPS2MusouSlot1);
		MusouSaveSlot slot2 = new MusouSaveSlot(savePathPS2, offsetPS2MusouSlot2);
		MusouSaveSlot slot3 = new MusouSaveSlot(savePathPS2, offsetPS2MusouSlot3);
		
		slot2.printData();
		
		writeAob(savePathRecomp, offsetRecompMusouSlots, slot1.getData());
		writeAob(savePathRecomp, offsetRecompMusouSlots+0x1A8, slot2.getData());
		writeAob(savePathRecomp, offsetRecompMusouSlots+(0x1A8*2), slot3.getData());
		System.out.println("Musou Mode save slots copied successfully.");
		
		//Copy BG stats, items, and weapons
		if (isXtremeLegends) {
			System.out.println("Copying XL Bodyguard stats, items, and weapons...");
			BodyguardXL bgUnit1 = null, bgUnit2 = null, bgUnit3 = null, bgUnit4 = null;
			BodyguardXL[] fillBGUnits = {bgUnit1, bgUnit2, bgUnit3, bgUnit4};
			for (i = 0; i < fillBGUnits.length; i++) {
				fillBGUnits[i]= new BodyguardXL(readAob(savePathPS2, offsetsXLBodyguards[i], lengthXLBodyguards));
				writeAob(savePathRecompXL, offsetRecompXLBodyguards + (0xB0 * i), fillBGUnits[i].getData());
			}
			
			byte[] copyBGItems = readAob(savePathPS2, offsetXLBGItems, lengthXLBGItems);
			writeAob(savePathRecompXL, offsetRecompXLBGItems, copyBGItems);
			
			
			for (i = 0; i < 15; i++) {
				byte[] bgWeaponBuffer = Arrays.copyOf(readAob(savePathPS2, offsetXLBGWeapons + (i * 0x14), 0x14), 0x18);
				writeAob(savePathRecompXL, offsetRecompXLBGWeapons + (i * 0x18), bgWeaponBuffer);
			}
			
			System.out.println("XL Bodyguards successfully copied.");
		}
		
		
		//Sign the save file
		System.out.println("\nSigning the save file...\n");
		signSave(savePathRecomp, true);
		
		
		//Close the program
		in.close();
		msgClose("Conversion complete, now closing program...");
		

	}
	
	
	
	/*
	 * 
	 * 
	 * 
	 * 						GENERIC FUNCTIONS FOR MULTI-PURPOSE
	 * 
	 * 
	 * 
	 */
	
	
	/**
	 * Reads an array of bytes of a specified length from a file.
	 * 
	 * @param file		The file to be read
	 * @param offset		The offset from which to begin reading bytes
	 * @param len		The length of the returned array
	 * @return			The array of bytes from the file, or null if the file cannot be opened
	 */
	public static byte[] readAob(File file, int offset, int len) {
		byte[] copy = new byte[len];
		try (RandomAccessFile raf = new RandomAccessFile(file, "r")) {
			raf.seek(offset);
			raf.readFully(copy);
			return copy;
		} catch (IOException e) {
			System.out.println("Failed to open file.");
		}
		return null;
	}
	
	/**
	 * Reads a string of a specified length from a file.
	 * 
	 * @param file		The file to be read
	 * @param offset		The offset from which to begin reading bytes
	 * @param len		The length of the returned string
	 * @return			The string from the file, or null if the file cannot be opened
	 */
	public static String readString(File file, int offset, int len) {
		byte[] buffer = new byte[len];
		String bufferStr = "NIL";
		try (RandomAccessFile raf = new RandomAccessFile(file, "r")) {
			raf.seek(offset);
			raf.readFully(buffer);
			bufferStr = new String(buffer, StandardCharsets.UTF_8);
		} catch (IOException e) {
			System.out.println("Failed to open file.");
		}
		
		return bufferStr;
	}
	
	/**
	 * Writes an array of bytes to a file
	 * 
	 * @param file		The file to be written
	 * @param offset		The offset from which to begin writing bytes
	 * @param aob		The array to be written into the file
	 */
	public static void writeAob(File file, int offset, byte[] aob) {
		try (RandomAccessFile raf = new RandomAccessFile(file, "rw")) {
			raf.seek(offset);
			raf.write(aob);
		} catch (IOException e) {
			System.out.println("Failed to open file.");
		}
	}
	
	/**
	 * Reads an array of bytes of a certain length, staggered by a certain gap number of bytes.
	 * (Only used by MusouSaveSlot)
	 * 
	 * @param file		The file to be read
	 * @param offset		The offset from which to begin reading bytes
	 * @param len		The length of the returned array
	 * @param gap		The gap between each array
	 * @param num		The number of arrays
	 * @return			The arrays from the file combined into one, or null if the file cannot be opened
	 */
	public static byte[] readStaggeredAob(File file, int offset, int len, int gap, int num) {
		byte[] copy = new byte[len * num];
		int[] offsets = new int[num];
		int[] lens = new int[num];
		for (int i = 0; i < num; i++) {
			offsets[i] = offset + ((len + gap) * i);
			lens[i] = len*i;
		}
		try (RandomAccessFile raf = new RandomAccessFile(file, "r")) {
			for (int i = 0; i < num; i++) {
				raf.seek(offsets[i]);
				raf.readFully(copy, lens[i], len);
			}
			return copy;
		} catch (IOException e) {
			System.out.println("Failed to open file.");
		}
		return null;
	}
	
	/**
	 * Combines multiple arrays of bytes into one
	 * 
	 * @param arrays		The arrays to combine in order
	 * @return			The combined array
	 */
	public static byte[] combine(byte[]... arrays) {
		int length = 0;
		for (byte[] arrs : arrays) {
			if (arrs != null) {
				length += arrs.length;
			}
		}
		
		byte[] combined = new byte[length];
		int offset = 0;
		for (byte[] arrs : arrays) {
			System.arraycopy(arrs, 0, combined, offset, arrs.length);
			offset += arrs.length;
		}
		
		return combined;
	}
	
	/**
	 * Prints a message, waits 5 seconds, then closes the program.
	 * 
	 * @param msg	The message to display before closing.
	 */
	public static void msgClose(String msg) {
		System.out.println(msg);
		try {
			TimeUnit.SECONDS.sleep(5);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
		System.exit(0);
		
	}
	
	/**
	 * Signs the DW3X.DAT file with the proper HMAC-SHA1 hash.
	 * 
	 * @param savePath		The save file to be signed
	 * @param writeFile		Whether to write to the save file, or just display the signature
	 */
	public static void signSave(File savePath, boolean writeFile) {
		byte[] authKey = HEX.parseHex(DW3_KEY.replaceAll("\\s+", ""));
		if (authKey.length != 16) {
			throw new IllegalArgumentException("Error, the authkey provided should be 16 bytes, but is " + authKey.length + " bytes instead.");
		}
		
		try (RandomAccessFile raf = new RandomAccessFile(savePath, writeFile ? "rw" : "r")) {
			byte[] originalSig = new byte[20];
			raf.seek(SIG_OFFSET);
			raf.readFully(originalSig);
			
			int len = (int)raf.length() - 20;
			
			byte[] fullData = new byte[len];
			raf.seek(DATA_OFFSET);
			raf.readFully(fullData);
			byte[] newSig = hmacSha1(authKey, fullData);
			
			System.out.println("Original Signature : " + HEX.formatHex(originalSig));
			System.out.println("New Signature      : " + HEX.formatHex(newSig));
			
			if (writeFile) {
				raf.seek(SIG_OFFSET);
				raf.write(newSig);
				System.out.println("Successfully signed save data file.");
			}
		} catch (Exception e) {
			msgClose("Failed to sign save data. If you have the save file open in another program please close it and try this program again.");
		}
		
		
		
	}
	
	/**
	 * Generates an HMAC-SHA1 signature
	 * 
	 * @param key			The key to create the signature with
	 * @param message		The returned signature
	 * @return				The signature as an array of bytes
	 * @throws Exception
	 */
	private static byte[] hmacSha1(byte[] key, byte[] message) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA1");
        mac.init(new SecretKeySpec(key, "HmacSHA1"));
        return mac.doFinal(message);
    }

}
