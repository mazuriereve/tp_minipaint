package drawing.handlers;

import drawing.shapes.IShape;
import drawing.ui.DrawingPane;

import javafx.event.EventHandler;
import javafx.scene.input.MouseEvent;

/**
 * Déplace d'un seul coup toutes les formes sélectionnées (la sélection est gérée par le SelectionHandler).
 */
public class MouseMoveHandler implements EventHandler<MouseEvent> {

    private DrawingPane drawingPane;

    private double lastSceneX;
    private double lastSceneY;

    public MouseMoveHandler(DrawingPane drawingPane) {
        this.drawingPane = drawingPane;
        drawingPane.addEventHandler(MouseEvent.MOUSE_PRESSED, this);
        drawingPane.addEventHandler(MouseEvent.MOUSE_DRAGGED, this);
    }

    @Override
    public void handle(MouseEvent event) {

        if (event.getEventType().equals(MouseEvent.MOUSE_PRESSED)) {
            lastSceneX = event.getSceneX();
            lastSceneY = event.getSceneY();
        }

        if (event.getEventType().equals(MouseEvent.MOUSE_DRAGGED)) {
            double offsetX = event.getSceneX() - lastSceneX;
            double offsetY = event.getSceneY() - lastSceneY;

            for (IShape shape : drawingPane.getSelection()) {
                shape.offset(offsetX, offsetY);
            }

            lastSceneX = event.getSceneX();
            lastSceneY = event.getSceneY();
        }
    }
}
