package sleep.engine.types;

import sleep.runtime.ScalarType;

public class IntValue implements ScalarType {
    protected int value;

    public IntValue(int var1) {
        this.value = var1;
    }

    public ScalarType copyValue() {
        return this;
    }

    public int intValue() {
        return this.value;
    }

    public long longValue() {
        return this.value;
    }

    public double doubleValue() {
        return this.value;
    }

    public String toString() {
        return String.valueOf(this.value);
    }

    public Object objectValue() {
        return Integer.valueOf(this.value);
    }

    public Class getType() {
        return this.getClass();
    }
}
