package drawing.handlers;

import drawing.shapes.IShape;
import drawing.ui.DrawingPane;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

import java.util.ArrayList;
import java.util.List;

/**
 * Supprime toutes les formes actuellement sélectionnées.
 */
public class DeleteButtonHandler implements EventHandler<ActionEvent> {

    private DrawingPane drawingPane;

    public DeleteButtonHandler(DrawingPane drawingPane) {
        this.drawingPane = drawingPane;
    }

    @Override
    public void handle(ActionEvent event) {
        // on travaille sur une copie : removeShape retire aussi la forme de la sélection
        List<IShape> toDelete = new ArrayList<>(drawingPane.getSelection());
        for (IShape shape : toDelete) {
            drawingPane.removeShape(shape);
        }
    }
}
