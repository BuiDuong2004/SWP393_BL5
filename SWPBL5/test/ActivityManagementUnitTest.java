import service.ActivityManagementService;
import common.ActivityAttachmentUtil;
import common.PasswordUtil;
import javax.imageio.ImageIO;
import java.io.ByteArrayInputStream;
import java.util.*;
public class ActivityManagementUnitTest {
  interface Action {void run() throws Exception;}
  static int tests=0;
  static void check(boolean value,String what){if(!value)throw new AssertionError(what);tests++;System.out.println("PASS: "+what);}
  static void fail(Action a,String what)throws Exception{try{a.run();throw new AssertionError("Should reject: "+what);}catch(IllegalArgumentException|SecurityException e){tests++;System.out.println("PASS: reject "+what);}}
  static byte[] sampleImage() throws Exception {
    java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream();
    ImageIO.write(new java.awt.image.BufferedImage(24,24,java.awt.image.BufferedImage.TYPE_INT_RGB),"jpg",out);
    return out.toByteArray();
  }
  public static void main(String[] args)throws Exception{
    check(ActivityManagementService.money("250000")==250000,"VND integer amount");
    fail(()->ActivityManagementService.money("0"),"zero amount");fail(()->ActivityManagementService.money("-10"),"negative amount");fail(()->ActivityManagementService.money("10.5"),"fractional VND");fail(()->ActivityManagementService.money("1000000000001"),"oversized amount");
    check("abc".equals(ActivityManagementService.text(" abc ",5)),"trim required text");fail(()->ActivityManagementService.text(" ",5),"blank field");fail(()->ActivityManagementService.text("123456",5),"long field");
    check("MEMORY_GAME".equals(ActivityManagementService.choice("MEMORY_GAME",ActivityManagementService.TYPES)),"allowed activity type");fail(()->ActivityManagementService.choice("X",ActivityManagementService.TYPES),"unknown type");fail(()->ActivityManagementService.permit(false,"forbidden"),"permission denied");
    byte[] raw=sampleImage();byte[] normalized=ActivityAttachmentUtil.jpeg(raw);check(ImageIO.read(new ByteArrayInputStream(normalized))!=null,"image normalization returns JPEG");check(normalized.length<=5242880,"image output cap");fail(()->ActivityAttachmentUtil.jpeg(new byte[]{1,2,3}),"invalid image");check(ActivityAttachmentUtil.pdf("%PDF-1.7".getBytes()),"PDF magic recognized");check(!ActivityAttachmentUtil.pdf("fake.pdf".getBytes()),"fake PDF rejected");
    String hashed=PasswordUtil.hash("FixtureOnly@2026!");check(PasswordUtil.verify("FixtureOnly@2026!",hashed),"PBKDF2 valid password");check(!PasswordUtil.verify("wrong",hashed),"PBKDF2 wrong password rejected");
    System.out.println("ACTIVITY MANAGEMENT UNIT: "+tests+" assertions passed");
  }
}
