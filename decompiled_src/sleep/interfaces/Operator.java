package sleep.interfaces;

import sleep.runtime.Scalar;
import sleep.runtime.ScriptInstance;

import java.util.Stack;

public interface Operator {
    Scalar operate(String var1, ScriptInstance var2, Stack var3);
}
