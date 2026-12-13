package maze;


/**
 * Navigation actions a {@link Player} can take inside a maze.
 * Each method returns {@code true} if the move succeeded.
 */
public interface Navigator{
    boolean moveUp();
    boolean moveDown();
    boolean moveLeft();
    boolean moveRight();
}
