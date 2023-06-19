package sleep.interfaces;

import sleep.runtime.Scalar;
import sleep.runtime.ScriptInstance;

import java.io.Serializable;
import java.util.Stack;

public interface Function extends Serializable {
    Scalar evaluate(String var1, ScriptInstance var2, Stack var3);
}
