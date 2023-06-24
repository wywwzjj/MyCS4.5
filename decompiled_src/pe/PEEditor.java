package pe;

import aggressor.TeamServerProps;
import common.CommonUtils;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;
import java.util.Iterator;

public class PEEditor {
    protected PEParser info = null;
    protected byte[] data;
    protected byte[] bdata = new byte[8];
    protected ByteBuffer buffer = null;
    protected int origch = 0;
    private boolean enableLog = false;

    public PEEditor(byte[] pe) {
        this.data = pe;
        this.buffer = ByteBuffer.wrap(this.bdata);
        this.buffer.order(ByteOrder.LITTLE_ENDIAN);
    }

    public static void main(String[] args) {
        byte[] pe = CommonUtils.readFile(args[0]);
        PEEditor peEditor = new PEEditor(pe);
        if ("true".equalsIgnoreCase(TeamServerProps.getPropsFile().getString("logging.PEEditor_main", "false"))) {
            peEditor.setLogActions(true);
        }

        peEditor.setCompileTime(System.currentTimeMillis() + 3600000L);
        peEditor.setImageSize(512000L);
        peEditor.setRWXHint(true);
        peEditor.obfuscate(false);
        PEParser peParser = PEParser.load(peEditor.getImage());
        System.out.println(peParser);
    }

    public byte[] getImage() {
        return this.data;
    }

    public void checkAssertions() {
        this.getInfo();
        short var1 = -8483;
        if ((this.origch & var1) != 0) {
            CommonUtils.print_error("Beacon DLL has a Characteristic that's unexpected\n\tFlags: " + Integer.toBinaryString(var1) + "\n\tOrigc: " + Integer.toBinaryString(this.origch));
        }
    }

    public boolean patchCode(byte[] var1, byte[] var2) {
        String var3 = "Patching Code in .text section: FindMeSize=" + var1.length + " FindMe:" + CommonUtils.toHexString(var1) + " ReplaceMeSize=" + var2.length + " ReplaceMe:" + CommonUtils.toHexString(var2);
        this.log(var3);
        int var4 = this.getInfo().get(".text.PointerToRawData");
        int var5 = var4 + this.getInfo().get(".text.SizeOfRawData");
        this.log("Patching Code: Searching for code starting at " + var4 + " ending at " + var5);
        int var6 = CommonUtils.indexOf(this.data, var1, var4, var5);
        if (var6 == -1) {
            this.log("Patching Code: Code to replace was not found.");
            return false;
        } else {
            System.arraycopy(var2, 0, this.data, var6 + 0, var2.length);

            this.log("Patched Code: Index=" + var6);
            return true;
        }
    }

    public PEParser getInfo() {
        if (this.info == null) {
            this.info = PEParser.load(this.data);
            this.origch = this.getInfo().get("Characteristics");
        }

        return this.info;
    }

    public void updateChecksum() {
        this.log("Updating Checksum:");
        long var1 = this.getInfo().checksum();
        this.setChecksum(var1);
        this.log("Updated Checksum: " + var1);
    }

    public void setModuleStomp(String var1) {
        this.log("Setting Module Stomp: Lib=" + var1);
        this.setCharacteristic(16384, true);
        this.setString(64, CommonUtils.randomData(64));
        this.setStringZ(64, var1);
        this.log("Set Module Stomp:");
    }

    public void stompPE() {
        this.log("Stomping PE:");
        this.setCharacteristic(1, true);
        this.log("Stomped PE:");
    }

    public void insertRichHeader(byte[] var1) {
        this.log("Inserting Rich Header: (size=" + var1.length + ") RichHeader: " + CommonUtils.toHex(var1));
        this.removeRichHeader();
        if (var1.length != 0) {
            if (var1.length % 4 != 0) {
                CommonUtils.print_opsec("[OPSEC] Rich Header length (" + var1.length + ") is not 4-byte aligned.");
            }

            long var2 = this.getInfo().get("e_lfanew");
            this.setValueAt("e_lfanew", var2 + (long) var1.length);
            byte[] var4 = Arrays.copyOfRange(this.data, 0, 128);
            byte[] var5 = Arrays.copyOfRange(this.data, (int) var2, 1024 - var1.length);
            byte[] var6 = CommonUtils.join(var4, var1, var5);
            System.arraycopy(var6, 0, this.data, 0, 1024);
            this.info = PEParser.load(this.data);
            this.log("Inserted Rich Header:");
        }
    }

    public void removeRichHeader() {
        this.log("Removing Rich Header:");
        if (this.getInfo().getRichHeaderSize() != 0) {
            long var1 = this.getInfo().get("e_lfanew");
            this.setValueAt("e_lfanew", 128L);
            byte[] var3 = Arrays.copyOfRange(this.data, 0, 128);
            byte[] var4 = Arrays.copyOfRange(this.data, (int) var1, 1024);
            byte[] var5 = new byte[1024 - (var3.length + var4.length)];
            byte[] var6 = CommonUtils.join(var3, var4, var5);
            System.arraycopy(var6, 0, this.data, 0, 1024);
            this.info = PEParser.load(this.data);
            this.log("Removed Rich Header:");
        }
    }

    public void setExportName(String var1) {
        this.log("Setting Export Name: Value=" + var1);
        if (!var1.equals(this.getInfo().getString("Export.Name"))) {
            int var2 = CommonUtils.bString(this.data).indexOf(var1 + '\u0000');
            if (var2 > 0) {
                int var3 = this.getInfo().getLocation("Export.Name");
                int var4 = this.getInfo().getPointerForLocation(0, var2);
                this.setLong(var3, var4);
            } else {
                CommonUtils.print_warn("setExportName() failed. " + var1 + " not found in strings table");
            }

            this.log("Set Export Name:");
        }
    }

    public void setChecksum(long var1) {
        this.log("Setting Checksum [long]: Checksum=" + var1);
        this.setLong(this.getInfo().getLocation("CheckSum"), var1);
        this.log("Set Checksum [long]:");
    }

    public void setAddressOfEntryPoint(long var1) {
        this.log("Setting Address Of Entry Point: Value=" + var1);
        this.setValueAt("AddressOfEntryPoint", var1);
        this.log("Set Address Of Entry Point:");
    }

    public void setEntryPoint(long var1) {
        this.log("Setting/Fixing Entry Point: Value=" + var1);
        long var3 = this.getInfo().get("AddressOfEntryPoint");
        this.setValueAt("LoaderFlags", var3);
        this.setCharacteristic(4096, true);
        this.setAddressOfEntryPoint(var1);
        this.log("Set/Fixed Entry Point:");
    }

    public void setString(int offset, byte[] dest) {
        this.log("Setting String [byte array]: Offset=" + offset + " Length=" + dest.length + " Value=" + CommonUtils.toHexString(dest));

        System.arraycopy(dest, 0, this.data, offset, dest.length);

        this.log("Set String [byte array]:");
    }

    public void setStringZ(int var1, String var2) {
        this.log("Setting String [zero terminated]: Offset=" + var1 + " Value=" + var2);

        for (int var3 = 0; var3 < var2.length(); ++var3) {
            this.data[var3 + var1] = (byte) var2.charAt(var3);
        }

        this.data[var1 + var2.length()] = 0;
        this.log("Set String [zero terminated]:");
    }

    public int getInt(int var1) {
        CommonUtils.clearBuffer(this.buffer);

        for (int var2 = 0; var2 < 4; ++var2) {
            this.buffer.put(var2, this.data[var2 + var1]);
        }

        return (int) this.getInfo().fixAddress(this.buffer.getInt());
    }

    public void setLong(int offset, long var2) {
        this.log("Setting Long Value: Offset=" + offset + " Value=" + var2);
        CommonUtils.clearBuffer(this.buffer);
        this.buffer.putLong(0, var2);

        System.arraycopy(this.bdata, 0, this.data, offset, 4);

        this.log("Set Long Value:");
    }

    public void setShort(int var1, long var2) {
        this.log("Setting Short Value: Offset=" + var1 + " Value=" + var2 + " CastShort=" + (short) ((int) var2));
        CommonUtils.clearBuffer(this.buffer);
        this.buffer.putShort(0, (short) ((int) var2));

        System.arraycopy(this.bdata, 0, this.data, var1, 2);

        this.log("Set Short Value:");
    }

    public void setCharacteristic(int key, boolean var2) {
        this.log("Setting Characteristic: Key=" + key + " Enable=" + var2);
        int characteristics = this.getInfo().getLocation("Characteristics");
        if (var2) {
            this.origch |= key;
        } else {
            this.origch &= ~key;
        }

        this.setShort(characteristics, this.origch);
        this.log("Setting Characteristic: Offset=" + characteristics);
    }

    public void setSectionCharacteristics(String var1, long var2) {
        this.log("Setting Section Characteristics: Section=" + var1 + " Value=" + var2);
        int var4 = this.getInfo().getLocation(var1 + ".Characteristics");
        this.setLong(var4, var2);
        this.log("Set Section Characteristics: Offset=" + var4);
    }

    public void setCompileTime(String var1) {
        this.log("Setting Compile Time [string]: Date=" + var1);
        this.setCompileTime(CommonUtils.parseDate(var1, "dd MMM yyyy HH:mm:ss"));
        this.log("Set Compile Time [string]");
    }

    public void setCompileTime(long var1) {
        this.log("Setting Compile Time [long]: Date=" + var1);
        int var3 = this.getInfo().getLocation("TimeDateStamp");
        this.setLong(var3, var1 / 1000L);
        this.log("Set Compile Time [long]: Offset=" + var3);
    }

    public void setValueAt(String var1, long var2) {
        this.log("Setting Long Value At: LocationName=" + var1 + " Value=" + var2);
        int var4 = this.getInfo().getLocation(var1);
        this.setLong(var4, var2);
        this.log("Set Long Value At: offset=" + var4);
    }

    public void setImageSize(long var1) {
        this.log("Setting Image Size: size=" + var1);
        int var3 = this.getInfo().getLocation("SizeOfImage");
        this.setLong(var3, var1);
    }

    public void setRWXHint(boolean var1) {
        this.log("Setting RWX Hint: Value=" + var1);
        this.setCharacteristic(32768, var1);
    }

    public void stomp(int var1) {
        this.log("Stomping: location=" + var1);
        int var2 = 0;

        for (StringBuilder var3 = new StringBuilder(); this.data[var1] != 0; ++var2) {
            var3.append((char) this.data[var1]);
            this.data[var1] = 0;
            ++var1;
        }

        this.data[var1] = 0;
        this.log("Stomped: length=" + var2);
    }

    public void mask(int start, int size, byte xor) {
        byte[] bytes;
        this.log("Masking Memory: start=" + start + " length=" + size);

        for (int i = start; i < start + size; ++i) {
            bytes = this.data;
            bytes[i] ^= xor;
        }
    }

    public void maskString(int location, byte xor) {
        byte[] bytes;
        this.log("Masking String: location=" + location);

        StringBuilder stringBuilder;
        for (stringBuilder = new StringBuilder(); this.data[location] != 0; ++location) {
            stringBuilder.append((char) this.data[location]);
            bytes = this.data;
            bytes[location] ^= xor;
        }

        bytes = this.data;
        bytes[location] ^= xor;
        if (stringBuilder.toString().length() >= 63) {
            CommonUtils.print_error("String '" + stringBuilder + "' is >=63 characters! Obfuscate WILL crash");
        }

        this.log("Masked String: Length=" + stringBuilder.toString().length());
    }

    public void obfuscate(boolean enable) {
        this.log("Obfuscating: DoIt: " + enable);
        if (enable) {
            this._obfuscate();
            this.obfuscatePEHeader();
        } else {
            this.setLong(this.getInfo().getLocation("NumberOfSymbols"), 0L);
        }

        this.log("Obfuscating Finished");
    }

    public void obfuscatePEHeader() {
        this.log("Obfuscating PE Header");
        int ntHeaderOffset = this.getInfo().get("e_lfanew");
        byte[] randomOffset = CommonUtils.randomData(ntHeaderOffset - 64);
        this.setString(64, randomOffset);

        int cnt = this.getInfo().get("SizeOfHeaders") - this.getInfo().getLocation("HeaderSlack");
        randomOffset = CommonUtils.randomData(cnt - 4);
        this.setString(this.getInfo().getLocation("HeaderSlack"), randomOffset);

        this.log("Obfuscating PE Header Finished");
    }

    public void maskSection(String sectionName, byte xor) {
        this.log("Masking Section: name=" + sectionName);

        if (!this.getInfo().hasSection(sectionName)) {
            CommonUtils.print_stat("Will not mask '" + sectionName + "'");
        } else {
            int start = this.getInfo().get(sectionName + ".PointerToRawData");
            int size = this.getInfo().get(sectionName + ".SizeOfRawData");
            this.log("Masking Section: start=" + start + " size=" + size);
            this.mask(start, size, xor);
        }
    }

    protected void _obfuscate() {
        this.log("_Obfuscating");
        byte xor = -61;
        this.setLong(this.getInfo().getLocation("NumberOfSymbols"), xor);
        Iterator var2 = this.getInfo().stringIterator();

        while (var2.hasNext()) {
            int var3 = (Integer) var2.next();
            this.maskString(var3, xor);
        }

        this.maskSection(".text", xor);
        this.log("_Obfuscation Finished");
    }

    public boolean isLogActions() {
        return this.enableLog;
    }

    public void setLogActions(boolean var1) {
        this.enableLog = var1;
        this.log("Log Actions Set: " + var1);
    }

    private void log(String var1) {
        if (this.enableLog) {
            CommonUtils.print_info("PEEditor: " + var1);
        }
    }
}
