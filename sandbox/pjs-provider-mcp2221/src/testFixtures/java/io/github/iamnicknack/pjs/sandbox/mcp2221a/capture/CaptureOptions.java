package io.github.iamnicknack.pjs.sandbox.mcp2221a.capture;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface CaptureOptions {
    String captureDirectory() default "";
    boolean loggingEnabled() default false;
    boolean overwriteExisting() default false;
}
