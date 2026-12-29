package com.hcl.solidpatterns;
import com.hcl.solidpatterns.adapter.LegacyTextGateway;
import com.hcl.solidpatterns.adapter.LegacyTextNotificationAdapter;
import com.hcl.solidpatterns.builder.StudentProfile;
import com.hcl.solidpatterns.dependencyinjection.EmailMessageSender;
import com.hcl.solidpatterns.dependencyinjection.ReminderService;
import com.hcl.solidpatterns.dependencyinjection.SmsMessageSender;
import com.hcl.solidpatterns.factory.NotificationFactory;
import com.hcl.solidpatterns.repository.StudentDirectory;
import com.hcl.solidpatterns.srp.EmailService;
import com.hcl.solidpatterns.srp.InMemoryStudentRepository;
import com.hcl.solidpatterns.srp.Student;
import com.hcl.solidpatterns.srp.StudentService;
import com.hcl.solidpatterns.srp.StudentValidator;
import com.hcl.solidpatterns.strategy.CreditCardPayment;
import com.hcl.solidpatterns.strategy.PaymentService;
import com.hcl.solidpatterns.strategy.UPIPayment;
import java.math.BigDecimal;
public class Main {
    public static void main(String[] args) {
        var repository = new InMemoryStudentRepository();
        var service = new StudentService(new StudentValidator(), repository, new EmailService());
        System.out.println("SRP: " + service.register(new Student("S101", "Asha", "asha@example.com")));
        System.out.println("Repository: " + repository.findAll().size() + " student stored");
        System.out.println("Strategy: " + new PaymentService(new CreditCardPayment()).checkout(new BigDecimal("250.00")));
        System.out.println("Strategy: " + new PaymentService(new UPIPayment()).checkout(new BigDecimal("125.00")));
        System.out.println("Constructor injection: " + new ReminderService(new EmailMessageSender()).remind("Class at 10"));
        System.out.println("Constructor injection: " + new ReminderService(new SmsMessageSender()).remind("Class at 10"));
        var factory = new NotificationFactory();
        System.out.println("Factory: " + factory.create("email").send("Welcome"));
        System.out.println("Adapter: " + new LegacyTextNotificationAdapter(new LegacyTextGateway(), "000-0000").send("Demo only"));
        var profile = new StudentProfile.Builder("S102", "Ravi").email("ravi@example.com").department("Computer Science").age(21).build();
        System.out.println("Builder: " + profile);
        StudentDirectory directory = new StudentDirectory(new InMemoryStudentRepository());
        System.out.println("DIP: " + directory.register(new Student("S103", "Mina", "mina@example.com")));
    }
}
