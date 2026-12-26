package dbu.lab.persistence;
import java.nio.file.*;
import java.util.*;
public final class IdentityGuardTest {
  public static void main(String[] args) throws Exception {
    Path dir=Files.createTempDirectory("dbu-identity-"); Path file=dir.resolve("p.dbup");
    UUID a=UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
    UUID b=UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb");
    ProfileStore s=new ProfileStore(file);
    s.save(new ProfileStore.Profile(a, Map.of("power",100)));
    boolean rejected=false;
    try { s.save(new ProfileStore.Profile(b, Map.of("power",999))); }
    catch (java.io.IOException expected) { rejected=true; }
    var after=s.load();
    if(!rejected || after.profile()==null || !after.profile().playerId().equals(a))
      throw new AssertionError("identity overwrite was not prevented");
    System.out.println("PASS mismatched UUID rejected; original profile preserved");
    try(var w=Files.walk(dir)){w.sorted(Comparator.reverseOrder()).forEach(p->{try{Files.deleteIfExists(p);}catch(Exception ignored){}});}
  }
}
