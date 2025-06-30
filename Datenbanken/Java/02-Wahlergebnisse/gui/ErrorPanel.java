package gui;

import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

/**
 * Fehler-Panel das eine Fehlermeldung in der GUi der App anzeigt.
 * <p>
 * Erzeugt eine Abfrage einen Fehler, sollte anstatt eines Diagramms die
 * Fehlermeldung des {@code DatabaseConnectors} an ein neues {@code ErrorPanel}
 * übergeben und dem GUI hinzugefügt werden.
 */
public class ErrorPanel extends JPanel {

    /**
     * Erstellt das Panel mit der angegebenen Fehlermeldung.
     *
     * @param errorMessage Die Fehlermeldung.
     */
    public ErrorPanel( String errorMessage ) {
        super();

        this.setPreferredSize(new Dimension(Frame.PREF_PANEL_WIDTH, Frame.PREF_PANEL_HEIGHT));
        this.setBackground(new Color(205, 54, 44));

        JLabel textLabel = new JLabel(errorMessage);
        textLabel.setForeground(Color.WHITE);
        textLabel.setFont(new Font("Arial", Font.BOLD, 14));
        textLabel.setText("Fehler bei der SQL-Abfrage:");

        JTextArea textArea = new JTextArea();
        textArea.setText(errorMessage);
        textArea.setWrapStyleWord(true);
        textArea.setLineWrap(true);
        textArea.setOpaque(false);
        textArea.setEditable(false);
        textArea.setFocusable(false);
        textArea.setBackground(UIManager.getColor("Label.background"));
        textArea.setFont(UIManager.getFont("Label.font"));
//        textArea.setBorder(UIManager.getBorder("Label.border"));
        textArea.setBorder(BorderFactory.createEmptyBorder(
            Frame.PANEL_PADDING, Frame.PANEL_PADDING,
            Frame.PANEL_PADDING, Frame.PANEL_PADDING
        ));
        textArea.setFont(new Font("Courier New", Font.PLAIN, 14));
        textArea.setForeground(Color.WHITE);


        this.setLayout(new BorderLayout());
        this.add(textLabel, BorderLayout.NORTH);
        this.add(textArea, BorderLayout.CENTER);
    }

}
