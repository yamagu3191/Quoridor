# Quoridor Java Logic

This project contains the core game logic for a two-player Quoridor game.

Implemented rules:

- 9x9 board
- Two players with 10 walls each
- Turn management
- Pawn movement
- Opponent jump movement
- Diagonal movement when a jump is blocked
- Horizontal and vertical wall placement
- Wall overlap and crossing rejection
- Path-to-goal validation after wall placement
- Winner detection

Compile and run the logic checks:

```powershell
javac -encoding UTF-8 -d out src\main\java\quoridor\*.java src\test\java\quoridor\*.java
java -cp out quoridor.QuoridorGameTest
```
