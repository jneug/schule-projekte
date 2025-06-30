package charts;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PiePlot;
import org.jfree.data.general.DefaultPieDataset;

import java.awt.Color;
import java.util.HashMap;

/**
 * Klasse zur Erzeugung eines Kreisdiagramms.
 * <p>
 * Daten können dem Diagramm mit den {@code #addValue} Methoden hinzugefügt
 * werden.
 */
public class PieChart {

    private DefaultPieDataset<String> dataset;

    private HashMap<String, Color> pieColors;

    private String title;

    private JFreeChart chart;


    /**
     * Erstellt eine leere Diagramm.
     *
     * @param pTitle Titel des Diagramms.
     */
    public PieChart( String pTitle ) {
        dataset = new DefaultPieDataset<>();
        pieColors = new HashMap<>();

        title = pTitle;
    }

    /**
     * Gibt den Titel des Diagramms zurück.
     *
     * @return Der Titel.
     */
    public String getTitle() {
        return title;
    }

    /**
     * Fügt dem Diagramm einen neuen Datenpunkt hinzu.
     *
     * @param pLabel Bezeichnung des Datenpunktes.
     * @param pValue Wert des Datenpunktes.
     */
    public void addValue( String pLabel, double pValue ) {
        dataset.setValue(pLabel, pValue);
        chart = null;
    }

    /**
     * Fügt dem Diagramm einen neuen Datenpunkt hinzu.
     *
     * @param pLabel Bezeichnung des Datenpunktes.
     * @param pValue Wert des Datenpunktes.
     * @param pColor Farbe für den Datensatz.
     */
    public void addValue( String pLabel, double pValue, Color pColor ) {
        dataset.setValue(pLabel, pValue);
        pieColors.put(pLabel, pColor);
        chart = null;
    }

    /**
     * Erstellt das Diagramm aus den bisher hinzugefügten Datenpunkten. Werden
     * weitere Daten hinzugefügt, muss {@link #build()} erneut aufgerufen
     * werden.
     *
     * @return Das fertig erstellte Diagramm.
     */
    public JFreeChart build() {
        if( chart == null ) {
            chart = ChartFactory.createPieChart(title, dataset);

            PiePlot plot = (PiePlot) chart.getPlot();

            plot.setBackgroundPaint(Color.WHITE);
            plot.setOutlineVisible(false);

            for( int i = 0; i < dataset.getItemCount(); i++ ) {
                String label = dataset.getKey(i);
                plot.setSectionPaint(label, pieColors.get(label));
            }
        }
        return chart;
    }

}
