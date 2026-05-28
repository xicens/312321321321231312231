package lombok.experimental;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import lombok.AccessLevel;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE})
public @interface FieldDefaults {
   AccessLevel level();
}
