package es.eriktorr
package common.types

import common.errors.HandledError

import cats.Show
import cats.collections.Range
import cats.implicits.showInterpolator

enum RefinedError(val message: String) extends HandledError(message):
  case EmptyOrBlankString(fieldName: String)
      extends RefinedError(s"$fieldName cannot be empty or blank")

  case ValueOutOfRange[A: Show](fieldName: String, range: Range[A])
      extends RefinedError(
        show"$fieldName must be between ${range.start} and ${range.end}",
      )
