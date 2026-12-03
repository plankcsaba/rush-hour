package hu.nye.progtech.rushhour.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import hu.nye.progtech.rushhour.model.BoardState;
import hu.nye.progtech.rushhour.model.Orientation;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.model.Vehicle;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FileBoardRepositoryTest {

    @TempDir
    Path tempDir;

    private FileBoardRepository repository;

    @BeforeEach
    void setUp() {
        repository = new FileBoardRepository();
    }

    private BoardState sampleBoard() {
        return BoardState.builder()
                .withDimensions(6, 12)
                .withExitA(new Position(2, 11))
                .withExitB(new Position(3, 0))
                .withVehicles(List.of(
                        new Vehicle('A', new Position(2, 1), 2, Orientation.HORIZONTAL),
                        new Vehicle('B', new Position(3, 9), 2, Orientation.HORIZONTAL),
                        new Vehicle('C', new Position(1, 4), 3, Orientation.VERTICAL)
                ))
                .build();
    }

    @Test
    void saveToTxtAndLoadFromTxtShouldRoundTripBoardState() throws Exception {
        BoardState original = sampleBoard();
        Path file = tempDir.resolve("board.txt");

        repository.saveToTxt(original, file);
        BoardState loaded = repository.loadFromTxt(file);

        assertEquals(original, loaded);
    }

    @Test
    void saveToXmlAndLoadFromXmlShouldRoundTripBoardState() throws Exception {
        BoardState original = sampleBoard();
        Path file = tempDir.resolve("game.xml");

        repository.saveToXml(original, file);
        BoardState loaded = repository.loadFromXml(file);

        assertEquals(original, loaded);
    }

    @Test
    void loadFromXmlShouldThrowExceptionWhenXmlIsMalformed() throws Exception {
        Path file = tempDir.resolve("invalid.xml");
        Files.writeString(file, "<not-valid-xml>");

        assertThrows(Exception.class, () -> repository.loadFromXml(file));
    }

    @Test
    void validateBoardStateShouldRejectMissingHeroVehicle() {
        BoardState missingHeroB = BoardState.builder()
                .withDimensions(6, 12)
                .withExitA(new Position(2, 11))
                .withExitB(new Position(3, 0))
                .withVehicles(List.of(
                        new Vehicle('A', new Position(2, 1), 2, Orientation.HORIZONTAL)
                ))
                .build();

        assertThrows(IllegalArgumentException.class, () -> repository.validateBoardState(missingHeroB));
    }

    @Test
    void singleCellVehicleShouldBeRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new Vehicle('A', new Position(2, 1), 1, Orientation.HORIZONTAL));
    }
}
