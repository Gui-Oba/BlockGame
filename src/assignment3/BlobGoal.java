package assignment3;

import java.awt.Color;

public class BlobGoal extends Goal{

	public BlobGoal(Color c) {
		super(c);
	}

	@Override
	public int score(Block board) {
		int score = 0;
		Color[][] boardArray = board.flatten();
		boolean[][] visited = new boolean[boardArray.length][boardArray.length];

		for (int i = 0; i < boardArray.length; i++) {
			for (int j = 0; j < boardArray[i].length; j++) {
				if (boardArray[i][j].equals(targetGoal) && !visited[i][j]) {
					int blobSize = undiscoveredBlobSize(i, j, boardArray, visited);
					score = Math.max(score, blobSize);
				}
			}
		}
		return score;
	}

	@Override
	public String description() {
		return "Create the largest connected blob of " + GameColors.colorToString(targetGoal) 
		+ " blocks, anywhere within the block";
	}

	public int undiscoveredBlobSize(int i, int j, Color[][] unitCells, boolean[][] visited) {
		int count = 0;

		if (i > unitCells.length || j > unitCells.length || i <0 || j<0)
			return 0;

		if (unitCells[i][j].equals(targetGoal) && !visited[i][j]) {
			visited[i][j] = true;
			count++;
			if (i < unitCells.length-1)
				count += undiscoveredBlobSize(i+1, j, unitCells, visited);
			if (i >0)
				count += undiscoveredBlobSize(i-1, j, unitCells, visited);
			if (j < unitCells.length-1)
				count += undiscoveredBlobSize(i, j+1, unitCells, visited);
			if (j > 0)
				count += undiscoveredBlobSize(i, j-1, unitCells, visited);
		}
		return count;
	}

}
