package sleep.interfaces;

import sleep.runtime.ScriptInstance;

import java.util.Stack;

public interface Predicate {
    boolean decide(String var1, ScriptInstance var2, Stack var3);
}
