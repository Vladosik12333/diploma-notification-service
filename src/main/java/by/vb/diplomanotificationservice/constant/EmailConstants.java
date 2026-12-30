package by.vb.diplomanotificationservice.constant;

public final class EmailConstants {
	public static final String PLAN_UPDATED_SUBJECT = "Trip it! · Your trip for %s has been " +
	                                                  "updated";
	public static final String PLAN_UPDATED_TEXT = """
			Your plan for %s, %s (%s – %s) has a new status: %s.

			Open it here:
			%s
			""";

	public static final String VERIFICATION_SUBJECT = "Trip it! · Confirm your email";
	public static final String VERIFICATION_TEXT = """
			Welcome to Trip it!
			
			Confirm your email by opening this link (valid for 24 hours):
			%s
			
			If you did not create an account, ignore this email.
			""";
}
