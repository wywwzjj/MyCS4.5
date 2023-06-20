package stagers;

import common.AssertUtils;
import common.CommonUtils;
import common.Packer;
import common.ScListener;

public abstract class GenericBindStager {
    protected ScListener listener;

    public GenericBindStager(ScListener scListener) {
        this.listener = scListener;
    }

    public abstract String getFile();

    public abstract int getPortOffset();

    public abstract int getDataOffset();

    public abstract int getBindHostOffset();

    public byte[] generate(int var1) {
        String var2 = CommonUtils.bString(CommonUtils.readResource(this.getFile())) + this.listener.getConfig().getWatermark();
        Packer packer = new Packer();
        packer.addShort(var1);
        var2 = CommonUtils.replaceAt(var2, CommonUtils.bString(packer.getBytes()), this.getPortOffset());
        AssertUtils.TestPatch(var2, "\u007f\u0000\u0000\u0001", this.getBindHostOffset());
        packer = new Packer();
        packer.little();
        packer.addInt(this.listener.getConfig().getBindGarbageLength());
        var2 = CommonUtils.replaceAt(var2, CommonUtils.bString(packer.getBytes()), this.getDataOffset());
        return CommonUtils.toBytes(var2);
    }
}
