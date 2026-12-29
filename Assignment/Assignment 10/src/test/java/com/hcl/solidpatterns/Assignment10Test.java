package com.hcl.solidpatterns;
import static org.junit.jupiter.api.Assertions.*;
import com.hcl.solidpatterns.adapter.LegacyTextGateway;
import com.hcl.solidpatterns.adapter.LegacyTextNotificationAdapter;
import com.hcl.solidpatterns.builder.StudentProfile;
import com.hcl.solidpatterns.dependencyinjection.EmailMessageSender;
import com.hcl.solidpatterns.dependencyinjection.ReminderService;
import com.hcl.solidpatterns.dependencyinjection.SmsMessageSender;
import com.hcl.solidpatterns.factory.EmailNotification;
import com.hcl.solidpatterns.factory.NotificationFactory;
import com.hcl.solidpatterns.factory.SMSNotification;
import com.hcl.solidpatterns.repository.StudentDirectory;
import com.hcl.solidpatterns.srp.*;
import com.hcl.solidpatterns.strategy.*;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class Assignment10Test {
    private Student sample() { return new Student("S1", "Asha", "asha@example.com"); }
    @Test void validatorAcceptsValidStudentAndRejectsBadEmail() {
        var validator = new StudentValidator(); assertDoesNotThrow(() -> validator.validate(sample()));
        assertThrows(IllegalArgumentException.class, () -> validator.validate(new Student("S2", "Asha", "bad-email")));
    }
    @Test void repositorySavesFindsAndListsStudents() {
        StudentRepository repo = new InMemoryStudentRepository(); repo.save(sample());
        assertEquals(sample(), repo.findById("S1").orElseThrow()); assertEquals(1, repo.findAll().size());
    }
    @Test void studentServiceValidatesThenStoresAndReturnsEmailConfirmation() {
        var repo = new InMemoryStudentRepository(); var service = new StudentService(new StudentValidator(), repo, new EmailService());
        assertEquals("Welcome email sent to asha@example.com", service.register(sample()));
        assertTrue(repo.findById("S1").isPresent());
        assertThrows(IllegalArgumentException.class, () -> service.register(new Student("", "Asha", "bad")));
    }
    @Test void paymentServiceCanUseEitherStrategy() {
        var amount = new BigDecimal("50.00");
        assertTrue(new PaymentService(new CreditCardPayment()).checkout(amount).contains("credit card"));
        assertTrue(new PaymentService(new UPIPayment()).checkout(amount).contains("UPI"));
    }
    @Test void factoryCreatesRequestedNotification() {
        var factory = new NotificationFactory();
        assertInstanceOf(EmailNotification.class, factory.create("email")); assertInstanceOf(SMSNotification.class, factory.create("SMS"));
        assertThrows(IllegalArgumentException.class, () -> factory.create("push"));
    }
    @Test void adapterTranslatesApplicationCallToLegacyGateway() {
        var adapter = new LegacyTextNotificationAdapter(new LegacyTextGateway(), "000-0000");
        assertEquals("Legacy text to 000-0000: Hello", adapter.send("Hello"));
    }
    @Test void builderCreatesProfileWithOptionalFieldsAndDefaults() {
        var profile = new StudentProfile.Builder("S3", "Ravi").department("Science").age(20).build();
        assertEquals("Ravi", profile.name()); assertEquals("Not provided", profile.email()); assertEquals("Science", profile.department());
    }
    @Test void constructorInjectionAcceptsDifferentSenderImplementations() {
        assertEquals("Email: Hello", new ReminderService(new EmailMessageSender()).remind("Hello"));
        assertEquals("SMS: Hello", new ReminderService(new SmsMessageSender()).remind("Hello"));
    }
    @Test void directoryUsesRepositoryAbstraction() {
        var repo = new InMemoryStudentRepository(); var directory = new StudentDirectory(repo);
        directory.register(sample()); assertEquals(sample(), repo.findById("S1").orElseThrow());
    }
}
