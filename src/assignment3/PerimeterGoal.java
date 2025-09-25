package assignment3;

import java.awt.Color;

public class PerimeterGoal extends Goal{

	public PerimeterGoal(Color c) {
		super(c);
	}

	@Override
	public int score(Block board) {
		int score = 0;
		Color[][] boardArray = board.flatten();

		int corner = boardArray.length-1;
		if (boardArray[0][0].equals(targetGoal))
			score ++;
		if (boardArray[0][corner].equals(targetGoal))
			score ++;
		if (boardArray[corner][0].equals(targetGoal))
			score ++;
		if (boardArray[corner][corner].equals(targetGoal))
			score ++;

		for (int i = 0; i < boardArray.length; i++) {
			for (int j = 0; j < boardArray[i].length; j++) {
				if (boardArray[i][j].equals(targetGoal) && (i == corner || j == corner || i == 0 || j ==0))
					score++;
			}
		}
		return score;
	}

	@Override
	public String description() {
		return "Place the highest number of " + GameColors.colorToString(targetGoal) 
		+ " unit cells along the outer perimeter of the board. Corner cell count twice toward the final score!";
	}

}
