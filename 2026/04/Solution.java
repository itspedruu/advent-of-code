import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

public class Solution {
	private ArrayList<char[]> barcodes = new ArrayList<char[]>();
	private int part1 = 0;
	private int part2 = 0;

	public static void main(String[] args) throws IOException {
		new Solution().solveAndPrint();
	}

	private void readFile() throws IOException {
		this.barcodes = new ArrayList<char[]>(Files.readAllLines(Path.of("./input.txt")).stream().map(line -> line.toCharArray()).toList());
	}

	private boolean colorMatch(char a, char b) {
		return a == '?' || b == '?' || a == b;
	}

	private boolean patternMatch(ArrayList<Character> pattern, char[] barcode) {
		var temp = new ArrayList<Character>(pattern);

		for (int i = 0; i < barcode.length; i++) {
			var patternPointer = i % pattern.size();

			if (temp.get(patternPointer) == '?' && barcode[i] != '?') {
				temp.set(patternPointer, barcode[i]);
			}

			if (!this.colorMatch(temp.get(patternPointer), barcode[i])) {
				return false;
			}
		}

		return true;
	}

	private int calculateMinInstructionsForBarcode(char[] barcode) {
		var currentPattern = new ArrayList<Character>();
		currentPattern.add(barcode[0]);

		for (int i = 1; i < barcode.length; i++) {
			if (this.patternMatch(currentPattern, barcode)) {
				break;
			}

			currentPattern.add(barcode[i]);
		}

		return currentPattern.size();
	}

	private void solve() {
		for (char[] barcode : this.barcodes) {
			this.part1 += this.calculateMinInstructionsForBarcode(barcode);
		}

		var massiveBarcodeString = new StringBuilder();
		this.barcodes.forEach(massiveBarcodeString::append);
		var massiveBarcode = massiveBarcodeString.toString().toCharArray();

		this.part2 = this.calculateMinInstructionsForBarcode(massiveBarcode);
	}

	public void solveAndPrint() throws IOException {
		this.readFile();
		this.solve();

		System.out.printf("Part 1: %d\nPart 2: %d\n", part1, part2);
	}
}
