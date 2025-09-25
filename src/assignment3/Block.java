package assignment3;

import java.util.ArrayList;
import java.util.Random;
import java.awt.Color;

public class Block {
	
	private int xCoord;
	private int yCoord;
	private int size; // height/width of the square
	private int level; // the root (outer most block) is at level 0
	private int maxDepth; 
	private Color color;
	private Block[] children; // {UR, UL, LL, LR}

	public static Random gen = new Random();
 
 
	/*
	 * These two constructors are here for testing purposes. 
	 */
	public Block() {}

	public Block(int x, int y, int size, int lvl, int maxD, Color c, Block[] subBlocks) {
		this.xCoord = x;
		this.yCoord = y;
		this.size = size;
		this.level = lvl;
		this.maxDepth = maxD;
		this.color = c;
		this.children = subBlocks;
	}
 
	/*
	 * Creates a random block given its level and a max depth. 
	 * 
	 * xCoord, yCoord, size, and highlighted should not be initialized
	 * (i.e. they will all be initialized by default)
	 */
	public Block(int lvl, int maxDepth) {

		if (lvl > maxDepth || maxDepth < 1 || lvl < 0)
			throw new IllegalArgumentException("Invalid numbers");
		else if (lvl == maxDepth) {
			this.color = GameColors.BLOCK_COLORS[gen.nextInt(4)];
			this.children = new Block[0];
			this.level = lvl;
			this.maxDepth = maxDepth;
		} else {
			double rng = gen.nextDouble();
			if (rng < Math.exp(-0.25 * lvl)) {
				this.children = new Block[]{new Block(lvl + 1, maxDepth), new Block(lvl + 1, maxDepth), new Block(lvl + 1, maxDepth), new Block(lvl + 1, maxDepth)};
				this.level = lvl;
				this.maxDepth = maxDepth;
			} else {
				this.color = GameColors.BLOCK_COLORS[gen.nextInt(4)];
				this.children = new Block[0];
				this.level = lvl;
				this.maxDepth = maxDepth;
			}
		}
	}

	/*
	  * Updates size and position for the block and all of its sub-blocks, while
	  * ensuring consistency between the attributes and the relationship of the 
	  * blocks. 
	  * 
	  *  The size is the height and width of the block. (xCoord, yCoord) are the 
	  *  coordinates of the top left corner of the block. 
	 */
	public void updateSizeAndPosition(int size, int xCoord, int yCoord) {

		if (size <= 0 || size % power(2, this.maxDepth - this.level) != 0)
			throw new IllegalArgumentException("Invalid input");
		this.size = size;
		this.xCoord = xCoord;
		this.yCoord = yCoord;

		if (this.children.length == 4) {
			this.children[1].updateSizeAndPosition(size / 2, xCoord, yCoord);
			this.children[0].updateSizeAndPosition(size / 2, xCoord + size / 2, yCoord);
			this.children[2].updateSizeAndPosition(size / 2, xCoord, yCoord + size / 2);
			this.children[3].updateSizeAndPosition(size / 2, xCoord + size / 2, yCoord + size / 2);
		}

	}

	private int power(int base, int exponent) {
		// Base case: any number to the power of 0 is 1
		if (exponent == 0) {
			return 1;
		}
		// Recursive case
		return base * power(base, exponent - 1);
	}
 
	/*
  	* Returns a List of blocks to be drawn to get a graphical representation of this block.
  	* 
  	* This includes, for each undivided Block:
  	* - one BlockToDraw in the color of the block
  	* - another one in the FRAME_COLOR and stroke thickness 3
  	* 
  	* Note that a stroke thickness equal to 0 indicates that the block should be filled with its color.
  	*  
  	* The order in which the blocks to draw appear in the list does NOT matter.
  	*/
	public ArrayList<BlockToDraw> getBlocksToDraw() {
		ArrayList<BlockToDraw> blocks = new ArrayList<BlockToDraw>();
		if (this.children.length == 0) {
			blocks.add(new BlockToDraw(this.color, this.xCoord, this.yCoord, this.size, 0));
			blocks.add(new BlockToDraw(GameColors.FRAME_COLOR, this.xCoord, this.yCoord, this.size, 3));
			return blocks;
		} else if (this.children.length == 4) {
			blocks.addAll(this.children[0].getBlocksToDraw());
			blocks.addAll(this.children[1].getBlocksToDraw());
			blocks.addAll(this.children[2].getBlocksToDraw());
			blocks.addAll(this.children[3].getBlocksToDraw());
			return blocks;
		}
		return null;
	}

	/*
	 * This method is provided and you should NOT modify it. 
	 */
	public BlockToDraw getHighlightedFrame() {
		return new BlockToDraw(GameColors.HIGHLIGHT_COLOR, this.xCoord, this.yCoord, this.size, 5);
	}

	/*
	 * Return the Block within this Block that includes the given location
	 * and is at the given level. If the level specified is lower than 
	 * the lowest block at the specified location, then return the block 
	 * at the location with the closest level value.
	 * 
	 * The location is specified by its (x, y) coordinates. The lvl indicates 
	 * the level of the desired Block. Note that if a Block includes the location
	 * (x, y), and that Block is subdivided, then one of its sub-Blocks will 
	 * contain the location (x, y) too. This is why we need lvl to identify 
	 * which Block should be returned. 
	 * 
	 * Input validation: 
	 * - this.level <= lvl <= maxDepth (if not throw exception)
	 * - if (x,y) is not within this Block, return null.
	 */
	public Block getSelectedBlock(int x, int y, int lvl) {

		Block block = null;

		if (this.level > lvl || lvl > this.maxDepth)
			throw new IllegalArgumentException("Invalid input");
		else if ((x > this.size || y > this.size || y < yCoord || x < xCoord) && this.level == 0)
			return null;
		else if (this.level == lvl || this.children.length == 0)
			return this;
		else {
			boolean UR = (x >= xCoord + size / 2 && x < xCoord + size && y >= yCoord && y < yCoord + size / 2);
			boolean UL = (x >= xCoord && x < xCoord + size / 2 && y >= yCoord && y < yCoord + size / 2);
			boolean LL = (x >= xCoord && x < xCoord + size / 2 && y >= yCoord + size / 2 && y < yCoord + size);
			boolean LR = (x >= xCoord + size / 2 && x < xCoord + size && y >= yCoord + size / 2 && y < yCoord + size);

			if (UR)
				block = this.children[0].getSelectedBlock(x, y, lvl);
			if (UL)
				block = this.children[1].getSelectedBlock(x, y, lvl);
			if (LL)
				block = this.children[2].getSelectedBlock(x, y, lvl);
			if (LR)
				block = this.children[3].getSelectedBlock(x, y, lvl);

			return block;
		}
	}

	/*
	 * Swaps the child Blocks of this Block. 
	 * If input is 1, swap vertically. If 0, swap horizontally. 
	 * If this Block has no children, do nothing. The swap 
	 * should be propagate, effectively implementing a reflection
	 * over the x-axis or over the y-axis.
	 * 
	 */
	public void reflect(int direction) {
		if (!(direction == 1 || direction == 0))
			throw new IllegalArgumentException("Invalid input");
		if (this.children.length == 0)
			return;

		for (Block child : this.children)
			child.reflect(direction);

		//Reflected over x-axis
		if (direction == 0) {
			Block temp = children[1];
			children[1] = children[2];
			children[2] = temp;

			temp = children[0];
			children[0] = children[3];
			children[3] = temp;
		} else {
			Block temp = children[1];
			children[1] = children[0];
			children[0] = temp;

			temp = children[2];
			children[2] = children[3];
			children[3] = temp;
		}
		this.updateSizeAndPosition(this.size, this.xCoord, this.yCoord);
	}


	/*
	 * Rotate this Block and all its descendants. 
	 * If the input is 1, rotate clockwise. If 0, rotate 
	 * counterclockwise. If this Block has no children, do nothing.
	 */
	public void rotate(int direction) {
		if (!(direction == 1 || direction == 0))
			throw new IllegalArgumentException("Invalid input");
		if (this.children.length == 0)
			return;

		for (Block child : this.children)
			child.rotate(direction);

		//Rotate clockwise
		if (direction == 1) {
			Block temp = children[0];
			children[0] = children[1];
			children[1] = children[2];
			children[2] = children[3];
			children[3] = temp;
		}
		else {
			Block temp = children[0];
			children[0] = children[3];
			children[3] = children[2];
			children[2] = children[1];
			children[1] = temp;
		}

		this.updateSizeAndPosition(this.size, this.xCoord, this.yCoord);
	}

	/*
	 * Smash this Block.
	 * 
	 * If this Block can be smashed,
	 * randomly generate four new children Blocks for it.  
	 * (If it already had children Blocks, discard them.)
	 * Ensure that the invariants of the Blocks remain satisfied.
	 * 
	 * A Block can be smashed iff it is not the top-level Block 
	 * and it is not already at the level of the maximum depth.
	 * 
	 * Return True if this Block was smashed and False otherwise.
	 * 
	 */
	public boolean smash() {
		if (level < maxDepth && level > 0) {
			this.children = new Block[]{new Block(level + 1, maxDepth), new Block(level + 1, maxDepth),
					new Block(level + 1, maxDepth), new Block(level + 1, maxDepth)};

			int childSize = size / 2;

			children[0].updateSizeAndPosition(childSize, xCoord + childSize, yCoord);         // Upper-right
			children[1].updateSizeAndPosition(childSize, xCoord, yCoord);                    // Upper-left
			children[2].updateSizeAndPosition(childSize, xCoord, yCoord + childSize);        // Lower-left
			children[3].updateSizeAndPosition(childSize, xCoord + childSize, yCoord + childSize); // Lower-right

			color = null;

			return true;
		}
			return false;
	}

	/*
	 * Return a two-dimensional array representing this Block as rows and columns of unit cells.
	 * 
	 * Return and array arr where, arr[i] represents the unit cells in row i, 
	 * arr[i][j] is the color of unit cell in row i and column j.
	 * 
	 * arr[0][0] is the color of the unit cell in the upper left corner of this Block.
	 */
	public Color[][] flatten() {

		int unitLength = power(2, maxDepth - level);
		Color[][] board = new Color[unitLength][unitLength];

		fillArray(board, 0, 0, unitLength);
		return board;
	}

	private void fillArray(Color[][] board, int topX, int topY, int size) {
		if (children.length == 0) {
			for (int i = topY; i < topY + size; i++) {
				for (int j = topX; j < topX + size; j++) {
					board[i][j] = this.color;
				}
			}
		} else {
			children[0].fillArray(board, topX + size / 2, topY, size / 2);
			children[1].fillArray(board, topX, topY, size / 2);
			children[2].fillArray(board, topX, topY + size / 2, size / 2);
			children[3].fillArray(board, topX + size / 2, topY + size / 2, size / 2);
		}
	}


			// These two get methods have been provided. Do NOT modify them.
	public int getMaxDepth() {
		return this.maxDepth;
	}
 
	public int getLevel() {
		return this.level;
	}


	/*
	 * The next 5 methods are needed to get a text representation of a block. 
	 * You can use them for debugging. You can modify these methods if you wish.
	 */
	public String toString() {
		return String.format("pos=(%d,%d), size=%d, level=%d", this.xCoord, this.yCoord, this.size, this.level);
	}

	public void printBlock() {
		this.printBlockIndented(0);
	}

	private void printBlockIndented(int indentation) {
		String indent = "";
		for (int i=0; i<indentation; i++) {
			indent += "\t";
		}

		if (this.children.length == 0) {
			// it's a leaf. Print the color!
			String colorInfo = GameColors.colorToString(this.color) + ", ";
			System.out.println(indent + colorInfo + this);   
		} 
		else {
			System.out.println(indent + this);
			for (Block b : this.children)
				b.printBlockIndented(indentation + 1);
		}
	}
 
	private static void coloredPrint(String message, Color color) {
		System.out.print(GameColors.colorToANSIColor(color));
		System.out.print(message);
		System.out.print(GameColors.colorToANSIColor(Color.WHITE));
	}

	public void printColoredBlock(){
		Color[][] colorArray = this.flatten();
		for (Color[] colors : colorArray) {
			for (Color value : colors) {
				String colorName = GameColors.colorToString(value).toUpperCase();
				if(colorName.length() == 0){
					colorName = "\u2588";
				}
				else{
					colorName = colorName.substring(0, 1);
				}
				coloredPrint(colorName, value);
			}
			System.out.println();
		}
	}

	public static void main(String[] args){

//		Block blic1 = new Block(8, 8, 4, 2, 2, Color.RED, new Block[0]);
//		Block blic2 = new Block(12, 8, 4, 2, 2, Color.BLUE, new Block[0]);
//		Block blic3 = new Block(8, 12, 4, 2, 2, Color.YELLOW, new Block[0]);
//		Block blic4 = new Block(12, 12, 4, 2, 2, Color.BLUE, new Block[0]);
//		Block bluc1 = new Block(0, 0, 8, 1, 2, Color.RED, new Block[0]);
//		Block bluc2 = new Block(8, 0, 8, 1, 2, Color.GREEN, new Block[0]);
//		Block bluc3 = new Block(0, 8, 8, 1, 2, Color.YELLOW, new Block[0]);
//
//		Block[] kids = new Block[]{blic1, blic2, blic3, blic4};
//
//		Block bluc4 = new Block(8, 8, 8, 1, 2, null, kids);
//
//		Block[] subs = new Block[]{bluc1, bluc2, bluc3, bluc4};
//
//		Block bloke = new Block(0, 0, 16, 0, 2, null, subs);
//
//		bloke.printBlock();

//		Block blockDepth2 = new Block(0,2);
//		blockDepth2.updateSizeAndPosition(16, 0, 0);
//		blockDepth2.printBlock();

		Block blockDepth3 = new Block(0,2);
		blockDepth3.updateSizeAndPosition(16, 0, 0);
		//blockDepth3.printBlock();
		Block b1 = blockDepth3.getSelectedBlock(2, 5, 2);
		b1.printBlock();
		blockDepth3.printColoredBlock();

	}
}