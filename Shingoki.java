package Games;

public class Shingoki {

	public Shingoki(int[][][] board) 
    {    	  	
    	solve(board);
    }
	
	/*
	 The Goal is to draw lines to make one and only one shape that follows these rules:
	 - The shape must go thought every clue
	 - The shape must turn on black clues
	 - The shape must be straight on white clues
	 - The number of the clues symbolizes the sum of the 2 lines that connect to each clue 
	 
	 Each point of board has an array that indicates the type of clue on the first item of the array:
	 	0 = no clue
	 	1 = black clue
	 	2 = white clue	 	
	 And a number that indicates the number of the clue on the second item of the array
	 
	 https://es.puzzle-shingoki.com/
	 */
	
	private void solve(int[][][] board) 
	{
		/*SolutionBoard will have a 3d array that represent each cardinal direction of any point in the board - UP/RIGHT/DOWN/LEFT
		  the values of the directions array can be:
			0 = nothing
			1 = line
		  	8 = blocked
		*/	
		int [][][] a3iSolutionBoard = new int[board[0].length][board[1].length][4];		
		int[] aiFirstCluePosition = aiFirstCluePosition(board);
		
		//OneTime Methods
		a3iSolutionBoard = a3iBlockBorderDirections(a3iSolutionBoard);
		
		//solved = todas las pistas se cumplen y una sola figura
		//while(!bClosedLoop(board, a3iSolutionBoard, aiFirstCluePosition, true))
		{
			//Methods of Resolution
			//a3iSolutionBoard = a3iCheckBlack(board, a3iSolutionBoard);
			//a3iSolutionBoard = a3iCheckWhite(board, a3iSolutionBoard);	
			//a3iSolutionBoard = a3iBlockMethods(board, a3iSolutionBoard);
			//a3iSolutionBoard = a3iOnlyWay(a3iSolutionBoard);
		}
		
		a3iSolutionBoard = a3iCheckBlack(board, a3iSolutionBoard);
		a3iSolutionBoard = a3iCheckWhite(board, a3iSolutionBoard);	
		//a3iSolutionBoard = a3iBlockCompletedClues(board, a3iSolutionBoard);
		//a3iSolutionBoard = a3iBlock2PointsLines(a3iSolutionBoard);
		//a3iSolutionBoard = a3iBlockOppSideBlack(board, a3iSolutionBoard);
		//a3iSolutionBoard = a3iBlockImpAxisBlack(board, a3iSolutionBoard);
		//a3iSolutionBoard = a3iBlockImpExtendingLine(board, a3iSolutionBoard);
		//a3iSolutionBoard = a3iBlockNoWay(a3iSolutionBoard);
		//a3iSolutionBoard = a3iOnlyWay(a3iSolutionBoard);
		
		
		
		vVisualizeBoard(a3iSolutionBoard, true);
		System.out.println("\n\n");
		//vVisualizeBoard(a3iSolutionBoard, false);
	}

	//OneTime Method ========================================================================= 

	//Blocks all directions that goes to the border of the board
	private int[][][] a3iBlockBorderDirections(int[][][] a3iSolutionBoard) 
	{
		for(int iRow = 0; iRow < a3iSolutionBoard.length; iRow++)
		{
			for(int iColumn = 0; iColumn < a3iSolutionBoard[0].length; iColumn++)
			{
				if(iRow == 0)
				{
					a3iSolutionBoard[iRow][iColumn][0] = 8;
				}
				if(iColumn == a3iSolutionBoard[0].length-1)
				{
					a3iSolutionBoard[iRow][iColumn][1] = 8;
				}
				if(iRow == a3iSolutionBoard.length-1)
				{
					a3iSolutionBoard[iRow][iColumn][2] = 8;
				}
				if(iColumn == 0)
				{
					a3iSolutionBoard[iRow][iColumn][3] = 8;
				}
			}
		}
		return a3iSolutionBoard;
	}

	
	//Methods of Resolution	========================================================================= 
	
	//Checks if there is any direction blocked, in the opposite direction there must be a line,
	//also checks the opposite axis (x, y) of the clue to check if there is a known minimum distance for the line
	private int[][][] a3iCheckBlack(int[][][] board, int[][][] a3iSolutionBoard) 
	{
		int iMaxOppAxisLength;
		int iMinLineLength;
		
		for(int iRow = 0; iRow < board.length; iRow++)
		{
			for(int iColumn = 0; iColumn < board[0].length; iColumn++)
			{
				if(board[iRow][iColumn][0] == 1)
				{
					for(int iDir = 0; iDir <= 3; iDir++)
					{								
						//if there is a blocked path places the line on the opposite side 
						if(a3iSolutionBoard[iRow][iColumn][iDir] == 8)
						{
							iMaxOppAxisLength = iMaxLineLength(board, a3iSolutionBoard, new int[] {iRow, iColumn}, iDir%2);
							iMinLineLength = board[iRow][iColumn][1] - iMaxOppAxisLength;
							
							//min 1 because it has to turn
							if(iMinLineLength <= 0)
							{
								iMinLineLength = 1;
							}
							
							a3iSolutionBoard = a3iPlaceLine(a3iSolutionBoard, new int[] {iRow, iColumn, iOppositeSide(iDir)}, iMinLineLength);
						}
					}
				}
			}			
		}

		return a3iSolutionBoard;
	}
	
	//Checks if there is any direction blocked, perpendicular to that there must be a line that crosses the clue
	//also checks the minimum length of the line in both directions
	private int[][][] a3iCheckWhite(int[][][] board, int[][][] a3iSolutionBoard) 
	{
		int iMaxLine1;
		int iMaxLine2;
		
		int iMinLine1;
		int iMinLine2;

		
		for(int iRow = 0; iRow < board.length; iRow++)
		{
			for(int iColumn = 0; iColumn < board[0].length; iColumn++)
			{
				for(int iDir = 0; iDir <= 3; iDir++)
				{
					if(board[iRow][iColumn][0] == 2 && a3iSolutionBoard[iRow][iColumn][iDir] == 8)
					{				
						iMaxLine1 = iMaxDirLine(board, a3iSolutionBoard, new int[] {iRow, iColumn}, (iDir+1)%2);
						iMaxLine2 = iMaxDirLine(board, a3iSolutionBoard, new int[] {iRow, iColumn}, (iDir+1)%2+2);
						
						//the line goes on the opposite axis the value of the clue-the length of the opposite line
						iMinLine1 = board[iRow][iColumn][1] - iMaxLine2;
						iMinLine2 = board[iRow][iColumn][1] - iMaxLine1;
						
						//it must be at least 1 (for the line that crosses the clue itself)
						if(iMinLine1 <= 0)
						{
							iMinLine1 = 1;
						}
						if(iMinLine2 <= 0)
						{
							iMinLine2 = 1;
						}
						
						System.out.println("Place line in " + iRow + "-" + iColumn + "/" + ((iDir+1)%2) + " of length " + iMinLine1);
						a3iSolutionBoard = a3iPlaceLine(a3iSolutionBoard, new int[] {iRow, iColumn, (iDir+1)%2}, iMinLine1);
						a3iSolutionBoard = a3iPlaceLine(a3iSolutionBoard, new int[] {iRow, iColumn, (iDir+1)%2+2}, iMinLine2);					
					}
				}
			}
		}
		
		return a3iSolutionBoard;
	}
		
	
	//If search for points that only has one possible continuation
	private int[][][] a3iOnlyWay(int[][][] a3iSolutionBoard)
	{
		int iBlockedPoints;
		int iPathPoints;
		int iFreeDirection = 0;	
		
		for(int iRow = 0; iRow < a3iSolutionBoard.length; iRow++)
		{
			for(int iColumn = 0; iColumn < a3iSolutionBoard[0].length; iColumn++)
			{
				iBlockedPoints = 0;
				iPathPoints = 0;
				for(int iDir = 0; iDir < 4; iDir++)
				{
					if(a3iSolutionBoard[iRow][iColumn][iDir] == 1)
					{
						iPathPoints++;
					}
					if(a3iSolutionBoard[iRow][iColumn][iDir] == 8)
					{
						iBlockedPoints++;
					}
					if(a3iSolutionBoard[iRow][iColumn][iDir] == 0)
					{
						iFreeDirection = iDir;
					}
				}
				
				if(iPathPoints == 1 && iBlockedPoints == 2)
				{
					a3iSolutionBoard = a3iPlaceLine(a3iSolutionBoard, new int[] {iRow, iColumn, iFreeDirection}, 1);
				}
			}
		}
		return a3iSolutionBoard;
	}
		
	
	//Blocking Methods ==============================================================================
	
	private int[][][] a3iBlockMethods(int[][][] board, int[][][] a3iSolutionBoard) 
	{
		a3iSolutionBoard = a3iBlockCompletedClues(board, a3iSolutionBoard);
		a3iSolutionBoard = a3iBlock2PointsLines(a3iSolutionBoard);
		a3iSolutionBoard = a3iBlockOppSideBlack(board, a3iSolutionBoard);
		a3iSolutionBoard = a3iBlockImpAxisBlack(board, a3iSolutionBoard);
		a3iSolutionBoard = a3iBlockImpExtendingLine(board, a3iSolutionBoard);
		a3iSolutionBoard = a3iBlockNoWay(a3iSolutionBoard);
		return a3iSolutionBoard;	
	}

	//Block the edges of completed clues
	private int[][][] a3iBlockCompletedClues(int[][][] board, int[][][] a3iSolutionBoard) 
	{
		int iVertLine;
		int iHorizLine;
		
		for(int iRow = 0; iRow < board.length; iRow++)
		{
			for(int iColumn = 0; iColumn < board[0].length; iColumn++)
			{
				iVertLine = iLineLength(a3iSolutionBoard, new int[] {iRow, iColumn}, 1);
				iHorizLine = iLineLength(a3iSolutionBoard, new int[] {iRow, iColumn}, 0);
				
				//black clue
				if(board[iRow][iColumn][0] == 1)
				{					
					//if completed
					if(iHorizLine + iVertLine == board[iRow][iColumn][1])
					{
						//checks x axis
						if(a3iSolutionBoard[iRow][iColumn][1] == 1)
						{
							a3iSolutionBoard = a3iBlockLine(a3iSolutionBoard, new int[] {iRow, iColumn + iHorizLine, 1});
						}
						else
						{
							a3iSolutionBoard = a3iBlockLine(a3iSolutionBoard, new int[] {iRow, iColumn - iHorizLine, 3});
						}
						
						//checks y axis
						if(a3iSolutionBoard[iRow][iColumn][0] == 1)
						{
							a3iSolutionBoard = a3iBlockLine(a3iSolutionBoard, new int[] {iRow - iVertLine, iColumn, 0});
						}
						else
						{
							a3iSolutionBoard = a3iBlockLine(a3iSolutionBoard, new int[] {iRow + iVertLine, iColumn, 2});
						}
					}
					
					//partial solutions (1 axis is missing but the one that isnt has a known length)(only applies when the 2 axis are missing, if not checkblack method should resolve it)					
					if(iVertLine != 0 && iHorizLine == 0)
					{											
						if(board[iRow][iColumn][1] <= iVertLine + iMaxDirLine(board, a3iSolutionBoard, new int[] {iRow, iColumn}, 1) &&
								board[iRow][iColumn][1] <= iVertLine + iMaxDirLine(board, a3iSolutionBoard, new int[] {iRow, iColumn}, 3))
						{
							if(a3iSolutionBoard[iRow][iColumn][0] == 1)
							{
								a3iSolutionBoard = a3iBlockLine(a3iSolutionBoard, new int[] {iRow - iVertLine, iColumn, 0});
							}
							else
							{
								a3iSolutionBoard = a3iBlockLine(a3iSolutionBoard, new int[] {iRow + iVertLine, iColumn, 2});
							}
						}
					}
					if(iHorizLine != 0 && iVertLine == 0)
					{
						if(board[iRow][iColumn][1] <= iHorizLine + iMaxDirLine(board, a3iSolutionBoard, new int[] {iRow, iColumn}, 0) &&
								board[iRow][iColumn][1] <= iHorizLine + iMaxDirLine(board, a3iSolutionBoard, new int[] {iRow, iColumn}, 2))
						{
							if(a3iSolutionBoard[iRow][iColumn][1] == 1)
							{
								a3iSolutionBoard = a3iBlockLine(a3iSolutionBoard, new int[] {iRow, iColumn + iHorizLine, 1});
							}
							else
							{
								a3iSolutionBoard = a3iBlockLine(a3iSolutionBoard, new int[] {iRow, iColumn - iHorizLine, 3});
							}
						}
					}
				}
				//white clue
				else if(board[iRow][iColumn][0] == 2)
				{
					//if completed
					if(iVertLine == board[iRow][iColumn][1] || iHorizLine == board[iRow][iColumn][1])
					{
						//-1s because inside the fors check one position ahead of the condition so it doesnt get blocked by it
						//checks x axis
						for(int iCont = 0; 0 <= iColumn-iCont && a3iSolutionBoard[iRow][iColumn-iCont][3] == 1; iCont++)
						{
							if(a3iSolutionBoard[iRow][iColumn-iCont-1][3] != 1)
							{
								a3iSolutionBoard = a3iBlockLine(a3iSolutionBoard, new int[] {iRow, iColumn-iCont-1, 3});
								a3iSolutionBoard = a3iBlockLine(a3iSolutionBoard, new int[] {iRow, iColumn-iCont-1 + board[iRow][iColumn][1], 1});
							}
						}
						
						//checks y axis
						for(int iCont = 0; 0 <= iRow-iCont && a3iSolutionBoard[iRow-iCont][iColumn][0] == 1; iCont++)
						{
							if(a3iSolutionBoard[iRow-iCont-1][iColumn][0] != 1)
							{
								a3iSolutionBoard = a3iBlockLine(a3iSolutionBoard, new int[] {iRow-iCont-1, iColumn, 0});
								a3iSolutionBoard = a3iBlockLine(a3iSolutionBoard, new int[] {iRow-iCont-1  + board[iRow][iColumn][1], iColumn, 2});
							}
						}
					}			
				}				
			}
		}
		
		return a3iSolutionBoard;
	}
	
	//If a point has 2 lines connected to it, blocks the other 2
	private int[][][] a3iBlock2PointsLines(int[][][] a3iSolutionBoard) 
	{
		int iConnectedLines;
		for(int iRow = 0; iRow < a3iSolutionBoard.length; iRow++)
		{
			for(int iColumn = 0; iColumn < a3iSolutionBoard[0].length; iColumn++)
			{
				iConnectedLines = 0;
				for(int iDir = 0; iDir < 4; iDir++)
				{
					if(a3iSolutionBoard[iRow][iColumn][iDir] == 1)
					{
						iConnectedLines++;
					}
					
					if(iConnectedLines == 2)
					{
						for(int iDir2 = 0; iDir2 < 4; iDir2++)
						{
							if(a3iSolutionBoard[iRow][iColumn][iDir2] == 0)
							{
								a3iSolutionBoard = a3iBlockLine(a3iSolutionBoard, new int[] {iRow, iColumn, iDir2});
							}
						}
					}
				}
			}
		}
		
		return a3iSolutionBoard;
	}
			
	//Blocks black clues opposite side that were reached through other method than checkBlack
	private int[][][] a3iBlockOppSideBlack(int[][][] board, int[][][] a3iSolutionBoard)
	{
		for(int iRow = 0; iRow < board.length; iRow++)
		{
			for(int iColumn = 0; iColumn < board[0].length; iColumn++)
			{
				if(board[iRow][iColumn][0] == 1)
				{
					for(int iDir = 0; iDir < 4; iDir++)
					{						
						if(a3iSolutionBoard[iRow][iColumn][iDir] == 1)	
						{
							a3iSolutionBoard = a3iBlockLine(a3iSolutionBoard, new int[] {iRow, iColumn, iOppositeSide(iDir)});
						}
					}
				}
			}
		}
		
		return a3iSolutionBoard;
	}
	
	//Check all black clues and if on one direction of the axis its impossible blocks it
	private int[][][] a3iBlockImpAxisBlack(int[][][] board, int[][][] a3iSolutionBoard)
	{	
		for(int iRow = 0; iRow < board.length; iRow++)
		{
			for(int iColumn = 0; iColumn < board[0].length; iColumn++)
			{
				if(board[iRow][iColumn][0] == 1)
				{
					for(int iDir = 0; iDir < 4; iDir++)
					{	
						//if there is a blocked path places the line on the opposite side 
						if(a3iSolutionBoard[iRow][iColumn][iDir] == 8)
						{
							//since we know one of the lines of the clue we work knowing its there
							//checks both direction on the opposite axis and if clue is impossible blocks that direction
							if(iDir%2 == 0)
							{									
								if(iMaxDirLine(board, a3iSolutionBoard, new int[] {iRow, iColumn}, iOppositeSide(iDir)) 
										+ iMaxDirLine(board, a3iSolutionBoard, new int[] {iRow, iColumn}, 1) < board[iRow][iColumn][1])
								{
									a3iSolutionBoard= a3iBlockLine(a3iSolutionBoard, new int[]{iRow, iColumn, 1});
								}
								if(iMaxDirLine(board, a3iSolutionBoard, new int[] {iRow, iColumn}, iOppositeSide(iDir)) 
										+ iMaxDirLine(board, a3iSolutionBoard, new int[] {iRow, iColumn}, 3) < board[iRow][iColumn][1])
								{
									a3iSolutionBoard = a3iBlockLine(a3iSolutionBoard, new int[]{iRow, iColumn, 3});
								}
							}							
							else
							{
								if(iMaxDirLine(board, a3iSolutionBoard, new int[] {iRow, iColumn}, iOppositeSide(iDir)) 
										+ iMaxDirLine(board, a3iSolutionBoard, new int[] {iRow, iColumn}, 0) < board[iRow][iColumn][1])
								{
									a3iSolutionBoard = a3iBlockLine(a3iSolutionBoard, new int[]{iRow, iColumn, 0});
								}
								if(iMaxDirLine(board, a3iSolutionBoard, new int[] {iRow, iColumn}, iOppositeSide(iDir)) 
										+ iMaxDirLine(board, a3iSolutionBoard, new int[] {iRow, iColumn}, 2) < board[iRow][iColumn][1])
								{
									a3iSolutionBoard = a3iBlockLine(a3iSolutionBoard, new int[]{iRow, iColumn, 2});
								}
							}
						}
						//if there is no blocked path we still need to checks if there are impossible lines but without where the line of each axis is
						else
						{
							//if both ways dont work with the direction that direction is blocked
							if(iDir%2 == 0)
							{									
								if(iMaxDirLine(board, a3iSolutionBoard, new int[] {iRow, iColumn}, iDir) 
										+ iMaxDirLine(board, a3iSolutionBoard, new int[] {iRow, iColumn}, 1) < board[iRow][iColumn][1]
										&&
									iMaxDirLine(board, a3iSolutionBoard, new int[] {iRow, iColumn}, iDir) 
										+ iMaxDirLine(board, a3iSolutionBoard, new int[] {iRow, iColumn}, 3) < board[iRow][iColumn][1]
												)
								{
									a3iSolutionBoard= a3iBlockLine(a3iSolutionBoard, new int[]{iRow, iColumn, iDir});
								}
							}
							else
							{
								if(iMaxDirLine(board, a3iSolutionBoard, new int[] {iRow, iColumn}, iDir) 
										+ iMaxDirLine(board, a3iSolutionBoard, new int[] {iRow, iColumn}, 0) < board[iRow][iColumn][1]
										&&
									iMaxDirLine(board, a3iSolutionBoard, new int[] {iRow, iColumn}, iDir)
										+ iMaxDirLine(board, a3iSolutionBoard, new int[] {iRow, iColumn}, 2) < board[iRow][iColumn][1])
								{
									a3iSolutionBoard = a3iBlockLine(a3iSolutionBoard, new int[]{iRow, iColumn, iDir});
								}
							}
						}
					}
				}
			}
		}
		
		return a3iSolutionBoard;
	}

	//Checks if extending the line of a clue its possible (basically if it doesnt merge into other line that prolongs the clue too much) if not, blocks the direction
	private int[][][] a3iBlockImpExtendingLine(int[][][] board, int[][][] a3iSolutionBoard)
	{		
		int iLineLength;
		int iNewLineLength;
		int iMinOppLineLength;
		
		int[][][] a3iTestBoard;
		
		boolean bLinePlaced;
		
		for(int iRow = 0; iRow < board.length; iRow++)
		{
			for(int iColumn = 0; iColumn < board[0].length; iColumn++)
			{
				//black clue
				if(board[iRow][iColumn][0] == 1)
				{
					for(int iDir = 0; iDir < 4; iDir++)
					{
						if(a3iSolutionBoard[iRow][iColumn][iDir] == 0 && a3iSolutionBoard[iRow][iColumn][iOppositeSide(iDir)] != 1)
						{
							a3iTestBoard = a3iCopyArray(a3iSolutionBoard);
							iLineLength = iLineLength(a3iTestBoard, new int[] {iRow, iColumn}, (iDir+1)%2);
							
							bLinePlaced = false;
												
							//extends text clue
							if(iDir == 0 && 0 <= iRow-iLineLength-1)
							{
								bLinePlaced = true;
								a3iTestBoard = a3iPlaceLine(a3iTestBoard, new int[] {iRow-iLineLength, iColumn, iDir}, 1);
							}
							else if(iDir == 1 && iColumn+iLineLength+1 < board[0].length)
							{
								bLinePlaced = true;
								a3iTestBoard = a3iPlaceLine(a3iTestBoard, new int[] {iRow, iColumn+iLineLength, iDir}, 1);
							}
							else if(iDir == 2 && iRow+iLineLength+1 < board.length)
							{
								bLinePlaced = true;
								a3iTestBoard = a3iPlaceLine(a3iTestBoard, new int[] {iRow+iLineLength, iColumn, iDir}, 1);
							}
							else if(iDir == 3 && 0 <= iColumn-iLineLength-1)
							{
								bLinePlaced = true;
								a3iTestBoard = a3iPlaceLine(a3iTestBoard, new int[] {iRow, iColumn-iLineLength, iDir}, 1);
							}
							
							
							if(bLinePlaced)
							{
								iNewLineLength = iLineLength(a3iTestBoard, new int[] {iRow, iColumn}, (iDir+1)%2);
								iMinOppLineLength = board[iRow][iColumn][1] - iNewLineLength; //igual algo asi hace falta?? //+iLineLength(a3iTestBoard, new int[] {iRow, iColumn}, (iDir)%2)
								
								//min 1 because it has to turn
								if(iMinOppLineLength <= 0)
								{
									iMinOppLineLength = 1;
								}
								
								//checks if possible
								if(board[iRow][iColumn][1] < iMinOppLineLength+iNewLineLength)
								{
									if(iDir == 0)
									{
										a3iSolutionBoard = a3iBlockLine(a3iSolutionBoard, new int[] {iRow-iLineLength, iColumn, iDir});
									}
									else if(iDir == 1)
									{
										a3iSolutionBoard = a3iBlockLine(a3iSolutionBoard, new int[] {iRow, iColumn+iLineLength, iDir});
									}
									else if(iDir == 2)
									{
										a3iSolutionBoard = a3iBlockLine(a3iSolutionBoard, new int[] {iRow+iLineLength, iColumn, iDir});
									}
									else if(iDir == 3)
									{
										a3iSolutionBoard = a3iBlockLine(a3iSolutionBoard, new int[] {iRow, iColumn-iLineLength, iDir});
									}
								}
							}
						}
					}
				}
			}
		}
		
		return a3iSolutionBoard;
	}
	
	//Waterfall like method, checks all path blocking along its way until it finds another path, if it doesnt find it block original path
	private int[][][] a3iBlockNoWay(int[][][] a3iSolutionBoard) 
	{
		int iPossiblePaths;
		int iIncomingPaths;
		
		int[][][] a3iTestBoard;
		
		for(int iRow = 0; iRow < a3iSolutionBoard.length; iRow++)
		{
			for(int iColumn = 0; iColumn < a3iSolutionBoard[0].length; iColumn++)
			{	
				iPossiblePaths = 0;
				iIncomingPaths = 0;
				for(int iDir = 0; iDir < 4; iDir++)
				{
					if(a3iSolutionBoard[iRow][iColumn][iDir] == 0)
					{
						iPossiblePaths++;
					}
					else if(a3iSolutionBoard[iRow][iColumn][iDir] == 1)
					{
						iIncomingPaths++;
					}
				}
							
				if(iIncomingPaths == 1 && 2 <= iPossiblePaths)
				{
					for(int iDir = 0; iDir < 4; iDir++)
					{
						a3iTestBoard = a3iCopyArray(a3iSolutionBoard);

						if(a3iTestBoard[iRow][iColumn][iDir] == 0)
						{
							a3iTestBoard = a3iBlockLine(a3iTestBoard, new int[] {iRow, iColumn, iDir});	
							
							if(iDir == 0)
							{
								a3iTestBoard = a3iFindPath(iRow-1, iColumn, a3iTestBoard);
							}
							else if(iDir == 1)
							{
								a3iTestBoard = a3iFindPath(iRow, iColumn+1, a3iTestBoard);
							}
							else if(iDir == 2)
							{
								a3iTestBoard = a3iFindPath(iRow+1, iColumn, a3iTestBoard);
							}
							else if(iDir == 3)
							{
								a3iTestBoard = a3iFindPath(iRow, iColumn-1, a3iTestBoard);
							}
						
							//null means a path was found
							if(a3iTestBoard != null)
							{
								a3iSolutionBoard = a3iBlockLine(a3iSolutionBoard, new int[] {iRow, iColumn, iDir});
							}
						}
					}
				}
			}
		}
		
		return a3iSolutionBoard;
	}

	
	//Support Methods ============================================================================
	
	//To acknowledge a path has been found null will be returned
	private int[][][] a3iFindPath(int iRow, int iColumn, int[][][] a3iTestBoard)
	{
		for(int iDir = 0; iDir < 4; iDir++)
		{
			if(a3iTestBoard != null && a3iTestBoard[iRow][iColumn][iDir] == 0)
			{
				a3iTestBoard = a3iBlockLine(a3iTestBoard, new int[] {iRow, iColumn, iDir});		
				
				if(iDir == 0)
				{
					a3iTestBoard = a3iFindPath(iRow-1, iColumn, a3iTestBoard);
				}
				else if(iDir == 1)
				{
					a3iTestBoard = a3iFindPath(iRow, iColumn+1, a3iTestBoard);
				}
				else if(iDir == 2)
				{
					a3iTestBoard = a3iFindPath(iRow+1, iColumn, a3iTestBoard);
				}
				else if(iDir == 3)
				{
					a3iTestBoard = a3iFindPath(iRow, iColumn-1, a3iTestBoard);
				}
			}
			else if (a3iTestBoard == null || a3iTestBoard[iRow][iColumn][iDir] == 1)
			{
				return null;
			}
		}
		
		return a3iTestBoard;
	}

	
	private void vVisualizeBoard(int[][][] a3iSolutionBoard, boolean bShowBlocks) 
	{
		if(bShowBlocks)
		{
			for(int iRow = 0; iRow < a3iSolutionBoard.length; iRow++)
			{
				System.out.print("  ");
				
				for(int iColumn = 0; iColumn < a3iSolutionBoard[0].length; iColumn++)
				{
					if(a3iSolutionBoard[iRow][iColumn][0] == 8)
					{
						System.out.print("x ");
					}
					else if(a3iSolutionBoard[iRow][iColumn][0] == 1)
					{
						System.out.print("| ");
					}
					else if(a3iSolutionBoard[iRow][iColumn][0] == 0)
					{
						System.out.print("  ");
					}
				}
				System.out.println();
				for(int iColumn = 0; iColumn < a3iSolutionBoard[0].length; iColumn++)
				{				
					if(a3iSolutionBoard[iRow][iColumn][3] == 8)
					{
						System.out.print("x");
						if(iColumn == 0)
						{
							System.out.print(" ");
						}
					}
					else if(a3iSolutionBoard[iRow][iColumn][3] == 1)
					{
						System.out.print("-");
					}
					else if(a3iSolutionBoard[iRow][iColumn][3] == 0)
					{
						System.out.print(" ");
					}
					
					System.out.print("•");
					
					if(iColumn == a3iSolutionBoard[0].length-1)
					{
						System.out.print(" x");
					}
				}
				System.out.println();
				
				if(iRow == a3iSolutionBoard.length-1)
				{
					System.out.print(" ");
					for(int iColumn = 0; iColumn < a3iSolutionBoard[0].length; iColumn++)
					{	
						System.out.print(" x");
					}
				}
			}
		}
		else
		{
			for(int iRow = 0; iRow < a3iSolutionBoard.length; iRow++)
			{
				System.out.print("  ");
				
				for(int iColumn = 0; iColumn < a3iSolutionBoard[0].length; iColumn++)
				{
					if(a3iSolutionBoard[iRow][iColumn][0] == 8)
					{
						System.out.print("  ");
					}
					else if(a3iSolutionBoard[iRow][iColumn][0] == 1)
					{
						System.out.print("| ");
					}
					else if(a3iSolutionBoard[iRow][iColumn][0] == 0)
					{
						System.out.print("  ");
					}
				}
				System.out.println();
				for(int iColumn = 0; iColumn < a3iSolutionBoard[0].length; iColumn++)
				{				
					if(a3iSolutionBoard[iRow][iColumn][3] == 8)
					{
						System.out.print(" ");
						if(iColumn == 0)
						{
							System.out.print(" ");
						}
					}
					else if(a3iSolutionBoard[iRow][iColumn][3] == 1)
					{
						System.out.print("-");
					}
					else if(a3iSolutionBoard[iRow][iColumn][3] == 0)
					{
						System.out.print(" ");
					}
					
					System.out.print("•");
					
					if(iColumn == a3iSolutionBoard[0].length-1)
					{
						System.out.print("  ");
					}
				}
				System.out.println();
				
				if(iRow == a3iSolutionBoard.length-1)
				{
					System.out.print(" ");
					for(int iColumn = 0; iColumn < a3iSolutionBoard[0].length; iColumn++)
					{	
						System.out.print("  ");
					}
				}
			}
		}
	}

	//place line in asked place and its shared counterpart
	private int[][][] a3iPlaceLine(int[][][] a3iSolutionBoard, int[] aiLineInfo, int iLineLength) //Line info being, row, column, and direction
	{		
		for(int iCont = 0; iCont < iLineLength; iCont++)
		{		
			if(aiLineInfo[2] == 0 && 0 <= aiLineInfo[0]-1)
			{		
				a3iSolutionBoard [aiLineInfo[0]-iCont]  [aiLineInfo[1]]  [aiLineInfo[2]] = 1;		
				a3iSolutionBoard  [aiLineInfo[0]-iCont-1]  [aiLineInfo[1]]  [iOppositeSide(aiLineInfo[2])]   = 1;
			}
			else if(aiLineInfo[2] == 1 && aiLineInfo[1]+1 < a3iSolutionBoard[0].length)
			{
				a3iSolutionBoard [aiLineInfo[0]]  [aiLineInfo[1]+iCont]  [aiLineInfo[2]] = 1;		
				a3iSolutionBoard  [aiLineInfo[0]]  [aiLineInfo[1]+iCont+1]  [iOppositeSide(aiLineInfo[2])]   = 1;
			}
			else if(aiLineInfo[2] == 2 && aiLineInfo[0]+1 < a3iSolutionBoard.length)
			{
				a3iSolutionBoard [aiLineInfo[0]+iCont]  [aiLineInfo[1]]  [aiLineInfo[2]] = 1;		
				a3iSolutionBoard  [aiLineInfo[0]+iCont+1]  [aiLineInfo[1]]  [iOppositeSide(aiLineInfo[2])]   = 1;
			}
			else if(aiLineInfo[2] == 3 && 0 <= aiLineInfo[1]-1)
			{
				a3iSolutionBoard [aiLineInfo[0]]  [aiLineInfo[1]-iCont]  [aiLineInfo[2]] = 1;		
				a3iSolutionBoard  [aiLineInfo[0]]  [aiLineInfo[1]-iCont-1]  [iOppositeSide(aiLineInfo[2])]   = 1;
			}
		}
		return a3iSolutionBoard;
	}
	
	//blocks line in asked place and its shared counterpart
	private int[][][] a3iBlockLine(int[][][] a3iSolutionBoard, int[] aiBlockInfo) //Block info being, row, column, and direction
	{			
		if(aiBlockInfo[2] == 0 && 0 <= aiBlockInfo[0]-1)
		{		
			a3iSolutionBoard [aiBlockInfo[0]]  [aiBlockInfo[1]]  [aiBlockInfo[2]] = 8;		
			a3iSolutionBoard  [aiBlockInfo[0]-1]  [aiBlockInfo[1]]  [iOppositeSide(aiBlockInfo[2])]   = 8;
		}
		else if(aiBlockInfo[2] == 1 && aiBlockInfo[1]+1 < a3iSolutionBoard[0].length)
		{
			a3iSolutionBoard [aiBlockInfo[0]]  [aiBlockInfo[1]]  [aiBlockInfo[2]] = 8;		
			a3iSolutionBoard  [aiBlockInfo[0]]  [aiBlockInfo[1]+1]  [iOppositeSide(aiBlockInfo[2])]   = 8;
		}
		else if(aiBlockInfo[2] == 2 && aiBlockInfo[0]+1 < a3iSolutionBoard.length)
		{
			a3iSolutionBoard [aiBlockInfo[0]]  [aiBlockInfo[1]]  [aiBlockInfo[2]] = 8;		
			a3iSolutionBoard  [aiBlockInfo[0]+1]  [aiBlockInfo[1]]  [iOppositeSide(aiBlockInfo[2])]   = 8;
		}
		else if(aiBlockInfo[2] == 3 && 0 <= aiBlockInfo[1]-1)
		{
			a3iSolutionBoard [aiBlockInfo[0]]  [aiBlockInfo[1]]  [aiBlockInfo[2]] = 8;		
			a3iSolutionBoard  [aiBlockInfo[0]]  [aiBlockInfo[1]-1]  [iOppositeSide(aiBlockInfo[2])]   = 8;
		}
		
		return a3iSolutionBoard;
	}
	
	
	private int iOppositeSide(int iDir)
	{
		return (iDir+2) % 4;
	}
	
	//Returns the longest guaranteed line coming from a point in x(0) or y(1) axis
	private int iMaxLineLength(int[][][] board, int[][][] a3iSolutionBoard, int[] iPosition, int iAxis) 
	{
		int iLeftMaxLine = 0;
		int iRightMaxLine = 0;
		int iUpMaxLine = 0;
		int iDownMaxLine = 0;
		
		if(iAxis == 0)
		{	
			//Check LEFT
			//if its not going already to the opposite direction of the axis
			if(a3iSolutionBoard[iPosition[0]][iPosition[1]][1] != 1)
			{
				iLeftMaxLine = iMaxDirLine(board, a3iSolutionBoard, iPosition, 3);
			}
			
			//check RIGHT
			//if its not going already to the opposite direction of the axis
			if(a3iSolutionBoard[iPosition[0]][iPosition[1]][3] != 1)
			{
				iRightMaxLine = iMaxDirLine(board, a3iSolutionBoard, iPosition, 1);
			}
		}
		else if(iAxis == 1)
		{
			//Check UP
			//if its not going already to the opposite direction of the axis
			if(a3iSolutionBoard[iPosition[0]][iPosition[1]][2] != 1)
			{
				iUpMaxLine = iMaxDirLine(board, a3iSolutionBoard, iPosition, 0);
			}
			
			//check DOWN
			//if its not going already to the opposite direction of the axis
			if(a3iSolutionBoard[iPosition[0]][iPosition[1]][0] != 1)
			{
				iDownMaxLine = iMaxDirLine(board, a3iSolutionBoard, iPosition, 2);
			}
		}
		
		if(iAxis == 0)
		{
			if(iLeftMaxLine < iRightMaxLine)
			{
				return iRightMaxLine;
			}
			else
			{
				return iLeftMaxLine;
			}
		}
		else //if (iAxis == 1)
		{
			if(iUpMaxLine < iDownMaxLine)
			{
				return iDownMaxLine;
			}
			else
			{
				return iUpMaxLine;
			}
		}
	}

	private int iMaxDirLine(int[][][] board, int[][][] a3iSolutionBoard, int[] iPosition, int iDirection)
	{
		//System.out.println("\n");
		//vVisualizeBoard(a3iSolutionBoard, true);
		
		if(iDirection == 0)
		{
			int iLineLength;
			int iOppSideLength;
			int iUpMaxLine = 0;
			
			boolean bMerged = false;
			int[] aiMergedPos = new int[2];
			
			for(int iCheckRow = iPosition[0]-1; 0 <= iCheckRow; iCheckRow--)
			{
				//in case it merged with other line, saves the position for later checks
				if(!bMerged && a3iSolutionBoard[iCheckRow][iPosition[1]][0] == 1)
				{
					bMerged = true;
					
					aiMergedPos[0] = iCheckRow;
					aiMergedPos[1] = iPosition[1];
				}
				
				//if not blocked and doesnt turn to other directions
				if(a3iSolutionBoard[iCheckRow][iPosition[1]][2] != 8 && a3iSolutionBoard[iCheckRow][iPosition[1]][1] != 1 && a3iSolutionBoard[iCheckRow][iPosition[1]][3] != 1)
				{
					//if no clue found
					if(board[iCheckRow][iPosition[1]][0] == 0)
					{
						iUpMaxLine++;
					}
					//if black clue found
					else if(board[iCheckRow][iPosition[1]][0] == 1)
					{
						iLineLength = iLineLength(a3iSolutionBoard, new int[] {iCheckRow, iPosition[1]}, 1);
						iOppSideLength = iLineLength(a3iSolutionBoard, new int[] {iCheckRow, iPosition[1]}, 0);
						
						//if first time checking that line(so it hasnt been drawn yet) adds 1 to the length
						if(a3iSolutionBoard[iCheckRow][iPosition[1]][0] == 0)
						{
							iLineLength++;
						}
						//opposite side must be at least 1 because it has to turn
						if(iOppSideLength == 0)
						{
							iOppSideLength = 1;
						}
						
						//if the clue found can be doable if a line was to be drawn there
						if(iLineLength <= board[iCheckRow][iPosition[1]][1] - iOppSideLength)
						{
							iUpMaxLine++;
						}
						
						iCheckRow = -1;
					}
					//if white clue found
					else if(board[iCheckRow][iPosition[1]][0] == 2)
					{
						iLineLength = iLineLength(a3iSolutionBoard, new int[] {iCheckRow, iPosition[1]}, 1);
												
						//if first time checking that line(so it hasnt been drawn yet) adds 1 to the length
						if(a3iSolutionBoard[iCheckRow][iPosition[1]][0] == 0)
						{
							iLineLength++;
						}
						
						//if the clue found can be doable if a line was to be drawn there
						if(iLineLength + iUpMaxLine <= board[iCheckRow][iPosition[1]][1]) // +iUpMaxLine ?? // + iLineLength(a3iSolutionBoard, new int[] {iCheckRow, iColumn}, 1) + iUpMaxLine  ???
						{
							iUpMaxLine = board[iCheckRow][iPosition[1]][1];
						}
						else if(bMerged)  //if it merged with the white clue backtracks max line to the merged point
						{
							iUpMaxLine = iUpMaxLine - (aiMergedPos[0]-iCheckRow);
						}
						
						iCheckRow = -1;
					}
				}
				else
				{
					iCheckRow = -1;
				}
			}
			
			return iUpMaxLine;
		}
		else if (iDirection == 1)
		{
			int iLineLength;
			int iOppSideLength;
			int iRightMaxLine = 0;
			
			boolean bMerged = false;
			int[] aiMergedPos = new int[2];
			
			for(int iCheckColumn = iPosition[1]+1; iCheckColumn < board[0].length; iCheckColumn++)
			{
				//in case it merged with other line, saves the position for later checks
				if(!bMerged && a3iSolutionBoard[iPosition[0]][iCheckColumn][1] == 1)
				{
					bMerged = true;
					
					aiMergedPos[0] = iPosition[0];
					aiMergedPos[1] = iCheckColumn;
				}			
				
				//if not blocked and doesnt turn to other directions
				if(a3iSolutionBoard[iPosition[0]][iCheckColumn][3] != 8 && a3iSolutionBoard[iPosition[0]][iCheckColumn][0] != 1 && a3iSolutionBoard[iPosition[0]][iCheckColumn][2] != 1)
				{
					//if no clue found
					if(board[iPosition[0]][iCheckColumn][0] == 0)
					{						
						iRightMaxLine++;
					}
					//if black clue found
					else if(board[iPosition[0]][iCheckColumn][0] == 1)
					{
						iLineLength = iLineLength(a3iSolutionBoard, new int[] {iPosition[0], iCheckColumn}, 0);		
						iOppSideLength = iLineLength(a3iSolutionBoard, new int[] {iPosition[0], iCheckColumn}, 1);
						
						//if first time checking that line(so it hasnt been drawn yet) adds 1 to the length
						if(a3iSolutionBoard[iPosition[0]][iCheckColumn][1] == 0)
						{
							iLineLength++;
						}
						//opposite side must be at least 1 because it has to turn
						if(iOppSideLength == 0)
						{
							iOppSideLength = 1;
						}
						
						//if the clue found can be doable if a line was to be drawn there
						if(iLineLength <= board[iPosition[0]][iCheckColumn][1] - iOppSideLength)
						{
							iRightMaxLine++;
						}
						
						iCheckColumn = board[0].length;
					}
					//if white clue found
					else if(board[iPosition[0]][iCheckColumn][0] == 2)
					{
						iLineLength = iLineLength(a3iSolutionBoard, new int[] {iPosition[0], iCheckColumn}, 0);
						
						//if first time checking that line(so it hasnt been drawn yet) adds 1 to the length
						if(a3iSolutionBoard[iPosition[0]][iCheckColumn][1] == 0)
						{
							iLineLength++;
						}
						
						//if the clue found can be doable if a line was to be drawn there
						if(iLineLength + iRightMaxLine <= board[iPosition[0]][iCheckColumn][1])
						{
							iRightMaxLine = board[iPosition[0]][iCheckColumn][1];
						}
						else if(bMerged)  //if it merged with the white clue backtracks max line to the merged point
						{
							iRightMaxLine = iRightMaxLine - (iCheckColumn - aiMergedPos[1]);
						}
						
						iCheckColumn = board[0].length;
					}
				}
				else
				{
					iCheckColumn = board[0].length;
				}
			}
			
			return iRightMaxLine;
		}
		else if (iDirection == 2)
		{
			int iLineLength;
			int iOppSideLength;
			int iDownMaxLine = 0;
			
			boolean bMerged = false;
			int[] aiMergedPos = new int[2];
			
			for(int iCheckRow = iPosition[0]+1; iCheckRow < board.length; iCheckRow++)
			{
				//in case it merged with other line, saves the position for later checks
				if(!bMerged && a3iSolutionBoard[iCheckRow][iPosition[1]][2] == 1)
				{
					bMerged = true;
					
					aiMergedPos[0] = iCheckRow;
					aiMergedPos[1] = iPosition[1];
				}	
				
				//if not blocked and doesnt turn to other directions
				if(a3iSolutionBoard[iCheckRow][iPosition[1]][0] != 8 && a3iSolutionBoard[iCheckRow][iPosition[1]][1] != 1 && a3iSolutionBoard[iCheckRow][iPosition[1]][3] != 1)
				{
					//if no clue found
					if(board[iCheckRow][iPosition[1]][0] == 0)
					{
						iDownMaxLine++;
					}
					//if black clue found
					else if(board[iCheckRow][iPosition[1]][0] == 1)
					{
						iLineLength = iLineLength(a3iSolutionBoard, new int[] {iCheckRow, iPosition[1]}, 1);		
						iOppSideLength = iLineLength(a3iSolutionBoard, new int[] {iCheckRow, iPosition[1]}, 0);
						
						//if first time checking that line(so it hasnt been drawn yet) adds 1 to the length
						if(a3iSolutionBoard[iCheckRow][iPosition[1]][2] == 0)
						{
							iLineLength++;
						}
						//opposite side must be at least 1 because it has to turn
						if(iOppSideLength == 0)
						{
							iOppSideLength = 1;
						}
						
						//if the clue found can be doable if a line was to be drawn there
						if(iLineLength <= board[iCheckRow][iPosition[1]][1] - iOppSideLength)
						{
							iDownMaxLine++;
						}
						
						iCheckRow = board.length;
					}
					//if white clue found
					else if(board[iCheckRow][iPosition[1]][0] == 2)
					{
						iLineLength = iLineLength(a3iSolutionBoard, new int[] {iCheckRow, iPosition[1]}, 1);

						//if first time checking that line(so it hasnt been drawn yet) adds 1 to the length
						if(a3iSolutionBoard[iCheckRow][iPosition[1]][2] == 0)
						{
							iLineLength++;
						}
						
						//if the clue found can be doable if a line was to be drawn there
						if(iLineLength + iDownMaxLine <= board[iCheckRow][iPosition[1]][1] )
						{
							iDownMaxLine = board[iCheckRow][iPosition[1]][1];
						}
						else if(bMerged)  //if it merged with the white clue backtracks max line to the merged point
						{
							iDownMaxLine = iDownMaxLine - (iCheckRow - aiMergedPos[0]);
						}
						
						iCheckRow = board.length;
					}
				}
				else
				{
					iCheckRow = board.length;
				}
			}
			
			return iDownMaxLine;
		}
		else if (iDirection == 3)
		{
			int iLineLength;
			int iOppSideLength;
			int iLeftMaxLine = 0;
			
			boolean bMerged = false;
			int[] aiMergedPos = new int[2];
			
			for(int iCheckColumn = iPosition[1]-1; 0 <= iCheckColumn; iCheckColumn--)
			{
				//in case it merged with other line, saves the position for later checks
				if(!bMerged && a3iSolutionBoard[iPosition[0]][iCheckColumn][3] == 1)
				{
					bMerged = true;
					
					aiMergedPos[0] = iPosition[0];
					aiMergedPos[1] = iCheckColumn;
				}	
								
				//if not blocked and doesnt turn to other directions
				if(a3iSolutionBoard[iPosition[0]][iCheckColumn][1] != 8 && a3iSolutionBoard[iPosition[0]][iCheckColumn][0] != 1 && a3iSolutionBoard[iPosition[0]][iCheckColumn][2] != 1)
				{
					//if no clue found
					if(board[iPosition[0]][iCheckColumn][0] == 0)
					{
						iLeftMaxLine++;
					}
					//if black clue found
					else if(board[iPosition[0]][iCheckColumn][0] == 1)
					{
						iLineLength = iLineLength(a3iSolutionBoard, new int[] {iPosition[0], iCheckColumn}, 0);		
						iOppSideLength = iLineLength(a3iSolutionBoard, new int[] {iPosition[0], iCheckColumn}, 1);
						
						//if first time checking that line(so it hasnt been drawn yet) adds 1 to the length
						if(a3iSolutionBoard[iPosition[0]][iCheckColumn][3] == 0)
						{
							iLineLength++;
						}
						//opposite side must be at least 1 because it has to turn
						if(iOppSideLength == 0)
						{
							iOppSideLength = 1;
						}
						
						//if the clue found can be doable if a line was to be drawn there
						if(iLineLength <= board[iPosition[0]][iCheckColumn][1] - iOppSideLength)
						{
							iLeftMaxLine++;
						}
						
						iCheckColumn = -1;
					}
					//if white clue found
					else if(board[iPosition[0]][iCheckColumn][0] == 2)
					{
						iLineLength = iLineLength(a3iSolutionBoard, new int[] {iPosition[0], iCheckColumn}, 0);
						
						//if first time checking that line(so it hasnt been drawn yet) adds 1 to the length
						if(a3iSolutionBoard[iPosition[0]][iCheckColumn][3] == 0)
						{
							iLineLength++;
						}
						
						//if the clue found can be doable if a line was to be drawn there
						if(iLineLength + iLeftMaxLine <= board[iPosition[0]][iCheckColumn][1] )
						{
							iLeftMaxLine = board[iPosition[0]][iCheckColumn][1];
						}
						else if(bMerged)  //if it merged with the white clue backtracks max line to the merged point
						{
							iLeftMaxLine = iLeftMaxLine - (aiMergedPos[1] - iCheckColumn);
						}
						
						//if the clue found can be doable if a line was to be drawn there
						if(iLineLength+1 <= board[iPosition[0]][iCheckColumn][1])
						{
							iLeftMaxLine = board[iPosition[0]][iCheckColumn][1];
						}
						
						iCheckColumn = -1;
					}
				}
				else
				{
					iCheckColumn = -1;
				}
			}
			
			return iLeftMaxLine;
		}
		else
		{
			return (Integer) null;
		}
		
	}
	
	//Returns the length of the line of the asked point in the x(0) or y(1) axis
	private int iLineLength(int[][][] a3iSolutionBoard, int[] iPosition, int iAxis)
	{
		int iLineLength = 0;
		if(iAxis == 0)
		{
			//check left
			for(int iCheckColumn = iPosition[1]; 0 <= iCheckColumn; iCheckColumn--)
			{
				if(a3iSolutionBoard[iPosition[0]][iCheckColumn][3] == 1)
				{
					iLineLength++;
				}
				else
				{
					iCheckColumn = -1;
				}
			}
			//check right
			for(int iCheckColumn = iPosition[1]; iCheckColumn < a3iSolutionBoard[0].length; iCheckColumn++)
			{
				if(a3iSolutionBoard[iPosition[0]][iCheckColumn][1] == 1)
				{
					iLineLength++;
				}
				else
				{
					iCheckColumn = a3iSolutionBoard.length;
				}
			}
		}
		else if(iAxis == 1)
		{
			//check up
			for(int iCheckRow = iPosition[0]; 0 <= iCheckRow; iCheckRow--)
			{
				if(a3iSolutionBoard[iCheckRow][iPosition[1]][0] == 1)
				{
					iLineLength++;
				}
				else
				{
					iCheckRow = -1;
				}
			}
			//check right
			for(int iCheckRow = iPosition[0]; iCheckRow < a3iSolutionBoard.length; iCheckRow++)
			{
				if(a3iSolutionBoard[iCheckRow][iPosition[1]][2] == 1)
				{
					iLineLength++;
				}
				else
				{
					iCheckRow = a3iSolutionBoard.length;
				}
			}
		}
		return iLineLength;
	}
	
	//checks if the board has a closed loop in the position asked, can also check if it passes by all clues to check victory
	private boolean bClosedLoop(int[][][] board, int[][][] a3iSolutionBoard, int[] aiPosition, boolean bCheckClues)
	{
		int[] aiCurrentPosition = new int [] {aiPosition[0], aiPosition[1]};
		int iCurrDir = -1;
		boolean bPathFound;
				
		int iNumClues = 0; 
		int iCluesPassed = 0;
		
		//Count the number of clues
		if(bCheckClues)
		{
			for(int iRow = 0; iRow < board.length; iRow++)
			{
				for(int iColumn = 0; iColumn < board.length; iColumn++)
				{
					if(board[iRow][iColumn][0] != 0)
					{
						iNumClues++;
					}
				}
			}
		}
		
		
		do
		{
			bPathFound = false;
			for(int iDir = 0; iDir < 4; iDir++)
			{
				if(a3iSolutionBoard[aiCurrentPosition[0]][aiCurrentPosition[1]][iDir] == 1 && iOppositeSide(iDir) != iCurrDir && !bPathFound)
				{					
					bPathFound = true;
					iCurrDir = iDir;
					
					if(iDir == 0)
					{
						aiCurrentPosition[0]--;
					}
					else if(iDir == 1)
					{
						aiCurrentPosition[1]++;
					}
					else if(iDir == 2)
					{
						aiCurrentPosition[0]++;
					}
					else if(iDir == 3)
					{
						aiCurrentPosition[1]--;
					}
										
					
					if(bCheckClues && board[aiCurrentPosition[0]][aiCurrentPosition[1]][0] != 0)
					{
						iCluesPassed++;
					}
				}
			}
			
			if(!bPathFound)
			{
				return false;
			}			
			
		} while(!(aiCurrentPosition[0] == aiPosition[0] && aiCurrentPosition[1] == aiPosition[1]));
		
		
		if(bCheckClues)
		{
			if(iNumClues == iCluesPassed)
			{
				return true;
			}
			else
			{
				return false;
			}
		}
		else			
		{
			return true;
		}
	}
	
	private int[] aiFirstCluePosition(int[][][] board)
	{
		for(int iRow = 0; iRow < board.length; iRow++)
		{
			for(int iColumn = 0; iColumn < board.length; iColumn++)
			{
				if(board[iRow][iColumn][0] != 0)
				{
					return new int[] {iRow, iColumn};
				}
			}
		}
		return null;
	}
	
	private int[][][] a3iCopyArray(int[][][] a3iSolutionBoard)
	{
		int[][][] a2iCopyArray = new int[a3iSolutionBoard.length][a3iSolutionBoard[0].length][4];
		
		for(int iRow = 0; iRow < a3iSolutionBoard.length; iRow++)
		{
			for(int iColumn = 0; iColumn < a3iSolutionBoard[0].length; iColumn++)
			{
				for(int iDir = 0; iDir < 4; iDir++)
				{
					a2iCopyArray[iRow][iColumn][iDir] = a3iSolutionBoard[iRow][iColumn][iDir];
				}
			}
		}
		return a2iCopyArray;
	}

	public static void main(String[] args)
	{    					
		Shingoki a = new Shingoki(new int[][][]   //5x5F  9,838,456
		{
			{{0, 0}, {1, 5}, {0, 0}, {2, 3}, {0, 0}, {0, 0}},
			{{0, 0}, {0, 0}, {0, 0}, {1, 2}, {0, 0}, {0, 0}},
			{{0, 0}, {0, 0}, {0, 0}, {0, 0}, {1, 2}, {0, 0}},
			{{2, 5}, {0, 0}, {1, 2}, {0, 0}, {0, 0}, {0, 0}},
			{{0, 0}, {0, 0}, {2, 2}, {0, 0}, {1, 2}, {0, 0}},
			{{0, 0}, {0, 0}, {0, 0}, {0, 0}, {2, 5}, {0, 0}}
		});
		
		/*Shingoki b = new Shingoki(new int[][][]   //7x7F  9,577,636
		{
			{{0, 0}, {0, 0}, {0, 0}, {0, 0}, {0, 0}, {0, 0}, {0, 0}, {0, 0}},
			{{0, 0}, {0, 0}, {1, 2}, {0, 0}, {0, 0}, {1, 2}, {0, 0}, {0, 0}},
			{{0, 0}, {0, 0}, {1, 4}, {0, 0}, {0, 0}, {0, 0}, {0, 0}, {0, 0}},
			{{0, 0}, {0, 0}, {0, 0}, {0, 0}, {2, 3}, {0, 0}, {0, 0}, {0, 0}},
			{{0, 0}, {0, 0}, {0, 0}, {1, 5}, {0, 0}, {0, 0}, {0, 0}, {2, 4}},
			{{0, 0}, {2, 4}, {0, 0}, {0, 0}, {0, 0}, {0, 0}, {1, 4}, {0, 0}},
			{{0, 0}, {0, 0}, {0, 0}, {0, 0}, {0, 0}, {2, 6}, {0, 0}, {0, 0}},
			{{1, 14}, {0, 0}, {0, 0}, {0, 0}, {0, 0}, {0, 0}, {0, 0}, {0, 0}}
		});*/
		
		/*Shingoki c = new Shingoki(new int[][][]   //7x7F  715,884
		{
			{{0, 0}, {0, 0}, {1, 2}, {1, 3}, {0, 0}, {0, 0}, {1, 2}, {0, 0}},
			{{2, 2}, {0, 0}, {0, 0}, {0, 0}, {0, 0}, {0, 0}, {0, 0}, {0, 0}},
			{{0, 0}, {0, 0}, {0, 0}, {0, 0}, {2, 3}, {0, 0}, {0, 0}, {0, 0}},
			{{0, 0}, {0, 0}, {0, 0}, {0, 0}, {0, 0}, {2, 2}, {0, 0}, {0, 0}},
			{{0, 0}, {0, 0}, {0, 0}, {2, 4}, {0, 0}, {0, 0}, {2, 4}, {0, 0}},
			{{0, 0}, {1, 2}, {0, 0}, {1, 3}, {0, 0}, {0, 0}, {0, 0}, {0, 0}},
			{{2, 4}, {0, 0}, {0, 0}, {0, 0}, {0, 0}, {1, 2}, {0, 0}, {2, 7}},
			{{0, 0}, {1, 2}, {0, 0}, {0, 0}, {0, 0}, {0, 0}, {2, 3}, {0, 0}}
		});*/
	}
}
