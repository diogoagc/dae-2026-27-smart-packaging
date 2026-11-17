package pt.ulo.estg.dei.ei.dae.academics.security;

import jakarta.ws.rs.NameBinding;
import java.lang.annotation.*;
@NameBinding
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD})
public @interface Authenticated {}
