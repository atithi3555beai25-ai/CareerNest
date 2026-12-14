import java.util.List;
import java.util.stream.Collectors;

public class EligibilityRuleEngine {

    private final List<EligibilityRule> rules = List.of(
            new CgpaEligibilityRule(),
            new BranchEligibilityRule(),
            new BacklogEligibilityRule()
    );

    public EligibilityResult check(Student student, Job job) {
        if (student == null || job == null) {
            return new EligibilityResult(false, "Student or job not found");
        }

        String reasons = rules.stream()
                .filter(rule -> !rule.check(student, job))
                .map(EligibilityRule::failureMessage)
                .collect(Collectors.joining(", "));

        if (!reasons.isEmpty()) {
            return new EligibilityResult(false, "Not eligible: " + reasons);
        }

        return new EligibilityResult(true, "Eligible for this job");
    }
}
