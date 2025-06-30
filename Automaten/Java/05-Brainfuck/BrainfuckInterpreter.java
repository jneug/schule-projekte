import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.Scanner;

public class BrainfuckInterpreter {

    public static final int BUFFER_SIZE = 30000;

    private char[] instructions;


    private int instructionPointer = 0, dataPointer = 0;

    private byte[] buffer = new byte[BUFFER_SIZE];

    private Scanner input = new Scanner(System.in);

//    private ByteArrayInputStream input;
//    private ByteArrayOutputStream output;

    public BrainfuckInterpreter( char[] instructions ) {
        this.instructions = instructions;
    }

    public void execute() {
        while( instructionPointer < instructions.length ) {
            char instruction = instructions[instructionPointer];

            switch( instruction ) {
                case '>':
                    dataPointer++;
                    break;
                case '<':
                    dataPointer--;
                    break;
                case '+':
                    buffer[dataPointer]++;
                    break;
                case '-':
                    buffer[dataPointer]--;
                    break;
                case '.':
                    System.out.println((char)buffer[dataPointer]);
                    break;
                case ',':
                    buffer[dataPointer] = input.next().getBytes()[0];
                    break;
                case '[':
                    if( buffer[dataPointer] == 0 ) {
                        int openingBrackets = 0;
                        while( instructions[++instructionPointer] != ']' || openingBrackets > 0 ) {
                            if( instructions[instructionPointer] == '[' ) {
                                openingBrackets++;
                            } else if( openingBrackets > 0 && instructions[instructionPointer] == ']' ) {
                                openingBrackets--;
                            }
                        }
                    }
                    break;
                case ']':
                    if( buffer[dataPointer] != 0 ) {
                        int closingBrackets = 0;
                        while( instructions[--instructionPointer] != '[' || closingBrackets > 0 ) {
                            if( instructions[instructionPointer] == ']' ) {
                                closingBrackets++;
                            } else if( closingBrackets > 0 && instructions[instructionPointer] == '[' ) {
                                closingBrackets--;
                            }
                        }
                    }
                    break;
            }

            instructionPointer++;
        }
    }

    public byte[] getBuffer() {
        return buffer;
    }

}
