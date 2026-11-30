package drawing.shapes;

import javafx.scene.layout.Pane;

/**
 * Interface cible du patron Adapter : c'est elle que l'application utilise
 * pour manipuler les formes, à la place de javafx.scene.shape.Shape.
 */
public interface IShape {
    boolean isSelected();

    void setSelected(boolean selected);

    boolean isOn(double x, double y);

    void offset(double x, double y);

    void addShapeToPane(Pane pane);

    void removeShapeFromPane(Pane pane);
}
