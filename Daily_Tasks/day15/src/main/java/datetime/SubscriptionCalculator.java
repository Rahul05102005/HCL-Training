package datetime;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

public class SubscriptionCalculator {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd MMM uuuu");
    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("dd MMM uuuu, hh:mm a");

    enum Status { NOT_STARTED, ACTIVE, WITHIN_GRACE_PERIOD, EXPIRED }

    static final class Subscription {
        private final String id;
        private final String customerName;
        private final LocalDate startDate;
        private final Period duration;
        private final int gracePeriodDays;

        Subscription(String id, String customerName, LocalDate startDate, Period duration, int gracePeriodDays) {
            this.id = required(id, "id");
            this.customerName = required(customerName, "customerName");
            this.startDate = Objects.requireNonNull(startDate, "startDate is required");
            this.duration = Objects.requireNonNull(duration, "duration is required");
            if (duration.isZero() || duration.isNegative()) throw new IllegalArgumentException("duration must be positive");
            if (gracePeriodDays < 0) throw new IllegalArgumentException("gracePeriodDays cannot be negative");
            this.gracePeriodDays = gracePeriodDays;
        }

        String getId() { return id; }
        String getCustomerName() { return customerName; }
        LocalDate getStartDate() { return startDate; }
        Period getDuration() { return duration; }
        int getGracePeriodDays() { return gracePeriodDays; }
        LocalDate expiryDate() { return startDate.plus(duration); }
        LocalDate gracePeriodEndDate() { return expiryDate().plusDays(gracePeriodDays); }
        long daysRemaining(LocalDate today) { return Math.max(0, ChronoUnit.DAYS.between(today, expiryDate())); }

        Status statusOn(LocalDate date) {
            Objects.requireNonNull(date, "date is required");
            if (date.isBefore(startDate)) return Status.NOT_STARTED;
            if (!date.isAfter(expiryDate())) return Status.ACTIVE;
            if (gracePeriodDays > 0 && !date.isAfter(gracePeriodEndDate())) return Status.WITHIN_GRACE_PERIOD;
            return Status.EXPIRED;
        }

        private static String required(String value, String field) {
            if (value == null || value.isBlank()) throw new IllegalArgumentException(field + " is required");
            return value;
        }
    }

    static final class SubscriptionNotFoundException extends RuntimeException {
        SubscriptionNotFoundException(String id) { super("Subscription not found: " + id); }
    }

    private static final class SubscriptionRepository {
        private final Map<String, Subscription> subscriptions = new HashMap<>();
        void save(Subscription subscription) { subscriptions.put(subscription.getId(), subscription); }
        Optional<Subscription> findById(String id) { return Optional.ofNullable(subscriptions.get(id)); }
    }

    public static void main(String[] args) {
        Subscription sample = new Subscription("SUB-1501", "Asha Menon", LocalDate.of(2026, 1, 15),
                Period.ofMonths(12), 7);
        LocalDate today = LocalDate.now();

        System.out.println("Subscription: " + sample.getId() + " | " + sample.getCustomerName());
        System.out.println("Start date: " + sample.getStartDate().format(DATE_FORMAT));
        System.out.println("Duration: " + sample.getDuration());
        System.out.println("Expiry date: " + sample.expiryDate().format(DATE_FORMAT));
        System.out.println("Days remaining: " + sample.daysRemaining(today));
        System.out.println("Grace period ends: " + sample.gracePeriodEndDate().format(DATE_FORMAT));
        System.out.println("Status today (" + today.format(DATE_FORMAT) + "): " + sample.statusOn(today));

        LocalDateTime meetingStart = LocalDateTime.of(2026, 12, 2, 9, 0);
        LocalDateTime meetingEnd = meetingStart.plusHours(2).plusMinutes(30);
        Duration meetingDuration = Duration.between(meetingStart, meetingEnd);
        System.out.println("Formatted local time: " + meetingStart.format(DATE_TIME_FORMAT));
        System.out.println("Meeting duration: " + meetingDuration.toHours() + " hours and "
                + meetingDuration.toMinutesPart() + " minutes");
        System.out.println("Calendar duration: " + Period.between(sample.getStartDate(), sample.expiryDate()));

        ZonedDateTime utc = ZonedDateTime.of(2026, 12, 2, 9, 0, 0, 0, ZoneOffset.UTC);
        ZonedDateTime ist = utc.withZoneSameInstant(ZoneId.of("Asia/Kolkata"));
        System.out.println("UTC: " + utc);
        System.out.println("IST: " + ist);

        demonstrateOptional();
        demonstrateLookup(sample);
        checkStatusBoundaries(sample);
    }

    private static void demonstrateOptional() {
        Optional<String> guaranteed = Optional.of("Asha");
        String nullableName = null;
        Optional<String> maybeName = Optional.ofNullable(nullableName);
        Optional<String> presentNullable = Optional.ofNullable("Meera");
        Optional<String> missing = Optional.empty();
        Optional<Integer> nameLength = guaranteed.map(String::length);
        Optional<String> uppercase = presentNullable.flatMap(SubscriptionCalculator::uppercaseIfPresent);

        System.out.println("Optional.of/map: " + nameLength.orElse(0));
        System.out.println("Optional.ofNullable(null): " + maybeName.isPresent());
        System.out.println("Optional.ofNullable(value): " + presentNullable.orElse("missing"));
        System.out.println("Optional.empty(): " + missing.isPresent());
        guaranteed.filter(name -> name.startsWith("A")).ifPresent(name -> System.out.println("Filtered name: " + name));
        System.out.println("flatMap result: " + uppercase.orElse("No name to transform"));

        int[] fallbackCalls = {0};
        Supplier<String> fallback = () -> { fallbackCalls[0]++; return "fallback"; };
        Optional<String> present = Optional.of("available");
        String eager = present.orElse(fallback.get());
        System.out.println("orElse on present value: " + eager + " (fallback calls=" + fallbackCalls[0] + ")");
        String lazy = present.orElseGet(fallback);
        System.out.println("orElseGet on present value: " + lazy + " (fallback calls=" + fallbackCalls[0] + ")");
    }

    private static Optional<String> uppercaseIfPresent(String value) {
        return value == null || value.isBlank() ? Optional.empty() : Optional.of(value.toUpperCase());
    }

    private static void demonstrateLookup(Subscription sample) {
        SubscriptionRepository repository = new SubscriptionRepository();
        repository.save(sample);
        System.out.println("Found subscription: " + repository.findById(sample.getId())
                .map(Subscription::getCustomerName).orElse("Unknown customer"));
        try {
            repository.findById("missing-id").orElseThrow(() -> new SubscriptionNotFoundException("missing-id"));
        } catch (SubscriptionNotFoundException exception) {
            System.out.println(exception.getMessage());
        }
    }

    private static void checkStatusBoundaries(Subscription subscription) {
        if (subscription.statusOn(subscription.getStartDate().minusDays(1)) != Status.NOT_STARTED
                || subscription.statusOn(subscription.getStartDate()) != Status.ACTIVE
                || subscription.statusOn(subscription.expiryDate()) != Status.ACTIVE
                || subscription.statusOn(subscription.expiryDate().plusDays(1)) != Status.WITHIN_GRACE_PERIOD
                || subscription.statusOn(subscription.gracePeriodEndDate()) != Status.WITHIN_GRACE_PERIOD
                || subscription.statusOn(subscription.gracePeriodEndDate().plusDays(1)) != Status.EXPIRED) {
            throw new IllegalStateException("Subscription status boundary check failed");
        }
        System.out.println("Status boundary checks: passed");
    }
}
