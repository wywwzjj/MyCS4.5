package beacon;

import aggressor.AggressorClient;
import aggressor.DataUtils;
import common.BeaconEntry;
import common.CommonUtils;
import pe.OBJExecutable;

public abstract class PostExInlineObject {
    protected AggressorClient client;

    public PostExInlineObject(AggressorClient var1) {
        this.client = var1;
    }

    public String arch(String bid) {
        BeaconEntry beaconEntry = DataUtils.getBeacon(this.client.getData(), bid);
        return beaconEntry != null ? beaconEntry.arch() : "x86";
    }

    public byte[] getArguments(String var1) {
        return new byte[0];
    }

    public abstract byte[] getObjectFile(String var1);

    public String getFunction() {
        return "go";
    }

    public String getName() {
        return this.getClass().getSimpleName();
    }

    public void error(String var1, String var2) {
        CommonUtils.print_error(var2);
    }

    public void go(String bid) {
        String arch = this.arch(bid);
        byte[] objectFile = this.getObjectFile(arch);
        if (objectFile.length == 0) {
            this.error(bid, "BOF is empty");
        } else {
            OBJExecutable objExecutable = new OBJExecutable(objectFile, this.getFunction());
            objExecutable.parse();
            if (objExecutable.hasErrors()) {
                this.error(bid, "object parser errors for " + this.getName() + ":\n\n" + objExecutable.getErrors());
            } else if (objExecutable.getInfo().is64() && "x86".equals(arch)) {
                this.error(bid, "Can't run x64 object " + this.getName() + " in x86 session");
            } else if (objExecutable.getInfo().is86() && "x64".equals(arch)) {
                this.error(bid, "Can't run x86 object " + this.getName() + " in x64 session");
            } else {
                byte[] code = objExecutable.getCode();
                byte[] rData = objExecutable.getRData();
                byte[] data = objExecutable.getData();
                byte[] relocations = objExecutable.getRelocations();

                CommandBuilder commandBuilder = new CommandBuilder();
                commandBuilder.setCommand(100);  // COMMAND_INLINE_EXECUTE_OBJECT
                commandBuilder.addInteger(objExecutable.getEntryPoint());
                commandBuilder.addLengthAndString(code);
                commandBuilder.addLengthAndString(rData);
                commandBuilder.addLengthAndString(data);
                commandBuilder.addLengthAndString(relocations);
                commandBuilder.addLengthAndString(this.getArguments(bid));

                if (objExecutable.hasErrors()) {
                    this.error(bid, "linker errors for " + this.getName() + ":\n\n" + objExecutable.getErrors());
                } else {
                    this.client.getConnection().call("beacons.task", CommonUtils.args(bid, commandBuilder.build()));
                }
            }
        }
    }
}
