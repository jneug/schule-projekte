package gui;

import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.HashMap;


/**
 * Hauptfenster der Anwendung. Das Fenster ist in vier Bereiche aufgeteilt, in
 * denen jeweils ein Diagramm dargestellt werden kann.
 * <p>
 * Das {@code Frame} kann Panele erstellen, in denen entweder ein
 * {@link JFreeChart Diagramm} oder eine {@link ErrorPanel Fehlermeldung}
 * dargestellt werden kann.
 */
public class Frame extends JFrame implements ActionListener {

    // Statische KLassenvariablen zur Konfiguration
    public static final int PREF_PANEL_WIDTH = 400;

    public static final int PREF_PANEL_HEIGHT = 280;

    public static final int PANEL_PADDING = 10;

    public final static Color PANEL_BACKGROUND = Color.WHITE;


    private JPanel guiPanel = new JPanel();

    private JPanel chartsPanel = new JPanel();

    private HashMap<String, SelectPanel> filters = new HashMap<>(4);

    private FilterListener app;

    /**
     * Erstellt ein GUI-Fenster.
     */
    public Frame( FilterListener pApp ) {
        super("Bundestagswahl 2025");

        app = pApp;

        chartsPanel.setLayout(new GridLayout(2, 2));
        guiPanel.setLayout(new FlowLayout(FlowLayout.RIGHT));

        setLayout(new BorderLayout());
        add(guiPanel, BorderLayout.PAGE_START);
        add(chartsPanel, BorderLayout.CENTER);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    /**
     * Zeigt das Fenster an, nachdem alle Panele hinzugefügt wurden.
     */
    public void reveal() {
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    public void createFilter( String pFilterName, String[] pItems ) {
        if( filters.containsKey(pFilterName) ) {
            guiPanel.remove(filters.remove(pFilterName));
        }

        SelectPanel panel = new SelectPanel(pFilterName, pItems);
        panel.addActionListener(this);
        filters.put(pFilterName, panel);
        guiPanel.add(panel);


        revalidate();
    }

    public String getFilterItem( String pFilterName ) {
        SelectPanel panel = filters.get(pFilterName);
        return panel.getSelected();
    }

    public void removeFilter( String pFilterName ) {
        SelectPanel panel = filters.remove(pFilterName);
        remove(panel);
    }

    @Override
    public void actionPerformed( ActionEvent e ) {
        SelectPanel panel = (SelectPanel)e.getSource();

        String name = panel.getName();
        String item = panel.getSelected();

        app.filterChanged(name, item);
    }

    /**
     * Erstellt ein Panel mit einem Diagramm für die Anzeige im GUI-Fenster.
     *
     * @param pChart Das Diagramm, das angezeigt werden soll.
     * @return Das Panel mit dem Diagramm.
     */
    public void createChartPanel( JFreeChart pChart ) {
        createChartPanel(chartsPanel.getComponentCount(), pChart);
    }

    public void createChartPanel( int pIndex, JFreeChart pChart ) {
        ChartPanel chartPanel = new ChartPanel(pChart);
        chartPanel.setBorder(BorderFactory.createEmptyBorder(
            PANEL_PADDING, PANEL_PADDING, PANEL_PADDING, PANEL_PADDING
        ));
        chartPanel.setBackground(PANEL_BACKGROUND);
        chartPanel.setPreferredSize(new Dimension(PREF_PANEL_WIDTH, PREF_PANEL_HEIGHT));
        chartsPanel.add(chartPanel, pIndex);

        pack();
        revalidate();
    }

    /**
     * Erstellt ein neues Fehler-Panel für die Anzeige einer Fehlermeldung.
     *
     * @param pErrorMessage Die Fehlermeldung.
     * @return Das Fehler-Panel.
     */
    public void createErrorPanel( String pErrorMessage ) {
        createErrorPanel(chartsPanel.getComponentCount(), pErrorMessage);
    }

    public void createErrorPanel( int pIndex, String pErrorMessage ) {
        chartsPanel.add(new ErrorPanel(pErrorMessage), pIndex);
        pack();
        revalidate();
    }

    /**
     * Entfernt ein Panel (Diagramm oder Error) aus dem Fenster.
     * @param pIndex Index (ab 0) des Panels.
     */
    public void removePanel( int pIndex ) {
        chartsPanel.remove(pIndex);
    }

}
