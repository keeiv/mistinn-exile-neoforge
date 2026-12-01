package life.shizune.mistinn.platform;

/** Whether a pack the mod carries is on from the start, and whether it can be turned off. */
public enum PackActivationType {
	/** Off until someone picks it. */
	NORMAL,
	/** On from the start, and can be turned off. */
	DEFAULT_ENABLED,
	/** Always on. */
	ALWAYS_ENABLED
}
