import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;

public class Solution {
	public static final char[] PATTERN_STRING = { 'o', 'y', 'g', 'b', 'v', 'r' };

	private char[] path;
	private HashMap<Character, Integer> pattern = new HashMap<Character, Integer>();

	public static void main(String[] args) throws IOException {
		new Solution().solveAndPrint();
	}

	private void readFile() throws IOException {
		this.path = Files.readString(Path.of("./input.txt")).trim().toCharArray();
	}

	private void buildPattern() {
		for (int i = 0; i < PATTERN_STRING.length; i++) {
			this.pattern.put(PATTERN_STRING[i], i);
		}
	}

	private int measureTravel() {
		int currentPos = 5;
		int travel = 0;

		for (char color : path) {
			int nextPos = this.pattern.get(color);
			int delta = nextPos - currentPos;

			travel += delta;

			if (delta <= 0) {
				travel += 6;
			}

			currentPos = nextPos;
		}

		return travel;
	}

	private int findMinColorIndex() {
		int min = 5;

		for (char color : path) {
			if (color == 'o') {
				return 0;
			} else if (this.pattern.get(color) < min) {
				min = this.pattern.get(color);	
			}
		}

		return min;
	}

	public void solveAndPrint() throws IOException {
		this.readFile();
		this.buildPattern();

		int part1 = this.measureTravel();
		int part2 = 6 * this.path.length - (5 - findMinColorIndex());

		System.out.printf("Part 1: %d\nPart 2: %d\n", part1, part2);
	}
}
