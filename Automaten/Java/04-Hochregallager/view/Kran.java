package view;

import schule.ngb.zm.Updatable;
import schule.ngb.zm.shapes.Rectangle;
import schule.ngb.zm.shapes.ShapeGroup;

/**
 * Zeichnet und simuliert den Kran des Lagers.
 */
public class Kran extends ShapeGroup implements Updatable {

    public static int WIDTH = 40, HEIGHT = 30;

    private Kiste kiste = null;

    private Rectangle mast;

    public Kran( double x, double y ) {
        super(x, y);
        this.setAnchor(SOUTHWEST);

        Rectangle bottom = new Rectangle(0, 0, WIDTH, HEIGHT * .2);
        bottom.setAnchor(NORTH);
        bottom.setFillColor(128);
        this.add(bottom);

        mast = new Rectangle(0, 0, HEIGHT * .2, HEIGHT);
        mast.setAnchor(SOUTH);
        mast.setFillColor(128);
        this.add(mast);
    }

    public Kiste getKiste() {
        return kiste;
    }

    public void setKiste( Kiste pKiste ) {
        if( pKiste != null ) {
            this.kiste = pKiste;
            kiste.moveTo(this.getX(), this.getY() - mast.getHeight());
        } else {
//            kiste.moveTo(this.getX(), this.getY() - Lager.LAGERPLATZ_HOEHE / 2);
            this.kiste = null;
        }
    }

    public double getSize() {
        return mast.getHeight() - HEIGHT;
    }

    public void setSize( double pSize ) {
        mast.setHeight(HEIGHT + (int) pSize);
    }

    @Override
    public boolean isActive() {
        return true;
    }

    @Override
    public void update( double v ) {
        if( kiste != null ) {
            kiste.moveTo(this.getX(), this.getY() - mast.getHeight());
        }
    }

}
