package com.shatteredpixel.shatteredpixeldungeon.utils;

//moonshine, the mod forked the engine to add this. Ours keeps it in the game instead

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Documented
@Target(ElementType.FIELD)
public @interface Storeable {
    Class enumClass() default Enum.class;

    /**
     * Ignore errors while restoring field.
     * @return boolean
     */
    boolean ignoreExceptions() default false;

    /**
     * Field won't be changed if no key presents in bundle.
     * @return boolean
     */
    boolean ignoreNull() default true;
}
