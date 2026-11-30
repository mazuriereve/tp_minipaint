package drawing.ui;

import drawing.handlers.ClearButtonHandler;
import drawing.handlers.DeleteButtonHandler;
import drawing.handlers.EllipseButtonHandler;
import drawing.handlers.RectangleButtonHandler;
import drawing.handlers.TriangleButtonHandler;

import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;

/**
 * Barre d'outils : contient tous les boutons de l'interface et se charge de les instancier
 * (grâce à la ButtonFactory) et de les relier à leurs handlers.
 */
public class ToolBar extends HBox {

    private Button clearButton;
    private Button deleteButton;
    private Button rectangleButton;
    private Button circleButton;
    private Button triangleButton;

    /** Barre d'outils avec des icônes. */
    public ToolBar(DrawingPane drawingPane) {
        this(drawingPane, ButtonFactory.ICONS_ONLY);
    }

    /** @param style ButtonFactory.ICONS_ONLY ou ButtonFactory.TEXT_ONLY */
    public ToolBar(DrawingPane drawingPane, int style) {
        ButtonFactory factory = new ButtonFactory(style);

        clearButton = factory.createButton(ButtonFactory.CLEAR);
        clearButton.addEventFilter(ActionEvent.ACTION, new ClearButtonHandler(drawingPane));

        deleteButton = factory.createButton(ButtonFactory.DELETE);
        deleteButton.addEventFilter(ActionEvent.ACTION, new DeleteButtonHandler(drawingPane));

        rectangleButton = factory.createButton(ButtonFactory.RECTANGLE);
        rectangleButton.addEventFilter(ActionEvent.ACTION, new RectangleButtonHandler(drawingPane));

        circleButton = factory.createButton(ButtonFactory.CIRCLE);
        circleButton.addEventFilter(ActionEvent.ACTION, new EllipseButtonHandler(drawingPane));

        triangleButton = factory.createButton(ButtonFactory.TRIANGLE);
        triangleButton.addEventFilter(ActionEvent.ACTION, new TriangleButtonHandler(drawingPane));

        getChildren().addAll(clearButton, deleteButton, rectangleButton, circleButton, triangleButton);
        setPadding(new Insets(5));
        setSpacing(5.0);
        getStyleClass().add("toolbar");
    }
}
