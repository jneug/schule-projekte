import java.util.Scanner;

/**
 * Hauptklasse des Projekts
 */
public class Brainfuck {

    public static void main(String[] args) {
        //new Brainfuck("++++++++[>++++[>++>+++>+++>+<<<<-]>+>+>->>+[<]<-]>>.>---.+++++++..+++.>>.<-.<.+++.------.--------.>>+.>++.");
        new Brainfuck("++++>++<[->[->>+<+<][>>-<<+]<]");
    }


    public Brainfuck( String code ) {
        char[] instructions = code.toCharArray();
        BrainfuckInterpreter exec = new BrainfuckInterpreter(instructions);
        exec.execute();

        byte[] buf = exec.getBuffer();
        for( int i = 0; i < 10; i++ ) {
            System.out.print(buf[i]);
            System.out.print(',');
        }
        System.out.println();
    }

}
