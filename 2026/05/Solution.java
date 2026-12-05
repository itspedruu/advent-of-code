import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;

enum OperationType {
	APPEND,
	MULTIPLY,
	DIVIDE,
	REPLACE,
	OCTAL,
	BACKSPACE
}

record Operation(OperationType type, int[] commands) {}
record QueueItem(int depth, int display) {}

public class Solution {
	private ArrayList<Operation> operations = new ArrayList<Operation>();
	private int part1 = 0;
	private int part2 = 0;

	public static void main(String[] args) throws IOException {
		new Solution().solveAndPrint();
	}

	private void readFile() throws IOException {
		var rawOperations = Files.readString(Path.of("./input.txt")).split(" ");

		for (String rawOperation : rawOperations) {
			var operationType = OperationType.APPEND;

			switch (rawOperation.charAt(1)) {
				case 'o':
					operationType = OperationType.OCTAL;
					break;
				case 'b':
					operationType = OperationType.BACKSPACE;
					break;
				case '/':
					operationType = OperationType.DIVIDE;
					break;
				case '*':
					operationType = OperationType.MULTIPLY;
					break;
				default: {
					if (rawOperation.charAt(2) == '-') {
						operationType = OperationType.REPLACE;
					}
				}
			}

			if (operationType == OperationType.OCTAL || operationType == OperationType.BACKSPACE) {
				this.operations.add(new Operation(operationType, null));
				continue;
			}

			if (operationType == OperationType.REPLACE) {
				int[] commands = {
					rawOperation.charAt(1) - '0',
					rawOperation.charAt(4) - '0'
				};

				this.operations.add(new Operation(operationType, commands));
				continue;
			}

			int[] commands = { rawOperation.charAt(operationType == OperationType.APPEND ? 1 : 2) - '0' };

			this.operations.add(new Operation(operationType, commands));
		}
	}

	private int applyOperation(int display, Operation operation) {
		int oldDisplay = display;

		switch (operation.type()) {
			case OperationType.APPEND: {
				display *= 10;
				display += operation.commands()[0];

				break;
			}
			case OperationType.MULTIPLY:
				display *= operation.commands()[0];

				break;
			case OperationType.DIVIDE:
				display /= operation.commands()[0];

				break;
			case OperationType.OCTAL:
				display = Integer.parseInt(Integer.toOctalString(display));

				break;
			case OperationType.BACKSPACE:
				display /= 10;

				break;
			case OperationType.REPLACE: {
				var length = Integer.toString(display).length();
				var toBeReplaced = operation.commands()[0];
				var replaceFor = operation.commands()[1];

				int newDisplay = 0;

				for (int i = 0; i < length; i++) {
					var digit = display % 10;
					display /= 10;

					if (digit == toBeReplaced) {
						digit = replaceFor;
					}

					newDisplay += digit * Math.pow(10, i);
				}

				display = newDisplay;
			}
		}

		return display > 9999 ? oldDisplay : display;
	}

	private void solve() {
		var part1Values = new HashSet<Integer>();
		var seen = new HashSet<Integer>();

		var queue = new ArrayDeque<QueueItem>();
		queue.add(new QueueItem(0, 0));

		while (!queue.isEmpty()) {
			var head = queue.poll();

			if (seen.contains(head.display())) {
				continue;
			}

			seen.add(head.display());

			if (head.depth() <= 3) {
				part1Values.add(head.display());	
			}

			for (Operation operation : this.operations) {
				queue.add(new QueueItem(
					head.depth() + 1,
					this.applyOperation(head.display(), operation)
				));
			}
		}

		this.part1 = part1Values.stream().reduce(0, Integer::sum);
		this.part2 = seen.stream().reduce(0, Integer::sum);
	}

	public void solveAndPrint() throws IOException {
		this.readFile();
		this.solve();

		System.out.printf("Part 1: %d\nPart 2: %d\n", this.part1, this.part2);
	}
}
