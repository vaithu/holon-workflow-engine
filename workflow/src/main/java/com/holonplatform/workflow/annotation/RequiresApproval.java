package com.holonplatform.workflow.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Declarative shorthand for an {@code AmountBasedRule} (and optionally a
 * {@code RoleBasedRule}) on a {@code WorkflowAware} document type, for
 * apps that don't need the full {@code ApprovalRuleSet} builder API.
 * Processed by the Spring Boot starter's auto-configuration; ignored by
 * the core engine when used standalone.
 * <p>
 * Single-rule shorthand:
 * <pre>{@code @RequiresApproval(amountThreshold = 10000, approverRole = "manager")}</pre>
 * Multi-stage shorthand (each element is one stage in order):
 * <pre>{@code @RequiresApproval(stages = {
 *     @Stage(amountThreshold = 10000, approverRole = "manager"),
 *     @Stage(approverRole = "director")
 * })}</pre>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface RequiresApproval {

    /**
     * Explicit rules for the single-stage form. When non-empty, this takes
     * precedence over the legacy amount/role attributes.
     */
    Rule[] rules() default {};

    /** Amount threshold above which approval is required; -1 (default) disables the check. */
    double amountThreshold() default -1;

    /** Role required to approve. Defaults to "manager". */
    String approverRole() default "manager";

    /**
     * Ordered stages of the approval chain. When this is non-empty it
     * takes precedence over {@link #amountThreshold} / {@link #approverRole}.
     */
    Stage[] stages() default {};

    /** Single-stage declaration for use inside {@link #stages()}. */
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    @interface Stage {
        /** Explicit rules for this stage. When non-empty, legacy attributes are ignored. */
        Rule[] rules() default {};
        /** Optional amount threshold for an AmountBasedRule; -1 disables. */
        double amountThreshold() default -1;
        /** Role required to approve this stage. Defaults to "manager". */
        String approverRole() default "manager";
        /** Optional: how many days before tasks in this stage escalate to {@link #escalationRole()}. */
        int timeoutDays() default -1;
        /** Optional: role to escalate to when tasks in this stage become overdue. */
        String escalationRole() default "";
    }

    /**
     * A data-only rule declaration. {@code type} accepts the built-in rule
     * types ({@code amount}, {@code role}, {@code department}, {@code
     * hierarchy}, and {@code any}) or an application rule registered with
     * {@code RuleFactory}. Parameters use {@code key=value} notation.
     *
     * <pre>{@code
     * @RequiresApproval(stages = @Stage(rules = {
     *     @Rule(type = "department",
     *           params = {"requesterDepartment=sales", "approverDepartment=finance"})
     * }))
     * }</pre>
     */
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    @interface Rule {
        String type();
        String[] params() default {};
        int escalationDays() default -1;
        String escalationRole() default "";
    }
}
