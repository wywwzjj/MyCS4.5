package sleep.engine.atoms;

import sleep.engine.Block;
import sleep.interfaces.Predicate;
import sleep.runtime.Scalar;
import sleep.runtime.ScriptEnvironment;
import sleep.runtime.SleepUtils;

import java.io.Serializable;

public class CheckEval implements Check, Serializable {
    public String name;
    private final Check iftrue;
    private final Check iffalse;
    private final Block setup;
    private final boolean negate;
    private int hint = -1;

    public CheckEval(String var1, Block var2) {
        if (var1.charAt(0) == '!' && var1.length() > 2) {
            this.name = var1.substring(1);
            this.negate = true;
        } else {
            this.name = var1;
            this.negate = false;
        }

        this.setup = var2;
        this.iftrue = null;
        this.iffalse = null;
    }

    public String toString(String var1) {
        String var2 = var1 +
                "[Predicate]: " +
                "name->" +
                this.name +
                "  negated->" +
                this.negate +
                "\n" +
                var1 +
                "   " +
                "[Setup]: \n" +
                this.setup.toString(var1 + "      ");
        return var2;
    }

    public String toString() {
        return this.toString("");
    }

    public void setInfo(int var1) {
        this.hint = var1;
    }

    public boolean check(ScriptEnvironment var1) {
        var1.CreateFrame();
        this.setup.evaluate(var1);
        Predicate var2 = var1.getPredicate(this.name);
        boolean var3;
        if (var2 == null) {
            var1.getScriptInstance().fireWarning("Attempted to use non-existent predicate: " + this.name, this.hint);
            var3 = false;
        } else if ((var1.getScriptInstance().getDebugFlags() & 64) == 64) {
            StringBuffer var4 = new StringBuffer(64);
            if (var1.getCurrentFrame().size() >= 2) {
                var4.append(SleepUtils.describe((Scalar) var1.getCurrentFrame().get(0)));
                var4.append(" ");
                if (this.negate) {
                    var4.append("!");
                }

                var4.append(this.name);
                var4.append(" ");
                var4.append(SleepUtils.describe((Scalar) var1.getCurrentFrame().get(1)));
            } else if (var1.getCurrentFrame().size() == 1) {
                if (this.negate) {
                    var4.append("!");
                }

                var4.append(this.name);
                var4.append(" ");
                var4.append(SleepUtils.describe((Scalar) var1.getCurrentFrame().get(0)));
            } else {
                var4.append("corrupted stack frame: " + this.name);
            }

            var3 = var2.decide(this.name, var1.getScriptInstance(), var1.getCurrentFrame());
            var4.append(" ? ");
            if (this.negate) {
                var4.append((String.valueOf(!var3)).toUpperCase());
            } else {
                var4.append((String.valueOf(var3)).toUpperCase());
            }

            var1.getScriptInstance().fireWarning(var4.toString(), this.hint, true);
        } else {
            var3 = var2.decide(this.name, var1.getScriptInstance(), var1.getCurrentFrame());
        }

        var1.KillFrame();
        if (this.negate) {
            var3 = !var3;
        }

        return var3;
    }
}
