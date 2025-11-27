package com.acme.veranstalter.graphql;

import java.lang.annotation.Retention;
import static java.lang.annotation.RetentionPolicy.CLASS;

// https://gist.github.com/dariahervieux/49a644fb4a12c94558f87219169ed9f7

/// Annotation to put on Mapstruct mappers for generated classes to keep the annotation.
/// [@AnnotateWith](https://github.com/mapstruct/mapstruct/pull/2792)
@Retention(CLASS)
@interface ExcludeFromJacocoGeneratedReport {
}
