package drawing.shapes;

import javafx.scene.layout.Pane;
import javafx.scene.shape.Shape;

/**
 * Adaptateur du patron Adapter : adapte une {@link Shape} JavaFX (la classe à adapter)
 * à l'interface {@link IShape} (l'interface cible).
 */
public class ShapeAdapter implements IShape {

    private static final String SELECTED_STYLE_CLASS = "selected";

    /** La forme réellement dessinée (l'objet adapté). */
    private final Shape shape;

    private boolean selected;

    public ShapeAdapter(Shape shape) {
        this.shape = shape;
    }

    /**
     * Donne accès à la forme JavaFX adaptée (utile pour les tests, pas pour l'application).
     */
    public Shape getShape() {
        return shape;
    }

    @Override
    public boolean isSelected() {
        return selected;
    }

    @Override
    public void setSelected(boolean selected) {
        this.selected = selected;
        if (selected) {
            if (!shape.getStyleClass().contains(SELECTED_STYLE_CLASS)) {
                shape.getStyleClass().add(SELECTED_STYLE_CLASS);
            }
        } else {
            shape.getStyleClass().remove(SELECTED_STYLE_CLASS);
        }
    }

    @Override
    public boolean isOn(double x, double y) {
        return shape.getBoundsInParent().contains(x, y);
    }

    @Override
    public void offset(double x, double y) {
        shape.setTranslateX(shape.getTranslateX() + x);
        shape.setTranslateY(shape.getTranslateY() + y);
    }

    @Override
    public void addShapeToPane(Pane pane) {
        pane.getChildren().add(shape);
    }

    @Override
    public void removeShapeFromPane(Pane pane) {
        pane.getChildren().remove(shape);
    }
}
