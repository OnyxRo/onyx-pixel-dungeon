//from the original Too Cruel PD (toocruelold), its weapon curses use it
package com.shatteredpixel.shatteredpixeldungeon.utils;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

public final class Misc {
	public static <T> T or( T a, T b ) {
		return a == null ? b : a;
	}

	public static <T> T or( T a, Supplier<T> b ) {
		if ( a == null ) return b.get();
		return a;
	}

	public static <T, U> U run( T object, Predicate<T> condition, Function<T, U> ifTrue, Function<T, U> ifFalse ) {
		if ( condition.test( object ) ) {
			return ifTrue.apply( object );
		}
		return ifFalse.apply( object );
	}
}
