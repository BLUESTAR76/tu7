package templatesTutorial;

import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.VelocityEngine;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.List;
import java.util.Properties;
import templatesTutorial.Person;
import java.beans.XMLDecoder;
import java.io.FileInputStream;

public class PrintInvitations {
    public static void main(String[] args) {

        List<Person> friends = readFriendsFromXml();
        if (friends == null || friends.isEmpty()) {
            System.err.println("未读取到朋友数据！");
            return;
        }


        VelocityEngine ve = new VelocityEngine();
        Properties props = new Properties();
        props.setProperty(VelocityEngine.RESOURCE_LOADER, "class");
        props.setProperty("class.resource.loader.class", "org.apache.velocity.runtime.resource.loader.ClasspathResourceLoader");
        ve.init(props);

        try (PrintWriter writer = new PrintWriter(new FileWriter("invitations.txt"))) {
            for (Person person : friends) {
                VelocityContext context = new VelocityContext();
                context.put("person", person);

                // 加载模板（根据需要选择vm或html.vm）
                org.apache.velocity.Template template = ve.getTemplate("templates/invitation.vm");//or templates/invitation-html.vm
                template.merge(context, writer);
            }
            System.out.println("邀请信生成成功！");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    private static List<Person> readFriendsFromXml() {
        try (XMLDecoder decoder = new XMLDecoder(new FileInputStream("friends.xml"))) {
            return (List<Person>) decoder.readObject();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}