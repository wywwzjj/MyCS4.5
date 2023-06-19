package aggressor.bridges;

import aggressor.AggressorClient;
import aggressor.DataUtils;
import aggressor.dialogs.ElevateDialog;
import aggressor.dialogs.OneLinerDialog;
import beacon.BeaconCommands;
import beacon.EncodedCommandBuilder;
import beacon.PowerShellTasks;
import beacon.TaskBeacon;
import beacon.bof.UserSpecifiedFull;
import common.*;
import cortana.Cortana;
import dialog.DialogUtils;
import sleep.bridges.BridgeUtilities;
import sleep.bridges.SleepClosure;
import sleep.interfaces.Function;
import sleep.interfaces.Loadable;
import sleep.interfaces.Predicate;
import sleep.runtime.Scalar;
import sleep.runtime.ScriptInstance;
import sleep.runtime.SleepUtils;

import java.util.LinkedList;
import java.util.Map;
import java.util.Stack;

public class BeaconBridge implements Function, Loadable, Predicate {
    protected Cortana engine;
    protected TeamQueue conn;
    protected AggressorClient client;

    public BeaconBridge(AggressorClient var1, Cortana var2, TeamQueue var3) {
        this.client = var1;
        this.engine = var2;
        this.conn = var3;
    }

    public static String[] bids(Stack var0) {
        if (var0.isEmpty()) {
            return new String[0];
        } else {
            Scalar var1 = (Scalar) var0.peek();
            return var1.getArray() != null ? CommonUtils.toStringArray(BridgeUtilities.getArray(var0)) : new String[]{((Scalar) var0.pop()).stringValue()};
        }
    }

    public void scriptLoaded(ScriptInstance var1) {
        Cortana.put(var1, "&externalc2_start", this);
        Cortana.put(var1, "&beacon_commands", this);
        Cortana.put(var1, "&ssh_commands", this);
        Cortana.put(var1, "&beacon_command_describe", this);
        Cortana.put(var1, "&ssh_command_describe", this);
        Cortana.put(var1, "&beacon_command_detail", this);
        Cortana.put(var1, "&ssh_command_detail", this);
        Cortana.put(var1, "&beacons", this);
        Cortana.put(var1, "&beacon_data", this);
        Cortana.put(var1, "&bdata", this);
        Cortana.put(var1, "&beacon_info", this);
        Cortana.put(var1, "&binfo", this);
        Cortana.put(var1, "&beacon_note", this);
        Cortana.put(var1, "&beacon_remove", this);
        Cortana.put(var1, "&beacon_command_register", this);
        Cortana.put(var1, "&ssh_command_register", this);
        Cortana.put(var1, "&beacon_ids", this);
        Cortana.put(var1, "&beacon_host_script", this);
        Cortana.put(var1, "&beacon_host_imported_script", this);
        Cortana.put(var1, "&beacon_execute_job", this);
        Cortana.put(var1, "&barch", this);
        Cortana.put(var1, "&beacon_stage_tcp", this);
        Cortana.put(var1, "&beacon_stage_pipe", this);
        Cortana.put(var1, "&bof_pack", this);
        Cortana.put(var1, "&beacon_inline_execute", this);
        Cortana.put(var1, "&bls", this);
        Cortana.put(var1, "&bps", this);
        Cortana.put(var1, "&bipconfig", this);
        Cortana.put(var1, "&openOrActivate", this);
        Cortana.put(var1, "&openBypassUACDialog", this);
        Cortana.put(var1, "&openElevateDialog", this);
        Cortana.put(var1, "&openOneLinerDialog", this);
        var1.getScriptEnvironment().getEnvironment().put("-isssh", this);
        var1.getScriptEnvironment().getEnvironment().put("-isbeacon", this);
        var1.getScriptEnvironment().getEnvironment().put("-isadmin", this);
        var1.getScriptEnvironment().getEnvironment().put("-is64", this);
        var1.getScriptEnvironment().getEnvironment().put("-isactive", this);
    }

    public boolean decide(String var1, ScriptInstance var2, Stack var3) {
        String var4 = BridgeUtilities.getString(var3, "");
        BeaconEntry var5 = DataUtils.getBeacon(this.client.getData(), var4);
        if (var5 == null) {
            return false;
        } else if ("-isssh".equals(var1)) {
            return var5.isSSH();
        } else if ("-isbeacon".equals(var1)) {
            return var5.isBeacon();
        } else if ("-isadmin".equals(var1)) {
            return var5.isAdmin();
        } else if ("-is64".equals(var1)) {
            return var5.is64();
        } else {
            return "-isactive".equals(var1) && var5.isActive();
        }
    }

    public void scriptUnloaded(ScriptInstance var1) {
    }

    public Scalar evaluate(String func, ScriptInstance scriptInstance, Stack stack) {
        String var4;
        int var24;
        if (func.equals("&externalc2_start")) {
            var4 = BridgeUtilities.getString(stack, "0.0.0.0");
            var24 = BridgeUtilities.getInt(stack, 2222);
            this.conn.call("exoticc2.start", CommonUtils.args(var4, var24));
            return SleepUtils.getEmptyScalar();
        } else {
            BeaconCommands beaconCommands;
            if (func.equals("&beacon_commands")) {
                beaconCommands = DataUtils.getBeaconCommands(this.client.getData());
                return SleepUtils.getArrayWrapper(beaconCommands.commands());
            } else if (func.equals("&ssh_commands")) {
                beaconCommands = DataUtils.getSSHCommands(this.client.getData());
                return SleepUtils.getArrayWrapper(beaconCommands.commands());
            } else {
                BeaconCommands beaconCommands1;
                switch (func) {
                    case "&beacon_command_describe":
                        var4 = BridgeUtilities.getString(stack, "");
                        beaconCommands1 = DataUtils.getBeaconCommands(this.client.getData());
                        return SleepUtils.getScalar(beaconCommands1.getDescription(var4));
                    case "&ssh_command_describe":
                        var4 = BridgeUtilities.getString(stack, "");
                        beaconCommands1 = DataUtils.getSSHCommands(this.client.getData());
                        return SleepUtils.getScalar(beaconCommands1.getDescription(var4));
                    case "&beacon_command_detail":
                        var4 = BridgeUtilities.getString(stack, "");
                        beaconCommands1 = DataUtils.getBeaconCommands(this.client.getData());
                        return SleepUtils.getScalar(beaconCommands1.getDetails(var4));
                    case "&ssh_command_detail":
                        var4 = BridgeUtilities.getString(stack, "");
                        beaconCommands1 = DataUtils.getSSHCommands(this.client.getData());
                        return SleepUtils.getScalar(beaconCommands1.getDetails(var4));
                    default:
                        String var6;
                        final String var12;
                        BeaconCommands var31;
                        if (func.equals("&beacon_command_register")) {
                            var4 = BridgeUtilities.getString(stack, "");
                            var12 = BridgeUtilities.getString(stack, "");
                            var6 = BridgeUtilities.getString(stack, "");
                            var31 = DataUtils.getBeaconCommands(this.client.getData());
                            var31.register(var4, var12, var6);
                        } else if (func.equals("&ssh_command_register")) {
                            var4 = BridgeUtilities.getString(stack, "");
                            var12 = BridgeUtilities.getString(stack, "");
                            var6 = BridgeUtilities.getString(stack, "");
                            var31 = DataUtils.getSSHCommands(this.client.getData());
                            var31.register(var4, var12, var6);
                        } else {
                            String[] var11;
                            int var16;
                            if (func.equals("&beacon_note")) {
                                var11 = bids(stack);
                                var12 = BridgeUtilities.getString(stack, "");

                                for (var16 = 0; var16 < var11.length; ++var16) {
                                    this.conn.call("beacons.note", CommonUtils.args(var11[var16], var12));
                                    this.conn.call("beacons.log_write", CommonUtils.args(BeaconOutput.Note(var11[var16], var12)));
                                }
                            } else if (func.equals("&beacon_remove")) {
                                var11 = bids(stack);

                                for (var24 = 0; var24 < var11.length; ++var24) {
                                    this.conn.call("beacons.remove", CommonUtils.args(var11[var24]));
                                }
                            } else {
                                Map var25;
                                if (func.equals("&beacons")) {
                                    var25 = DataUtils.getBeacons(this.client.getData());
                                    return CommonUtils.convertAll(new LinkedList(var25.values()));
                                }

                                if (func.equals("&beacon_ids")) {
                                    var25 = DataUtils.getBeacons(this.client.getData());
                                    return CommonUtils.convertAll(new LinkedList(var25.keySet()));
                                }

                                int var18;
                                if (func.equals("&beacon_execute_job")) {
                                    var11 = bids(stack);
                                    var12 = BridgeUtilities.getString(stack, "");
                                    var6 = BridgeUtilities.getString(stack, "");
                                    var18 = BridgeUtilities.getInt(stack, 0);

                                    for (String s : var11) {
                                        EncodedCommandBuilder var29 = new EncodedCommandBuilder(this.client);
                                        var29.setCommand(78);
                                        var29.addLengthAndEncodedString(s, var12);
                                        var29.addLengthAndEncodedString(s, var6);
                                        var29.addShort(var18);
                                        byte[] var32 = var29.build();
                                        this.conn.call("beacons.task", CommonUtils.args(s, var32));
                                    }
                                } else {
                                    if (func.equals("&beacon_host_imported_script")) {
                                        var4 = BridgeUtilities.getString(stack, "");
                                        return SleepUtils.getScalar((new PowerShellTasks(this.client, var4)).getImportCradle());
                                    }

                                    if (func.equals("&beacon_host_script")) {
                                        var4 = BridgeUtilities.getString(stack, "");
                                        var12 = BridgeUtilities.getString(stack, "");
                                        return SleepUtils.getScalar((new PowerShellTasks(this.client, var4)).getScriptCradle(var12));
                                    }

                                    BeaconEntry var5;
                                    if (func.equals("&barch")) {
                                        var4 = BridgeUtilities.getString(stack, "");
                                        var5 = DataUtils.getBeacon(this.client.getData(), var4);
                                        if (var5 == null) {
                                            return SleepUtils.getScalar("x86");
                                        }

                                        return SleepUtils.getScalar(var5.arch());
                                    }

                                    if (!func.equals("&beacon_info") && !func.equals("&binfo")) {
                                        if (!func.equals("&beacon_data") && !func.equals("&bdata")) {
                                            final String var7;
                                            final SleepClosure var13;
                                            if (func.equals("&bipconfig")) {
                                                var11 = bids(stack);
                                                var13 = BridgeUtilities.getFunction(stack, scriptInstance);

                                                for (var16 = 0; var16 < var11.length; ++var16) {
                                                    var7 = var11[var16];
                                                    this.conn.call("beacons.task_ipconfig", CommonUtils.args(var11[var16]), new Callback() {
                                                        public void result(String var1, Object var2) {
                                                            Stack var3 = new Stack();
                                                            var3.push(CommonUtils.convertAll(var2));
                                                            var3.push(SleepUtils.getScalar(var7));
                                                            SleepUtils.runCode(var13, var1, null, var3);
                                                        }
                                                    });
                                                }

                                                return SleepUtils.getEmptyScalar();
                                            } else {
                                                final String var8;
                                                if (func.equals("&bls")) {
                                                    var11 = bids(stack);
                                                    var12 = BridgeUtilities.getString(stack, ".");
                                                    if (!stack.isEmpty()) {
                                                        final SleepClosure var17 = BridgeUtilities.getFunction(stack, scriptInstance);

                                                        for (var18 = 0; var18 < var11.length; ++var18) {
                                                            var8 = var11[var18];
                                                            this.conn.call("beacons.task_ls", CommonUtils.args(var11[var18], var12), new Callback() {
                                                                public void result(String var1, Object var2) {
                                                                    Stack var3 = new Stack();
                                                                    var3.push(CommonUtils.convertAll(var2));
                                                                    var3.push(SleepUtils.getScalar(var12));
                                                                    var3.push(SleepUtils.getScalar(var8));
                                                                    SleepUtils.runCode(var17, var1, null, var3);
                                                                }
                                                            });
                                                        }

                                                        return SleepUtils.getEmptyScalar();
                                                    } else {
                                                        TaskBeacon var19 = new TaskBeacon(this.client, this.client.getData(), this.conn, var11);
                                                        var19.Ls(var12);
                                                        return SleepUtils.getEmptyScalar();
                                                    }
                                                } else if (func.equals("&bps")) {
                                                    var11 = bids(stack);
                                                    if (stack.isEmpty()) {
                                                        TaskBeacon var15 = new TaskBeacon(this.client, this.client.getData(), this.conn, var11);
                                                        var15.Ps();
                                                        return SleepUtils.getEmptyScalar();
                                                    } else {
                                                        var13 = BridgeUtilities.getFunction(stack, scriptInstance);

                                                        for (var16 = 0; var16 < var11.length; ++var16) {
                                                            var7 = var11[var16];
                                                            this.conn.call("beacons.task_ps", CommonUtils.args(var11[var16]), new Callback() {
                                                                public void result(String var1, Object var2) {
                                                                    Stack var3 = new Stack();
                                                                    var3.push(CommonUtils.convertAll(var2));
                                                                    var3.push(SleepUtils.getScalar(var7));
                                                                    SleepUtils.runCode(var13, var1, null, var3);
                                                                }
                                                            });
                                                        }

                                                        return SleepUtils.getEmptyScalar();
                                                    }
                                                } else {
                                                    TaskBeacon var10;
                                                    switch (func) {
                                                        case "&beacon_stage_tcp":
                                                            var4 = BridgeUtilities.getString(stack, "");
                                                            var12 = BridgeUtilities.getString(stack, "127.0.0.1");
                                                            var16 = BridgeUtilities.getInt(stack, 0);
                                                            var7 = BridgeUtilities.getString(stack, "");
                                                            var8 = BridgeUtilities.getString(stack, "x86");
                                                            ScListener var9 = ListenerUtils.getListener(this.client, var7);
                                                            var10 = new TaskBeacon(this.client, this.client.getData(), this.conn, new String[]{var4});
                                                            var10.StageTCP(var4, var12, var16, var8, var9);
                                                            return SleepUtils.getEmptyScalar();
                                                        case "&beacon_stage_pipe":
                                                            var4 = BridgeUtilities.getString(stack, "");
                                                            var12 = BridgeUtilities.getString(stack, "127.0.0.1");
                                                            var6 = BridgeUtilities.getString(stack, "");
                                                            var7 = BridgeUtilities.getString(stack, "x86");
                                                            ScListener var21 = ListenerUtils.getListener(this.client, var6);
                                                            String var26 = var21.getConfig().getStagerPipe();
                                                            var10 = new TaskBeacon(this.client, this.client.getData(), this.conn, new String[]{var4});
                                                            var10.StagePipe(var4, var12, var26, var7, var21);
                                                            return SleepUtils.getEmptyScalar();
                                                        case "&openOrActivate":
                                                            var11 = bids(stack);
                                                            if (var11.length == 1) {
                                                                DialogUtils.openOrActivate(this.client, var11[0]);
                                                                return SleepUtils.getEmptyScalar();
                                                            }

                                                            return SleepUtils.getEmptyScalar();
                                                        default:
                                                            if (func.equals("&openBypassUACDialog")) {
                                                                throw new RuntimeException(func + " was removed in Cobalt Strike 4.1");
                                                            }

                                                            if (func.equals("&openElevateDialog")) {
                                                                var11 = bids(stack);
                                                                (new ElevateDialog(this.client, var11)).show();
                                                                return SleepUtils.getEmptyScalar();
                                                            } else {
                                                                if (func.equals("&openOneLinerDialog")) {
                                                                    var11 = bids(stack);
                                                                    (new OneLinerDialog(this.client, var11)).show();
                                                                } else {
                                                                    if (func.equals("&bof_pack")) {
                                                                        var4 = BridgeUtilities.getString(stack, "");
                                                                        var12 = BridgeUtilities.getString(stack, "");
                                                                        Packer var30 = new Packer();

                                                                        for (var18 = 0; var18 < var12.length(); ++var18) {
                                                                            char var27 = var12.charAt(var18);
                                                                            if (var27 != ' ') {
                                                                                if (stack.isEmpty()) {
                                                                                    throw new RuntimeException("No argument corresponds to '" + var27 + "'");
                                                                                }

                                                                                if (var27 == 'b') {
                                                                                    var30.addLengthAndString(BridgeUtilities.getString(stack, ""));
                                                                                } else if (var27 == 'i') {
                                                                                    var30.addInt(BridgeUtilities.getInt(stack, 0));
                                                                                } else if (var27 == 's') {
                                                                                    var30.addShort((short) BridgeUtilities.getInt(stack, 0));
                                                                                } else if (var27 == 'z') {
                                                                                    var30.addLengthAndEncodedStringASCIIZ(this.client, var4, BridgeUtilities.getString(stack, ""));
                                                                                } else {
                                                                                    if (var27 != 'Z') {
                                                                                        throw new RuntimeException("Invalid character in BOF: '" + var27 + "'");
                                                                                    }

                                                                                    var30.addLengthAndWideStringASCIIZ(BridgeUtilities.getString(stack, ""));
                                                                                }
                                                                            }
                                                                        }

                                                                        return SleepUtils.getScalar(var30.getBytes());
                                                                    }

                                                                    if (func.equals("&beacon_inline_execute")) {
                                                                        String bid = BridgeUtilities.getString(stack, "");
                                                                        byte[] objectFile = CommonUtils.toBytes(BridgeUtilities.getString(stack, ""));
                                                                        String entry = BridgeUtilities.getString(stack, "");
                                                                        byte[] args = CommonUtils.toBytes(BridgeUtilities.getString(stack, ""));
                                                                        if (objectFile.length == 0) {
                                                                            throw new RuntimeException("The BOF content (arg 2) is empty. Did you read the right file?");
                                                                        }

                                                                        UserSpecifiedFull userSpecifiedFull = new UserSpecifiedFull(this.client, objectFile, entry, args);
                                                                        userSpecifiedFull.go(bid);
                                                                        return SleepUtils.getEmptyScalar();
                                                                    }
                                                                }

                                                                return SleepUtils.getEmptyScalar();
                                                            }
                                                    }
                                                }
                                            }
                                        }

                                        var4 = BridgeUtilities.getString(stack, "");
                                        var12 = BridgeUtilities.getString(stack, "");
                                        BeaconEntry var14 = DataUtils.getBeacon(this.client.getData(), var4);
                                        if (var14 == null) {
                                            return SleepUtils.getEmptyScalar();
                                        }

                                        return CommonUtils.convertAll(var14.toMap());
                                    }

                                    var4 = BridgeUtilities.getString(stack, "");
                                    var5 = DataUtils.getBeacon(this.client.getData(), var4);
                                    if (var5 == null) {
                                        return SleepUtils.getEmptyScalar();
                                    }

                                    if (!stack.isEmpty()) {
                                        var6 = BridgeUtilities.getString(stack, "");
                                        return CommonUtils.convertAll(var5.toMap().get(var6));
                                    }

                                    return CommonUtils.convertAll(var5.toMap());
                                }
                            }
                        }

                        return SleepUtils.getEmptyScalar();
                }
            }
        }
    }
}
