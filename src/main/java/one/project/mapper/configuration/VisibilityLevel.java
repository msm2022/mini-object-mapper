package one.project.mapper.configuration;

import java.lang.reflect.Member;
import java.lang.reflect.Modifier;

public enum VisibilityLevel {
    /**
     * Value that means that all kinds of access modifiers are acceptable,
     * from private to public.
     */
    ANY,
    /**
     * Value that means that any other access modifier other than 'private'
     * is considered auto-detectable.
     */
    NON_PRIVATE,
    /**
     * Value that means access modifiers 'protected' and 'public' are
     * auto-detectable (and 'private' and "package access" == no modifiers
     * are not)
     */
    PROTECTED_AND_PUBLIC,
    /**
     * Value to indicate that only 'public' access modifier is considered
     * auto-detectable.
     */
    PUBLIC_ONLY,
    /**
     * Value that indicates that no access modifiers are auto-detectable:
     * this can be used to explicitly disable auto-detection for specified
     * types.
     */
    NONE,

    /**
     * Value that indicates that default visibility level (whatever it is,
     * depends on context) is to be used. This usually means that inherited
     * value (from parent visibility settings) is to be used.
     */
    DEFAULT;

    public boolean isVisible(Member m) {
        switch (this) {
            case ANY:
                return true;
            case NONE:
                return false;
            case NON_PRIVATE:
                return !Modifier.isPrivate(m.getModifiers());
            case PROTECTED_AND_PUBLIC:
                if (Modifier.isProtected(m.getModifiers())) {
                    return true;
                }
                // fall through to public case:
            case PUBLIC_ONLY:
                return Modifier.isPublic(m.getModifiers());
            default:
                return false;
        }
    }
}


