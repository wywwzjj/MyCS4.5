package graph;

import java.util.*;

public class TouchMap extends HashMap {
    protected Set touched = new HashSet();

    public void startUpdates() {
        this.touched.clear();
    }

    public void touch(Object var1) {
        this.touched.add(var1);
    }

    public List clearUntouched() {
        LinkedList var1 = new LinkedList();
        Iterator var2 = this.entrySet().iterator();

        while (var2.hasNext()) {
            Entry var3 = (Entry) var2.next();
            if (!this.touched.contains(var3.getKey())) {
                var1.add(var3);
                var2.remove();
            }
        }

        return var1;
    }
}
