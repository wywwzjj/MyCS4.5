package common;

import sleep.runtime.Scalar;

import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public class Download implements Serializable, Transcript, ToScalar, Loggable, HasUUID {
    protected long date;
    protected String bid;
    protected String name;
    protected String rpath;
    protected String lpath;
    protected long size;
    protected String host;
    protected long rcvd;
    protected int fid;
    protected String uuid;

    public Download(int var1, String var2, String var3, String var4, String var5, String var6, long var7) {
        this.fid = var1;
        this.bid = var2;
        this.name = var4;
        this.rpath = var5;
        this.lpath = var6;
        this.size = var7;
        this.date = System.currentTimeMillis();
        this.host = var3;
        this.rcvd = (new File(var6)).length();
        this.uuid = CommonUtils.ID();
    }

    public String getBeaconId() {
        return null;
    }

    public void formatEvent(DataOutputStream var1) throws IOException {
        String var2 = CommonUtils.formatLogDate(this.date) +
                "\t" +
                this.host +
                "\t" +
                this.bid +
                "\t" +
                this.size +
                "\t" +
                this.lpath +
                "\t" +
                this.name +
                "\t" +
                this.rpath +
                "\n";
        CommonUtils.writeUTF8(var1, var2);
    }

    public String getLogFile() {
        return "downloads.log";
    }

    public long getLogLimit() {
        return 0L;
    }

    public String getLogEventName() {
        return "Download";
    }

    public String getLogFolder() {
        return null;
    }

    public String ID() {
        return this.uuid;
    }

    public String toString() {
        return "file download";
    }

    public Scalar toScalar() {
        return ScriptUtils.convertAll(this.toMap());
    }

    public Map toMap() {
        HashMap var1 = new HashMap();
        var1.put("host", this.host);
        var1.put("name", this.name);
        var1.put("date", String.valueOf(this.date));
        var1.put("path", this.rpath);
        var1.put("lpath", this.lpath);
        var1.put("size", String.valueOf(this.size));
        var1.put("rcvd", String.valueOf(this.rcvd));
        var1.put("fid", String.valueOf(this.fid));
        var1.put("id", this.uuid);
        var1.put("bid", this.bid);
        return var1;
    }
}
