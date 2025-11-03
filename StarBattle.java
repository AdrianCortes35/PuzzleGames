package Games;

import java.util.ArrayList;
import java.util.List;

public class StarBattle {
	
    public StarBattle(int[][] board) 
    {
    	solve(board);
    }
    
    /*
	The rules of Star Battle are simple:
	You must place stars on the grid according to the rules:
	- 2 stars cannot be adjacent horizontally, vertically, or diagonally.
	- For 1★ puzzles, you must place 1 star in each row, column, and block.
	
	https://es.puzzle-star-battle.com/
     */
    
    private void solve(int[][] board) 
    {
		int [][] a2iSolutionBoard = new int[board[0].length][board[1].length];
		
		int iStars = 0;
		while(iStars < board.length)
		{
			int[][] a2iBeforeSolution = new int[a2iSolutionBoard.length][a2iSolutionBoard[0].length];
			for (int i = 0; i < a2iSolutionBoard.length; i++)
			{
				a2iBeforeSolution[i] = a2iSolutionBoard[i].clone();
			}
			
			//Methods of Resolution					
			a2iSolutionBoard = a2iBlockOtherBlocks(board, a2iSolutionBoard);			
			a2iSolutionBoard = a2iBlocksOffCombiningLines(board, a2iSolutionBoard);			
			a2iSolutionBoard = a2iPlaceStarts(board, a2iSolutionBoard);			
			
			//Last Resort Method
			if(bCompare(a2iBeforeSolution, a2iSolutionBoard))
			{
				a2iSolutionBoard = a2iFutureSight(board, a2iSolutionBoard);
			}

			iStars = iCountStars(a2iSolutionBoard);		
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

	//Checks every square and crosses every square that entirely blocks another block
	private int[][] a2iBlockOtherBlocks(int[][] board, int[][] a2iSolutionBoard) 
	{
		for(int iRow = 0; iRow < board.length; iRow++)
		{
			for(int iColumn = 0; iColumn < board[0].length; iColumn++)
			{				
				if(a2iSolutionBoard[iRow][iColumn] != 8)
				{
					for(int iBlock = 1; iBlock <= board.length; iBlock++)
					{
						if(iBlock != board[iRow][iColumn])
						{
							boolean bBlockEntirelyBlocked  = true;
							for(int iRow2 = 0; iRow2 < board.length; iRow2++)
							{
								for(int iColumn2 = 0; iColumn2 < board[0].length; iColumn2++)
								{
									if(iBlock != board[iRow][iColumn] && iBlock == board[iRow2][iColumn2])
									{										
										if(iRow2 != iRow &&
											iColumn2 != iColumn &&
											!(Math.abs(iRow2-iRow) == 1 && Math.abs(iColumn2-iColumn) == 1) &&
											(a2iSolutionBoard[iRow2][iColumn2] == 0 || a2iSolutionBoard[iRow2][iColumn2] == 1))
										{
											bBlockEntirelyBlocked = false;
											iColumn2 = board[0].length;
										}							
									}
								}
							}
												
							if(bBlockEntirelyBlocked)
							{
								a2iSolutionBoard[iRow][iColumn] = 8;
								iBlock = board.length+1;
							}
						}
					}
				}
			}
		}
		return a2iSolutionBoard;
	}

	//Substituted by a2iBlocksOfCombiningLines
	//If there is only one block in any line all the parts of the block outside that line are crossed
    private int[][] a2iOnlyBlockInLine(int[][] board, int[][] a2iSolutionBoard) 
    {    	
    	//Row
    	for(int iRow = 0; iRow < board.length; iRow++)
		{
    		int iFirstBlockOnLine = 0;
    		boolean bOnlyBlock = true;
    		for(int iColumn = 0; iColumn < board[0].length; iColumn++)
    		{
				if(a2iSolutionBoard[iRow][iColumn] != 8)
				{
					if(iFirstBlockOnLine == 0)
					{
						iFirstBlockOnLine = board[iRow][iColumn];
					}
					else
					{
						if(board[iRow][iColumn] != iFirstBlockOnLine)
						{
							bOnlyBlock = false;
						}
					}
				}
			}
    		
    		if(bOnlyBlock)
    		{
    			for(int iRow2 = 0; iRow2 < board.length; iRow2++)
    			{
    				for(int iColumn2 = 0; iColumn2 < board[0].length; iColumn2++)
    	    		{
    					if(board[iRow2][iColumn2] == iFirstBlockOnLine && iRow2 != iRow)
    					{
    						a2iSolutionBoard[iRow2][iColumn2] = 8;
    					}
    				}
    			}
    		}
		}
    	
    	
    	//Column
    	for(int iColumn = 0; iColumn < board[0].length; iColumn++)
		{
    		int iFirstBlockOnLine = 0;
    		boolean bOnlyBlock = true;
    		for(int iRow = 0; iRow < board.length; iRow++)
    		{
				if(a2iSolutionBoard[iRow][iColumn] != 8)
				{
					if(iFirstBlockOnLine == 0)
					{
						iFirstBlockOnLine = board[iRow][iColumn];
					}
					else
					{
						if(board[iRow][iColumn] != iFirstBlockOnLine)
						{
							bOnlyBlock = false;
						}
					}
				}
			}
    		
    		if(bOnlyBlock)
    		{
    			for(int iRow2 = 0; iRow2 < board.length; iRow2++)
    			{
    				for(int iColumn2 = 0; iColumn2 < board[0].length; iColumn2++)
    	    		{
    					if(board[iRow2][iColumn2] == iFirstBlockOnLine && iColumn2 != iColumn)
    					{
    						a2iSolutionBoard[iRow2][iColumn2] = 8;
    					}
    				}
    			}
    		}
		}
		
		return a2iSolutionBoard;
	}
	
    //Combining any set of rows/column (only one orientation), if there is the same number of blocks as the number of
    //lines that are being combined it means that any square inside that blocks but outside the lines are crossed out
    //(If there is less blocks than lines solution is wrong)
    private int[][] a2iBlocksOffCombiningLines(int [][] board, int[][] a2iSolutionBoard)
    {
    	boolean bRows = true;
    	for(int iCombSize = 1; iCombSize <= board.length-1; iCombSize++)
    	{
    		List<Integer> liLinesCombined = new ArrayList<>();
    		for(int iFirstComb = 0; iFirstComb < iCombSize; iFirstComb++)
    		{
    			liLinesCombined.add(iFirstComb);
    		}
    		
    		a2iSolutionBoard = a2iCheckLineComb(a2iSolutionBoard, board, liLinesCombined, bRows);
    		
    		//Goes through every combination of lines
    		while(!bLastComb(liLinesCombined, board.length))
    		{  			
    			//Next Combination
    			for(int iNextComb = liLinesCombined.size()-1; 0 <= iNextComb; iNextComb--)
    			{
    				while(liLinesCombined.get(iNextComb) != board.length-(liLinesCombined.size()-iNextComb))
    				{
    					liLinesCombined.set(iNextComb, liLinesCombined.get(iNextComb)+1);
    					
    					//Resets subsequent numbers until they equal (lastNumber - TheirBackwardsPosition)
    					if(iNextComb != liLinesCombined.size()-1)
    					{
	    					for(int iResetNumb = iNextComb+1; iResetNumb < liLinesCombined.size(); iResetNumb++)
	    					{
	    						liLinesCombined.set(iResetNumb, liLinesCombined.get(iNextComb)+(iResetNumb-iNextComb));
	    					}
	    						    							
	    					iNextComb = liLinesCombined.size()-1;
    					}
    		    		
    		    		a2iSolutionBoard = a2iCheckLineComb(a2iSolutionBoard, board, liLinesCombined, bRows);
    				}  				
    			}
    		} 
    		
    		//Repeat for columns
    		if(bRows && iCombSize == board.length-1)
    		{
    			iCombSize = 0;
    			bRows = false;
    		}
    	}
     	
		return a2iSolutionBoard;
    }

    //Compare number of blocks and lines, if they match crossed out the part of the block outside the lines
	private int[][] a2iCheckLineComb(int[][] a2iSolutionBoard, int[][] board, List<Integer> liLinesCombined, boolean bRows) 
	{
		if(bRows)
		{
			List<Integer> liBlocksInLine = new ArrayList<>();
			for(int iRow = 0; iRow < liLinesCombined.size(); iRow++)
			{
				for(int iColumn = 0; iColumn < board[0].length; iColumn++)
				{
					if((a2iSolutionBoard[liLinesCombined.get(iRow)][iColumn] == 0 || a2iSolutionBoard[liLinesCombined.get(iRow)][iColumn] == 1) && !liBlocksInLine.contains(board[liLinesCombined.get(iRow)][iColumn]))
					{
						liBlocksInLine.add(board[liLinesCombined.get(iRow)][iColumn]);
					}
				}
			}
			
			if(liLinesCombined.size() == liBlocksInLine.size())
			{				
				for(int iRow = 0; iRow < board.length; iRow++)
	    		{
					for(int iColumn = 0; iColumn < board[0].length; iColumn++)
	        		{
						if(liBlocksInLine.contains(board[iRow][iColumn]) && !liLinesCombined.contains(iRow))
						{
							a2iSolutionBoard[iRow][iColumn] = 8;
						}
	        		}
	    		}
			}
		}
		else
		{
			List<Integer> liBlocksInLine = new ArrayList<>();
			for(int iColumn = 0; iColumn < liLinesCombined.size(); iColumn++)
			{
				for(int iRow = 0; iRow < board.length; iRow++)
				{
					if((a2iSolutionBoard[iRow][liLinesCombined.get(iColumn)] == 0 || a2iSolutionBoard[iRow][liLinesCombined.get(iColumn)] == 1) && !liBlocksInLine.contains(board[iRow][liLinesCombined.get(iColumn)]))
					{
						liBlocksInLine.add(board[iRow][liLinesCombined.get(iColumn)]);
					}
				}
			}
			
			if(liLinesCombined.size() == liBlocksInLine.size())
			{
				for(int iColumn = 0; iColumn < board[0].length; iColumn++)
	    		{
					for(int iRow = 0; iRow < board.length; iRow++)
	        		{
						if(liBlocksInLine.contains(board[iRow][iColumn]) && !liLinesCombined.contains(iColumn))
						{
							a2iSolutionBoard[iRow][iColumn] = 8;
						}
	        		}
	    		}
			}
		}
		
		return a2iSolutionBoard;
	}	
	
	//Places stars when there is only one spot on the group, row or column and blocks the corresponding squares
    private int[][] a2iPlaceStarts(int[][] board, int[][] a2iSolutionBoard)
    {
    	//Block
		for(int iBlock = 1; iBlock <= board.length; iBlock++)
		{
			int iPosibbleSpots = 0;
			int[] aiStarSpot = new int[2];
	    	for(int iRow = 0; iRow < board.length; iRow++)
			{
				for(int iColumn = 0; iColumn < board[0].length; iColumn++)
				{
					if(board[iRow][iColumn] == iBlock && a2iSolutionBoard[iRow][iColumn] != 8)
					{
						iPosibbleSpots++;
						aiStarSpot = new int[]{iRow, iColumn};
					}
				}
			}
	    	
	    	if(iPosibbleSpots == 1)
	    	{ 		
	    		for(int iRow = 0; iRow < board.length; iRow++)
				{
					for(int iColumn = 0; iColumn < board[0].length; iColumn++)
					{
						if(iRow == aiStarSpot[0] || 
								iColumn == aiStarSpot[1] || 
								(Math.abs(aiStarSpot[0]-iRow) == 1 && Math.abs(aiStarSpot[1]-iColumn) == 1) ||
								board[iRow][iColumn] == board[aiStarSpot[0]][aiStarSpot[1]])
						{
							a2iSolutionBoard[iRow][iColumn] = 8;
						}									
					}
				}	    		
	    		a2iSolutionBoard[aiStarSpot[0]][aiStarSpot[1]] = 1;
	    	}
		}	
		
		//Row
		for(int iRow = 0; iRow < board.length; iRow++)
		{
			int iPosibbleSpots = 0;
			int[] aiStarSpot = new int[2];
			for(int iColumn = 0; iColumn < board[0].length; iColumn++)
			{
				if(a2iSolutionBoard[iRow][iColumn] != 8)
				{
					iPosibbleSpots++;
					aiStarSpot = new int[]{iRow, iColumn};
				}
			}
			
	    	
	    	if(iPosibbleSpots == 1)
	    	{ 		
				for(int iColumn = 0; iColumn < board[0].length; iColumn++)
				{
					if(iRow == aiStarSpot[0] ||
							iColumn == aiStarSpot[1] || 
							(Math.abs(aiStarSpot[0]-iRow) == 1 && Math.abs(aiStarSpot[1]-iColumn) == 1) ||
							board[iRow][iColumn] == board[aiStarSpot[0]][aiStarSpot[1]])
					{
						a2iSolutionBoard[iRow][iColumn] = 8;
					}									
				}
		    	a2iSolutionBoard[aiStarSpot[0]][aiStarSpot[1]] = 1;
			}
		}	
		
		//Column
		for(int iColumn = 0; iColumn < board[0].length; iColumn++)
		{
			int iPosibbleSpots = 0;
			int[] aiStarSpot = new int[2];
			for(int iRow = 0; iRow < board.length; iRow++)
			{
				if(a2iSolutionBoard[iRow][iColumn] != 8)
				{
					iPosibbleSpots++;
					aiStarSpot = new int[]{iRow, iColumn};
				}
			}
			
	    	
	    	if(iPosibbleSpots == 1)
	    	{ 		
				for(int iRow = 0; iRow < board.length; iRow++)
				{
					if(iRow == aiStarSpot[0] ||
							iColumn == aiStarSpot[1] ||
							(Math.abs(aiStarSpot[0]-iRow) == 1 && Math.abs(aiStarSpot[1]-iColumn) == 1) ||
							board[iRow][iColumn] == board[aiStarSpot[0]][aiStarSpot[1]])
					{
						a2iSolutionBoard[iRow][iColumn] = 8;
					}									
				}
		    	a2iSolutionBoard[aiStarSpot[0]][aiStarSpot[1]] = 1;
			}
		}
			
		return a2iSolutionBoard;
	}
    
    
    //Last Resort Method ========================================================================= 
    
	//Picks a location to add a star and creates a hypothetical solution until finishing puzzle or gets proven wrong
	private int[][] a2iFutureSight(int[][] board, int[][] a2iSolutionBoard)
	{			
		int[][] a2iHypotheticalSolution = new int[a2iSolutionBoard.length][a2iSolutionBoard[0].length];
		for (int i = 0; i < a2iSolutionBoard.length; i++)
		{
			a2iHypotheticalSolution[i] = a2iSolutionBoard[i].clone();
		}			
				
		int[] aiHypotheticalStarSpot = aiPickStarSpot(board, a2iHypotheticalSolution);	
		a2iHypotheticalSolution = a2iPlaceStar(board, aiHypotheticalStarSpot, a2iHypotheticalSolution);
		
		int iStars = 0;
		boolean bMistaken = false;
		while(iStars < board.length && !bMistaken)
		{			
			int[][] a2iBeforeSolution = new int[a2iHypotheticalSolution.length][a2iHypotheticalSolution[0].length];
			for (int i = 0; i < a2iHypotheticalSolution.length; i++)
			{
				a2iBeforeSolution[i] = a2iHypotheticalSolution[i].clone();
			}	
						
			//Methods of Resolution				
			a2iHypotheticalSolution = a2iBlockOtherBlocks(board, a2iHypotheticalSolution);				
			a2iHypotheticalSolution = a2iOnlyBlockInLine(board, a2iHypotheticalSolution);	
			a2iHypotheticalSolution = a2iPlaceStarts(board, a2iHypotheticalSolution);	
			
			//Last Resort Method
			if(bCompare(a2iBeforeSolution, a2iHypotheticalSolution))
			{
				a2iHypotheticalSolution = a2iFutureSight(board, a2iHypotheticalSolution);			
			}			
			
			if(!bCheckMistakes(board, a2iHypotheticalSolution))
			{
				a2iSolutionBoard[aiHypotheticalStarSpot[0]][aiHypotheticalStarSpot[1]] = 8;
				bMistaken = true;
			}
			else
			{
				iStars = iCountStars(a2iHypotheticalSolution);	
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

	//Support Methods =============================================================================

	private int iCountStars(int[][] a2iSolutionBoard) 
	{
		int iStars = 0;
		for(int iRow = 0; iRow < a2iSolutionBoard.length; iRow++)
		{
			for(int iColumn = 0; iColumn < a2iSolutionBoard[0].length; iColumn++)
			{
				if(a2iSolutionBoard[iRow][iColumn] == 1)
				{
					iStars++;
				}
			}
		}
		
		return iStars;
	}
	
	//Compare 2 int[][]
	private boolean bCompare(int[][] a2iBeforeSolution, int[][] a2iSolutionBoard)
	{
		for(int iRow = 0; iRow < a2iBeforeSolution.length; iRow++)
		{
			for(int iColumn = 0; iColumn < a2iBeforeSolution[0].length; iColumn++)
			{
				if(a2iBeforeSolution[iRow][iColumn] != a2iSolutionBoard[iRow][iColumn])
				{
					return false;
				}
			}
		}
		return true;
	}
	
	//Checks for fully covered blocks, rows or columns on the Hypothetical solution   //True = safe / False = mistaken
    private boolean bCheckMistakes(int[][] board, int[][] a2iHypotheticalSolution)
    {
    	//Block
    	for(int iBlock = 1; iBlock <= board.length; iBlock++)
		{
    		boolean bBlockSafe = false;
	    	for(int iRow = 0; iRow < board.length; iRow++)
			{
				for(int iColumn = 0; iColumn < board[0].length; iColumn++)
				{
					if(board[iRow][iColumn] == iBlock)
					{
						if(a2iHypotheticalSolution[iRow][iColumn] != 8)
						{
							bBlockSafe = true;
							
							iRow = board.length;
							iColumn = board[0].length;
						}
					}
				}
			}
	    	
	    	if(!bBlockSafe)
	    	{
	    		return false;
	    	}
		}
    	
    	
    	//Row
    	for(int iRow = 0; iRow < board.length; iRow++)
		{
    		boolean bRowSafe = false;
			for(int iColumn = 0; iColumn < board[0].length; iColumn++)
			{
				if(a2iHypotheticalSolution[iRow][iColumn] != 8)
				{
					bRowSafe = true;
						
					iColumn = board[0].length;
				}
			}
	    	
	    	if(!bRowSafe)
	    	{
	    		return false;
	    	}
		}
    	

    	//Column
    	for(int iColumn = 0; iColumn < board[0].length; iColumn++)
		{
    		boolean bColumnSafe = false;
			for(int iRow = 0; iRow < board.length; iRow++)
			{
				if(a2iHypotheticalSolution[iRow][iColumn] != 8)
				{
					bColumnSafe = true;
						
					iRow = board[0].length;
				}
			}
	    	
	    	if(!bColumnSafe)
	    	{
	    		return false;
	    	}
		}
    	
		return true;
	}
    
    //Picks the first free spot to place a star
	private int[] aiPickStarSpot(int[][] board, int[][] a2iHypotheticalSolution)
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
    
    //Forcefully place a star
	private int[][] a2iPlaceStar(int[][] board, int[] aiHypotheticalStarSpot, int[][] a2iHypotheticalSolution) 
	{		
		for(int iRow = 0; iRow < board.length; iRow++)
		{
			for(int iColumn = 0; iColumn < board[0].length; iColumn++)
			{
				if(aiHypotheticalStarSpot[0] == iRow || 
						aiHypotheticalStarSpot[1] == iColumn || 
						(Math.abs(iRow-aiHypotheticalStarSpot[0]) == 1 && Math.abs(iColumn-aiHypotheticalStarSpot[1]) == 1) ||
						board[aiHypotheticalStarSpot[0]][aiHypotheticalStarSpot[1]] == board[iRow][iColumn])
				{
					a2iHypotheticalSolution[iRow][iColumn] = 8;
				}
			}
		}		
		a2iHypotheticalSolution[aiHypotheticalStarSpot[0]][aiHypotheticalStarSpot[1]] = 1;
		
		return a2iHypotheticalSolution;
	}
	
	//Checks if its the last combination of lines 
	private boolean bLastComb(List<Integer> liRowsCombined, int iBoardSize)
	{
		for(int iListPos = liRowsCombined.size()-1; 0 <= iListPos; iListPos--)
		{
			if(liRowsCombined.get(iListPos) != iBoardSize-(liRowsCombined.size()-iListPos)) 
			{
				return false;
			}
		}
		
		return true;
	}

 
	
	public static void main(String[] args)
	{		    	
    	/*StarBattle anomaly = new StarBattle(new int[][]
		{
			{1, 1, 1, 1, 1, 1, 2, 2},
			{1, 3, 1, 3, 1, 1, 1, 2}, 
			{1, 3, 1, 3, 3, 1, 4, 2}, 
			{3, 3, 3, 3, 3, 3, 4, 5}, 
			{3, 3, 4, 4, 4, 4, 4, 5}, 
			{3, 3, 4, 6, 7, 7, 4, 5}, 
			{3, 8, 6, 6, 5, 5, 5, 5}, 
			{3, 8, 8, 8, 8, 8, 8, 8}
		});*/
		
		StarBattle a = new StarBattle(new int[][]   //12,720,007
		{
			{1, 1, 1, 1, 1, 2, 2, 2},
			{1, 2, 2, 2, 2, 2, 2, 2},
			{1, 1, 3, 2, 2, 2, 4, 4},
			{1, 3, 3, 5, 5, 2, 4, 6},
			{1, 3, 3, 6, 6, 6, 6, 6},
			{1, 3, 3, 6, 7, 6, 8, 6},
			{1, 3, 1, 6, 7, 7, 8, 7},
			{1, 1, 1, 6, 6, 7, 7, 7},
		});
		
		StarBattle b = new StarBattle(new int[][]   //873,775
		{
			{1, 1, 1, 1, 1, 1, 2, 2},
			{1, 3, 3, 3, 1, 2, 2, 2},
			{3, 3, 1, 1, 1, 1, 2, 2},
			{3, 3, 4, 1, 2, 2, 2, 5},
			{6, 3, 4, 1, 4, 2, 5, 5},
			{6, 3, 4, 4, 4, 2, 2, 5},
			{6, 6, 4, 7, 5, 5, 5, 5},
			{6, 6, 6, 7, 7, 5, 8, 8},
		});
		
		StarBattle c = new StarBattle(new int[][]   //19,536,219
		{
			{1, 1, 1, 1, 1, 2, 3, 3},
			{4, 1, 1, 1, 1, 2, 5, 3},
			{4, 4, 4, 1, 2, 2, 5, 2},
			{4, 4, 6, 6, 2, 2, 2, 2},
			{4, 4, 7, 7, 7, 2, 2, 2},
			{4, 4, 7, 8, 8, 8, 8, 8},
			{4, 4, 7, 7, 7, 7, 7, 8},
			{7, 7, 7, 7, 7, 8, 8, 8},
		});
		
		StarBattle d = new StarBattle(new int[][]   //878,819
		{
			{1, 2, 2, 2, 3, 3, 3, 3},
			{1, 4, 2, 2, 3, 3, 3, 3},
			{4, 4, 2, 2, 2, 3, 3, 3},
			{4, 4, 2, 5, 2, 3, 3, 3},
			{4, 5, 5, 5, 2, 2, 3, 3},
			{4, 6, 6, 7, 7, 3, 3, 8},
			{6, 6, 6, 7, 7, 3, 3, 8},
			{7, 7, 7, 7, 3, 3, 3, 8},
		});
				
		StarBattle e = new StarBattle(new int[][]   //5,785,174
		{
			{1, 2, 3, 3, 3, 2, 2, 2},
			{1, 2, 2, 2, 2, 2, 2, 4},
			{1, 1, 5, 5, 4, 4, 4, 4},
			{1, 6, 6, 4, 4, 7, 4, 7},
			{1, 6, 6, 6, 7, 7, 7, 7},
			{8, 7, 6, 7, 7, 7, 7, 7},
			{8, 7, 7, 7, 7, 7, 7, 7},
			{8, 8, 8, 8, 8, 8, 8, 7},
		});
		
		StarBattle f = new StarBattle(new int[][]   //8,102,372
		{
			{1, 1, 2, 3, 3, 4, 4, 4},
			{1, 3, 2, 3, 3, 5, 4, 6},
			{1, 3, 3, 3, 3, 5, 4, 6},
			{1, 7, 3, 7, 5, 5, 6, 6},
			{1, 7, 7, 7, 0, 6, 6, 6},
			{8, 7, 7, 7, 6, 6, 6, 6},
			{8, 8, 8, 8, 8, 8, 6, 6},
			{8, 6, 6, 6, 6, 6, 6, 6},
		});

	}
}
