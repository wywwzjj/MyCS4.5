package sleep.interfaces;

import sleep.runtime.Scalar;

import java.io.Serializable;

public interface Variable extends Serializable {
    boolean scalarExists(String var1);

    Scalar getScalar(String var1);

    Scalar putScalar(String var1, Scalar var2);

    void removeScalar(String var1);

    Variable createLocalVariableContainer();

    Variable createInternalVariableContainer();
}
