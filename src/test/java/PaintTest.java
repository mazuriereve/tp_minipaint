import drawing.PaintApplication;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Shape;
import javafx.stage.Stage;
import javafx.scene.control.Button;
import javafx.scene.input.KeyCode;
import org.junit.Test;
import org.testfx.framework.junit.ApplicationTest;

import drawing.Observer;
import drawing.shapes.IShape;
import drawing.shapes.ShapeAdapter;
import drawing.ui.ButtonFactory;
import drawing.ui.DrawingPane;

import java.util.Iterator;
import java.util.List;

import static org.junit.Assert.*;

public class PaintTest extends ApplicationTest {

    PaintApplication app;

    @Override
    public void start(Stage stage) {
        try {
            app = new PaintApplication();
            app.start(stage);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Test
    public void should_draw_circle_programmatically() {
        interact(() -> {
            app.getDrawingPane().addShape(new ShapeAdapter(new Ellipse(20, 20, 30, 30)));
        });
        Iterator it = app.getDrawingPane().iterator();
        assertTrue(shapeOf(it.next()) instanceof Ellipse);
        assertFalse(it.hasNext());
    }

    @Test
    public void should_draw_circle() {
        // given:
        clickOn("#circle");
        moveBy(60,60);

        // when:
        drag().dropBy(30,30);
        //press(MouseButton.PRIMARY); moveBy(30,30); release(MouseButton.PRIMARY);

        // then:
        Iterator it = app.getDrawingPane().iterator();
        assertTrue(shapeOf(it.next()) instanceof Ellipse);
        assertFalse(it.hasNext());
    }

    @Test
    public void should_draw_rectangle() {
        // given:
        clickOn("#rectangle");
        moveBy(0,60);

        // when:
        drag().dropBy(70,40);

        // then:
        Iterator it = app.getDrawingPane().iterator();
        assertTrue(shapeOf(it.next()) instanceof Rectangle);
        assertFalse(it.hasNext());
    }

    @Test
    public void should_clear() {
        // given:
        clickOn("#rectangle");
        moveBy(30,60).drag().dropBy(70,40);
        clickOn("#circle");
        moveBy(-30,160).drag().dropBy(70,40);

        // when:
        clickOn("#clear");

        // then:
        assertFalse(app.getDrawingPane().iterator().hasNext());
    }

    @Test
    public void should_draw_triangle_programmatically() {
        interact(() -> {
            app.getDrawingPane().addShape(new ShapeAdapter(new Polygon(10, 0, 0, 20, 20, 20)));
        });
        Iterator it = app.getDrawingPane().iterator();
        assertTrue(shapeOf(it.next()) instanceof Polygon);
        assertFalse(it.hasNext());
    }

    @Test
    public void should_draw_triangle() {
        // given:
        clickOn("#triangle");
        moveBy(0, 60);

        // when:
        drag().dropBy(70, 40);

        // then:
        Iterator it = app.getDrawingPane().iterator();
        Object shape = shapeOf(it.next());
        assertTrue(shape instanceof Polygon);
        assertFalse(it.hasNext());

        Polygon triangle = (Polygon) shape;
        assertTrue(triangle.getStyleClass().contains("triangle"));
        assertIsoscelesTriangle(triangle, 70, 40);
    }

    @Test
    public void should_draw_triangle_when_dragging_towards_top_left() {
        // given: l'origine est à droite et en dessous de la destination
        clickOn("#triangle");
        moveBy(100, 150);

        // when:
        drag().dropBy(-70, -40);

        // then: le résultat est le même que dans l'autre sens
        Iterator it = app.getDrawingPane().iterator();
        Object shape = shapeOf(it.next());
        assertTrue(shape instanceof Polygon);
        assertFalse(it.hasNext());
        assertIsoscelesTriangle((Polygon) shape, 70, 40);
    }

    @Test
    public void should_clear_triangles() {
        // given:
        clickOn("#triangle");
        moveBy(30, 60).drag().dropBy(70, 40);
        // when:
        clickOn("#clear");
        // then:
        assertFalse(app.getDrawingPane().iterator().hasNext());
    }

    @Test
    public void should_not_modify_shapes_through_iterator() {
        interact(() -> {
            app.getDrawingPane().addShape(new ShapeAdapter(new Ellipse(20, 20, 30, 30)));
        });
        Iterator<IShape> it = app.getDrawingPane().iterator();
        it.next();
        try {
            it.remove();
            fail("L'itérateur ne devrait pas permettre de supprimer des formes");
        } catch (UnsupportedOperationException expected) {
            // ok : la collection interne est protégée
        }
    }

    /**
     * Vérifie qu'un polygone est un triangle isocèle de la largeur et de la hauteur données càd sommet au milieu en haut, base en bas.
     */
    private void assertIsoscelesTriangle(Polygon triangle, double width, double height) {
        List<Double> p = triangle.getPoints();
        assertEquals(6, p.size());
        double delta = 1.0;
        // sommet au-dessus de la base, centré
        assertTrue(p.get(1) < p.get(3));
        assertEquals((p.get(2) + p.get(4)) / 2, p.get(0), delta);
        // base horizontale
        assertEquals(p.get(3), p.get(5), delta);
        // dimensions
        assertEquals(width, p.get(4) - p.get(2), delta);
        assertEquals(height, p.get(3) - p.get(1), delta);
    }

    @Test
    public void status_bar_should_show_zero_at_start() {
        assertEquals(statusText(0, 0), app.getStatutBar().getText());
    }

    @Test
    public void status_bar_should_count_drawn_shapes() {
        // when:
        clickOn("#rectangle");
        moveBy(30, 60).drag().dropBy(70, 40);
        // then:
        assertEquals(statusText(1, 0), app.getStatutBar().getText());
        // when:
        clickOn("#circle");
        moveBy(-30, 160).drag().dropBy(70, 40);
        // then:
        assertEquals(statusText(2, 0), app.getStatutBar().getText());
    }

    @Test
    public void status_bar_should_be_updated_when_a_shape_is_removed() {
        IShape ellipse = new ShapeAdapter(new Ellipse(20, 20, 30, 30));
        interact(() -> app.getDrawingPane().addShape(ellipse));
        assertEquals(statusText(1, 0), app.getStatutBar().getText());

        interact(() -> app.getDrawingPane().removeShape(ellipse));
        assertEquals(statusText(0, 0), app.getStatutBar().getText());
    }

    @Test
    public void status_bar_should_be_reset_by_clear() {
        // given:
        clickOn("#triangle");
        moveBy(30, 60).drag().dropBy(70, 40);
        assertEquals(statusText(1, 0), app.getStatutBar().getText());
        // when:
        clickOn("#clear");
        // then:
        assertEquals(statusText(0, 0), app.getStatutBar().getText());
    }

    @Test
    public void observer_should_be_notified_until_it_is_removed() {
        int[] calls = {0};
        Observer observer = () -> calls[0]++;
        DrawingPane pane = app.getDrawingPane();

        pane.addObserver(observer);
        interact(() -> pane.addShape(new ShapeAdapter(new Ellipse(20, 20, 30, 30))));
        assertEquals(1, calls[0]);

        pane.removeObserver(observer);
        interact(() -> pane.addShape(new ShapeAdapter(new Ellipse(20, 20, 30, 30))));
        assertEquals(1, calls[0]);
    }

    private Shape shapeOf(Object iShape) {
        return ((ShapeAdapter) iShape).getShape();
    }

    @Test
    public void adapter_should_tell_if_a_point_is_on_the_shape() {
        ShapeAdapter adapter = new ShapeAdapter(new Rectangle(10, 10, 50, 50));
        assertTrue(adapter.isOn(30, 30));
        assertFalse(adapter.isOn(200, 200));
    }

    @Test
    public void adapter_should_offset_the_shape() {
        Rectangle rectangle = new Rectangle(10, 10, 50, 50);
        ShapeAdapter adapter = new ShapeAdapter(rectangle);
        adapter.offset(5, 7);
        adapter.offset(5, 7);
        assertEquals(10, rectangle.getTranslateX(), 0.001);
        assertEquals(14, rectangle.getTranslateY(), 0.001);
        assertTrue(adapter.isOn(65, 70));
    }

    @Test
    public void adapter_should_add_and_remove_the_real_shape_to_a_pane() {
        Rectangle rectangle = new Rectangle(10, 10, 50, 50);
        ShapeAdapter adapter = new ShapeAdapter(rectangle);
        javafx.scene.layout.Pane pane = new javafx.scene.layout.Pane();
        adapter.addShapeToPane(pane);
        assertTrue(pane.getChildren().contains(rectangle));
        adapter.removeShapeFromPane(pane);
        assertFalse(pane.getChildren().contains(rectangle));
    }

    @Test
    public void adapter_should_toggle_the_selected_style_class() {
        Rectangle rectangle = new Rectangle(10, 10, 50, 50);
        ShapeAdapter adapter = new ShapeAdapter(rectangle);
        assertFalse(adapter.isSelected());

        adapter.setSelected(true);
        assertTrue(adapter.isSelected());
        assertTrue(rectangle.getStyleClass().contains("selected"));

        adapter.setSelected(false);
        assertFalse(adapter.isSelected());
        assertFalse(rectangle.getStyleClass().contains("selected"));
    }


    private Rectangle addRectangle(double x, double y) {
        Rectangle rectangle = new Rectangle(x, y, 50, 50);
        interact(() -> app.getDrawingPane().addShape(new ShapeAdapter(rectangle)));
        return rectangle;
    }

    @Test
    public void clicking_a_shape_should_select_it_and_clicking_elsewhere_should_clear() {
        // given
        Rectangle rectangle = addRectangle(100, 100);
        // when
        clickOn(rectangle);
        // then
        assertEquals(1, app.getDrawingPane().getSelection().size());
        assertTrue(app.getDrawingPane().getSelection().get(0).isSelected());
        assertTrue(rectangle.getStyleClass().contains("selected"));
        // when
        moveBy(300, 0).clickOn();
        // then:
        assertTrue(app.getDrawingPane().getSelection().isEmpty());
        assertFalse(rectangle.getStyleClass().contains("selected"));
    }

    @Test
    public void shift_click_should_extend_and_reduce_the_selection() {
        // given
        Rectangle first = addRectangle(100, 100);
        Rectangle second = addRectangle(300, 100);
        // when
        clickOn(first);
        press(KeyCode.SHIFT);
        clickOn(second);
        release(KeyCode.SHIFT);
        // then
        assertEquals(2, app.getDrawingPane().getSelection().size());
        // when
        press(KeyCode.SHIFT);
        clickOn(second);
        release(KeyCode.SHIFT);
        // then
        assertEquals(1, app.getDrawingPane().getSelection().size());
        assertFalse(second.getStyleClass().contains("selected"));
        // when
        clickOn(second);
        // then
        assertEquals(1, app.getDrawingPane().getSelection().size());
        assertFalse(first.getStyleClass().contains("selected"));
    }

    @Test
    public void dragging_should_move_all_selected_shapes() {
        // given: deux formes sélectionnées
        Rectangle first = addRectangle(100, 100);
        Rectangle second = addRectangle(300, 100);
        clickOn(first);
        press(KeyCode.SHIFT);
        clickOn(second);
        release(KeyCode.SHIFT);
        // when
        drag(second).dropBy(40, 25);
        // then
        assertEquals(40, first.getTranslateX(), 1.0);
        assertEquals(25, first.getTranslateY(), 1.0);
        assertEquals(40, second.getTranslateX(), 1.0);
        assertEquals(25, second.getTranslateY(), 1.0);
    }

    @Test
    public void clear_should_empty_the_selection() {
        // given
        Rectangle rectangle = addRectangle(100, 100);
        clickOn(rectangle);
        assertEquals(1, app.getDrawingPane().getSelection().size());
        // when
        clickOn("#clear");
        // then
        assertTrue(app.getDrawingPane().getSelection().isEmpty());
    }

    private String statusText(int shapes, int selected) {
        return "Nombre de formes : " + shapes + " | Formes sélectionnées : " + selected;
    }

    @Test
    public void status_bar_should_show_selection_count() {
        // given
        Rectangle first = addRectangle(100, 100);
        Rectangle second = addRectangle(300, 100);
        assertEquals(statusText(2, 0), app.getStatutBar().getText());
        // when / then
        clickOn(first);
        assertEquals(statusText(2, 1), app.getStatutBar().getText());
        press(KeyCode.SHIFT);
        clickOn(second);
        release(KeyCode.SHIFT);
        assertEquals(statusText(2, 2), app.getStatutBar().getText());
        moveBy(300, 0).clickOn();
        assertEquals(statusText(2, 0), app.getStatutBar().getText());
    }

    @Test
    public void drawing_pane_observers_should_be_notified_only_when_selection_really_changes() {
        // given
        Rectangle rectangle = addRectangle(100, 100);
        int[] calls = {0};
        app.getDrawingPane().addObserver(() -> calls[0]++);
        // when
        clickOn(rectangle);
        // then
        assertEquals(1, calls[0]);
        // when
        clickOn(rectangle);
        // then:
        assertEquals(1, calls[0]);
        // when
        moveBy(300, 0).clickOn();
        // then
        assertEquals(2, calls[0]);
        // when
        clickOn();
        // then
        assertEquals(2, calls[0]);
    }

    @Test
    public void delete_should_remove_selected_shapes_only() {
        // given
        Rectangle first = addRectangle(100, 100);
        Rectangle second = addRectangle(300, 100);
        Rectangle third = addRectangle(500, 100);
        clickOn(first);
        press(KeyCode.SHIFT);
        clickOn(second);
        release(KeyCode.SHIFT);
        // when
        clickOn("#delete");
        // then
        Iterator<IShape> it = app.getDrawingPane().iterator();
        assertSame(third, shapeOf(it.next()));
        assertFalse(it.hasNext());
        assertEquals(statusText(1, 0), app.getStatutBar().getText());
    }

    @Test
    public void delete_should_empty_the_selection() {
        // given
        Rectangle rectangle = addRectangle(100, 100);
        clickOn(rectangle);
        assertEquals(1, app.getDrawingPane().getSelection().size());
        // when
        clickOn("#delete");
        // then
        assertTrue(app.getDrawingPane().getSelection().isEmpty());
        assertFalse(app.getDrawingPane().iterator().hasNext());
    }

    @Test
    public void delete_without_selection_should_do_nothing() {
        // given
        addRectangle(100, 100);
        // when
        clickOn("#delete");
        // then
        assertEquals(1, app.getDrawingPane().size());
    }

    @Test
    public void factory_should_create_text_only_buttons() {
        Button button = new ButtonFactory(ButtonFactory.TEXT_ONLY).createButton(ButtonFactory.RECTANGLE);
        assertEquals("Rectangle", button.getText());
        assertNull(button.getGraphic());
        assertEquals(ButtonFactory.RECTANGLE, button.getId());
    }

    @Test
    public void factory_should_create_icon_only_buttons_with_a_tooltip() {
        Button button = new ButtonFactory(ButtonFactory.ICONS_ONLY).createButton(ButtonFactory.DELETE);
        assertTrue(button.getText().isEmpty());
        assertNotNull(button.getGraphic());
        assertEquals("Delete", button.getTooltip().getText());
        assertEquals(ButtonFactory.DELETE, button.getId());
    }

    @Test(expected = IllegalArgumentException.class)
    public void factory_should_refuse_an_unknown_button() {
        new ButtonFactory(ButtonFactory.TEXT_ONLY).createButton("unknown");
    }

    @Test(expected = IllegalArgumentException.class)
    public void factory_should_refuse_an_unknown_style() {
        new ButtonFactory(42);
    }

}
