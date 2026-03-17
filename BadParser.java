import java.io.*;

// very very very very very very very quickly thrown together
// "postscript commenter"
// for the .class file format
// supports basically only Restore.class
public class BadParser {
    static class PrintingStream extends InputStream {
        private final InputStream backing;

        PrintingStream(InputStream backing) {
            this.backing = backing;
        }

        @Override
        public int read() throws IOException {
            int res = backing.read();
            if (res != -1) System.out.printf("%02x", res);
            return res;
        }
    }

    public static void main(String[] args) throws IOException {
        BufferedInputStream underlying = new BufferedInputStream(new FileInputStream(args[0]));
        DataInputStream inp = new DataInputStream(new PrintingStream(underlying));

        System.out.println("# Begin class file:");
        inp.skipBytes(4);
        System.out.println(" # Magic");
        inp.skipBytes(2);
        System.out.println(" # Minor version");
        inp.skipBytes(2);
        System.out.println(" # Major version");
        int cstPoolSize = inp.readUnsignedShort() - 1;
        System.out.println(" # Constant pool size");

        System.out.println();
        System.out.printf("# Begin constant pool (size %s):%n", cstPoolSize);
        System.out.println();

        DataInputStream underlyingInp = new DataInputStream(underlying);
        String[] utfs = new String[cstPoolSize];
        underlying.mark(65535);

        for (int i = 0; i < cstPoolSize; i++) {
            switch (underlyingInp.read()) {
                case 1 -> {
                    int len = underlyingInp.readUnsignedShort();
                    String utf = new String(underlyingInp.readNBytes(len));
                    utfs[i] = utf;
                }
                case 7, 8 -> underlyingInp.skipBytes(2);
                case 9, 10, 12 -> underlyingInp.skipBytes(4);
            }
        }

        underlying.reset();

        for (int i = 0; i < cstPoolSize; i++) {
            System.out.println("# idx " + (i + 1));

            int type = inp.read();
            switch (type) {
                case 1 -> {
                    System.out.println(" # Type: Utf8");
                    int len = inp.readUnsignedShort();
                    System.out.println(" # Length");
                    inp.skipBytes(len);
                    System.out.println(" # " + utfs[i]);
                }
                case 7 -> {
                    System.out.println(" # Type: Class");
                    inp.skipBytes(2);
                    System.out.println(" # Index");
                }
                case 9 -> System.out.println(" # Type: FieldRef");
                case 10 -> System.out.println(" # Type: MethodRef");
                case 12 -> System.out.println(" # Type: NameAndType");
                case 8 -> {
                    System.out.println(" # Type: String");
                    int idx = inp.readUnsignedShort();
                    System.out.println(" # Utf8 Index (" + utfs[idx - 1] + ")");
                }
            }

            if (type == 9 || type == 10 || type == 12) {
                inp.skipBytes(2);
                System.out.println(" # Class Index");
                inp.skipBytes(2);
                System.out.println(" # NameAndType index");
            }

            System.out.println();
        }

        System.out.println();
        System.out.println("# End constant pool:");
        System.out.println();
        inp.skipBytes(10);
        System.out.println();
        System.out.println("# Start methods:");
        int methodCnt = inp.readUnsignedShort();
        System.out.println(" # Method count");

        for (int i = 0; i < methodCnt; i++) {
            System.out.println();
            System.out.println("# Start method:");

            inp.skipBytes(2);
            System.out.println(" # Access flags");

            int nameIdx = inp.readUnsignedShort();
            System.out.println(" # Name index (" + utfs[nameIdx - 1] + ")");

            int descIdx = inp.readUnsignedShort();
            System.out.println(" # Descriptor index (" + utfs[descIdx - 1] + ")");

            int methodAttribCnt = inp.readUnsignedShort();
            System.out.println(" # Attribute count");
            for (int j = 0; j < methodAttribCnt; j++) {
                System.out.println();
                System.out.println("# Begin attribute:");

                int attrIdx = inp.readUnsignedShort();
                System.out.println(" # Attribute name index (" + utfs[attrIdx - 1] + ")");
                inp.skipBytes(inp.readInt());

                System.out.println();
                System.out.println("# End attribute");
            }

            System.out.println();
            System.out.println("# End method");
        }

        System.out.println("# End methods");
        inp.skipBytes(8);

        byte[] buf = new byte[1024];
        while (inp.read(buf, 0, 1024) >= 0) {
        }

        inp.close();
    }
}
