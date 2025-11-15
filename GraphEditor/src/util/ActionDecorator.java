
package util;

import logger.Logger;

public class ActionDecorator {
    private String action;

    public ActionDecorator(String action) {
        this.action = action;
    }

    public void execute() {
        Logger.getInstance().log("Action exécutée: " + action);
    }
}
