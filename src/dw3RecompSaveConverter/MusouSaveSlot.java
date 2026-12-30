package dw3RecompSaveConverter;

import java.io.File;
import java.util.Arrays;

public class MusouSaveSlot {
	int base;
	int battle1Pos = 0x1C*0;
	int battle2Pos = 0x1C*1;
	int battle3Pos = 0x1C*2;
	int battle4Pos = 0x1C*3;
	int battle5Pos = 0x1C*4;
	int battle6Pos = 0x1C*5;
	int battle7Pos = 0x1C*6;
	int battle8Pos = 0x1C*7;
	int battle9Pos = 0x1C*8;
	int battle10Pos = 0x1C*9;
	int battlePointsPos = 0x118;
	int battleTimePos = 0x11C;
	int characterPos = 0x168;
	int numStagesPos = 0x169;
	int storyFlagPos = 0x16A;
	int costumePos = 0x16C;
	int beatenStoryPos = 0x16E;
	
	
	byte[] battle1;
	byte[] battle2;
	byte[] battle3;
	byte[] battle4;
	byte[] battle5;
	byte[] battle6;
	byte[] battle7;
	byte[] battle8;
	byte[] battle9;
	byte[] battle10;
	byte[] battlePoints;
	byte[] battleTime;
	byte[] character;
	byte[] numStages;
	byte[] storyFlag;
	byte[] costume;
	byte[] beatenStory;
	
	byte[] convertedFile = new byte[0x1A8];
	
	public MusouSaveSlot(File saveFile, int base) {
		this.base = base;
		battle1 = Arrays.copyOf(Main.readAob(saveFile, base + battle1Pos, 0x1C), 0x20);
		battle2 = Arrays.copyOf(Main.readAob(saveFile, base + battle2Pos, 0x1C), 0x20);
		battle3 = Arrays.copyOf(Main.readAob(saveFile, base + battle3Pos, 0x1C), 0x20);
		battle4 = Arrays.copyOf(Main.readAob(saveFile, base + battle4Pos, 0x1C), 0x20);
		battle5 = Arrays.copyOf(Main.readAob(saveFile, base + battle5Pos, 0x1C), 0x20);
		battle6 = Arrays.copyOf(Main.readAob(saveFile, base + battle6Pos, 0x1C), 0x20);
		battle7 = Arrays.copyOf(Main.readAob(saveFile, base + battle7Pos, 0x1C), 0x20);
		battle8 = Arrays.copyOf(Main.readAob(saveFile, base + battle8Pos, 0x1C), 0x20);
		battle9 = Arrays.copyOf(Main.readAob(saveFile, base + battle9Pos, 0x1C), 0x20);
		battle10 = Arrays.copyOf(Main.readAob(saveFile, base + battle10Pos, 0x1C), 0x20);
		battlePoints = Main.readStaggeredAob(saveFile, base + battlePointsPos, 4, 4, 10);
		battleTime = Main.readStaggeredAob(saveFile, base + battleTimePos, 4, 4, 10);
		character = Main.readAob(saveFile, base + characterPos, 0x1);
		numStages = Main.readAob(saveFile, base + numStagesPos, 0x1);
		costume = Main.readAob(saveFile, base + costumePos, 0x2);
		storyFlag = Arrays.copyOf(Main.readAob(saveFile, base + storyFlagPos, 0x1), 0x4);
		beatenStory = Main.readAob(saveFile, base + beatenStoryPos, 0x8);
		
		convertedFile = Main.combine(character, numStages, costume, storyFlag, battlePoints, battleTime, battle1, battle2, battle3, battle4, battle5, battle6, battle7, battle8, battle9, battle10, beatenStory);
	}
	
	public byte[] getData() {
		return convertedFile;
	}
	
	public void printData() {
		System.out.println("Converted musou slot data: ");
		for (int i = 0; i < convertedFile.length; i++) {
			if (i % 16 == 0) {
				System.out.println();
			}
			System.out.printf("%02X ", convertedFile[i]);
		}
	}
	
	
}
