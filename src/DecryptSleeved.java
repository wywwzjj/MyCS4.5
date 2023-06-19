import common.Authorization;
import common.SleevedResource;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class DecryptSleeved {
    public static void main(String[] args) throws IOException {
        new Authorization();

        // File decrypted = new File("decrypted_sleeve");
        File decrypted = new File("D:\\Tools\\RedTeam\\CobaltStrike\\MyCS4.8\\decrypted_sleeve");
        decrypted.mkdirs();

        File files = new File("D:\\Tools\\RedTeam\\CobaltStrike\\MyCS4.8\\decompiled_src\\sleeve");
        for (File file : files.listFiles()) {
            byte[] bytes = SleevedResource.readResource("sleeve/" + file.getName());
            if (bytes != null && bytes.length > 0) {
                try (FileOutputStream fos = new FileOutputStream("decrypted_sleeve\\" + file.getName())) {
                    fos.write(bytes);
                }
            }
        }
    }
}
