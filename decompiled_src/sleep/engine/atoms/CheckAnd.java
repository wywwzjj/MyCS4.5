package sleep.engine.atoms;

import sleep.runtime.ScriptEnvironment;

import java.io.Serializable;

public class CheckAnd implements Check, Serializable {
    private final Check left;
    private final Check right;

    public CheckAnd(Check var1, Check var2) {
        this.left = var1;
        this.right = var2;
    }

    public String toString(String var1) {
        String var2 = var1 +
                "[AND]:\n" +
                this.left.toString(var1 + "      ") +
                this.right.toString(var1 + "      ");
        return var2;
    }

    public String toString() {
        return this.toString("");
    }

    public boolean check(ScriptEnvironment var1) {
        return this.left.check(var1) && this.right.check(var1);
    }

    public void setInfo(int var1) {
    }
}
