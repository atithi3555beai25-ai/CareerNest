@FunctionalInterface
public interface EligibilityRule {
    boolean check(Student student, Job job);

    default String failureMessage() {
        return "Eligibility requirement not met";
    }
}
