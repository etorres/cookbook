package es.eriktorr
package common.types

import cats.collections.Range
import cats.{Order, Show}

object Refined extends DurationRefinements with NumberRefinements with StringRefinements:
  extension [A, B](self: A)
    @SuppressWarnings(Array("org.wartremover.warts.Throw"))
    def unsafeFrom(
        builder: A => Either[RefinedError, B],
    ): B =
      builder(self) match
        case Left(error) => throw error
        case Right(valid) => valid

  extension [A: {Order, Show}](self: A)
    def refineToRange(
        fieldName: String,
        range: Range[A],
    ): Either[RefinedError, A] =
      Either.cond(
        test = range.contains(self),
        right = self,
        left = RefinedError.ValueOutOfRange(fieldName, range),
      )
