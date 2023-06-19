package beacon;

import common.CommonUtils;
import common.SleevedResource;
import pe.OBJExecutable;

public class BeaconObjectTask {
    protected String arch;
    protected String file;
    protected String func;

    public BeaconObjectTask(String var1, String var2, String var3) {
        this.file = var1;
        this.arch = var2;
        this.func = var3;
    }

    public void error(String var1) {
        CommonUtils.print_error(var1);
    }

    public String getName() {
        return this.file;
    }

    public byte[] build(byte[] var1) {
        byte[] var2 = SleevedResource.readResource(this.file);
        OBJExecutable objExecutable = new OBJExecutable(var2, this.func);
        objExecutable.parse();
        if (objExecutable.hasErrors()) {
            this.error("object parser errors for " + this.getName() + ":\n\n" + objExecutable.getErrors());
            return new byte[0];
        } else if (objExecutable.getInfo().is64() && "x86".equals(this.arch)) {
            this.error("Can't run x64 object " + this.getName() + " in x86 session");
            return new byte[0];
        } else if (objExecutable.getInfo().is86() && "x64".equals(this.arch)) {
            this.error("Can't run x86 object " + this.getName() + " in x64 session");
            return new byte[0];
        } else {
            byte[] var4 = objExecutable.getCode();
            byte[] var5 = objExecutable.getRData();
            byte[] var6 = objExecutable.getData();
            byte[] var7 = objExecutable.getRelocations();
            CommandBuilder commandBuilder = new CommandBuilder();
            commandBuilder.setCommand(100);
            commandBuilder.addInteger(objExecutable.getEntryPoint());
            commandBuilder.addLengthAndString(var4);
            commandBuilder.addLengthAndString(var5);
            commandBuilder.addLengthAndString(var6);
            commandBuilder.addLengthAndString(var7);
            commandBuilder.addLengthAndString(var1);
            if (objExecutable.hasErrors()) {
                this.error("linker errors for " + this.getName() + ":\n\n" + objExecutable.getErrors());
                return new byte[0];
            } else {
                return commandBuilder.build();
            }
        }
    }
}
