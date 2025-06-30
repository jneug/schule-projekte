package charts;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.data.category.DefaultCategoryDataset;

import java.awt.Color;
import java.util.HashMap;

/**
 * Klasse zur Erzeugung eines Säulen- oder Balkendiagramms. Nach dem
 * Instanziieren eines neuen Objekts kann mit {@link #setVertical(boolean)} die
 * Richtung des Diagramms umgeschaltet werden.
 * <p>
 * Daten können dem Diagramm mit den {@code #addValue} Methoden hinzugefügt
 * werden. Es können Daten verschiedener Kategorien in "Gruppen" hinzugefügt
 * werden, die als separate Balken / Säulen dargestellt werden. Beispielsweise
 * können so die Daten einer Umfrage nach Geschlechtern separiert dargestellt
 * werden.
 */
public class BarChart {

    private DefaultCategoryDataset dataset;

    private HashMap<String, Color> barColors;

    private String title, valueAxis, categoryAxis;

    private JFreeChart chart;

    private PlotOrientation orientation = PlotOrientation.VERTICAL;

    /**
     * Erstellt ein leeres Diagramm.
     *
     * @param pTitle Titel des Diagramms.
     * @param pCategoryAxis Titel der Kategorien (x-Achse).
     * @param pValueAxis Titel der Werte (y-Achse).
     */
    public BarChart( String pTitle, String pCategoryAxis, String pValueAxis ) {
        dataset = new DefaultCategoryDataset();
        barColors = new HashMap<>();

        title = pTitle;
        valueAxis = pValueAxis;
        categoryAxis = pCategoryAxis;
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
     * @return Titel der x-Achse.
     */
    public String getCategoryAxis() {
        return categoryAxis;
    }

    /**
     * @return Titel der y-Achse.
     */
    public String getValueAxis() {
        return valueAxis;
    }

    /**
     * Ändert die Ausrichtung des Diagramms.
     *
     * @param pVertical {@code true} für ein Säulen-, {@code false} für ein
     *     Balkendiagramm.
     */
    public void setVertical( boolean pVertical ) {
        if( pVertical ) {
            orientation = PlotOrientation.VERTICAL;
        } else {
            orientation = PlotOrientation.HORIZONTAL;
        }
    }

    /**
     * Fügt dem Diagramm einen neuen Datenpunkt hinzu.
     *
     * @param pLabel Bezeichnung des Datenpunktes.
     * @param pValue Wert des Datenpunktes.
     */
    public void addValue( String pLabel, double pValue ) {
        addValue(pLabel, pValue, valueAxis, null);
    }

    /**
     * Fügt dem Diagramm einen neuen Datenpunkt hinzu.
     *
     * @param pLabel Bezeichnung des Datenpunktes.
     * @param pValue Wert des Datenpunktes.
     * @param pColor Farbe für den Datensatz.
     */
    public void addValue( String pLabel, double pValue, Color pColor ) {
        addValue(pLabel, pValue, valueAxis, pColor);
    }

    /**
     * Fügt dem Diagramm einen neuen Datenpunkt hinzu.
     *
     * @param pLabel Bezeichnung des Datenpunktes.
     * @param pValue Wert des Datenpunktes.
     * @param pGroup Gruppe für den Datenpunkt.
     * @param pColor Farbe für den Datensatz.
     */
    public void addValue( String pLabel, double pValue, String pGroup, Color pColor ) {
        dataset.addValue(pValue, pLabel, pGroup);
        if( pColor != null ) {
            barColors.put(pLabel, pColor);
        }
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
            chart = ChartFactory.createBarChart(
                title, categoryAxis, valueAxis, dataset,
                orientation,
                true, true, false
            );

            CategoryPlot plot = chart.getCategoryPlot();
            plot.setBackgroundPaint(Color.WHITE);
            plot.setOutlineVisible(false);
            plot.setDomainGridlinePaint(Color.GRAY);
            plot.setRangeGridlinePaint(Color.GRAY);

            BarRenderer renderer = (BarRenderer) plot.getRenderer();
            renderer.setGradientPaintTransformer(null);
            renderer.setBarPainter(new StandardBarPainter());

            for( int i = 0; i < dataset.getRowCount(); i++ ) {
                String label = (String) dataset.getRowKey(i);
                if( barColors.containsKey(label) ) {
                    renderer.setSeriesPaint(i, barColors.get(label));
                }
            }
        }
        return chart;
    }

}
