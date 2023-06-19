package pe;

public class FunctionInfo {
    private final String B;
    private final int C;
    private final int A = 0;

    public FunctionInfo(String var1, int var2) {
        this.B = var1;
        this.C = var2;
    }

    public String getName() {
        return this.B;
    }

    public int getEntryPoint() {
        return this.C;
    }
}
