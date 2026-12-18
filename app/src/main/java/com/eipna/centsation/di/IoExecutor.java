package com.eipna.centsation.di;

import javax.inject.Qualifier;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/** The single background thread all database and file work runs on. */
@Qualifier
@Retention(RetentionPolicy.RUNTIME)
public @interface IoExecutor {
}
