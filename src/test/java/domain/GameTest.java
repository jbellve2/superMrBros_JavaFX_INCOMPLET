package domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Proves unitàries de la lògica de la partida de Super Mario Bros.
 */
public class GameTest {

    private static final double STEP = 1.0 / 60.0;

    @Test
    public void newGameStartsPlayingWithScoreZero() {
        Game game = new Game();

        assertTrue(game.isPlaying());
        assertEquals(0, game.getScore());
        assertEquals(0, game.getCoinsCollected());
        assertEquals(Game.INITIAL_LIVES, game.getLives());
        assertFalse(game.isWon());
        assertFalse(game.isGameOver());
    }

    @Test
    public void levelHasFourGoombasSpreadAlongTheMap() {
        Game game = new Game();
        List<Goomba> goombas = game.getGoombas();

        assertEquals(4, goombas.size());
        boolean foundStart = false;
        boolean foundMiddle = false;
        boolean foundEnd = false;
        int i = 0;
        while (i < goombas.size()) {
            double x = goombas.get(i).getX();
            if (x < 20 * Constants.TILE_SIZE) {
                foundStart = true;
            } else if (x > 20 * Constants.TILE_SIZE
                    && x < 34 * Constants.TILE_SIZE) {
                foundMiddle = true;
            } else if (x > 80 * Constants.TILE_SIZE) {
                foundEnd = true;
            }
            i++;
        }
        assertTrue(foundStart);
        assertTrue(foundMiddle);
        assertTrue(foundEnd);
    }

    @Test
    public void groundGoombasAreNotStuckWithPlatformsWhileWalking() {
        Game game = new Game();
        List<Goomba> goombas = game.getGoombas();
        int i = 0;
        while (i < 900) {
            game.update(STEP, false, false);
            int j = 0;
            while (j < goombas.size()) {
                Goomba goomba = goombas.get(j);
                assertFalse(goomba.isStuck(game.getWorld().getPlatforms()),
                        "Goomba " + j + " stuck at x=" + goomba.getX());
                j++;
            }
            i++;
        }
    }

    @Test
    public void middleGoombaWalksBetweenPipesWithoutTouchingThem() {
        Game game = new Game();
        Goomba middle = game.getGoomba(1);
        double pipe1Left = 24 * Constants.TILE_SIZE;
        double pipe1Right = 26 * Constants.TILE_SIZE;
        double pipe2Left = 29 * Constants.TILE_SIZE;
        double pipe2Right = 31 * Constants.TILE_SIZE;
        int i = 0;
        while (i < 900) {
            game.update(STEP, false, false);
            assertFalse(middle.getRect().intersects(
                    new Rect(pipe1Left, 0, pipe1Right - pipe1Left,
                            Constants.WORLD_HEIGHT)));
            assertFalse(middle.getRect().intersects(
                    new Rect(pipe2Left, 0, pipe2Right - pipe2Left,
                            Constants.WORLD_HEIGHT)));
            i++;
        }
    }

    @Test
    public void oneGoombaIsElevatedOnAFloatingPlatform() {
        Game game = new Game();
        List<Goomba> goombas = game.getGoombas();
        Goomba elevated = null;
        int countElevated = 0;
        int i = 0;
        while (i < goombas.size()) {
            if (goombas.get(i).isElevated()) {
                elevated = goombas.get(i);
                countElevated++;
            }
            i++;
        }

        assertEquals(1, countElevated);
        assertTrue(elevated != null);
        double expectedY = 12 * Constants.TILE_SIZE - elevated.getHeight();
        assertEquals(expectedY, elevated.getY(), 0.001);
        assertFalse(elevated.isStuck(game.getWorld().getPlatforms()));
    }

    @Test
    public void elevatedGoombaWalksOnThePlatformWithoutFalling() {
        Game game = new Game();
        Goomba elevated = null;
        int i = 0;
        while (i < game.getGoombas().size()) {
            if (game.getGoombas().get(i).isElevated()) {
                elevated = game.getGoombas().get(i);
            }
            i++;
        }
        assertTrue(elevated != null);
        double platformTop = 12 * Constants.TILE_SIZE;
        double platformLeft = 34 * Constants.TILE_SIZE;
        double platformRight = (34 + 4) * Constants.TILE_SIZE;
        double startY = elevated.getY();

        i = 0;
        while (i < 600) {
            game.update(STEP, false, false);
            assertTrue(elevated.getX() >= platformLeft - 0.001);
            assertTrue(elevated.getX() + elevated.getWidth()
                    <= platformRight + 0.001);
            assertEquals(platformTop - elevated.getHeight(), elevated.getY(), 0.001);
            assertFalse(elevated.isStuck(game.getWorld().getPlatforms()));
            i++;
        }
        assertEquals(startY, elevated.getY(), 0.001);
    }

    @Test
    public void playerFallsAndLandsOnTheGround() {
        Game game = new Game();
        int i = 0;
        while (i < 240) {
            game.update(STEP, false, false);
            i++;
        }

        assertTrue(game.getPlayer().isOnGround());
        double expectedY = Constants.GROUND_ROW * Constants.TILE_SIZE - Player.HEIGHT;
        assertEquals(expectedY, game.getPlayer().getY(), 0.5);
    }

    @Test
    public void groundGoombasRestOnTheGround() {
        Game game = new Game();
        double groundTop = Constants.GROUND_ROW * Constants.TILE_SIZE;
        int i = 0;
        while (i < game.getGoombas().size()) {
            Goomba goomba = game.getGoombas().get(i);
            if (!goomba.isElevated()) {
                assertEquals(groundTop, goomba.getY() + goomba.getHeight(), 0.001);
            }
            i++;
        }
    }

    @Test
    public void playerMovesRightWhenInputIsPressed() {
        Game game = new Game();

        game.update(STEP, false, true);

        assertTrue(game.getPlayer().getX() > 80);
        assertTrue(game.getPlayer().getVelocityX() > 0);
        assertTrue(game.getPlayer().isFacingRight());
    }

    @Test
    public void playerMovesLeftWhenInputIsPressed() {
        Game game = new Game();
        game.getPlayer().setX(160);
        game.getPlayer().setY(250);

        game.update(STEP, true, false);

        assertTrue(game.getPlayer().getX() < 160);
        assertTrue(game.getPlayer().getVelocityX() < 0);
        assertFalse(game.getPlayer().isFacingRight());
    }

    @Test
    public void playerCanJumpFromTheGround() {
        Game game = new Game();
        int i = 0;
        while (i < 240) {
            game.update(STEP, false, false);
            i++;
        }
        assertTrue(game.getPlayer().isOnGround());

        assertTrue(game.jump());

        assertFalse(game.getPlayer().isOnGround());
        assertTrue(game.getPlayer().getVelocityY() < 0);
    }

    @Test
    public void jumpDoesNothingWhenAlreadyPlayingInTheAir() {
        Game game = new Game();
        game.jump();

        assertFalse(game.jump());
    }

    @Test
    public void playerLandsOnAFloatingPlatform() {
        Game game = new Game();
        Player player = game.getPlayer();
        // Plataforma flotant a la columna 34 (fila 12). El Mario cau a sobre
        // evitant àrees dels Goombes.
        double platformLeft = 34 * Constants.TILE_SIZE;
        double platformTop = 12 * Constants.TILE_SIZE;
        player.setX(platformLeft + 60);
        player.setY(platformTop - Player.HEIGHT - 20);
        player.setVelocityY(0);
        int i = 0;
        while (i < 120) {
            game.update(STEP, false, false);
            i++;
        }

        assertTrue(player.isOnGround());
        assertEquals(platformTop - Player.HEIGHT, player.getY(), 0.5);
    }

    @Test
    public void coinIsCollectedAndAddsScore() {
        Game game = new Game();
        // Situa el Mario sobre una moneda del món, lluny dels Goombes.
        Coin coin = game.getWorld().getCoins().get(0);
        game.getPlayer().setX(coin.getX() - 5);
        game.getPlayer().setY(coin.getY() - 30);

        game.update(STEP, false, false);

        assertTrue(coin.isCollected());
        assertEquals(1, game.getCoinsCollected());
        assertEquals(Game.COIN_POINTS, game.getScore());
    }

    @Test
    public void collectedCoinIsNotCountedTwice() {
        Game game = new Game();
        Coin coin = game.getWorld().getCoins().get(0);
        game.getPlayer().setX(coin.getX() - 5);
        game.getPlayer().setY(coin.getY() - 30);
        game.update(STEP, false, false);

        game.update(STEP, false, false);

        assertEquals(1, game.getCoinsCollected());
        assertEquals(Game.COIN_POINTS, game.getScore());
    }

    @Test
    public void goombaIsKilledWhenStompedFromAbove() {
        Game game = new Game();
        // El Goomba 1 camina per terra lliure de blocs a la zona 31-34 cel·les
        // (x=1240..1360), just davant de la plataforma flotant de 34-37.
        Goomba goomba = game.getGoomba(1);
        Player player = game.getPlayer();
        double center = goomba.getX() + goomba.getWidth() / 2.0;
        player.setX(center - Player.WIDTH / 2.0);
        player.setY(goomba.getY() - Player.HEIGHT - 4);
        player.setVelocityY(300);
        player.setOnGround(false);

        // El Mario cau: en el segon pas toca el Goomba per dalt (el Goomba
        // s'ha desplaçat 1 px cap a l'esquerra, encara dins el centre del
        // Mario) i el mata.
        boolean stomped = false;
        int i = 0;
        while (i < 5 && !stomped) {
            game.update(STEP, false, false);
            stomped = !goomba.isAlive();
            i++;
        }

        assertTrue(stomped);
        assertEquals(Game.ENEMY_POINTS, game.getScore());
    }

    @Test
    public void stompingGoombaSlightlyOffCenterKillsIt() {
        Game game = new Game();
        // El Goomba 1 camina per terra lliure (x=1240..1360). Per evitar la
        // canonada de la columna 29 (que acaba a x=1240), el Mario cau sobre
        // el Goomba pel seu costat DRET, desplaçat.
        Goomba goomba = game.getGoomba(1);
        Player player = game.getPlayer();
        // El Goomba s'ha desplaçat 1 px a l'esquerra en el pas; situem el Mario
        // solapant la part dreta del Goomba amb 6 px de solapament, de manera
        // que el centre del Mario (getCenterX) queda FORA de l'ample del Goomba.
        double goombaRightAfterStep = goomba.getX() + goomba.getWidth()
                - Goomba.SPEED * STEP;
        player.setX(goombaRightAfterStep - 6);
        player.setY(goomba.getY() - Player.HEIGHT - 4);
        player.setVelocityY(300);
        player.setOnGround(false);
        double playerCenter = player.getX() + Player.WIDTH / 2.0;
        assertTrue(playerCenter > goombaRightAfterStep,
                "The player's center must be outside the Goomba's width");

        int livesBefore = game.getLives();
        // En els primers passos el Mario baixa fins a tocar el cap del Goomba.
        boolean stomped = false;
        int i = 0;
        while (i < 5 && !stomped) {
            game.update(STEP, false, false);
            stomped = !goomba.isAlive();
            i++;
        }

        assertTrue(stomped);
        assertEquals(Game.ENEMY_POINTS, game.getScore());
        assertEquals(livesBefore, game.getLives());
    }

    @Test
    public void playerLosesLifeWhenTouchingGoombaFromTheSide() {
        Game game = new Game();
        // El Goomba 1 camina per una zona de terra lliure (x=1240..1360) i el
        // seu límit esquerre és 1240, on acaba la canonada de la columna 29
        // (que ocupa 1160..1240). Posem el Mario tocant el costat dret del
        // Goomba, ja avançat, perquè no el toque per dalt.
        Goomba goomba = game.getGoomba(1);
        Player player = game.getPlayer();
        // Avancem uns passos perquè el Goomba s'allunye de la canonada.
        int prep = 0;
        while (prep < 30) {
            game.update(STEP, false, false);
            prep++;
        }
        player.setX(goomba.getX() + goomba.getWidth() - 4);
        player.setY(goomba.getY());
        player.setVelocityY(0);
        player.setOnGround(true);
        int livesBefore = game.getLives();

        boolean lost = false;
        int i = 0;
        while (i < 5 && !lost) {
            game.update(STEP, false, false);
            lost = game.getLives() < livesBefore;
            i++;
        }

        assertTrue(lost);
        assertEquals(livesBefore - 1, game.getLives());
    }

    @Test
    public void reachingTheFlagWinsTheGame() {
        Game game = new Game();
        Rect flag = game.getWorld().getFlagRect();
        game.getPlayer().setX(flag.getX() - 5);
        game.getPlayer().setY(flag.getY() + 20);

        game.update(STEP, false, false);

        assertTrue(game.isWon());
        assertEquals(Game.State.WON, game.getState());
    }

    @Test
    public void reachingTheFlagTopWinsTheGame() {
        Game game = new Game();
        Rect flag = game.getWorld().getFlagRect();
        // El cim del pal de la bandera: qualsevol part del rectangle del
        // jugador que toque la part alta de la bandera guanya.
        game.getPlayer().setX(flag.getX());
        game.getPlayer().setY(flag.getY() + 10);

        game.update(STEP, false, false);

        assertTrue(game.isWon());
        assertEquals(Game.State.WON, game.getState());
    }

    @Test
    public void jumpingFromTheTopOfTheStairsReachesTheFlagTop() {
        Game game = new Game();
        // Busca el darrer escaló (el més alt).
        Platform topStair = null;
        List<Platform> platforms = game.getWorld().getPlatforms();
        int i = 0;
        while (i < platforms.size()) {
            Platform platform = platforms.get(i);
            if (platform.getType() == Platform.Type.STAIR) {
                if (topStair == null
                        || platform.getRect().getX() > topStair.getRect().getX()) {
                    topStair = platform;
                }
            }
            i++;
        }
        assertTrue(topStair != null);
        Player player = game.getPlayer();
        player.setX(topStair.getRect().getX());
        player.setY(topStair.getRect().getY() - Player.HEIGHT);
        player.setOnGround(true);
        player.setVelocityY(0);
        // La distància horitzontal fins a la bandera ha de ser assolible en un
        // salt amb la velocitat màxima de caminada.
        double distanceX = game.getWorld().getFlagRect().getX() - player.getX();
        assertTrue(distanceX > 0);
        double jumpTime = 2.0 * Math.abs(Player.JUMP_SPEED) / Player.GRAVITY;
        double maxDistanceX = Player.MOVE_SPEED * jumpTime;
        assertTrue(distanceX <= maxDistanceX,
                "Flag is too far from the top of the stairs: " + distanceX);
        // El cim de la bandera també ha de quedar dins de l'alçada del salt.
        double distanceY = (player.getY() + Player.HEIGHT)
                - (game.getWorld().getFlagRect().getY() + 20);
        assertTrue(distanceY <= Player.MAX_JUMP_HEIGHT + 0.001);

        // Salt cap a la dreta fins a tocar la bandera.
        assertTrue(game.jump());
        i = 0;
        while (i < 120 && game.isPlaying()) {
            game.update(STEP, false, true);
            i++;
        }

        assertTrue(game.isWon());
    }

    @Test
    public void fallingOutOfTheWorldCostsALife() {
        Game game = new Game();
        game.getPlayer().setY(game.getWorld().getHeight() + 500);
        int livesBefore = game.getLives();

        game.update(STEP, false, false);

        assertEquals(livesBefore - 1, game.getLives());
    }

    @Test
    public void restartRestoresInitialState() {
        Game game = new Game();
        Coin coin = game.getWorld().getCoins().get(0);
        game.getPlayer().setX(coin.getX() - 5);
        game.getPlayer().setY(coin.getY() - 30);
        game.update(STEP, false, false);

        game.restart();

        assertTrue(game.isPlaying());
        assertEquals(0, game.getScore());
        assertEquals(0, game.getCoinsCollected());
        assertEquals(Game.INITIAL_LIVES, game.getLives());
        assertEquals(80, game.getPlayer().getX());
        assertEquals(4, game.getGoombas().size());
        int i = 0;
        while (i < game.getGoombas().size()) {
            assertTrue(game.getGoombas().get(i).isAlive());
            i++;
        }
    }
}
