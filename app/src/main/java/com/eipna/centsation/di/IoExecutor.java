package com.eipna.centsation.di;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

import javax.inject.Qualifier;

/** The single background thread all database and file work runs on. */
@Qualifier
@Retention(RetentionPolicy.RUNTIME)
public @interface IoExecutor {
}
