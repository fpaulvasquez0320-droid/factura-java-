import java.nio.file.*; public class Gen { public static void main(String[] a) throws Exception { Files.writeString(Path.of(a[0]), a[1]); } }  
