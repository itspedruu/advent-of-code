import java.util.List;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.Comparator;

public class Solution {
	public static void main(String[] args) throws IOException {
		new Solution().solveAndPrint();
	}

	private Stream<Integer> parseFile() throws IOException {
		return Files.lines(Path.of("./input.txt")).map(Integer::parseInt);
	}

	private List<Integer> sortByCount(Stream<Integer> values) {
		var counts = values.collect(Collectors.groupingBy(value -> value, Collectors.counting()));

		return counts.keySet().stream().sorted(Comparator.comparing(counts::get).reversed()).toList();
	}

	public void solveAndPrint() throws IOException {
		Stream<Integer> values = this.parseFile();
		List<Integer> sortedValues = this.sortByCount(values);

		int size = sortedValues.size();
		int part1 = sortedValues.get(0) * sortedValues.get(1) * sortedValues.get(2);
		int part2 = sortedValues.get(size - 1) * sortedValues.get(size - 2) * sortedValues.get(size - 3);

		System.out.printf("Part 1: %d\nPart 2: %d\n", part1, part2);
	}
}
