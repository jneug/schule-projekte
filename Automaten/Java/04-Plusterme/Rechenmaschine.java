import java.util.Scanner;

/**
 * Hauptklasse des Projekts
 */
public class Rechenmaschine {

    public static void main(String[] args) {
        new Rechenmaschine();
    }

    private List<Token> tokenlist;

    private String fehler = null;

    private int result;

    public Rechenmaschine() {
        Scanner input = new Scanner(System.in);

        while( true ) {
            tokenlist = new List<>();
            System.out.println("Gib einen Plusterm ein und bestätige mit ENTER (quit zum Beenden): ");

            String eingabe = input.nextLine();

            if( eingabe.equalsIgnoreCase("quit") ) {
                break;
            }

            if( !scanne(eingabe) ) {
                System.out.println("Fehler bei der lexikalischen Analyse:");
                System.out.println(fehler);
            }

            if( !parse() ) {
                System.out.println("Fehler bei der syntaktischen Analyse:");
                System.out.println(fehler);
            }

            if( fehler == null ) {
                run();
                System.out.println("Ergebnis der Ausführung: " + result);
            }

            fehler = null;
        }
        input.close();
    }

    public boolean scanne( String pEingabe ) {
        char[] eingabe = pEingabe.toCharArray();

        // Zustand des Automaten
        int state = 0;
        // Token, dass aktuelle erstellt wird
        String currentToken = "";

        for( char buchstabe: eingabe ) {
            switch( state ) {
                // Zustand 0
                case 0:
                    switch( buchstabe ) {
                        // Zustand q0, Eingabe "0"
                        case '0':
                            tokenlist.append(new Token("OPERAND", "0"));
                            // Wechsel in Zustand 2
                            state = 2;
                            break;

                        // Zustand q0, Eingabe "1" bis "9"
                        case '1':
                        case '2':
                        case '3':
                        case '4':
                        case '5':
                        case '6':
                        case '7':
                        case '8':
                        case '9':
                            // Die Ziffer wird an das aktuelle Token angehängt,
                            // da weitere folgen können.
                            currentToken += buchstabe;
                            // Wechsel in Zustand 1
                            state = 1;
                            break;

                        // Zustand q0, Eingabe "+"
                        case '+':
                            fehler = "Fehler im Wort " +pEingabe+ ":\nDas Wort darf nicht mit + beginnen!";
                            return false;

                        // Zustand q0, Unbekannte Eingabe
                        default:
                            fehler = "Fehler im Wort " +pEingabe+ ":\nDer Buchstabe " + buchstabe + " gehört nicht zur Sprache!";
                            return false;
                    }
                    break;

                // Zustand 1
                case 1:
                    switch( buchstabe ) {
                        // Zustand q1, Eingabe "+"
                        case '+':
                            // letztes Token (Operand) ist fertig,
                            // an die Tokenliste anhängen und neues anfangen
                            tokenlist.append(new Token("OPERAND", currentToken));
                            currentToken = "";
                            // Neues Operator Token erstellen
                            tokenlist.append(new Token("OPERATOR", "+"));
                            // Wechsel in Zustand 3
                            state = 3;
                            break;

                        // Zustand q1, Eingabe "1" bis "9"
                        case '0':
                        case '1':
                        case '2':
                        case '3':
                        case '4':
                        case '5':
                        case '6':
                        case '7':
                        case '8':
                        case '9':
                            // Weitere Ziffern an aktuelles Token anhängen
                            currentToken += buchstabe;
                            // Bleiben in Zustand 1
                            state = 1;
                            break;

                        // Zustand q1, Unbekannte Eingabe
                        default:
                            fehler = "Fehler im Wort " +pEingabe+ ":\nDer Buchstabe " + buchstabe + " gehört nicht zur Sprache!";
                            return false;
                    }
                    break;


                case 2:
                    switch( buchstabe ) {

                    }
                    break;
            }
        }


        // Wenn in Endzustand (3 oder 4), alles ok
        if( state == 3 || state == 4 ) {
            // Die letzte Folge an Ziffern noch als neues Token einfügen
            if( currentToken.length() > 0 ) {
                tokenlist.append(new Token("OPERAND", currentToken));
            }
            return true;
        } else {
            fehler = "Fehler im Wort " +pEingabe;
            return false;
        }
    }

    public boolean parse() {
        int state = 0;

        tokenlist.toFirst();
        while( tokenlist.hasAccess() ) {
            Token currentToken = tokenlist.getContent();

            switch( state ) {
                case 0:
                    if( currentToken.getType().equals("OPERATOR") ) {
                        fehler = "Rechenterm darf nicht mit einem Operator starten!";
                        return false;
                    } else if( currentToken.getType().equals("OPERAND") ) {
                        state = 1;
                    } else {
                        fehler = "Unbekanntes Token: "+currentToken.getType();
                        return false;
                    }
                    break;


                case 1:
                    if( currentToken.getType().equals("OPERATOR") ) {
                        state = 0;
                    } else if( currentToken.getType().equals("OPERAND") ) {
                        fehler = "Auf einen Operanden muss ein Operator folgen!";
                        return false;
                    } else {
                        fehler = "Unbekanntes Token: "+currentToken.getType();
                        return false;
                    }
                    break;
            }

            tokenlist.next();
        }

        if( state == 0 ) {
            fehler = "Ein Rechenterm darf nicht auf einen Operator enden!";
            return false;
        } else {
            return true;
        }
    }

    public void run() {
        result = 0;

        //ml*
        String currentOp = "+";
        //*ml
        tokenlist.toFirst();
        /*aufg* 2
        result = Integer.parseInt(tokenlist.getContent().getToken());
        tokenlist.next();
        *aufg*/
        while( tokenlist.hasAccess() ) {
            Token currentToken = tokenlist.getContent();

            if( currentToken.getType().equals("OPERAND") ) {
                /*aufg* 1
                result += Integer.parseInt(currentToken.getToken());
                *aufg*/
                /*aufg* 2
                result -= Integer.parseInt(currentToken.getToken());
                *aufg*/
                //ml*
                if( currentOp.equals("+") ) {
                    result += Integer.parseInt(currentToken.getToken());
                } else if( currentOp.equals("-") )  {
                    result -= Integer.parseInt(currentToken.getToken());
                }
                //*ml
            } else if ( currentToken.getType().equals("OPERATOR") ) {
                /*aufg*
                // Nichts, da es nur einen Operator gibt ...
                *aufg*/
                //ml*
                currentOp = currentToken.getToken();
                //*ml
            }
            tokenlist.next();
        }
    }

}
