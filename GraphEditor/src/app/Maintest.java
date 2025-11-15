// app/Main.java
package app;

import view.GraphEditor;

public class Maintest {
	
    public static void main(String[] args) {
    	
    	
    	DBConnection db = DBConnection.getInstance();
    	
        GraphEditor.launch(GraphEditor.class);
    }
    
    
    
    
    
}
