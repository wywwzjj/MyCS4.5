package beacon.bof;

import aggressor.AggressorClient;
import aggressor.DataUtils;
import beacon.PostExInlineObject;
import beacon.Registry;
import common.BeaconEntry;
import common.Packer;
import common.SleevedResource;

public class RegistryQuery extends PostExInlineObject {
    protected Registry reg;

    public RegistryQuery(AggressorClient var1, Registry var2) {
        super(var1);
        this.reg = var2;
    }

    public byte[] getArguments(String var1) {
        BeaconEntry beaconEntry = DataUtils.getBeacon(this.client.getData(), var1);
        Packer packer = new Packer();
        packer.addShort(this.reg.getFlags(beaconEntry));
        packer.addShort(this.reg.getHive());
        packer.addLengthAndEncodedStringASCIIZ(this.client, var1, this.reg.getPath());
        packer.addLengthAndEncodedStringASCIIZ(this.client, var1, this.reg.getValue());
        return packer.getBytes();
    }

    public byte[] getObjectFile(String var1) {
        return SleevedResource.readResource("resources/registry." + var1 + ".o");
    }
}
