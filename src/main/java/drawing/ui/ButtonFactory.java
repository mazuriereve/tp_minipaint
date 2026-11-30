package drawing.ui;

import javafx.scene.control.Button;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.net.URL;

/**
 * Fabrique « simple » de boutons : regroupe la création et la configuration des boutons de l'interface.
 * <p>
 * Selon le style choisi à la construction, les boutons ont soit une icône (le texte devient une info-bulle),
 * soit seulement du texte.
 */
public class ButtonFactory {

    // Valeurs possibles du paramètre buttonName de createButton
    public static final String CLEAR = "clear";
    public static final String DELETE = "delete";
    public static final String RECTANGLE = "rectangle";
    public static final String CIRCLE = "circle";
    public static final String TRIANGLE = "triangle";

    // Valeurs possibles du style de la fabrique
    public static final int ICONS_ONLY = 0;
    public static final int TEXT_ONLY = 1;

    private static final int ICON_SIZE = 24;

    private final int style;

    public ButtonFactory(int style) {
        if (style != ICONS_ONLY && style != TEXT_ONLY) {
            throw new IllegalArgumentException("Style inconnu : " + style);
        }
        this.style = style;
    }

    /**
     * Crée un bouton. Son identifiant (id) est le nom du bouton, ce qui permet de le retrouver (CSS, tests).
     *
     * @param buttonName l'une des constantes CLEAR, DELETE, RECTANGLE, CIRCLE, TRIANGLE
     */
    public Button createButton(String buttonName) {
        String label = labelOf(buttonName);

        Button button = new Button();
        button.setId(buttonName);

        if (style == TEXT_ONLY) {
            button.setText(label);
        } else {
            Image icon = loadIcon(buttonName);
            if (icon == null) {
                // icône introuvable : on affiche le texte plutôt qu'un bouton vide
                button.setText(label);
            } else {
                button.setGraphic(new ImageView(icon));
            }
            button.setTooltip(new Tooltip(label));
        }
        return button;
    }

    private String labelOf(String buttonName) {
        switch (buttonName) {
            case CLEAR:
                return "Clear";
            case DELETE:
                return "Delete";
            case RECTANGLE:
                return "Rectangle";
            case CIRCLE:
                return "Circle";
            case TRIANGLE:
                return "Triangle";
            default:
                throw new IllegalArgumentException("Bouton inconnu : " + buttonName);
        }
    }

    private Image loadIcon(String buttonName) {
        URL url = ButtonFactory.class.getResource("/icons/" + buttonName + ".png");
        if (url == null) {
            return null;
        }
        return new Image(url.toExternalForm(), ICON_SIZE, ICON_SIZE, true, true);
    }
}
