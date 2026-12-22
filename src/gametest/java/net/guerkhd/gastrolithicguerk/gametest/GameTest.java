package net.guerkhd.gastrolithicguerk.gametest;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Marks a test: a static method that takes a {@link GameTestHelper}. Named after the GameTests of later Minecraft versions. */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface GameTest
{
    int timeoutTicks() default 100;
}
