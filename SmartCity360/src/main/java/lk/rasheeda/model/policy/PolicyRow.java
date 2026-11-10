
package lk.rasheeda.model.policy;

public record PolicyRow(
        long policyId,
        String policyName,
        String ruleText,
        String createdAt
) {
}
