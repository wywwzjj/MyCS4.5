package aggressor.windows;

import aggressor.DataManager;
import aggressor.DataUtils;
import aggressor.WindowCleanup;
import common.*;
import console.*;
import cortana.Cortana;
import sleep.runtime.SleepUtils;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.util.*;

public class EventLog extends AObject implements ActionListener, ConsolePopup, Callback, Do {
    protected Console console = null;
    protected TeamQueue conn = null;
    protected Cortana engine = null;
    protected DataManager data = null;
    protected String nick = null;
    protected WindowCleanup state = null;
    protected String lag = "??";

    public EventLog(DataManager var1, Cortana var2, TeamQueue var3) {
        this.engine = var2;
        this.conn = var3;
        this.data = var1;
        this.nick = DataUtils.getNick(var1);
        this.console = new ActivityConsole(true);
        this.console.updatePrompt(Colors.underline("event") + "> ");
        this.console.getInput().addActionListener(this);
        String var4 = var2.format("EVENT_SBAR_LEFT", this.sbarArgs("00"));
        String var5 = var2.format("EVENT_SBAR_RIGHT", this.sbarArgs("00"));
        this.console.getStatusBar().set(var4, var5);
        StringBuffer var6 = new StringBuffer();
        Iterator var7 = var1.getTranscriptAndSubscribeSafe("eventlog", this).iterator();

        while (var7.hasNext()) {
            var6.append(this.format("eventlog", var7.next()));
        }

        this.console.append(var6.toString());
        this.state = var1.unsubOnClose("eventlog", this);
        new EventLog._A();
        this.console.setPopupMenu(this);
        Timers.getTimers().every(1000L, "time", this);
        Timers.getTimers().every(10000L, "lag", this);
    }

    protected Stack sbarArgs(String var1) {
        Stack var2 = new Stack();
        var2.push(SleepUtils.getScalar(var1));
        return var2;
    }

    public boolean moment(String var1) {
        if ("time".equals(var1) && this.console.isShowing()) {
            String var2 = CommonUtils.padr(this.lag, "0", 2);
            String var3 = this.engine.format("EVENT_SBAR_LEFT", this.sbarArgs(var2));
            String var4 = this.engine.format("EVENT_SBAR_RIGHT", this.sbarArgs(var2));
            this.console.getStatusBar().set(var3, var4);
        } else if ("lag".equals(var1)) {
            this.lag = "??";
            this.conn.call("aggressor.ping", CommonUtils.args(Long.valueOf(System.currentTimeMillis())), new Callback() {
                public void result(String var1, Object var2) {
                    Long var3 = (Long) var2;
                    EventLog.this.lag = String.valueOf((int) ((double) (System.currentTimeMillis() - var3) / 1000.0D));
                }
            });
        }

        return this.state.isOpen();
    }

    public ActionListener cleanup() {
        return this.state;
    }

    public Console getConsole() {
        return this.console;
    }

    public void result(String var1, Object var2) {
        this.console.append(this.format(var1, var2));
    }

    public String format(String var1, Object var2) {
        LoggedEvent var3 = (LoggedEvent) var2;
        String var4 = var3.eventName();
        Stack var5 = var3.eventArguments();
        String var6 = this.engine.format(var4.toUpperCase(), var5);
        return var6 == null ? "" : var6 + "\n";
    }

    public void showPopup(String var1, MouseEvent var2) {
        this.engine.getMenuBuilder().installMenu(var2, "eventlog", new Stack());
    }

    public void actionPerformed(ActionEvent var1) {
        String var2 = var1.getActionCommand();
        ((JTextField) var1.getSource()).setText("");

        try {
            String var3 = this.console.processHistoryBang(var2);
            if (!var3.isEmpty()) {
                var2 = var3;
            }
        } catch (Exception var6) {
            this.console.append(var6.getMessage() + "\n");
            return;
        }

        this.console.addCommandToHistory(var2);
        CommandParser var7 = new CommandParser(var2);
        if (var7.is("/msg")) {
            if (var7.verify("AZ")) {
                String var4 = var7.popString();
                String var5 = var7.popString();
                this.conn.call("aggressor.event", CommonUtils.args(LoggedEvent.Private(this.nick, var5, var4)), null);
            }
        } else if (!var7.is("/names") && !var7.is("/sc")) {
            if (var7.is("/me")) {
                if (var7.verify("Z")) {
                    this.conn.call("aggressor.event", CommonUtils.args(LoggedEvent.Action(this.nick, var7.popString())), null);
                }
            } else {
                if (var7.is("history")) {
                    int var9 = var7.popHistoryArgument();
                    if (var7.hasError()) {
                        this.console.append(var7.error() + "\n");
                    } else {
                        this.getConsole().showHistory(var9);
                    }

                    return;
                }

                if (var2.length() > 0) {
                    this.conn.call("aggressor.event", CommonUtils.args(LoggedEvent.Public(this.nick, var2)), null);
                }
            }
        } else {
            LinkedList var8 = new LinkedList(DataUtils.getUsers(this.data));
            Collections.sort(var8);
            Stack var10 = new Stack();
            var10.push(SleepUtils.getArrayWrapper(var8));
            this.console.append(this.engine.format("EVENT_USERS", var10) + "\n");
        }
    }

    private class _A extends GenericTabCompletion {
        public _A() {
            super(EventLog.this.console);
        }

        public Collection getOptions(String var1) {
            LinkedList var2 = new LinkedList(DataUtils.getUsers(EventLog.this.data));
            LinkedList var3 = new LinkedList();
            var3.add("/me");
            var3.add("/msg");
            var3.add("/names");
            var3.add("/sc");

            String var5;
            for (Iterator var4 = var2.iterator(); var4.hasNext(); var3.add(var5)) {
                var5 = String.valueOf(var4.next());
                if (var1.indexOf(" ") > -1) {
                    var3.add("/msg " + var5);
                }
            }

            Collections.sort(var3);
            Cortana.filterList(var3, var1);
            return var3;
        }
    }
}
