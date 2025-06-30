package gui;

import javax.swing.*;

public class SelectPanel extends JComboBox<String> {

    public SelectPanel( String pName ) {
        super();
        this.setName(pName);
    }

    public SelectPanel( String pName, String[] pItems ) {
        this(pName);

        for( int i = 0; i < pItems.length; i++ ) {
            this.addItem(pItems[i]);
        }
    }

    public String getSelected() {
        return (String) getSelectedItem();
    }

}
