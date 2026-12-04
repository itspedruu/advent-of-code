import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.ArrayList;
import java.util.List;

record Position (int x, int y) implements Comparable<Position> {
	public int compareTo(Position other) {
		return this.x == other.x() ? Integer.compare(this.y, other.y()) : Integer.compare(this.x, other.x());
	}
}

public class Solution {
	private int[][] grid;
	private int nonRotatedSquares = 0;
	private int squares = 0;
	private HashMap<Position, HashMap<Integer, ArrayList<Position>>> graph = new HashMap<Position, HashMap<Integer, ArrayList<Position>>>();

	public static void main(String[] args) throws IOException {
		new Solution().solveAndPrint();
	}

	private void parseFile() throws IOException {
		this.grid = Files.lines(Path.of("./input.txt"))
			.map(line -> line.chars().map(character -> character == '#' ? 1 : 0).toArray())
			.toArray(int[][]::new);

		for (int x = 0; x < this.grid.length; x++) {
			for (int y = 0; y < this.grid[x].length; y++) {
				if (this.grid[x][y] == 0) {
					continue;
				}

				var edges = new HashMap<Integer, ArrayList<Position>>();
				var currentPosition = new Position(x, y);

				for (Position vertex : graph.keySet()) {
					int distance = Math.abs(vertex.x() - x) + Math.abs(vertex.y() - y);

					var currentDistanceSet = edges.getOrDefault(distance, new ArrayList<Position>());
					currentDistanceSet.add(vertex);
					edges.put(distance, currentDistanceSet);

					var otherVertexDistanceSet = graph.get(vertex).getOrDefault(distance, new ArrayList<Position>());
					otherVertexDistanceSet.add(currentPosition);
					graph.get(vertex).put(distance, otherVertexDistanceSet);
				}

				this.graph.put(currentPosition, edges);
			}
		}
	}

	private void countSquares() {
		var seen = new HashSet<Integer>();

		for (Position startingPosition : graph.keySet()) {
			var distanceGraph = graph.get(startingPosition);

			for (var edge : distanceGraph.entrySet()) {
				var vertexes = edge.getValue();

				if (vertexes.size() < 2) {
					continue;
				}

				for (Position vertex : vertexes) {
					int dx = vertex.x() - startingPosition.x();
					int dy = vertex.y() - startingPosition.y();
					var third = new Position(vertex.x() - dy, vertex.y() + dx);
					var fourth = new Position(startingPosition.x() - dy, startingPosition.y() + dx);

					if (!isValidCorner(third.x(), third.y()) || !isValidCorner(fourth.x(), fourth.y())) {
						continue;
					}

					var key = new ArrayList<Position>(List.of(startingPosition, vertex, third, fourth));
					key.sort(null);

					if (seen.add(key.hashCode())) {
						this.squares++;

						if (dx == 0 || dy == 0) {
							this.nonRotatedSquares++;
						}
					}
				}
			}
		}
	}

	private boolean isValidCorner(int x, int y) {
		if (x < 0 || y < 0 || x >= this.grid.length || y >= this.grid[0].length) {
			return false;
		}

		return grid[x][y] == 1;
	}

	public void solveAndPrint() throws IOException {
		this.parseFile();
		
		this.countSquares();

		System.out.printf("Part 1: %d\n", this.nonRotatedSquares);
		System.out.printf("Part 2: %d\n", this.squares);
	}
}
