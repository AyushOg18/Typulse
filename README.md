# Typing Speed Game - Typulse

A Java Swing application that measures typing speed and accuracy with dynamic word prompts and multiple difficulty levels.

## Features

- **Three Difficulty Levels**: 
  - **Easy**: Short words (4-6 characters) with 5 seconds per word
  - **Medium**: Medium words (8-12 characters) with 3 seconds per word  
  - **Hard**: Long words (12+ characters) with 2.4 seconds per word
- **Dynamic Word Selection**: Level-specific word lists with increasing complexity
- **Game Over System**: Game ends after 5 missed words
- **Real-time Statistics**: Live tracking of Words Per Minute (WPM), accuracy percentage, and words typed
- **Visual Feedback**: Color-coded feedback for correct (green) and incorrect (red) inputs
- **Timer Integration**: Automatic word progression and overall game timing
- **Enhanced UI**: Modern, colorful interface with organized sections and clear visual hierarchy
- **Miss Counter**: Visual indicator showing remaining chances before game over

## Game Controls

- **Difficulty Selection**: Choose from Easy, Medium, or Hard difficulty levels
- **Start Game**: Begin a new typing session with selected difficulty
- **Reset**: Stop current game and reset all statistics
- **Enter Key**: Submit your typed word for evaluation
- **Input Field**: Type the displayed word and press Enter

## How to Play

1. **Select Difficulty**: Choose your preferred difficulty level from the dropdown
2. Click "Start Game" to begin
3. Type the word displayed in the blue box before the timer expires
4. Press Enter to submit your answer
5. Watch your statistics update in real-time:
   - **Words**: Total words completed correctly
   - **Accuracy**: Percentage of correct characters typed
   - **WPM**: Words Per Minute based on typing speed
   - **Misses**: Number of missed words (game ends at 5 misses)
6. Words automatically change when time expires or when you submit
7. Game ends when you miss 5 words or click "Reset"
8. Click "Reset" to start over with fresh statistics

## Difficulty Levels

### Easy Level
- **Words**: Short, common programming terms (4-6 characters)
- **Time**: 5 seconds per word
- **Examples**: "code", "java", "class", "method", "array"

### Medium Level  
- **Words**: Medium-length technical terms (8-12 characters)
- **Time**: 3 seconds per word
- **Examples**: "programming", "algorithm", "interface", "synchronization"

### Hard Level
- **Words**: Long, complex technical terms (12+ characters)
- **Time**: 2.4 seconds per word
- **Examples**: "implementation", "deserialization", "internationalization", "metaprogramming"

## Compilation and Execution

### Prerequisites
- Java Development Kit (JDK) 8 or higher

### Compile the Game
```bash
javac TypingSpeedGame.java
```

### Run the Game
```bash
java TypingSpeedGame
```

### Alternative: Compile and Run in One Command
```bash
javac TypingSpeedGame.java && java TypingSpeedGame
```

## Game Features Explained

### Word List
The game includes 100 programming-related words covering:
- Programming concepts (algorithms, functions, classes)
- Java-specific terms (polymorphism, encapsulation)
- Data structures (arrays, trees, graphs)
- Sorting algorithms (quick sort, merge sort)
- And many more technical terms

### Scoring System
- **Words Typed**: Incremented when you correctly type a word
- **Accuracy**: Calculated as (correct characters / total characters) × 100
- **WPM**: Calculated as words typed per minute based on elapsed time
- **Misses**: Counted when you type incorrectly or time expires (max 5)

### Visual Feedback
- **Green**: Correct word typed
- **Red**: Incorrect word typed or time expired
- **Blue**: Default word display color
- **Orange/Red Miss Counter**: Changes color as you approach game over

### Game Over Conditions
- **5 Missed Words**: Game ends automatically
- **Final Statistics**: Complete score breakdown shown in dialog

## Tips for Better Performance

1. **Start with Easy**: Master the basics before moving to harder levels
2. **Focus on Accuracy**: It's better to type correctly than quickly
3. **Practice Regularly**: Consistent practice improves both speed and accuracy
4. **Use Proper Typing Technique**: Keep your fingers on the home row
5. **Watch the Timer**: Be aware of time limits for each difficulty level
6. **Don't Panic**: Stay calm when the timer is running low

## Technical Details

- Built with Java Swing for cross-platform compatibility
- Uses Timer class for precise timing measurements
- Implements KeyListener for responsive input handling
- Modular design with separate methods for different game functions

Enjoy improving your typing speed and accuracy!
