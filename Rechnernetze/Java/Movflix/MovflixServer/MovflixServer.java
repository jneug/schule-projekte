public class MovflixServer extends Server {

    public static void main( String[] args ) {
        new MovflixServer(6464);
    }

    public MovflixServer( int pPort ) {
        super(pPort);
    }

    @Override
    public void processNewConnection( String pClientIP, int pClientPort ) {

    }

    @Override
    public void processMessage( String pClientIP, int pClientPort, String pMessage ) {

    }

    @Override
    public void processClosingConnection( String pClientIP, int pClientPort ) {

    }

}
