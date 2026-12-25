import common.PasswordUtil;
import service.ActivityManagementService;
import model.User;
import java.sql.*;
import java.time.*;
import java.util.*;
import static dao.ActivityManagementDAO.*;

/** Runs on a DISPOSABLE MySQL database with migrations, not the shared project.
 * All fixture rows are rolled back; identity sequences can still advance.
 */
public class ActivityManagementIntegrationTest {
    interface Action { void run() throws Exception; }
    private static int checks=0;
    private static void check(boolean b,String message){if(!b)throw new AssertionError(message);checks++;System.out.println("PASS: "+message);}
    private static void blocked(Action a,String message)throws Exception{try{a.run();throw new AssertionError("Expected rejection: "+message);}catch(IllegalArgumentException|SecurityException e){checks++;System.out.println("PASS: "+message+" -> "+e.getMessage());}}
    private static User user(Connection c,String role,String suffix)throws Exception{
        String email="it-bp06-"+role.toLowerCase(Locale.ROOT)+suffix+"@example.com";
        int uid=insert(c,"INSERT INTO users(username,password,full_name,email,role_id,status) SELECT ?,?,?,?,role_id,'ACTIVE' FROM roles WHERE role_name=?",email,PasswordUtil.hash("FixtureOnly@2026!"),role+" test",email,role);
        User u=new User();u.setUserId(uid);u.setRoleName(role);u.setStatus("ACTIVE");u.setEmail(email);
        if(!role.equals("ADMIN")&&!role.equals("FAMILY"))insert(c,"INSERT INTO staff(user_id,staff_code,job_title,max_patients) VALUES(?,?,?,?)",u.getUserId(),"IT"+role.substring(0,2)+suffix,role,10);
        return u;
    }
    public static void main(String[] args)throws Exception{
        if(!"yes".equals(System.getenv("BP06_TEST_DISPOSABLE")))throw new IllegalStateException("Set BP06_TEST_DISPOSABLE=yes only for a disposable MySQL database.");
        byte[] jpg=ActivityManagementUnitTest.sampleImage();
        String url=Objects.requireNonNull(System.getenv("BP06_TEST_URL"));
        if(!url.matches("jdbc:mysql://(localhost|127[.]0[.]0[.]1)(:[0-9]+)?/bp06_test"))throw new IllegalArgumentException("Use local bp06_test only");
        try(Connection c=DriverManager.getConnection(url,System.getenv("BP06_TEST_USER"),System.getenv("BP06_TEST_PASSWORD"))){
            if(!"bp06_test".equals(c.getCatalog())) throw new IllegalStateException("Unexpected schema");
            c.setAutoCommit(false);
            try{
                LocalDateTime now=LocalDateTime.now(ActivityManagementService.ZONE);LocalDate month=now.toLocalDate().withDayOfMonth(1);
                if(total(c,"SELECT COUNT(*) FROM activity_month_plan WHERE plan_month=?",month)>0)throw new IllegalStateException("Current month already has plan; use a clean test database.");
                if(total(c,"SELECT COUNT(*) FROM staff s JOIN users u ON u.user_id=s.user_id JOIN roles r ON r.role_id=u.role_id WHERE r.role_name='MANAGER' AND u.status='ACTIVE' AND s.employment_status='WORKING'")>0)throw new IllegalStateException("Use a clean disposable database without active managers.");
                String tag=UUID.randomUUID().toString().substring(0,8);
                ActivityManagementService manager=new ActivityManagementService(c,user(c,"MANAGER",tag)),admin=new ActivityManagementService(c,user(c,"ADMIN",tag)),cg=new ActivityManagementService(c,user(c,"CAREGIVER",tag)),other=new ActivityManagementService(c,user(c,"CAREGIVER",tag+"b")),doctor=new ActivityManagementService(c,user(c,"DOCTOR",tag)),fam=new ActivityManagementService(c,user(c,"FAMILY",tag)),unrelated=new ActivityManagementService(c,user(c,"FAMILY",tag+"b"));
                int room=insert(c,"INSERT INTO room(room_code,name,room_type,capacity,status) VALUES(?,?,'ACTIVITY',5,'ACTIVE')","IT-"+tag,"Test room");
                int patient=insert(c,"INSERT INTO patient(patient_code,full_name,date_of_birth,gender,cognitive_level) VALUES(?,?,?,'O','MILD')","IT-"+tag,"Synthetic patient",LocalDate.of(1950,1,1));
                update(c,"INSERT INTO patient_family(patient_id,family_user_id,relationship) VALUES(?,?,'Test')",patient,fam.user.getUserId());
                update(c,"INSERT INTO patient_assignment(patient_id,assign_type,staff_id,from_date,assigned_by) VALUES(?,'DOCTOR',?,?,?),(?,'CAREGIVER',?,?,?)",patient,doctor.staff,month,manager.staff,patient,cg.staff,month,manager.staff);
                int pid=cg.createPlan(month,"IT plan","Test plan",1000000);
                check(ActivityManagementService.id(cg.detail(pid),"manager_id")==manager.staff,"Manager assigned automatically");
                cg.editPlan(pid,"IT plan updated","Test plan",1000000);
                check(ActivityManagementService.id(cg.detail(pid),"manager_id")==manager.staff,"Editing preserves assigned manager");
                LocalDateTime start=now.minusMinutes(1).isBefore(month.atStartOfDay())?month.atStartOfDay():now.minusMinutes(1),end=now.plusMinutes(20);
                if(!end.isBefore(month.plusMonths(1).atStartOfDay()))end=month.plusMonths(1).atStartOfDay().minusSeconds(1);
                int aid=cg.saveActivity(pid,0,"IT session","MUSIC","Test description","Objective","Materials","Steps","Safety","ALL",room,5,start,end);
                final LocalDateTime fs=start,fe=end;
                blocked(()->cg.saveActivity(pid,0,"Overlap","MUSIC","Desc","Obj","Mat","Steps","Safety","ALL",room,5,fs,fe),"Reject overlapping room/coordinator");
                blocked(()->cg.addBudget(pid,aid,"MATERIAL","Over budget",100,100000),"Reject excess budget");
                cg.addBudget(pid,aid,"MATERIAL","Materials",5,100000);
                int line=ActivityManagementService.id(one(c,"SELECT id FROM activity_budget_line WHERE plan_id=?",pid),"id");
                blocked(()->cg.submit(pid),"Cannot submit without illustration");
                cg.uploadPhoto(aid,0,"Synthetic illustration",jpg,false);
                check(Boolean.TRUE.equals(cg.proposalChecklist(pid).get(0).get("has_image")),"Illustration present");
                cg.submit(pid);
                blocked(()->cg.changeActivity(aid,"start",""),"Cannot start before approval");
                blocked(()->admin.reviewPlan(pid,"APPROVED","Not permitted",cg.staff),"Admin cannot approve");
                blocked(()->cg.reviewPlan(pid,"APPROVED","Not permitted",cg.staff),"Creator cannot approve");
                manager.reviewPlan(pid,"REJECTED","Test rejection",0);cg.reopen(pid);cg.submit(pid);manager.reviewPlan(pid,"APPROVED","Test approval",cg.staff);
                manager.enroll(aid,patient,false);check(manager.participants(aid).size()==1,"Enrolled patient");
                int ap=ActivityManagementService.id(one(c,"SELECT id FROM activity_participation WHERE activity_id=?",aid),"id");
                blocked(()->other.detail(pid),"Unassigned caregiver cannot access plan");
                check(!doctor.doctorNotes(month).isEmpty(),"Assigned doctor sees patient");doctor.doctorGuidance(ap,"Adapt to ability");
                cg.changeActivity(aid,"start","");
                blocked(()->cg.changeActivity(aid,"finish",""),"Cannot finish without results");
                cg.record(ap,"ATTENDED","MEDIUM","Engaged","Synthetic note","CONCERN");
                cg.changeActivity(aid,"finish","");doctor.doctorReview(ap,"Observe and review clinically");cg.changeActivity(aid,"evaluate","Test evaluation");
                blocked(()->cg.uploadPhoto(aid,ap,"Test photo",jpg,false),"Require consent for patient photo");
                cg.uploadPhoto(aid,ap,"Synthetic photo",jpg,true);
                int mid=ActivityManagementService.id(one(c,"SELECT id FROM activity_media WHERE participation_id=?",ap),"id");
                blocked(()->fam.getPhoto(mid),"Family cannot view pending photo");manager.reviewPhoto(mid,"APPROVED","Test approval");check(fam.familyPhotos(month).size()==1,"Approved album");
                check(fam.getPhoto(mid).get("image_data")!=null,"Linked family can view approved photo");
                blocked(()->unrelated.getPhoto(mid),"Unrelated family cannot view patient photo");
                blocked(()->cg.addInvoice(pid,line,"Test vendor","INV-"+tag,now.toLocalDate(),600000,"image/jpeg",jpg),"Reject invoice over budget");
                cg.addInvoice(pid,line,"Test vendor","INV-"+tag,now.toLocalDate(),300000,"image/jpeg",jpg);
                int inv=ActivityManagementService.id(one(c,"SELECT id FROM activity_invoice WHERE plan_id=?",pid),"id");
                manager.reviewInvoice(inv,"REJECTED","Fix document");cg.addInvoice(pid,line,"Test vendor","INV-"+tag,now.toLocalDate(),300000,"image/jpeg",jpg);manager.reviewInvoice(inv,"APPROVED","Reviewed");
                check(ActivityManagementService.num(manager.report(pid).get(0),"spent")==300000,"Report counts approved invoice once");
                manager.closePlan(pid);check("CLOSED".equals(manager.detail(pid).get("status")),"Monthly plan closes after reconciliation");
                manager.reviewPhoto(mid,"REVOKED","Test withdrawal");blocked(()->fam.getPhoto(mid),"Revoked photo is no longer visible");
                check(!manager.notifications().isEmpty(),"Notification created");
                System.out.println("ACTIVITY MANAGEMENT INTEGRATION: "+checks+" assertions passed (fixtures rolled back)");
            }finally{c.rollback();}
        }
    }
}
