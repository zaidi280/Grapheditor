// view/Palette.java
package view;

import java.util.Observable;

public class Palette extends Observable {
    public void elementSelected(String elementType) {
        setChanged();
        notifyObservers(elementType);
    }
}
