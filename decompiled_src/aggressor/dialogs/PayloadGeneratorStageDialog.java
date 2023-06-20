package aggressor.dialogs;

import aggressor.AggressorClient;
import common.CommonUtils;
import common.DevLog;
import common.ListenerUtils;
import common.ScListener;
import dialog.*;
import encoders.Transforms;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.util.Map;

public class PayloadGeneratorStageDialog implements DialogListener, SafeDialogCallback {
    protected JFrame dialog = null;
    protected byte[] stager = null;
    protected AggressorClient client = null;
    protected Map options = null;

    public PayloadGeneratorStageDialog(AggressorClient var1) {
        this.client = var1;
    }

    public void dialogAction(ActionEvent actionEvent, Map map) {
        this.options = map;
        boolean isX64 = DialogUtils.bool(map, "x64");
        String exitf = DialogUtils.string(map, "exitf");
        String listener = DialogUtils.string(map, "listener");
        ScListener var6 = ListenerUtils.getListener(this.client, listener);
        if (var6 == null) {
            this.dialog.setVisible(true);
            DialogUtils.showError("A listener was not selected");
        } else {
            DevLog.log(DevLog.STORY.CS0215_TEST_EXPORT, this.getClass(), "dialogAction", "001");
            this.stager = ListenerUtils.getListener(this.client, listener).export(this.client, isX64 ? "x64" : "x86", "Process".equals(exitf) ? 0 : 1);
            if (this.stager.length != 0) {
                Map var7 = DialogUtils.toMap("ASPX: aspx, C: c, C#: cs, HTML Application: hta, Java: java, Perl: pl, PowerShell: ps1, PowerShell Command: txt, Python: py, Raw: bin, Ruby: rb, COM Scriptlet: sct, Veil: txt, VBA: vba");
                String var8 = DialogUtils.string(map, "format");
                String var9 = "payload." + var7.get(var8);
                SafeDialogs.saveFile(null, var9, this);
            }
        }
    }

    public void dialogResult(String var1) {
        String var2 = DialogUtils.string(this.options, "format");
        boolean var3 = DialogUtils.bool(this.options, "x64");
        String var4 = DialogUtils.string(this.options, "listener");
        if (var2.equals("C")) {
            this.stager = Transforms.toC(this.stager);
        } else if (var2.equals("C#")) {
            this.stager = Transforms.toCSharp(this.stager);
        } else if (var2.equals("Java")) {
            this.stager = Transforms.toJava(this.stager);
        } else if (var2.equals("Perl")) {
            this.stager = Transforms.toPerl(this.stager);
        } else if (var2.equals("Python")) {
            this.stager = Transforms.toPython(this.stager);
        } else if (!var2.equals("Raw")) {
            if (var2.equals("Ruby")) {
                this.stager = Transforms.toPython(this.stager);
            } else if (var2.equals("VBA")) {
                this.stager = CommonUtils.toBytes("myArray = " + Transforms.toVBA(this.stager));
            }
        }

        CommonUtils.writeToFile(new File(var1), this.stager);
        DialogUtils.showInfo("Saved " + var2 + " to\n" + var1);
    }

    public void show() {
        this.dialog = DialogUtils.dialog("Payload Generator (Stageless)", 640, 480);
        String[] var1 = CommonUtils.toArray("C, C#, Java, Perl, Python, Raw, Ruby, VBA");
        DialogManager var2 = new DialogManager(this.dialog);
        var2.addDialogListener(this);
        var2.set("format", "raw");
        var2.sc_listener_all("listener", "Listener:", this.client);
        var2.combobox("format", "Output:", var1);
        var2.combobox("exitf", "Exit Function:", CommonUtils.toArray("Process, Thread"));
        var2.set("x64", "true");
        var2.checkbox_add("x64", "x64:", "Use x64 payload");
        JButton var3 = var2.action("Generate");
        JButton var4 = var2.help("https://www.cobaltstrike.com/help-payload-generator-stageless");
        this.dialog.add(DialogUtils.description("This dialog exports a Cobalt Strike payload stage. Several output options are available."), "North");
        this.dialog.add(var2.layout(), "Center");
        this.dialog.add(DialogUtils.center(var3, var4), "South");
        this.dialog.pack();
        this.dialog.setVisible(true);
    }
}
