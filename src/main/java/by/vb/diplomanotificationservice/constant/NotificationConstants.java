package by.vb.diplomanotificationservice.constant;

import java.time.format.DateTimeFormatter;

public final class NotificationConstants {
	public static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("d MMM yyyy");
	public static final String TRIP_LINK_TEMPLATE = "%s/trips/%d";
}
