package Games;

public class LightUp {

    
	public LightUp(int[][] board) 
    {    	  	
    	solve(board);
    }
	
	/*
	 The goal is to place light bulbs on the board so that each white cell is illuminated.
	 A cell is illuminated by a light bulb if it is in the same row or column as the light bulb, and if there are no black cells between them.
	 No light bulb can illuminate another light bulb.
	 A number in a black cell indicates how many light bulbs directly touch a side of that cell.
	 
	 In this case:
	 0 = white cell
	 1-4 = black cell with numbers 1-4
	 5 = black cell with number 0
	 8 = black cell
	 
	 https://es.puzzle-light-up.com/
	 */
	
	private void solve(int[][] board)
	{
		int [][] a2iSolutionBoard = new int[board[0].length][board[1].length];
		int[][] a2iBeforeSolution;
		
		//OneTime Methods
		a2iSolutionBoard = a2iBlockClueCells(board, a2iSolutionBoard);
		a2iSolutionBoard = a2iClues0(board, a2iSolutionBoard);		

		
		while(!bSolved(board, a2iSolutionBoard))
		{	
			a2iBeforeSolution = new int[a2iSolutionBoard.length][a2iSolutionBoard[0].length];
			for (int i = 0; i < a2iSolutionBoard.length; i++)
			{
				a2iBeforeSolution[i] = a2iSolutionBoard[i].clone();
			}
			
			//Methods of Resolution		
			a2iSolutionBoard = a2iCheckCellsAroundClue(board, a2iSolutionBoard);
			a2iSolutionBoard = a2iOnlyWayToLight(board, a2iSolutionBoard);
			a2iSolutionBoard = a2iCheckBlockingBulbs(board, a2iSolutionBoard);
			
			//Last Resort Method
			if(bCompare(a2iBeforeSolution, a2iSolutionBoard))
			{
				a2iSolutionBoard = a2iFutureSight(board, a2iSolutionBoard);
			}			
		}
			
		
		for(int i = 0; i < board.length; i++)
		{
			System.out.println();
			for(int j = 0; j < board.length; j++)
			{
				System.out.print(a2iSolutionBoard[i][j]);
			}
		}
		System.out.println();
	}

	//OneTime Method ========================================================================= 

	//Blocks the cells where clues are
	private int[][] a2iBlockClueCells(int[][] board, int[][] a2iSolutionBoard) 
	{
		for(int iRow = 0; iRow < board[0].length; iRow++)
		{
			for(int iColumn = 0; iColumn < board.length; iColumn++)
			{
				if(board[iRow][iColumn] != 0)
				{
					a2iSolutionBoard[iRow][iColumn] = 8;
				}
			}
		}
		
		return a2iSolutionBoard;
	}

	//Block all cells around clues 0
	private int[][] a2iClues0(int[][] board, int[][] a2iSolutionBoard)
	{
		for(int iRow = 0; iRow < board[0].length; iRow++)
		{
			for(int iColumn = 0; iColumn < board.length; iColumn++)
			{
				if(board[iRow][iColumn] == 5)
				{
					if(iRow+1 < board.length)
					{
						a2iSolutionBoard[iRow+1][iColumn] = 8;
					}
					if(0 <= iRow-1)
					{
						a2iSolutionBoard[iRow-1][iColumn] = 8;
					}
					if(iColumn+1 < board[0].length)
					{
						a2iSolutionBoard[iRow][iColumn+1] = 8;
					}
					if(0 <= iColumn-1)
					{
						a2iSolutionBoard[iRow][iColumn-1] = 8;
					}
				}
			}
		}
		return a2iSolutionBoard;
	}

	
	//Methods of Resolution	=========================================================================
	
	//Checks for clues to see if there is only bulbs left around it or if all bulbs are complete, crosses the rest
	private int[][] a2iCheckCellsAroundClue(int[][] board, int[][] a2iSolutionBoard) 
	{
		for(int iRow = 0; iRow < board.length; iRow++)
		{
			for(int iColumn = 0; iColumn < board[0].length; iColumn++)
			{
				if(1 <= board[iRow][iColumn] && board[iRow][iColumn] <= 4)			
				{
					int iSpacesAround = iCountSpacesAround(board, a2iSolutionBoard, new int[] {iRow, iColumn});
					int iBulbsAround = iCountBulbsAround(board, a2iSolutionBoard, new int[] {iRow, iColumn});						
					
					if(iSpacesAround+iBulbsAround == board[iRow][iColumn])
					{
						if(iRow+1 < board.length && a2iSolutionBoard[iRow+1][iColumn] == 0)
						{
							a2iSolutionBoard = a2iPlaceBulb(new int[] {iRow+1, iColumn}, board, a2iSolutionBoard);
						}
						if(0 <= iRow-1 && a2iSolutionBoard[iRow-1][iColumn] == 0)
						{
							a2iSolutionBoard = a2iPlaceBulb(new int[] {iRow-1, iColumn}, board, a2iSolutionBoard);
						}
						if(iColumn+1 < board[0].length && a2iSolutionBoard[iRow][iColumn+1] == 0)
						{
							a2iSolutionBoard = a2iPlaceBulb(new int[] {iRow, iColumn+1}, board, a2iSolutionBoard);
						}
						if(0 <= iColumn-1 && a2iSolutionBoard[iRow][iColumn-1] == 0)
						{
							a2iSolutionBoard = a2iPlaceBulb(new int[] {iRow, iColumn-1}, board, a2iSolutionBoard);
						}	
					}
					
					
					if(iBulbsAround == board[iRow][iColumn])
					{
						if(iRow+1 < board.length && a2iSolutionBoard[iRow+1][iColumn] == 0)
						{
							a2iSolutionBoard[iRow+1][iColumn] = 8;
						}
						if(0 <= iRow-1 && a2iSolutionBoard[iRow-1][iColumn] == 0)
						{
							a2iSolutionBoard[iRow-1][iColumn] = 8;
						}
						if(iColumn+1 < board[0].length && a2iSolutionBoard[iRow][iColumn+1] == 0)
						{
							a2iSolutionBoard[iRow][iColumn+1] = 8;
						}
						if(0 <= iColumn-1 && a2iSolutionBoard[iRow][iColumn-1] == 0)
						{
							a2iSolutionBoard[iRow][iColumn-1] = 8;
						}	
					}					
				}
			}
		}
		
		return a2iSolutionBoard;
	}
	
	//Checks not illuminated cells to see if there is only one cell option that could illuminate them
	private int[][] a2iOnlyWayToLight(int[][] board, int[][] a2iSolutionBoard) 
	{
		int iPossibleBulbSpots;
		int[] aiBulbSpot;
		for(int iRow = 0; iRow < board.length; iRow++)
		{
			for(int iColumn = 0; iColumn < board[0].length; iColumn++)
			{
				//If original board (not solution current one) is clear and spot its currently not illuminated (not the same as crossed out)
				if(board[iRow][iColumn] == 0 && !bIsLighted(board, a2iSolutionBoard, new int[] {iRow, iColumn}))
				{										
					iPossibleBulbSpots = 0;
					aiBulbSpot = null;
					
					//checks row
					for(int iCheckColumn = 0; iCheckColumn < board[0].length; iCheckColumn++)
					{				
						if(a2iSolutionBoard[iRow][iCheckColumn] == 0 && bAreVisible(board, new int[][]{{iRow, iCheckColumn}, {iRow, iColumn}}))
						{
							aiBulbSpot = new int[] {iRow, iCheckColumn};
							iPossibleBulbSpots++;
						}
					}
					//check column
					for(int iCheckRow = 0; iCheckRow < board.length; iCheckRow++)
					{
						if(a2iSolutionBoard[iCheckRow][iColumn] == 0 && bAreVisible(board, new int[][]{{iCheckRow, iColumn}, {iRow, iColumn}}))
						{								
							//check to evade double bulb count on same cell (if the bull its on the unlighted cell itself)
							if(aiBulbSpot == null || (aiBulbSpot != null && !(aiBulbSpot[0] == iCheckRow && aiBulbSpot[1] == iColumn)))
							{
								aiBulbSpot = new int[] {iCheckRow, iColumn};
								iPossibleBulbSpots++;
							}
						}
					}
								
					
					if(iPossibleBulbSpots == 1)
					{
						a2iSolutionBoard = a2iPlaceBulb(new int[] {aiBulbSpot[0], aiBulbSpot[1]}, board, a2iSolutionBoard);
					}
				}
			}
		}
		return a2iSolutionBoard;
	}
	
	//Crosses out cells where a bulb would make a clue impossible (check corners of the clues)
	private int[][] a2iCheckBlockingBulbs(int[][] board, int[][] a2iSolutionBoard)
	{
		int iSpacesAround;
		int iBulbsAround;
		int iBlockedSpaces;
		
		for(int iRow = 0; iRow < board.length; iRow++)
		{
			for(int iColumn = 0; iColumn < board[0].length; iColumn++)
			{
				if(1 <= board[iRow][iColumn] && board[iRow][iColumn] <= 3)
				{
					iSpacesAround = iCountSpacesAround(board, a2iSolutionBoard, new int[] {iRow, iColumn});
					iBulbsAround = iCountBulbsAround(board, a2iSolutionBoard, new int[] {iRow, iColumn});
					
					//for every corner checks the 2 spot that could be blocked and checks if clue is still possible
					//up-left
					if(0 <= iRow-1 && 0 <= iColumn-1 && a2iSolutionBoard[iRow-1][iColumn-1] == 0)
					{
						iBlockedSpaces = 0;
						if(a2iSolutionBoard[iRow-1][iColumn] == 0)
						{
							iBlockedSpaces++;
						}
						if(a2iSolutionBoard[iRow][iColumn-1] == 0)
						{
							iBlockedSpaces++;
						}
						
						if(iSpacesAround-iBlockedSpaces < board[iRow][iColumn]-iBulbsAround)
						{
							a2iSolutionBoard[iRow-1][iColumn-1] = 8;
						}
					}
					
					//up-right
					if(0 <= iRow-1 && iColumn+1 < board[0].length && a2iSolutionBoard[iRow-1][iColumn+1] == 0)
					{
						iBlockedSpaces = 0;
						if(a2iSolutionBoard[iRow-1][iColumn] == 0)
						{
							iBlockedSpaces++;
						}
						if(a2iSolutionBoard[iRow][iColumn+1] == 0)
						{
							iBlockedSpaces++;
						}
						
						if(iSpacesAround-iBlockedSpaces < board[iRow][iColumn]-iBulbsAround)
						{
							a2iSolutionBoard[iRow-1][iColumn+1] = 8;
						}
					}
					
					//down-left
					if(iRow+1 < board.length && 0 <= iColumn-1 && a2iSolutionBoard[iRow+1][iColumn-1] == 0)
					{
						iBlockedSpaces = 0;
						if(a2iSolutionBoard[iRow][iColumn-1] == 0)
						{
							iBlockedSpaces++;
						}
						if(a2iSolutionBoard[iRow+1][iColumn] == 0)
						{
							iBlockedSpaces++;
						}
						
						if(iSpacesAround-iBlockedSpaces < board[iRow][iColumn]-iBulbsAround)
						{
							a2iSolutionBoard[iRow+1][iColumn-1] = 8;
						}
					}
					
					//down-right
					if(iRow+1 < board.length && iColumn+1 < board[0].length && a2iSolutionBoard[iRow+1][iColumn+1] == 0)
					{
						iBlockedSpaces = 0;
						if(a2iSolutionBoard[iRow][iColumn+1] == 0)
						{
							iBlockedSpaces++;
						}
						if(a2iSolutionBoard[iRow+1][iColumn] == 0)
						{
							iBlockedSpaces++;
						}
						
						if(iSpacesAround-iBlockedSpaces < board[iRow][iColumn]-iBulbsAround)
						{
							a2iSolutionBoard[iRow+1][iColumn+1] = 8;
						}
					}
				}
			}
		}
		
		return a2iSolutionBoard;
	}
	
	//Last Resort Method ========================================================================= 
    
	//Picks a location to add a bulb and creates a hypothetical solution until finishing puzzle or gets proven wrong
	private int[][] a2iFutureSight(int[][] board, int[][] a2iSolutionBoard)
	{
		int[][] a2iHypotheticalSolution = new int[a2iSolutionBoard.length][a2iSolutionBoard[0].length];
		for (int i = 0; i < a2iSolutionBoard.length; i++)
		{
			a2iHypotheticalSolution[i] = a2iSolutionBoard[i].clone();
		}	
		
		int[] aiHypotheticalBulbSpot = aiPickBulbSpot(board, a2iHypotheticalSolution);	
		a2iHypotheticalSolution = a2iPlaceBulb(aiHypotheticalBulbSpot, board, a2iHypotheticalSolution);
		
		boolean bMistaken = false;
		while(!bSolved(board, a2iHypotheticalSolution) && !bMistaken)
		{			
			int[][] a2iBeforeSolution = new int[a2iHypotheticalSolution.length][a2iHypotheticalSolution[0].length];
			for (int i = 0; i < a2iHypotheticalSolution.length; i++)
			{
				a2iBeforeSolution[i] = a2iHypotheticalSolution[i].clone();
			}	
						
			//Methods of Resolution							
			a2iHypotheticalSolution = a2iCheckCellsAroundClue(board, a2iHypotheticalSolution);
			a2iHypotheticalSolution = a2iOnlyWayToLight(board, a2iHypotheticalSolution);
			a2iHypotheticalSolution = a2iCheckBlockingBulbs(board, a2iHypotheticalSolution);
			
			//Last Resort Method
			if(bCompare(a2iBeforeSolution, a2iHypotheticalSolution))
			{
				a2iHypotheticalSolution = a2iFutureSight(board, a2iHypotheticalSolution);			
			}			
			
			if(!bCheckMistakes(board, a2iHypotheticalSolution))
			{
				a2iSolutionBoard[aiHypotheticalBulbSpot[0]][aiHypotheticalBulbSpot[1]] = 8;
				bMistaken = true;
			}
		}
		
		
		if(bMistaken)
		{
			return a2iSolutionBoard;
		}
		else
		{
			return a2iHypotheticalSolution;
		}
	}
	
	//Support Methods ============================================================================
	
	//Places Bulb and crosses cells
	private int[][] a2iPlaceBulb(int[] aiBulbSpot, int[][] board, int[][] a2iSolutionBoard)
	{
		a2iSolutionBoard[aiBulbSpot[0]][aiBulbSpot[1]] = 1;
		
		//checks column
		for(int iRow = 0; iRow < board.length; iRow++)
		{
			if(iRow != aiBulbSpot[0])			
			{
				if(board[iRow][aiBulbSpot[1]] == 0 && bAreVisible(board, new int[][] {{iRow, aiBulbSpot[1]}, {aiBulbSpot[0], aiBulbSpot[1]}}))
				{
					a2iSolutionBoard[iRow][aiBulbSpot[1]] = 8;
				}
			}
		}		
		
		//checks row
		for(int iColumn = 0; iColumn < board[0].length; iColumn++)
		{
			if(iColumn != aiBulbSpot[1])			
			{				
				if(board[aiBulbSpot[0]][iColumn] == 0 && bAreVisible(board, new int[][] {{aiBulbSpot[0], iColumn}, {aiBulbSpot[0], aiBulbSpot[1]}}))
				{
					a2iSolutionBoard[aiBulbSpot[0]][iColumn] = 8;
				}
			}
		}
			
		return a2iSolutionBoard;
	}
	
	private int iCountSpacesAround(int[][] board, int[][] a2iSolutionBoard, int[] aiSpot) 
	{
		int iSpacesAround = 0;
		if(aiSpot[0]+1 < board.length)
		{
			if(a2iSolutionBoard[aiSpot[0]+1][aiSpot[1]] == 0)
			{
				iSpacesAround++;
			}
		}
		if(0 <= aiSpot[0]-1)
		{
			if(a2iSolutionBoard[aiSpot[0]-1][aiSpot[1]] == 0)
			{
				iSpacesAround++;
			}
		}
		if(aiSpot[1]+1 < board[0].length)
		{
			if(a2iSolutionBoard[aiSpot[0]][aiSpot[1]+1] == 0)
			{
				iSpacesAround++;
			}
		}
		if(0 <= aiSpot[1]-1)
		{
			if(a2iSolutionBoard[aiSpot[0]][aiSpot[1]-1] == 0)
			{
				iSpacesAround++;
			}
		}	
		return iSpacesAround;
	}

	private int iCountBulbsAround(int[][]board, int[][] a2iSolutionBoard, int[] aiSpot) 
	{
		int iBulbsAround = 0;
		if(aiSpot[0]+1 < board.length)
		{
			if(a2iSolutionBoard[aiSpot[0]+1][aiSpot[1]] == 1)
			{
				iBulbsAround++;
			}
		}
		if(0 <= aiSpot[0]-1)
		{
			if(a2iSolutionBoard[aiSpot[0]-1][aiSpot[1]] == 1)
			{
				iBulbsAround++;
			}
		}
		if(aiSpot[1]+1 < board[0].length)
		{
			if(a2iSolutionBoard[aiSpot[0]][aiSpot[1]+1] == 1)
			{
				iBulbsAround++;
			}
		}
		if(0 <= aiSpot[1]-1)
		{
			if(a2iSolutionBoard[aiSpot[0]][aiSpot[1]-1] == 1)
			{
				iBulbsAround++;
			}
		}	
		return iBulbsAround;
	}

	//checks if 2 different spots are visible from one to the other with no black cells between them
	private boolean bAreVisible(int[][] board, int[][] a2iSpots)
	{		
		//spots on the same row
		if(a2iSpots[0][0] == a2iSpots[1][0])
		{
			int iMinorRow = 0;
			int iMajorRow = 1;
			if(a2iSpots[1][1] < a2iSpots[0][1])
			{
				iMinorRow = 1;
				iMajorRow = 0;
			}
			
			for(int iCheckCol = a2iSpots[iMinorRow][1]; iCheckCol <= a2iSpots[iMajorRow][1]; iCheckCol++)
			{
				if(board[a2iSpots[0][0]][iCheckCol] != 0)
				{
					return false;
				}
			}
			return true;
		}
		//spots on the same column
		else if(a2iSpots[0][1] == a2iSpots[1][1])
		{
			int iMinorCol = 0;
			int iMajorCol = 1;
			if(a2iSpots[1][0] < a2iSpots[0][0])
			{
				iMinorCol = 1;
				iMajorCol = 0;
			}
			
			for(int iCheckRow = a2iSpots[iMinorCol][0]; iCheckRow <= a2iSpots[iMajorCol][0]; iCheckRow++)
			{
				if(board[iCheckRow][a2iSpots[0][1]] != 0)
				{
					return false;
				}
			}
			return true;
		}
		else
		{
			return false;
		}
	}
	
	//checks if a cell is being illuminated
	private boolean bIsLighted(int[][] board, int[][] a2iSolutionBoard, int[] aiSpot)
	{
		//check spot row
		for(int iCheckColumn = 0; iCheckColumn < board[0].length; iCheckColumn++)
		{
			if(a2iSolutionBoard[aiSpot[0]][iCheckColumn] == 1 && bAreVisible(board, new int[][] {{aiSpot[0], iCheckColumn}, {aiSpot[0], aiSpot[1]}}))
			{
				return true;
			}
		}
		//check spot column
		for(int iCheckRow = 0; iCheckRow < board.length; iCheckRow++)
		{
			if(a2iSolutionBoard[iCheckRow][aiSpot[1]] == 1 && bAreVisible(board, new int[][] {{iCheckRow, aiSpot[1]}, {aiSpot[0], aiSpot[1]}}))
			{
				return true;
			}
		}
			
		return false;
	}
	
	//Compare 2 int[][]
	private boolean bCompare(int[][] a2iBeforeSolution, int[][] a2iSolutionBoard)
	{
		for(int iRow = 0; iRow < a2iSolutionBoard.length; iRow++)
		{
			for(int iColumn = 0; iColumn < a2iSolutionBoard[0].length; iColumn++)
			{
				if(a2iBeforeSolution[iRow][iColumn] != a2iSolutionBoard[iRow][iColumn])
				{
					return false;
				}
			}
		}
		return true;
	}
	
	private int[] aiPickBulbSpot(int[][] board, int[][] a2iHypotheticalSolution) 
	{
		for(int iRow = 0; iRow < board.length; iRow++)
		{
			for(int iColumn = 0; iColumn < board[0].length; iColumn++)
			{
				if(a2iHypotheticalSolution[iRow][iColumn] == 0)
				{
					return new int[] {iRow, iColumn};
				}
			}
		}		
		return null;
	}

	//there are 2 ways of losing, 2 bulbs lighting each other or having a not lighted inaccessible cell  //True = safe / False = mistaken
	private boolean bCheckMistakes(int[][] board, int[][] a2iHypotheticalSolution)
	{
		boolean bCanBeLighted;
		for(int iRow = 0; iRow < board.length; iRow++)
		{
			for(int iColumn = 0; iColumn < board[0].length; iColumn++)
			{
				if(a2iHypotheticalSolution[iRow][iColumn] == 1)
				{
					//temporarily removes bulb for checking if other bulb light the cell
					a2iHypotheticalSolution[iRow][iColumn] = 8;
					
					if(bIsLighted(board, a2iHypotheticalSolution, new int[] {iRow, iColumn}))
					{
						return false;
					}
					else
					{
						a2iHypotheticalSolution[iRow][iColumn] = 1;
					}
				}
				
				//search for bulb spots visible to the cell
				if(a2iHypotheticalSolution[iRow][iColumn] == 8 && board[iRow][iColumn] == 0 && !bIsLighted(board, a2iHypotheticalSolution, new int[] {iRow, iColumn}))
				{
					bCanBeLighted = false;
					
					//checks row
					for(int iCheckColumn = 0; iCheckColumn < board[0].length; iCheckColumn++)
					{
						if(a2iHypotheticalSolution[iRow][iCheckColumn] == 0 && bAreVisible(board, new int[][] {{iRow, iCheckColumn}, {iRow, iColumn}}))
						{
							bCanBeLighted = true;
						}
					}
					//checks column
					for(int iCheckRow = 0; iCheckRow < board.length; iCheckRow++)
					{
						if(a2iHypotheticalSolution[iCheckRow][iColumn] == 0 && bAreVisible(board, new int[][] {{iCheckRow, iColumn}, {iRow, iColumn}}))
						{
							bCanBeLighted = true;
						}
					}
					
					if(!bCanBeLighted)
					{
						return false;
					}
				}
			}
		}
		return true;
	}
	
	private boolean bSolved(int[][] board, int[][] a2iSolutionBoard) 
	{
		for(int iRow = 0; iRow < board.length; iRow++)
		{
			for(int iColumn = 0; iColumn < board[0].length; iColumn++)
			{
				if(board[iRow][iColumn] == 0 && !bIsLighted(board, a2iSolutionBoard, new int[] {iRow, iColumn}))
				{
					return false;
				}
			}
		}
		return true;
	}
	
	public static void main(String[] args)
	{		    			
		LightUp a = new LightUp(new int[][]   //7x7F  1,307,176
		{
			{0, 0, 0, 0, 0, 0, 0},
			{0, 0, 0, 0, 1, 0, 0},
			{0, 3, 0, 2, 0, 0, 0},
			{0, 0, 2, 8, 1, 0, 0},
			{0, 0, 0, 5, 0, 1, 0},
			{0, 0, 1, 0, 0, 0, 0},
			{0, 0, 0, 0, 0, 0, 0}
		});
		
		LightUp b = new LightUp(new int[][]   //7x7F  3,601,342
		{
			{8, 0, 0, 8, 0, 0, 8},
			{0, 4, 0, 0, 0, 1, 0},
			{0, 0, 0, 0, 0, 0, 0},
			{5, 0, 0, 0, 0, 0, 8},
			{0, 0, 0, 0, 0, 0, 0},
			{0, 8, 0, 0, 0, 2, 0},
			{8, 0, 0, 1, 0, 0, 2}
		});
		
		LightUp c = new LightUp(new int[][]   //10x10F  8,981,137
		{
			{1, 0, 0, 8, 5, 0, 0, 0, 0, 1},
			{0, 0, 0, 0, 1, 8, 0, 0, 0, 0},
			{0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
			{0, 0, 0, 0, 0, 2, 0, 0, 0, 8},
			{0, 2, 0, 1, 0, 0, 0, 0, 8, 8},
			{5, 5, 0, 0, 0, 0, 2, 0, 1, 0},
			{1, 0, 0, 0, 8, 0, 0, 0, 0, 0},
			{0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
			{0, 0, 0, 0, 5, 8, 0, 0, 0, 0},
			{1, 0, 0, 0, 0, 8, 8, 0, 0, 8}
		});
		
		LightUp d = new LightUp(new int[][]   //7x7D  4,265,283
		{
			{0, 0, 0, 8, 0, 0, 0},
			{0, 0, 0, 0, 1, 0, 0},
			{0, 1, 0, 0, 0, 0, 0},
			{1, 0, 0, 0, 0, 0, 3},
			{0, 0, 0, 0, 0, 2, 0},
			{0, 0, 1, 0, 0, 0, 0},
			{0, 0, 0, 5, 0, 0, 0}
		});
		
		LightUp e = new LightUp(new int[][]   //10x10D  3,069,222  1,385,731
		{
			{0, 2, 0, 0, 0, 0, 0, 8, 8, 0},
			{8, 0, 0, 2, 0, 0, 0, 0, 0, 8},
			{8, 0, 0, 8, 0, 0, 0, 0, 0, 0},
			{0, 0, 0, 0, 3, 0, 0, 1, 1, 0},
			{0, 0, 0, 0, 0, 0, 2, 0, 0, 0},
			{0, 0, 0, 1, 0, 0, 0, 0, 0, 0},
			{0, 8, 2, 0, 0, 8, 0, 0, 0, 0},
			{0, 0, 0, 0, 0, 0, 8, 0, 0, 5},
			{8, 0, 0, 0, 0, 0, 5, 0, 0, 8},
			{0, 1, 8, 0, 0, 0, 0, 0, 2, 0}
		});
		
		LightUp f = new LightUp(new int[][]   //25x25D  1,385,731
		{
			{8, 1, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 5, 0, 0, 0, 1, 0, 0, 8, 8, 8, 0, 8},
			{0, 8, 0, 0, 0, 0, 0, 0, 5, 0, 0, 8, 8, 0, 0, 8, 1, 8, 8, 0, 0, 0, 0, 8, 8},
			{8, 0, 8, 1, 0, 0, 0, 0, 0, 0, 0, 5, 0, 0, 0, 0, 0, 0, 0, 3, 0, 0, 2, 0, 0},
			{8, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 8, 0, 0, 0, 8, 8, 0, 0},
			{1, 0, 0, 0, 1, 0, 0, 0, 8, 8, 0, 3, 0, 0, 0, 2, 0, 0, 0, 8, 8, 0, 0, 0, 0},
			{0, 0, 8, 0, 8, 0, 8, 2, 0, 8, 8, 0, 8, 8, 0, 0, 8, 8, 0, 0, 0, 0, 0, 0, 1},
			{0, 8, 0, 0, 0, 0, 0, 0, 0, 0, 8, 2, 8, 0, 0, 0, 8, 0, 0, 5, 0, 0, 0, 0, 0},
			{2, 8, 0, 1, 0, 8, 0, 0, 0, 0, 0, 0, 0, 8, 0, 0, 0, 0, 0, 8, 0, 0, 0, 0, 0},
			{0, 1, 0, 0, 0, 8, 8, 0, 1, 0, 8, 0, 0, 0, 8, 0, 8, 0, 0, 0, 2, 0, 0, 8, 0},
			{0, 5, 0, 0, 5, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 8, 1, 0, 0, 0, 0},
			{0, 0, 0, 0, 0, 0, 0, 0, 5, 0, 8, 0, 0, 0, 3, 0, 5, 0, 8, 8, 0, 0, 0, 0, 0},
			{8, 0, 0, 0, 0, 8, 0, 8, 0, 0, 0, 0, 8, 0, 0, 0, 0, 0, 8, 0, 2, 0, 8, 5, 0},
			{0, 8, 0, 0, 0, 8, 5, 0, 0, 0, 0, 8, 0, 8, 0, 0, 0, 0, 2, 2, 0, 0, 0, 1, 0},
			{0, 2, 5, 0, 2, 0, 8, 0, 0, 0, 0, 0, 8, 0, 0, 0, 0, 8, 0, 1, 0, 0, 0, 0, 1},
			{0, 0, 0, 0, 0, 8, 8, 0, 8, 0, 1, 0, 0, 0, 2, 0, 8, 0, 0, 0, 0, 0, 0, 0, 0},
			{0, 0, 0, 0, 5, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 0, 8, 0},
			{0, 5, 0, 0, 2, 0, 0, 0, 8, 0, 8, 0, 0, 0, 8, 0, 8, 0, 2, 8, 0, 0, 0, 8, 0},
			{0, 0, 0, 0, 0, 8, 0, 0, 0, 0, 0, 5, 0, 0, 0, 0, 0, 0, 0, 8, 0, 8, 0, 8, 1},
			{0, 0, 0, 0, 0, 5, 0, 0, 8, 0, 0, 0, 8, 8, 8, 0, 0, 0, 0, 0, 0, 0, 0, 8, 0},
			{1, 0, 0, 0, 0, 0, 0, 2, 8, 0, 0, 1, 8, 0, 8, 5, 0, 8, 8, 0, 8, 0, 3, 0, 0},
			{0, 0, 0, 0, 8, 8, 0, 0, 0, 8, 0, 0, 0, 8, 0, 1, 1, 0, 0, 0, 8, 0, 0, 0, 8},
			{0, 0, 5, 5, 0, 0, 0, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 8, 0, 0, 8},
			{0, 0, 8, 0, 0, 8, 0, 0, 0, 0, 0, 0, 0, 8, 0, 0, 0, 0, 0, 0, 0, 1, 8, 0, 8},
			{1, 8, 0, 0, 0, 0, 8, 8, 5, 8, 0, 0, 2, 8, 0, 0, 5, 0, 0, 0, 0, 0, 0, 8, 0},
			{8, 0, 8, 1, 5, 0, 0, 8, 0, 0, 0, 8, 0, 0, 0, 0, 0, 0, 0, 1, 0, 0, 0, 8, 8},
		});
	}
}
