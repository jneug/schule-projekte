package view;

import schule.ngb.zm.Color;
import schule.ngb.zm.Constants;
import schule.ngb.zm.shapes.Rectangle;
import schule.ngb.zm.shapes.Shape;
import schule.ngb.zm.shapes.ShapeGroup;
import schule.ngb.zm.shapes.Text;

public class Kiste extends ShapeGroup {

    public static int WIDTH = Lager.LAGERPLATZ_BREITE - 10, HEIGHT = Lager.LAGERPLATZ_HOEHE - 20;

    private String code;

    private Shape box;
    private Text text;


    public Kiste( String pCode, double x, double y ) {
        super(x, y);
        this.setAnchor(CENTER);

        code = pCode;

        this.fillColor = Constants.randomNiceColor();
        this.strokeColor =  new Color(0);

        this.box = new Rectangle(0, 0, WIDTH, HEIGHT);
        this.box.setFillColor(fillColor);
        this.box.setStrokeColor(strokeColor);
        add(this.box);

        this.text = new Text(WIDTH / 2, HEIGHT / 2, code);
        this.text.setFontColor(strokeColor);
        this.text.setAnchor(CENTER);
        add(this.text);
    }

    @Override
    public void setStrokeColor( Color color ) {
        super.setStrokeColor(color);
        this.box.setStrokeColor(color);
        this.text.setFontColor(color);
    }

    @Override
    public void setFillColor( Color color ) {
        super.setFillColor(color);
        this.box.setFillColor(color);
    }
}
