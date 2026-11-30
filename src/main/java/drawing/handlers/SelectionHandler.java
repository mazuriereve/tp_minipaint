package drawing.handlers;

import drawing.Observer;
import drawing.shapes.IShape;
import drawing.ui.DrawingPane;

import javafx.event.EventHandler;
import javafx.scene.input.MouseEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Gère la sélection des formes : clic simple = une seule forme (sauf si elle fait déjà partie de la sélection),
 * MAJ + clic = ajout ou retrait d'une forme de la sélection,
 * clic en dehors des formes = sélection vidée.
 */
public class SelectionHandler implements EventHandler<MouseEvent> {

    private final DrawingPane drawingPane;

    private final List<IShape> selection = new ArrayList<>();

    private final List<Observer> observers = new ArrayList<>();

    public SelectionHandler(DrawingPane drawingPane) {
        this.drawingPane = drawingPane;
        drawingPane.addEventHandler(MouseEvent.MOUSE_PRESSED, this);
    }

    @Override
    public void handle(MouseEvent event) {
        if (!event.getEventType().equals(MouseEvent.MOUSE_PRESSED)) {
            return;
        }

        IShape clicked = null;
        for (IShape shape : drawingPane) {
            if (shape.isOn(event.getX(), event.getY())) {
                clicked = shape;
                break;
            }
        }

        boolean changed = false;
        if (clicked == null) {
            changed = deselectAll();
        } else if (event.isShiftDown()) {
            if (selection.remove(clicked)) {
                clicked.setSelected(false);
            } else {
                select(clicked);
            }
            changed = true;
        } else if (!selection.contains(clicked)) {
            // (si la forme est déjà sélectionnée, on garde la sélection telle quelle,
            deselectAll();
            select(clicked);
            changed = true;
        }

        if (changed) {
            notifyObservers();
        }
    }

    private void select(IShape shape) {
        selection.add(shape);
        shape.setSelected(true);
    }

    /** Désélectionne tout, sans prévenir les observateurs. Retourne true si la sélection a changé. */
    private boolean deselectAll() {
        boolean wasNotEmpty = !selection.isEmpty();
        for (IShape shape : selection) {
            shape.setSelected(false);
        }
        selection.clear();
        return wasNotEmpty;
    }

    /** Désélectionne toutes les formes. */
    public void clearSelection() {
        if (deselectAll()) {
            notifyObservers();
        }
    }

    /** Retire une forme de la sélection (par exemple quand elle est supprimée). */
    public void forget(IShape shape) {
        if (selection.remove(shape)) {
            shape.setSelected(false);
            notifyObservers();
        }
    }

    /** Vue en lecture seule de la sélection courante. */
    public List<IShape> getSelection() {
        return Collections.unmodifiableList(selection);
    }

    public void addObserver(Observer observer) {
        observers.add(observer);
    }

    public void removeObserver(Observer observer) {
        observers.remove(observer);
    }

    private void notifyObservers() {
        for (Observer observer : new ArrayList<>(observers)) {
            observer.update();
        }
    }
}
