package hu.nye.progtech.rushhour.model;

import java.util.List;
import java.util.Objects;
import java.util.stream.IntStream;

/**
 * Egy 1 dimenziós, rögzített tájolású és legalább 2 egység hosszú járművet
 * reprezentáló immutábilis Value Object.
 */
public final class Vehicle {

    private static final int MIN_LENGTH = 2;

    private final char id;
    private final Position headPosition;
    private final int length;
    private final Orientation orientation;

    /**
     * Létrehoz egy új jármű példányt.
     *
     * @param id           a jármű egyedi karakteres azonosítója
     * @param headPosition a jármű fejpozíciója (legbaloldalibb vagy legfelső cella)
     * @param length       a jármű hossza (legalább 2 egység)
     * @param orientation  a jármű orientációja ({@link Orientation})
     * @throws IllegalArgumentException ha a hossz kisebb mint 2, vagy valamelyik kötelező paraméter null
     */
    public Vehicle(char id, Position headPosition, int length, Orientation orientation) {
        if (headPosition == null) {
            throw new IllegalArgumentException("A jármű kezdőpozíciója nem lehet null!");
        }
        if (orientation == null) {
            throw new IllegalArgumentException("A jármű orientációja nem lehet null!");
        }
        if (length < MIN_LENGTH) {
            throw new IllegalArgumentException(
                    "A jármű hosszának legalább 2 egységnek kell lennie (1x1-es jármű nem engedélyezett): "
                            + length);
        }
        this.id = id;
        this.headPosition = headPosition;
        this.length = length;
        this.orientation = orientation;
    }

    public char getId() {
        return id;
    }

    public Position getHeadPosition() {
        return headPosition;
    }

    public int getLength() {
        return length;
    }

    public Orientation getOrientation() {
        return orientation;
    }

    /**
     * Visszaadja a jármű által a játéktáblán elfoglalt összes cella immutábilis listáját.
     *
     * @return az elfoglalt {@link Position} objektumok listája
     */
    public List<Position> getOccupiedPositions() {
        return IntStream.range(0, length)
                .mapToObj(offset -> orientation == Orientation.HORIZONTAL
                        ? new Position(headPosition.getRow(), headPosition.getCol() + offset)
                        : new Position(headPosition.getRow() + offset, headPosition.getCol()))
                .toList();
    }

    /**
     * Létrehoz egy új {@link Vehicle} példányt a megadott irányba és lépésszámmal eltolt pozícióval.
     *
     * @param direction a mozgatás iránya
     * @param steps     a lépések száma
     * @return az új, eltolt pozíciójú jármű
     */
    public Vehicle withMovedPosition(Direction direction, int steps) {
        return new Vehicle(id, headPosition.move(direction, steps), length, orientation);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Vehicle vehicle = (Vehicle) o;
        return id == vehicle.id
                && length == vehicle.length
                && Objects.equals(headPosition, vehicle.headPosition)
                && orientation == vehicle.orientation;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, headPosition, length, orientation);
    }

    @Override
    public String toString() {
        return "Vehicle{"
                + "id=" + id
                + ", headPosition=" + headPosition
                + ", length=" + length
                + ", orientation=" + orientation
                + '}';
    }
}
