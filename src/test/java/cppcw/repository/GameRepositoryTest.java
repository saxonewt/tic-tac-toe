package cppcw.repository;

import cppcw.domain.Game;
import cppcw.domain.GameStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.TestPropertySource;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
public class GameRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private GameRepository gameRepository;

    @BeforeEach
    public void setUp() {
        gameRepository.deleteAll();
        entityManager.flush();
    }

    @Test
    public void testCreateAndFindGame() {
        // Create a new game
        Game game = new Game(GameStatus.WAIT_PEER);
        
        // Save the game
        Game savedGame = gameRepository.save(game);
        
        // Verify the game was saved
        assertThat(savedGame.getId()).isNotNull();
        assertThat(savedGame.getStatus()).isEqualTo(GameStatus.WAIT_PEER);
        assertThat(savedGame.getCreatedAt()).isNotNull();
        assertThat(savedGame.getUpdatedAt()).isNotNull();
        
        // Find the game by ID
        Optional<Game> foundGame = gameRepository.findById(savedGame.getId());
        assertThat(foundGame).isPresent();
        assertThat(foundGame.get().getStatus()).isEqualTo(GameStatus.WAIT_PEER);
    }

    @Test
    public void testFindByStatus() {
        // Create games with different statuses
        Game waitingGame = new Game(GameStatus.WAIT_PEER);
        Game activeGame = new Game(GameStatus.X_TURN);
        
        gameRepository.save(waitingGame);
        gameRepository.save(activeGame);
        
        // Find games by status
        List<Game> waitingGames = gameRepository.findByStatus(GameStatus.WAIT_PEER);
        List<Game> activeGames = gameRepository.findByStatus(GameStatus.X_TURN);
        
        // Verify results
        assertThat(waitingGames).hasSize(1);
        assertThat(waitingGames.get(0).getStatus()).isEqualTo(GameStatus.WAIT_PEER);
        
        assertThat(activeGames).hasSize(1);
        assertThat(activeGames.get(0).getStatus()).isEqualTo(GameStatus.X_TURN);
    }

    @Test
    public void testUpdateGameStatus() {
        // Create and save a game
        Game game = new Game(GameStatus.WAIT_PEER);
        Game savedGame = gameRepository.save(game);
        
        // Update the status
        savedGame.setStatus(GameStatus.X_TURN);
        Game updatedGame = gameRepository.save(savedGame);
        
        // Verify the update
        assertThat(updatedGame.getStatus()).isEqualTo(GameStatus.X_TURN);
        assertThat(updatedGame.getUpdatedAt()).isAfter(updatedGame.getCreatedAt());
    }
}