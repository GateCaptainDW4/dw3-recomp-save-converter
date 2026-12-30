package dw3RecompSaveConverter;

public class BodyguardXL {
	byte[] rawData;
	byte[] convertedData;
	byte[] groupName = new byte[0x11];
	byte[] bg1Name = new byte[0x11];
	byte[] bg2Name = new byte[0x11];
	byte[] bg3Name = new byte[0x11];
	byte[] bg4Name = new byte[0x11];
	byte[] bg5Name = new byte[0x11];
	byte[] bg6Name = new byte[0x11];
	byte[] bg7Name = new byte[0x11];
	byte[] bg8Name = new byte[0x11];
	byte[][] fillNames = {groupName, bg1Name, bg2Name, bg3Name, bg4Name, bg5Name, bg6Name, bg7Name, bg8Name};
	byte[] stats1 = new byte[0x4];
	byte[] stats2 = new byte[0xB];
	byte[] stats3 = new byte[0x4];
	byte[] merit = new byte[0x4];
	
	public BodyguardXL(byte[] rawData) {
		this.rawData = rawData;
		for (int i = 0; i < fillNames.length; i++) {
			for (int j = 0; j < 0x11; j++) {
				fillNames[i][j] = rawData[i + (0x9 * j)];
			}
		}
		for (int i = 0; i < 0x4; i++) {
			stats1[i] = rawData[i + 0xA4];
		}
		for (int i = 0; i < 0xB; i++) {
			stats2[i] = rawData[i + 0x99];
		}
		for (int i = 0; i < 0x2; i++) {
			stats3[i] = rawData[i + 0xA8];
		}
		for (int i = 0; i < 0x4; i++) {
			merit[i] = rawData[i + 0xAA];
		}
		convertedData = Main.combine(groupName, bg1Name, bg2Name, bg3Name, bg4Name, bg5Name, bg6Name, bg7Name, bg8Name, stats1, stats2, stats3, merit);
	}
	
	public byte[] getData() {
		return convertedData;
	}
	
	public void printData() {
		System.out.println("Converted BG slot data: ");
		for (int i = 0; i < convertedData.length; i++) {
			if (i % 16 == 0) {
				System.out.println();
			}
			System.out.printf("%02X ", convertedData[i]);
		}
	}
}
