package view;

import schule.ngb.zm.Constants;
import schule.ngb.zm.Vector;
import schule.ngb.zm.Zeichenmaschine;
import schule.ngb.zm.anim.*;
import schule.ngb.zm.layers.ShapesLayer;
import schule.ngb.zm.shapes.Shape;

import java.util.Arrays;
import java.util.function.DoubleUnaryOperator;

/**
 * Hauptklasse des Projekts
 */
public class Hochregallager extends Zeichenmaschine {

    private static final int ANIMATION_RUNTIME = 800;

    private static final DoubleUnaryOperator ANIMATION_EASING = DEFAULT_EASING;

    private ShapesLayer boxLayer, craneLayer;

    private Lager lager;

    private Kran kran;

    private Kiste kiste;

    private int fach = 1, ebene = 1;

    public Hochregallager() {
        super(Lager.WIDTH, Lager.HEIGHT, "Hochregallager", false);
    }

    @Override
    public void settings() {
        lager = new Lager();
        Vector fach0 = lager.getKoordinatenVonFach(1, 1, SOUTH);
        kran = new Kran(fach0.x, fach0.y);
        this.addLayer(lager);

        boxLayer = new ShapesLayer();
        craneLayer = new ShapesLayer();
        this.addLayer(boxLayer);
        this.addLayer(craneLayer);

        craneLayer.add(kran);
    }

    @Override
    public void setup() {
    }

    @Override
    public void draw() {
    }

    public void update( double delta ) {
    }

    public void newBox( String pCode ) {
        if( kiste == null ) {
            Vector fach0 = lager.getKoordinatenVonFach(1, 1, CENTER);
            kiste = new Kiste(pCode, fach0.x, fach0.y);
            kiste.setFillColor(kiste.getFillColor(), 0);
            kiste.setStrokeColor(kiste.getStrokeColor(), 0);
            boxLayer.add(kiste);
            Animations.playAndWait(new FadeAnimation(kiste, 255, ANIMATION_RUNTIME, ANIMATION_EASING));
        } else {
            System.err.println("Kann keine neue Box erstellen, da schon eine Box vorhanden ist, die noch nicht geliefert wurde.");
        }
    }

    public void moveCraneRight() {
        if( fach < Lager.FAECHER ) {
            fach += 1;
            Vector ziel = lager.getKoordinatenVonFach(ebene, fach, SOUTH);
            Animations.playAndWait(new MoveAnimation(kran, ziel.x, kran.getY(), ANIMATION_RUNTIME, ANIMATION_EASING));
        } else {
            System.err.println("Kran kann sich nicht weiter rechts ewegen!");
        }
    }

    public void moveCraneLeft() {
        if( fach > 1 ) {
            fach -= 1;
            Vector ziel = lager.getKoordinatenVonFach(ebene, fach, SOUTH);
            Animations.playAndWait(new MoveAnimation(kran, ziel.x, kran.getY(), ANIMATION_RUNTIME, ANIMATION_EASING));
        } else {
            System.err.println("Kran kann sich nicht weiter links bewegen!");
        }
    }

    public void moveCraneUp() {
        if( ebene < Lager.EBENEN ) {
            ebene += 1;
            Animations.playAndWait(new SizeAnimation(
                (ebene - 1) * Lager.LAGERPLATZ_HOEHE,
                ANIMATION_RUNTIME, ANIMATION_EASING
            ));
        } else {
            System.err.println("Kran kann sich nicht hoch bewegen!");
        }
    }

    public void moveCraneDown() {
        if( ebene > 1 ) {
            ebene -= 1;
            Animations.playAndWait(new SizeAnimation(
                (ebene - 1) * Lager.LAGERPLATZ_HOEHE,
                ANIMATION_RUNTIME, ANIMATION_EASING
            ));
        } else {
            System.err.println("Kran kann sich nicht tiefer als Ebene A bewegen!");
        }
    }

    public void loadBox() {
        if( this.kiste == null ) {
            System.err.println("Box kann nicht geladen werden, keine Box vorhanden!");
        } else if( fach != 1 || ebene != 1 ) {
            System.err.println("Box kann nicht geladen werden, Kran befindet sich nicht bei Fach A1!");
        } else if( kran.getKiste() != null ) {
            System.err.println("Box kann nicht geladen werden, Kran hat bereits eine Kiste geladen!");
        } else {
            Animations.playAndWait(new SizeAnimation(kran.getSize() - 5, ANIMATION_RUNTIME / 2, ANIMATION_EASING));
            kran.setKiste(this.kiste);
            Animations.playAndWait(new SizeAnimation(kran.getSize() + 5, ANIMATION_RUNTIME / 2, ANIMATION_EASING));
        }
    }

    public void unloadBox() {
        if( this.kiste != kran.getKiste() ) {
            System.err.println("Box kann nicht abgeladen werden, Kran hat keine Box geladen!");
        } else {
            Animations.playAndWait(new SizeAnimation(kran.getSize() - 5, ANIMATION_RUNTIME / 2, ANIMATION_EASING));
            kiste = null;
            kran.setKiste(null);
            Animations.playAndWait(new SizeAnimation(kran.getSize() + 5, ANIMATION_RUNTIME / 2, ANIMATION_EASING));
        }
    }

    public void moveCraneToStart() {
        fach = 1;
        ebene = 1;
        Vector fach0 = lager.getKoordinatenVonFach(ebene, fach, SOUTH);
        Animations.playAndWait(new AnimationGroup<>(
            Arrays.asList(
                new SizeAnimation(0.0, ANIMATION_RUNTIME, ANIMATION_EASING),
                new MoveAnimation(kran, fach0.x, kran.getY(), ANIMATION_RUNTIME, ANIMATION_EASING)
            )
        ));
    }


    private final class SizeAnimation extends Animation<Shape> {

        double initial, target;

        public SizeAnimation( double target, int runtime, DoubleUnaryOperator easing ) {
            super(runtime, easing);
            this.target = target;
        }

        @Override
        public void initialize() {
            initial = kran.getSize();
        }

        @Override
        public void animate( double v ) {
            kran.setSize(Constants.interpolate(initial, target, v));
        }

        @Override
        public Shape getAnimationTarget() {
            return kran;
        }

    }

}
