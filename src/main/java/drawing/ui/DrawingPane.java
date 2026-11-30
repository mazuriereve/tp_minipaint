package drawing.ui;

import drawing.Observer;
import drawing.handlers.MouseMoveHandler;
import drawing.handlers.SelectionHandler;
import drawing.shapes.IShape;

import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.shape.Rectangle;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * Created by lewandowski on 20/12/2020.
 * Sujet du patron Observer : prévient ses observateurs quand une forme est ajoutée ou supprimée,
 * ou quand la sélection change (c'est le SelectionHandler qui le détecte, le DrawingPane ne fait que relayer).
 */
public class DrawingPane extends Pane implements Iterable<IShape> {

    private MouseMoveHandler mouseMoveHandler;

    private SelectionHandler selectionHandler;

    private List<IShape> shapes;

    private List<Observer> observers;

    public DrawingPane() {
        clipChildren();
        shapes = new ArrayList<>();
        observers = new ArrayList<>();
        selectionHandler = new SelectionHandler(this);
        // le DrawingPane s'abonne à la sélection et relaie l'information à ses propres observateurs
        selectionHandler.addObserver(this::notifyObservers);
        mouseMoveHandler = new MouseMoveHandler(this);
    }

    /**
     * Clips the children of this {@link Region} to its current size.
     * This requires attaching a change listener to the region’s layout bounds,
     * as JavaFX does not currently provide any built-in way to clip children.
     */
    void clipChildren() {
        final Rectangle outputClip = new Rectangle();
        this.setClip(outputClip);

        this.layoutBoundsProperty().addListener((ov, oldValue, newValue) -> {
            outputClip.setWidth(newValue.getWidth());
            outputClip.setHeight(newValue.getHeight());
        });
    }

    public void addShape(IShape shape) {
        shapes.add(shape);
        shape.addShapeToPane(this);
        notifyObservers();
    }

    public void removeShape(IShape shape) {
        if (shapes.remove(shape)) {
            selectionHandler.forget(shape);
            shape.removeShapeFromPane(this);
            notifyObservers();
        }
    }

    /**
     * Formes actuellement sélectionnées (par le SelectionHandler).
     * La liste retournée est en lecture seule : la sélection ne se modifie que par des clics.
     */
    public List<IShape> getSelection() {
        return selectionHandler.getSelection();
    }

    /**
     * Itère sur les formes dessinées. L'itérateur est en lecture seule :
     * pour ajouter ou retirer une forme, il faut passer par addShape / removeShape.
     */
    @Override
    public Iterator<IShape> iterator() {
        return Collections.unmodifiableList(shapes).iterator();
    }

    /**
     * Nombre de formes dessinées.
     */
    public int size() {
        return shapes.size();
    }

    public void clear() {
        selectionHandler.clearSelection();
        for (IShape shape : shapes) {
            shape.removeShapeFromPane(this);
        }
        shapes.clear();
        notifyObservers();
    }

    public void addObserver(Observer observer) {
        observers.add(observer);
    }

    public void removeObserver(Observer observer) {
        observers.remove(observer);
    }

    private void notifyObservers() {
        // copie de la liste : un observateur peut se désabonner pendant la notification
        for (Observer observer : new ArrayList<>(observers)) {
            observer.update();
        }
    }
}