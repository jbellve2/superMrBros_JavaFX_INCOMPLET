package domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Proves unitàries del moviment i del salt del Mario.
 */
public class PlayerTest {

    @Test
    public void playerAcceleratesToTheRight() {
        Player player = new Player(100, 100);

        player.applyHorizontalInput(false, true, 0.1);

        assertTrue(player.getVelocityX() > 0);
        assertTrue(player.isFacingRight());
    }

    @Test
    public void playerCannotExceedMaximumSpeed() {
        Player player = new Player(100, 100);
        int i = 0;
        while (i < 100) {
            player.applyHorizontalInput(false, true, 0.1);
            i++;
        }

        assertEquals(Player.MOVE_SPEED, player.getVelocityX(), 0.001);
    }

    @Test
    public void playerDeceleratesWithoutInput() {
        Player player = new Player(100, 100);
        player.applyHorizontalInput(false, true, 0.2);

        player.applyHorizontalInput(false, false, 0.5);

        assertEquals(0, player.getVelocityX(), 0.001);
    }

    @Test
    public void jumpOnlyWorksOnGround() {
        Player player = new Player(100, 100);

        assertFalse(player.jump());

        player.setOnGround(true);
        assertTrue(player.jump());
        assertTrue(player.getVelocityY() < 0);
        assertFalse(player.isOnGround());
    }

    @Test
    public void gravityIncreasesFallingSpeed() {
        Player player = new Player(100, 100);

        player.applyGravity(0.1);

        assertTrue(player.getVelocityY() > 0);
    }

    @Test
    public void deadPlayerCannotMoveOrJump() {
        Player player = new Player(100, 100);
        player.setOnGround(true);
        player.kill();

        player.applyHorizontalInput(false, true, 0.2);

        assertEquals(0, player.getVelocityX());
        assertFalse(player.jump());
    }
}
