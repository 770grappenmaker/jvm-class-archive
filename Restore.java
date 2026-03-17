import java.io.DataInputStream;
import java.io.FileInputStream;
import java.io.IOException;

public class Restore {
    // we do the very stupid thing of, assume everything works!
    public static void main(String[] args) throws IOException {
        String cmd = System.getProperty("sun.java.command");
        int idx = cmd.indexOf(' ');
        if (idx > 0) cmd = cmd.substring(0, idx);
        DataInputStream inp = new DataInputStream(ClassLoader.getSystemResourceAsStream(cmd.replace('.', '/') + ".class"));

        inp.skipBytes(8);

        int cstPoolSize = inp.readUnsignedShort() - 1;
        for (int i = 0; i < cstPoolSize; i++) {
            int type = inp.read();
            if (type == 1) {
                inp.skipBytes(inp.readUnsignedShort());
            } else if (type == 7 || type == 8) {
                inp.skipBytes(2);
            } else if (type == 9 || type == 10 || type == 12) {
                inp.skipBytes(4);
            }
        }

        inp.skipBytes(10);
        int methodCnt = inp.readUnsignedShort();

        for (int i = 0; i < methodCnt; i++) {
            inp.skipBytes(6);
            int methodAttribCnt = inp.readUnsignedShort();
            for (int j = 0; j < methodAttribCnt; j++) {
                inp.readUnsignedShort();
                inp.skipBytes(inp.readInt());
            }
        }

        inp.skipBytes(8);

        byte[] buf = new byte[1024];
        int read;
        while ((read = inp.read(buf, 0, 1024)) >= 0) {
            System.out.write(buf, 0, read);
        }

        inp.close();
    }
}
