import charts.BarChart;
import charts.PieChart;
import gui.ErrorPanel;
import gui.FilterListener;
import gui.Frame;

import java.awt.Color;
import java.awt.EventQueue;

/**
 * Hauptklasse für die Software zur Wahlanalyse.
 */
public class Wahlergebnisse implements FilterListener {

    /**
     * Main-Methode der App. Startet das Programm.
     *
     * @param args Argumente
     */
    public static void main( String[] args ) {
        // Start einer GUI-Anwendung
        EventQueue.invokeLater(Wahlergebnisse::new);
    }


    /**
     * Programmfenster zur Anzeige der Diagramme.
     */
    private Frame gui;

    /**
     * Verbindung zur Datenbank.
     */
    private DatabaseConnector dbc;

    //ml*
    private String stimmbezirk = null;
    //*ml

    public Wahlergebnisse() {
        /*aufg* 1
        // TODO: Initialisiere eine Verbindung zur lokalen SQlite Datenbank in der Datei "wahlergebnisse.db".
        //       Lies in der Dokumentation zum Abitur NRW, wie die Verbindung hergestellt wird.
        dbc = null;
        *aufg*/
        //ml* 2
        // Verbindung zur Datenbank herstellen
        dbc = new DatabaseConnector(null, 0, "wahlergebnisse.db", null, null);
        //*ml

        // Initialisierung der GUI
        gui = new Frame(this);

        // Dem GUI die Filter hinzufügen
        addFilters();

        // Erstellen der Diagramme
        createChartA();
        createChartB();
        createChartC();
        createChartD();

        // GUI anzeigen
        gui.reveal();
    }

    /**
     * Fügt dem GUI Filter hinzu.
     */
    private void addFilters() {
        dbc.executeStatement(
            "SELECT kuerzel FROM parteien ORDER BY kuerzel"
        );

        //ml*
        if( dbc.getErrorMessage() == null ) {
            QueryResult result = dbc.getCurrentQueryResult();
            String[][] rows = result.getData();
            String[] items = new String[result.getRowCount()];
            for( int i = 0; i < result.getRowCount(); i++ ) {
                items[i] = rows[i][0];
            }
            gui.createFilter("Partei", items);
        }

        dbc.executeStatement(
            "SELECT DISTINCT SUBSTR(nr, 0, 4) FROM wahlbezirke ORDER BY nr"
        );
        //*ml
        if( dbc.getErrorMessage() == null ) {
            QueryResult result = dbc.getCurrentQueryResult();
            String[][] rows = result.getData();
            String[] items = new String[result.getRowCount()];
            for( int i = 0; i < result.getRowCount(); i++ ) {
                items[i] = rows[i][0];
            }
            gui.createFilter("Wahlbezirk", items);
        }
    }

    public void filterChanged( String pFilterName, String pValue ) {
        /*aufg*
        // TODO: Implementieren
        System.out.println("Filter " + pFilterName + " wurde auf " + pValue + " geändert.");
        *aufg*/
        //ml*
        if( pFilterName.equals("Partei") ) {
            gui.removePanel(2);
            createChartC();
        } else if( pFilterName.equals("Wahlbezirk") ) {
            dbc.executeStatement(
                "SELECT DISTINCT SUBSTR(nr, 5) FROM wahlbezirke ORDER BY nr"
            );
            if( dbc.getErrorMessage() == null ) {
                QueryResult result = dbc.getCurrentQueryResult();
                String[][] rows = result.getData();
                String[] items = new String[result.getRowCount()];
                for( int i = 0; i < result.getRowCount(); i++ ) {
                    items[i] = rows[i][0];
                }
                gui.createFilter("Stimmbezirk", items);
            }
        } else if( pFilterName.equals("Stimmbezirk") ) {
            this.stimmbezirk = gui.getFilterItem("Wahlbezirk") + "." + pValue;
            gui.removePanel(0);
            createChartA();
        }
        //*ml
    }

    /**
     * Erstellt das erste Diagramm oben links im Fenster.
     *
     * @return Ein Panel mit dem Diagramm oder ein {@link ErrorPanel} mit einer
     *     Fehlermeldung.
     */
    public void createChartA() {
        // SQL-Abfrage ausführen
        /*aufg* 1
        dbc.executeStatement(
            "SELECT p.kuerzel,p.farbe,s.erststimmen FROM stimmen s INNER JOIN parteien p ON s.partei_id = p.id WHERE wahl_id = 1 AND wahlbezirk_id = 4 ORDER BY erststimmen DESC"
        );
        *aufg*/
        //ml* 2
        if( stimmbezirk == null ) {
            dbc.executeStatement(
                """
                    SELECT p.kuerzel, p.farbe, SUM(s.erststimmen) AS erststimmen
                      FROM stimmen s
                        INNER JOIN parteien p
                          ON s.partei_id = p.id
                      WHERE wahl_id = 1
                      GROUP BY p.id
                        HAVING erststimmen > 1
                      ORDER BY erststimmen DESC
                    """
            );
        } else {
            dbc.executeStatement(
                """
                      SELECT p.kuerzel, p.farbe, SUM(s.erststimmen) AS erststimmen
                        FROM stimmen s
                        INNER JOIN parteien p
                          ON s.partei_id = p.id
                        INNER JOIN wahlbezirke wb
                          ON wb.id = s.wahlbezirk_id
                        WHERE wahl_id = 1
                          AND wb.nr = \"" + stimmbezirk + "\"
                        GROUP BY p.id
                          HAVING erststimmen > 1
                        ORDER BY erststimmen DESC
                    """
            );
        }
        //*ml

        // Abfrage auf Fehler prüfen
        if( dbc.getErrorMessage() == null ) {
            // Säulendiagramm erstellen
            BarChart barChart = new BarChart(
                "Erststimmen",
                "Parteien",
                "Stimmen"
            );

            // Daten aus der Abfrage in passende Datentypen übersetzen
            // und dem Diagramm hinzufügen.
            QueryResult result = dbc.getCurrentQueryResult();
            String[][] rows = result.getData();
            for( int i = 0; i < result.getRowCount(); i++ ) {
                barChart.addValue(
                    rows[i][0],
                    // Erststimmen (Zahl) von String nach double übersetzen
                    Double.parseDouble(rows[i][2]),
                    // Ein Säulendiagramm kann mehrere "Gruppen" enthalten
                    "Erststimmen",
                    // Farbe von String nach "Color" übersetzen
                    Color.decode(rows[i][1])
                );
            }

            // Diagramm-Panel an Index 0 erstellen
            gui.createChartPanel(0, barChart.build());
        } else {
            // Fehler-Panel erstellen
            gui.createErrorPanel(0, dbc.getErrorMessage());
        }
    }

    /**
     * Erstellt das zweite Diagramm oben rechte im Fenster.
     *
     * @return Ein Panel mit dem Diagramm oder ein {@link ErrorPanel} mit einer
     *     Fehlermeldung.
     */
    public void createChartB() {
        /*aufg*
        gui.createErrorPanel(1, "Noch kein Diagramm erstellt.");
        *aufg*/
        //ml*
        dbc.executeStatement(
            """
            SELECT p.kuerzel, p.farbe, SUM(s.zweitstimmen) AS zweitstimmen
              FROM stimmen s
                INNER JOIN parteien p
                  ON s.partei_id = p.id
              WHERE wahl_id = 1
              GROUP BY p.id
                HAVING zweitstimmen > 1
              ORDER BY zweitstimmen DESC
            """
        );

        // Abfrage auf Fehler prüfen
        if( dbc.getErrorMessage() == null ) {
            // Säulendiagramm erstellen
            BarChart barChart = new BarChart(
                "Zweitstimmen",
                "Parteien",
                "Stimmen"
            );

            // Daten aus der Abfrage in passende Datentypen übersetzen
            // und dem Diagramm hinzufügen.
            QueryResult result = dbc.getCurrentQueryResult();
            String[][] rows = result.getData();
            for( int i = 0; i < result.getRowCount(); i++ ) {
                barChart.addValue(
                    rows[i][0],
                    // Erststimmen (Zahl) von String nach double übersetzen
                    Double.parseDouble(rows[i][2]),
                    // Ein Säulendiagramm kann mehrere "Gruppen" enthalten
                    "Zweitstimmen",
                    // Farbe von String nach "Color" übersetzen
                    Color.decode(rows[i][1])
                );
            }

            // Diagramm-Panel erstellen
            gui.createChartPanel(1, barChart.build());
        } else {
            // Fehler-Panel erstellen
            gui.createErrorPanel(1, dbc.getErrorMessage());
        }
        //*ml
    }

    /**
     * Erstellt das dritte Diagramm unten links im Fenster.
     *
     * @return Ein Panel mit dem Diagramm oder ein {@link ErrorPanel} mit einer
     *     Fehlermeldung.
     */
    public void createChartC() {
        /*aufg*
        gui.createErrorPanel(2, "Noch kein Diagramm erstellt.");
        *aufg*/
        //ml*
        // Abfrage ausführen
        dbc.executeStatement(
            """
                SELECT wb.nr, s.erststimmen, p.farbe
                FROM wahlbezirke wb
                  INNER JOIN stimmen s
                    ON s.wahlbezirk_id = wb.id
                  INNER JOIN parteien p
                    ON s.partei_id = p.id""" +
                " WHERE p.kuerzel = \"" + gui.getFilterItem("Partei") + "\"" +
                """
                    ORDER BY erststimmen DESC
                    LIMIT 10
                    """
        );

        // Fehler überprüfung
        if( dbc.getErrorMessage() == null ) {
            // Kreisdiagramm erstellen
            BarChart barChart = new BarChart(
                "Beste Bezirke für " + gui.getFilterItem("Partei"),
                "Stimmbezirk",
                "Erststimmen"

            );

            // Daten übersetzen und dem Diagramm hinzufügen
            QueryResult result = dbc.getCurrentQueryResult();
            String[][] rows = result.getData();
            for( int i = 0; i < result.getRowCount(); i++ ) {
                barChart.addValue(rows[i][0], Double.parseDouble(rows[i][1]), Color.decode(rows[i][2]));
            }

            // Diagramm-Panel erstellen
            gui.createChartPanel(2, barChart.build());
        } else {
            // Fehler-Panel erstellen
            gui.createErrorPanel(2, dbc.getErrorMessage());
        }
        //*ml
    }

    /**
     * Erstellt das vierte Diagramm unten rechte im Fenster.
     *
     * @return Ein Panel mit dem Diagramm oder ein {@link ErrorPanel} mit einer
     *     Fehlermeldung.
     */
    public void createChartD() {
        // Abfrage ausführen
        dbc.executeStatement("SELECT SUBSTR(name,13,3) as name, COUNT(*) as Anzahl FROM wahlbezirke WHERE art = \"Stimmbezirk\" GROUP BY SUBSTR(name,13,3)");

        // Fehler überprüfung
        if( dbc.getErrorMessage() == null ) {
            // Kreisdiagramm erstellen
            PieChart pieChart = new PieChart("Stimmbezirke");

            // Daten übersetzen und dem Diagramm hinzufügen
            QueryResult result = dbc.getCurrentQueryResult();
            String[][] rows = result.getData();
            for( int i = 0; i < result.getRowCount(); i++ ) {
                pieChart.addValue(rows[i][0], Double.parseDouble(rows[i][1]));
            }

            // Diagramm-Panel erstellen
            gui.createChartPanel(3, pieChart.build());
        } else {
            // Fehler-Panel erstellen
            gui.createErrorPanel(3, dbc.getErrorMessage());
        }
    }

}
