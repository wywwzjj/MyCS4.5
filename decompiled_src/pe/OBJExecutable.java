package pe;

import common.CommonUtils;
import common.MudgeSanity;
import common.Packer;

import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

public class OBJExecutable {
    protected OBJParser info;
    protected byte[] data;
    protected List errors;
    protected String epfunc;
    protected String exesect;

    public OBJExecutable(byte[] data, String entrypoint) {
        this.info = null;
        this.errors = new LinkedList();
        this.exesect = "";
        this.data = data;
        this.epfunc = entrypoint;
    }

    public OBJExecutable(byte[] objFile) {
        this(objFile, "go");
    }

    public static void main(String[] args) throws Exception {
        byte[] objFile = CommonUtils.readFile(args[0]);
        OBJExecutable objExecutable = new OBJExecutable(objFile);
        objExecutable.parse();
        OBJParser.dump(args);
        CommonUtils.print_stat("RELOCATIONS");
        objExecutable.walkRelocations();
        CommonUtils.print_stat("SIZE: " + (objExecutable.getRelocations().length + objExecutable.getData().length + objExecutable.getCode().length) + " bytes");
    }

    public boolean hasErrors() {
        return this.errors.size() > 0;
    }

    public String getErrors() {
        StringBuilder stringBuilder = new StringBuilder();

        for (Object error : this.errors) {
            String var3 = (String) error;
            stringBuilder.append(var3);
            stringBuilder.append("\n");
        }

        return stringBuilder.toString();
    }

    public void error(String error) {
        this.errors.add(error);
    }

    public OBJParser getInfo() {
        return this.info;
    }

    public void parse() {
        try {
            this.info = OBJParser.load(this.data);
            if (this.info.hasSection(".text")) {
                this.exesect = ".text";
            } else {
                this.exesect = this.info.getExeSect();
            }
        } catch (Exception var2) {
            this.error(var2.getMessage());
            MudgeSanity.logException("Error parsing object file", var2, false);
        }
    }

    public int getEntryPoint() {
        int numberOfSymbols = this.info.get("NumberOfSymbols");

        for (int i = 0; i < numberOfSymbols; ++i) {
            String symbol = this.info.getString("Symbol." + i + ".e");
            if (("_" + this.epfunc).equals(symbol) || this.epfunc.equals(symbol)) {
                return this.info.get("Symbol." + i + ".e_value");
            }
        }

        this.error("Entry function '" + this.epfunc + "' is not defined.");
        return 0;
    }

    public byte[] getCode() {
        int var1 = this.info.sectionStart(this.exesect);
        int var2 = this.info.sectionSize(this.exesect);
        if (var2 == 0) {
            this.error("No .text section in object file");
        }

        return Arrays.copyOfRange(this.data, var1, var1 + var2);
    }

    public byte[] getRData() {
        int sectionStart = this.info.sectionStart(".rdata");
        int sectionSize = this.info.sectionSize(".rdata");
        return Arrays.copyOfRange(this.data, sectionStart, sectionStart + sectionSize);
    }

    public byte[] getData() {
        int sectionStart = this.info.sectionStart(".data");
        int sectionSize = this.info.sectionSize(".data");
        return Arrays.copyOfRange(this.data, sectionStart, sectionStart + sectionSize);
    }

    public byte[] getRelocations() {
        Packer packer = new Packer();
        packer.little();

        for (int i = 0; i < this.info.relocationsCount(this.exesect); ++i) {
            Relocation relocation = this.info.getRelocation(this.exesect, i);
            if (".rdata".equals(relocation.getSection())) {
                packer.addShort(relocation.getType());
                packer.addShort(1024);
                packer.addInt(relocation.getOffset());
                packer.addInt(relocation.getOffsetInSection());
            } else if (".data".equals(relocation.getSection())) {
                packer.addShort(relocation.getType());
                packer.addShort(1025);
                packer.addInt(relocation.getOffset());
                packer.addInt(relocation.getOffsetInSection());
            } else if (this.exesect.equals(relocation.getSection())) {
                packer.addShort(relocation.getType());
                packer.addShort(1026);
                packer.addInt(relocation.getOffset());
                packer.addInt(relocation.getOffsetInSection());
            } else if (BOFUtils.isInternalFunction(relocation.getSymbol())) {
                packer.addShort(relocation.getType());
                packer.addShort(BOFUtils.findInternalFunction(relocation.getSymbol()));
                packer.addInt(relocation.getOffset());
                packer.addInt(0);
            } else if (BOFUtils.isDynamicFunction(relocation.getSymbol())) {
                packer.addShort(relocation.getType());
                packer.addShort(1027);
                packer.addInt(relocation.getOffset());
                packer.addInt(0);
                packer.big();
                packer.addLengthAndStringASCIIZ(BOFUtils.getModule(relocation.getSymbol()));
                packer.addLengthAndStringASCIIZ(BOFUtils.getFunction(relocation.getSymbol()));
                packer.little();
            } else {
                this.error("Unknown symbol '" + relocation.getSymbol() + "'");
            }
        }

        packer.addShort(0);
        packer.addShort(1028);
        packer.addInt(0);
        packer.addInt(0);
        return packer.getBytes();
    }

    public void walkRelocations() {
        for (int i = 0; i < this.info.relocationsCount(this.exesect); ++i) {
            System.out.println(this.info.getRelocation(this.exesect, i));
        }
    }
}
